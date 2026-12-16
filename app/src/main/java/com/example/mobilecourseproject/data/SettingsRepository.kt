package com.example.mobilecourseproject.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

/** app-wide settings, saved so they are remembered after the app closes. */
object SettingsRepository {
    private const val PREFS_NAME = "game_tracker_settings"
    private const val KEY_DARK_MODE = "dark_mode"
    private const val KEY_SORT_ORDER = "sort_order"
    private const val KEY_SHOW_STATS = "show_stats"

    private lateinit var prefs: SharedPreferences

    var darkMode by mutableStateOf(false)
        private set

    var sortOrder by mutableStateOf(SortOrder.RECENT)
        private set

    /** show the stats card at the top of the Home screen. */
    var showStats by mutableStateOf(true)
        private set

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        darkMode = prefs.getBoolean(KEY_DARK_MODE, false)
        sortOrder = SortOrder.entries.find { it.name == prefs.getString(KEY_SORT_ORDER, null) }
            ?: SortOrder.RECENT
        showStats = prefs.getBoolean(KEY_SHOW_STATS, true)
    }

    fun updateDarkMode(enabled: Boolean) {
        darkMode = enabled
        prefs.edit { putBoolean(KEY_DARK_MODE, enabled) }
    }

    fun updateSortOrder(order: SortOrder) {
        sortOrder = order
        prefs.edit { putString(KEY_SORT_ORDER, order.name) }
    }

    fun updateShowStats(enabled: Boolean) {
        showStats = enabled
        prefs.edit { putBoolean(KEY_SHOW_STATS, enabled) }
    }
}
