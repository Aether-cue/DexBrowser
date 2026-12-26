(function () {
  if (window.__komaInspectorLoaded) return;
  window.__komaInspectorLoaded = true;

  let port = null;
  let pickerActive = false;
  let overlayBox = null;
  let overlayLabel = null;
  let highlightTimer = null;
  let reconnectTimer = null;
  let connectAttempts = 0;
  let isUnloading = false;

  const isExtensionPage = location.protocol === "moz-extension:";

  function safePost(payload) {
    try {
      if (port) {
        port.postMessage(payload);
        return true;
      }
    } catch (_) {
      port = null;
      scheduleReconnect();
    }
    return false;
  }

  function formatValue(val) {
    if (val === undefined) return "undefined";
    if (val === null) return "null";
    if (typeof val === "string") return val;
    if (val instanceof Error) return val.stack || `${val.name}: ${val.message}`;
    if (val instanceof Element) return buildSelector(val);
    try {
      return JSON.stringify(val);
    } catch (_) {
      return String(val);
    }
  }

  function buildSelector(el) {
    if (!el || el.nodeType !== 1) return "";
    const tag = el.tagName.toLowerCase();
    if (el.id) return `${tag}#${el.id}`;
    const cls = (typeof el.className === "string" ? el.className.trim() : "")
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2);
    if (cls.length) return `${tag}.${cls.join(".")}`;
    const parent = el.parentElement;
    if (parent) {
      const idx = Array.from(parent.children).indexOf(el) + 1;
      return `${buildSelector(parent)} > ${tag}:nth-child(${idx})`;
    }
    return tag;
  }

  function buildUniquePath(el) {
    const parts = [];
    let cur = el;
    let guard = 0;
    while (cur && cur.nodeType === 1 && guard < 12) {
      const tag = cur.tagName.toLowerCase();
      if (cur.id) {
        parts.unshift(`${tag}#${CSS.escape(cur.id)}`);
        break;
      }
      const parent = cur.parentElement;
      if (parent) {
        const sameTag = Array.from(parent.children).filter((c) => c.tagName === cur.tagName);
        if (sameTag.length > 1) {
          parts.unshift(`${tag}:nth-of-type(${sameTag.indexOf(cur) + 1})`);
        } else {
          parts.unshift(tag);
        }
      } else {
        parts.unshift(tag);
      }
      cur = parent;
      guard++;
    }
    return parts.join(" > ");
  }

  function ensureOverlay() {
    if (!document.body && !document.documentElement) return;
    const root = document.body || document.documentElement;
    if (!overlayBox) {
      overlayBox = document.createElement("div");
      overlayBox.setAttribute("data-koma-inspector", "true");
      overlayBox.style.cssText = [
        "position:fixed",
        "pointer-events:none",
        "z-index:2147483646",
        "border:2px solid #3649A8",
        "background:rgba(54,73,168,0.18)",
        "border-radius:4px",
        "display:none",
        "transition:all 80ms ease-out",
      ].join(";");
      root.appendChild(overlayBox);
    }
    if (!overlayLabel) {
      overlayLabel = document.createElement("div");
      overlayLabel.setAttribute("data-koma-inspector", "true");
      overlayLabel.style.cssText = [
        "position:fixed",
        "pointer-events:none",
        "z-index:2147483647",
        "background:#1E2A6E",
        "color:#FFFFFF",
        "font:600 11px/1.2 monospace",
        "padding:4px 7px",
        "border-radius:6px",
        "display:none",
        "max-width:90vw",
        "white-space:nowrap",
        "overflow:hidden",
        "text-overflow:ellipsis",
      ].join(";");
      root.appendChild(overlayLabel);
    }
  }

  function showOverlayFor(el, autoHideMs) {
    if (!el || el.nodeType !== 1) return;
    ensureOverlay();
    if (!overlayBox || !overlayLabel) return;
    const rect = el.getBoundingClientRect();
    overlayBox.style.display = "block";
    overlayBox.style.left = `${Math.max(0, rect.left)}px`;
    overlayBox.style.top = `${Math.max(0, rect.top)}px`;
    overlayBox.style.width = `${Math.max(2, rect.width)}px`;
    overlayBox.style.height = `${Math.max(2, rect.height)}px`;

    overlayLabel.textContent = `${buildSelector(el)} · ${Math.round(rect.width)}×${Math.round(rect.height)}`;
    overlayLabel.style.display = "block";
    const labelTop = rect.top > 26 ? rect.top - 24 : rect.bottom + 4;
    overlayLabel.style.left = `${Math.max(4, Math.min(window.innerWidth - 180, rect.left))}px`;
    overlayLabel.style.top = `${Math.max(4, Math.min(window.innerHeight - 26, labelTop))}px`;

    if (highlightTimer) clearTimeout(highlightTimer);
    if (autoHideMs > 0) {
      highlightTimer = setTimeout(hideOverlay, autoHideMs);
    }
  }

  function hideOverlay() {
    if (overlayBox) overlayBox.style.display = "none";
    if (overlayLabel) overlayLabel.style.display = "none";
  }

  function pxInt(v) {
    const n = parseFloat(v || "0");
    return Number.isFinite(n) ? Math.round(n) : 0;
  }

  function inspectElementDetails(el) {
    const cs = window.getComputedStyle(el);
    const rect = el.getBoundingClientRect();
    const attrs = {};
    for (let i = 0; i < Math.min(el.attributes.length, 24); i++) {
      const a = el.attributes[i];
      attrs[a.name] = a.value.slice(0, 240);
    }
    const inlineStyles = {};
    if (el.style) {
      for (let i = 0; i < Math.min(el.style.length, 32); i++) {
        const prop = el.style[i];
        inlineStyles[prop] = el.style.getPropertyValue(prop);
      }
    }
    const styles = {
      display: cs.display,
      position: cs.position,
      width: `${Math.round(rect.width)}px`,
      height: `${Math.round(rect.height)}px`,
      color: cs.color,
      "background-color": cs.backgroundColor,
      "font-family": cs.fontFamily.split(",")[0].replace(/["']/g, ""),
      "font-size": cs.fontSize,
      "font-weight": cs.fontWeight,
      padding: cs.padding,
      margin: cs.margin,
      border: `${pxInt(cs.borderTopWidth)}px ${cs.borderTopStyle} ${cs.borderTopColor}`,
      "border-radius": cs.borderRadius,
      opacity: cs.opacity,
      "z-index": cs.zIndex,
      "text-align": cs.textAlign,
      gap: cs.gap,
    };
    const boxModel = {
      width: Math.round(rect.width),
      height: Math.round(rect.height),
      marginTop: pxInt(cs.marginTop),
      marginRight: pxInt(cs.marginRight),
      marginBottom: pxInt(cs.marginBottom),
      marginLeft: pxInt(cs.marginLeft),
      borderTop: pxInt(cs.borderTopWidth),
      borderRight: pxInt(cs.borderRightWidth),
      borderBottom: pxInt(cs.borderBottomWidth),
      borderLeft: pxInt(cs.borderLeftWidth),
      paddingTop: pxInt(cs.paddingTop),
      paddingRight: pxInt(cs.paddingRight),
      paddingBottom: pxInt(cs.paddingBottom),
      paddingLeft: pxInt(cs.paddingLeft),
    };
    const rawText = el.children.length === 0 ? (el.textContent || "") : "";
    const snippet = (el.outerHTML || "").slice(0, 2000);
    return {
      tag: el.tagName.toLowerCase(),
      selector: buildUniquePath(el),
      displayLabel: buildSelector(el),
      attributes: attrs,
      styles: styles,
      inlineStyles: inlineStyles,
      outerHtml: snippet,
      textContent: rawText.slice(0, 800),
      boxModel: boxModel,
      isHidden: el.hasAttribute("data-koma-hidden") || cs.display === "none" || cs.visibility === "hidden",
    };
  }

  function onPickerClick(e) {
    if (!pickerActive) return;
    const target = e.target;
    if (!target || target.getAttribute?.("data-koma-inspector") === "true") return;
    e.preventDefault();
    e.stopPropagation();
    e.stopImmediatePropagation();
    showOverlayFor(target, 2600);
    pickerActive = false;
    safePost({
      type: "element_picked",
      element: inspectElementDetails(target),
    });
  }

  function onPickerHover(e) {
    if (!pickerActive) return;
    const target = e.target;
    if (!target || target.getAttribute?.("data-koma-inspector") === "true") return;
    showOverlayFor(target, 0);
  }

  function setPicker(enabled) {
    pickerActive = !!enabled;
    if (!pickerActive) hideOverlay();
    safePost({ type: "picker_state", enabled: pickerActive });
  }

  document.addEventListener("click", onPickerClick, true);
  document.addEventListener("touchstart", onPickerHover, { capture: true, passive: true });
  document.addEventListener("mousemove", onPickerHover, true);

  // Console hook + early buffer before native port connects
  const bufferedLogs = [];
  function emitConsole(level, text) {
    const entry = {
      type: "console",
      level: level,
      text: String(text || ""),
      ts: Date.now(),
    };
    if (!safePost(entry) && bufferedLogs.length < 60) {
      bufferedLogs.push(entry);
    }
  }

  ["log", "info", "warn", "error"].forEach((level) => {
    const orig = console[level];
    if (typeof orig !== "function") return;
    console[level] = function (...args) {
      emitConsole(level, args.map(formatValue).join(" "));
      return orig.apply(console, args);
    };
  });

  window.addEventListener("error", (ev) => {
    emitConsole("error", `${ev.message || "Error de script"} (${ev.filename || ""}:${ev.lineno || 0})`);
  });

  window.addEventListener("unhandledrejection", (ev) => {
    emitConsole("error", `Promise rechazada: ${formatValue(ev.reason)}`);
  });

  // Network observer via PerformanceObserver
  try {
    const po = new PerformanceObserver((list) => {
      list.getEntries().forEach((entry) => {
        safePost({
          type: "network",
          url: String(entry.name || "").slice(0, 300),
          initiator: String(entry.initiatorType || "other"),
          durationMs: Math.round(entry.duration || 0),
          sizeBytes: Math.round(entry.transferSize || entry.encodedBodySize || 0),
          status: entry.responseStatus || 0,
        });
      });
    });
    po.observe({ type: "resource", buffered: true });
  } catch (_) {}

  // Login / password field detector for Bitwarden quick-fill bar
  let focusBlurTimer = null;
  function classifyLoginField(el) {
    if (!el || el.nodeType !== 1 || el.tagName !== "INPUT") return null;
    if (el.readOnly || el.disabled) return null;
    const type = (el.getAttribute("type") || "text").toLowerCase();
    if (type === "hidden" || type === "submit" || type === "button" || type === "checkbox" || type === "radio" || type === "file" || type === "search") {
      return null;
    }
    if (type === "password") return "password";
    const ac = (el.getAttribute("autocomplete") || "").toLowerCase();
    if (ac.includes("password") || ac.includes("one-time-code")) return "password";
    if (ac.includes("username") || ac.includes("email")) return "username";
    if (type === "email") return "username";
    const hint = [
      el.getAttribute("name") || "",
      el.getAttribute("id") || "",
      el.getAttribute("placeholder") || "",
      el.getAttribute("aria-label") || "",
    ].join(" ").toLowerCase();
    if (/(password|passwd|passcode|contrase|clave)/.test(hint)) return "password";
    if (/(user(name)?|login|sign[-_]?in|email|correo|usuario)/.test(hint)) return "username";
    return null;
  }

  function detectHasLoginForm() {
    try {
      return !!document.querySelector('input[type="password"], input[autocomplete*="password"]');
    } catch (_) {
      return false;
    }
  }

  if (!isExtensionPage) {
    document.addEventListener("focusin", (ev) => {
      const kind = classifyLoginField(ev.target);
      if (kind) {
        if (focusBlurTimer) {
          clearTimeout(focusBlurTimer);
          focusBlurTimer = null;
        }
        safePost({
          type: "login_field_focus",
          focused: true,
          fieldType: kind,
          host: location.hostname || "",
        });
      }
    }, true);

    document.addEventListener("focusout", () => {
      if (focusBlurTimer) clearTimeout(focusBlurTimer);
      focusBlurTimer = setTimeout(() => {
        const activeKind = classifyLoginField(document.activeElement);
        if (!activeKind) {
          safePost({
            type: "login_field_focus",
            focused: false,
            fieldType: "",
            host: location.hostname || "",
          });
        }
      }, 280);
    }, true);
  }

  function collectDomSnapshot() {
    const root = document.documentElement;
    const nodes = [];
    const maxNodes = 220;

    function walk(el, depth) {
      if (!el || el.nodeType !== 1 || nodes.length >= maxNodes) return;
      if (el.getAttribute("data-koma-inspector") === "true") return;
      const tag = el.tagName.toLowerCase();
      if (tag === "script" || tag === "style" || tag === "svg") {
        nodes.push({
          tag,
          selector: buildUniquePath(el),
          label: buildSelector(el),
          depth,
          text: "",
          childCount: 0,
        });
        return;
      }
      let directText = "";
      for (const n of el.childNodes) {
        if (n.nodeType === 3) {
          const t = n.nodeValue.trim();
          if (t) {
            directText = t.slice(0, 60);
            break;
          }
        }
      }
      nodes.push({
        tag,
        selector: buildUniquePath(el),
        label: buildSelector(el),
        depth,
        text: directText,
        childCount: el.children.length,
      });
      for (let i = 0; i < el.children.length; i++) {
        if (nodes.length >= maxNodes) break;
        walk(el.children[i], depth + 1);
      }
    }

    if (root) walk(root, 0);

    safePost({
      type: "dom_snapshot",
      pageInfo: {
        title: document.title || "",
        url: location.href,
        viewport: `${window.innerWidth}×${window.innerHeight}`,
        charset: document.characterSet || "",
        readyState: document.readyState || "",
      },
      hasLoginForm: !isExtensionPage && detectHasLoginForm(),
      designMode: document.designMode === "on",
      nodes,
    });
  }

  function collectStorageSnapshot() {
    const local = [];
    const session = [];
    try {
      for (let i = 0; i < Math.min(localStorage.length, 60); i++) {
        const k = localStorage.key(i);
        local.push({ key: k, value: String(localStorage.getItem(k) || "").slice(0, 200) });
      }
    } catch (_) {}
    try {
      for (let i = 0; i < Math.min(sessionStorage.length, 60); i++) {
        const k = sessionStorage.key(i);
        session.push({ key: k, value: String(sessionStorage.getItem(k) || "").slice(0, 200) });
      }
    } catch (_) {}
    const cookies = [];
    try {
      const raw = document.cookie || "";
      if (raw.trim()) {
        raw.split(";").slice(0, 40).forEach((pair) => {
          const idx = pair.indexOf("=");
          if (idx > 0) {
            cookies.push({
              key: pair.slice(0, idx).trim(),
              value: pair.slice(idx + 1).trim().slice(0, 200),
            });
          } else {
            cookies.push({ key: pair.trim(), value: "" });
          }
        });
      }
    } catch (_) {}
    safePost({ type: "storage_snapshot", local, session, cookies });
  }

  let currentZoomPercent = 100;
  let materialYouState = { enabled: false, palette: null };
  let m3AuthoritativeFromNative = false;
  const MATERIAL_YOU_STYLE_ID = "koma-material-you-style";
  const MATERIAL_YOU_VARS_ID = "koma-material-you-vars";
  const PAGE_ZOOM_STYLE_ID = "koma-page-zoom-style";
  const M3_SESSION_CACHE_KEY = "__koma_m3_state";
  let m3Observer = null;
  let m3AttrObserver = null;
  let m3ScanRaf = 0;
  let m3CssSyncTimer = 0;
  let m3PendingRoots = new Set();
  let m3WorkQueue = [];
  let m3ShadowHosts = new Set();
  let m3Processed = new WeakMap();
  let m3PaletteSig = "";
  let savedThemeColorMeta = null;
  let savedColorScheme = null;

  function applyPageZoom(percent) {
    currentZoomPercent = Math.max(50, Math.min(200, Number(percent) || 100));
    const root = document.documentElement;
    const existing = document.getElementById(PAGE_ZOOM_STYLE_ID);

    if (currentZoomPercent === 100) {
      if (existing) existing.remove();
      if (root) root.style.removeProperty("zoom");
      return;
    }

    const factor = String(currentZoomPercent / 100);
    if (root) {
      root.style.setProperty("zoom", factor, "important");
    }

    const styleEl = existing || document.createElement("style");
    styleEl.id = PAGE_ZOOM_STYLE_ID;
    styleEl.setAttribute("data-koma-inspector", "true");
    styleEl.textContent = `:root, html { zoom: ${factor} !important; }`;
    const parent = document.head || document.documentElement;
    if (parent && !styleEl.parentNode) {
      parent.appendChild(styleEl);
    }
  }

  // ---------------------------------------------------------------------------
  // Koma Material You Web Engine v3
  // ---------------------------------------------------------------------------
  // Features:
  //  - Zero-FOUC synchronous sessionStorage + background.js cache bootstrap
  //  - Full CSS color parsing (#hex, rgb/rgba, hsl/hsla, oklch/oklab, srgb/display-p3)
  //  - Bare HSL triplet detection & replacement for Tailwind/Shadcn UI tokens
  //  - Perceptual chroma check + generic web-blue accent harmonization
  //  - 3 theme intensities: subtle, balanced, full
  //  - Real alpha-composited ancestor + button/pill-aware background contrast
  //  - Top & bottom sticky glass bars, active tab/chip pills, semantic CTAs
  //  - Safe monochrome inline SVG contrast rescue (never fills stroked icons)
  //  - Debounced dynamic stylesheet re-sync + open Shadow DOM styling

  const M3_NAMED_COLORS = {
    white: { r: 255, g: 255, b: 255, a: 1 },
    black: { r: 0, g: 0, b: 0, a: 1 },
    gray: { r: 128, g: 128, b: 128, a: 1 },
    grey: { r: 128, g: 128, b: 128, a: 1 },
    silver: { r: 192, g: 192, b: 192, a: 1 },
    gainsboro: { r: 220, g: 220, b: 220, a: 1 },
    lightgray: { r: 211, g: 211, b: 211, a: 1 },
    lightgrey: { r: 211, g: 211, b: 211, a: 1 },
    darkgray: { r: 169, g: 169, b: 169, a: 1 },
    darkgrey: { r: 169, g: 169, b: 169, a: 1 },
    dimgray: { r: 105, g: 105, b: 105, a: 1 },
    dimgrey: { r: 105, g: 105, b: 105, a: 1 },
    whitesmoke: { r: 245, g: 245, b: 245, a: 1 },
    snow: { r: 255, g: 250, b: 250, a: 1 },
    ivory: { r: 255, g: 255, b: 240, a: 1 },
    ghostwhite: { r: 248, g: 248, b: 255, a: 1 },
    aliceblue: { r: 240, g: 248, b: 255, a: 1 },
    linen: { r: 250, g: 240, b: 230, a: 1 },
    seashell: { r: 255, g: 245, b: 238, a: 1 },
    blue: { r: 0, g: 0, b: 255, a: 1 },
    royalblue: { r: 65, g: 105, b: 225, a: 1 },
    dodgerblue: { r: 30, g: 144, b: 255, a: 1 },
    steelblue: { r: 70, g: 130, b: 180, a: 1 },
    cornflowerblue: { r: 100, g: 149, b: 237, a: 1 },
    transparent: { r: 0, g: 0, b: 0, a: 0 },
  };

  function clamp01(v) {
    return Math.min(1, Math.max(0, v));
  }

  function clamp255(v) {
    return Math.min(255, Math.max(0, v));
  }

  function parseHueDegrees(token) {
    if (!token) return NaN;
    const s = String(token).trim().toLowerCase();
    if (s.endsWith("deg")) return parseFloat(s.slice(0, -3));
    if (s.endsWith("turn")) return parseFloat(s.slice(0, -4)) * 360;
    if (s.endsWith("rad")) return (parseFloat(s.slice(0, -3)) * 180) / Math.PI;
    if (s.endsWith("grad")) return parseFloat(s.slice(0, -4)) * 0.9;
    return parseFloat(s);
  }

  function parseAlphaToken(numStr, isPct) {
    if (numStr === undefined || numStr === null || numStr === "") return 1;
    const v = parseFloat(numStr);
    if (!Number.isFinite(v)) return 1;
    return clamp01(isPct ? v / 100 : v);
  }

  function hslToRgb(hDeg, sPct, lPct, a) {
    const h = ((hDeg % 360) + 360) % 360;
    const s = clamp01(sPct / 100);
    const l = clamp01(lPct / 100);
    const c = (1 - Math.abs(2 * l - 1)) * s;
    const x = c * (1 - Math.abs(((h / 60) % 2) - 1));
    const m = l - c / 2;
    let r1 = 0, g1 = 0, b1 = 0;
    if (h < 60) { r1 = c; g1 = x; }
    else if (h < 120) { r1 = x; g1 = c; }
    else if (h < 180) { g1 = c; b1 = x; }
    else if (h < 240) { g1 = x; b1 = c; }
    else if (h < 300) { r1 = x; b1 = c; }
    else { r1 = c; b1 = x; }
    return {
      r: (r1 + m) * 255,
      g: (g1 + m) * 255,
      b: (b1 + m) * 255,
      a: a === undefined ? 1 : a,
    };
  }

  function oklabToRgb(L, a, b, alpha) {
    const l_ = L + 0.3963377774 * a + 0.2158037573 * b;
    const m_ = L - 0.1055613458 * a - 0.0638541728 * b;
    const s_ = L - 0.0894841775 * a - 1.2914855480 * b;
    const l = l_ * l_ * l_;
    const m = m_ * m_ * m_;
    const s = s_ * s_ * s_;
    const lr = +4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s;
    const lg = -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s;
    const lb = -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s;
    const gamma = (u) => {
      const c = clamp01(u);
      return c <= 0.0031308 ? 12.92 * c : 1.055 * Math.pow(c, 1 / 2.4) - 0.055;
    };
    return {
      r: clamp255(gamma(lr) * 255),
      g: clamp255(gamma(lg) * 255),
      b: clamp255(gamma(lb) * 255),
      a: alpha === undefined ? 1 : alpha,
    };
  }

  function parseCssColor(value) {
    if (!value) return null;
    const raw = String(value).trim().toLowerCase();
    if (!raw || raw === "none" || raw === "inherit" || raw === "initial" || raw === "unset") return null;
    if (M3_NAMED_COLORS[raw]) {
      const c = M3_NAMED_COLORS[raw];
      return { r: c.r, g: c.g, b: c.b, a: c.a };
    }
    if (raw.startsWith("#")) {
      const hex = raw.slice(1);
      if (hex.length === 3 || hex.length === 4) {
        const r = parseInt(hex[0] + hex[0], 16);
        const g = parseInt(hex[1] + hex[1], 16);
        const b = parseInt(hex[2] + hex[2], 16);
        const a = hex.length === 4 ? parseInt(hex[3] + hex[3], 16) / 255 : 1;
        return Number.isNaN(r) ? null : { r, g, b, a };
      }
      if (hex.length === 6 || hex.length === 8) {
        const r = parseInt(hex.slice(0, 2), 16);
        const g = parseInt(hex.slice(2, 4), 16);
        const b = parseInt(hex.slice(4, 6), 16);
        const a = hex.length === 8 ? parseInt(hex.slice(6, 8), 16) / 255 : 1;
        return Number.isNaN(r) ? null : { r, g, b, a };
      }
      return null;
    }
    const rgbMatch = raw.match(/rgba?\(\s*([\d.]+)(%?)[,\s]+([\d.]+)(%?)[,\s]+([\d.]+)(%?)(?:[,\s/]+([\d.]+)(%?))?\s*\)/);
    if (rgbMatch) {
      const to255 = (val, pct) => clamp255(pct ? Number(val) * 2.55 : Number(val));
      const r = to255(rgbMatch[1], rgbMatch[2]);
      const g = to255(rgbMatch[3], rgbMatch[4]);
      const b = to255(rgbMatch[5], rgbMatch[6]);
      const a = parseAlphaToken(rgbMatch[7], rgbMatch[8]);
      return { r, g, b, a };
    }
    const hslMatch = raw.match(/hsla?\(\s*([+-]?[\d.]+(?:deg|turn|rad|grad)?)[,\s]+([\d.]+)%[,\s]+([\d.]+)%(?:[,\s/]+([\d.]+)(%?))?\s*\)/);
    if (hslMatch) {
      const h = parseHueDegrees(hslMatch[1]);
      const s = parseFloat(hslMatch[2]);
      const l = parseFloat(hslMatch[3]);
      const a = parseAlphaToken(hslMatch[4], hslMatch[5]);
      if (Number.isFinite(h) && Number.isFinite(s) && Number.isFinite(l)) {
        return hslToRgb(h, s, l, a);
      }
    }
    const oklchMatch = raw.match(/oklch\(\s*([\d.]+)(%?)\s+([\d.]+)(%?)\s+([+-]?[\d.]+(?:deg|turn|rad|grad)?)(?:\s*\/\s*([\d.]+)(%?))?\s*\)/);
    if (oklchMatch) {
      const L = oklchMatch[2] ? parseFloat(oklchMatch[1]) / 100 : parseFloat(oklchMatch[1]);
      const C = oklchMatch[4] ? (parseFloat(oklchMatch[3]) / 100) * 0.4 : parseFloat(oklchMatch[3]);
      const hDeg = parseHueDegrees(oklchMatch[5]);
      const hRad = (hDeg * Math.PI) / 180;
      const a = parseAlphaToken(oklchMatch[6], oklchMatch[7]);
      if (Number.isFinite(L) && Number.isFinite(C) && Number.isFinite(hRad)) {
        return oklabToRgb(L, C * Math.cos(hRad), C * Math.sin(hRad), a);
      }
    }
    const oklabMatch = raw.match(/oklab\(\s*([\d.]+)(%?)\s+([+-]?[\d.]+)(%?)\s+([+-]?[\d.]+)(%?)(?:\s*\/\s*([\d.]+)(%?))?\s*\)/);
    if (oklabMatch) {
      const L = oklabMatch[2] ? parseFloat(oklabMatch[1]) / 100 : parseFloat(oklabMatch[1]);
      const oa = oklabMatch[4] ? (parseFloat(oklabMatch[3]) / 100) * 0.4 : parseFloat(oklabMatch[3]);
      const ob = oklabMatch[6] ? (parseFloat(oklabMatch[5]) / 100) * 0.4 : parseFloat(oklabMatch[5]);
      const a = parseAlphaToken(oklabMatch[7], oklabMatch[8]);
      if (Number.isFinite(L) && Number.isFinite(oa) && Number.isFinite(ob)) {
        return oklabToRgb(L, oa, ob, a);
      }
    }
    const p3Match = raw.match(/color\(\s*(srgb|display-p3)\s+([+-]?[\d.]+)\s+([+-]?[\d.]+)\s+([+-]?[\d.]+)(?:\s*\/\s*([\d.]+)(%?))?\s*\)/);
    if (p3Match) {
      const a = parseAlphaToken(p3Match[5], p3Match[6]);
      return {
        r: clamp255(Number(p3Match[2]) * 255),
        g: clamp255(Number(p3Match[3]) * 255),
        b: clamp255(Number(p3Match[4]) * 255),
        a,
      };
    }
    return null;
  }

  // Matches Tailwind / Shadcn bare HSL CSS variables like "222.2 84% 4.9%" or "0, 0%, 100%"
  function parseBareHslTriplet(value) {
    if (!value) return null;
    const raw = String(value).trim();
    const m = raw.match(/^([+-]?[\d.]+)[,\s]+([\d.]+)%[,\s]+([\d.]+)%$/);
    if (!m) return null;
    const h = parseFloat(m[1]);
    const s = parseFloat(m[2]);
    const l = parseFloat(m[3]);
    if (!Number.isFinite(h) || !Number.isFinite(s) || !Number.isFinite(l)) return null;
    return hslToRgb(h, s, l, 1);
  }

  function rgbToHslTriplet(hexOrCss) {
    const rgb = parseCssColor(hexOrCss);
    if (!rgb) return null;
    const r = rgb.r / 255;
    const g = rgb.g / 255;
    const b = rgb.b / 255;
    const max = Math.max(r, g, b);
    const min = Math.min(r, g, b);
    const l = (max + min) / 2;
    let h = 0;
    let s = 0;
    if (max !== min) {
      const d = max - min;
      s = l > 0.5 ? d / (2 - max - min) : d / (max + min);
      switch (max) {
        case r: h = (g - b) / d + (g < b ? 6 : 0); break;
        case g: h = (b - r) / d + 2; break;
        default: h = (r - g) / d + 4; break;
      }
      h /= 6;
    }
    return `${(h * 360).toFixed(1)} ${(s * 100).toFixed(1)}% ${(l * 100).toFixed(1)}%`;
  }

  function rgbToRgbaString(rgb, alphaOverride) {
    const a = alphaOverride === undefined ? (rgb.a === undefined ? 1 : rgb.a) : alphaOverride;
    return `rgba(${Math.round(rgb.r)}, ${Math.round(rgb.g)}, ${Math.round(rgb.b)}, ${a.toFixed(3)})`;
  }

  function rgbLuminance(rgb) {
    const lin = (c) => {
      const s = c / 255;
      return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
    };
    return 0.2126 * lin(rgb.r) + 0.7152 * lin(rgb.g) + 0.0722 * lin(rgb.b);
  }

  function contrastRatio(c1, c2) {
    const l1 = rgbLuminance(c1);
    const l2 = rgbLuminance(c2);
    const hi = Math.max(l1, l2);
    const lo = Math.min(l1, l2);
    return (hi + 0.05) / (lo + 0.05);
  }

  // Perceptual chroma (0..1) — catches dark blue-grays like GitHub #0d1117 & Tailwind slate #0f172a as neutral UI
  function rgbChroma(rgb) {
    const max = Math.max(rgb.r, rgb.g, rgb.b) / 255;
    const min = Math.min(rgb.r, rgb.g, rgb.b) / 255;
    return max - min;
  }

  function rgbHueAndSat(rgb) {
    const r = rgb.r / 255;
    const g = rgb.g / 255;
    const b = rgb.b / 255;
    const max = Math.max(r, g, b);
    const min = Math.min(r, g, b);
    const d = max - min;
    if (d < 0.001) return { h: 0, s: 0, v: max };
    let h = 0;
    if (max === r) h = ((g - b) / d) + (g < b ? 6 : 0);
    else if (max === g) h = (b - r) / d + 2;
    else h = (r - g) / d + 4;
    return { h: h * 60, s: d / max, v: max };
  }

  // Classic web-blue accents (#0000ee, #1a73e8, #0969da, #2563eb, #1d9bf0) can safely adopt M3 primary in balanced/full
  function isGenericAccentBlue(rgb) {
    if (!rgb || (rgb.a !== undefined && rgb.a < 0.3)) return false;
    const { h, s, v } = rgbHueAndSat(rgb);
    return h >= 195 && h <= 252 && s >= 0.35 && v >= 0.28;
  }

  function isNeutralColor(rgb, strictness) {
    if (!rgb) return false;
    const chroma = rgbChroma(rgb);
    const lum = rgbLuminance(rgb);
    const limit = strictness === "border" ? 0.14 : (strictness === "text" ? 0.16 : 0.15);
    if (chroma <= limit) return true;
    if (strictness === "bg" && (lum >= 0.86 || lum <= 0.08) && chroma <= 0.24) return true;
    if (strictness === "text" && (lum <= 0.06 || lum >= 0.88) && chroma <= 0.22) return true;
    return false;
  }

  function blendOver(fg, bg) {
    const fa = fg.a === undefined ? 1 : fg.a;
    if (fa >= 0.999) return { r: fg.r, g: fg.g, b: fg.b, a: 1 };
    if (fa <= 0.001) return bg;
    const inv = 1 - fa;
    return {
      r: fg.r * fa + bg.r * inv,
      g: fg.g * fa + bg.g * inv,
      b: fg.b * fa + bg.b * inv,
      a: 1,
    };
  }

  function resolvePaletteTokens(p) {
    const intensity = p.intensity === "subtle" || p.intensity === "full" ? p.intensity : "balanced";
    const surfaceLowest = p.surfaceContainerLowest || p.surface;
    const surface = p.surface;
    const surfaceLow = p.surfaceContainerLow || p.surfaceContainer || p.surface;
    const surfaceContainer = p.surfaceContainer || surfaceLow;
    const surfaceHigh = p.surfaceContainerHigh || surfaceContainer;
    const surfaceHighest = p.surfaceContainerHighest || surfaceHigh;
    const outline = p.outline || p.onSurfaceVariant;
    const outlineVariant = p.outlineVariant || outline;
    const secondary = p.secondary || p.primary;
    const onSecondary = p.onSecondary || p.onPrimary;
    const secondaryContainer = p.secondaryContainer || p.primaryContainer;
    const onSecondaryContainer = p.onSecondaryContainer || p.onPrimaryContainer;
    const tertiary = p.tertiary || p.primary;
    const tertiaryContainer = p.tertiaryContainer || secondaryContainer;
    const onTertiaryContainer = p.onTertiaryContainer || onSecondaryContainer;

    const surfRgb = parseCssColor(surface) || (p.isDark ? { r: 18, g: 19, b: 22, a: 1 } : { r: 248, g: 249, b: 252, a: 1 });
    const lowRgb = parseCssColor(surfaceLow) || surfRgb;
    const highRgb = parseCssColor(surfaceHigh) || surfRgb;
    const onSurfRgb = parseCssColor(p.onSurface) || (p.isDark ? { r: 228, g: 226, b: 230, a: 1 } : { r: 27, g: 27, b: 31, a: 1 });
    const onSurfVarRgb = parseCssColor(p.onSurfaceVariant) || onSurfRgb;
    const primaryRgb = parseCssColor(p.primary) || (p.isDark ? { r: 180, g: 197, b: 255, a: 1 } : { r: 58, g: 85, b: 198, a: 1 });
    const onPrimaryRgb = parseCssColor(p.onPrimary) || (p.isDark ? { r: 12, g: 30, b: 92, a: 1 } : { r: 255, g: 255, b: 255, a: 1 });
    const primaryCRgb = parseCssColor(p.primaryContainer) || primaryRgb;
    const onPrimaryCRgb = parseCssColor(p.onPrimaryContainer) || onSurfRgb;
    const secondaryCRgb = parseCssColor(secondaryContainer) || primaryCRgb;
    const onSecondaryCRgb = parseCssColor(onSecondaryContainer) || onSurfRgb;

    return {
      isDark: !!p.isDark,
      intensity,
      surfaceLowest,
      surface,
      surfaceDim: p.surfaceDim || surfaceLowest,
      surfaceBright: p.surfaceBright || surfaceHighest,
      surfaceLow,
      surfaceContainer,
      surfaceHigh,
      surfaceHighest,
      onSurface: p.onSurface,
      onSurfaceVariant: p.onSurfaceVariant,
      primary: p.primary,
      onPrimary: p.onPrimary,
      primaryContainer: p.primaryContainer,
      onPrimaryContainer: p.onPrimaryContainer,
      secondary,
      onSecondary,
      secondaryContainer,
      onSecondaryContainer,
      tertiary,
      tertiaryContainer,
      onTertiaryContainer,
      outline,
      outlineVariant,
      error: p.error || (p.isDark ? "#ffb4ab" : "#ba1a1a"),
      errorContainer: p.errorContainer || (p.isDark ? "#93000a" : "#ffdad6"),
      onErrorContainer: p.onErrorContainer || (p.isDark ? "#ffdad6" : "#410002"),
      _surfRgb: surfRgb,
      _lowRgb: lowRgb,
      _highRgb: highRgb,
      _onSurfRgb: onSurfRgb,
      _onSurfVarRgb: onSurfVarRgb,
      _primaryRgb: primaryRgb,
      _onPrimaryRgb: onPrimaryRgb,
      _primaryCRgb: primaryCRgb,
      _onPrimaryCRgb: onPrimaryCRgb,
      _secondaryCRgb: secondaryCRgb,
      _onSecondaryCRgb: onSecondaryCRgb,
      _headerGlass: rgbToRgbaString(lowRgb, p.isDark ? 0.86 : 0.88),
      _chipHover: rgbToRgbaString(onSurfRgb, 0.08),
      _chipActive: rgbToRgbaString(primaryRgb, 0.14),
      _borderHairline: rgbToRgbaString(parseCssColor(outlineVariant) || onSurfVarRgb, p.isDark ? 0.55 : 0.7),
      _scrim: p.isDark ? "rgba(0, 0, 0, 0.56)" : "rgba(0, 0, 0, 0.30)",
      _shadowElevation: p.isDark ? "0 10px 32px rgba(0, 0, 0, 0.48), 0 1px 0 rgba(255,255,255,0.04) inset" : "0 10px 30px rgba(0, 0, 0, 0.12), 0 1px 2px rgba(0,0,0,0.06)",
    };
  }

  const M3_EXCLUDED_TAGS = new Set([
    "IMG", "VIDEO", "PICTURE", "SOURCE", "AUDIO", "CANVAS",
    "SVG", "PATH", "CIRCLE", "RECT", "LINE", "POLYGON", "POLYLINE", "ELLIPSE", "G", "DEFS", "USE",
    "IFRAME", "EMBED", "OBJECT", "SCRIPT", "STYLE", "NOSCRIPT", "META", "LINK", "TEMPLATE", "BR", "WBR",
  ]);

  const M3_SKIP_SUBTREE_SELECTOR = ".monaco-editor, .CodeMirror, .cm-editor, .leaflet-container, .mapboxgl-map, .gm-style, .html5-video-player, [data-koma-inspector='true']";

  function isIgnoredM3Element(el) {
    if (!el || el.nodeType !== 1) return true;
    if (el.getAttribute("data-koma-inspector") === "true") return true;
    if (M3_EXCLUDED_TAGS.has(el.tagName)) return true;
    return false;
  }

  function isInProtectedSubtree(el) {
    try {
      return !!el.closest(M3_SKIP_SUBTREE_SELECTOR);
    } catch (_) {
      return false;
    }
  }

  function isBackdropOrOverlay(el) {
    const cls = (typeof el.className === "string" ? el.className : "").toLowerCase();
    const id = (el.id || "").toLowerCase();
    const combined = cls + " " + id;
    return /\b(backdrop|scrim|overlay|dimmer|mask|modal-bg|modal-overlay|lightbox)\b/.test(combined);
  }

  function isButtonLike(el) {
    const tag = el.tagName;
    if (tag === "BUTTON") return true;
    if (tag === "INPUT") {
      const type = (el.getAttribute("type") || "").toLowerCase();
      return type === "submit" || type === "button" || type === "reset";
    }
    const role = (el.getAttribute("role") || "").toLowerCase();
    if (role === "button" || role === "tab" || role === "menuitem") return true;
    if (tag === "A") {
      const cls = (typeof el.className === "string" ? el.className : "").toLowerCase();
      if (/\b(btn|button|cta|chip|pill|action-btn)\b/.test(cls)) return true;
    }
    return false;
  }

  function isActivePillControl(el) {
    if (!el || el.nodeType !== 1) return false;
    const ariaSel = el.getAttribute("aria-selected");
    const ariaCur = el.getAttribute("aria-current");
    if (ariaSel === "true" || ariaCur === "page" || ariaCur === "true") return true;
    const role = (el.getAttribute("role") || "").toLowerCase();
    const cls = (typeof el.className === "string" ? el.className : "").toLowerCase();
    if ((role === "tab" || /\b(tab|chip|pill|nav-link|nav-item)\b/.test(cls)) && /\b(active|selected|is-active|current)\b/.test(cls)) {
      return true;
    }
    return false;
  }

  function getEffectiveBackground(el, t) {
    let cur = el;
    const layers = [];
    let depth = 0;
    while (cur && cur.nodeType === 1 && depth < 14) {
      let cs;
      try { cs = window.getComputedStyle(cur); } catch (_) { break; }

      const btnMark = cur.getAttribute("data-koma-m3-btn");
      const pillMark = cur.getAttribute("data-koma-m3-pill");
      let overrideRgb = null;
      if (pillMark === "active") overrideRgb = t._secondaryCRgb;
      else if (btnMark === "cta") overrideRgb = t._primaryRgb;
      else if (btnMark === "filled") overrideRgb = t._primaryCRgb;
      else if (btnMark === "tonal") overrideRgb = t._secondaryCRgb;

      if (overrideRgb) {
        let acc = overrideRgb;
        for (let i = layers.length - 1; i >= 0; i--) acc = blendOver(layers[i], acc);
        return acc;
      }

      const mark = cur.getAttribute("data-koma-m3-bg");
      if (mark !== null) {
        const mappedHex = mark === "0" ? t.surfaceLowest
          : mark === "1" ? t.surface
          : mark === "2" ? t.surfaceLow
          : mark === "3" ? t.surfaceContainer
          : mark === "4" ? t.surfaceHigh
          : mark === "5" ? t.surfaceHighest
          : (mark === "glass" || mark === "glass-bottom") ? t.surfaceLow
          : null;
        if (mappedHex) {
          const base = parseCssColor(mappedHex);
          if (base) {
            let acc = base;
            for (let i = layers.length - 1; i >= 0; i--) acc = blendOver(layers[i], acc);
            return acc;
          }
        }
      }
      const bg = parseCssColor(cs.backgroundColor);
      if (bg && bg.a > 0.01) {
        layers.push(bg);
        if (bg.a >= 0.96) {
          let acc = { r: bg.r, g: bg.g, b: bg.b, a: 1 };
          for (let i = layers.length - 2; i >= 0; i--) acc = blendOver(layers[i], acc);
          return acc;
        }
      }
      cur = cur.parentElement || (cur.getRootNode && cur.getRootNode().host) || null;
      depth++;
    }
    let acc = t._surfRgb;
    for (let i = layers.length - 1; i >= 0; i--) acc = blendOver(layers[i], acc);
    return acc;
  }

  function pickForegroundAttrForBg(effBg, t) {
    const options = [
      { attr: "main", rgb: t._onSurfRgb },
      { attr: "on-primary-c", rgb: t._onPrimaryCRgb },
      { attr: "on-secondary-c", rgb: t._onSecondaryCRgb },
      { attr: "on-primary", rgb: t._onPrimaryRgb },
    ];
    let best = options[0];
    let bestRatio = contrastRatio(best.rgb, effBg);
    for (let i = 1; i < options.length; i++) {
      const r = contrastRatio(options[i].rgb, effBg);
      if (r > bestRatio) {
        bestRatio = r;
        best = options[i];
      }
    }
    return best.attr;
  }

  // Maps a neutral surface luminance to the full 6-step M3 tonal ramp
  function classifySurfaceLevel(lum, isDark, headerMode, isElevated) {
    if (headerMode === "top") return "glass";
    if (headerMode === "bottom") return "glass-bottom";
    if (isDark) {
      if (isElevated) return lum > 0.6 ? "4" : "3";
      if (lum > 0.92) return "1";       // pure white page background -> calm dark surface
      if (lum > 0.80) return "2";       // subtle light-gray section -> surfaceContainerLow
      if (lum > 0.60) return "3";       // gray card -> surfaceContainer
      if (lum > 0.35) return "4";       // mid-gray panel -> surfaceContainerHigh
      if (lum < 0.03) return "0";       // pure #000 -> deepest tonal container
      if (lum < 0.09) return "1";       // near-black -> surface
      if (lum < 0.16) return "2";       // dark card -> surfaceContainerLow
      if (lum < 0.25) return "3";       // elevated dark card -> surfaceContainer
      return "4";
    } else {
      if (isElevated) return "0";
      if (lum > 0.94) return "0";       // crisp pure white card -> surfaceContainerLowest
      if (lum > 0.84) return "1";       // off-white canvas -> surface
      if (lum > 0.72) return "2";       // light gray panel -> surfaceContainerLow
      if (lum > 0.56) return "3";       // soft gray card -> surfaceContainer
      if (lum < 0.07) return "3";       // harsh black bar in light mode -> tonal surfaceContainer
      if (lum < 0.20) return "4";       // charcoal bar -> surfaceContainerHigh
      return null;
    }
  }

  // Harmonizes known platform, Tailwind/Shadcn HSL triplets, and generic theme CSS variables
  function buildCssVariableOverrides(t) {
    const vars = {};
    const add = (name, value) => {
      if (name && name.startsWith("--") && !name.startsWith("--koma-") && value) {
        vars[name] = value;
      }
    };

    const knownBg0 = [
      "--color-canvas-default", "--bgColor-default", "--background-color-base", "--wp-bg",
      "--yt-spec-base-background", "--yt-spec-general-background-a", "--theme-bg", "--body-bg",
      "--bs-body-bg", "--surface-0", "--bg-primary", "--bg-main", "--page-bg",
    ];
    const knownBg1 = [
      "--color-canvas-subtle", "--bgColor-muted", "--background-color-neutral-subtle",
      "--yt-spec-general-background-b", "--yt-spec-brand-background-primary", "--surface-1",
      "--card-bg", "--bs-tertiary-bg", "--bg-secondary", "--surface-card",
    ];
    const knownBg2 = [
      "--color-canvas-inset", "--bgColor-inset", "--background-color-neutral",
      "--yt-spec-general-background-c", "--yt-spec-raised-background", "--surface-2",
      "--bs-secondary-bg", "--bg-tertiary", "--panel-bg",
    ];
    const knownFg = [
      "--color-fg-default", "--fgColor-default", "--color-base", "--text-primary",
      "--yt-spec-text-primary", "--bs-body-color", "--fg-primary", "--body-color",
    ];
    const knownFgMuted = [
      "--color-fg-muted", "--fgColor-muted", "--color-subtle", "--text-secondary",
      "--yt-spec-text-secondary", "--bs-secondary-color", "--fg-secondary", "--muted-color",
    ];
    const knownBorder = [
      "--color-border-default", "--color-border-muted", "--borderColor-default",
      "--borderColor-muted", "--border-color-base", "--border-color-subtle",
      "--yt-spec-10-percent-layer", "--bs-border-color", "--divider-color",
    ];
    const knownLink = [
      "--color-accent-fg", "--fgColor-accent", "--color-progressive", "--link-color",
      "--bs-link-color", "--yt-spec-call-to-action", "--accent-color",
    ];

    const rootEl = document.documentElement;
    let rootCs = null;
    try { rootCs = rootEl ? window.getComputedStyle(rootEl) : null; } catch (_) {}

    const setIfDefined = (names, val) => {
      if (!rootCs) return;
      for (let i = 0; i < names.length; i++) {
        const cur = rootCs.getPropertyValue(names[i]);
        if (cur && cur.trim() !== "") {
          add(names[i], val);
        }
      }
    };

    setIfDefined(knownBg0, t.surface);
    setIfDefined(knownBg1, t.surfaceLow);
    setIfDefined(knownBg2, t.surfaceContainer);
    setIfDefined(knownFg, t.onSurface);
    setIfDefined(knownFgMuted, t.onSurfaceVariant);
    setIfDefined(knownBorder, t.outlineVariant);
    setIfDefined(knownLink, t.primary);

    // Shadcn / Tailwind bare HSL triplet tokens if present on :root
    if (rootCs) {
      const shadcnMap = [
        ["--background", t.surface],
        ["--foreground", t.onSurface],
        ["--card", t.surfaceLow],
        ["--card-foreground", t.onSurface],
        ["--popover", t.surfaceHigh],
        ["--popover-foreground", t.onSurface],
        ["--primary", t.primary],
        ["--primary-foreground", t.onPrimary],
        ["--secondary", t.secondaryContainer],
        ["--secondary-foreground", t.onSecondaryContainer],
        ["--muted", t.surfaceContainer],
        ["--muted-foreground", t.onSurfaceVariant],
        ["--accent", t.primaryContainer],
        ["--accent-foreground", t.onPrimaryContainer],
        ["--border", t.outlineVariant],
        ["--input", t.surfaceHighest],
        ["--ring", t.primary],
      ];
      for (let i = 0; i < shadcnMap.length; i++) {
        const [propName, hexVal] = shadcnMap[i];
        const rawCur = (rootCs.getPropertyValue(propName) || "").trim();
        if (!rawCur) continue;
        if (parseBareHslTriplet(rawCur)) {
          const triplet = rgbToHslTriplet(hexVal);
          if (triplet) add(propName, triplet);
        } else if (parseCssColor(rawCur)) {
          add(propName, hexVal);
        }
      }
    }

    // Inspect same-origin CSS rules for any neutral or HSL-triplet theme variables
    const sheets = document.styleSheets || [];
    const maxSheets = Math.min(sheets.length, 18);
    for (let s = 0; s < maxSheets; s++) {
      let rules;
      try { rules = sheets[s].cssRules; } catch (_) { continue; }
      if (!rules) continue;
      const maxRules = Math.min(rules.length, 260);
      for (let r = 0; r < maxRules; r++) {
        const rule = rules[r];
        if (!rule || rule.type !== 1) continue;
        const sel = rule.selectorText || "";
        if (!/(^|,)\s*(:root|html|body|\[data-theme|\[data-color-mode|\[data-bs-theme|\.(dark|light|theme-dark|theme-light))\b/.test(sel)) continue;
        const style = rule.style;
        if (!style) continue;
        for (let i = 0; i < style.length; i++) {
          const prop = style[i];
          if (!prop.startsWith("--") || prop.startsWith("--koma-")) continue;
          const lowName = prop.toLowerCase();
          if (/(shadow|radius|font|size|space|gap|width|height|padding|margin|duration|ease|z-index|opacity|grid|flex|transition)/.test(lowName)) continue;
          const rawVal = style.getPropertyValue(prop).trim();
          const bareHsl = parseBareHslTriplet(rawVal);
          const parsed = bareHsl || parseCssColor(rawVal);
          if (!parsed || parsed.a < 0.25) continue;

          const formatOut = (hex) => (bareHsl ? (rgbToHslTriplet(hex) || hex) : hex);

          if (/(canvas|surface|background|bg|card|panel|paper|header|nav|sidebar|footer|modal|dialog|popover)/.test(lowName)) {
            if (isNeutralColor(parsed, "bg")) {
              const lum = rgbLuminance(parsed);
              const mapped = t.isDark
                ? (lum > 0.85 || lum < 0.08 ? t.surface : lum > 0.6 ? t.surfaceLow : t.surfaceContainer)
                : (lum > 0.90 ? t.surfaceLowest : lum > 0.78 ? t.surface : lum > 0.62 ? t.surfaceLow : t.surfaceContainer);
              add(prop, formatOut(mapped));
            }
          } else if (/(border|divider|outline|separator|rule|stroke|hairline)/.test(lowName)) {
            if (isNeutralColor(parsed, "border")) {
              add(prop, formatOut(t.outlineVariant));
            }
          } else if (/(text|foreground|fg|ink|muted|subtle|body-color|heading|title)/.test(lowName)) {
            if (isNeutralColor(parsed, "text")) {
              const lum = rgbLuminance(parsed);
              const isMuted = /(muted|subtle|secondary|caption|hint|placeholder|tertiary|dim)/.test(lowName);
              const mapped = isMuted ? t.onSurfaceVariant : (lum < 0.45 && lum > 0.22 && t.isDark ? t.onSurfaceVariant : t.onSurface);
              add(prop, formatOut(mapped));
            }
          } else if (/(link|accent)/.test(lowName) && !/(danger|error|warn|success|info|red|green|yellow|orange)/.test(lowName)) {
            add(prop, formatOut(t.primary));
          }
        }
      }
    }

    const entries = Object.entries(vars);
    if (entries.length === 0) return "";
    const body = entries.map(([k, v]) => `  ${k}: ${v} !important;`).join("\n");
    return `:root, html, body, [data-theme], [data-color-mode] {\n${body}\n}`;
  }

  function buildMaterialYouBaseCss(t, includeRootBlock) {
    const rootBlock = includeRootBlock ? `
      :root {
        --koma-m3-surface-cl: ${t.surfaceLowest};
        --koma-m3-surface: ${t.surface};
        --koma-m3-surface-dim: ${t.surfaceDim};
        --koma-m3-surface-bright: ${t.surfaceBright};
        --koma-m3-surface-low: ${t.surfaceLow};
        --koma-m3-surface-c: ${t.surfaceContainer};
        --koma-m3-surface-ch: ${t.surfaceHigh};
        --koma-m3-surface-chg: ${t.surfaceHighest};
        --koma-m3-on-surface: ${t.onSurface};
        --koma-m3-on-surface-var: ${t.onSurfaceVariant};
        --koma-m3-primary: ${t.primary};
        --koma-m3-on-primary: ${t.onPrimary};
        --koma-m3-primary-c: ${t.primaryContainer};
        --koma-m3-on-primary-c: ${t.onPrimaryContainer};
        --koma-m3-secondary: ${t.secondary};
        --koma-m3-secondary-c: ${t.secondaryContainer};
        --koma-m3-on-secondary-c: ${t.onSecondaryContainer};
        --koma-m3-tertiary: ${t.tertiary};
        --koma-m3-tertiary-c: ${t.tertiaryContainer};
        --koma-m3-on-tertiary-c: ${t.onTertiaryContainer};
        --koma-m3-outline: ${t.outline};
        --koma-m3-outline-var: ${t.outlineVariant};
        --koma-m3-error: ${t.error};
        color-scheme: ${t.isDark ? "dark" : "light"} !important;
        accent-color: ${t.primary} !important;
        scrollbar-color: ${t.outlineVariant} ${t.surface} !important;
      }

      html, body {
        background-color: ${t.surface} !important;
        color: ${t.onSurface} !important;
      }
      html[data-koma-m3-ready="true"],
      html[data-koma-m3-ready="true"] body,
      html[data-koma-m3-ready="true"] [data-koma-m3-bg],
      html[data-koma-m3-ready="true"] [data-koma-m3-fg],
      html[data-koma-m3-ready="true"] [data-koma-m3-bd],
      html[data-koma-m3-ready="true"] [data-koma-m3-pill],
      html[data-koma-m3-ready="true"] [data-koma-m3-btn] {
        transition: background-color 180ms ease, color 180ms ease, border-color 180ms ease !important;
      }
    ` : `:host { color-scheme: ${t.isDark ? "dark" : "light"} !important; accent-color: ${t.primary} !important; }`;

    return `
      ${rootBlock}

      /* 6-level M3 tonal surface hierarchy (applied strictly to verified neutral surfaces) */
      [data-koma-m3-bg="0"] { background-color: ${t.surfaceLowest} !important; }
      [data-koma-m3-bg="1"] { background-color: ${t.surface} !important; }
      [data-koma-m3-bg="2"] { background-color: ${t.surfaceLow} !important; }
      [data-koma-m3-bg="3"] { background-color: ${t.surfaceContainer} !important; }
      [data-koma-m3-bg="4"] { background-color: ${t.surfaceHigh} !important; }
      [data-koma-m3-bg="5"] { background-color: ${t.surfaceHighest} !important; }
      [data-koma-m3-bg="glass"] {
        background-color: ${t._headerGlass} !important;
        backdrop-filter: blur(18px) saturate(1.18) !important;
        -webkit-backdrop-filter: blur(18px) saturate(1.18) !important;
        border-bottom-color: ${t._borderHairline} !important;
      }
      [data-koma-m3-bg="glass-bottom"] {
        background-color: ${t._headerGlass} !important;
        backdrop-filter: blur(18px) saturate(1.18) !important;
        -webkit-backdrop-filter: blur(18px) saturate(1.18) !important;
        border-top-color: ${t._borderHairline} !important;
      }
      [data-koma-m3-grad="1"] {
        background-image: none !important;
        background-color: ${t.surfaceLow} !important;
      }
      [data-koma-m3-card="1"] {
        background-color: ${t.intensity === "full" ? t.surfaceContainer : t.surfaceLow} !important;
        border-color: ${t._borderHairline} !important;
        border-radius: 16px !important;
      }

      /* Hairline neutral borders */
      [data-koma-m3-bd="1"] { border-color: ${t._borderHairline} !important; }
      [data-koma-m3-bd="top"] { border-top-color: ${t._borderHairline} !important; }
      [data-koma-m3-bd="bottom"] { border-bottom-color: ${t._borderHairline} !important; }

      /* Contrast-verified text colors */
      [data-koma-m3-fg="main"] { color: ${t.onSurface} !important; }
      [data-koma-m3-fg="var"] { color: ${t.onSurfaceVariant} !important; }
      [data-koma-m3-fg="link"] { color: ${t.primary} !important; }
      [data-koma-m3-fg="on-primary"] { color: ${t.onPrimary} !important; }
      [data-koma-m3-fg="on-primary-c"] { color: ${t.onPrimaryContainer} !important; }
      [data-koma-m3-fg="on-secondary-c"] { color: ${t.onSecondaryContainer} !important; }

      /* Safe contrast rescue on monochrome inline SVGs (never fills stroked icons) */
      [data-koma-m3-svg-fill="main"] { fill: ${t.onSurface} !important; }
      [data-koma-m3-svg-fill="var"] { fill: ${t.onSurfaceVariant} !important; }
      [data-koma-m3-svg-fill="on-primary"] { fill: ${t.onPrimary} !important; }
      [data-koma-m3-svg-fill="on-primary-c"] { fill: ${t.onPrimaryContainer} !important; }
      [data-koma-m3-svg-fill="on-secondary-c"] { fill: ${t.onSecondaryContainer} !important; }
      [data-koma-m3-svg-stroke="main"] { stroke: ${t.onSurface} !important; }
      [data-koma-m3-svg-stroke="var"] { stroke: ${t.onSurfaceVariant} !important; }
      [data-koma-m3-svg-stroke="on-primary"] { stroke: ${t.onPrimary} !important; }
      [data-koma-m3-svg-stroke="on-primary-c"] { stroke: ${t.onPrimaryContainer} !important; }
      [data-koma-m3-svg-stroke="on-secondary-c"] { stroke: ${t.onSecondaryContainer} !important; }

      /* Active & neutral navigation / tab / chip / badge pills */
      [data-koma-m3-pill="active"] {
        background-color: ${t.secondaryContainer} !important;
        background-image: none !important;
        color: ${t.onSecondaryContainer} !important;
        border-color: transparent !important;
      }
      [data-koma-m3-pill="tonal"] {
        background-color: ${t.surfaceHighest} !important;
        background-image: none !important;
        color: ${t.onSurfaceVariant} !important;
        border-color: ${t._borderHairline} !important;
        border-radius: 9999px !important;
      }

      /* Non-destructive semantic button styling (classified in JS) */
      [data-koma-m3-btn="cta"] {
        background-color: ${t.primary} !important;
        background-image: none !important;
        color: ${t.onPrimary} !important;
        border-color: transparent !important;
        box-shadow: none !important;
        transition: filter 160ms ease, background-color 160ms ease !important;
      }
      [data-koma-m3-btn="cta"]:hover,
      [data-koma-m3-btn="cta"]:focus-visible {
        filter: brightness(${t.isDark ? "1.08" : "0.94"}) !important;
      }
      [data-koma-m3-btn="filled"] {
        background-color: ${t.primaryContainer} !important;
        background-image: none !important;
        color: ${t.onPrimaryContainer} !important;
        border-color: transparent !important;
        box-shadow: none !important;
        transition: filter 160ms ease, background-color 160ms ease !important;
      }
      [data-koma-m3-btn="filled"]:hover,
      [data-koma-m3-btn="filled"]:focus-visible {
        filter: brightness(${t.isDark ? "1.10" : "0.95"}) !important;
      }
      [data-koma-m3-btn="tonal"] {
        background-color: ${t.secondaryContainer} !important;
        background-image: none !important;
        color: ${t.onSecondaryContainer} !important;
        border-color: transparent !important;
        box-shadow: none !important;
      }
      [data-koma-m3-btn="outlined"] {
        background-color: transparent !important;
        color: ${t.primary} !important;
        border-color: ${t.outline} !important;
      }
      [data-koma-m3-btn="outlined"]:hover {
        background-color: ${t._chipActive} !important;
      }
      [data-koma-m3-btn="ghost"] {
        background-color: transparent !important;
        background-image: none !important;
        box-shadow: none !important;
      }
      [data-koma-m3-btn="ghost"]:hover {
        background-color: ${t._chipHover} !important;
      }
      [data-koma-m3-btn-shape="1"] {
        border-radius: 9999px !important;
      }

      /* Safe elevation for genuine popovers/dialogs/menus (never backdrop wrappers!) */
      dialog:not([data-koma-inspector="true"]),
      [role="dialog"]:not([data-koma-inspector="true"]),
      [role="alertdialog"]:not([data-koma-inspector="true"]),
      [role="menu"]:not([data-koma-inspector="true"]),
      [role="listbox"]:not([data-koma-inspector="true"]) {
        background-color: ${t.surfaceHigh} !important;
        color: ${t.onSurface} !important;
        border: 1px solid ${t._borderHairline} !important;
        box-shadow: ${t._shadowElevation} !important;
      }
      dialog::backdrop {
        background-color: ${t._scrim} !important;
        backdrop-filter: blur(4px) !important;
      }

      /* Clean code, details/summary, kbd, tables, blockquotes, and dividers */
      details:not([data-koma-inspector="true"]) {
        background-color: ${t.surfaceLow} !important;
        border-color: ${t._borderHairline} !important;
        border-radius: 14px !important;
      }
      summary:not([data-koma-inspector="true"]) {
        color: ${t.onSurface} !important;
      }
      kbd:not([data-koma-inspector="true"]) {
        background-color: ${t.surfaceHighest} !important;
        color: ${t.onSurface} !important;
        border-color: ${t.outlineVariant} !important;
        border-radius: 6px !important;
      }
      pre:not([data-koma-inspector="true"]),
      blockquote:not([data-koma-inspector="true"]) {
        background-color: ${t.surfaceContainer} !important;
        border-color: ${t._borderHairline} !important;
        border-radius: 14px !important;
      }
      blockquote:not([data-koma-inspector="true"]) {
        border-inline-start-color: ${t.primary} !important;
      }
      table:not([data-koma-inspector="true"]) {
        border-color: ${t._borderHairline} !important;
      }
      th:not([data-koma-inspector="true"]) {
        background-color: ${t.surfaceHigh} !important;
        color: ${t.onSurface} !important;
        border-color: ${t._borderHairline} !important;
      }
      td:not([data-koma-inspector="true"]) {
        border-color: ${t._borderHairline} !important;
      }
      code:not([data-koma-inspector="true"]) {
        background-color: ${t.surfaceHighest} !important;
        color: ${t.onSurface} !important;
        border-radius: 6px !important;
      }
      pre code:not([data-koma-inspector="true"]) {
        background-color: transparent !important;
        border-radius: 0 !important;
      }
      hr:not([data-koma-inspector="true"]) {
        border-color: ${t._borderHairline} !important;
        background-color: ${t._borderHairline} !important;
        opacity: 0.7 !important;
      }

      /* Clean form controls */
      [data-koma-m3-input="1"] {
        background-color: ${t.surfaceHighest} !important;
        color: ${t.onSurface} !important;
        border-color: ${t._borderHairline} !important;
        caret-color: ${t.primary} !important;
      }
      input[type="checkbox"],
      input[type="radio"],
      input[type="range"],
      progress {
        accent-color: ${t.primary} !important;
      }
      input::placeholder,
      textarea::placeholder {
        color: ${t.onSurfaceVariant} !important;
        opacity: 0.78 !important;
      }

      /* Focus rings & selection */
      a:not([data-koma-inspector="true"]):focus-visible,
      button:not([data-koma-inspector="true"]):focus-visible,
      input:not([data-koma-inspector="true"]):focus-visible,
      textarea:not([data-koma-inspector="true"]):focus-visible,
      select:not([data-koma-inspector="true"]):focus-visible {
        outline: 2px solid ${t.primary} !important;
        outline-offset: 2px !important;
      }
      ::selection {
        background-color: ${t.primary} !important;
        color: ${t.onPrimary} !important;
      }
    `;
  }

  function updateThemeColorMeta(colorHex, enabled) {
    try {
      let meta = document.querySelector('meta[name="theme-color"]');
      if (enabled) {
        if (savedThemeColorMeta === null) {
          savedThemeColorMeta = meta ? meta.getAttribute("content") || "" : "__MISSING__";
        }
        if (!meta && document.head) {
          meta = document.createElement("meta");
          meta.setAttribute("name", "theme-color");
          meta.setAttribute("data-koma-m3-meta", "true");
          document.head.appendChild(meta);
        }
        if (meta && colorHex) {
          meta.setAttribute("content", colorHex);
        }
      } else if (savedThemeColorMeta !== null) {
        if (savedThemeColorMeta === "__MISSING__") {
          const added = document.querySelector('meta[data-koma-m3-meta="true"]');
          if (added) added.remove();
        } else if (meta) {
          meta.setAttribute("content", savedThemeColorMeta);
        }
        savedThemeColorMeta = null;
      }
    } catch (_) {}
  }

  function ensureShadowStyle(shadowRoot, t) {
    if (!shadowRoot) return;
    try {
      let styleEl = shadowRoot.getElementById ? shadowRoot.getElementById(MATERIAL_YOU_STYLE_ID) : null;
      if (!styleEl) {
        styleEl = shadowRoot.querySelector(`#${MATERIAL_YOU_STYLE_ID}`);
      }
      if (!styleEl) {
        styleEl = document.createElement("style");
        styleEl.id = MATERIAL_YOU_STYLE_ID;
        styleEl.setAttribute("data-koma-inspector", "true");
        shadowRoot.appendChild(styleEl);
      }
      styleEl.textContent = buildMaterialYouBaseCss(t, false);
      if (shadowRoot.host) m3ShadowHosts.add(shadowRoot.host);
    } catch (_) {}
  }

  function clearM3MarksInRoot(root) {
    if (!root || !root.querySelectorAll) return;
    const attrs = [
      "data-koma-m3-bg", "data-koma-m3-fg", "data-koma-m3-bd", "data-koma-m3-grad",
      "data-koma-m3-card", "data-koma-m3-btn", "data-koma-m3-btn-shape", "data-koma-m3-pill",
      "data-koma-m3-input", "data-koma-m3-svg-fill", "data-koma-m3-svg-stroke",
    ];
    const selector = attrs.map((a) => `[${a}]`).join(",");
    try {
      root.querySelectorAll(selector).forEach((el) => {
        for (let i = 0; i < attrs.length; i++) el.removeAttribute(attrs[i]);
      });
    } catch (_) {}
  }

  function clearAllM3Marks() {
    clearM3MarksInRoot(document);
    m3ShadowHosts.forEach((host) => {
      try {
        const sr = host.shadowRoot;
        if (sr) {
          const st = sr.querySelector(`#${MATERIAL_YOU_STYLE_ID}`);
          if (st) st.remove();
          clearM3MarksInRoot(sr);
        }
      } catch (_) {}
    });
    m3ShadowHosts.clear();
    m3Processed = new WeakMap();
  }

  function ensureM3StyleElement(t) {
    if (!materialYouState.enabled || !t || isExtensionPage) return;
    const parent = document.head || document.documentElement;
    if (!parent) return;

    let styleEl = document.getElementById(MATERIAL_YOU_STYLE_ID);
    if (!styleEl) {
      styleEl = document.createElement("style");
      styleEl.id = MATERIAL_YOU_STYLE_ID;
      styleEl.setAttribute("data-koma-inspector", "true");
      parent.appendChild(styleEl);
    }
    styleEl.textContent = buildMaterialYouBaseCss(t, true);

    let varsEl = document.getElementById(MATERIAL_YOU_VARS_ID);
    if (!varsEl) {
      varsEl = document.createElement("style");
      varsEl.id = MATERIAL_YOU_VARS_ID;
      varsEl.setAttribute("data-koma-inspector", "true");
      parent.appendChild(varsEl);
    }
    varsEl.textContent = buildCssVariableOverrides(t);
  }

  function rescueMonochromeSvg(svgEl, t) {
    if (!svgEl || svgEl.tagName !== "svg" && svgEl.tagName !== "SVG") return;
    if (m3Processed.get(svgEl) === m3PaletteSig) return;
    m3Processed.set(svgEl, m3PaletteSig);

    let rect;
    try { rect = svgEl.getBoundingClientRect(); } catch (_) { return; }
    if (!rect || rect.width <= 0 || rect.height <= 0 || rect.width > 44 || rect.height > 44) return;

    const shapes = svgEl.querySelectorAll("path, circle, rect, line, polyline, polygon");
    if (shapes.length > 14) return;

    const effBg = getEffectiveBackground(svgEl.parentElement || document.body, t);
    const bestAttr = pickForegroundAttrForBg(effBg, t);

    const targets = shapes.length > 0 ? shapes : [svgEl];
    for (let i = 0; i < targets.length; i++) {
      const node = targets[i];
      let cs;
      try { cs = window.getComputedStyle(node); } catch (_) { continue; }
      const fillVal = (cs.fill || "").trim().toLowerCase();
      if (fillVal && fillVal !== "none" && !fillVal.startsWith("url(")) {
        const fillRgb = parseCssColor(fillVal);
        if (fillRgb && fillRgb.a > 0.25 && isNeutralColor(fillRgb, "text") && contrastRatio(fillRgb, effBg) < 3.4) {
          node.setAttribute("data-koma-m3-svg-fill", bestAttr);
        }
      }
      const strokeVal = (cs.stroke || "").trim().toLowerCase();
      const strokeW = parseFloat(cs.strokeWidth || "0");
      if (strokeVal && strokeVal !== "none" && strokeW > 0 && !strokeVal.startsWith("url(")) {
        const strokeRgb = parseCssColor(strokeVal);
        if (strokeRgb && strokeRgb.a > 0.25 && isNeutralColor(strokeRgb, "text") && contrastRatio(strokeRgb, effBg) < 3.4) {
          node.setAttribute("data-koma-m3-svg-stroke", bestAttr);
        }
      }
    }
  }

  function themeSingleElement(el, t) {
    if (el && (el.tagName === "svg" || el.tagName === "SVG")) {
      if (t.intensity !== "subtle" && !isInProtectedSubtree(el)) {
        rescueMonochromeSvg(el, t);
      }
      return;
    }
    if (isIgnoredM3Element(el) || isInProtectedSubtree(el) || isBackdropOrOverlay(el)) return;
    const sig = m3Processed.get(el);
    if (sig === m3PaletteSig) return;

    // Theme open Shadow DOM if present
    if (el.shadowRoot) {
      ensureShadowStyle(el.shadowRoot, t);
      queueScopeForM3(el.shadowRoot);
    }

    const tag = el.tagName;
    if (tag === "HTML" || tag === "BODY") {
      m3Processed.set(el, m3PaletteSig);
      return;
    }

    let cs;
    try {
      cs = window.getComputedStyle(el);
    } catch (_) {
      return;
    }
    if (cs.display === "none") return;
    m3Processed.set(el, m3PaletteSig);

    // 1. Preserve background images/hero photos completely
    const bgImg = cs.backgroundImage || "";
    const hasPhotoBg = bgImg.includes("url(");
    const hasGradient = bgImg.includes("gradient(");

    // 2. Inputs / textareas / selects
    if (tag === "INPUT" || tag === "TEXTAREA" || tag === "SELECT") {
      const inputType = (el.getAttribute("type") || "").toLowerCase();
      if (inputType !== "submit" && inputType !== "button" && inputType !== "reset" &&
          inputType !== "checkbox" && inputType !== "radio" && inputType !== "range" &&
          inputType !== "color" && inputType !== "hidden" && inputType !== "file") {
        const bg = parseCssColor(cs.backgroundColor);
        if (!bg || bg.a < 0.25 || isNeutralColor(bg, "bg")) {
          el.setAttribute("data-koma-m3-input", "1");
        }
        return;
      }
    }

    // 3. Active tab / pill controls & neutral badges/chips (balanced & full)
    if (t.intensity !== "subtle") {
      if (isActivePillControl(el)) {
        const bg = parseCssColor(cs.backgroundColor);
        if (bg && bg.a >= 0.25 && (isNeutralColor(bg, "bg") || isGenericAccentBlue(bg))) {
          el.setAttribute("data-koma-m3-pill", "active");
          return;
        }
      }
      const clsStr = (typeof el.className === "string" ? el.className : "").toLowerCase();
      if (/\b(badge|tag|chip|pill|topic-tag)\b/.test(clsStr) &&
          !/\b(success|danger|error|warn|warning|live|new|green|red|yellow|orange)\b/.test(clsStr)) {
        const bg = parseCssColor(cs.backgroundColor);
        if (bg && bg.a >= 0.2 && isNeutralColor(bg, "bg")) {
          el.setAttribute("data-koma-m3-pill", "tonal");
          return;
        }
      }
    }

    // 4. Smart non-destructive button classification
    if (isButtonLike(el)) {
      const bg = parseCssColor(cs.backgroundColor);
      const bw = Math.max(
        parseFloat(cs.borderTopWidth || "0"),
        parseFloat(cs.borderBottomWidth || "0"),
      );
      const bc = parseCssColor(cs.borderTopColor || cs.borderBottomColor);
      const hasVisibleBg = bg && bg.a >= 0.25;
      const hasVisibleBorder = bw >= 0.75 && bc && bc.a >= 0.25;

      const isGenericBlueBg = hasVisibleBg && t.intensity !== "subtle" && isGenericAccentBlue(bg);

      if (hasVisibleBg && (isNeutralColor(bg, "bg") || isGenericBlueBg)) {
        const lum = rgbLuminance(bg);
        const rect = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
        const isCompact = rect ? (rect.height > 0 && rect.height <= 50 && rect.width <= 260) : false;
        const isStrongCta = isGenericBlueBg || (t.isDark ? lum > 0.72 : lum < 0.22);
        const btnKind = (t.intensity === "full" && isStrongCta) ? "cta" : (isStrongCta ? "filled" : "tonal");
        el.setAttribute("data-koma-m3-btn", btnKind);
        if (t.intensity !== "subtle" && isCompact && !el.classList.contains("no-pill") && parseFloat(cs.borderTopLeftRadius || "0") >= 4) {
          el.setAttribute("data-koma-m3-btn-shape", "1");
        }
      } else if (!hasVisibleBg && hasVisibleBorder && (isNeutralColor(bc, "border") || (t.intensity !== "subtle" && isGenericAccentBlue(bc)))) {
        el.setAttribute("data-koma-m3-btn", "outlined");
      } else if (!hasVisibleBg && !hasVisibleBorder) {
        // Transparent icon/text button — NEVER slap a filled pill box onto it!
        el.setAttribute("data-koma-m3-btn", "ghost");
        const fg = parseCssColor(cs.color);
        if (fg && fg.a > 0.25) {
          const effBg = getEffectiveBackground(el.parentElement || document.body, t);
          if ((isNeutralColor(fg, "text") || (t.intensity !== "subtle" && isGenericAccentBlue(fg))) && contrastRatio(fg, effBg) < 4.5) {
            el.setAttribute("data-koma-m3-fg", isGenericAccentBlue(fg) && contrastRatio(t._primaryRgb, effBg) >= 3.2 ? "link" : "main");
          }
        }
      } else if (hasVisibleBg && !isNeutralColor(bg, "bg")) {
        // Saturated brand CTA (e.g. Subscribe red, Merge green): keep its color intact!
        return;
      }
      return;
    }

    // 5. Neutral surface background remapping (skip hero photo backgrounds)
    if (!hasPhotoBg) {
      const bg = parseCssColor(cs.backgroundColor);
      const isAlmostNeutral = t.intensity === "full" && bg && bg.a >= 0.35 &&
        (rgbLuminance(bg) >= 0.80 || rgbLuminance(bg) <= 0.14) && rgbChroma(bg) <= 0.32;
      if (bg && bg.a >= 0.35 && (isNeutralColor(bg, "bg") || isAlmostNeutral)) {
        const lum = rgbLuminance(bg);
        const pos = cs.position;
        const rect = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
        const vh = window.innerHeight || 900;
        const vw = window.innerWidth || 400;
        const isTopGlass = t.intensity !== "subtle" && (
          (tag === "HEADER" || tag === "NAV" || el.getAttribute("role") === "banner" || el.getAttribute("role") === "navigation") ||
          ((pos === "sticky" || pos === "fixed") && rect && rect.top <= 4 && rect.height >= 36 && rect.height <= 120 && rect.width >= vw * 0.65)
        );
        const isBottomGlass = !isTopGlass && t.intensity !== "subtle" && (
          ((pos === "sticky" || pos === "fixed") && rect && rect.bottom >= vh - 8 && rect.height >= 40 && rect.height <= 112 && rect.width >= vw * 0.65)
        );
        const headerMode = isTopGlass ? "top" : (isBottomGlass ? "bottom" : null);
        const isElevated = el.getAttribute("role") === "menu" || el.getAttribute("role") === "listbox" || el.getAttribute("role") === "tooltip";
        const level = classifySurfaceLevel(lum, t.isDark, headerMode, isElevated);
        if (level !== null) {
          el.setAttribute("data-koma-m3-bg", level);
          if (t.intensity === "full" && !headerMode && !isElevated && (level === "2" || level === "3") &&
              (tag === "ARTICLE" || tag === "SECTION" || (rect && rect.height >= 80 && rect.height <= vh * 0.7 && rect.width < vw * 0.96)) &&
              (parseFloat(cs.borderTopWidth || "0") >= 0.5 || (cs.boxShadow && cs.boxShadow !== "none"))) {
            el.setAttribute("data-koma-m3-card", "1");
          }
        }
      }

      // Remove harsh neutral white/black gradients that break dark/light harmony
      if (hasGradient && !el.querySelector("img, video, picture")) {
        const hasBrightNeutral = /(#fff\b|#ffffff\b|#f[0-9a-f]{5}\b|#f[0-9a-f]{2}\b|rgba?\(\s*2[3-5]\d,\s*2[3-5]\d,\s*2[3-5]\d)/i.test(bgImg);
        const hasHarshBlack = /(#000\b|#000000\b|rgba?\(\s*[0-2]?\d,\s*[0-2]?\d,\s*[0-2]?\d)/i.test(bgImg);
        const looksSaturated = /(#[0-9a-f]{6})/i.test(bgImg) && !hasBrightNeutral && !hasHarshBlack;
        if (!looksSaturated && ((t.isDark && hasBrightNeutral) || (!t.isDark && hasHarshBlack && !hasPhotoBg))) {
          el.setAttribute("data-koma-m3-grad", "1");
        }
      }
    }

    // 6. Soften neutral borders to hairline outlineVariant
    const bt = parseFloat(cs.borderTopWidth || "0");
    const bb = parseFloat(cs.borderBottomWidth || "0");
    const bl = parseFloat(cs.borderLeftWidth || "0");
    const br = parseFloat(cs.borderRightWidth || "0");
    if ((bt >= 0.5 && bt <= 3) || (bb >= 0.5 && bb <= 3) || (bl >= 0.5 && bl <= 3) || (br >= 0.5 && br <= 3)) {
      const bc = parseCssColor(
        bt >= 0.5 ? cs.borderTopColor : bb >= 0.5 ? cs.borderBottomColor : cs.borderLeftColor,
      );
      if (bc && bc.a > 0.15 && isNeutralColor(bc, "border")) {
        if (bt >= 0.5 && bb >= 0.5 && bl >= 0.5 && br >= 0.5) {
          el.setAttribute("data-koma-m3-bd", "1");
        } else if (bb >= 0.5 && bt < 0.5) {
          el.setAttribute("data-koma-m3-bd", "bottom");
        } else if (bt >= 0.5 && bb < 0.5) {
          el.setAttribute("data-koma-m3-bd", "top");
        } else {
          el.setAttribute("data-koma-m3-bd", "1");
        }
      }
    }

    // 7. Preserve syntax highlighting inside code blocks
    if ((tag === "SPAN" || tag === "EM" || tag === "STRONG") && el.closest("pre, code")) {
      return;
    }

    // 8. WCAG contrast-aware foreground text harmonization
    const fg = parseCssColor(cs.color);
    if (fg && fg.a > 0.2 && !hasPhotoBg) {
      const effBg = getEffectiveBackground(el, t);
      const ratio = contrastRatio(fg, effBg);
      const fontSize = parseFloat(cs.fontSize || "16");
      const minRatio = fontSize >= 20 ? 3.2 : 4.6;
      const isLink = tag === "A" || (!!el.closest("a") && !isButtonLike(el.closest("a")));

      if (isLink) {
        const shouldThemeLink = isNeutralColor(fg, "text") || ratio < minRatio ||
          (t.intensity !== "subtle" && isGenericAccentBlue(fg));
        if (shouldThemeLink) {
          const linkRatio = contrastRatio(t._primaryRgb, effBg);
          el.setAttribute("data-koma-m3-fg", linkRatio >= 3.2 ? "link" : pickForegroundAttrForBg(effBg, t));
        }
      } else if (isNeutralColor(fg, "text")) {
        if (ratio < minRatio) {
          const origLum = rgbLuminance(fg);
          const isMutedIntent = t.isDark
            ? (origLum >= 0.28 && origLum <= 0.62)
            : (origLum >= 0.18 && origLum <= 0.55);
          if (isMutedIntent && contrastRatio(t._onSurfVarRgb, effBg) >= 3.6) {
            el.setAttribute("data-koma-m3-fg", "var");
          } else {
            el.setAttribute("data-koma-m3-fg", pickForegroundAttrForBg(effBg, t));
          }
        }
      } else if (ratio < 2.6) {
        // Non-neutral text became unreadable against new surface polarity
        el.setAttribute("data-koma-m3-fg", pickForegroundAttrForBg(effBg, t));
      }
    }
  }

  function queueScopeForM3(scope) {
    if (!scope || !materialYouState.enabled) return;
    if (scope.nodeType === 1 && scope.tagName !== "svg" && scope.tagName !== "SVG" && isIgnoredM3Element(scope)) return;
    const selector = "*";
    const candidates = [];
    if (scope.nodeType === 1) candidates.push(scope);
    try {
      const nodes = scope.querySelectorAll(selector);
      const cap = Math.min(nodes.length, 3200);
      for (let i = 0; i < cap; i++) {
        const n = nodes[i];
        if (n.nodeType === 1 && (!M3_EXCLUDED_TAGS.has(n.tagName) || n.tagName === "svg" || n.tagName === "SVG")) {
          candidates.push(n);
        }
      }
    } catch (_) {}

    if (candidates.length === 0) return;

    // Prioritize above-the-fold visible nodes so first paint feels instant
    const vh = window.innerHeight || 900;
    const visible = [];
    const deferred = [];
    for (let i = 0; i < candidates.length; i++) {
      const el = candidates[i];
      if (i < 220) {
        visible.push(el);
      } else {
        const r = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
        if (r && r.bottom >= -100 && r.top <= vh + 240) {
          visible.push(el);
        } else {
          deferred.push(el);
        }
      }
    }
    m3WorkQueue = visible.concat(deferred, m3WorkQueue);
    if (m3WorkQueue.length > 4500) {
      m3WorkQueue.length = 4500;
    }
    pumpM3Queue();
  }

  function pumpM3Queue() {
    if (!materialYouState.enabled || m3ScanRaf) return;
    m3ScanRaf = requestAnimationFrame(() => {
      m3ScanRaf = 0;
      if (!materialYouState.enabled || !materialYouState.palette) return;
      const t = resolvePaletteTokens(materialYouState.palette);
      if (m3PendingRoots.size > 0) {
        const roots = Array.from(m3PendingRoots);
        m3PendingRoots.clear();
        for (let i = 0; i < roots.length; i++) {
          queueScopeForM3(roots[i]);
        }
      }
      const start = performance.now ? performance.now() : Date.now();
      let processed = 0;
      const budget = 11;
      while (m3WorkQueue.length > 0 && processed < 220) {
        const el = m3WorkQueue.shift();
        if (el && el.isConnected) {
          themeSingleElement(el, t);
          processed++;
        }
        const now = performance.now ? performance.now() : Date.now();
        if (processed >= 60 && now - start >= budget) break;
      }
      if (m3WorkQueue.length > 0 || m3PendingRoots.size > 0) {
        pumpM3Queue();
      }
    });
  }

  function scheduleM3Scan(scope) {
    if (!materialYouState.enabled) return;
    const target = scope || document.body;
    if (target) m3PendingRoots.add(target);
    pumpM3Queue();
  }

  function scheduleCssResync() {
    if (!materialYouState.enabled || !materialYouState.palette) return;
    if (m3CssSyncTimer) clearTimeout(m3CssSyncTimer);
    m3CssSyncTimer = setTimeout(() => {
      m3CssSyncTimer = 0;
      if (!materialYouState.enabled || !materialYouState.palette) return;
      const t = resolvePaletteTokens(materialYouState.palette);
      ensureM3StyleElement(t);
    }, 120);
  }

  function startM3Observer() {
    if (isExtensionPage) return;
    if (!m3Observer) {
      try {
        m3Observer = new MutationObserver((mutations) => {
          if (!materialYouState.enabled) return;
          let sawStylesheet = false;
          for (let i = 0; i < mutations.length; i++) {
            const added = mutations[i].addedNodes;
            if (!added) continue;
            for (let j = 0; j < added.length; j++) {
              const node = added[j];
              if (!node || node.nodeType !== 1) continue;
              if (node.getAttribute && node.getAttribute("data-koma-inspector") === "true") continue;
              if (node.tagName === "STYLE" || (node.tagName === "LINK" && /stylesheet/i.test(node.getAttribute("rel") || ""))) {
                sawStylesheet = true;
                continue;
              }
              if (node.tagName === "svg" || node.tagName === "SVG" || !isIgnoredM3Element(node)) {
                m3PendingRoots.add(node);
              }
            }
          }
          if (sawStylesheet) scheduleCssResync();
          if (m3PendingRoots.size > 0) pumpM3Queue();
        });
        if (document.documentElement) {
          m3Observer.observe(document.documentElement, {
            childList: true,
            subtree: true,
          });
        }
      } catch (_) {}
    }

    if (!m3AttrObserver && document.documentElement) {
      try {
        m3AttrObserver = new MutationObserver((mutations) => {
          if (!materialYouState.enabled) return;
          let changed = false;
          for (let i = 0; i < mutations.length; i++) {
            const attr = mutations[i].attributeName;
            if (attr === "class" || attr === "data-theme" || attr === "data-color-mode") {
              changed = true;
              break;
            }
          }
          if (changed && materialYouState.palette) {
            const t = resolvePaletteTokens(materialYouState.palette);
            m3Processed = new WeakMap();
            ensureM3StyleElement(t);
            scheduleM3Scan(document.body);
          }
        });
        m3AttrObserver.observe(document.documentElement, {
          attributes: true,
          attributeFilter: ["class", "data-theme", "data-color-mode"],
        });
        if (document.body) {
          m3AttrObserver.observe(document.body, {
            attributes: true,
            attributeFilter: ["class", "data-theme", "data-color-mode"],
          });
        }
      } catch (_) {}
    }
  }

  function stopM3Observer() {
    if (m3ScanRaf) {
      cancelAnimationFrame(m3ScanRaf);
      m3ScanRaf = 0;
    }
    if (m3CssSyncTimer) {
      clearTimeout(m3CssSyncTimer);
      m3CssSyncTimer = 0;
    }
    m3PendingRoots.clear();
    m3WorkQueue = [];
    if (m3Observer) {
      try { m3Observer.disconnect(); } catch (_) {}
      m3Observer = null;
    }
    if (m3AttrObserver) {
      try { m3AttrObserver.disconnect(); } catch (_) {}
      m3AttrObserver = null;
    }
  }

  function syncM3Caches(enabled, palette) {
    try {
      if (enabled && palette) {
        sessionStorage.setItem(M3_SESSION_CACHE_KEY, JSON.stringify({ enabled: true, palette }));
      } else {
        sessionStorage.removeItem(M3_SESSION_CACHE_KEY);
      }
    } catch (_) {}
    try {
      if (typeof browser !== "undefined" && browser.runtime && browser.runtime.sendMessage) {
        browser.runtime.sendMessage({
          type: "cache_m3",
          enabled: !!enabled,
          palette: enabled ? palette : null,
        }).catch(() => {});
      }
    } catch (_) {}
  }

  function applyMaterialYouTheme(enabled, palette, fromCache) {
    if (isExtensionPage) return;
    materialYouState = { enabled: !!enabled, palette: palette || materialYouState.palette };
    const root = document.documentElement;

    if (!materialYouState.enabled || !materialYouState.palette) {
      stopM3Observer();
      const s1 = document.getElementById(MATERIAL_YOU_STYLE_ID);
      if (s1) s1.remove();
      const s2 = document.getElementById(MATERIAL_YOU_VARS_ID);
      if (s2) s2.remove();
      clearAllM3Marks();
      updateThemeColorMeta(null, false);
      if (root) {
        if (savedColorScheme !== null) {
          root.style.colorScheme = savedColorScheme;
          savedColorScheme = null;
        } else {
          root.style.colorScheme = "";
        }
        root.removeAttribute("data-koma-m3-active");
        root.removeAttribute("data-koma-m3-ready");
      }
      m3PaletteSig = "";
      return;
    }

    const t = resolvePaletteTokens(materialYouState.palette);
    const nextSig = `${t.intensity}|${t.isDark ? "d" : "l"}|${t.surface}|${t.primary}|${t.surfaceContainer}|${t.outlineVariant}`;
    const changed = nextSig !== m3PaletteSig;
    m3PaletteSig = nextSig;

    if (root) {
      if (savedColorScheme === null) savedColorScheme = root.style.colorScheme || "";
      root.style.colorScheme = t.isDark ? "dark" : "light";
      root.setAttribute("data-koma-m3-active", "true");
    }

    if (changed) {
      m3WorkQueue = [];
      m3PendingRoots.clear();
      clearAllM3Marks();
    }
    ensureM3StyleElement(t);
    updateThemeColorMeta(t.surfaceLow, true);
    if (document.body) {
      scheduleM3Scan(document.body);
    }
    startM3Observer();
    if (root && !root.hasAttribute("data-koma-m3-ready")) {
      setTimeout(() => {
        if (materialYouState.enabled && document.documentElement) {
          document.documentElement.setAttribute("data-koma-m3-ready", "true");
        }
      }, 160);
    }
    if (!fromCache) {
      syncM3Caches(true, materialYouState.palette);
    }
  }

  function bootstrapMaterialYouFromCache() {
    if (isExtensionPage) return;
    let appliedSync = false;
    try {
      const raw = sessionStorage.getItem(M3_SESSION_CACHE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        if (parsed && parsed.enabled && parsed.palette) {
          applyMaterialYouTheme(true, parsed.palette, true);
          appliedSync = true;
        }
      }
    } catch (_) {}

    if (!appliedSync) {
      try {
        if (typeof browser !== "undefined" && browser.runtime && browser.runtime.sendMessage) {
          browser.runtime.sendMessage({ type: "get_m3" }).then((cached) => {
            if (m3AuthoritativeFromNative) return;
            if (cached && cached.enabled && cached.palette) {
              applyMaterialYouTheme(true, cached.palette, true);
            }
          }).catch(() => {});
        }
      } catch (_) {}
    }
  }

  function handleCommand(msg) {
    if (!msg || typeof msg !== "object") return;
    switch (msg.cmd) {
      case "set_zoom":
        applyPageZoom(msg.percent);
        break;
      case "set_material_you":
        m3AuthoritativeFromNative = true;
        syncM3Caches(msg.enabled, msg.palette);
        applyMaterialYouTheme(msg.enabled, msg.palette, false);
        break;
      case "snapshot_dom":
        collectDomSnapshot();
        break;
      case "snapshot_storage":
        collectStorageSnapshot();
        break;
      case "toggle_picker":
        setPicker(msg.enabled);
        break;
      case "select_node":
        try {
          const el = document.querySelector(msg.selector);
          if (el) {
            el.scrollIntoView({ block: "center", behavior: "smooth" });
            showOverlayFor(el, 2200);
            safePost({ type: "element_picked", element: inspectElementDetails(el) });
          }
        } catch (_) {}
        break;
      case "edit_style":
        try {
          const el = document.querySelector(msg.selector);
          if (el && msg.prop) {
            const prop = String(msg.prop).trim();
            if (msg.remove || !String(msg.value || "").trim()) {
              el.style.removeProperty(prop);
              safePost({ type: "action_result", message: `Estilo "${prop}" restablecido` });
            } else {
              el.style.setProperty(prop, String(msg.value).trim(), "important");
              safePost({ type: "action_result", message: `${prop}: ${String(msg.value).trim()}` });
            }
            showOverlayFor(el, 1200);
            safePost({ type: "element_picked", element: inspectElementDetails(el) });
          }
        } catch (err) {
          safePost({ type: "action_result", message: `Error CSS: ${err.message}` });
        }
        break;
      case "edit_attr":
        try {
          const el = document.querySelector(msg.selector);
          if (el && msg.name) {
            const name = String(msg.name).trim();
            if (msg.remove) {
              el.removeAttribute(name);
              safePost({ type: "action_result", message: `Atributo "${name}" eliminado` });
            } else {
              el.setAttribute(name, String(msg.value ?? ""));
              safePost({ type: "action_result", message: `Atributo "${name}" actualizado` });
            }
            showOverlayFor(el, 1200);
            safePost({ type: "element_picked", element: inspectElementDetails(el) });
            collectDomSnapshot();
          }
        } catch (err) {
          safePost({ type: "action_result", message: `Error atributo: ${err.message}` });
        }
        break;
      case "edit_text":
        try {
          const el = document.querySelector(msg.selector);
          if (el) {
            el.textContent = String(msg.text ?? "");
            showOverlayFor(el, 1200);
            safePost({ type: "element_picked", element: inspectElementDetails(el) });
            safePost({ type: "action_result", message: "Texto actualizado" });
            collectDomSnapshot();
          }
        } catch (err) {
          safePost({ type: "action_result", message: `Error texto: ${err.message}` });
        }
        break;
      case "edit_html":
        try {
          const el = document.querySelector(msg.selector);
          if (el && el.parentNode && typeof msg.outerHtml === "string") {
            const tpl = document.createElement("template");
            tpl.innerHTML = msg.outerHtml.trim();
            const replacement = tpl.content.firstElementChild;
            if (replacement) {
              el.replaceWith(replacement);
              showOverlayFor(replacement, 1400);
              safePost({ type: "element_picked", element: inspectElementDetails(replacement) });
              safePost({ type: "action_result", message: "HTML aplicado" });
              collectDomSnapshot();
            } else {
              safePost({ type: "action_result", message: "HTML inválido: se esperaba un elemento" });
            }
          }
        } catch (err) {
          safePost({ type: "action_result", message: `Error HTML: ${err.message}` });
        }
        break;
      case "toggle_hide_node":
        try {
          const el = document.querySelector(msg.selector);
          if (el) {
            if (el.hasAttribute("data-koma-hidden")) {
              const prev = el.getAttribute("data-koma-prev-display") || "";
              el.removeAttribute("data-koma-hidden");
              el.removeAttribute("data-koma-prev-display");
              if (prev) el.style.display = prev;
              else el.style.removeProperty("display");
              showOverlayFor(el, 1200);
              safePost({ type: "action_result", message: "Elemento visible" });
            } else {
              el.setAttribute("data-koma-prev-display", el.style.display || "");
              el.setAttribute("data-koma-hidden", "1");
              el.style.setProperty("display", "none", "important");
              hideOverlay();
              safePost({ type: "action_result", message: "Elemento oculto" });
            }
            safePost({ type: "element_picked", element: inspectElementDetails(el) });
          }
        } catch (err) {
          safePost({ type: "action_result", message: `Error: ${err.message}` });
        }
        break;
      case "duplicate_node":
        try {
          const el = document.querySelector(msg.selector);
          if (el && el.parentNode) {
            const clone = el.cloneNode(true);
            if (clone.id) clone.removeAttribute("id");
            el.parentNode.insertBefore(clone, el.nextSibling);
            clone.scrollIntoView({ block: "center", behavior: "smooth" });
            showOverlayFor(clone, 1400);
            safePost({ type: "element_picked", element: inspectElementDetails(clone) });
            safePost({ type: "action_result", message: "Elemento duplicado" });
            collectDomSnapshot();
          }
        } catch (err) {
          safePost({ type: "action_result", message: `Error duplicar: ${err.message}` });
        }
        break;
      case "delete_node":
        try {
          const el = document.querySelector(msg.selector);
          if (el && el !== document.documentElement && el !== document.body) {
            el.remove();
            hideOverlay();
            safePost({ type: "element_deleted" });
            safePost({ type: "action_result", message: "Elemento eliminado" });
            collectDomSnapshot();
          }
        } catch (err) {
          safePost({ type: "action_result", message: `Error eliminar: ${err.message}` });
        }
        break;
      case "set_design_mode":
        try {
          const on = !!msg.enabled;
          document.designMode = on ? "on" : "off";
          safePost({ type: "design_mode_state", enabled: document.designMode === "on" });
          safePost({
            type: "action_result",
            message: on ? "Edición directa activada: toca cualquier texto" : "Edición directa desactivada",
          });
        } catch (_) {}
        break;
      case "set_storage_key":
        try {
          const k = String(msg.key || "");
          const v = String(msg.value ?? "");
          if (k) {
            if (msg.scope === "local") localStorage.setItem(k, v);
            else if (msg.scope === "session") sessionStorage.setItem(k, v);
            else if (msg.scope === "cookie") document.cookie = `${encodeURIComponent(k)}=${encodeURIComponent(v)}; path=/`;
            safePost({ type: "action_result", message: `Guardado "${k}"` });
            collectStorageSnapshot();
          }
        } catch (err) {
          safePost({ type: "action_result", message: `Error al guardar: ${err.message}` });
        }
        break;
      case "clear_storage_key":
        try {
          if (msg.scope === "local") localStorage.removeItem(msg.key);
          else if (msg.scope === "session") sessionStorage.removeItem(msg.key);
          else if (msg.scope === "cookie") {
            document.cookie = `${msg.key}=; max-age=0; path=/`;
          }
          safePost({ type: "action_result", message: `Eliminado "${msg.key}"` });
          collectStorageSnapshot();
        } catch (_) {}
        break;
      case "eval_js":
        try {
          const res = (0, eval)(msg.code);
          safePost({
            type: "console",
            level: "result",
            text: formatValue(res),
            ts: Date.now(),
          });
        } catch (err) {
          safePost({
            type: "console",
            level: "error",
            text: formatValue(err),
            ts: Date.now(),
          });
        }
        break;
      case "collect_translate_nodes":
        collectTranslateNodes(String(msg.reqId || ""));
        break;
      case "apply_translations":
        applyTranslatedNodes(Array.isArray(msg.items) ? msg.items : []);
        break;
      case "restore_translations":
        restoreTranslatedNodes();
        break;
      case "set_tab_muted":
        applyTabMute(!!msg.muted);
        break;
      case "extract_brand_color":
        lastSentBrandColor = null;
        sendBrandColorInfo();
        break;
      case "ping":
        safePost({ type: "pong" });
        break;
    }
  }

  let komaTranslateMap = new Map();
  let komaTranslateSeq = 1;

  function isSkippedTranslationParent(el) {
    if (!el || el.nodeType !== 1) return true;
    const tag = el.tagName;
    if (
      tag === "SCRIPT" ||
      tag === "STYLE" ||
      tag === "NOSCRIPT" ||
      tag === "CODE" ||
      tag === "PRE" ||
      tag === "TEXTAREA" ||
      tag === "INPUT" ||
      tag === "SELECT" ||
      tag === "OPTION" ||
      tag === "SVG" ||
      tag === "svg"
    ) {
      return true;
    }
    if (el.closest('[data-koma-inspector="true"], [contenteditable="true"], code, pre, script, style, svg')) {
      return true;
    }
    return false;
  }

  function collectTranslateNodes(reqId) {
    try {
      if (!document.body) {
        safePost({ type: "translate_nodes", reqId, nodes: [] });
        return;
      }
      const existingByNode = new WeakMap();
      komaTranslateMap.forEach((entry, id) => {
        if (entry && entry.node) existingByNode.set(entry.node, id);
      });

      const walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, null);
      const collected = [];
      let cur;
      while ((cur = walker.nextNode()) !== null && collected.length < 180) {
        const parent = cur.parentElement;
        if (!parent || isSkippedTranslationParent(parent)) continue;
        const raw = cur.nodeValue || "";
        const trimmed = raw.trim();
        if (trimmed.length < 2 || trimmed.length > 420) continue;
        if (!/[A-Za-zÀ-ÿ\u0400-\u04FF\u0600-\u06FF\u4E00-\u9FFF\u3040-\u30FF]/.test(trimmed)) continue;

        let id = existingByNode.get(cur);
        let original = raw;
        if (!id) {
          id = `tr_${komaTranslateSeq++}`;
          const leadMatch = raw.match(/^\s*/);
          const tailMatch = raw.match(/\s*$/);
          komaTranslateMap.set(id, {
            node: cur,
            orig: raw,
            lead: leadMatch ? leadMatch[0] : "",
            tail: tailMatch ? tailMatch[0] : "",
          });
        } else {
          const entry = komaTranslateMap.get(id);
          if (entry) original = entry.orig;
        }
        collected.push({ id, text: original.trim() });
      }
      safePost({ type: "translate_nodes", reqId, nodes: collected });
    } catch (_) {
      safePost({ type: "translate_nodes", reqId, nodes: [] });
    }
  }

  function applyTranslatedNodes(items) {
    try {
      let applied = 0;
      for (let i = 0; i < items.length; i++) {
        const item = items[i];
        if (!item || !item.id) continue;
        const entry = komaTranslateMap.get(item.id);
        if (!entry || !entry.node || !entry.node.isConnected) continue;
        const translatedText = String(item.text || "").trim();
        if (translatedText) {
          entry.node.nodeValue = `${entry.lead}${translatedText}${entry.tail}`;
          applied++;
        }
      }
      safePost({ type: "action_result", message: `Página traducida (${applied} bloques)` });
    } catch (_) {}
  }

  function restoreTranslatedNodes() {
    try {
      komaTranslateMap.forEach((entry) => {
        if (entry && entry.node && entry.node.isConnected) {
          entry.node.nodeValue = entry.orig;
        }
      });
    } catch (_) {}
  }

  let komaTabMuted = false;

  function applyTabMute(muted) {
    komaTabMuted = !!muted;
    try {
      const media = document.querySelectorAll("video, audio");
      for (let i = 0; i < media.length; i++) {
        media[i].muted = komaTabMuted;
      }
    } catch (_) {}
    reportMediaState();
  }

  function reportMediaState() {
    try {
      const media = document.querySelectorAll("video, audio");
      let playingAudio = false;
      let playingVideo = false;
      for (let i = 0; i < media.length; i++) {
        const m = media[i];
        if (komaTabMuted && !m.muted) {
          m.muted = true;
        }
        const active = !m.paused && !m.ended && m.readyState >= 2;
        if (active) {
          if (!m.muted) playingAudio = true;
          if (m.tagName === "VIDEO") playingVideo = true;
        }
      }
      safePost({
        type: "media_state",
        playingAudio,
        playingVideo,
        muted: komaTabMuted,
      });
    } catch (_) {}
  }

  ["play", "playing", "pause", "ended", "volumechange", "loadedmetadata"].forEach((evtName) => {
    document.addEventListener(
      evtName,
      (e) => {
        const target = e.target;
        if (target && (target.tagName === "VIDEO" || target.tagName === "AUDIO")) {
          if (komaTabMuted && !target.muted) target.muted = true;
          reportMediaState();
        }
      },
      true,
    );
  });

  function parseCssColorToRgb(str) {
    if (!str || str === "transparent" || str === "none") return null;
    const s = String(str).trim().toLowerCase();
    const hexMatch = s.match(/^#([0-9a-f]{3}|[0-9a-f]{6})$/);
    if (hexMatch) {
      let h = hexMatch[1];
      if (h.length === 3) h = h[0] + h[0] + h[1] + h[1] + h[2] + h[2];
      return {
        r: parseInt(h.slice(0, 2), 16),
        g: parseInt(h.slice(2, 4), 16),
        b: parseInt(h.slice(4, 6), 16),
        a: 1,
      };
    }
    const rgbMatch = s.match(/^rgba?\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)(?:\s*[,/]\s*([0-9.]+))?\s*\)$/);
    if (rgbMatch) {
      return {
        r: Number(rgbMatch[1]),
        g: Number(rgbMatch[2]),
        b: Number(rgbMatch[3]),
        a: rgbMatch[4] !== undefined ? Number(rgbMatch[4]) : 1,
      };
    }
    return null;
  }

  function colorChroma(rgb) {
    if (!rgb || rgb.a < 0.4) return 0;
    const max = Math.max(rgb.r, rgb.g, rgb.b);
    const min = Math.min(rgb.r, rgb.g, rgb.b);
    return max - min;
  }

  function rgbToArgbInt(rgb) {
    return ((0xFF << 24) | ((rgb.r & 0xFF) << 16) | ((rgb.g & 0xFF) << 8) | (rgb.b & 0xFF)) >>> 0;
  }

  let lastSentBrandColor = null;

  function sendBrandColorInfo() {
    if (isExtensionPage) return;
    try {
      let chosen = null;
      const metaTheme = document.querySelector('meta[name="theme-color"]:not([data-koma-m3-meta])');
      if (metaTheme) {
        const c = parseCssColorToRgb(metaTheme.getAttribute("content"));
        if (c && colorChroma(c) >= 18) chosen = c;
      }
      if (!chosen) {
        const selectors = [
          "header",
          '[role="banner"]',
          "nav",
          ".navbar",
          ".topbar",
          "a[class*='btn'], button[class*='primary'], button[type='submit']",
        ];
        for (let i = 0; i < selectors.length; i++) {
          const el = document.querySelector(selectors[i]);
          if (!el) continue;
          const bg = parseCssColorToRgb(getComputedStyle(el).backgroundColor);
          if (bg && colorChroma(bg) >= 24) {
            chosen = bg;
            break;
          }
        }
      }
      const nextVal = chosen ? rgbToArgbInt(chosen) : 0;
      if (nextVal !== lastSentBrandColor) {
        lastSentBrandColor = nextVal;
        safePost({ type: "brand_color", argb: nextVal > 0 ? nextVal : null });
      }
    } catch (_) {}
  }

  function flushBufferedResources() {
    try {
      const entries = performance.getEntriesByType("resource") || [];
      entries.slice(-80).forEach((entry) => {
        safePost({
          type: "network",
          url: String(entry.name || "").slice(0, 300),
          initiator: String(entry.initiatorType || "other"),
          durationMs: Math.round(entry.duration || 0),
          sizeBytes: Math.round(entry.transferSize || entry.encodedBodySize || 0),
          status: entry.responseStatus || 0,
        });
      });
    } catch (_) {}
  }

  function flushBufferedLogs() {
    while (bufferedLogs.length > 0 && port) {
      const next = bufferedLogs.shift();
      if (!safePost(next)) {
        bufferedLogs.unshift(next);
        break;
      }
    }
  }

  let lastSentFavicon = "";

  function sendFaviconInfo() {
    try {
      const iconEl = document.querySelector(
        'link[rel="apple-touch-icon"], link[rel="icon"][sizes], link[rel~="icon"], link[rel="shortcut icon"]'
      );
      const href = iconEl?.href || (location.origin && location.origin !== "null" ? `${location.origin}/favicon.ico` : "");
      if (href && href !== lastSentFavicon) {
        lastSentFavicon = href;
        safePost({ type: "favicon", url: href });
      }
    } catch (_) {}
  }

  function scheduleReconnect() {
    if (isUnloading || port || reconnectTimer) return;
    const delay = Math.min(2500, 250 + connectAttempts * 300);
    connectAttempts = Math.min(connectAttempts + 1, 10);
    reconnectTimer = setTimeout(() => {
      reconnectTimer = null;
      connect();
    }, delay);
  }

  function connect() {
    if (isUnloading || port) return;
    try {
      if (typeof browser === "undefined" || !browser.runtime || !browser.runtime.connectNative) {
        scheduleReconnect();
        return;
      }
      const p = browser.runtime.connectNative("koma_inspector");
      port = p;
      connectAttempts = 0;
      p.onMessage.addListener(handleCommand);
      p.onDisconnect.addListener(() => {
        if (port === p) {
          port = null;
          scheduleReconnect();
        }
      });
      safePost({ type: "hello", url: location.href, readyState: document.readyState || "" });
      sendFaviconInfo();
      sendBrandColorInfo();
      flushBufferedLogs();
      if (document.readyState === "interactive" || document.readyState === "complete") {
        collectDomSnapshot();
        collectStorageSnapshot();
        flushBufferedResources();
        reportMediaState();
      }
    } catch (_) {
      port = null;
      scheduleReconnect();
    }
  }

  document.addEventListener("DOMContentLoaded", () => {
    if (currentZoomPercent !== 100) applyPageZoom(currentZoomPercent);
    if (materialYouState.enabled) applyMaterialYouTheme(true, materialYouState.palette, true);
    sendFaviconInfo();
    sendBrandColorInfo();
    if (port) {
      collectDomSnapshot();
      collectStorageSnapshot();
      flushBufferedResources();
      reportMediaState();
    } else {
      connectAttempts = 0;
      connect();
    }
  });

  window.addEventListener("load", () => {
    if (currentZoomPercent !== 100) applyPageZoom(currentZoomPercent);
    if (materialYouState.enabled && materialYouState.palette) {
      ensureM3StyleElement(resolvePaletteTokens(materialYouState.palette));
      scheduleM3Scan();
    }
    sendFaviconInfo();
    sendBrandColorInfo();
    reportMediaState();
    if (!port) {
      connectAttempts = 0;
      connect();
    } else {
      collectDomSnapshot();
      flushBufferedResources();
    }
  });

  window.addEventListener("pageshow", () => {
    isUnloading = false;
    if (materialYouState.enabled) scheduleM3Scan();
    sendBrandColorInfo();
    if (!port) {
      connectAttempts = 0;
      connect();
    }
  });

  window.addEventListener("pagehide", () => {
    isUnloading = true;
    stopM3Observer();
    if (reconnectTimer) {
      clearTimeout(reconnectTimer);
      reconnectTimer = null;
    }
  });

  document.addEventListener("visibilitychange", () => {
    if (!document.hidden && !port) {
      connectAttempts = 0;
      connect();
    }
  });

  bootstrapMaterialYouFromCache();
  connect();
})();
