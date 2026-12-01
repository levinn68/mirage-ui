package com.mirageui.app.overlay.dynamicisland

import android.content.Context
import android.provider.Settings

/** User intent is stored separately from Android's overlay permission grant. */
data class DynamicIslandPreferences(
    val enabled: Boolean = false,
    val showMedia: Boolean = true,
    val showTimers: Boolean = true,
    val showCalls: Boolean = true,
    val showNotifications: Boolean = false,
    val compactMode: Boolean = true
)

class DynamicIslandPreferencesStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun read() = DynamicIslandPreferences(
        enabled = prefs.getBoolean(KEY_ENABLED, false),
        showMedia = prefs.getBoolean(KEY_MEDIA, true),
        showTimers = prefs.getBoolean(KEY_TIMERS, true),
        showCalls = prefs.getBoolean(KEY_CALLS, true),
        showNotifications = prefs.getBoolean(KEY_NOTIFICATIONS, false),
        compactMode = prefs.getBoolean(KEY_COMPACT, true)
    )

    fun save(value: DynamicIslandPreferences): Boolean = prefs.edit()
        .putBoolean(KEY_ENABLED, value.enabled)
        .putBoolean(KEY_MEDIA, value.showMedia)
        .putBoolean(KEY_TIMERS, value.showTimers)
        .putBoolean(KEY_CALLS, value.showCalls)
        .putBoolean(KEY_NOTIFICATIONS, value.showNotifications)
        .putBoolean(KEY_COMPACT, value.compactMode)
        .commit()

    fun canDrawOverlay(): Boolean = Settings.canDrawOverlays(appContext)

    companion object {
        private const val PREFS_NAME = "mirage_dynamic_island"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_MEDIA = "show_media"
        private const val KEY_TIMERS = "show_timers"
        private const val KEY_CALLS = "show_calls"
        private const val KEY_NOTIFICATIONS = "show_notifications"
        private const val KEY_COMPACT = "compact_mode"
    }
}
