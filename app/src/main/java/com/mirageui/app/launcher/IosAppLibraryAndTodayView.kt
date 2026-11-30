package com.mirageui.app.launcher

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mirageui.app.theme.model.ThemeDefinition
import com.mirageui.app.theme.ui.MirageTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AppLibraryCategory(
    val title: String,
    val apps: List<LaunchableApp>
)

object AppLibraryCategorizer {
    fun categorize(allApps: List<LaunchableApp>): List<AppLibraryCategory> {
        val buckets = linkedMapOf(
            "Social" to mutableListOf<LaunchableApp>(),
            "Media & Fun" to mutableListOf<LaunchableApp>(),
            "Tools & Dev" to mutableListOf<LaunchableApp>(),
            "Productivity" to mutableListOf<LaunchableApp>(),
            "Utilities" to mutableListOf<LaunchableApp>(),
            "System & Other" to mutableListOf<LaunchableApp>()
        )

        for (app in allApps) {
            val p = app.packageName.lowercase()
            val l = app.label.lowercase()
            val bucket = when {
                p.contains("whatsapp") || p.contains("instagram") || p.contains("telegram") ||
                    p.contains("discord") || p.contains("facebook") || p.contains("twitter") ||
                    p.contains("messaging") || p.contains("dialer") || p.contains("contacts") ||
                    p.contains("tiktok") || p.contains("snapchat") -> "Social"
                p.contains("youtube") || p.contains("spotify") || p.contains("netflix") ||
                    p.contains("music") || p.contains("video") || p.contains("photos") ||
                    p.contains("gallery") || p.contains("camera") || p.contains("game") ||
                    p.contains("alight") || p.contains("capcut") -> "Media & Fun"
                p.contains("termux") || p.contains("github") || p.contains("acode") ||
                    p.contains("aide") || p.contains("andronix") || p.contains("code") ||
                    p.contains("dev") || p.contains("llm") || p.contains("mirageui") -> "Tools & Dev"
                p.contains("gmail") || p.contains("mail") || p.contains("docs") ||
                    p.contains("drive") || p.contains("keep") || p.contains("notes") ||
                    p.contains("calendar") || p.contains("chrome") || p.contains("browser") ||
                    p.contains("office") || p.contains("notion") -> "Productivity"
                p.contains("calculator") || p.contains("clock") || p.contains("files") ||
                    p.contains("documentsui") || p.contains("maps") || p.contains("vending") ||
                    p.contains("settings") || p.contains("weather") -> "Utilities"
                else -> "System & Other"
            }
            buckets[bucket]?.add(app)
        }

        return buckets.entries
            .filter { it.value.isNotEmpty() }
            .map { AppLibraryCategory(it.key, it.value) }
    }
}

/**
 * Authentic iPhone Today View (Swipe Right from Main Home Screen).
 */
@Composable
fun IosTodayViewPage(
    nowMillis: Long,
    telemetry: DeviceTelemetry,
    activeTheme: ThemeDefinition,
    appearance: LauncherAppearanceConfig,
    onUpdateAppearance: (LauncherAppearanceConfig) -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onOpenThemeStudio: () -> Unit
) {
    val tokens = MirageTheme.tokens
    val timeWithSec = remember(nowMillis) {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(nowMillis))
    }
    val fullDate = remember(nowMillis) {
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date(nowMillis))
    }
    val dayProgress = remember(nowMillis) {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val mins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        (mins / 1440f).coerceIn(0.02f, 1f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Large 4x2 Clock & Day Progress Glass Widget
        IosGlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("TODAY VIEW", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("${(dayProgress * 100).toInt()}% of day", color = tokens.accentSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(6.dp))
            Text(timeWithSec, color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Light, letterSpacing = (-1.2).sp)
            Text(fullDate, color = Color.White.copy(alpha = 0.80f), fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(dayProgress)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(IosBlueColor, tokens.accentSecondary)))
                )
            }
        }

        // Large 4x2 Real Hardware Telemetry Glass Widget
        IosGlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
            Text(
                text = "DEVICE TELEMETRY · ${Build.MODEL ?: "Android"}",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TodayMetricTile("Battery", "${telemetry.batteryPct}%", if (telemetry.isCharging) "Charging" else "On Battery", IosGreenColor, Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                TodayMetricTile("Memory", "${telemetry.ramUsedPct}%", "RAM Used", IosBlueColor, Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                TodayMetricTile("Storage", "${telemetry.storageUsedPct}%", "Disk Used", Color(0xFF32ADE6), Modifier.weight(1f))
            }
        }

        // Quick iOS 26 Appearance & Wallpaper Switcher Widget
        IosGlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("IPHONE 17 PRO WALLPAPERS", color = Color.White.copy(alpha = 0.68f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                Text(
                    text = "Customize",
                    color = IosBlueColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onOpenCustomize() }
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IosWallpaperStyle.entries.forEach { style ->
                    val selected = style == appearance.wallpaperStyle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) IosBlueColor.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.12f))
                            .border(1.dp, if (selected) Color.White.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                            .clickable { onUpdateAppearance(appearance.copy(wallpaperStyle = style)) }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Text(style.label, color = Color.White, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable { onOpenLockScreen() }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Lock Screen", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(IosBlueColor)
                        .clickable { onOpenThemeStudio() }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Theme Studio", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun TodayMetricTile(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .border(0.8.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(18.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
        Text(value, color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Color.White.copy(alpha = 0.70f), fontSize = 10.sp, maxLines = 1)
    }
}

/**
 * Authentic iPhone App Library Page with 2x2 Liquid Glass Category Folders + Instant Search.
 */
@Composable
fun IosAppLibraryPage(
    allApps: List<LaunchableApp>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    appearance: LauncherAppearanceConfig,
    nowMillis: Long,
    onLaunchApp: (LaunchableApp) -> Unit,
    onLongClickApp: (LaunchableApp) -> Unit,
    onOpenFolder: (AppLibraryCategory) -> Unit
) {
    val categories = remember(allApps) { AppLibraryCategorizer.categorize(allApps) }
    val filteredApps = remember(allApps, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList() else allApps.filter { app ->
            val iosName = IosIconPackMapper.resolveDisplayName(app).lowercase()
            iosName.contains(q) || app.label.lowercase().contains(q) || app.packageName.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IosGlassSurface(
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(contentAlignment = Alignment.CenterStart) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "App Library (${allApps.size} apps)",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                    cursorBrush = SolidColor(IosBlueColor),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (searchQuery.isNotBlank()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    Ios17AppIconTile(
                        app = app,
                        nowMillis = nowMillis,
                        appearance = appearance,
                        jiggle = false,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onLongClickApp(app) }
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(categories, key = { it.title }) { category ->
                    IosAppLibraryFolderCard(
                        category = category,
                        appearance = appearance,
                        nowMillis = nowMillis,
                        onLaunchApp = onLaunchApp,
                        onOpenFolder = { onOpenFolder(category) }
                    )
                }
            }
        }
    }
}

@Composable
private fun IosAppLibraryFolderCard(
    category: AppLibraryCategory,
    appearance: LauncherAppearanceConfig,
    nowMillis: Long,
    onLaunchApp: (LaunchableApp) -> Unit,
    onOpenFolder: () -> Unit
) {
    val top3 = category.apps.take(3)
    val mini4 = category.apps.drop(3).take(4)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IosGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp)
                .clickable { onOpenFolder() },
            cornerRadius = 30.dp,
            contentPadding = PaddingValues(13.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    top3.getOrNull(0)?.let { app ->
                        Box(Modifier.clickable { onLaunchApp(app) }) {
                            Ios17SquircleIcon(app = app, nowMillis = nowMillis, appearance = appearance, sizeDp = 60)
                        }
                    }
                    top3.getOrNull(1)?.let { app ->
                        Box(Modifier.clickable { onLaunchApp(app) }) {
                            Ios17SquircleIcon(app = app, nowMillis = nowMillis, appearance = appearance, sizeDp = 60)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    top3.getOrNull(2)?.let { app ->
                        Box(Modifier.clickable { onLaunchApp(app) }) {
                            Ios17SquircleIcon(app = app, nowMillis = nowMillis, appearance = appearance, sizeDp = 60)
                        }
                    } ?: Spacer(Modifier.size(60.dp))

                    // Bottom-right mini 2x2 sub-grid
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable { onOpenFolder() }
                            .padding(4.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                mini4.getOrNull(0)?.let { Ios17SquircleIcon(it, nowMillis, appearance, sizeDp = 23) }
                                mini4.getOrNull(1)?.let { Ios17SquircleIcon(it, nowMillis, appearance, sizeDp = 23) }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                mini4.getOrNull(2)?.let { Ios17SquircleIcon(it, nowMillis, appearance, sizeDp = 23) }
                                mini4.getOrNull(3)?.let { Ios17SquircleIcon(it, nowMillis, appearance, sizeDp = 23) }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${category.title} (${category.apps.size})",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * iOS 18 / iOS 26 Liquid Glass Customize Bottom Sheet (Icon Style, Large/Small Icons, 6 Wallpapers).
 */
@Composable
fun IosCustomizeBottomSheet(
    appearance: LauncherAppearanceConfig,
    onUpdate: (LauncherAppearanceConfig) -> Unit,
    onDone: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable { onDone() },
        contentAlignment = Alignment.BottomCenter
    ) {
        IosGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .clickable(enabled = false) {},
            cornerRadius = 32.dp,
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Customize Home Screen", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(IosBlueColor)
                        .clickable { onDone() }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Done", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(14.dp))

            Text("ICON STYLE (iOS 26 LIQUID GLASS)", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IosIconStyle.entries.forEach { style ->
                    val active = appearance.iconStyle == style
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) IosBlueColor else Color.White.copy(alpha = 0.14f))
                            .border(1.dp, if (active) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                            .clickable { onUpdate(appearance.copy(iconStyle = style)) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(style.label, color = Color.White, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Text("ICON SIZE", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(false to "Small (with labels)", true to "Large (clean iOS)").forEach { (isLarge, label) ->
                    val active = appearance.largeIcons == isLarge
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) Color.White else Color.White.copy(alpha = 0.14f))
                            .clickable { onUpdate(appearance.copy(largeIcons = isLarge)) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color(0xFF111827) else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Text("IPHONE 17 PRO MAX WALLPAPER", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IosWallpaperStyle.entries.forEach { style ->
                    val active = appearance.wallpaperStyle == style
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) IosBlueColor.copy(alpha = 0.50f) else Color.White.copy(alpha = 0.12f))
                            .border(1.dp, if (active) Color.White else Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                            .clickable { onUpdate(appearance.copy(wallpaperStyle = style)) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(style.label, color = Color.White, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
        }
    }
}
