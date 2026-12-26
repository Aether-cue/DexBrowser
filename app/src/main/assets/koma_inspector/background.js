// Lightweight background host to keep the built-in Koma Inspector extension
// registered with GeckoView's WebExtensionController, ready for native messaging,
// and able to serve cached Material You state immediately at document_start.
(function () {
  let cachedM3 = { enabled: false, palette: null };

  try {
    if (browser && browser.runtime && browser.runtime.onConnect) {
      browser.runtime.onConnect.addListener(() => {});
    }
    if (browser && browser.runtime && browser.runtime.onMessage) {
      browser.runtime.onMessage.addListener((msg) => {
        if (!msg || typeof msg !== "object") return undefined;
        if (msg.type === "cache_m3") {
          cachedM3 = {
            enabled: !!msg.enabled,
            palette: msg.palette || null,
          };
          return undefined;
        }
        if (msg.type === "get_m3") {
          return Promise.resolve(cachedM3);
        }
        return undefined;
      });
    }
  } catch (_) {}
})();
