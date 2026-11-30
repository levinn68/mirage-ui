package com.mirageui.app.launcher

import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mirageui.app.MainActivity
import com.mirageui.app.theme.model.ThemeDefinition
import com.mirageui.app.theme.ui.MirageTheme
import com.mirageui.app.theme.ui.MirageThemeProvider
import com.mirageui.app.theme.ui.ThemeStateHolder
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val IosBlue = Color(0xFF0A84FF)
private val IosGreen = Color(0xFF34C759)
private val IosOrange = Color(0xFFFF9F0A)
private val IosRed = Color(0xFFFF3B30)

@Composable
fun MirageHomeScreen(
    stateHolder: ThemeStateHolder,
    appsRepository: InstalledAppsRepository
) {
    val context = LocalContext.current
    val themeState by stateHolder.uiState.collectAsState()

    var allApps by remember { mutableStateOf<List<LaunchableApp>>(emptyList()) }
    var pinnedPackages by remember { mutableStateOf(appsRepository.getPinnedPackages()) }
    var customDockPackages by remember { mutableStateOf(appsRepository.getDockPackages()) }
    var searchQuery by remember { mutableStateOf("") }
    var spotlightOpen by remember { mutableStateOf(false) }
    var controlCenterOpen by remember { mutableStateOf(false) }
    var islandExpanded by remember { mutableStateOf(false) }
    var selectedAppMenu by remember { mutableStateOf<LaunchableApp?>(null) }
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var batteryPct by remember { mutableIntStateOf(LauncherSystemHelper.getBatteryPercentage(context)) }

    LaunchedEffect(Unit) {
        allApps = appsRepository.loadLaunchableApps()
    }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            batteryPct = LauncherSystemHelper.getBatteryPercentage(context)
            delay(15_000L)
        }
    }

    BackHandler(enabled = true) {
        when {
            spotlightOpen -> {
                spotlightOpen = false
                searchQuery = ""
            }
            controlCenterOpen -> controlCenterOpen = false
            islandExpanded -> islandExpanded = false
        }
    }

    val dockApps = remember(allApps, customDockPackages) {
        appsRepository.pickSmartDockApps(allApps, customDockPackages)
    }
    val orderedApps = remember(allApps, pinnedPackages, dockApps) {
        appsRepository.sortForIosHomePages(allApps, pinnedPackages, dockApps)
    }

    // Page 0: 2 iOS Widgets + 12 apps (3 rows x 4)
    // Page 1: 20 apps (5 rows x 4)
    // Page 2: iOS App Library (all apps + instant search)
    val page0Apps = remember(orderedApps) { orderedApps.take(12) }
    val page1Apps = remember(orderedApps) { orderedApps.drop(12).take(20) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })

    val filteredApps = remember(allApps, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) allApps else allApps.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
    }

    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dayOfWeekText = remember(nowMillis) {
        SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(nowMillis)).uppercase()
    }
    val dayNumberText = remember(nowMillis) {
        SimpleDateFormat("d", Locale.getDefault()).format(Date(nowMillis))
    }
    val monthText = remember(nowMillis) {
        SimpleDateFormat("MMM", Locale.getDefault()).format(Date(nowMillis))
    }

    MirageThemeProvider(tokens = themeState.activeTheme.tokens) {
        val tokens = MirageTheme.tokens

        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF030712)) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Procedural iPhone 17 Pro Max Liquid Glass Wallpaper
                Ios17LiquidWallpaper(themeId = themeState.activeTheme.id)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(6.dp))

                    // Authentic Interactive Dynamic Island
                    DynamicIslandCapsule(
                        expanded = islandExpanded,
                        timeText = timeText,
                        batteryPct = batteryPct,
                        activeTheme = themeState.activeTheme,
                        themes = themeState.themes,
                        onToggleExpand = { islandExpanded = !islandExpanded },
                        onSelectThemeQuick = { id ->
                            stateHolder.applyThemeQuick(id)
                        },
                        onOpenControlCenter = {
                            islandExpanded = false
                            controlCenterOpen = true
                        },
                        onOpenThemeStudio = {
                            islandExpanded = false
                            context.startActivity(
                                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    )

                    Spacer(Modifier.height(10.dp))

                    // Swipeable iPhone Home Screen Pages + App Library
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { page ->
                        when (page) {
                            0 -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 18.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // Top Row: Dual 2x2 iOS 26 Liquid Glass Widgets
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        IosClockDateWidget(
                                            dayOfWeek = dayOfWeekText,
                                            dayNumber = dayNumberText,
                                            monthText = monthText,
                                            timeText = timeText,
                                            themeName = themeState.activeTheme.name,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IosBatteryControlWidget(
                                            batteryPct = batteryPct,
                                            onOpenControlCenter = { controlCenterOpen = true },
                                            onOpenThemeStudio = {
                                                context.startActivity(
                                                    Intent(context, MainActivity::class.java)
                                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    // 4x3 Full-Bleed iOS Squircle App Grid
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(4),
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        items(page0Apps, key = { it.packageName }) { app ->
                                            IosAppIconTile(
                                                app = app,
                                                onClick = { LauncherSystemHelper.launchApp(context, app) },
                                                onLongClick = { selectedAppMenu = app }
                                            )
                                        }
                                    }
                                }
                            }

                            1 -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(4),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 18.dp),
                                    contentPadding = PaddingValues(top = 4.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(page1Apps, key = { it.packageName }) { app ->
                                        IosAppIconTile(
                                            app = app,
                                            onClick = { LauncherSystemHelper.launchApp(context, app) },
                                            onLongClick = { selectedAppMenu = app }
                                        )
                                    }
                                }
                            }

                            else -> {
                                // Page 2: iOS App Library
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    IosLiquidGlassCard(
                                        cornerRadius = 20.dp,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(contentAlignment = Alignment.CenterStart) {
                                            if (searchQuery.isEmpty()) {
                                                Text(
                                                    text = "App Library (${allApps.size} apps)",
                                                    color = Color.White.copy(alpha = 0.68f),
                                                    fontSize = 15.sp
                                                )
                                            }
                                            BasicTextField(
                                                value = searchQuery,
                                                onValueChange = { searchQuery = it },
                                                singleLine = true,
                                                textStyle = TextStyle(
                                                    color = Color.White,
                                                    fontSize = 15.sp
                                                ),
                                                cursorBrush = SolidColor(IosBlue),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }

                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(4),
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(bottom = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        items(filteredApps, key = { it.packageName }) { app ->
                                            IosAppIconTile(
                                                app = app,
                                                onClick = { LauncherSystemHelper.launchApp(context, app) },
                                                onLongClick = { selectedAppMenu = app }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Authentic iPhone Centered Search Pill + Page Dots
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IosGlassPillButton(
                            text = "Search",
                            onClick = { spotlightOpen = true }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            repeat(3) { idx ->
                                Box(
                                    modifier = Modifier
                                        .size(if (pagerState.currentPage == idx) 7.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (pagerState.currentPage == idx) Color.White
                                            else Color.White.copy(alpha = 0.35f)
                                        )
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Authentic Floating iOS 26 Liquid Glass Dock (4 Full Squircle Icons)
                    IosLiquidGlassDock(
                        dockApps = dockApps,
                        onLaunch = { app -> LauncherSystemHelper.launchApp(context, app) },
                        onLongClick = { app -> selectedAppMenu = app },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    // iOS Home Indicator Bar
                    Box(
                        modifier = Modifier
                            .width(134.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.85f))
                    )
                    Spacer(Modifier.height(4.dp))
                }

                // iOS Spotlight Search Overlay
                AnimatedVisibility(
                    visible = spotlightOpen,
                    enter = fadeIn() + scaleIn(initialScale = 0.96f),
                    exit = fadeOut() + scaleOut(targetScale = 0.96f)
                ) {
                    IosSpotlightOverlay(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        apps = filteredApps,
                        onLaunch = { app ->
                            LauncherSystemHelper.launchApp(context, app)
                            spotlightOpen = false
                            searchQuery = ""
                        },
                        onLongClick = { selectedAppMenu = it },
                        onClose = {
                            spotlightOpen = false
                            searchQuery = ""
                        }
                    )
                }

                // iOS 26 Liquid Glass Control Center Overlay
                AnimatedVisibility(
                    visible = controlCenterOpen,
                    enter = fadeIn() + scaleIn(initialScale = 0.95f),
                    exit = fadeOut() + scaleOut(targetScale = 0.95f)
                ) {
                    IosControlCenterOverlay(
                        batteryPct = batteryPct,
                        activeTheme = themeState.activeTheme,
                        themes = themeState.themes,
                        onSelectTheme = { stateHolder.applyThemeQuick(it) },
                        onOpenWifi = { LauncherSystemHelper.openWifiSettings(context) },
                        onOpenBluetooth = { LauncherSystemHelper.openBluetoothSettings(context) },
                        onOpenDisplay = { LauncherSystemHelper.openDisplaySettings(context) },
                        onOpenSound = { LauncherSystemHelper.openSoundSettings(context) },
                        onOpenThemeStudio = {
                            controlCenterOpen = false
                            context.startActivity(
                                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        },
                        onOpenSettings = {
                            controlCenterOpen = false
                            LauncherSystemHelper.openDeviceSettings(context)
                        },
                        onClose = { controlCenterOpen = false }
                    )
                }
            }
        }

        // Long-press iOS Context Menu (Pin to Home / Pin to Dock / App Info)
        selectedAppMenu?.let { app ->
            val isPinned = app.packageName in pinnedPackages
            val isInDock = app.packageName in customDockPackages
            AlertDialog(
                onDismissRequest = { selectedAppMenu = null },
                containerColor = tokens.opaqueFallbackSurface,
                titleContentColor = Color.White,
                textContentColor = Color.White.copy(alpha = 0.72f),
                title = { Text(app.label, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(app.packageName, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        TextButton(
                            onClick = {
                                pinnedPackages = appsRepository.togglePinnedPackage(app.packageName)
                                selectedAppMenu = null
                            }
                        ) {
                            Text(
                                text = if (isPinned) "Remove from Top of Home" else "Pin to Home Page 1",
                                color = IosBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        TextButton(
                            onClick = {
                                customDockPackages = appsRepository.toggleDockPackage(app.packageName)
                                selectedAppMenu = null
                            }
                        ) {
                            Text(
                                text = if (isInDock) "Remove from Dock" else "Add to Liquid Glass Dock",
                                color = tokens.accentSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        LauncherSystemHelper.openAppInfo(context, app.packageName)
                        selectedAppMenu = null
                    }) {
                        Text("App Info", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedAppMenu = null }) {
                        Text("Close", color = Color.White.copy(alpha = 0.65f))
                    }
                }
            )
        }
    }
}

@Composable
private fun IosLiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = MirageTheme.tokens
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.20f),
                        tokens.surface.copy(alpha = 0.42f),
                        Color.Black.copy(alpha = 0.28f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.56f),
                        Color.White.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.26f)
                    )
                ),
                shape = shape
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
private fun DynamicIslandCapsule(
    expanded: Boolean,
    timeText: String,
    batteryPct: Int,
    activeTheme: ThemeDefinition,
    themes: List<ThemeDefinition>,
    onToggleExpand: () -> Unit,
    onSelectThemeQuick: (String) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenThemeStudio: () -> Unit
) {
    val tokens = MirageTheme.tokens
    val width by animateDpAsState(
        targetValue = if (expanded) 342.dp else 132.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "islandWidth"
    )
    val corner by animateDpAsState(
        targetValue = if (expanded) 32.dp else 20.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "islandCorner"
    )

    Column(
        modifier = Modifier
            .width(width)
            .clip(RoundedCornerShape(corner))
            .background(Color.Black.copy(alpha = 0.94f))
            .border(
                width = 0.8.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = RoundedCornerShape(corner)
            )
            .clickable { onToggleExpand() }
            .padding(horizontal = 14.dp, vertical = if (expanded) 14.dp else 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!expanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(tokens.accentPrimary, tokens.accentSecondary))
                        )
                )
                Text(
                    text = timeText,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (batteryPct >= 0) "$batteryPct%" else "iOS",
                    color = IosGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(tokens.accentPrimary, tokens.accentSecondary))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("M", color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "MIRAGE Liquid Glass",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${activeTheme.name} · ${if (batteryPct >= 0) "$batteryPct%" else "Ready"}",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 11.sp
                        )
                    }
                }
                Text(
                    text = timeText,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(12.dp))

            // Quick 1-Tap Theme Switcher Row inside Dynamic Island
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                themes.forEach { preset ->
                    val isActive = preset.id == activeTheme.id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isActive) tokens.accentPrimary.copy(alpha = 0.35f)
                                else Color.White.copy(alpha = 0.10f)
                            )
                            .border(
                                1.dp,
                                if (isActive) tokens.accentPrimary else Color.White.copy(alpha = 0.15f),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectThemeQuick(preset.id) }
                            .padding(vertical = 7.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.name.substringBefore(" "),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(IosBlue.copy(alpha = 0.85f))
                        .clickable { onOpenControlCenter() }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Control Center", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { onOpenThemeStudio() }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Theme Studio", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun IosClockDateWidget(
    dayOfWeek: String,
    dayNumber: String,
    monthText: String,
    timeText: String,
    themeName: String,
    modifier: Modifier = Modifier
) {
    IosLiquidGlassCard(
        modifier = modifier.height(158.dp),
        cornerRadius = 28.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = dayOfWeek,
            color = IosRed,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            maxLines = 1
        )
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = dayNumber,
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Light,
                lineHeight = 38.sp
            )
            Text(
                text = monthText,
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = timeText,
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.6).sp
        )
        Text(
            text = themeName,
            color = Color.White.copy(alpha = 0.68f),
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun IosBatteryControlWidget(
    batteryPct: Int,
    onOpenControlCenter: () -> Unit,
    onOpenThemeStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safePct = batteryPct.coerceIn(0, 100)
    val ringColor = when {
        safePct <= 20 -> IosRed
        safePct <= 40 -> IosOrange
        else -> IosGreen
    }
    val deviceName = remember { Build.MODEL?.take(14) ?: "Android" }

    IosLiquidGlassCard(
        modifier = modifier
            .height(158.dp)
            .clickable { onOpenControlCenter() },
        cornerRadius = 28.dp,
        contentPadding = PaddingValues(15.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular iOS Battery Ring Gauge
            Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = Color.White.copy(alpha = 0.16f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = (safePct / 100f) * 360f,
                        useCenter = false,
                        style = stroke
                    )
                }
                Text(
                    text = if (batteryPct >= 0) "$safePct%" else "--",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "BATTERIES",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = deviceName,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .clickable { onOpenControlCenter() }
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Control", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(IosBlue.copy(alpha = 0.8f))
                    .clickable { onOpenThemeStudio() }
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Themes", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IosAppIconTile(
    app: LaunchableApp,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val squircle = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(squircle)
                .background(Color.White.copy(alpha = 0.14f))
                .border(
                    width = 0.85.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.60f),
                            Color.White.copy(alpha = 0.12f),
                            Color.White.copy(alpha = 0.25f)
                        )
                    ),
                    shape = squircle
                )
        ) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = app.label,
            color = Color.White,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = TextStyle(
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.65f),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 4f
                )
            )
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IosLiquidGlassDock(
    dockApps: List<LaunchableApp>,
    onLaunch: (LaunchableApp) -> Unit,
    onLongClick: (LaunchableApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val dockShape = RoundedCornerShape(32.dp)
    val iconShape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(dockShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.12f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.58f),
                        Color.White.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.30f)
                    )
                ),
                shape = dockShape
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        dockApps.forEach { app ->
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(iconShape)
                    .border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = 0.42f),
                        shape = iconShape
                    )
                    .combinedClickable(
                        onClick = { onLaunch(app) },
                        onLongClick = { onLongClick(app) }
                    )
            ) {
                Image(
                    bitmap = app.icon,
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun IosGlassPillButton(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.18f))
            .border(0.8.dp, Color.White.copy(alpha = 0.38f), CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun IosSpotlightOverlay(
    query: String,
    onQueryChange: (String) -> Unit,
    apps: List<LaunchableApp>,
    onLaunch: (LaunchableApp) -> Unit,
    onLongClick: (LaunchableApp) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE6050812))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IosLiquidGlassCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text("Search apps...", color = Color.White.copy(alpha = 0.6f), fontSize = 15.sp)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                        cursorBrush = SolidColor(IosBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            TextButton(onClick = onClose) {
                Text("Cancel", color = IosBlue, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Text(
            text = if (query.isBlank()) "SIRI SUGGESTIONS & APPS" else "RESULTS (${apps.size})",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                IosAppIconTile(
                    app = app,
                    onClick = { onLaunch(app) },
                    onLongClick = { onLongClick(app) }
                )
            }
        }
    }
}

@Composable
private fun IosControlCenterOverlay(
    batteryPct: Int,
    activeTheme: ThemeDefinition,
    themes: List<ThemeDefinition>,
    onSelectTheme: (String) -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenDisplay: () -> Unit,
    onOpenSound: () -> Unit,
    onOpenThemeStudio: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit
) {
    val tokens = MirageTheme.tokens
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEB040711))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Control Center",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            IosGlassPillButton(text = "Done", onClick = onClose)
        }

        // Connectivity 2x2 iOS Liquid Glass Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IosLiquidGlassCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 26.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Text("CONNECTIVITY", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ControlTileButton("Wi-Fi", IosBlue, onOpenWifi, Modifier.weight(1f))
                    ControlTileButton("BT", IosBlue, onOpenBluetooth, Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ControlTileButton("Display", Color.White.copy(alpha = 0.22f), onOpenDisplay, Modifier.weight(1f))
                    ControlTileButton("Sound", Color.White.copy(alpha = 0.22f), onOpenSound, Modifier.weight(1f))
                }
            }

            IosLiquidGlassCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 26.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Text("DEVICE STATUS", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (batteryPct >= 0) "$batteryPct%" else "Ready",
                    color = IosGreen,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = Build.MODEL ?: "Android",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(10.dp))
                ControlTileButton("Phone Settings", Color.White.copy(alpha = 0.18f), onOpenSettings, Modifier.fillMaxWidth())
            }
        }

        // Instant Liquid Glass Theme Switcher Module
        IosLiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            Text(
                text = "LIQUID GLASS ATMOSPHERE",
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                themes.forEach { preset ->
                    val isActive = preset.id == activeTheme.id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isActive) tokens.accentPrimary.copy(alpha = 0.38f)
                                else Color.White.copy(alpha = 0.12f)
                            )
                            .border(
                                1.dp,
                                if (isActive) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.16f),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectTheme(preset.id) }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.name,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            ControlTileButton(
                label = "Open MIRAGE Theme Studio",
                bgColor = IosBlue,
                onClick = onOpenThemeStudio,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ControlTileButton(
    label: String,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
