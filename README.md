# DexBrowser

A customizable Android browser built with Mozilla GeckoView. DexBrowser combines mobile browsing with an optional desktop-style workspace for phones, tablets, foldables, and external displays.

[Project website](https://aether-cue.github.io/DexBrowser/) · [GitHub repository](https://github.com/Aether-cue/DexBrowser) · [Android build workflow](https://github.com/Aether-cue/DexBrowser/actions/workflows/android-build.yml)

## Highlights

- **Desktop-style workspace:** Open browser windows, move and resize them, snap them to screen edges, and organize them across virtual desktops.
- **Mobile browsing:** Switch to a conventional tab-based layout in the app's settings.
- **GeckoView engine:** Uses Mozilla GeckoView 144 with configurable tracking protection, Safe Browsing, HTTPS-only mode, and private tabs.
- **Firefox add-ons:** Supports WebExtensions from Mozilla Add-ons and local `.xpi` files. Compatibility depends on each extension.
- **File tools:** Browse local files, manage downloads, preview common file types, and work with ZIP archives. Android's system file picker is available as an alternative.
- **Dex Store:** Save selected web apps as shortcuts that open in dedicated browser windows.
- **Personalization:** Material You styling, color themes, desktop wallpapers, and launcher icon choices.
- **Local browser data:** Bookmarks, browsing history, workspaces, and settings are stored by the app on the device. Sites and extensions you choose to use can still receive the data needed for their services.

## Install a debug APK

DexBrowser currently publishes debug APKs as GitHub Actions artifacts. There is no tagged GitHub Release at the moment.

1. Open the [Android Build & Tests workflow](https://github.com/Aether-cue/DexBrowser/actions/workflows/android-build.yml).
2. Open a successful run on the `main` branch and download the `DexBrowser-debug-apk` artifact.
3. Extract the ZIP file and install the APK on an Android device. Android may ask you to allow installs from the app used to open the APK.
4. Complete the browser setup. On Android 11 or later, the built-in full file manager can request Android's **All files access** permission. This permission is optional for normal browsing; you can use the system file picker instead.

The CI artifact is a debug build intended for testing, not a production release.

## Build and test

### Requirements

- Android 7.0 (API 24) or later to install the app.
- JDK 17.
- Android SDK configured on your machine. The project compiles against Android SDK 37.

The Gradle wrapper is included in the repository.

### Run unit tests

```bash
./gradlew :app:testDebugUnitTest
```

### Build the debug APK

```bash
./gradlew :app:assembleDebug
```

The APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Repository layout

```text
├── .agents/                     # Project continuity notes and technical audits
├── .github/workflows/           # Android CI and GitHub Pages deployment
├── app/                         # Android app (Kotlin, Compose, GeckoView)
│   ├── src/main/assets/         # Bundled browser-extension assets
│   ├── src/main/java/           # App, browser engine, data, and UI code
│   ├── src/main/res/            # Android resources
│   └── src/test/java/           # JVM unit tests
├── docs/                        # GitHub Pages website
├── gradle/libs.versions.toml    # Dependency version catalog
├── build.gradle.kts             # Root Gradle configuration
└── settings.gradle.kts          # Gradle project settings
```

## Project website

The website source is in [`docs/`](docs/) and is deployed to [GitHub Pages](https://aether-cue.github.io/DexBrowser/) when changes to that directory are pushed to the default branch.

## License

This repository does not currently include a `LICENSE` file. No additional license terms are implied by this README.
