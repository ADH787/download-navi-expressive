package com.tachibana.downloader.ui.compose

import android.content.Context
import android.preference.PreferenceManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.tachibana.downloader.core.RepositoryHelper
import com.tachibana.downloader.core.settings.SettingsRepository

/**
 * Observable window over the existing SharedPreferences-backed SettingsRepository.
 * Every legacy preference key is still written through the engine's own repository,
 * so nothing the app already stored is lost or duplicated.
 */
class SettingsState(context: Context) {
    private val appContext = context.applicationContext
    val pref: SettingsRepository = RepositoryHelper.getSettingsRepository(appContext)
    private val shared = PreferenceManager.getDefaultSharedPreferences(appContext)

    var theme by mutableIntStateOf(pref.theme())
        private set
    var dynamicColor by mutableStateOf(shared.getBoolean(KEY_DYNAMIC_COLOR, true))
        private set

    /** Bumped after any legacy preference change so readers recompose. */
    var revision by mutableIntStateOf(0)
        private set

    fun updateTheme(value: Int) {
        pref.theme(value)
        theme = value
        bump()
    }

    fun updateDynamicColor(value: Boolean) {
        shared.edit().putBoolean(KEY_DYNAMIC_COLOR, value).apply()
        dynamicColor = value
        bump()
    }

    fun bump() {
        revision++
    }

    fun update(block: () -> Unit) {
        block()
        bump()
    }

    companion object {
        const val KEY_DYNAMIC_COLOR = "pref_key_dynamic_color"
    }
}
