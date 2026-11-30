package com.mirageui.app.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.BatteryManager
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LaunchableApp(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: ImageBitmap
)

object LauncherSystemHelper {

    fun isDefaultHomeLauncher(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun openHomeLauncherPicker(context: Context) {
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun openDeviceSettings(context: Context) {
        val intent = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun openWifiSettings(context: Context) {
        val intent = Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun openBluetoothSettings(context: Context) {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun openDisplaySettings(context: Context) {
        val intent = Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun openSoundSettings(context: Context) {
        val intent = Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun openAppInfo(context: Context, packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun launchApp(context: Context, app: LaunchableApp): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(app.packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun getBatteryPercentage(context: Context): Int {
        return try {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
            bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.coerceIn(0, 100) ?: -1
        } catch (_: Exception) {
            -1
        }
    }
}

class InstalledAppsRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    suspend fun loadLaunchableApps(): List<LaunchableApp> = withContext(Dispatchers.IO) {
        val pm = appContext.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(intent, 0)

        resolved
            .asSequence()
            .filter { it.activityInfo != null }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
                val drawable = info.loadIcon(pm)
                LaunchableApp(
                    label = label,
                    packageName = pkg,
                    activityName = act,
                    icon = renderFullBleedIosIcon(drawable)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    fun getPinnedPackages(): Set<String> {
        return prefs.getStringSet(KEY_PINNED_PACKAGES, emptySet())?.toSet() ?: emptySet()
    }

    fun togglePinnedPackage(packageName: String): Set<String> {
        val updated = getPinnedPackages().toMutableSet()
        if (!updated.add(packageName)) {
            updated.remove(packageName)
        }
        prefs.edit().putStringSet(KEY_PINNED_PACKAGES, updated).apply()
        return updated
    }

    fun getDockPackages(): List<String> {
        val raw = prefs.getString(KEY_DOCK_PACKAGES, null).orEmpty()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(4)
    }

    fun toggleDockPackage(packageName: String): List<String> {
        val current = getDockPackages().toMutableList()
        if (packageName in current) {
            current.remove(packageName)
        } else {
            if (current.size >= 4) current.removeAt(0)
            current.add(packageName)
        }
        prefs.edit().putString(KEY_DOCK_PACKAGES, current.joinToString(",")).apply()
        return current
    }

    /**
     * Picks recognizable everyday apps for the iPhone-style Dock & Page 1
     * instead of showing random alphabetical developer apps first.
     */
    fun pickSmartDockApps(allApps: List<LaunchableApp>, customDock: List<String>): List<LaunchableApp> {
        val byPkg = allApps.associateBy { it.packageName }
        if (customDock.isNotEmpty()) {
            val resolved = customDock.mapNotNull { byPkg[it] }
            if (resolved.isNotEmpty()) return resolved.take(4)
        }
        val preferredGroups = listOf(
            listOf("com.whatsapp", "com.google.android.dialer", "com.asus.contacts", "com.android.dialer"),
            listOf("com.android.chrome", "org.mozilla.firefox", "com.brave.browser", "com.google.android.apps.messaging"),
            listOf("com.asus.camera", "com.android.camera2", "com.google.android.apps.photos", "com.asus.gallery"),
            listOf(appContext.packageName, "com.android.settings", "com.google.android.youtube")
        )
        val picked = mutableListOf<LaunchableApp>()
        for (group in preferredGroups) {
            val match = group.firstNotNullOfOrNull { byPkg[it] }
            if (match != null && picked.none { it.packageName == match.packageName }) {
                picked.add(match)
            }
        }
        for (app in allApps) {
            if (picked.size >= 4) break
            if (picked.none { it.packageName == app.packageName }) {
                picked.add(app)
            }
        }
        return picked.take(4)
    }

    fun sortForIosHomePages(
        allApps: List<LaunchableApp>,
        pinned: Set<String>,
        dockApps: List<LaunchableApp>
    ): List<LaunchableApp> {
        val dockPkgs = dockApps.map { it.packageName }.toSet()
        val remaining = allApps.filter { it.packageName !in dockPkgs }
        val priorityKeywords = listOf(
            "camera", "photos", "gallery", "youtube", "instagram", "tiktok",
            "spotify", "maps", "gmail", "calendar", "clock", "deskclock",
            "calculator", "play", "vending", "settings", "chrome", "whatsapp",
            "telegram", "discord", "github", "termux", "mirageui"
        )
        return remaining.sortedWith(
            compareByDescending<LaunchableApp> { it.packageName in pinned }
                .thenByDescending { app ->
                    val lower = app.packageName.lowercase()
                    priorityKeywords.any { lower.contains(it) }
                }
                .thenBy { it.label.lowercase() }
        )
    }

    /**
     * Renders AdaptiveIconDrawable background + foreground full-bleed (stripping OEM circular rings)
     * so icons fill the iOS squircle cleanly like iPhone 17 Pro Max.
     */
    private fun renderFullBleedIosIcon(drawable: Drawable, sizePx: Int = 160): ImageBitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        if (drawable is AdaptiveIconDrawable) {
            // Adaptive icons carry an 18dp safe inset on a 108dp canvas; expanding bounds by ~18%
            // fills the squircle edge-to-edge cleanly without OEM circular bezels.
            val inset = (sizePx * 0.22f).toInt()
            val bg = drawable.background
            val fg = drawable.foreground
            bg?.let {
                it.setBounds(-inset, -inset, sizePx + inset, sizePx + inset)
                it.draw(canvas)
            }
            fg?.let {
                it.setBounds(-inset, -inset, sizePx + inset, sizePx + inset)
                it.draw(canvas)
            }
            return bitmap.asImageBitmap()
        }

        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return drawable.bitmap.asImageBitmap()
        }

        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }

    private companion object {
        const val PREFS_NAME = "mirage_launcher_prefs"
        const val KEY_PINNED_PACKAGES = "pinned_packages"
        const val KEY_DOCK_PACKAGES = "dock_packages"
    }
}
