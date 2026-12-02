package com.mirageui.app.launcher

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.util.concurrent.ConcurrentHashMap

/**
 * Loads bundled Obsidian Glass assets (extracted from OX+G4 into assets/themes/obsidian-glass/)
 * with universal OEM package alias resolution so non-Xiaomi devices (ASUS, Samsung, Pixel, OPPO,
 * vivo, etc.) automatically receive authentic Obsidian Glass icons.
 */
object ObsidianGlassAssetPack {
    private const val BASE_PATH = "themes/obsidian-glass"
    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()
    private val missingKeys = ConcurrentHashMap.newKeySet<String>()

    @Volatile
    private var cachedWallpaper: ImageBitmap? = null
    @Volatile
    private var wallpaperChecked = false

    @Volatile
    private var cachedLockWallpaper: ImageBitmap? = null
    @Volatile
    private var lockWallpaperChecked = false

    fun loadIcon(context: Context, packageName: String, label: String = ""): ImageBitmap? {
        val cacheKey = "$packageName|${label.lowercase().trim()}"
        iconCache[cacheKey]?.let { return it }
        if (cacheKey in missingKeys) return null

        val candidates = buildCandidateFilenames(packageName, label)
        for (fileName in candidates) {
            val loaded = decodeAsset(context, "$BASE_PATH/icons/$fileName")
            if (loaded != null) {
                iconCache[cacheKey] = loaded
                return loaded
            }
        }

        missingKeys.add(cacheKey)
        return null
    }

    fun loadWallpaper(context: Context): ImageBitmap? {
        if (wallpaperChecked) return cachedWallpaper
        cachedWallpaper = decodeAsset(context, "$BASE_PATH/wallpaper.jpg")
        wallpaperChecked = true
        return cachedWallpaper
    }

    fun loadLockWallpaper(context: Context): ImageBitmap? {
        if (lockWallpaperChecked) return cachedLockWallpaper
        cachedLockWallpaper = decodeAsset(context, "$BASE_PATH/lock_wallpaper.jpg")
            ?: loadWallpaper(context)
        lockWallpaperChecked = true
        return cachedLockWallpaper
    }

    private fun decodeAsset(context: Context, path: String): ImageBitmap? {
        return runCatching {
            context.assets.open(path).use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }

    private fun buildCandidateFilenames(packageName: String, label: String): List<String> {
        val pkg = packageName.lowercase()
        val lbl = label.lowercase().trim()
        val list = mutableListOf("$packageName.png")

        when {
            pkg.contains("dialer") || pkg == "com.android.phone" ||
                (pkg.contains("contacts") && (lbl == "phone" || lbl == "telepon")) -> {
                list += listOf("com.google.android.dialer.png", "com.android.contacts.activities.DialtactsActivity.png", "phone.png")
            }
            pkg.contains("messaging") || pkg.contains("mms") || pkg.contains("message") -> {
                list += listOf("com.google.android.apps.messaging.png", "com.android.mms.png", "sms.png")
            }
            pkg.contains("camera") -> {
                list += listOf("com.android.camera.png", "com.google.android.GoogleCamera.png")
            }
            pkg.contains("photos") || pkg.contains("gallery") -> {
                list += listOf("com.google.android.apps.photos.png", "com.miui.gallery.png", "com.android.gallery3d.png")
            }
            pkg == "com.android.settings" || pkg.contains("settings") -> {
                list += listOf("com.android.settings.png", "settings.png")
            }
            pkg.contains("deskclock") || pkg.contains("clock") -> {
                list += listOf("com.android.deskclock.png")
            }
            pkg.contains("calendar") -> {
                list += listOf("com.google.android.calendar.png", "com.android.calendar.png", "com.xiaomi.calendar.png")
            }
            pkg.contains("calculator") -> {
                list += listOf("com.google.android.calculator.png", "com.android.calculator2.png", "com.miui.calculator.png")
            }
            pkg.contains("keep") || pkg.contains("note") -> {
                list += listOf("com.miui.notes.png", "com.example.android.notepad.png")
            }
            pkg.contains("files") || pkg.contains("filemanager") || pkg.contains("documentsui") -> {
                list += listOf("com.google.android.apps.nbu.files.png", "com.android.fileexplorer.png")
            }
            pkg.contains("contacts") -> {
                list += listOf("com.google.android.contacts.png", "com.android.contacts.png", "contacts.png")
            }
            pkg.contains("chrome") -> {
                list += listOf("com.android.chrome.png")
            }
            pkg.contains("browser") -> {
                list += listOf("com.android.browser.png", "com.android.chrome.png")
            }
            pkg.contains("weather") -> {
                list += listOf("com.miui.weather2.png", "com.accuweather.android.png")
            }
            pkg.contains("music") -> {
                list += listOf("com.android.music.png", "com.google.android.apps.youtube.music.png")
            }
            pkg.contains("vending") -> {
                list += listOf("com.android.vending.png")
            }
            pkg.contains("maps") -> {
                list += listOf("com.google.android.apps.maps.png")
            }
            pkg == "com.google.android.gm" || pkg.contains("email") || pkg.contains("mail") -> {
                list += listOf("com.google.android.gm.png", "com.android.email.png")
            }
        }
        return list.distinct()
    }
}
