> **Unofficial, AI-assisted standalone build.** The Compose redesign and related changes were
> produced with AI assistance; see [AI_DISCLOSURE.md](AI_DISCLOSURE.md).

# Download Navi — Material 3 Expressive redesign

This branch keeps the original download engine, service, Room database, notifications
and all existing preference keys, and replaces the **foreground UI** with a Kotlin +
Jetpack Compose Material 3 Expressive interface.

The design language follows the **ii-tools** app
(<https://github.com/P3DROVFX/ii-tools>): Material You dynamic colour,
`MaterialExpressiveTheme`, expressive motion, large tonal cards with Material Shapes,
pill navigation, and Google Sans Flex typography. ii-tools is GPL-3.0, so its design
approach is compatible with Download Navi's GPL-3.0.

## What is new

- `ComposeMainActivity` is the launcher. It hosts:
  - **Downloads**: expressive hero card with live speed, filter pills, search, sort,
    animated progress, per-item actions and a bottom-sheet details view. The title
    takes the full header width; search and sort sit with the filter pills.
  - **Settings**: a compact hub of full-width expressive rows — icon, title, summary,
    option-count pill and chevron — plus dedicated screens for every existing setting.
  - **New download**: a Compose bottom sheet that reuses the original
    `AddDownloadViewModel` for URL fetching, metadata, file naming and enqueueing.
- **Themes**: *System* is the default (follows the device light/dark mode), with
  *Light*, *Dark* and optional *Black · AMOLED* choices. AMOLED turns surfaces to
  true black while keeping the Material You accents.
- **Dynamic colour** (Android 12+) can be toggled in Appearance.
- **New icon and splash**: the supplied full-bleed teal/cyan/yellow artwork. The
  launcher uses it directly as the adaptive background (so the ring/glyph keep their
  designed margin and are not zoomed), while the splash, legacy icons and add shortcut
  use a rounded-corner copy of the same artwork.
- The bundled **Google Sans Flex** font is © Google LLC, SIL OFL 1.1; the licence is at
  `app/src/main/assets/OFL-GoogleSansFlex.txt`.

## Settings parity

Every key from the original preference XML is still wired to the same
`SettingsRepository`. Nothing was dropped:

| Screen | Keys / actions |
| --- | --- |
| Appearance | `pref_key_theme`, `pref_key_progress_notify`, `pref_key_finish_notify`, `pref_key_pending_notify`, `pref_key_play_sound_notify`, `pref_key_notify_sound`, `pref_key_led_indicator_notify`, `pref_key_led_indicator_color_notify`, `pref_key_vibration_notify` |
| Notifications | all of the above notification switches + a shortcut to Android's notification settings |
| Behavior | `pref_key_umnetered_connections_only`, `pref_key_enable_roaming`, `pref_key_autostart`, `pref_key_auto_connect`, `pref_key_replace_duplicate_downloads`, `pref_key_timeout`, `pref_key_user_agent` |
| Power | `pref_key_cpu_do_not_sleep`, `pref_key_download_only_when_charging`, `pref_key_battery_control`, `pref_key_custom_battery_control`, `pref_key_custom_battery_control_value` |
| Limitations | `pref_key_max_active_downloads`, `pref_key_max_download_retries`, `pref_key_speed_limit` |
| Storage | `pref_key_save_downloads_in`, `pref_key_move_after_download`, `pref_key_move_after_download_in`, `pref_key_delete_file_if_error`, `pref_key_preallocate_disk_space` |
| Browser | every key from `pref_browser.xml` (address bar, search engine, start page, JavaScript, Do Not Track, popups, cookies + delete, caching + clear, launcher icon, disable-from-system, hide menu icon) |
| About | version, source, GPL-3.0, design credit, font licence |

Legacy notification extras (sound/LED/vibration) are shown on Android < 8 only, matching
the original app; on newer versions they are managed by the system and the app links to
the system notification settings.

## Scope notes

- The **browser screen is not redesigned or shown in the new navigation**, as
  requested. The browser settings are all preserved in Settings → Browser.
- Share/VIEW intents still open the original `AddDownloadActivity` (fully functional);
  the new `+` button opens the Compose sheet.
- Batch/multi-select was intentionally left out of this first pass; every item still has
  pause/resume, retry, open, share, details and delete actions.
- The original drawer's category and date-added filters are not in this first pass;
  status filter pills and six sort orders are.
- The download service, engine, database, repositories and notification channels were
  not modified except for pointing notification clicks at the new launcher activity
  (plus a one-line fix so the “pending notification” switch stores its own key).
- Verified with `:app:assembleDebug`. There is no usable emulator system image in this
  environment, so the APK has not been smoke-tested on-device here.

## Build

- JDK 17+ (JDK 21 tested)
- Android SDK platform 37 (`compileSdk 37`; the old app targeted 33 and that is kept so
  the pre-Android-14 foreground-service behaviour of the engine is unchanged)
- AGP 9.5.1 / Kotlin 2.4.21 / Compose BOM 2026.09.00 / Material3 1.5.0
- This network cannot reach `dl.google.com`, so `settings.gradle` uses the Aliyun
  Google Maven mirror. Replace it with `google()` if you build elsewhere.

```bash
JAVA_HOME=/path/to/jdk-21 ./gradlew :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Source map

- `app/src/main/kotlin/com/tachibana/downloader/ui/compose/`
  - `ComposeMainActivity.kt` — launcher
  - `DownloadNaviApp.kt` — shell, pill navigation, add-sheet host
  - `DownloadsScreen.kt` — downloads list, hero, details and delete dialogs
  - `AddDownloadSheet.kt` — Compose add-download flow on the original view model
  - `SettingsScreen.kt` / `SettingsDetails.kt` — settings hub and every section
  - `SettingsState.kt` — observable window over the legacy `SettingsRepository`
  - `DownloadsViewModel.kt` — Room/Rx bridge to Compose state
  - `Components.kt`, `Format.kt`, `theme/` — design system pieces
