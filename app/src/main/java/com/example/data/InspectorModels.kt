package com.example.data

enum class InspectorTab(val label: String) {
  ELEMENTS("Elementos"),
  CONSOLE("Consola"),
  NETWORK("Red"),
  STORAGE("Datos"),
}

enum class ConsoleLevel {
  LOG,
  INFO,
  WARN,
  ERROR,
  RESULT,
}

enum class ConsoleFilter(val label: String) {
  ALL("Todo"),
  ERROR("Errores"),
  WARN("Avisos"),
  LOG("Log"),
}

data class InspectorPageInfo(
  val title: String = "",
  val url: String = "",
  val viewport: String = "",
  val charset: String = "",
  val readyState: String = "",
)

data class DomNodeSummary(
  val tag: String,
  val selector: String,
  val label: String,
  val depth: Int,
  val text: String = "",
  val childCount: Int = 0,
)

enum class NetworkFilter(val label: String) {
  ALL("Todo"),
  FETCH("Fetch/XHR"),
  SCRIPT("JS"),
  STYLE("CSS"),
  IMG("Img"),
}

data class BoxModel(
  val width: Int = 0,
  val height: Int = 0,
  val marginTop: Int = 0,
  val marginRight: Int = 0,
  val marginBottom: Int = 0,
  val marginLeft: Int = 0,
  val borderTop: Int = 0,
  val borderRight: Int = 0,
  val borderBottom: Int = 0,
  val borderLeft: Int = 0,
  val paddingTop: Int = 0,
  val paddingRight: Int = 0,
  val paddingBottom: Int = 0,
  val paddingLeft: Int = 0,
)

data class InspectedElement(
  val tag: String,
  val selector: String,
  val displayLabel: String,
  val attributes: Map<String, String> = emptyMap(),
  val styles: Map<String, String> = emptyMap(),
  val inlineStyles: Map<String, String> = emptyMap(),
  val outerHtml: String = "",
  val textContent: String = "",
  val boxModel: BoxModel = BoxModel(),
  val isHidden: Boolean = false,
)

data class ConsoleEntry(
  val id: Long,
  val level: ConsoleLevel,
  val text: String,
  val timestamp: Long = System.currentTimeMillis(),
)

data class NetworkEntry(
  val id: Long,
  val url: String,
  val initiator: String,
  val durationMs: Int,
  val sizeBytes: Int,
  val status: Int,
)

data class StorageEntry(
  val key: String,
  val value: String,
)

data class InspectorUiState(
  val isOpen: Boolean = false,
  val isExpanded: Boolean = false,
  val activeTab: InspectorTab = InspectorTab.ELEMENTS,
  val isPickerActive: Boolean = false,
  val isConnected: Boolean = false,
  val designModeEnabled: Boolean = false,
  val pageInfo: InspectorPageInfo = InspectorPageInfo(),
  val domNodes: List<DomNodeSummary> = emptyList(),
  val selectedElement: InspectedElement? = null,
  val consoleEntries: List<ConsoleEntry> = emptyList(),
  val consoleFilter: ConsoleFilter = ConsoleFilter.ALL,
  val networkEntries: List<NetworkEntry> = emptyList(),
  val networkFilter: NetworkFilter = NetworkFilter.ALL,
  val localStorage: List<StorageEntry> = emptyList(),
  val sessionStorage: List<StorageEntry> = emptyList(),
  val cookies: List<StorageEntry> = emptyList(),
  val lastError: String? = null,
  val statusMessage: String? = null,
)
