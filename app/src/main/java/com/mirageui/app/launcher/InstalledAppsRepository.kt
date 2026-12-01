package com.mirageui.app.launcher

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LaunchableApp(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: ImageBitmap,
    val isAdaptive: Boolean = false
)

data class DeviceTelemetry(
    val batteryPct: Int = -1,
    val isCharging: Boolean = false,
    val ramUsedPct: Int = 0,
    val storageUsedPct: Int = 0,
    val isMusicPlaying: Boolean = false
)

object LauncherSystemHelper {

    fun isDefaultHomeLauncher(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun openHomeLauncherPicker(context: Context) {
        safeStart(context, Intent(Settings.ACTION_HOME_SETTINGS))
    }

    fun openDeviceSettings(context: Context) {
        safeStart(context, Intent(Settings.ACTION_SETTINGS))
    }

    fun openInternetPanel(context: Context) {
        val panelIntent = Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        if (!safeStart(context, panelIntent)) {
            safeStart(context, Intent(Settings.ACTION_WIFI_SETTINGS))
        }
    }

    fun openBluetoothSettings(context: Context) {
        safeStart(context, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    fun openAirplaneSettings(context: Context) {
        safeStart(context, Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
    }

    fun openDisplaySettings(context: Context) {
        safeStart(context, Intent(Settings.ACTION_DISPLAY_SETTINGS))
    }

    fun openSoundSettings(context: Context) {
        val panelIntent = Intent(Settings.Panel.ACTION_VOLUME)
        if (!safeStart(context, panelIntent)) {
            safeStart(context, Intent(Settings.ACTION_SOUND_SETTINGS))
        }
    }

    fun openAppInfo(context: Context, packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        safeStart(context, intent)
    }

    fun launchApp(context: Context, app: LaunchableApp): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(app.packageName) ?: return false
        return safeStart(context, intent)
    }

    fun launchByKind(context: Context, allApps: List<LaunchableApp>, kind: IosAppIconKind): Boolean {
        val match = allApps.firstOrNull { IosIconPackMapper.matchKind(it.packageName, it.label) == kind }
            ?: return false
        return launchApp(context, match)
    }

    fun sendMediaKey(context: Context, keyCode: Int) {
        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val eventTime = SystemClock.uptimeMillis()
            am.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0))
            am.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0))
        } catch (_: Exception) {
        }
    }

    fun setFlashlight(context: Context, enable: Boolean): Boolean {
        return try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
            val rearCameraId = cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return false
            cm.setTorchMode(rearCameraId, enable)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun readTelemetry(context: Context): DeviceTelemetry {
        val batteryPct = try {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
            bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.coerceIn(0, 100) ?: -1
        } catch (_: Exception) {
            -1
        }

        val isCharging = try {
            val statusIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val status = statusIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        } catch (_: Exception) {
            false
        }

        val ramUsedPct = try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            if (am != null) {
                am.getMemoryInfo(memInfo)
                if (memInfo.totalMem > 0L) {
                    val used = (memInfo.totalMem - memInfo.availMem).coerceAtLeast(0L)
                    ((used * 100L) / memInfo.totalMem).toInt().coerceIn(1, 99)
                } else 0
            } else 0
        } catch (_: Exception) {
            0
        }

        val storageUsedPct = try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.totalBytes
            val avail = stat.availableBytes
            if (total > 0L) {
                (((total - avail).coerceAtLeast(0L) * 100L) / total).toInt().coerceIn(1, 99)
            } else 0
        } catch (_: Exception) {
            0
        }

        val isMusicPlaying = try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            am?.isMusicActive == true
        } catch (_: Exception) {
            false
        }

        return DeviceTelemetry(
            batteryPct = batteryPct,
            isCharging = isCharging,
            ramUsedPct = ramUsedPct,
            storageUsedPct = storageUsedPct,
            isMusicPlaying = isMusicPlaying
        )
    }

    private fun safeStart(context: Context, intent: Intent): Boolean {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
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
                val isAdaptive = drawable is AdaptiveIconDrawable
                LaunchableApp(
                    label = label,
                    packageName = pkg,
                    activityName = act,
                    icon = renderFullBleedIosIcon(drawable),
                    isAdaptive = isAdaptive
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

    fun getHiddenPackages(): Set<String> {
        return prefs.getStringSet(KEY_HIDDEN_PACKAGES, emptySet())?.toSet() ?: emptySet()
    }

    fun hideFromHome(packageName: String): Set<String> {
        val updated = getHiddenPackages().toMutableSet()
        updated.add(packageName)
        prefs.edit().putStringSet(KEY_HIDDEN_PACKAGES, updated).apply()
        return updated
    }

    fun unhideFromHome(packageName: String): Set<String> {
        val updated = getHiddenPackages().toMutableSet()
        updated.remove(packageName)
        prefs.edit().putStringSet(KEY_HIDDEN_PACKAGES, updated).apply()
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

    fun pickSmartDockApps(allApps: List<LaunchableApp>, customDock: List<String>): List<LaunchableApp> {
        val byPkg = allApps.associateBy { it.packageName }
        if (customDock.isNotEmpty()) {
            val resolved = customDock.mapNotNull { byPkg[it] }
            if (resolved.isNotEmpty()) return resolved.take(4)
        }
        val preferredGroups = listOf(
            listOf("com.google.android.dialer", "com.asus.contacts", "com.android.dialer", "com.whatsapp"),
            listOf("com.android.chrome", "org.mozilla.firefox", "com.brave.browser"),
            listOf("com.google.android.apps.messaging", "com.whatsapp", "com.asus.camera", "com.android.camera2"),
            listOf(appContext.packageName, "com.android.settings", "com.google.android.apps.photos")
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
        hidden: Set<String>,
        dockApps: List<LaunchableApp>
    ): List<LaunchableApp> {
        val dockPkgs = dockApps.map { it.packageName }.toSet()
        val remaining = allApps.filter { it.packageName !in dockPkgs && it.packageName !in hidden }
        val priorityKeywords = listOf(
            "camera", "photos", "gallery", "calendar", "clock", "deskclock",
            "calculator", "vending", "settings", "gmail", "maps", "files",
            "documentsui", "keep", "youtube", "instagram", "tiktok",
            "spotify", "whatsapp", "telegram", "discord", "termux", "mirageui"
        )
        return remaining.sortedWith(
            compareByDescending<LaunchableApp> { it.packageName in pinned }
                .thenByDescending { IosIconPackMapper.matchKind(it.packageName, it.label) != null }
                .thenByDescending { app ->
                    val lower = app.packageName.lowercase()
                    priorityKeywords.any { lower.contains(it) }
                }
                .thenBy { IosIconPackMapper.resolveDisplayName(it).lowercase() }
        )
    }

    private fun renderFullBleedIosIcon(drawable: Drawable, sizePx: Int = 168): ImageBitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        if (drawable is AdaptiveIconDrawable) {
            val inset = (sizePx * 0.25f).toInt()
            drawable.background?.let {
                it.setBounds(-inset, -inset, sizePx + inset, sizePx + inset)
                it.draw(canvas)
            }
            drawable.foreground?.let {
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
        const val KEY_HIDDEN_PACKAGES = "hidden_packages"
        const val KEY_DOCK_PACKAGES = "dock_packages"
    }
}
