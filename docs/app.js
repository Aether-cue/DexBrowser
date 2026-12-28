(function () {
  "use strict";

  var root = document.documentElement;
  var body = document.body;

  // 1. Dynamic repository URLs
  var host = window.location.hostname || "";
  var pathParts = (window.location.pathname || "/").split("/").filter(Boolean);
  var repoUrl = "https://github.com/Aether-cue/DexBrowser";
  if (host.endsWith(".github.io") && pathParts.length > 0) {
    repoUrl = "https://github.com/" + host.split(".")[0] + "/" + pathParts[0];
  }
  var releasesUrl = repoUrl + "/releases";
  var actionsUrl = repoUrl + "/actions/workflows/android-build.yml";
  var rfpUrl = "https://gitlab.com/fdroid/rfp/-/work_items/5168";

  document.querySelectorAll("[data-repo-link]").forEach(function (el) {
    el.href = repoUrl;
  });
  document.querySelectorAll("[data-releases-link]").forEach(function (el) {
    el.href = releasesUrl;
  });
  document.querySelectorAll("[data-actions-link]").forEach(function (el) {
    el.href = actionsUrl;
  });
  document.querySelectorAll("[data-rfp-link]").forEach(function (el) {
    el.href = rfpUrl;
  });
  document.querySelectorAll("[data-repo-path]").forEach(function (el) {
    var rel = el.getAttribute("data-repo-path") || "";
    el.href = repoUrl + "/blob/main/" + rel;
  });
  document.querySelectorAll("[data-repo-tree]").forEach(function (el) {
    var rel = el.getAttribute("data-repo-tree") || "";
    el.href = repoUrl + "/tree/main/" + rel;
  });

  // Live date label for New Tab pages (matches app screenshots)
  (function updateLiveDate() {
    var dateEls = document.querySelectorAll("[data-live-date]");
    if (!dateEls.length) return;
    try {
      var label = new Date().toLocaleDateString("en-US", { weekday: "long", month: "long", day: "numeric" });
      dateEls.forEach(function (el) { el.textContent = label; });
    } catch (e) {
      // keep fallback text
    }
  })();

  // 2. Theme (Light / Dark) & Material You Accent
  var savedTheme = "";
  var savedAccent = "indigo";
  var savedMode = "";
  try {
    savedTheme = window.localStorage.getItem("dexbrowser_page_theme") || "";
    savedAccent = window.localStorage.getItem("dexbrowser_page_accent") || "indigo";
    savedMode = window.localStorage.getItem("dexbrowser_site_mode") || "";
  } catch (e) {
    // Ignore storage restrictions
  }

  function currentTheme() {
    var attr = root.getAttribute("data-theme");
    if (attr === "dark" || attr === "light") return attr;
    return window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches
      ? "dark"
      : "light";
  }

  function applyTheme(theme) {
    root.setAttribute("data-theme", theme);
    try {
      window.localStorage.setItem("dexbrowser_page_theme", theme);
    } catch (e) {
      // ignore
    }
    var isDark = theme === "dark";
    var themeMeta = document.querySelector('meta[name="theme-color"]');
    if (themeMeta) themeMeta.setAttribute("content", isDark ? "#0d111a" : "#eef2fc");
    document.querySelectorAll("[data-theme-toggle]").forEach(function (btn) {
      btn.setAttribute("aria-label", isDark ? "Switch to light theme" : "Switch to dark theme");
      btn.setAttribute("title", isDark ? "Light theme" : "Dark theme");
    });
    document.querySelectorAll("[data-set-theme]").forEach(function (btn) {
      btn.setAttribute("aria-pressed", btn.getAttribute("data-set-theme") === theme ? "true" : "false");
    });
  }

  applyTheme(savedTheme === "dark" || savedTheme === "light" ? savedTheme : currentTheme());

  document.querySelectorAll("[data-theme-toggle]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      applyTheme(currentTheme() === "dark" ? "light" : "dark");
    });
  });
  document.querySelectorAll("[data-set-theme]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      applyTheme(btn.getAttribute("data-set-theme"));
    });
  });

  function applyAccent(accent) {
    var valid = ["indigo", "violet", "teal", "rose"];
    var chosen = valid.indexOf(accent) >= 0 ? accent : "indigo";
    root.setAttribute("data-accent", chosen);
    try {
      window.localStorage.setItem("dexbrowser_page_accent", chosen);
    } catch (e) {
      // ignore
    }
    document.querySelectorAll("[data-set-accent]").forEach(function (btn) {
      btn.setAttribute("aria-pressed", btn.getAttribute("data-set-accent") === chosen ? "true" : "false");
    });
  }
  applyAccent(savedAccent);
  document.querySelectorAll("[data-set-accent]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      applyAccent(btn.getAttribute("data-set-accent"));
    });
  });

  // 3. Full-site Mode Switch with smooth entrance animation
  var activeSiteMode = savedMode === "desktop" || savedMode === "browser" ? savedMode : "browser";

  function playEnterAnimation(el) {
    if (!el) return;
    el.classList.remove("mode-entering");
    void el.offsetWidth;
    el.classList.add("mode-entering");
    window.setTimeout(function () {
      el.classList.remove("mode-entering");
    }, 360);
  }

  function applySiteMode(mode, shouldScrollTop, skipAnim) {
    activeSiteMode = mode === "desktop" ? "desktop" : "browser";
    body.setAttribute("data-site-mode", activeSiteMode);
    var browserView = document.getElementById("browserModeView");
    var desktopView = document.getElementById("desktopModeView");
    if (browserView) browserView.hidden = activeSiteMode !== "browser";
    if (desktopView) desktopView.hidden = activeSiteMode !== "desktop";
    try {
      window.localStorage.setItem("dexbrowser_site_mode", activeSiteMode);
    } catch (e) {
      // ignore
    }
    document.querySelectorAll("[data-set-site-mode]").forEach(function (btn) {
      var match = btn.getAttribute("data-set-site-mode") === activeSiteMode;
      btn.setAttribute("aria-pressed", match ? "true" : "false");
      btn.classList.toggle("active", match);
    });
    if (activeSiteMode === "desktop") {
      closeBrowserPopovers();
      if (!skipAnim) playEnterAnimation(desktopView);
      renderTaskbar();
      if (desktopState.order.length === 0) {
        openWindow("browser");
      } else {
        desktopState.order.forEach(function (id) {
          var w = getWinEl(id);
          if (w && !desktopState.minimized[id]) applyWindowBounds(w, id, false);
        });
      }
    } else {
      closeDesktopPopovers();
      if (!skipAnim) playEnterAnimation(browserView);
      if (shouldScrollTop) window.scrollTo({ top: 0, behavior: "smooth" });
    }
  }

  document.querySelectorAll("[data-set-site-mode]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      applySiteMode(btn.getAttribute("data-set-site-mode"), true, false);
    });
  });

  document.querySelectorAll("[data-open-desktop-app]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      var appId = btn.getAttribute("data-open-desktop-app");
      var storeTab = btn.getAttribute("data-store-open-tab");
      applySiteMode("desktop", false, false);
      if (appId) openWindow(appId);
      if (appId === "store" && storeTab) setStoreTab(storeTab);
    });
  });

  // 4. Browser Mode: address bar, section jump, popovers & scroll reveals
  var browserTabsBtn = document.getElementById("browserTabsBtn");
  var browserTabsPopover = document.getElementById("browserTabsPopover");
  var browserMenuBtn = document.getElementById("browserMenuBtn");
  var browserMenuPopover = document.getElementById("browserMenuPopover");
  var browserAddrLabel = document.getElementById("browserAddrText");
  var browserJumpInput = document.getElementById("browserJumpInput");
  var browserJumpForm = document.getElementById("browserJumpForm");
  var browserBackBtn = document.getElementById("browserBackBtn");
  var browserFwdBtn = document.getElementById("browserFwdBtn");
  var browserReloadBtn = document.getElementById("browserReloadBtn");

  var sectionRoutes = [
    { id: "inicio", path: "aether-cue.github.io/DexBrowser/", label: "Home" },
    { id: "capturas", path: "aether-cue.github.io/DexBrowser/#screenshots", label: "Screenshots" },
    { id: "iconos", path: "aether-cue.github.io/DexBrowser/#icons", label: "Adaptive Icons" },
    { id: "funciones", path: "aether-cue.github.io/DexBrowser/#features", label: "Features" },
    { id: "instalar", path: "aether-cue.github.io/DexBrowser/#install", label: "Install & Build" },
    { id: "privacidad", path: "aether-cue.github.io/DexBrowser/#privacy", label: "Privacy & Permissions" }
  ];
  var navHistory = ["inicio"];
  var navHistoryIdx = 0;

  function closeBrowserPopovers() {
    if (browserTabsPopover) browserTabsPopover.hidden = true;
    if (browserMenuPopover) browserMenuPopover.hidden = true;
  }

  function updateBrowserAddress(sectionId) {
    if (!browserAddrLabel) return;
    var route = sectionRoutes.find(function (r) { return r.id === sectionId; }) || sectionRoutes[0];
    browserAddrLabel.textContent = route.path;
  }

  function jumpToSection(sectionId, pushHistory) {
    var target = document.getElementById(sectionId);
    if (!target) return;
    closeBrowserPopovers();
    target.scrollIntoView({ behavior: "smooth", block: "start" });
    updateBrowserAddress(sectionId);
    if (pushHistory && navHistory[navHistoryIdx] !== sectionId) {
      navHistory = navHistory.slice(0, navHistoryIdx + 1);
      navHistory.push(sectionId);
      navHistoryIdx = navHistory.length - 1;
    }
  }

  document.querySelectorAll("[data-jump-section]").forEach(function (el) {
    el.addEventListener("click", function (ev) {
      var id = el.getAttribute("data-jump-section");
      if (id) {
        ev.preventDefault();
        jumpToSection(id, true);
      }
    });
  });

  if (browserTabsBtn && browserTabsPopover) {
    browserTabsBtn.addEventListener("click", function (ev) {
      ev.stopPropagation();
      var willShow = browserTabsPopover.hidden;
      closeBrowserPopovers();
      browserTabsPopover.hidden = !willShow;
    });
  }
  if (browserMenuBtn && browserMenuPopover) {
    browserMenuBtn.addEventListener("click", function (ev) {
      ev.stopPropagation();
      var willShow = browserMenuPopover.hidden;
      closeBrowserPopovers();
      browserMenuPopover.hidden = !willShow;
    });
  }
  if (browserBackBtn) {
    browserBackBtn.addEventListener("click", function () {
      if (navHistoryIdx > 0) {
        navHistoryIdx -= 1;
        jumpToSection(navHistory[navHistoryIdx], false);
      } else {
        jumpToSection("inicio", false);
      }
    });
  }
  if (browserFwdBtn) {
    browserFwdBtn.addEventListener("click", function () {
      if (navHistoryIdx < navHistory.length - 1) {
        navHistoryIdx += 1;
        jumpToSection(navHistory[navHistoryIdx], false);
      }
    });
  }
  if (browserReloadBtn) {
    browserReloadBtn.addEventListener("click", function () {
      browserReloadBtn.classList.remove("is-spinning");
      void browserReloadBtn.offsetWidth;
      browserReloadBtn.classList.add("is-spinning");
    });
  }

  if (browserJumpForm && browserJumpInput) {
    browserJumpForm.addEventListener("submit", function (ev) {
      ev.preventDefault();
      var q = browserJumpInput.value.trim().toLowerCase();
      if (!q) return;
      if (q.indexOf("desk") >= 0 || q.indexOf("dex") >= 0 || q.indexOf("pc") >= 0 || q.indexOf("ordenador") >= 0 || q.indexOf("escritorio") >= 0) {
        applySiteMode("desktop", false, false);
        browserJumpInput.value = "";
        return;
      }
      if (q.indexOf("git") >= 0 || q.indexOf("code") >= 0 || q.indexOf("source") >= 0) {
        window.open(repoUrl, "_blank", "noopener");
        return;
      }
      if (q.indexOf("shot") >= 0 || q.indexOf("capt") >= 0 || q.indexOf("img") >= 0 || q.indexOf("screen") >= 0) {
        jumpToSection("capturas", true);
      } else if (q.indexOf("icon") >= 0 || q.indexOf("logo") >= 0) {
        jumpToSection("iconos", true);
      } else if (q.indexOf("feat") >= 0 || q.indexOf("ext") >= 0 || q.indexOf("addon") >= 0 || q.indexOf("func") >= 0) {
        jumpToSection("funciones", true);
      } else if (q.indexOf("inst") >= 0 || q.indexOf("apk") >= 0 || q.indexOf("down") >= 0 || q.indexOf("build") >= 0 || q.indexOf("grad") >= 0) {
        jumpToSection("instalar", true);
      } else if (q.indexOf("priv") >= 0 || q.indexOf("perm") >= 0 || q.indexOf("data") >= 0 || q.indexOf("secur") >= 0) {
        jumpToSection("privacidad", true);
      } else if (q.indexOf("store") >= 0) {
        applySiteMode("desktop", false, false);
        openWindow("store");
      } else {
        jumpToSection("capturas", true);
      }
      browserJumpInput.value = "";
    });
  }

  // IntersectionObserver for address bar & smooth section/card reveal
  if ("IntersectionObserver" in window) {
    var addrIo = new IntersectionObserver(function (entries) {
      if (activeSiteMode !== "browser") return;
      entries.forEach(function (entry) {
        if (entry.isIntersecting && entry.target.id) {
          updateBrowserAddress(entry.target.id);
        }
      });
    }, { rootMargin: "-25% 0px -60% 0px", threshold: 0 });
    sectionRoutes.forEach(function (r) {
      var el = document.getElementById(r.id);
      if (el) addrIo.observe(el);
    });

    var revealTargets = document.querySelectorAll(
      "#browserModeView .section-head, #browserModeView .shot-card, #browserModeView .feature-row, #browserModeView .panel, #browserModeView .logo-card, #browserModeView .launcher-sim, #browserModeView .spec-table"
    );
    var revealIo = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (entry.isIntersecting) {
          entry.target.classList.add("is-revealed");
          revealIo.unobserve(entry.target);
        }
      });
    }, { rootMargin: "0px 0px -6% 0px", threshold: 0.05 });

    revealTargets.forEach(function (el, idx) {
      el.classList.add("reveal-ready");
      el.style.setProperty("--reveal-delay", ((idx % 4) * 45) + "ms");
      revealIo.observe(el);
    });
  }

  // 5. Dex Desktop Mode: Smooth Drag, 8-Way Resize, Snap Preview & Animated Lifecycle
  var desktopAppsMeta = {
    browser: { title: "New tab", icon: "globe" },
    store: { title: "Dex Store", icon: "store" },
    files: { title: "Files", icon: "folder" },
    screenshots: { title: "Screenshots", icon: "image" },
    icons: { title: "Icons", icon: "sparkles" },
    settings: { title: "Settings", icon: "settings" }
  };

  var defaultWindowRects = {
    browser: { x: 118, y: 26, w: 690, h: 465 },
    store: { x: 204, y: 58, w: 660, h: 440 },
    files: { x: 148, y: 74, w: 600, h: 420 },
    screenshots: { x: 168, y: 42, w: 720, h: 455 },
    icons: { x: 220, y: 82, w: 590, h: 410 },
    settings: { x: 248, y: 52, w: 620, h: 430 }
  };

  var MIN_WIN_W = 320;
  var MIN_WIN_H = 230;
  var SNAP_MARGIN = 26;
  var WIN_PAD = 10;

  var desktopState = {
    order: [],
    focused: null,
    minimized: {},
    maximized: {},
    snapped: {},
    zTop: 10
  };

  var windowTimers = {};
  var desktopSurface = document.getElementById("desktopSurface");
  var snapGhost = document.getElementById("dexSnapGhost");
  var taskbarWindows = document.getElementById("taskbarWindows");
  var taskbarSpaceCount = document.getElementById("taskbarSpaceCount");
  var startBtn = document.getElementById("dexStartBtn");
  var startPopup = document.getElementById("dexStartPopup");
  var extBtn = document.getElementById("dexExtBtn");
  var extPopup = document.getElementById("dexExtPopup");
  var arrangeBtn = document.getElementById("dexArrangeBtn");
  var showDesktopBtn = document.getElementById("dexShowDesktopBtn");
  var startSearchInput = document.getElementById("dexStartSearch");
  var dexClockEl = document.getElementById("dexClock");

  function getWinEl(id) {
    return document.getElementById("win-" + id);
  }

  function clearWinTimer(id) {
    if (windowTimers[id]) {
      window.clearTimeout(windowTimers[id]);
      delete windowTimers[id];
    }
  }

  function isMobileDesktop() {
    return window.innerWidth <= 760;
  }

  function closeDesktopPopovers() {
    if (startPopup) startPopup.hidden = true;
    if (extPopup) extPopup.hidden = true;
    if (startBtn) startBtn.setAttribute("aria-expanded", "false");
    if (extBtn) extBtn.setAttribute("aria-expanded", "false");
  }

  function getSavedRect(winEl, id) {
    var fallback = defaultWindowRects[id] || { x: 140, y: 40, w: 620, h: 420 };
    var x = parseFloat(winEl.getAttribute("data-x"));
    var y = parseFloat(winEl.getAttribute("data-y"));
    var w = parseFloat(winEl.getAttribute("data-w"));
    var h = parseFloat(winEl.getAttribute("data-h"));
    return {
      x: isNaN(x) ? fallback.x : x,
      y: isNaN(y) ? fallback.y : y,
      w: isNaN(w) ? fallback.w : w,
      h: isNaN(h) ? fallback.h : h
    };
  }

  function saveRect(winEl, x, y, w, h) {
    winEl.setAttribute("data-x", String(Math.round(x)));
    winEl.setAttribute("data-y", String(Math.round(y)));
    winEl.setAttribute("data-w", String(Math.round(w)));
    winEl.setAttribute("data-h", String(Math.round(h)));
  }

  function getSnapRect(mode) {
    if (!desktopSurface) return null;
    var sw = desktopSurface.clientWidth;
    var sh = desktopSurface.clientHeight;
    if (mode === "max") {
      return { x: WIN_PAD, y: WIN_PAD, w: Math.max(MIN_WIN_W, sw - WIN_PAD * 2), h: Math.max(MIN_WIN_H, sh - WIN_PAD * 2) };
    }
    if (mode === "left") {
      var hw = Math.max(MIN_WIN_W, Math.floor((sw - WIN_PAD * 3) / 2));
      return { x: WIN_PAD, y: WIN_PAD, w: hw, h: Math.max(MIN_WIN_H, sh - WIN_PAD * 2) };
    }
    if (mode === "right") {
      var rw = Math.max(MIN_WIN_W, Math.floor((sw - WIN_PAD * 3) / 2));
      return { x: sw - rw - WIN_PAD, y: WIN_PAD, w: rw, h: Math.max(MIN_WIN_H, sh - WIN_PAD * 2) };
    }
    return null;
  }

  function showSnapGhost(mode) {
    if (!snapGhost || !mode) {
      if (snapGhost) snapGhost.hidden = true;
      return;
    }
    var r = getSnapRect(mode);
    if (!r) return;
    snapGhost.style.left = r.x + "px";
    snapGhost.style.top = r.y + "px";
    snapGhost.style.width = r.w + "px";
    snapGhost.style.height = r.h + "px";
    snapGhost.hidden = false;
  }

  function hideSnapGhost() {
    if (snapGhost) snapGhost.hidden = true;
  }

  function animateGeometry(winEl) {
    winEl.classList.add("win-animating");
    window.setTimeout(function () {
      winEl.classList.remove("win-animating");
    }, 280);
  }

  function applyWindowBounds(winEl, id, animate) {
    if (!desktopSurface || !winEl) return;
    if (isMobileDesktop()) {
      winEl.style.left = "";
      winEl.style.top = "";
      winEl.style.width = "";
      winEl.style.height = "";
      return;
    }
    if (animate) animateGeometry(winEl);
    var sw = desktopSurface.clientWidth;
    var sh = desktopSurface.clientHeight;
    if (desktopState.maximized[id]) {
      var mr = getSnapRect("max");
      winEl.style.left = mr.x + "px";
      winEl.style.top = mr.y + "px";
      winEl.style.width = mr.w + "px";
      winEl.style.height = mr.h + "px";
      winEl.classList.add("is-maximized");
      return;
    }
    winEl.classList.remove("is-maximized");
    if (desktopState.snapped[id]) {
      var sr = getSnapRect(desktopState.snapped[id]);
      if (sr) {
        winEl.style.left = sr.x + "px";
        winEl.style.top = sr.y + "px";
        winEl.style.width = sr.w + "px";
        winEl.style.height = sr.h + "px";
        winEl.classList.add("is-snapped");
        return;
      }
    }
    winEl.classList.remove("is-snapped");
    var r = getSavedRect(winEl, id);
    var w = Math.max(Math.min(MIN_WIN_W, sw - 20), Math.min(r.w, Math.max(MIN_WIN_W, sw - 24)));
    var h = Math.max(Math.min(MIN_WIN_H, sh - 20), Math.min(r.h, Math.max(MIN_WIN_H, sh - 20)));
    var x = Math.max(0, Math.min(r.x, Math.max(0, sw - Math.min(w, 120))));
    var y = Math.max(0, Math.min(r.y, Math.max(0, sh - 46)));
    winEl.style.left = x + "px";
    winEl.style.top = y + "px";
    winEl.style.width = w + "px";
    winEl.style.height = h + "px";
  }

  function focusWindow(id) {
    var winEl = getWinEl(id);
    if (!winEl) return;
    clearWinTimer(id);
    winEl.classList.remove("win-closing", "win-minimizing");
    desktopState.zTop += 1;
    desktopState.focused = id;
    desktopState.minimized[id] = false;
    winEl.hidden = false;
    winEl.style.zIndex = String(desktopState.zTop);
    if (isMobileDesktop()) {
      desktopState.order.forEach(function (otherId) {
        var otherEl = getWinEl(otherId);
        if (otherEl && otherId !== id) {
          otherEl.classList.remove("is-focused");
          otherEl.classList.add("mobile-hidden");
        }
      });
      winEl.classList.remove("mobile-hidden");
    }
    document.querySelectorAll(".dex-window").forEach(function (w) {
      w.classList.toggle("is-focused", w === winEl);
    });
    renderTaskbar();
  }

  function openWindow(id) {
    if (!desktopAppsMeta[id]) return;
    closeDesktopPopovers();
    var winEl = getWinEl(id);
    if (!winEl) return;
    var wasHidden = winEl.hidden || !!desktopState.minimized[id] || desktopState.order.indexOf(id) < 0;
    if (desktopState.order.indexOf(id) < 0) {
      desktopState.order.push(id);
    }
    clearWinTimer(id);
    winEl.classList.remove("win-closing", "win-minimizing");
    winEl.hidden = false;
    applyWindowBounds(winEl, id, false);
    focusWindow(id);
    if (wasHidden) {
      winEl.classList.remove("win-opening");
      void winEl.offsetWidth;
      winEl.classList.add("win-opening");
      windowTimers[id] = window.setTimeout(function () {
        winEl.classList.remove("win-opening");
        delete windowTimers[id];
      }, 280);
    }
  }

  function closeWindow(id) {
    var winEl = getWinEl(id);
    desktopState.order = desktopState.order.filter(function (k) { return k !== id; });
    delete desktopState.minimized[id];
    delete desktopState.maximized[id];
    delete desktopState.snapped[id];
    if (winEl && !winEl.hidden) {
      clearWinTimer(id);
      winEl.classList.remove("win-opening", "is-focused");
      winEl.classList.add("win-closing");
      windowTimers[id] = window.setTimeout(function () {
        winEl.hidden = true;
        winEl.classList.remove("win-closing", "is-maximized", "is-snapped");
        delete windowTimers[id];
      }, 190);
    }
    if (desktopState.focused === id) {
      var remaining = desktopState.order.filter(function (k) { return !desktopState.minimized[k]; });
      desktopState.focused = remaining.length ? remaining[remaining.length - 1] : null;
      if (desktopState.focused) focusWindow(desktopState.focused);
    }
    renderTaskbar();
  }

  function minimizeWindow(id) {
    var winEl = getWinEl(id);
    desktopState.minimized[id] = true;
    if (winEl && !winEl.hidden) {
      clearWinTimer(id);
      winEl.classList.remove("win-opening", "is-focused");
      winEl.classList.add("win-minimizing");
      windowTimers[id] = window.setTimeout(function () {
        winEl.hidden = true;
        winEl.classList.remove("win-minimizing");
        delete windowTimers[id];
      }, 210);
    }
    if (desktopState.focused === id) {
      var visible = desktopState.order.filter(function (k) { return !desktopState.minimized[k]; });
      desktopState.focused = visible.length ? visible[visible.length - 1] : null;
      if (desktopState.focused) focusWindow(desktopState.focused);
    }
    renderTaskbar();
  }

  function toggleMaximizeWindow(id) {
    delete desktopState.snapped[id];
    desktopState.maximized[id] = !desktopState.maximized[id];
    var winEl = getWinEl(id);
    if (winEl) applyWindowBounds(winEl, id, true);
    focusWindow(id);
  }

  function snapWindow(id, side) {
    desktopState.maximized[id] = false;
    desktopState.snapped[id] = desktopState.snapped[id] === side ? null : side;
    var winEl = getWinEl(id);
    if (winEl) applyWindowBounds(winEl, id, true);
    focusWindow(id);
  }

  function renderTaskbar() {
    if (!taskbarWindows) return;
    if (taskbarSpaceCount) {
      taskbarSpaceCount.textContent = "Personal (" + desktopState.order.length + ") ^";
    }
    taskbarWindows.innerHTML = "";
    desktopState.order.forEach(function (id) {
      var meta = desktopAppsMeta[id];
      var btn = document.createElement("button");
      btn.type = "button";
      btn.className = "task-win-pill" +
        (desktopState.focused === id && !desktopState.minimized[id] ? " active" : "") +
        (desktopState.minimized[id] ? " minimized" : "");
      btn.textContent = meta.title;
      btn.addEventListener("click", function () {
        if (desktopState.focused === id && !desktopState.minimized[id]) {
          minimizeWindow(id);
        } else {
          openWindow(id);
        }
      });
      taskbarWindows.appendChild(btn);
    });
  }

  // Bind desktop icon & launcher clicks
  document.querySelectorAll("[data-launch-app]").forEach(function (el) {
    el.addEventListener("click", function () {
      var appId = el.getAttribute("data-launch-app");
      var storeTab = el.getAttribute("data-store-open-tab");
      openWindow(appId);
      if (appId === "store" && storeTab) setStoreTab(storeTab);
    });
  });

  // Attach 8-way resize handles & drag logic to every window
  var resizeDirs = ["n", "s", "e", "w", "ne", "nw", "se", "sw"];

  document.querySelectorAll(".dex-window").forEach(function (winEl) {
    var id = winEl.getAttribute("data-win-id");
    winEl.addEventListener("pointerdown", function () {
      if (desktopState.focused !== id) focusWindow(id);
    });

    winEl.querySelectorAll("[data-win-action]").forEach(function (btn) {
      btn.addEventListener("click", function (ev) {
        ev.stopPropagation();
        var act = btn.getAttribute("data-win-action");
        if (act === "close") closeWindow(id);
        else if (act === "minimize") minimizeWindow(id);
        else if (act === "maximize") toggleMaximizeWindow(id);
        else if (act === "snap-left") snapWindow(id, "left");
        else if (act === "snap-right") snapWindow(id, "right");
      });
    });

    // Inject 8-direction resize handles
    resizeDirs.forEach(function (dir) {
      var handle = document.createElement("div");
      handle.className = "win-resize-handle handle-" + dir;
      handle.setAttribute("data-resize-dir", dir);
      handle.setAttribute("aria-hidden", "true");
      winEl.appendChild(handle);

      var resizing = false;
      var startX = 0;
      var startY = 0;
      var origX = 0;
      var origY = 0;
      var origW = 0;
      var origH = 0;

      handle.addEventListener("pointerdown", function (ev) {
        if (isMobileDesktop() || !desktopSurface) return;
        ev.preventDefault();
        ev.stopPropagation();
        focusWindow(id);
        // Convert snapped/maximized window to freeform at its current visual bounds before resizing
        var surfRect = desktopSurface.getBoundingClientRect();
        var winRect = winEl.getBoundingClientRect();
        desktopState.maximized[id] = false;
        desktopState.snapped[id] = null;
        winEl.classList.remove("is-maximized", "is-snapped", "win-animating");
        origX = winRect.left - surfRect.left;
        origY = winRect.top - surfRect.top;
        origW = winRect.width;
        origH = winRect.height;
        startX = ev.clientX;
        startY = ev.clientY;
        resizing = true;
        winEl.classList.add("is-resizing");
        try {
          handle.setPointerCapture(ev.pointerId);
        } catch (e) {
          // ignore
        }
      });

      handle.addEventListener("pointermove", function (ev) {
        if (!resizing || !desktopSurface) return;
        var dx = ev.clientX - startX;
        var dy = ev.clientY - startY;
        var sw = desktopSurface.clientWidth;
        var sh = desktopSurface.clientHeight;
        var nx = origX;
        var ny = origY;
        var nw = origW;
        var nh = origH;

        if (dir.indexOf("e") >= 0) {
          nw = Math.max(MIN_WIN_W, Math.min(origW + dx, sw - origX));
        }
        if (dir.indexOf("s") >= 0) {
          nh = Math.max(MIN_WIN_H, Math.min(origH + dy, sh - origY));
        }
        if (dir.indexOf("w") >= 0) {
          var maxLeftShift = origW - MIN_WIN_W;
          var clampedDx = Math.max(-origX, Math.min(dx, maxLeftShift));
          nx = origX + clampedDx;
          nw = origW - clampedDx;
        }
        if (dir.indexOf("n") >= 0) {
          var maxTopShift = origH - MIN_WIN_H;
          var clampedDy = Math.max(-origY, Math.min(dy, maxTopShift));
          ny = origY + clampedDy;
          nh = origH - clampedDy;
        }

        winEl.style.left = nx + "px";
        winEl.style.top = ny + "px";
        winEl.style.width = nw + "px";
        winEl.style.height = nh + "px";
        saveRect(winEl, nx, ny, nw, nh);
      });

      function stopResize(ev) {
        if (!resizing) return;
        resizing = false;
        winEl.classList.remove("is-resizing");
        try {
          handle.releasePointerCapture(ev.pointerId);
        } catch (e) {
          // ignore
        }
      }
      handle.addEventListener("pointerup", stopResize);
      handle.addEventListener("pointercancel", stopResize);
    });

    // Drag by title bar with un-snap under pointer + live edge snap preview
    var bar = winEl.querySelector(".dex-win-titlebar");
    if (bar) {
      var dragging = false;
      var moved = false;
      var dragStartX = 0;
      var dragStartY = 0;
      var originX = 0;
      var originY = 0;
      var pendingSnap = null;
      var wasDockedOnStart = false;
      var ptrRatioX = 0.5;

      bar.addEventListener("dblclick", function (ev) {
        if (ev.target.closest("button") || isMobileDesktop()) return;
        toggleMaximizeWindow(id);
      });

      bar.addEventListener("pointerdown", function (ev) {
        if (ev.target.closest("button") || isMobileDesktop() || !desktopSurface) return;
        if (ev.button !== undefined && ev.button !== 0 && ev.pointerType === "mouse") return;
        ev.preventDefault();
        focusWindow(id);
        var surfRect = desktopSurface.getBoundingClientRect();
        var winRect = winEl.getBoundingClientRect();
        dragging = true;
        moved = false;
        pendingSnap = null;
        dragStartX = ev.clientX;
        dragStartY = ev.clientY;
        originX = winRect.left - surfRect.left;
        originY = winRect.top - surfRect.top;
        wasDockedOnStart = !!(desktopState.maximized[id] || desktopState.snapped[id]);
        ptrRatioX = Math.max(0.15, Math.min(0.85, (ev.clientX - winRect.left) / Math.max(1, winRect.width)));
        try {
          bar.setPointerCapture(ev.pointerId);
        } catch (e) {
          // ignore
        }
      });

      bar.addEventListener("pointermove", function (ev) {
        if (!dragging || !desktopSurface) return;
        var dx = ev.clientX - dragStartX;
        var dy = ev.clientY - dragStartY;
        if (!moved && Math.hypot(dx, dy) < 4) return;

        var surfRect = desktopSurface.getBoundingClientRect();
        if (!moved) {
          moved = true;
          winEl.classList.remove("win-animating");
          winEl.classList.add("is-dragging");
          // Smoothly detach maximized/snapped window centered under cursor
          if (wasDockedOnStart) {
            var saved = getSavedRect(winEl, id);
            var rw = Math.min(saved.w, Math.max(MIN_WIN_W, surfRect.width - 24));
            var rh = Math.min(saved.h, Math.max(MIN_WIN_H, surfRect.height - 20));
            desktopState.maximized[id] = false;
            desktopState.snapped[id] = null;
            winEl.classList.remove("is-maximized", "is-snapped");
            originX = Math.max(0, Math.min((ev.clientX - surfRect.left) - rw * ptrRatioX, surfRect.width - rw));
            originY = Math.max(0, (ev.clientY - surfRect.top) - 20);
            dragStartX = ev.clientX;
            dragStartY = ev.clientY;
            dx = 0;
            dy = 0;
            winEl.style.width = rw + "px";
            winEl.style.height = rh + "px";
            saveRect(winEl, originX, originY, rw, rh);
          }
        }

        var winW = winEl.offsetWidth;
        var nextX = originX + dx;
        var nextY = originY + dy;
        nextX = Math.max(-winW + 120, Math.min(nextX, surfRect.width - 120));
        nextY = Math.max(0, Math.min(nextY, surfRect.height - 44));
        winEl.style.left = nextX + "px";
        winEl.style.top = nextY + "px";

        // Detect edge snap targets relative to desktopSurface
        var relX = ev.clientX - surfRect.left;
        var relY = ev.clientY - surfRect.top;
        if (relY <= 14) {
          pendingSnap = "max";
          showSnapGhost("max");
        } else if (relX <= SNAP_MARGIN) {
          pendingSnap = "left";
          showSnapGhost("left");
        } else if (relX >= surfRect.width - SNAP_MARGIN) {
          pendingSnap = "right";
          showSnapGhost("right");
        } else {
          pendingSnap = null;
          hideSnapGhost();
        }
      });

      function stopDrag(ev) {
        if (!dragging) return;
        dragging = false;
        winEl.classList.remove("is-dragging");
        hideSnapGhost();
        try {
          bar.releasePointerCapture(ev.pointerId);
        } catch (e) {
          // ignore
        }
        if (!moved) return;
        if (pendingSnap === "max") {
          desktopState.snapped[id] = null;
          desktopState.maximized[id] = true;
          applyWindowBounds(winEl, id, true);
        } else if (pendingSnap === "left" || pendingSnap === "right") {
          desktopState.maximized[id] = false;
          desktopState.snapped[id] = pendingSnap;
          applyWindowBounds(winEl, id, true);
        } else if (desktopSurface) {
          var surfRect = desktopSurface.getBoundingClientRect();
          var winRect = winEl.getBoundingClientRect();
          saveRect(winEl, winRect.left - surfRect.left, winRect.top - surfRect.top, winRect.width, winRect.height);
        }
        pendingSnap = null;
      }
      bar.addEventListener("pointerup", stopDrag);
      bar.addEventListener("pointercancel", stopDrag);
    }
  });

  // Start menu, Extensions tray, Arrange & Show Desktop
  if (startBtn && startPopup) {
    startBtn.addEventListener("click", function (ev) {
      ev.stopPropagation();
      var willOpen = startPopup.hidden;
      closeDesktopPopovers();
      startPopup.hidden = !willOpen;
      startBtn.setAttribute("aria-expanded", willOpen ? "true" : "false");
      if (willOpen && startSearchInput) {
        startSearchInput.value = "";
        filterStartApps("");
        startSearchInput.focus();
      }
    });
  }

  function filterStartApps(q) {
    var needle = q.trim().toLowerCase();
    document.querySelectorAll("#dexStartPopup .start-app-item").forEach(function (btn) {
      btn.hidden = needle.length > 0 && btn.textContent.toLowerCase().indexOf(needle) < 0;
    });
  }
  if (startSearchInput) {
    startSearchInput.addEventListener("input", function () {
      filterStartApps(startSearchInput.value);
    });
  }

  if (extBtn && extPopup) {
    extBtn.addEventListener("click", function (ev) {
      ev.stopPropagation();
      var willOpen = extPopup.hidden;
      closeDesktopPopovers();
      extPopup.hidden = !willOpen;
      extBtn.setAttribute("aria-expanded", willOpen ? "true" : "false");
    });
  }

  function arrangeDesktopSideBySide() {
    openWindow("browser");
    openWindow("store");
    desktopState.maximized.browser = false;
    desktopState.maximized.store = false;
    desktopState.snapped.browser = "left";
    desktopState.snapped.store = "right";
    applyWindowBounds(getWinEl("browser"), "browser", true);
    applyWindowBounds(getWinEl("store"), "store", true);
    focusWindow("browser");
  }
  if (arrangeBtn) arrangeBtn.addEventListener("click", arrangeDesktopSideBySide);
  document.querySelectorAll("[data-desktop-action='tile']").forEach(function (btn) {
    btn.addEventListener("click", arrangeDesktopSideBySide);
  });
  document.querySelectorAll("[data-desktop-action='reset']").forEach(function (btn) {
    btn.addEventListener("click", function () {
      desktopState.order.slice().forEach(function (k) { closeWindow(k); });
      document.querySelectorAll(".dex-window").forEach(function (w) {
        w.removeAttribute("data-x");
        w.removeAttribute("data-y");
        w.removeAttribute("data-w");
        w.removeAttribute("data-h");
      });
      window.setTimeout(function () { openWindow("browser"); }, 200);
    });
  });

  if (showDesktopBtn) {
    showDesktopBtn.addEventListener("click", function () {
      var anyVisible = desktopState.order.some(function (k) { return !desktopState.minimized[k]; });
      if (anyVisible) {
        desktopState.order.forEach(function (k) { minimizeWindow(k); });
      } else if (desktopState.order.length) {
        desktopState.order.forEach(function (k) {
          openWindow(k);
        });
      }
    });
  }

  // Dex Desktop internal Browser window tabs, URL bar & search
  var dexBrowserUrlText = document.getElementById("dexBrowserUrlText");
  var dexBrowserReloadBtn = document.getElementById("dexBrowserReloadBtn");
  var dexJumpForm = document.getElementById("dexJumpForm");
  var dexJumpInput = document.getElementById("dexJumpInput");

  function switchWinTab(group, targetId) {
    var activeBtn = null;
    document.querySelectorAll('[data-win-tab-group="' + group + '"]').forEach(function (b) {
      var match = b.getAttribute("data-win-tab-target") === targetId;
      b.classList.toggle("active", match);
      if (match) activeBtn = b;
    });
    document.querySelectorAll('[data-win-pane-group="' + group + '"]').forEach(function (p) {
      p.hidden = p.id !== targetId;
      if (!p.hidden) {
        p.classList.remove("tab-pane-enter");
        void p.offsetWidth;
        p.classList.add("tab-pane-enter");
      }
    });
    if (group === "browser" && dexBrowserUrlText && activeBtn) {
      dexBrowserUrlText.textContent = activeBtn.getAttribute("data-win-url") || "dexbrowser://new-tab";
    }
  }

  document.querySelectorAll("[data-win-tab-target]").forEach(function (tabBtn) {
    tabBtn.addEventListener("click", function () {
      switchWinTab(tabBtn.getAttribute("data-win-tab-group"), tabBtn.getAttribute("data-win-tab-target"));
    });
  });

  document.querySelectorAll("[data-win-tab-switch]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      var spec = (btn.getAttribute("data-win-tab-switch") || "").split(":");
      if (spec.length === 2) switchWinTab(spec[0], spec[1]);
    });
  });

  if (dexBrowserReloadBtn) {
    dexBrowserReloadBtn.addEventListener("click", function () {
      dexBrowserReloadBtn.classList.remove("is-spinning");
      void dexBrowserReloadBtn.offsetWidth;
      dexBrowserReloadBtn.classList.add("is-spinning");
    });
  }

  if (dexJumpForm && dexJumpInput) {
    dexJumpForm.addEventListener("submit", function (ev) {
      ev.preventDefault();
      var q = dexJumpInput.value.trim().toLowerCase();
      if (!q) return;
      if (q.indexOf("git") >= 0 || q.indexOf("code") >= 0 || q.indexOf("source") >= 0) {
        window.open(repoUrl, "_blank", "noopener");
      } else if (q.indexOf("store") >= 0 || q.indexOf("ext") >= 0 || q.indexOf("addon") >= 0) {
        openWindow("store");
        if (q.indexOf("ext") >= 0 || q.indexOf("addon") >= 0) setStoreTab("extensions");
      } else if (q.indexOf("file") >= 0 || q.indexOf("zip") >= 0 || q.indexOf("repo") >= 0) {
        openWindow("files");
      } else if (q.indexOf("shot") >= 0 || q.indexOf("capt") >= 0 || q.indexOf("screen") >= 0 || q.indexOf("img") >= 0) {
        switchWinTab("browser", "bw-screenshots");
      } else if (q.indexOf("icon") >= 0 || q.indexOf("logo") >= 0) {
        switchWinTab("browser", "bw-icons");
      } else if (q.indexOf("inst") >= 0 || q.indexOf("apk") >= 0 || q.indexOf("build") >= 0 || q.indexOf("grad") >= 0) {
        switchWinTab("browser", "bw-install");
      } else if (q.indexOf("priv") >= 0 || q.indexOf("perm") >= 0 || q.indexOf("data") >= 0) {
        switchWinTab("browser", "bw-privacy");
      } else if (q.indexOf("brows") >= 0 || q.indexOf("normal") >= 0 || q.indexOf("mobile") >= 0) {
        applySiteMode("browser", true, false);
      } else {
        switchWinTab("browser", "bw-features");
      }
      dexJumpInput.value = "";
    });
  }

  // Dex Store: Segmented Apps / Extensions toggle, category chips & live search
  var storeAppsPanel = document.getElementById("storeAppsPanel");
  var storeExtPanel = document.getElementById("storeExtPanel");
  var storeSearchInput = document.getElementById("storeSearchInput");
  var activeStoreTab = "apps";
  var activeStoreCat = "all";

  function filterStoreItems() {
    var q = storeSearchInput ? storeSearchInput.value.trim().toLowerCase() : "";
    var panel = activeStoreTab === "extensions" ? storeExtPanel : storeAppsPanel;
    if (!panel) return;
    panel.querySelectorAll("[data-store-item]").forEach(function (item) {
      var cats = (item.getAttribute("data-cat") || "all").split(/\s+/);
      var text = ((item.getAttribute("data-keywords") || "") + " " + item.textContent).toLowerCase();
      var matchCat = activeStoreTab === "extensions" || activeStoreCat === "all" || cats.indexOf(activeStoreCat) >= 0;
      var matchQuery = !q || text.indexOf(q) >= 0;
      item.hidden = !(matchCat && matchQuery);
    });
  }

  function setStoreTab(tab) {
    activeStoreTab = tab === "extensions" ? "extensions" : "apps";
    document.querySelectorAll("[data-store-tab]").forEach(function (btn) {
      var isActive = btn.getAttribute("data-store-tab") === activeStoreTab;
      btn.classList.toggle("active", isActive);
      btn.setAttribute("aria-pressed", isActive ? "true" : "false");
    });
    if (storeAppsPanel) storeAppsPanel.hidden = activeStoreTab !== "apps";
    if (storeExtPanel) storeExtPanel.hidden = activeStoreTab !== "extensions";
    filterStoreItems();
  }

  document.querySelectorAll("[data-store-tab]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      setStoreTab(btn.getAttribute("data-store-tab"));
    });
  });

  document.querySelectorAll("[data-store-cat]").forEach(function (chip) {
    chip.addEventListener("click", function () {
      activeStoreCat = chip.getAttribute("data-store-cat") || "all";
      document.querySelectorAll("[data-store-cat]").forEach(function (c) {
        c.classList.toggle("active", c === chip);
      });
      filterStoreItems();
    });
  });

  if (storeSearchInput) {
    storeSearchInput.addEventListener("input", filterStoreItems);
  }

  // Files window: category chips, live filter & grid/list toggle
  var filesList = document.getElementById("filesList");
  var filesFilterInput = document.getElementById("filesFilterInput");
  var filesCountLabel = document.getElementById("filesCountLabel");
  var filesToggleViewBtn = document.getElementById("filesToggleViewBtn");
  var activeFileCat = "all";

  function filterFiles() {
    if (!filesList) return;
    var q = filesFilterInput ? filesFilterInput.value.trim().toLowerCase() : "";
    var visible = 0;
    filesList.querySelectorAll(".file-row").forEach(function (row) {
      var cat = row.getAttribute("data-file-cat") || "all";
      var matchCat = activeFileCat === "all" || cat === activeFileCat;
      var matchQuery = !q || row.textContent.toLowerCase().indexOf(q) >= 0;
      var show = matchCat && matchQuery;
      row.hidden = !show;
      if (show) visible += 1;
    });
    if (filesCountLabel) {
      filesCountLabel.textContent = visible + (visible === 1 ? " item" : " items") + " · GitHub main";
    }
  }

  document.querySelectorAll("[data-file-cat]").forEach(function (chip) {
    if (chip.tagName !== "BUTTON") return;
    chip.addEventListener("click", function () {
      activeFileCat = chip.getAttribute("data-file-cat") || "all";
      document.querySelectorAll("button[data-file-cat]").forEach(function (c) {
        c.classList.toggle("active", c === chip);
      });
      filterFiles();
    });
  });

  if (filesFilterInput) {
    filesFilterInput.addEventListener("input", filterFiles);
  }

  if (filesToggleViewBtn && filesList) {
    filesToggleViewBtn.addEventListener("click", function () {
      filesList.classList.toggle("grid-view");
    });
  }

  // Live taskbar clock (English)
  function updateClock() {
    if (!dexClockEl) return;
    var now = new Date();
    try {
      var d = now.toLocaleDateString("en-US", { weekday: "short", month: "short", day: "numeric" });
      var t = now.toLocaleTimeString("en-US", { hour: "2-digit", minute: "2-digit", hour12: false });
      dexClockEl.textContent = d + " · " + t;
    } catch (e) {
      dexClockEl.textContent = now.getHours() + ":" + String(now.getMinutes()).padStart(2, "0");
    }
  }
  updateClock();
  setInterval(updateClock, 15000);

  // Re-clamp windows on viewport resize
  window.addEventListener("resize", function () {
    if (activeSiteMode !== "desktop") return;
    desktopState.order.forEach(function (id) {
      var w = getWinEl(id);
      if (w && !desktopState.minimized[id]) applyWindowBounds(w, id, false);
    });
  });

  // Close popovers when clicking outside
  document.addEventListener("click", function (ev) {
    if (!ev.target.closest("#browserTabsPopover") && !ev.target.closest("#browserTabsBtn") &&
        !ev.target.closest("#browserMenuPopover") && !ev.target.closest("#browserMenuBtn")) {
      closeBrowserPopovers();
    }
    if (!ev.target.closest("#dexStartPopup") && !ev.target.closest("#dexStartBtn") &&
        !ev.target.closest("#dexExtPopup") && !ev.target.closest("#dexExtBtn")) {
      closeDesktopPopovers();
    }
  });

  // 6. Adaptive Icon Simulator
  var exitWithDex = true;
  function renderIcons() {
    document.querySelectorAll("[data-icon-sim-mode]").forEach(function (el) {
      var mode = el.getAttribute("data-icon-sim-mode");
      var isSelected = (exitWithDex && mode === "dex") || (!exitWithDex && mode === "normal");
      el.classList.toggle("selected", isSelected);
      el.setAttribute("aria-pressed", isSelected ? "true" : "false");
    });
    document.querySelectorAll("[data-mode-badge='dex']").forEach(function (b) {
      b.classList.toggle("active", exitWithDex);
      b.textContent = exitWithDex ? "Dex Mode (Active)" : "Dex Mode";
    });
    document.querySelectorAll("[data-mode-badge='normal']").forEach(function (b) {
      b.classList.toggle("active", !exitWithDex);
      b.textContent = !exitWithDex ? "Normal Mode (Active)" : "Normal Mode";
    });
    document.querySelectorAll("[data-sim-img]").forEach(function (img) {
      img.src = exitWithDex ? "assets/icon-orbit.png" : "assets/icon-compass.png";
      img.alt = exitWithDex ? "Dex Monitor" : "Orbital Planet";
      img.classList.remove("icon-pop");
      void img.offsetWidth;
      img.classList.add("icon-pop");
    });
    document.querySelectorAll("[data-sim-title]").forEach(function (t) {
      t.textContent = exitWithDex ? "Dex Monitor" : "Orbital Planet";
    });
    document.querySelectorAll("[data-sim-subtitle]").forEach(function (s) {
      s.textContent = exitWithDex
        ? "Visible on Android when you last used Dex Mode"
        : "Visible on Android when you last used Normal Mode";
    });
    document.querySelectorAll("[data-sim-state]").forEach(function (s) {
      s.textContent = exitWithDex
        ? "Mode on exit: Dex Mode enabled"
        : "Mode on exit: Normal Mode (Dex disabled)";
    });
  }
  document.querySelectorAll("[data-icon-sim-mode]").forEach(function (el) {
    el.addEventListener("click", function () {
      exitWithDex = el.getAttribute("data-icon-sim-mode") === "dex";
      renderIcons();
    });
  });
  document.querySelectorAll("[data-icon-sim-toggle]").forEach(function (el) {
    el.addEventListener("click", function () {
      exitWithDex = !exitWithDex;
      renderIcons();
    });
  });
  renderIcons();

  // 7. Copy Gradle commands (shared across Browser Mode & Desktop Mode)
  document.querySelectorAll("[data-copy-target]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      var targetId = btn.getAttribute("data-copy-target");
      var feedbackId = btn.getAttribute("data-copy-feedback");
      var cmdEl = targetId ? document.getElementById(targetId) : null;
      var feedbackEl = feedbackId ? document.getElementById(feedbackId) : null;
      if (!cmdEl) return;
      var promise = navigator.clipboard && navigator.clipboard.writeText
        ? navigator.clipboard.writeText(cmdEl.textContent.trim())
        : Promise.reject(new Error("Clipboard unavailable"));
      promise.then(function () {
        btn.textContent = "Copied";
        if (feedbackEl) feedbackEl.textContent = "Commands copied to clipboard.";
      }).catch(function () {
        btn.textContent = "Copy manually";
        if (feedbackEl) feedbackEl.textContent = "Clipboard access unavailable. Select and copy manually.";
      }).finally(function () {
        setTimeout(function () { btn.textContent = "Copy"; }, 2200);
      });
    });
  });

  // 8. Screenshot lightbox with scroll lock, prev/next, swipe, keyboard arrows & thumbnail strip
  var lightbox = document.getElementById("shotLightbox");
  var lightboxImg = document.getElementById("shotLightboxImg");
  var lightboxCaption = document.getElementById("shotLightboxCaption");
  var lightboxCounter = document.getElementById("shotLightboxCounter");
  var lightboxThumbs = document.getElementById("shotLightboxThumbs");
  var lightboxClose = document.getElementById("shotLightboxClose");
  var lightboxPrev = document.getElementById("shotLightboxPrev");
  var lightboxNext = document.getElementById("shotLightboxNext");
  var lightboxStage = lightbox ? lightbox.querySelector(".shot-lightbox-stage") : null;

  var galleryShots = [];
  var gallerySeen = {};
  document.querySelectorAll(".shot-trigger").forEach(function (btn) {
    var src = btn.getAttribute("data-shot") || "";
    var cap = btn.getAttribute("data-caption") || "";
    if (src && !gallerySeen[src]) {
      gallerySeen[src] = true;
      galleryShots.push({ src: src, cap: cap });
    }
  });
  var activeShotIdx = 0;

  function renderLightboxThumbs() {
    if (!lightboxThumbs) return;
    lightboxThumbs.innerHTML = "";
    galleryShots.forEach(function (item, idx) {
      var tBtn = document.createElement("button");
      tBtn.type = "button";
      tBtn.className = "shot-thumb-btn" + (idx === activeShotIdx ? " active" : "");
      tBtn.setAttribute("aria-label", "View screenshot " + (idx + 1) + ": " + item.cap);
      var tImg = document.createElement("img");
      tImg.src = item.src;
      tImg.alt = "";
      tBtn.appendChild(tImg);
      tBtn.addEventListener("click", function (ev) {
        ev.stopPropagation();
        showShotAt(idx);
      });
      lightboxThumbs.appendChild(tBtn);
    });
  }

  function showShotAt(index) {
    if (!lightbox || !lightboxImg || !lightboxCaption || !galleryShots.length) return;
    activeShotIdx = ((index % galleryShots.length) + galleryShots.length) % galleryShots.length;
    var item = galleryShots[activeShotIdx];
    lightboxImg.classList.remove("shot-swap");
    void lightboxImg.offsetWidth;
    lightboxImg.src = item.src;
    lightboxImg.alt = item.cap;
    lightboxImg.classList.add("shot-swap");
    lightboxCaption.textContent = item.cap;
    if (lightboxCounter) {
      lightboxCounter.textContent = (activeShotIdx + 1) + " / " + galleryShots.length;
    }
    if (lightboxThumbs) {
      var btns = lightboxThumbs.querySelectorAll(".shot-thumb-btn");
      btns.forEach(function (b, i) {
        b.classList.toggle("active", i === activeShotIdx);
      });
      if (btns[activeShotIdx] && btns[activeShotIdx].scrollIntoView) {
        btns[activeShotIdx].scrollIntoView({ behavior: "smooth", inline: "center", block: "nearest" });
      }
    }
  }

  function openLightboxBySrc(src) {
    if (!lightbox || !galleryShots.length) return;
    var foundIdx = galleryShots.findIndex(function (s) { return s.src === src; });
    activeShotIdx = foundIdx >= 0 ? foundIdx : 0;
    if (lightboxThumbs && !lightboxThumbs.children.length) renderLightboxThumbs();
    showShotAt(activeShotIdx);
    lightbox.hidden = false;
    root.classList.add("lightbox-open");
    body.classList.add("lightbox-open");
  }

  function closeLightbox() {
    if (!lightbox) return;
    lightbox.hidden = true;
    root.classList.remove("lightbox-open");
    body.classList.remove("lightbox-open");
    if (lightboxImg) lightboxImg.src = "";
  }

  document.querySelectorAll(".shot-trigger").forEach(function (btn) {
    btn.addEventListener("click", function () {
      openLightboxBySrc(btn.getAttribute("data-shot") || "");
    });
  });

  if (lightboxPrev) {
    lightboxPrev.addEventListener("click", function (ev) {
      ev.stopPropagation();
      showShotAt(activeShotIdx - 1);
    });
  }
  if (lightboxNext) {
    lightboxNext.addEventListener("click", function (ev) {
      ev.stopPropagation();
      showShotAt(activeShotIdx + 1);
    });
  }
  if (lightboxClose) lightboxClose.addEventListener("click", closeLightbox);
  if (lightbox) {
    lightbox.addEventListener("click", function (ev) {
      if (ev.target === lightbox || ev.target === lightboxStage) closeLightbox();
    });
    // Block wheel scroll bleeding through to the background page
    lightbox.addEventListener("wheel", function (ev) {
      if (!ev.target.closest(".shot-lightbox-thumbs")) ev.preventDefault();
    }, { passive: false });
  }
  // Swipe left/right to switch screenshots smoothly
  if (lightboxStage) {
    var swipeStartX = null;
    var swipeStartY = null;
    lightboxStage.addEventListener("pointerdown", function (ev) {
      if (ev.target.closest("button")) return;
      swipeStartX = ev.clientX;
      swipeStartY = ev.clientY;
    });
    lightboxStage.addEventListener("pointerup", function (ev) {
      if (swipeStartX === null) return;
      var dx = ev.clientX - swipeStartX;
      var dy = ev.clientY - swipeStartY;
      swipeStartX = null;
      swipeStartY = null;
      if (Math.abs(dx) > 45 && Math.abs(dx) > Math.abs(dy)) {
        if (dx < 0) showShotAt(activeShotIdx + 1);
        else showShotAt(activeShotIdx - 1);
      }
    });
    lightboxStage.addEventListener("pointercancel", function () {
      swipeStartX = null;
      swipeStartY = null;
    });
  }

  document.addEventListener("keydown", function (ev) {
    if (ev.key === "Escape") {
      closeLightbox();
      closeBrowserPopovers();
      closeDesktopPopovers();
    } else if (lightbox && !lightbox.hidden) {
      if (ev.key === "ArrowLeft") {
        ev.preventDefault();
        showShotAt(activeShotIdx - 1);
      } else if (ev.key === "ArrowRight") {
        ev.preventDefault();
        showShotAt(activeShotIdx + 1);
      }
    }
  });

  // 9. Boot initial mode
  openWindow("browser");
  applySiteMode(activeSiteMode, false, true);
})();
