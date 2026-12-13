# AI Assistance & Standalone Repository Disclosure

This repository is an **unofficial standalone build** based on
[Download Navi](https://github.com/TachibanaGeneralLaboratories/download-navi),
originally by Tachibana General Laboratories, LLC and Yaroslav Pronin.
This repository is **not affiliated with, sponsored by, or endorsed by** the upstream
project or its authors. It is an independent standalone repository, not a GitHub fork.

## AI-assisted changes

The following changes in this repository were produced with AI assistance, using the
**OpenCode coding agent with the DeepSeek V4.1 Flash model**, under the direction of
the repository maintainer ([@ADH787](https://github.com/ADH787)):

- The Kotlin + Jetpack Compose **Material You / Material 3 Expressive** foreground UI
- The redesigned downloads screen, add-download sheet, details sheet and settings hub
- System/Light/Dark/AMOLED theme handling and the settings-parity work
- Integration of the icon, splash, legacy and shortcut artwork supplied by the
  maintainer
- Build modernization (AGP/Kotlin/Compose versions), documentation and refactoring
- Small compatibility changes such as pointing notification intents at the new
  launcher activity and fixing the pending-notification preference key

The download engine, service, Room database, repositories and most original Java
code remain upstream work.

The maintainer chose the design direction, supplied the icon artwork, and installed
and tested the generated debug builds. The upstream authors have not reviewed,
approved or tested these changes.

## Licensing and attribution

- This repository remains licensed under the **GNU GPL v3.0**; see [LICENSE.md](LICENSE.md).
- Original copyright notices are retained. © Tachibana General Laboratories, LLC and
  Yaroslav Pronin.
- The bundled **Google Sans Flex** font is © Google LLC, licensed under the SIL Open
  Font License 1.1 (`app/src/main/assets/OFL-GoogleSansFlex.txt`).
- The app icon artwork was supplied by the repository maintainer. It is included at the
  maintainer's direction and is not claimed as original work by this repository; verify
  redistribution rights before using it commercially.
- This repository is provided **without warranty**, as described by the GPL. AI-assisted
  changes may contain mistakes; test before relying on them.
