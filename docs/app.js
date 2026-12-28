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

  if (savedTheme === "dark" || savedTheme === "light") {
    applyTheme(savedTheme);
  } else {
    applyTheme(currentTheme());
  }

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

  // 3. Full-site Mode Switch: Browser Mode vs. Dex Desktop Mode
  var activeSiteMode = savedMode === "desktop" || savedMode === "browser" ? savedMode : "browser";

  function applySiteMode(mode, shouldScrollTop) {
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
      renderTaskbar();
      if (desktopState.order.length === 0) {
        openWindow("browser");
      }
    } else {
      closeDesktopPopovers();
      if (shouldScrollTop) window.scrollTo({ top: 0, behavior: "smooth" });
    }
  }

  document.querySelectorAll("[data-set-site-mode]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      applySiteMode(btn.getAttribute("data-set-site-mode"), true);
    });
  });

  document.querySelectorAll("[data-open-desktop-app]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      var appId = btn.getAttribute("data-open-desktop-app");
      applySiteMode("desktop", false);
      if (appId) openWindow(appId);
    });
  });

  // 4. Browser Mode: interactive address bar, section jump, tabs popover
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
        applySiteMode("desktop", false);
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
        applySiteMode("desktop", false);
        openWindow("store");
      } else {
        jumpToSection("capturas", true);
      }
      browserJumpInput.value = "";
    });
  }

  // Update address bar as user scrolls
  if ("IntersectionObserver" in window) {
    var io = new IntersectionObserver(function (entries) {
      if (activeSiteMode !== "browser") return;
      entries.forEach(function (entry) {
        if (entry.isIntersecting && entry.target.id) {
          updateBrowserAddress(entry.target.id);
        }
      });
    }, { rootMargin: "-25% 0px -60% 0px", threshold: 0 });
    sectionRoutes.forEach(function (r) {
      var el = document.getElementById(r.id);
      if (el) io.observe(el);
    });
  }

  // 5. Dex Desktop Mode: Floating Windows, Drag, Snap, Minimize, Maximize, Taskbar & Start Menu
  var desktopAppsMeta = {
    browser: { title: "New tab", icon: "globe" },
    store: { title: "Dex Store", icon: "store" },
    files: { title: "Files", icon: "folder" },
    screenshots: { title: "Screenshots", icon: "image" },
    icons: { title: "Icons", icon: "sparkles" },
    settings: { title: "Settings", icon: "settings" }
  };

  var defaultWindowRects = {
    browser: { x: 112, y: 26, w: 690, h: 465 },
    store: { x: 204, y: 60, w: 660, h: 440 },
    files: { x: 148, y: 76, w: 600, h: 420 },
    screenshots: { x: 168, y: 46, w: 720, h: 455 },
    icons: { x: 220, y: 84, w: 590, h: 410 },
    settings: { x: 248, y: 54, w: 620, h: 430 }
  };

  var desktopState = {
    order: [],
    focused: null,
    minimized: {},
    maximized: {},
    snapped: {},
    zTop: 10
  };

  var desktopSurface = document.getElementById("desktopSurface");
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

  function closeDesktopPopovers() {
    if (startPopup) startPopup.hidden = true;
    if (extPopup) extPopup.hidden = true;
    if (startBtn) startBtn.setAttribute("aria-expanded", "false");
    if (extBtn) extBtn.setAttribute("aria-expanded", "false");
  }

  function applyWindowBounds(winEl, id) {
    if (!desktopSurface || !winEl) return;
    if (window.innerWidth <= 760) {
      winEl.style.left = "";
      winEl.style.top = "";
      winEl.style.width = "";
      winEl.style.height = "";
      return;
    }
    var sw = desktopSurface.clientWidth;
    var sh = desktopSurface.clientHeight;
    if (desktopState.maximized[id]) {
      winEl.style.left = "8px";
      winEl.style.top = "8px";
      winEl.style.width = Math.max(320, sw - 16) + "px";
      winEl.style.height = Math.max(240, sh - 16) + "px";
      return;
    }
    if (desktopState.snapped[id] === "left") {
      winEl.style.left = "8px";
      winEl.style.top = "8px";
      winEl.style.width = Math.max(300, Math.floor((sw - 22) / 2)) + "px";
      winEl.style.height = Math.max(240, sh - 16) + "px";
      return;
    }
    if (desktopState.snapped[id] === "right") {
      var half = Math.max(300, Math.floor((sw - 22) / 2));
      winEl.style.left = (sw - half - 8) + "px";
      winEl.style.top = "8px";
      winEl.style.width = half + "px";
      winEl.style.height = Math.max(240, sh - 16) + "px";
      return;
    }
    var rect = defaultWindowRects[id] || { x: 140, y: 40, w: 620, h: 420 };
    var w = Math.min(rect.w, Math.max(320, sw - 110));
    var h = Math.min(rect.h, Math.max(260, sh - 32));
    var x = parseFloat(winEl.getAttribute("data-x"));
    var y = parseFloat(winEl.getAttribute("data-y"));
    if (isNaN(x)) x = rect.x;
    if (isNaN(y)) y = rect.y;
    x = Math.max(12, Math.min(x, Math.max(12, sw - w - 12)));
    y = Math.max(8, Math.min(y, Math.max(8, sh - 60)));
    winEl.style.left = x + "px";
    winEl.style.top = y + "px";
    winEl.style.width = w + "px";
    winEl.style.height = h + "px";
  }

  function focusWindow(id) {
    var winEl = getWinEl(id);
    if (!winEl) return;
    desktopState.zTop += 1;
    desktopState.focused = id;
    desktopState.minimized[id] = false;
    winEl.hidden = false;
    winEl.style.zIndex = String(desktopState.zTop);
    if (window.innerWidth <= 760) {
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
    if (desktopState.order.indexOf(id) < 0) {
      desktopState.order.push(id);
    }
    var winEl = getWinEl(id);
    if (winEl) {
      winEl.hidden = false;
      applyWindowBounds(winEl, id);
    }
    focusWindow(id);
  }

  function closeWindow(id) {
    var winEl = getWinEl(id);
    if (winEl) {
      winEl.hidden = true;
      winEl.classList.remove("is-focused");
    }
    desktopState.order = desktopState.order.filter(function (k) { return k !== id; });
    delete desktopState.minimized[id];
    delete desktopState.maximized[id];
    delete desktopState.snapped[id];
    if (desktopState.focused === id) {
      var remaining = desktopState.order.filter(function (k) { return !desktopState.minimized[k]; });
      desktopState.focused = remaining.length ? remaining[remaining.length - 1] : null;
      if (desktopState.focused) focusWindow(desktopState.focused);
    }
    renderTaskbar();
  }

  function minimizeWindow(id) {
    var winEl = getWinEl(id);
    if (winEl) {
      winEl.hidden = true;
      winEl.classList.remove("is-focused");
    }
    desktopState.minimized[id] = true;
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
    if (winEl) {
      winEl.classList.toggle("is-maximized", !!desktopState.maximized[id]);
      applyWindowBounds(winEl, id);
    }
    focusWindow(id);
  }

  function snapWindow(id, side) {
    desktopState.maximized[id] = false;
    desktopState.snapped[id] = desktopState.snapped[id] === side ? null : side;
    var winEl = getWinEl(id);
    if (winEl) {
      winEl.classList.remove("is-maximized");
      applyWindowBounds(winEl, id);
    }
    focusWindow(id);
  }

  function renderTaskbar() {
    if (!taskbarWindows) return;
    if (taskbarSpaceCount) {
      taskbarSpaceCount.textContent = "Personal (" + desktopState.order.length + ")";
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
      openWindow(el.getAttribute("data-launch-app"));
    });
  });

  // Bind window chrome buttons & focus on click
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

    // Drag by title bar
    var bar = winEl.querySelector(".dex-win-titlebar");
    if (bar) {
      var dragging = false;
      var startX = 0;
      var startY = 0;
      var originX = 0;
      var originY = 0;

      bar.addEventListener("pointerdown", function (ev) {
        if (ev.target.closest("button") || window.innerWidth <= 760) return;
        if (desktopState.maximized[id] || desktopState.snapped[id]) return;
        dragging = true;
        focusWindow(id);
        startX = ev.clientX;
        startY = ev.clientY;
        originX = winEl.offsetLeft;
        originY = winEl.offsetTop;
        try {
          bar.setPointerCapture(ev.pointerId);
        } catch (e) {
          // ignore
        }
        winEl.classList.add("is-dragging");
      });

      bar.addEventListener("pointermove", function (ev) {
        if (!dragging || !desktopSurface) return;
        var nextX = originX + (ev.clientX - startX);
        var nextY = originY + (ev.clientY - startY);
        var maxX = Math.max(0, desktopSurface.clientWidth - 120);
        var maxY = Math.max(0, desktopSurface.clientHeight - 48);
        nextX = Math.max(0, Math.min(nextX, maxX));
        nextY = Math.max(0, Math.min(nextY, maxY));
        winEl.style.left = nextX + "px";
        winEl.style.top = nextY + "px";
        winEl.setAttribute("data-x", String(Math.round(nextX)));
        winEl.setAttribute("data-y", String(Math.round(nextY)));
      });

      function stopDrag() {
        if (!dragging) return;
        dragging = false;
        winEl.classList.remove("is-dragging");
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
      var text = btn.textContent.toLowerCase();
      btn.hidden = needle.length > 0 && text.indexOf(needle) < 0;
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
    snapWindow("browser", "left");
    snapWindow("store", "right");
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
      });
      openWindow("browser");
    });
  });

  if (showDesktopBtn) {
    showDesktopBtn.addEventListener("click", function () {
      var anyVisible = desktopState.order.some(function (k) { return !desktopState.minimized[k]; });
      if (anyVisible) {
        desktopState.order.forEach(function (k) { minimizeWindow(k); });
      } else if (desktopState.order.length) {
        desktopState.order.forEach(function (k) {
          desktopState.minimized[k] = false;
          var w = getWinEl(k);
          if (w) w.hidden = false;
        });
        focusWindow(desktopState.order[desktopState.order.length - 1]);
      }
    });
  }

  // Dex Desktop internal Browser window tabs
  document.querySelectorAll("[data-win-tab-target]").forEach(function (tabBtn) {
    tabBtn.addEventListener("click", function () {
      var group = tabBtn.getAttribute("data-win-tab-group");
      var targetId = tabBtn.getAttribute("data-win-tab-target");
      document.querySelectorAll('[data-win-tab-group="' + group + '"]').forEach(function (b) {
        b.classList.toggle("active", b === tabBtn);
      });
      document.querySelectorAll('[data-win-pane-group="' + group + '"]').forEach(function (p) {
        p.hidden = p.id !== targetId;
      });
    });
  });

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

  // Re-clamp windows on resize
  window.addEventListener("resize", function () {
    if (activeSiteMode !== "desktop") return;
    desktopState.order.forEach(function (id) {
      var w = getWinEl(id);
      if (w && !desktopState.minimized[id]) applyWindowBounds(w, id);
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

  // 6. Adaptive Icon Simulator (shared across Browser Mode & Desktop Icons Window)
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

  // 7. Copy Gradle commands
  var copyBtn = document.getElementById("copyBuildCmd");
  var cmdText = document.getElementById("buildCmdText");
  if (copyBtn && cmdText) {
    var copyFeedback = document.getElementById("copyFeedback");
    copyBtn.addEventListener("click", function () {
      var promise = navigator.clipboard && navigator.clipboard.writeText
        ? navigator.clipboard.writeText(cmdText.textContent.trim())
        : Promise.reject(new Error("Clipboard unavailable"));
      promise.then(function () {
        copyBtn.textContent = "Copied";
        if (copyFeedback) copyFeedback.textContent = "Commands copied to clipboard.";
      }).catch(function () {
        copyBtn.textContent = "Copy manually";
        if (copyFeedback) copyFeedback.textContent = "Clipboard access unavailable. Select and copy manually.";
      }).finally(function () {
        setTimeout(function () { copyBtn.textContent = "Copy"; }, 2200);
      });
    });
  }

  // 8. Screenshot lightbox
  var lightbox = document.getElementById("shotLightbox");
  var lightboxImg = document.getElementById("shotLightboxImg");
  var lightboxCaption = document.getElementById("shotLightboxCaption");
  var lightboxClose = document.getElementById("shotLightboxClose");
  function closeLightbox() {
    if (!lightbox) return;
    lightbox.hidden = true;
    if (lightboxImg) lightboxImg.src = "";
  }
  document.querySelectorAll(".shot-trigger").forEach(function (btn) {
    btn.addEventListener("click", function () {
      if (!lightbox || !lightboxImg || !lightboxCaption) return;
      var src = btn.getAttribute("data-shot") || "";
      var cap = btn.getAttribute("data-caption") || "";
      lightboxImg.src = src;
      lightboxImg.alt = cap;
      lightboxCaption.textContent = cap;
      lightbox.hidden = false;
    });
  });
  if (lightboxClose) lightboxClose.addEventListener("click", closeLightbox);
  if (lightbox) {
    lightbox.addEventListener("click", function (ev) {
      if (ev.target === lightbox) closeLightbox();
    });
  }
  document.addEventListener("keydown", function (ev) {
    if (ev.key === "Escape") {
      closeLightbox();
      closeBrowserPopovers();
      closeDesktopPopovers();
    }
  });

  // 9. Boot initial mode & default desktop window
  openWindow("browser");
  applySiteMode(activeSiteMode, false);
})();
