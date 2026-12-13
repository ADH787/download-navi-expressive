@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.tachibana.downloader.ui.compose

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.webkit.WebStorage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tachibana.downloader.R
import com.tachibana.downloader.core.system.SystemFacadeHelper
import com.tachibana.downloader.core.utils.Utils
import kotlin.math.roundToInt

@Composable
fun BehaviorSettings(state: SettingsState) {
    val context = LocalContext.current
    val pref = state.pref
    val lowLevel = Utils.getDefaultBatteryLowLevel()

    var editTimeout by rememberSaveable { mutableStateOf(false) }
    var editUserAgent by rememberSaveable { mutableStateOf(false) }
    var showCustomBatteryConfirm by rememberSaveable { mutableStateOf(false) }
    var editBatteryLevel by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        SettingsGroup(title = stringResource(R.string.pref_header_behavior)) {
            SwitchRow(
                icon = Icons.Rounded.Wifi,
                title = stringResource(R.string.pref_umnetered_connections_only_title),
                subtitle = stringResource(R.string.pref_umnetered_connections_only_summary),
                checked = pref.unmeteredConnectionsOnly(),
                onCheckedChange = { state.update { pref.unmeteredConnectionsOnly(it) } },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.Public,
                title = stringResource(R.string.pref_enable_roaming_title),
                subtitle = stringResource(R.string.pref_enable_roaming_summary),
                checked = pref.enableRoaming(),
                onCheckedChange = { state.update { pref.enableRoaming(it) } },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.Autorenew,
                title = stringResource(R.string.pref_autostart_title),
                subtitle = stringResource(R.string.pref_autostart_summary),
                checked = pref.autostart(),
                onCheckedChange = { checked ->
                    state.update {
                        pref.autostart(checked)
                        Utils.enableBootReceiver(context, checked)
                    }
                },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.Link,
                title = stringResource(R.string.pref_auto_connect_title),
                subtitle = stringResource(R.string.pref_auto_connect_summary),
                checked = pref.autoConnect(),
                onCheckedChange = { state.update { pref.autoConnect(it) } },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.ContentCopy,
                title = stringResource(R.string.pref_replace_duplicate_downloads_title),
                subtitle = stringResource(R.string.pref_replace_duplicate_downloads_summary),
                checked = pref.replaceDuplicateDownloads(),
                onCheckedChange = { state.update { pref.replaceDuplicateDownloads(it) } },
            )
            RowDivider()
            ValueRow(
                icon = Icons.Rounded.Timer,
                title = stringResource(R.string.pref_timeout_title),
                subtitle = stringResource(R.string.pref_timeout_summary),
                value = "${pref.timeout()} ms",
                onClick = { editTimeout = true },
            )
            RowDivider()
            ValueRow(
                icon = Icons.Rounded.Language,
                title = stringResource(R.string.default_user_agent),
                subtitle = stringResource(R.string.user_agent_hint),
                value = pref.userAgent().take(42) + if (pref.userAgent().length > 42) "…" else "",
                onClick = { editUserAgent = true },
            )
        }

        SettingsGroup(title = stringResource(R.string.pref_power_management_category)) {
            SwitchRow(
                icon = Icons.Rounded.Bolt,
                title = stringResource(R.string.pref_cpu_do_not_sleep_title),
                subtitle = stringResource(R.string.pref_cpu_do_not_sleep_summary),
                checked = pref.cpuDoNotSleep(),
                onCheckedChange = { state.update { pref.cpuDoNotSleep(it) } },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.BatteryChargingFull,
                title = stringResource(R.string.pref_download_only_when_charging_title),
                subtitle = stringResource(R.string.pref_download_only_when_charging_summary),
                checked = pref.onlyCharging(),
                onCheckedChange = { checked ->
                    state.update {
                        pref.onlyCharging(checked)
                        if (!checked) {
                            pref.batteryControl(false)
                            pref.customBatteryControl(false)
                        }
                    }
                },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.BatterySaver,
                title = stringResource(R.string.pref_battery_control_title),
                subtitle = context.getString(R.string.pref_battery_control_summary, lowLevel),
                checked = pref.batteryControl(),
                enabled = pref.onlyCharging(),
                onCheckedChange = { checked ->
                    state.update { pref.batteryControl(checked) }
                },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.BatteryAlert,
                title = stringResource(R.string.pref_custom_battery_control_title),
                subtitle = context.getString(R.string.pref_custom_battery_control_summary, lowLevel),
                checked = pref.customBatteryControl(),
                enabled = pref.onlyCharging() && pref.batteryControl(),
                onCheckedChange = { checked ->
                    if (checked) {
                        showCustomBatteryConfirm = true
                    } else {
                        state.update { pref.customBatteryControl(false) }
                    }
                },
            )
            if (pref.customBatteryControl()) {
                RowDivider()
                ValueRow(
                    icon = Icons.Rounded.BatteryAlert,
                    title = stringResource(R.string.pref_custom_battery_control_value_title),
                    value = "${pref.customBatteryControlValue()}%",
                    onClick = { editBatteryLevel = true },
                )
            }
            RowDivider()
            SettingRow(
                icon = Icons.Rounded.BatterySaver,
                title = stringResource(R.string.battery_optimization_title),
                subtitle = stringResource(R.string.battery_optimization_summary),
                onClick = { Utils.requestDisableBatteryOptimization(context) },
            )
        }
    }

    if (editTimeout) {
        NumberInputDialog(
            title = stringResource(R.string.pref_timeout_title),
            initial = pref.timeout().toLong(),
            min = 0,
            max = Int.MAX_VALUE.toLong(),
            suffix = "ms",
            onConfirm = { state.update { pref.timeout(it.toInt()) } },
            onDismiss = { editTimeout = false },
        )
    }

    if (editUserAgent) {
        TextInputDialog(
            title = stringResource(R.string.default_user_agent),
            initial = pref.userAgent(),
            onConfirm = { if (it.isNotBlank()) state.update { pref.userAgent(it) } },
            onDismiss = { editUserAgent = false },
        )
    }

    if (showCustomBatteryConfirm) {
        ConfirmDialog(
            title = stringResource(R.string.warning),
            message = stringResource(R.string.pref_custom_battery_control_dialog_summary),
            confirmLabel = stringResource(R.string.yes),
            onConfirm = {
                state.update { pref.customBatteryControl(true) }
            },
            onDismiss = { showCustomBatteryConfirm = false },
        )
    }

    if (editBatteryLevel) {
        BatteryThresholdDialog(
            initial = pref.customBatteryControlValue(),
            onConfirm = { state.update { pref.customBatteryControlValue(it) } },
            onDismiss = { editBatteryLevel = false },
        )
    }
}

@Composable
fun LimitsSettings(state: SettingsState) {
    val pref = state.pref
    var editActive by rememberSaveable { mutableStateOf(false) }
    var editRetries by rememberSaveable { mutableStateOf(false) }
    var editSpeed by rememberSaveable { mutableStateOf(false) }

    SettingsGroup(title = stringResource(R.string.pref_header_limitations)) {
        ValueRow(
            icon = Icons.Rounded.Apps,
            title = stringResource(R.string.pref_max_active_downloads_title),
            value = pref.maxActiveDownloads().toString(),
            onClick = { editActive = true },
        )
        RowDivider()
        ValueRow(
            icon = Icons.Rounded.Autorenew,
            title = stringResource(R.string.pref_max_download_retries_title),
            subtitle = stringResource(R.string.pref_max_download_retries_dialog_msg),
            value = pref.maxDownloadRetries().toString(),
            onClick = { editRetries = true },
        )
        RowDivider()
        ValueRow(
            icon = Icons.Rounded.Web,
            title = stringResource(R.string.pref_speed_limit_title),
            subtitle = stringResource(R.string.pref_speed_limit_dialog_hint),
            value = "${pref.speedLimit()} KiB/s",
            onClick = { editSpeed = true },
        )
    }

    if (editActive) {
        NumberInputDialog(
            title = stringResource(R.string.pref_max_active_downloads_title),
            initial = pref.maxActiveDownloads().toLong(),
            min = 1,
            max = Int.MAX_VALUE.toLong(),
            onConfirm = { state.update { pref.maxActiveDownloads(it.toInt()) } },
            onDismiss = { editActive = false },
        )
    }
    if (editRetries) {
        NumberInputDialog(
            title = stringResource(R.string.pref_max_download_retries_title),
            initial = pref.maxDownloadRetries().toLong(),
            min = 0,
            max = Int.MAX_VALUE.toLong(),
            onConfirm = { state.update { pref.maxDownloadRetries(it.toInt()) } },
            onDismiss = { editRetries = false },
        )
    }
    if (editSpeed) {
        NumberInputDialog(
            title = stringResource(R.string.pref_speed_limit_title),
            initial = pref.speedLimit().toLong(),
            min = 0,
            max = Int.MAX_VALUE.toLong(),
            suffix = "KiB/s",
            onConfirm = { state.update { pref.speedLimit(it.toInt()) } },
            onDismiss = { editSpeed = false },
        )
    }
}

@Composable
fun StorageSettings(state: SettingsState, onMessage: (String) -> Unit) {
    val context = LocalContext.current
    val pref = state.pref
    val fs = remember { SystemFacadeHelper.getFileSystemFacade(context) }
    var dirTarget by rememberSaveable { mutableStateOf<String?>(null) }

    fun dirName(value: String?): String {
        if (!value.isNullOrBlank()) {
            runCatching { fs.getDirName(Uri.parse(value)) }.getOrNull()?.let { return it }
            return value
        }
        return fs.getDefaultDownloadPath().orEmpty()
    }

    val dirPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        val target = dirTarget
        if (uri != null && target != null) {
            fs.takePermissions(uri)
            state.update {
                if (target == "save") pref.saveDownloadsIn(uri.toString())
                else pref.moveAfterDownloadIn(uri.toString())
            }
        }
        dirTarget = null
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        SettingsGroup {
            ValueRow(
                icon = Icons.Rounded.Folder,
                title = stringResource(R.string.pref_save_downloads_in_title),
                value = dirName(pref.saveDownloadsIn()),
                onClick = {
                    dirTarget = "save"
                    dirPicker.launch(null)
                },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.DeleteSweep,
                title = stringResource(R.string.pref_delete_file_if_error_title),
                checked = pref.deleteFileIfError(),
                onCheckedChange = { state.update { pref.deleteFileIfError(it) } },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.Storage,
                title = stringResource(R.string.pref_preallocate_disk_space_title),
                subtitle = stringResource(R.string.pref_preallocate_disk_space_summary),
                checked = pref.preallocateDiskSpace(),
                onCheckedChange = { state.update { pref.preallocateDiskSpace(it) } },
            )
        }

        SettingsGroup(title = stringResource(R.string.pref_move_after_download_title)) {
            SwitchRow(
                icon = Icons.Rounded.DriveFileMove,
                title = stringResource(R.string.pref_move_after_download_title),
                checked = pref.moveAfterDownload(),
                onCheckedChange = { state.update { pref.moveAfterDownload(it) } },
            )
            RowDivider()
            ValueRow(
                icon = Icons.Rounded.Folder,
                title = stringResource(R.string.pref_move_after_download_in_title),
                value = dirName(pref.moveAfterDownloadIn()),
                onClick = {
                    if (!pref.moveAfterDownload()) {
                        onMessage(context.getString(R.string.enable_move_first))
                    } else {
                        dirTarget = "move"
                        dirPicker.launch(null)
                    }
                },
            )
        }
    }
}

@Composable
fun BrowserSettings(state: SettingsState, onMessage: (String) -> Unit) {
    val context = LocalContext.current
    val pref = state.pref
    val resources = context.resources
    val engineLabels = resources.getStringArray(R.array.pref_browser_search_engine_entries)
    val engineValues = resources.getStringArray(R.array.pref_browser_search_engine_entry_values)

    var showEngine by rememberSaveable { mutableStateOf(false) }
    var editStartPage by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                stringResource(R.string.browser_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(18.dp),
            )
        }

        SettingsGroup {
            SwitchRow(
                icon = Icons.Rounded.Web,
                title = stringResource(R.string.pref_browser_bottom_address_bar_title),
                subtitle = stringResource(R.string.pref_browser_bottom_address_bar_summary),
                checked = pref.browserBottomAddressBar(),
                onCheckedChange = { state.update { pref.browserBottomAddressBar(it) } },
            )
            RowDivider()
            val engineIndex = engineValues.indexOf(pref.browserSearchEngine()).coerceAtLeast(0)
            ValueRow(
                icon = Icons.Rounded.Public,
                title = stringResource(R.string.pref_browser_search_engine_title),
                value = engineLabels.getOrNull(engineIndex) ?: engineLabels.firstOrNull().orEmpty(),
                onClick = { showEngine = true },
            )
            RowDivider()
            ValueRow(
                icon = Icons.Rounded.Home,
                title = stringResource(R.string.pref_browser_start_page_title),
                value = pref.browserStartPage(),
                onClick = { editStartPage = true },
            )
        }

        SettingsGroup {
            SwitchRow(
                icon = Icons.Rounded.Code,
                title = stringResource(R.string.pref_browser_allow_java_script_title),
                checked = pref.browserAllowJavaScript(),
                onCheckedChange = { state.update { pref.browserAllowJavaScript(it) } },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.VisibilityOff,
                title = stringResource(R.string.pref_browser_do_not_track_title),
                subtitle = stringResource(R.string.pref_browser_do_not_track_summary),
                checked = pref.browserDoNotTrack(),
                onCheckedChange = { state.update { pref.browserDoNotTrack(it) } },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.Apps,
                title = stringResource(R.string.pref_browser_allow_popup_windows_title),
                checked = pref.browserAllowPopupWindows(),
                onCheckedChange = { state.update { pref.browserAllowPopupWindows(it) } },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.Cookie,
                title = stringResource(R.string.pref_browser_enable_cookies_title),
                checked = pref.browserEnableCookies(),
                onCheckedChange = { state.update { pref.browserEnableCookies(it) } },
            )
            RowDivider()
            SettingRow(
                icon = Icons.Rounded.Delete,
                title = stringResource(R.string.pref_browser_delete_cookies_title),
                onClick = {
                    Utils.deleteCookies()
                    onMessage(context.getString(R.string.pref_browser_delete_cookies_done))
                },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.Storage,
                title = stringResource(R.string.pref_browser_enable_caching_title),
                checked = pref.browserEnableCaching(),
                onCheckedChange = { state.update { pref.browserEnableCaching(it) } },
            )
            RowDivider()
            SettingRow(
                icon = Icons.Rounded.CleaningServices,
                title = stringResource(R.string.pref_browser_clear_cache_title),
                onClick = {
                    WebStorage.getInstance().deleteAllData()
                    onMessage(context.getString(R.string.pref_browser_clear_cache_done))
                },
            )
        }

        SettingsGroup {
            SwitchRow(
                icon = Icons.Rounded.OpenInNew,
                title = stringResource(R.string.pref_browser_launcher_icon_title),
                checked = pref.browserLauncherIcon(),
                onCheckedChange = {
                    state.update { pref.browserLauncherIcon(it) }
                    Utils.enableBrowserLauncherIcon(context, it)
                },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.Visibility,
                title = stringResource(R.string.pref_browser_disable_from_system_title),
                subtitle = stringResource(R.string.pref_browser_disable_from_system_summary),
                checked = pref.browserDisableFromSystem(),
                onCheckedChange = {
                    state.update { pref.browserDisableFromSystem(it) }
                    Utils.disableBrowserFromSystem(context, it)
                },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.VisibilityOff,
                title = stringResource(R.string.pref_browser_hide_menu_icon_title),
                subtitle = stringResource(R.string.pref_browser_hide_menu_icon_summary),
                checked = pref.browserHideMenuIcon(),
                onCheckedChange = { state.update { pref.browserHideMenuIcon(it) } },
            )
        }
    }

    if (showEngine) {
        RadioChoiceDialog(
            title = stringResource(R.string.pref_browser_search_engine_title),
            entries = engineLabels.zip(engineValues).map { (label, value) -> label to value },
            selected = pref.browserSearchEngine(),
            onSelect = { state.update { pref.browserSearchEngine(it) } },
            onDismiss = { showEngine = false },
        )
    }

    if (editStartPage) {
        TextInputDialog(
            title = stringResource(R.string.pref_browser_start_page_title),
            initial = pref.browserStartPage(),
            onConfirm = { value ->
                val normalized = if (value.isBlank()) {
                    pref.browserStartPage()
                } else if (!value.startsWith(Utils.HTTP_PREFIX)) {
                    "${Utils.HTTP_PREFIX}://$value"
                } else {
                    value
                }
                state.update { pref.browserStartPage(normalized) }
            },
            onDismiss = { editStartPage = false },
        )
    }
}

@Composable
fun AboutSettings(state: SettingsState, onMessage: (String) -> Unit) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        SettingsGroup {
            SettingRow(
                icon = Icons.Rounded.Info,
                title = "Download Navi",
                subtitle = stringResource(R.string.version_label, com.tachibana.downloader.BuildConfig.VERSION_NAME),
            )
            RowDivider()
            SettingRow(
                icon = Icons.Rounded.Code,
                title = stringResource(R.string.source_code),
                subtitle = "github.com/TachibanaGeneralLaboratories/download-navi",
                onClick = { openUrl(context, "https://github.com/TachibanaGeneralLaboratories/download-navi", onMessage) },
            )
            RowDivider()
            SettingRow(
                icon = Icons.Rounded.Description,
                title = "GNU GPL v3.0",
                subtitle = "Free and open source software",
                onClick = { openUrl(context, "https://www.gnu.org/licenses/gpl-3.0.html", onMessage) },
            )
            RowDivider()
            SettingRow(
                icon = Icons.Rounded.Info,
                title = "Design language",
                subtitle = "Material 3 Expressive, after ii-tools",
                onClick = { openUrl(context, "https://github.com/P3DROVFX/ii-tools", onMessage) },
            )
        }
        Text(
            stringResource(R.string.font_credits),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun BatteryThresholdDialog(
    initial: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var value by remember { mutableFloatStateOf(initial.coerceIn(10, 90).toFloat()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pref_custom_battery_control_value_title)) },
        text = {
            Column {
                Text(
                    "${value.roundToInt()}%",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Slider(
                    value = value,
                    onValueChange = { value = it },
                    valueRange = 10f..90f,
                    steps = 15,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm((value / 5f).roundToInt() * 5)
                onDismiss()
            }) { Text(stringResource(R.string.apply)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

private fun openUrl(context: Context, url: String, onMessage: (String) -> Unit) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: Exception) {
        onMessage(context.getString(R.string.error_occurred))
    }
}
