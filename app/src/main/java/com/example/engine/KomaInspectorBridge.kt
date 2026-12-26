package com.example.engine

import android.util.Log
import com.example.data.BoxModel
import com.example.data.ConsoleEntry
import com.example.data.ConsoleFilter
import com.example.data.ConsoleLevel
import com.example.data.DomNodeSummary
import com.example.data.InspectedElement
import com.example.data.InspectorPageInfo
import com.example.data.InspectorTab
import com.example.data.InspectorUiState
import com.example.data.NetworkEntry
import com.example.data.NetworkFilter
import com.example.data.SiteRuleTriState
import com.example.data.StorageEntry
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.WebExtension

data class LoginFieldPromptState(
  val session: GeckoSession,
  val host: String,
  val fieldType: String,
)

class KomaInspectorBridge {

  companion object {
    const val EXTENSION_ID = "inspector@koma.local"
    const val EXTENSION_URI = "resource://android/assets/koma_inspector/"
    const val NATIVE_APP_ID = "koma_inspector"
    private const val TAG = "KomaInspector"
    private const val MAX_LOGS = 200
    private const val MAX_NETWORK = 150
  }

  private val idGen = AtomicLong(1L)
  private var builtInExtension: WebExtension? = null
  private val sessionPorts = ConcurrentHashMap<GeckoSession, WebExtension.Port>()
  private val sessionZooms = ConcurrentHashMap<GeckoSession, Int>()
  private val sessionMuted = ConcurrentHashMap<GeckoSession, Boolean>()
  private val sessionMaterialYouOverrides = ConcurrentHashMap<GeckoSession, SiteRuleTriState>()
  private val pendingSessions = ConcurrentHashMap.newKeySet<GeckoSession>()
  private val sessionHasLoginForm = ConcurrentHashMap<GeckoSession, Boolean>()
  private var activeSession: GeckoSession? = null
  private var materialYouEnabled: Boolean = false
  private var materialYouPalette: JSONObject? = null

  private val _state = MutableStateFlow(InspectorUiState())
  val state: StateFlow<InspectorUiState> = _state.asStateFlow()

  private val _loginFieldPrompt = MutableStateFlow<LoginFieldPromptState?>(null)
  val loginFieldPrompt: StateFlow<LoginFieldPromptState?> = _loginFieldPrompt.asStateFlow()

  private val _activePageHasLoginForm = MutableStateFlow(false)
  val activePageHasLoginForm: StateFlow<Boolean> = _activePageHasLoginForm.asStateFlow()

  var onFaviconDetected: ((GeckoSession, String) -> Unit)? = null
  var onBrandColorDetected: ((GeckoSession, Long?) -> Unit)? = null
  var onMediaStateDetected: ((GeckoSession, Boolean, Boolean, Boolean) -> Unit)? = null
  var onTranslateNodesCollected: ((GeckoSession, String, List<Pair<String, String>>) -> Unit)? = null

  fun onExtensionReady(ext: WebExtension) {
    builtInExtension = ext
    _state.update { it.copy(lastError = null) }
    Log.i(TAG, "Built-in inspector extension ready: ${ext.id} v${ext.metaData.version}")

    runCatching {
      ext.setMessageDelegate(
        object : WebExtension.MessageDelegate {
          override fun onConnect(port: WebExtension.Port) {
            val senderSession = port.sender.session
            if (senderSession != null) {
              handlePortConnected(senderSession, port)
            } else {
              Log.w(TAG, "Connected global port without sender.session: ${port.name}")
            }
          }
        },
        NATIVE_APP_ID,
      )
    }.onFailure { err ->
      Log.w(TAG, "Global setMessageDelegate failed: ${err.message}")
    }

    pendingSessions.toList().forEach { session ->
      pendingSessions.remove(session)
      attachToSession(session)
    }
  }

  fun onExtensionFailed(message: String) {
    Log.e(TAG, "Built-in inspector failed: $message")
    _state.update { it.copy(isConnected = false, lastError = message) }
  }

  fun attachToSession(session: GeckoSession) {
    val ext = builtInExtension
    if (ext == null) {
      pendingSessions.add(session)
      return
    }
    runCatching {
      session.webExtensionController.setMessageDelegate(
        ext,
        object : WebExtension.MessageDelegate {
          override fun onConnect(port: WebExtension.Port) {
            handlePortConnected(session, port)
          }
        },
        NATIVE_APP_ID,
      )
    }.onFailure { err ->
      Log.w(TAG, "session setMessageDelegate failed: ${err.message}")
    }
  }

  private fun handlePortConnected(session: GeckoSession, port: WebExtension.Port) {
    Log.i(TAG, "Inspector port connected for session (active=${session === activeSession})")
    sessionPorts[session] = port

    port.setDelegate(object : WebExtension.PortDelegate {
      override fun onPortMessage(message: Any, p: WebExtension.Port) {
        if (message is JSONObject) {
          when (message.optString("type")) {
            "favicon" -> {
              val url = message.optString("url")
              if (url.isNotBlank()) onFaviconDetected?.invoke(session, url)
              return
            }
            "brand_color" -> {
              val argb = if (message.isNull("argb")) null else message.optLong("argb", -1L).takeIf { it > 0L }
              onBrandColorDetected?.invoke(session, argb)
              return
            }
            "media_state" -> {
              val playingAudio = message.optBoolean("playingAudio", false)
              val playingVideo = message.optBoolean("playingVideo", false)
              val muted = message.optBoolean("muted", false)
              onMediaStateDetected?.invoke(session, playingAudio, playingVideo, muted)
              return
            }
            "translate_nodes" -> {
              val reqId = message.optString("reqId")
              val arr = message.optJSONArray("nodes") ?: JSONArray()
              val nodes = buildList {
                for (i in 0 until arr.length()) {
                  val o = arr.optJSONObject(i) ?: continue
                  val id = o.optString("id")
                  val text = o.optString("text")
                  if (id.isNotBlank() && text.isNotBlank()) add(id to text)
                }
              }
              onTranslateNodesCollected?.invoke(session, reqId, nodes)
              return
            }
            "hello", "pong" -> {
              if (message.optString("type") == "hello") {
                applyStoredZoom(session)
                applyStoredMaterialYou(session)
                applyStoredMute(session)
              }
              if (session === activeSession) {
                _state.update { it.copy(isConnected = true, lastError = null) }
              }
              return
            }
            "login_field_focus" -> {
              if (session === activeSession) {
                val focused = message.optBoolean("focused", false)
                val host = message.optString("host").orEmpty()
                val fieldType = message.optString("fieldType").orEmpty()
                if (focused) {
                  _loginFieldPrompt.value = LoginFieldPromptState(
                    session = session,
                    host = host,
                    fieldType = fieldType,
                  )
                } else if (_loginFieldPrompt.value?.session === session) {
                  _loginFieldPrompt.value = null
                }
              }
              return
            }
            "dom_snapshot" -> {
              val hasLogin = message.optBoolean("hasLoginForm", false)
              sessionHasLoginForm[session] = hasLogin
              if (session === activeSession) {
                _activePageHasLoginForm.value = hasLogin
              }
            }
          }
          if (session === activeSession) {
            handleMessage(message)
          }
        }
      }

      override fun onDisconnect(p: WebExtension.Port) {
        if (sessionPorts[session] === p) {
          sessionPorts.remove(session)
          if (session === activeSession) {
            _state.update { it.copy(isConnected = false, isPickerActive = false) }
            if (_loginFieldPrompt.value?.session === session) {
              _loginFieldPrompt.value = null
            }
          }
        }
      }
    })

    applyStoredZoom(session)
    applyStoredMaterialYou(session)
    applyStoredMute(session)

    if (session === activeSession) {
      _state.update { it.copy(isConnected = true, lastError = null) }
      if (_state.value.isOpen) {
        requestDomSnapshot()
        requestStorageSnapshot()
      }
    }
  }

  fun onSessionActivated(session: GeckoSession?) {
    if (activeSession === session) return
    activeSession?.let { prev ->
      if (_state.value.isPickerActive) {
        sendToSession(prev, JSONObject().put("cmd", "toggle_picker").put("enabled", false))
      }
    }
    activeSession = session
    _loginFieldPrompt.value = null
    _activePageHasLoginForm.value = session?.let { sessionHasLoginForm[it] == true } ?: false
    val connected = session != null && sessionPorts[session] != null
    _state.update {
      it.copy(
        isConnected = connected,
        isPickerActive = false,
        designModeEnabled = false,
        domNodes = emptyList(),
        selectedElement = null,
        consoleEntries = emptyList(),
        networkEntries = emptyList(),
        localStorage = emptyList(),
        sessionStorage = emptyList(),
        cookies = emptyList(),
        statusMessage = null,
      )
    }
    if (connected) {
      applyStoredZoom(session)
      applyStoredMaterialYou(session)
      applyStoredMute(session)
      sendToSession(session!!, JSONObject().put("cmd", "extract_brand_color"))
      if (_state.value.isOpen) {
        requestDomSnapshot()
        requestStorageSnapshot()
      }
    }
  }

  fun onSessionClosed(session: GeckoSession) {
    sessionPorts.remove(session)
    sessionZooms.remove(session)
    sessionMuted.remove(session)
    sessionMaterialYouOverrides.remove(session)
    sessionHasLoginForm.remove(session)
    pendingSessions.remove(session)
    if (_loginFieldPrompt.value?.session === session) {
      _loginFieldPrompt.value = null
    }
    if (activeSession === session) {
      activeSession = null
      _activePageHasLoginForm.value = false
      _state.update { it.copy(isConnected = false, isPickerActive = false) }
    }
  }

  fun dismissLoginFieldPrompt() {
    _loginFieldPrompt.value = null
  }

  fun setSessionZoom(session: GeckoSession?, percent: Int) {
    if (session == null) return
    val clamped = percent.coerceIn(50, 200)
    if (clamped == 100) sessionZooms.remove(session) else sessionZooms[session] = clamped
    sendToSession(session, JSONObject().put("cmd", "set_zoom").put("percent", clamped))
  }

  fun applyStoredZoom(session: GeckoSession?) {
    if (session == null) return
    val zoom = sessionZooms[session] ?: return
    if (zoom != 100) {
      sendToSession(session, JSONObject().put("cmd", "set_zoom").put("percent", zoom))
    }
  }

  fun setSessionMuted(session: GeckoSession?, muted: Boolean) {
    if (session == null) return
    if (muted) sessionMuted[session] = true else sessionMuted.remove(session)
    sendToSession(session, JSONObject().put("cmd", "set_tab_muted").put("muted", muted))
  }

  fun applyStoredMute(session: GeckoSession?) {
    if (session == null) return
    if (sessionMuted[session] == true) {
      sendToSession(session, JSONObject().put("cmd", "set_tab_muted").put("muted", true))
    }
  }

  fun setSessionMaterialYouOverride(session: GeckoSession?, triState: SiteRuleTriState) {
    if (session == null) return
    if (triState == SiteRuleTriState.DEFAULT) {
      sessionMaterialYouOverrides.remove(session)
    } else {
      sessionMaterialYouOverrides[session] = triState
    }
    applyStoredMaterialYou(session)
  }

  fun applyStoredMaterialYou(session: GeckoSession?) {
    if (session == null) return
    val palette = materialYouPalette
    val override = sessionMaterialYouOverrides[session] ?: SiteRuleTriState.DEFAULT
    val effectiveEnabled = when (override) {
      SiteRuleTriState.ALLOW -> palette != null
      SiteRuleTriState.DENY -> false
      SiteRuleTriState.DEFAULT -> materialYouEnabled && palette != null
    }
    sendToSession(
      session,
      JSONObject()
        .put("cmd", "set_material_you")
        .put("enabled", effectiveEnabled)
        .apply { if (palette != null) put("palette", palette) },
    )
  }

  fun setMaterialYouTheme(enabled: Boolean, palette: JSONObject) {
    materialYouEnabled = enabled
    materialYouPalette = palette
    sessionPorts.keys.toList().forEach { session ->
      applyStoredMaterialYou(session)
    }
  }

  fun requestTranslateCollect(session: GeckoSession, reqId: String): Boolean {
    if (sessionPorts[session] == null) return false
    sendToSession(session, JSONObject().put("cmd", "collect_translate_nodes").put("reqId", reqId))
    return true
  }

  fun applyTranslatedNodes(session: GeckoSession, translations: Map<String, String>) {
    val arr = JSONArray()
    translations.forEach { (id, text) ->
      arr.put(JSONObject().put("id", id).put("text", text))
    }
    sendToSession(session, JSONObject().put("cmd", "apply_translations").put("items", arr))
  }

  fun restoreOriginalText(session: GeckoSession) {
    sendToSession(session, JSONObject().put("cmd", "restore_translations"))
  }

  fun openInspector(session: GeckoSession?) {
    if (activeSession !== session) {
      onSessionActivated(session)
    }
    val connected = session != null && sessionPorts[session] != null
    _state.update { it.copy(isOpen = true, isConnected = connected) }
    if (connected) {
      requestDomSnapshot()
      requestStorageSnapshot()
    }
  }

  fun closeInspector() {
    if (_state.value.isPickerActive) {
      sendCommand(JSONObject().put("cmd", "toggle_picker").put("enabled", false))
    }
    _state.update { it.copy(isOpen = false, isPickerActive = false) }
  }

  fun toggleExpanded() {
    _state.update { it.copy(isExpanded = !it.isExpanded) }
  }

  fun selectTab(tab: InspectorTab) {
    _state.update { it.copy(activeTab = tab) }
    when (tab) {
      InspectorTab.ELEMENTS -> if (_state.value.domNodes.isEmpty()) requestDomSnapshot()
      InspectorTab.STORAGE -> requestStorageSnapshot()
      else -> Unit
    }
  }

  fun setConsoleFilter(filter: ConsoleFilter) {
    _state.update { it.copy(consoleFilter = filter) }
  }

  fun setNetworkFilter(filter: NetworkFilter) {
    _state.update { it.copy(networkFilter = filter) }
  }

  fun clearStatusMessage() {
    _state.update { it.copy(statusMessage = null) }
  }

  fun requestDomSnapshot() {
    sendCommand(JSONObject().put("cmd", "snapshot_dom"))
  }

  fun requestStorageSnapshot() {
    sendCommand(JSONObject().put("cmd", "snapshot_storage"))
  }

  fun toggleElementPicker() {
    val next = !_state.value.isPickerActive
    _state.update { it.copy(isPickerActive = next) }
    sendCommand(JSONObject().put("cmd", "toggle_picker").put("enabled", next))
  }

  fun toggleDesignMode() {
    val next = !_state.value.designModeEnabled
    _state.update { it.copy(designModeEnabled = next) }
    sendCommand(JSONObject().put("cmd", "set_design_mode").put("enabled", next))
  }

  fun selectDomNode(selector: String) {
    sendCommand(JSONObject().put("cmd", "select_node").put("selector", selector))
  }

  fun editStyle(selector: String, prop: String, value: String, remove: Boolean = false) {
    sendCommand(
      JSONObject()
        .put("cmd", "edit_style")
        .put("selector", selector)
        .put("prop", prop)
        .put("value", value)
        .put("remove", remove),
    )
  }

  fun editAttribute(selector: String, name: String, value: String, remove: Boolean = false) {
    sendCommand(
      JSONObject()
        .put("cmd", "edit_attr")
        .put("selector", selector)
        .put("name", name)
        .put("value", value)
        .put("remove", remove),
    )
  }

  fun editText(selector: String, text: String) {
    sendCommand(
      JSONObject()
        .put("cmd", "edit_text")
        .put("selector", selector)
        .put("text", text),
    )
  }

  fun editHtml(selector: String, outerHtml: String) {
    sendCommand(
      JSONObject()
        .put("cmd", "edit_html")
        .put("selector", selector)
        .put("outerHtml", outerHtml),
    )
  }

  fun toggleHideNode(selector: String) {
    sendCommand(JSONObject().put("cmd", "toggle_hide_node").put("selector", selector))
  }

  fun duplicateNode(selector: String) {
    sendCommand(JSONObject().put("cmd", "duplicate_node").put("selector", selector))
  }

  fun deleteNode(selector: String) {
    sendCommand(JSONObject().put("cmd", "delete_node").put("selector", selector))
  }

  fun clearSelectedElement() {
    _state.update { it.copy(selectedElement = null) }
  }

  fun evalJs(code: String) {
    val trimmed = code.trim()
    if (trimmed.isEmpty()) return
    appendConsole(ConsoleLevel.INFO, "> $trimmed")
    sendCommand(JSONObject().put("cmd", "eval_js").put("code", trimmed))
  }

  fun clearConsole() {
    _state.update { it.copy(consoleEntries = emptyList()) }
  }

  fun clearNetwork() {
    _state.update { it.copy(networkEntries = emptyList()) }
  }

  fun setStorageKey(scope: String, key: String, value: String) {
    sendCommand(
      JSONObject()
        .put("cmd", "set_storage_key")
        .put("scope", scope)
        .put("key", key)
        .put("value", value),
    )
  }

  fun deleteStorageKey(scope: String, key: String) {
    sendCommand(
      JSONObject()
        .put("cmd", "clear_storage_key")
        .put("scope", scope)
        .put("key", key),
    )
  }

  private fun sendCommand(payload: JSONObject) {
    activeSession?.let { sendToSession(it, payload) }
  }

  private fun sendToSession(session: GeckoSession, payload: JSONObject) {
    val port = sessionPorts[session]
    if (port == null) {
      Log.d(TAG, "No connected port for cmd=${payload.optString("cmd")}")
      return
    }
    runCatching {
      port.postMessage(payload)
    }.onFailure { err ->
      Log.w(TAG, "postMessage failed for cmd=${payload.optString("cmd")}: ${err.message}")
      sessionPorts.remove(session, port)
      if (session === activeSession) {
        _state.update { it.copy(isConnected = false, isPickerActive = false) }
      }
    }
  }

  private fun handleMessage(msg: JSONObject) {
    when (msg.optString("type")) {
      "dom_snapshot" -> {
        val infoObj = msg.optJSONObject("pageInfo")
        val info = InspectorPageInfo(
          title = infoObj?.optString("title").orEmpty(),
          url = infoObj?.optString("url").orEmpty(),
          viewport = infoObj?.optString("viewport").orEmpty(),
          charset = infoObj?.optString("charset").orEmpty(),
          readyState = infoObj?.optString("readyState").orEmpty(),
        )
        val arr = msg.optJSONArray("nodes") ?: JSONArray()
        val nodes = buildList {
          for (i in 0 until arr.length()) {
            val n = arr.optJSONObject(i) ?: continue
            add(
              DomNodeSummary(
                tag = n.optString("tag"),
                selector = n.optString("selector"),
                label = n.optString("label"),
                depth = n.optInt("depth"),
                text = n.optString("text"),
                childCount = n.optInt("childCount"),
              ),
            )
          }
        }
        val designMode = msg.optBoolean("designMode", _state.value.designModeEnabled)
        _state.update {
          it.copy(
            pageInfo = info,
            domNodes = nodes,
            designModeEnabled = designMode,
            isConnected = true,
            lastError = null,
          )
        }
      }

      "element_picked" -> {
        val elObj = msg.optJSONObject("element") ?: return
        val attrs = elObj.optJSONObject("attributes").toStringMap()
        val styles = elObj.optJSONObject("styles").toStringMap()
        val inlineStyles = elObj.optJSONObject("inlineStyles").toStringMap()
        val bmObj = elObj.optJSONObject("boxModel")
        val boxModel = if (bmObj != null) {
          BoxModel(
            width = bmObj.optInt("width"),
            height = bmObj.optInt("height"),
            marginTop = bmObj.optInt("marginTop"),
            marginRight = bmObj.optInt("marginRight"),
            marginBottom = bmObj.optInt("marginBottom"),
            marginLeft = bmObj.optInt("marginLeft"),
            borderTop = bmObj.optInt("borderTop"),
            borderRight = bmObj.optInt("borderRight"),
            borderBottom = bmObj.optInt("borderBottom"),
            borderLeft = bmObj.optInt("borderLeft"),
            paddingTop = bmObj.optInt("paddingTop"),
            paddingRight = bmObj.optInt("paddingRight"),
            paddingBottom = bmObj.optInt("paddingBottom"),
            paddingLeft = bmObj.optInt("paddingLeft"),
          )
        } else {
          BoxModel()
        }
        val inspected = InspectedElement(
          tag = elObj.optString("tag"),
          selector = elObj.optString("selector"),
          displayLabel = elObj.optString("displayLabel"),
          attributes = attrs,
          styles = styles,
          inlineStyles = inlineStyles,
          outerHtml = elObj.optString("outerHtml"),
          textContent = elObj.optString("textContent"),
          boxModel = boxModel,
          isHidden = elObj.optBoolean("isHidden", false),
        )
        _state.update {
          it.copy(
            selectedElement = inspected,
            activeTab = InspectorTab.ELEMENTS,
            isPickerActive = false,
          )
        }
      }

      "element_deleted" -> {
        _state.update { it.copy(selectedElement = null) }
      }

      "design_mode_state" -> {
        _state.update { it.copy(designModeEnabled = msg.optBoolean("enabled")) }
      }

      "action_result" -> {
        val message = msg.optString("message")
        if (message.isNotBlank()) {
          _state.update { it.copy(statusMessage = message) }
        }
      }

      "picker_state" -> {
        _state.update { it.copy(isPickerActive = msg.optBoolean("enabled")) }
      }

      "console" -> {
        val level = when (msg.optString("level").lowercase()) {
          "error" -> ConsoleLevel.ERROR
          "warn" -> ConsoleLevel.WARN
          "info" -> ConsoleLevel.INFO
          "result" -> ConsoleLevel.RESULT
          else -> ConsoleLevel.LOG
        }
        appendConsole(level, msg.optString("text"))
      }

      "network" -> {
        val entry = NetworkEntry(
          id = idGen.getAndIncrement(),
          url = msg.optString("url"),
          initiator = msg.optString("initiator", "other"),
          durationMs = msg.optInt("durationMs"),
          sizeBytes = msg.optInt("sizeBytes"),
          status = msg.optInt("status"),
        )
        _state.update { st ->
          val updated = (st.networkEntries + entry).takeLast(MAX_NETWORK)
          st.copy(networkEntries = updated)
        }
      }

      "storage_snapshot" -> {
        _state.update {
          it.copy(
            localStorage = msg.optJSONArray("local").toStorageList(),
            sessionStorage = msg.optJSONArray("session").toStorageList(),
            cookies = msg.optJSONArray("cookies").toStorageList(),
          )
        }
      }
    }
  }

  private fun appendConsole(level: ConsoleLevel, text: String) {
    val entry = ConsoleEntry(id = idGen.getAndIncrement(), level = level, text = text)
    _state.update { st ->
      val updated = (st.consoleEntries + entry).takeLast(MAX_LOGS)
      st.copy(consoleEntries = updated)
    }
  }

  private fun JSONObject?.toStringMap(): Map<String, String> {
    if (this == null) return emptyMap()
    val map = linkedMapOf<String, String>()
    val iter = keys()
    while (iter.hasNext()) {
      val k = iter.next()
      map[k] = optString(k)
    }
    return map
  }

  private fun JSONArray?.toStorageList(): List<StorageEntry> {
    if (this == null) return emptyList()
    return buildList {
      for (i in 0 until length()) {
        val obj = optJSONObject(i) ?: continue
        add(StorageEntry(key = obj.optString("key"), value = obj.optString("value")))
      }
    }
  }
}
