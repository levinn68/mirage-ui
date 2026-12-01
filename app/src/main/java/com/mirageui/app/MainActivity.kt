
package com.mirageui.app

import android.app.WallpaperManager
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val PREFS = "mirage_preferences"
private const val ACTIVE_THEME = "active_theme_id"
private const val PAGE_HOME = "home"
private const val PAGE_DRAWER = "drawer"
private const val PAGE_THEMES = "themes"
private const val PAGE_WALLPAPERS = "wallpapers"
private const val PAGE_SETTINGS = "settings"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            (android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        setContent {
            MirageApp(
                initialId = prefs.getString(ACTIVE_THEME, "liquid-glass") ?: "liquid-glass",
                onApply = { id ->
                    prefs.edit().putString(ACTIVE_THEME, id).commit()
                }
            )
        }
    }
}

private data class ThemePreset(
    val id: String,
    val name: String,
    val description: String,
    val accent: Color,
    val secondary: Color,
    val background: Color,
    val surface: Color
)

private val presets = listOf(
    ThemePreset("liquid-glass", "Liquid Glass", "Obsidian · silver · violet · cyan",
        Color(0xFF9B8CFF), Color(0xFF66D9F2), Color(0xFF080A12), Color(0xFF252938)),
    ThemePreset("obsidian-cyan", "Obsidian Cyan", "Dark glass with crisp cyan highlights",
        Color(0xFF54DDF2), Color(0xFF9ABEFF), Color(0xFF050D14), Color(0xFF172832)),
    ThemePreset("violet-pulse", "Violet Pulse", "Violet and magenta ambient glass",
        Color(0xFFB59AFF), Color(0xFFE39BD8), Color(0xFF100A18), Color(0xFF2A2037))
)

private data class InstalledApp(
    val label: String,
    val packageName: String,
    val icon: android.graphics.drawable.Drawable
)

@Composable
private fun MirageApp(initialId: String, onApply: (String) -> Boolean) {
    val context = LocalContext.current
    var activeId by remember { mutableStateOf(initialId) }
    var selectedId by remember { mutableStateOf(initialId) }
    var page by remember { mutableStateOf(PAGE_HOME) }
    var message by remember { mutableStateOf("MIRAGE is ready. Choose your atmosphere.") }
    var wallpaperName by remember { mutableStateOf("Original wallpaper") }
    var apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var isLauncherRole by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val active = presets.firstOrNull { it.id == activeId } ?: presets.first()
    val selected = presets.firstOrNull { it.id == selectedId } ?: presets.first()

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) {
            message = "Wallpaper selection cancelled."
        } else {
            runCatching {
                val input = context.contentResolver.openInputStream(uri)
                    ?: error("Cannot open selected image")
                val bitmap = input.use { BitmapFactory.decodeStream(it) }
                    ?: error("Unsupported image")
                WallpaperManager.getInstance(context).setBitmap(bitmap)
                bitmap.recycle()
                wallpaperName = "Custom wallpaper applied"
                message = "Wallpaper updated successfully."
            }.onFailure {
                message = "Wallpaper could not be applied: ${it.message ?: "unknown error"}"
            }
        }
    }

    val launcherRoleRequest = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        isLauncherRole = checkHomeRole(context)
        message = if (isLauncherRole) "MIRAGE is now your Home app." else "Home app was not changed."
    }

    LaunchedEffect(Unit) {
        isLauncherRole = checkHomeRole(context)
        apps = withContext(Dispatchers.IO) { loadLaunchableApps(context) }
    }

    val filteredApps = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter {
            it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = active.background) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                active.accent.copy(alpha = 0.18f),
                                active.background,
                                Color(0xFF05060A)
                            )
                        )
                    )
            ) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(top = 28.dp, start = 18.dp, end = 18.dp, bottom = 88.dp)
                ) {
                    TopBar(active)
                    AnimatedContent(
                        targetState = page,
                        label = "mirage-page",
                        transitionSpec = {
                            (slideInVertically(tween(240)) { it / 12 } + fadeIn(tween(180))) togetherWith
                                (slideOutVertically(tween(160)) { -it / 16 } + fadeOut(tween(140)))
                        }
                    ) { target ->
                        when (target) {
                            PAGE_HOME -> HomePage(
                                active = active,
                                isLauncherRole = isLauncherRole,
                                apps = apps.take(8),
                                wallpaperName = wallpaperName,
                                onOpenDrawer = { page = PAGE_DRAWER },
                                onSetHome = {
                                    requestHomeRole(context, launcherRoleRequest::launch)
                                },
                                onThemes = { page = PAGE_THEMES },
                                onWallpaper = { page = PAGE_WALLPAPERS }
                            )
                            PAGE_DRAWER -> AppDrawerPage(
                                apps = filteredApps,
                                query = query,
                                onQueryChange = { query = it },
                                onLaunch = { launchInstalledApp(context, it) }
                            )
                            PAGE_THEMES -> ThemeStudioPage(
                                active = active,
                                selected = selected,
                                activeId = activeId,
                                selectedId = selectedId,
                                onSelect = { selectedId = it },
                                onApply = {
                                    val success = onApply(selected.id)
                                    if (success) {
                                        activeId = selected.id
                                        message = "${selected.name} saved and applied to MIRAGE surfaces."
                                    } else {
                                        message = "Could not save theme. Previous theme is still active."
                                    }
                                },
                                onReset = {
                                    selectedId = "liquid-glass"
                                    if (onApply("liquid-glass")) {
                                        activeId = "liquid-glass"
                                        message = "Liquid Glass restored."
                                    } else {
                                        message = "Reset failed. Previous theme retained."
                                    }
                                }
                            )
                            PAGE_WALLPAPERS -> WallpapersPage(
                                wallpaperName = wallpaperName,
                                onPick = { wallpaperPicker.launch("image/*") }
                            )
                            else -> SettingsPage(
                                isLauncherRole = isLauncherRole,
                                message = message,
                                onSetHome = { requestHomeRole(context, launcherRoleRequest::launch) },
                                onOpenSystemHomeSettings = {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                                    }.onFailure { message = "Open Default apps in Android Settings to switch launcher." }
                                }
                            )
                        }
                    }
                }

                BottomDock(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(start = 18.dp, end = 18.dp, bottom = 18.dp),
                    active = active,
                    currentPage = page,
                    onNavigate = { page = it }
                )
            }
        }
    }
}

private fun checkHomeRole(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleManager = context.getSystemService(RoleManager::class.java)
        return roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true
    }
    return false
}

private fun requestHomeRole(
    context: Context,
    launch: (Intent) -> Unit
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager?.isRoleAvailable(RoleManager.ROLE_HOME) == true) {
            launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
        } else {
            context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        }
    } else {
        context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
    }
}

@Suppress("DEPRECATION")
private fun loadLaunchableApps(context: Context): List<InstalledApp> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        .mapNotNull { info ->
            val packageName = info.activityInfo?.packageName ?: return@mapNotNull null
            if (packageName == context.packageName) return@mapNotNull null
            InstalledApp(
                label = info.loadLabel(pm).toString(),
                packageName = packageName,
                icon = info.loadIcon(pm)
            )
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase() }
}

private fun launchInstalledApp(context: Context, packageName: String) {
    runCatching {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?: error("No launch activity")
        context.startActivity(launchIntent)
    }
}

@Composable
private fun TopBar(theme: ThemePreset) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        GlassOrb(theme)
        Spacer(Modifier.width(12.dp))
        Column {
            Text("MIRAGE UI", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp, letterSpacing = 1.sp)
            Text("SYSTEM EXPERIENCE", color = theme.secondary, fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.weight(1f))
        GlassChip("NON-ROOT", theme.secondary)
    }
}

@Composable
private fun GlassOrb(theme: ThemePreset) {
    Box(
        Modifier.size(42.dp)
            .background(Brush.radialGradient(listOf(Color.White.copy(alpha = .65f), theme.accent, theme.background)), CircleShape)
            .border(1.dp, Color.White.copy(alpha = .48f), CircleShape)
            .shadow(12.dp, CircleShape, ambientColor = theme.accent.copy(alpha = .5f)),
        contentAlignment = Alignment.Center
    ) {
        Text("M", color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp)
    }
}

@Composable
private fun HomePage(
    active: ThemePreset,
    isLauncherRole: Boolean,
    apps: List<InstalledApp>,
    wallpaperName: String,
    onOpenDrawer: () -> Unit,
    onSetHome: () -> Unit,
    onThemes: () -> Unit,
    onWallpaper: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("YOUR DEVICE. YOUR ATMOSPHERE.", color = active.secondary, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text("A calmer kind\nof extraordinary.", color = Color.White, fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
        GlassPanel(active, Modifier.fillMaxWidth()) {
            Text("ACTIVE EXPERIENCE", color = active.secondary, fontSize = 9.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text(active.name, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
            Text("Home · App drawer · MIRAGE surfaces", color = Color.White.copy(alpha = .62f), fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            Text("Wallpaper · $wallpaperName", color = active.secondary, fontSize = 11.sp)
        }
        if (!isLauncherRole) {
            GlassPanel(active, Modifier.fillMaxWidth()) {
                Text("MAKE MIRAGE YOUR HOME", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Use MIRAGE as your default launcher to replace the home screen and app drawer.", color = Color.White.copy(alpha = .68f), fontSize = 12.sp, lineHeight = 18.sp)
                Button(onClick = onSetHome, colors = ButtonDefaults.buttonColors(containerColor = active.accent, contentColor = Color(0xFF0B0D15))) {
                    Text("Set as default Home")
                }
            }
        } else {
            Text("FREQUENT APPS", color = active.secondary, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                apps.take(4).forEach { app ->
                    AppShortcut(app, Modifier.weight(1f)) { /* Home shortcuts are opened from app drawer for now */ }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction("APP DRAWER", active, onOpenDrawer, Modifier.weight(1f))
            QuickAction("WALLPAPER", active, onWallpaper, Modifier.weight(1f))
            QuickAction("THEMES", active, onThemes, Modifier.weight(1f))
        }
        GlassPanel(active, Modifier.fillMaxWidth()) {
            Text("SYSTEM COMPATIBILITY", color = active.secondary, fontSize = 9.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
            Text("MIRAGE owns its launcher surfaces. Android still owns the status bar, notification shade, Recents and secure lock screen.", color = Color.White.copy(alpha = .68f), fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun AppDrawerPage(
    apps: List<InstalledApp>,
    query: String,
    onQueryChange: (String) -> Unit,
    onLaunch: (String) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(top = 22.dp)) {
        Text("YOUR APPS", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Search and launch installed apps.", color = Color(0xFFB7BECE), fontSize = 13.sp)
        Spacer(Modifier.height(14.dp))
        androidx.compose.material3.OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Search apps") }
        )
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(82.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                AppShortcut(app, Modifier.fillMaxWidth()) { onLaunch(app.packageName) }
            }
        }
    }
}

@Composable
private fun AppShortcut(app: InstalledApp, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(5.dp)
            .semantics { contentDescription = "Open ${app.label}" },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.foundation.Image(
            painter = remember(app.icon) { BitmapPainter(app.icon.toBitmap().asImageBitmap()) },
            contentDescription = null,
            modifier = Modifier.size(46.dp)
        )
        Spacer(Modifier.height(5.dp))
        Text(app.label, color = Color.White, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ThemeStudioPage(
    active: ThemePreset,
    selected: ThemePreset,
    activeId: String,
    selectedId: String,
    onSelect: (String) -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("THEME STUDIO", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("One visual language for every MIRAGE surface.", color = Color.White.copy(alpha = .62f), fontSize = 13.sp)
        presets.forEach { preset ->
            GlassPanel(preset, Modifier.fillMaxWidth().clickable { onSelect(preset.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Brush.linearGradient(listOf(preset.accent, preset.secondary, preset.background)), RoundedCornerShape(14.dp)))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(preset.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(preset.description, color = Color.White.copy(alpha = .62f), fontSize = 11.sp)
                    }
                    Text(if (activeId == preset.id) "ACTIVE" else if (selectedId == preset.id) "PREVIEW" else "", color = preset.secondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        GlassPanel(selected, Modifier.fillMaxWidth()) {
            Text("LIVE PREVIEW", color = selected.secondary, fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            GlassPanel(selected, Modifier.fillMaxWidth()) {
                Text("MIRAGE", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Refraction · Soft highlights · Depth", color = Color.White.copy(alpha = .72f), fontSize = 11.sp)
            }
        }
        Button(onClick = onApply, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = selected.accent, contentColor = Color(0xFF10121B))) {
            Text(if (activeId == selectedId) "Theme is active" else "Apply theme")
        }
        Button(onClick = onReset, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = selected.surface)) {
            Text("Reset to Liquid Glass", color = Color.White)
        }
    }
}

@Composable
private fun WallpapersPage(wallpaperName: String, onPick: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("WALLPAPERS", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Give your Liquid Glass surfaces an atmosphere.", color = Color.White.copy(alpha = .62f), fontSize = 13.sp)
        GlassPanel(presets.first()) {
            Text("CURRENT WALLPAPER", color = presets.first().secondary, fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
            Text(wallpaperName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(130.dp))
            Text("Wallpaper is applied through Android's wallpaper API.", color = Color.White.copy(alpha = .62f), fontSize = 11.sp)
        }
        Button(onClick = onPick, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = presets.first().accent, contentColor = Color(0xFF10121B))) {
            Text("Choose image from device")
        }
        Text("Android decides which wallpaper destinations are available on this device.", color = Color.White.copy(alpha = .58f), fontSize = 11.sp)
    }
}

@Composable
private fun SettingsPage(
    isLauncherRole: Boolean,
    message: String,
    onSetHome: () -> Unit,
    onOpenSystemHomeSettings: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("SETTINGS & RECOVERY", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        GlassPanel(presets.first()) {
            Text("DEFAULT HOME", color = presets.first().secondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(if (isLauncherRole) "MIRAGE is the active Home app" else "MIRAGE is not the active Home app", color = Color.White, fontSize = 14.sp)
            Button(onClick = if (isLauncherRole) onOpenSystemHomeSettings else onSetHome) {
                Text(if (isLauncherRole) "Switch launcher" else "Set MIRAGE as Home")
            }
        }
        GlassPanel(presets.first()) {
            Text("LATEST STATUS", color = presets.first().secondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(message, color = Color.White, fontSize = 12.sp)
        }
        Text("To return to ASUS Launcher, open Android Settings → Apps → Default apps → Home app and select ASUS Launcher.", color = Color.White.copy(alpha = .65f), fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun QuickAction(label: String, theme: ThemePreset, onClick: () -> Unit, modifier: Modifier = Modifier) {
    GlassPanel(theme, modifier.clickable(onClick = onClick)) {
        Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .6.sp)
    }
}

@Composable
private fun BottomDock(
    modifier: Modifier,
    active: ThemePreset,
    currentPage: String,
    onNavigate: (String) -> Unit
) {
    Row(
        modifier.fillMaxWidth()
            .background(Brush.linearGradient(listOf(active.surface.copy(alpha = .94f), active.background.copy(alpha = .92f))), RoundedCornerShape(26.dp))
            .border(1.dp, Color.White.copy(alpha = .16f), RoundedCornerShape(26.dp))
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(
            PAGE_HOME to "Home",
            PAGE_DRAWER to "Apps",
            PAGE_THEMES to "Themes",
            PAGE_WALLPAPERS to "Wall",
            PAGE_SETTINGS to "More"
        ).forEach { (route, label) ->
            val selected = currentPage == route
            val color by animateColorAsState(if (selected) active.secondary else Color.White.copy(alpha = .65f), label = "dock-$route")
            Column(
                Modifier.clip(RoundedCornerShape(16.dp)).clickable { onNavigate(route) }
                    .background(if (selected) active.accent.copy(alpha = .18f) else Color.Transparent)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(label, color = color, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@Composable
private fun GlassChip(label: String, accent: Color) {
    Box(
        Modifier.background(accent.copy(alpha = .12f), RoundedCornerShape(50))
            .border(1.dp, accent.copy(alpha = .34f), RoundedCornerShape(50))
            .padding(horizontal = 11.dp, vertical = 7.dp)
    ) {
        Text(label, color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}

@Composable
private fun GlassPanel(
    theme: ThemePreset,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "glass-press-scale"
    )
    Column(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF3B4052).copy(alpha = 0.78f),
                        theme.surface.copy(alpha = 0.86f),
                        Color(0xFF111522).copy(alpha = 0.94f)
                    )
                ),
                shape
            )
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = .34f), theme.accent.copy(alpha = .34f), Color.White.copy(alpha = .08f))), shape)
            .padding(17.dp),
        content = content
    )
}