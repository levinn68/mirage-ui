package com.mirageui.app.launcher

import android.content.Context

enum class IosIconStyle(val label: String) {
    DEFAULT("Default"),
    DARK("Dark"),
    CLEAR_GLASS("Clear"),
    TINTED("Tinted")
}

enum class IosWallpaperStyle(val label: String) {
    THEME_SYNC("Auto Sync"),
    OBSIDIAN_GLASS("Obsidian Glass"),
    SAPPHIRE_GLASS("Sapphire 17"),
    DESERT_TITANIUM("Desert Titanium"),
    GLACIAL_CYAN("Glacial Cyan"),
    COSMIC_VIOLET("Cosmic Violet"),
    EMERALD_AURORA("Emerald Aurora"),
    OBSIDIAN_CHROME("Obsidian Chrome")
}

data class LauncherAppearanceConfig(
    val iconStyle: IosIconStyle = IosIconStyle.DEFAULT,
    val largeIcons: Boolean = false,
    val wallpaperStyle: IosWallpaperStyle = IosWallpaperStyle.THEME_SYNC
)

class LauncherAppearanceStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): LauncherAppearanceConfig {
        val styleName = prefs.getString(KEY_ICON_STYLE, IosIconStyle.DEFAULT.name)
        val iconStyle = IosIconStyle.entries.firstOrNull { it.name == styleName } ?: IosIconStyle.DEFAULT
        val largeIcons = prefs.getBoolean(KEY_LARGE_ICONS, false)
        val wallName = prefs.getString(KEY_WALLPAPER_STYLE, IosWallpaperStyle.THEME_SYNC.name)
        val wallpaperStyle = IosWallpaperStyle.entries.firstOrNull { it.name == wallName }
            ?: IosWallpaperStyle.THEME_SYNC
        return LauncherAppearanceConfig(
            iconStyle = iconStyle,
            largeIcons = largeIcons,
            wallpaperStyle = wallpaperStyle
        )
    }

    fun save(config: LauncherAppearanceConfig) {
        prefs.edit()
            .putString(KEY_ICON_STYLE, config.iconStyle.name)
            .putBoolean(KEY_LARGE_ICONS, config.largeIcons)
            .putString(KEY_WALLPAPER_STYLE, config.wallpaperStyle.name)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "mirage_ios_appearance_prefs"
        const val KEY_ICON_STYLE = "icon_style"
        const val KEY_LARGE_ICONS = "large_icons"
        const val KEY_WALLPAPER_STYLE = "wallpaper_style"
    }
}
