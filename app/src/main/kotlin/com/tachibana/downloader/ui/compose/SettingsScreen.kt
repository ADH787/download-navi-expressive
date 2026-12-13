@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.tachibana.downloader.ui.compose

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.RoundedPolygon
import com.tachibana.downloader.BuildConfig
import com.tachibana.downloader.R
import com.tachibana.downloader.ui.compose.theme.NaviType

enum class SettingsSection(
    @StringRes val titleRes: Int,
    @StringRes val summaryRes: Int,
    val optionCount: Int,
    val icon: ImageVector,
) {
    APPEARANCE(R.string.pref_header_appearance, R.string.settings_section_appearance, 2, Icons.Rounded.Palette),
    NOTIFICATIONS(R.string.settings_notifications, R.string.settings_section_notifications, 4, Icons.Rounded.NotificationsActive),
    BEHAVIOR(R.string.pref_header_behavior, R.string.settings_section_behavior, 13, Icons.Rounded.Tune),
    LIMITS(R.string.pref_header_limitations, R.string.settings_section_limits, 3, Icons.Rounded.Speed),
    STORAGE(R.string.pref_header_storage, R.string.settings_section_storage, 5, Icons.Rounded.Storage),
    BROWSER(R.string.pref_header_browser, R.string.settings_section_browser, 13, Icons.Rounded.Public),
    ABOUT(R.string.about, R.string.settings_section_about, 4, Icons.Rounded.Info),
}

@Composable
fun SettingsHubScreen(
    state: SettingsState,
    onOpenSection: (SettingsSection) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    /* Observe legacy preference writes so labels refresh after edits. */
    @Suppress("UNUSED_VARIABLE")
    val revision = state.revision

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            PageHeader(
                title = stringResource(R.string.nav_settings),
                subtitle = stringResource(R.string.version_label, BuildConfig.VERSION_NAME),
            )
        }

        items(SettingsSection.entries) { section ->
            val colors = tileColors(section)
            SectionTile(
                icon = section.icon,
                title = stringResource(section.titleRes),
                summary = "${section.optionCount} options · ${stringResource(section.summaryRes)}",
                containerColor = colors.first,
                contentColor = colors.second,
                shape = colors.third,
                onClick = { onOpenSection(section) },
            )
        }
    }
}

@Composable
private fun tileColors(section: SettingsSection): Triple<Color, Color, RoundedPolygon> {
    val scheme = MaterialTheme.colorScheme
    return when (section) {
        SettingsSection.APPEARANCE -> Triple(scheme.primaryContainer, scheme.onPrimaryContainer, MaterialShapes.SoftBurst)
        SettingsSection.NOTIFICATIONS -> Triple(scheme.secondaryContainer, scheme.onSecondaryContainer, MaterialShapes.Cookie9Sided)
        SettingsSection.BEHAVIOR -> Triple(scheme.tertiaryContainer, scheme.onTertiaryContainer, MaterialShapes.Clover4Leaf)
        SettingsSection.LIMITS -> Triple(scheme.surfaceContainerHigh, scheme.onSurface, MaterialShapes.Cookie7Sided)
        SettingsSection.STORAGE -> Triple(scheme.secondaryContainer, scheme.onSecondaryContainer, MaterialShapes.Cookie12Sided)
        SettingsSection.BROWSER -> Triple(scheme.surfaceContainerHigh, scheme.onSurface, MaterialShapes.Cookie4Sided)
        SettingsSection.ABOUT -> Triple(scheme.tertiaryContainer, scheme.onTertiaryContainer, MaterialShapes.Cookie6Sided)
    }
}

@Composable
fun SettingsSectionScreen(
    section: SettingsSection,
    state: SettingsState,
    onBack: () -> Unit,
    onMessage: (String) -> Unit,
) {
    @Suppress("UNUSED_VARIABLE")
    val revision = state.revision

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 24.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PillIconButton(
                icon = Icons.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.back),
                onClick = onBack,
            )
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    stringResource(section.titleRes),
                    style = NaviType.xwide(28.sp),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    stringResource(section.summaryRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            when (section) {
                SettingsSection.APPEARANCE -> item { AppearanceSettings(state) }
                SettingsSection.NOTIFICATIONS -> item { NotificationSettings(state) }
                SettingsSection.BEHAVIOR -> item { BehaviorSettings(state) }
                SettingsSection.LIMITS -> item { LimitsSettings(state) }
                SettingsSection.STORAGE -> item { StorageSettings(state, onMessage) }
                SettingsSection.BROWSER -> item { BrowserSettings(state, onMessage) }
                SettingsSection.ABOUT -> item { AboutSettings(state, onMessage) }
            }
        }
    }
}

@Composable
private fun AppearanceSettings(state: SettingsState) {
    var showTheme by rememberSaveable { mutableStateOf(false) }
    val themeEntries = listOf(
        stringResource(R.string.pref_theme_entries_3) to "3",
        stringResource(R.string.pref_theme_entries_0) to "0",
        stringResource(R.string.pref_theme_entries_1) to "1",
        "${stringResource(R.string.pref_theme_entries_2)} · ${stringResource(R.string.amoled_black)}" to "2",
    )
    val themeLabel = when (state.theme) {
        0 -> stringResource(R.string.pref_theme_entries_0)
        1 -> stringResource(R.string.pref_theme_entries_1)
        2 -> "${stringResource(R.string.pref_theme_entries_2)} · ${stringResource(R.string.amoled_black)}"
        else -> stringResource(R.string.pref_theme_entries_3)
    }

    SettingsGroup(title = stringResource(R.string.pref_theme_category)) {
        ValueRow(
            icon = Icons.Rounded.Palette,
            title = stringResource(R.string.pref_theme_title),
            value = themeLabel,
            onClick = { showTheme = true },
        )
        RowDivider()
        SwitchRow(
            icon = Icons.Rounded.ColorLens,
            title = stringResource(R.string.dynamic_color_title),
            subtitle = stringResource(R.string.dynamic_color_summary),
            checked = state.dynamicColor,
            onCheckedChange = state::updateDynamicColor,
        )
    }

    if (showTheme) {
        RadioChoiceDialog(
            title = stringResource(R.string.pref_theme_title),
            entries = themeEntries,
            selected = state.theme.toString(),
            onSelect = { state.updateTheme(it.toInt()) },
            onDismiss = { showTheme = false },
        )
    }
}

@Composable
private fun NotificationSettings(state: SettingsState) {
    val context = LocalContext.current
    val pref = state.pref
    var showLedColor by rememberSaveable { mutableStateOf(false) }

    val ringtoneLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri: Uri? = result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            state.update { pref.notifySound(uri?.toString().orEmpty()) }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        SettingsGroup(title = stringResource(R.string.settings_notifications)) {
            SwitchRow(
                icon = Icons.Rounded.NotificationsActive,
                title = stringResource(R.string.pref_progress_notify_title),
                checked = pref.progressNotify(),
                onCheckedChange = { state.update { pref.progressNotify(it) } },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.Notifications,
                title = stringResource(R.string.pref_finish_notify_title),
                checked = pref.finishNotify(),
                onCheckedChange = { state.update { pref.finishNotify(it) } },
            )
            RowDivider()
            SwitchRow(
                icon = Icons.Rounded.Notifications,
                title = stringResource(R.string.pref_pending_notify_title),
                checked = pref.pendingNotify(),
                onCheckedChange = { state.update { pref.pendingNotify(it) } },
            )
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            SettingsGroup(title = stringResource(R.string.pref_notification_category)) {
                SwitchRow(
                    icon = Icons.Rounded.VolumeUp,
                    title = stringResource(R.string.pref_play_sound_notify_title),
                    checked = pref.playSoundNotify(),
                    onCheckedChange = { state.update { pref.playSoundNotify(it) } },
                )
                if (pref.playSoundNotify()) {
                    RowDivider()
                    val sound = pref.notifySound()
                    val soundTitle = if (sound.isNullOrBlank()) {
                        stringResource(R.string.sound_silent)
                    } else {
                        runCatching {
                            RingtoneManager.getRingtone(context, Uri.parse(sound))?.getTitle(context)
                        }.getOrNull() ?: sound
                    }
                    ValueRow(
                        icon = Icons.Rounded.MusicNote,
                        title = stringResource(R.string.pref_notify_sound_title),
                        value = soundTitle,
                        onClick = {
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, Settings.System.DEFAULT_NOTIFICATION_URI)
                                if (sound.isNullOrBlank()) {
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, null as Uri?)
                                } else {
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(sound))
                                }
                            }
                            ringtoneLauncher.launch(intent)
                        },
                    )
                }
                RowDivider()
                SwitchRow(
                    icon = Icons.Rounded.Lightbulb,
                    title = stringResource(R.string.pref_led_indicator_notify_title),
                    checked = pref.ledIndicatorNotify(),
                    onCheckedChange = { state.update { pref.ledIndicatorNotify(it) } },
                )
                if (pref.ledIndicatorNotify()) {
                    RowDivider()
                    ValueRow(
                        icon = Icons.Rounded.Colorize,
                        title = stringResource(R.string.pref_led_indicator_color_notify_title),
                        value = colorName(pref.ledIndicatorColorNotify()),
                        onClick = { showLedColor = true },
                    )
                }
                RowDivider()
                SwitchRow(
                    icon = Icons.Rounded.Vibration,
                    title = stringResource(R.string.pref_vibration_notify_title),
                    checked = pref.vibrationNotify(),
                    onCheckedChange = { state.update { pref.vibrationNotify(it) } },
                )
            }
        }

        SettingsGroup {
            SettingRow(
                icon = Icons.Rounded.NotificationsActive,
                title = stringResource(R.string.notifications_system),
                subtitle = stringResource(R.string.notifications_system_summary),
                onClick = { openNotificationSettings(context) },
            )
        }
    }

    if (showLedColor) {
        ColorChoiceDialog(
            selected = pref.ledIndicatorColorNotify(),
            onSelect = { state.update { pref.ledIndicatorColorNotify(it) } },
            onDismiss = { showLedColor = false },
        )
    }
}

@Composable
private fun ColorChoiceDialog(
    selected: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = listOf(
        0xFFFF5252.toInt(), 0xFFFF9800.toInt(), 0xFFFFEB3B.toInt(), 0xFF4CAF50.toInt(),
        0xFF00BCD4.toInt(), 0xFF2196F3.toInt(), 0xFF9C27B0.toInt(), 0xFFE91E63.toInt(),
        0xFFFFFFFF.toInt(), 0xFF9E9E9E.toInt(),
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pref_led_indicator_color_notify_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                colors.chunked(5).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { argb ->
                            val color = Color(argb.toInt())
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable {
                                        onSelect(argb.toInt())
                                        onDismiss()
                                    }
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected == argb.toInt()) {
                                    Icon(
                                        Icons.Rounded.ColorLens,
                                        null,
                                        tint = if (argb == 0xFFFFFFFF.toInt()) Color.Black else Color.White,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

private fun colorName(value: Int): String = when (value) {
    0xFFFF5252.toInt() -> "Red"
    0xFFFF9800.toInt() -> "Orange"
    0xFFFFEB3B.toInt() -> "Yellow"
    0xFF4CAF50.toInt() -> "Green"
    0xFF00BCD4.toInt() -> "Cyan"
    0xFF2196F3.toInt() -> "Blue"
    0xFF9C27B0.toInt() -> "Purple"
    0xFFE91E63.toInt() -> "Pink"
    0xFFFFFFFF.toInt() -> "White"
    0xFF9E9E9E.toInt() -> "Grey"
    else -> "#${Integer.toHexString(value).takeLast(6).uppercase()}"
}

private fun openNotificationSettings(context: android.content.Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(Uri.fromParts("package", context.packageName, null))
    }
    runCatching { context.startActivity(intent) }
}
