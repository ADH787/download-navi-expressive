> [!IMPORTANT]
> **This is an unofficial, AI-assisted standalone build of Download Navi.**
> It is not affiliated with, endorsed by, or maintained by Tachibana General
> Laboratories or the original author. This is an independent standalone repository,
> not a GitHub fork; it is based on the upstream source. The Material You / Material 3 Expressive
> redesign, Compose UI, settings screens, icon/splash integration and related build
> changes were produced with AI assistance (**OpenCode coding agent, DeepSeek V4.1
> Flash**) under the direction of the repository maintainer, [@ADH787](https://github.com/ADH787).
> The original download engine and GPL-3.0 code remain under their original copyright.
> See [AI_DISCLOSURE.md](AI_DISCLOSURE.md), [REDESIGN.md](REDESIGN.md) and
> [LICENSE.md](LICENSE.md).

# Download Navi — AI-assisted Material You build

![Download Navi](fastlane/metadata/android/en-US/images/featureGraphic.png)

An unofficial standalone build of the Download Navi Android download manager, with the
foreground UI rebuilt in Kotlin + Jetpack Compose using Material 3 Expressive.
The original download engine, service, Room database and repositories are retained.

## Download

[![Latest release](https://img.shields.io/github/v/release/ADH787/download-navi-expressive?include_prereleases&label=release)](https://github.com/ADH787/download-navi-expressive/releases)

- **Debug APK:** [DownloadNavi-expressive-debug.apk](https://github.com/ADH787/download-navi-expressive/releases/download/v1.6.7-expressive/DownloadNavi-expressive-debug.apk)
- **Source code:** this repository; every GitHub release also includes automatic
  source archives plus an explicit source ZIP asset.

The APK is debug-signed. If an upstream release build is installed with a different
signature, uninstall it first (doing so will remove app data). The package id remains
`com.tachibana.downloader` so debug builds can update over each other.

## Screenshots

<p align="center">
  <img src="docs/screenshots/downloads.png" width="320" alt="Downloads screen" />
  <img src="docs/screenshots/settings.png" width="320" alt="Settings screen" />
</p>

## Changes in this build (AI-assisted)

- Kotlin + Jetpack Compose **Material You / Material 3 Expressive** foreground UI
- **System** (default), **Light**, **Dark** and optional **AMOLED** themes
- Material You dynamic colour on Android 12+
- Redesigned Downloads screen with live speed, progress, filters, search, sorting,
  details sheet and item actions
- Compose add-download sheet backed by the original `AddDownloadViewModel`
- All original settings retained, now in full-width expressive rows
- New adaptive launcher icon, dark splash, legacy icons and add-download shortcut
- Original download engine, background service, notifications and database retained

See [REDESIGN.md](REDESIGN.md) for the full change list and settings-parity checklist.

## Features

- Free and open-source software (GPL-3.0)
- Pause and resume downloads
- Simultaneous downloads (default 3) and multi-part downloading (up to 16)
- Background downloading
- Unmetered-connections-only and roaming controls
- User-agent controls
- MD5 and SHA-256 checksum calculation
- Power management and battery control
- Speed limit and retry controls
- Automatic archive decompression (ZIP, TAR, 7z, etc. on supported Android versions)
- Configurable storage and move-after-download folders

## Build

Requirements: JDK 17+ (JDK 21 tested) and Android SDK platform 37.

```bash
JAVA_HOME=/path/to/jdk-21 ./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

The Gradle configuration prefers the Aliyun Google Maven mirror because the build
environment cannot reach `dl.google.com`; `google()` and Maven Central are configured
as fallbacks.

## Upstream, attribution and license

This is an unofficial standalone build based on **Download Navi**, originally by Tachibana General
Laboratories, LLC and Yaroslav Pronin. Upstream copyright notices are retained in the
source files. This independent repository is **not** a GitHub fork and is **not** affiliated
with or endorsed by the upstream project.

This repository remains licensed under the **GNU GPL v3.0**; see [LICENSE.md](LICENSE.md).
Bundled fonts and their licenses are documented in [AI_DISCLOSURE.md](AI_DISCLOSURE.md)
and `app/src/main/assets/`.

## Privacy

See [PRIVACY.md](PRIVACY.md).
