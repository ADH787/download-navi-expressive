/*
 * Redesigned Download Navi shell: Material 3 Expressive, Material You colors and
 * an AMOLED theme. The download service, database and engine are untouched.
 */

package com.tachibana.downloader.ui.compose

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tachibana.downloader.R
import com.tachibana.downloader.core.utils.Utils
import com.tachibana.downloader.ui.adddownload.AddDownloadViewModel
import kotlinx.coroutines.launch

@Composable
fun DownloadNaviApp(
    state: SettingsState,
    downloadsViewModel: DownloadsViewModel,
    addViewModel: AddDownloadViewModel,
    initialUrl: String?,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var tab by rememberSaveable { mutableStateOf(0) }
    var section by rememberSaveable { mutableStateOf<String?>(null) }
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var addUrl by rememberSaveable { mutableStateOf(initialUrl) }

    var batteryPrompt by rememberSaveable {
        mutableStateOf(Utils.shouldShowBatteryOptimizationDialog(context))
    }

    fun showMessage(message: String) {
        scope.launch { snackbar.showSnackbar(message) }
    }

    val currentSection = section?.let { name ->
        SettingsSection.entries.firstOrNull { it.name == name }
    }

    BackHandler(enabled = currentSection != null || tab != 0) {
        if (currentSection != null) section = null else tab = 0
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (currentSection == null) {
                BottomPillBar(
                    selected = tab,
                    onSelect = { tab = it },
                )
            }
        },
        floatingActionButton = {
            if (tab == 0 && currentSection == null) {
                ExtendedFloatingActionButton(
                    onClick = {
                        addUrl = null
                        showAdd = true
                    },
                    icon = { Icon(Icons.Rounded.Add, null) },
                    text = { Text(stringResource(R.string.new_download)) },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                currentSection != null -> SettingsSectionScreen(
                    section = currentSection,
                    state = state,
                    onBack = { section = null },
                    onMessage = ::showMessage,
                )

                tab == 0 -> DownloadsScreen(
                    viewModel = downloadsViewModel,
                    onAddDownload = {
                        addUrl = null
                        showAdd = true
                    },
                    onMessage = ::showMessage,
                )

                else -> SettingsHubScreen(
                    state = state,
                    onOpenSection = { section = it.name },
                    onMessage = ::showMessage,
                )
            }
        }
    }

    if (showAdd) {
        AddDownloadSheet(
            viewModel = addViewModel,
            state = state,
            initialUrl = addUrl,
            onDismiss = { showAdd = false },
            onAdded = {
                showMessage(context.getString(R.string.download_started))
                tab = 0
            },
        )
    }

    if (batteryPrompt) {
        AlertDialog(
            onDismissRequest = {
                state.pref.askDisableBatteryOptimization(false)
                batteryPrompt = false
            },
            icon = { Icon(Icons.Rounded.Settings, null) },
            title = { Text(stringResource(R.string.battery_optimization_title)) },
            text = { Text(stringResource(R.string.battery_optimization_summary)) },
            confirmButton = {
                TextButton(onClick = {
                    state.pref.askDisableBatteryOptimization(false)
                    Utils.requestDisableBatteryOptimization(context)
                    batteryPrompt = false
                }) { Text(stringResource(R.string.open_settings)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    state.pref.askDisableBatteryOptimization(false)
                    batteryPrompt = false
                }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun BottomPillBar(selected: Int, onSelect: (Int) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 3.dp,
            shadowElevation = 8.dp,
        ) {
            Row(
                modifier = Modifier.padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                NavPill(
                    selected = selected == 0,
                    icon = Icons.Rounded.Download,
                    label = stringResource(R.string.nav_downloads),
                    onClick = { onSelect(0) },
                )
                NavPill(
                    selected = selected == 1,
                    icon = Icons.Rounded.Settings,
                    label = stringResource(R.string.nav_settings),
                    onClick = { onSelect(1) },
                )
            }
        }
    }
}

@Composable
private fun NavPill(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
        contentColor = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
            if (selected) {
                Spacer(Modifier.width(8.dp))
                Text(label, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
