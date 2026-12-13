/*
 * Launcher activity for the Compose Material You / Expressive interface.
 * The legacy activities remain available for share intents and the browser.
 */

package com.tachibana.downloader.ui.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.tachibana.downloader.core.RepositoryHelper
import com.tachibana.downloader.core.model.DownloadEngine
import com.tachibana.downloader.core.utils.Utils
import com.tachibana.downloader.receiver.NotificationReceiver
import com.tachibana.downloader.ui.PermissionManager
import com.tachibana.downloader.ui.adddownload.AddDownloadViewModel
import com.tachibana.downloader.ui.compose.theme.DownloadNaviTheme

class ComposeMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (intent?.action == NotificationReceiver.NOTIFY_ACTION_SHUTDOWN_APP) {
            finish()
            return
        }

        enableEdgeToEdge()

        val settingsState = SettingsState(applicationContext)
        val downloadsViewModel = ViewModelProvider(this).get(DownloadsViewModel::class.java)
        val addViewModel = ViewModelProvider(this).get(AddDownloadViewModel::class.java)

        DownloadEngine.getInstance(applicationContext).restoreDownloads()

        val pref = RepositoryHelper.getSettingsRepository(applicationContext)
        Utils.disableBrowserFromSystem(applicationContext, pref.browserDisableFromSystem())
        Utils.enableBrowserLauncherIcon(applicationContext, pref.browserLauncherIcon())

        setContent {
            DownloadNaviTheme(
                theme = settingsState.theme,
                dynamicColor = settingsState.dynamicColor,
            ) {
                DownloadNaviApp(
                    state = settingsState,
                    downloadsViewModel = downloadsViewModel,
                    addViewModel = addViewModel,
                    initialUrl = intent?.dataString,
                )
            }
        }

        val permissionManager = PermissionManager(this, object : PermissionManager.Callback {
            override fun onStorageResult(isGranted: Boolean, shouldRequestStoragePermission: Boolean) = Unit
            override fun onNotificationResult(isGranted: Boolean, shouldRequestNotificationPermission: Boolean) {
                if (!isGranted) settingsState.pref.askNotificationPermission(false)
            }
        })

        if (!permissionManager.checkPermissions()) {
            permissionManager.requestPermissions()
        }
    }
}
