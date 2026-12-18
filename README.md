# XBrowser

XBrowser is a fast, lightweight Android web browser built with Kotlin and Jetpack Compose. It combines a modern **Liquid Glass** interface with practical browsing tools: ad blocking, link repair, private vault, tab management, media tools, and privacy controls.

The v8.0.0 release focuses on a cleaner, friendlier interface while keeping the browser engine and existing features intact.

## Screenshots

### Home, onboarding, and browsing

| Home | Onboarding | Loaded page |
| --- | --- | --- |
| <img src="docs/screenshots/home.png" width="220" alt="XBrowser home screen with Liquid Glass search bar and cached favicons"> | <img src="docs/screenshots/onboarding.png" width="220" alt="XBrowser onboarding with live theme preview"> | <img src="docs/screenshots/page.png" width="220" alt="Wikipedia loaded with HTTPS lock indicator"> |

### Control Center and privacy sheets

| Control Center | Privacy dashboard | Private vault |
| --- | --- | --- |
| <img src="docs/screenshots/control-center.png" width="220" alt="Control Center while viewing a page with Current page actions first"> | <img src="docs/screenshots/privacy.png" width="220" alt="Privacy dashboard with three key metrics and loaded filter count"> | <img src="docs/screenshots/vault.png" width="220" alt="Private vault first-open PIN setup screen"> |

### Error states

| Offline | Invalid SSL certificate |
| --- | --- |
| <img src="docs/screenshots/offline.png" width="220" alt="Offline error screen with reason and Reload button"> | <img src="docs/screenshots/ssl-error.png" width="220" alt="Expired certificate SSL error screen with Reload button"> |

## Highlights

### Liquid Glass interface

- Floating bottom navigation bar built with the **miuix-blur** library (`top.yukonga.miuix.kmp:miuix-blur:0.9.4-rc01`). The bar uses the library pipeline `drawBackdrop` + `blur` + a `lens` refraction effect, plus a translucent surface tint and bloom-stroke highlight.
- Minimal home page with a prominent liquid-glass search bar, cached site favicons for shortcuts, and quick access through the bottom navigation bar.
- Glass top address bar with suggestions, site security state, reload/stop, and optional AI button.
- Shared sheet system with a fixed 48dp close button, consistent primary/secondary buttons, opaque surfaces, and readable contrast in both dark and light themes.

### Redesigned app icon

- New adaptive icon (background, foreground, and Android 13+ monochrome layer) generated from the new XBrowser logo.
- New logo is also used on the home page and onboarding screen.
- Accent colors are aligned with the logo palette: `#4f8dff`, `#8b5cff`, and `#7df4ff`.

### Faster and safer browsing

- **Strict HTTPS state:** the lock indicator only appears after a page finishes loading over a valid HTTPS connection.
- **Error screen with reason:** offline, DNS, connection, timeout, SSL, and filter-blocked pages show a clear Vietnamese explanation with a **Reload** action.
- **Smooth loading bar:** a thin progress indicator sits below the address bar and animates smoothly while pages load.
- **Link repair confirmation:** when “Smart link repair” is enabled, decoded links are shown and require confirmation before opening.
- **Clean URL undo:** tracking parameters are removed by default, with a temporary **Undo** action to reload the original URL.
- **Ad filter auto-load:** the dynamic filter list loads automatically on first run; the privacy dashboard shows the loaded domain count and update time, or an error with a **Retry** action.

### Control Center

- Four sections: **Quick**, **Security**, **Appearance**, and **Tools**.
- When viewing a page, the **Current page** grid appears first with eight actions: add bookmark, translate, find in page, desktop mode, reader mode, screenshot, save PDF, and site permissions.
- Global quick row: bookmarks, history, downloads, and private vault.
- Compact dismissible Google sign-in banner (hidden when signed in).
- Address bar position selector (**Top** / **Bottom**, default Top) with auto-hide while scrolling down and reveal while scrolling up.

### Onboarding

- Three-step onboarding with live theme previews and small theme illustrations.
- Smart link repair is off by default; Clean URL is on by default with Undo support.
- One language and one brand name throughout: **XBrowser**.

### Sheets, privacy, and vault

- **Privacy dashboard:** three primary metrics (ads blocked, trackers removed, estimated data saved), extra zero-value tiles hidden, and cache/diagnostics moved under **Advanced**.
- **Reset confirmation:** resetting statistics explains exactly what is deleted and asks for confirmation.
- **Single statistics source:** the home “blocked” pill and the privacy tiles are computed from the same `PrivacyStatsSnapshot`.
- **Private vault:** first open requires setting a 4-digit PIN or using biometrics; encryption is a clear “Encrypt files” switch with a one-line description.
- **Google account sheet:** split into account, Drive backup/sync, sync data, and Google utilities sections. Gemini visibility is configured under Tools → AI.
- **Speed test:** mobile-data warning, explanations for Ping/Jitter, `—` before measuring, and labelled progress.

## Requirements

- Android 13 or newer (API 33+; required by `miuix-blur`)
- JDK 17+
- Android SDK with compile SDK 37 / target SDK 36

## Build

```bash
./gradlew :app:compileDebugKotlin
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleRelease
```

Release builds enable R8 minification and resource shrinking. To sign with a fixed keystore, export:

```bash
export ORCA_ANDROID_KEYSTORE_PATH=/path/to/release.keystore
export ORCA_ANDROID_KEYSTORE_PASSWORD=...
export ORCA_ANDROID_KEY_ALIAS=...
export ORCA_ANDROID_KEY_PASSWORD=...
```

The release APK is produced at:

```text
app/build/outputs/apk/release/app-release.apk
```

A 512×512 PNG export of the app icon is available at `release/xbrowser-icon-512.png`.

## Project structure

```text
app/src/main/java/com/xbrowser/turbo/
  MainActivity.kt            Browser UI, WebView, sheets, vault, speed test
  LiquidGlassChrome.kt       Liquid Glass nav bar, sheets, buttons, error pane
  liquid/                    Lens refraction shader, vibrancy, combined backdrop
  CommercialOverlays.kt      Onboarding, privacy dashboard, password vault
  FlagshipOverlays.kt        Per-site controls, download queue
  BrowserTab.kt              Tab model, themes, settings enums
  BrowserDataStore.kt        Bookmarks, history, downloads, session storage
  FaviconLoader.kt           Cached site favicon loader
  AdBlockEngine.kt           Ad/tracker filtering rules and injected scripts
  NetworkSpeedTester.kt      Ping, jitter, download and upload measurement
  GoogleAccountSyncManager.kt Account profile and Drive sync helpers
  PrivateVaultManager.kt     Private vault storage and export helpers
app/src/main/res/
  drawable/ic_launcher_*.xml Adaptive icon vectors and monochrome layer
  mipmap-*/                  Legacy launcher icons and round variants
```

## Verification

- Kotlin compile, unit tests (`PrivacyStatsTest`, `SmartLinkRepairEngineTest`, `EnginePlusCoreTest`, `ChineseViSubtitleEngineTest`, `CommercialEnginesTest`), lint, and release assembly are run with Gradle.
- Release APK is tested on an Android emulator (API 36) and installed with `adb install -r`.
- Core load checks: `wikipedia.org`, `example.com`, offline/airplane mode, and `expired.badssl.com`.

## Privacy

- No analytics or tracking SDKs.
- Browsing data, bookmarks, history, saved passwords, and private vault files stay on the device.
- Private vault files can be encrypted with an AndroidKeystore-backed key.
- Google sign-in uses a WebView session and optional user-chosen Google Drive file for sync.

## License

Source code is provided as-is for personal use and learning.
