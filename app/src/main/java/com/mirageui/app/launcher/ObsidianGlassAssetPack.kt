package com.mirageui.app.launcher

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.util.concurrent.ConcurrentHashMap

/**
 * Loads bundled Obsidian Glass assets (extracted from OX+G4 into assets/themes/obsidian-glass/)
 * with graceful null fallback when the optional asset pack is not yet dropped into assets/.
 */
object ObsidianGlassAssetPack {
    private const val BASE_PATH = "themes/obsidian-glass"
    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()
    private val missingIcons = ConcurrentHashMap.newKeySet<String>()
    @Volatile
    private var cachedWallpaper: ImageBitmap? = null
    @Volatile
    private var wallpaperChecked = false

    fun loadIcon(context: Context, packageName: String): ImageBitmap? {
        iconCache[packageName]?.let { return it }
        if (packageName in missingIcons) return null

        val path = "$BASE_PATH/icons/$packageName.png"
        val loaded = runCatching {
            context.assets.open(path).use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()

        if (loaded != null) {
            iconCache[packageName] = loaded
        } else {
            missingIcons.add(packageName)
        }
        return loaded
    }

    fun loadWallpaper(context: Context): ImageBitmap? {
        if (wallpaperChecked) return cachedWallpaper
        val loaded = runCatching {
            context.assets.open("$BASE_PATH/wallpaper.jpg").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
        cachedWallpaper = loaded
        wallpaperChecked = true
        return loaded
    }
}
