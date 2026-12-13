> [!IMPORTANT]
> **This is an unofficial, AI-assisted standalone build of Download Navi.**
> It is not affiliated with or endorsed by Tachibana General Laboratories or the
> original author. This is an independent standalone repository, not a GitHub fork;
> it is based on the upstream source. The Material You / Material 3 Expressive redesign, Compose UI,
> settings screens, icon/splash integration and related build changes were produced
> with AI assistance (**OpenCode coding agent, DeepSeek V4.1 Flash**) under the
> direction of the repository maintainer, [@ADH787](https://github.com/ADH787).
> The original download engine and GPL-3.0 code remain under their original
> copyright. See [AI_DISCLOSURE.md](AI_DISCLOSURE.md), [REDESIGN.md](REDESIGN.md)
> and [LICENSE.md](LICENSE.md). The F-Droid/GitHub/direct-download links below point
> to the **upstream** project, not this build.

## Download

Debug APK builds are published on the [Releases page](https://github.com/ADH787/download-navi-expressive/releases). The current APK is an AI-assisted, debug-signed build (Android 7.0+).

[![Releases](https://img.shields.io/github/downloads/TachibanaGeneralLaboratories/download-navi/total.svg)](https://github.com/TachibanaGeneralLaboratories/download-navi/releases)
[![Crowdin](https://d322cqt584bo4o.cloudfront.net/download-navi/localized.svg)](https://crowdin.com/project/download-navi)
[![Matrix Room](https://img.shields.io/matrix/download-navi:matrix.org?label=Matrix%20Room)](https://matrix.to/#download-navi:matrix.org)
[![Chat - Telegram](https://img.shields.io/badge/chat-Telegram-blue.svg)](https://t.me/DownloadNavi)
[<img alt="Coverity Scan Build Status" src="https://scan.coverity.com/projects/20752/badge.svg">](https://scan.coverity.com/projects/download-navi)

Download Navi
=====================

![Download Navi](fastlane/metadata/android/en-US/images/featureGraphic.png)

[<img alt="Get it on F-Droid" height="80" src="https://tachibanagenerallaboratories.github.io/images/badges/F-Droid/get-it-on.png">](https://f-droid.org/en/packages/com.tachibana.downloader/)
[<img alt="Get it on OpenAPK" height="80" src="https://www.openapk.net/images/openapk-badge.png">](https://www.openapk.net/download-navi/com.tachibana.downloader/)
[<img alt="Get it on GitHub" height="80" src="https://tachibanagenerallaboratories.github.io/images/badges/GitHub/get-it-on-github.png">](https://github.com/TachibanaGeneralLaboratories/download-navi/releases)
[<img alt="Direct APK Download" height="80" src="https://tachibanagenerallaboratories.github.io/images/badges/Direct%20Download/direct-apk-download.png">](https://proninyaroslav.ru/ftp/download_navi/)

Download Navi is a free and Open Source download manager for Android 4.4+.

## Changes in this build (AI-assisted)

This repository replaces the foreground Android UI with a Kotlin + Jetpack Compose
Material 3 Expressive interface, including Material You dynamic colour,
System/Light/Dark/AMOLED themes, a redesigned settings hub with full-width rows,
a Compose add-download sheet, and new adaptive/splash icons. The original download
engine, service, database and repositories are retained.

- [REDESIGN.md](REDESIGN.md) — what changed and the settings-parity checklist
- [AI_DISCLOSURE.md](AI_DISCLOSURE.md) — scope of AI assistance and licensing notes
- Build with `JAVA_HOME=/path/to/jdk-21 ./gradlew :app:assembleDebug`; the APK is at
  `app/build/outputs/apk/debug/app-debug.apk`

## 📋 Features

 - Free and Open Source software (FOSS)
 - Material Design
 - Multiple themes (Light, Dark, Black)
 - Android TV support
 - Chrome OS support
 - Pause and resume downloads
 - Browsers support
 - Built-in browser
 - Simultaneous downloads (default 3)
 - Multi part downloading (max 16)
 - Download files in background
 - Unmetered connections only support (ex. Wi-Fi)
 - Roaming controls
 - User agent controls
 - Calculate hash value (MD5 & SHA-256)
 - Power Management and battery control
 - Various automatic actions after finishing download
 - Speed limit
 - [Android 8.0+] Auto-uncompress archive. Archiver formats: zip, tar, 7z, ar, cpio, dump. Compressor formats: gzip, bzip2, xz, lzma, Pack200, DEFLATE, DEFLATE64, Z

## Donation

If you like Download Navi you can support developer with these methods. If you have problems with payment or you want to donate in another way, contact me: `proninyaroslav@mail.ru`. Thank you!

 - **Bitcoin**: `12isaLkH8nZ4DkFguVFeYrGHqQi7EEgUrM `
 - **USDT TRC20**: `TK79fzUYwRtmANuLjk1Zzhz3hjTaFQbxfg`
 - **Monero**: `48j4Mo7J7t51EeBf35Lpdmehmi9chUwzSXxHrnjpRJ6fPQafPWvSCdFafw3rA5ZRWievfYEDToNso8VppbJf2RVH9cdZmHa`
 - **PayPal**: [paypal.me/YaroslavPronin](https://paypal.me/YaroslavPronin)
 - **YooMoney (ЮMoney)**: `410011738561939`
 - **Patreon**: [patreon.com/YaroslavPronin](https://patreon.com/YaroslavPronin)
 - **Boosty**: [boosty.to/yaroslavpronin/donate](https://boosty.to/yaroslavpronin/donate)
 - **Amazon.com eGift Cards**: just choose your amount and type e-mail `proninyaroslav@mail.ru`
in the gift card details [smile.amazon.com/gp/product/B004LLIKVU](https://smile.amazon.com/gp/product/B004LLIKVU)
 - **Liberapay**: [![liberapay](https://liberapay.com/assets/widgets/donate.svg)](https://liberapay.com/proninyaroslav/donate)

## 🌍 Translations

Help translate the app at [Hosted Weblate](https://hosted.weblate.org/engage/download-navi/)

![languages](https://hosted.weblate.org/widgets/download-navi/-/multi-auto.svg)

## 🎉 Contributors

Please see [CONTRIBUTING.md](CONTRIBUTING.md)

#### Developers

* [Yaroslav Pronin](https://github.com/proninyaroslav)

#### Logo

* [Patryk Goworowski](https://github.com/Gowsky)

## Screenshots

![phone](/art/screenshots/phone.png) ![phone dark](/art/screenshots/phone_dark.png) ![tablet](/art/screenshots/tablet.png)

## 🔒 Privacy Policy

Please see our [privacy policy](PRIVACY.md).

## 📄 License

[![Large GPLv3 logo with “Free as in Freedom”](https://www.gnu.org/graphics/gplv3-with-text-136x68.png)](http://www.gnu.org/licenses/gpl-3.0.en.html)

    Copyright (C) 2018, 2019 Tachibana General Laboratories, LLC
    Copyright (C) 2018, 2019 Yaroslav Pronin <proninyaroslav@mail.ru>
    This file is part of Download Navi.
    Download Navi is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.
    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.
    You should have received a copy of the GNU General Public License
    along with this program.  If not, see <http://www.gnu.org/licenses/>.
