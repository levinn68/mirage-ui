package com.mirageui.app.launcher

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mirageui.app.MainActivity
import com.mirageui.app.theme.ui.MirageTheme
import com.mirageui.app.theme.ui.MirageThemeProvider
import com.mirageui.app.theme.ui.ThemeStateHolder
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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

    val page0Apps = remember(orderedApps) { orderedApps.take(12) }
    val page1Apps = remember(orderedApps) { orderedApps.drop(12).take(20) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })

    val filteredApps = remember(allApps, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) allApps else allApps.filter { app ->
            val iosName = IosIconPackMapper.resolveDisplayName(app).lowercase()
            iosName.contains(q) || app.label.lowercase().contains(q) || app.packageName.lowercase().contains(q)
        }
    }

    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateShortText = remember(nowMillis) {
        SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date(nowMillis))
    }
    val isDaytime = remember(nowMillis) {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        cal.get(Calendar.HOUR_OF_DAY) in 6..17
    }

    MirageThemeProvider(tokens = themeState.activeTheme.tokens) {
        val tokens = MirageTheme.tokens

        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF030712)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        var totalDrag = 0f
                        detectVerticalDragGestures(
                            onDragStart = { totalDrag = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                totalDrag += dragAmount
                                if (totalDrag > 95f && !controlCenterOpen && !spotlightOpen) {
                                    controlCenterOpen = true
                                    totalDrag = 0f
                                }
                            }
                        )
                    }
            ) {
                // Procedural iPhone 17 Pro Max Liquid Glass Wallpaper
                Ios17LiquidWallpaper(themeId = themeState.activeTheme.id)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Authentic iPhone 17 Pro Max Status Bar + Integrated Dynamic Island
                    IPhone17StatusBarWithIsland(
                        timeText = timeText,
                        batteryPct = batteryPct,
                        islandExpanded = islandExpanded,
                        activeTheme = themeState.activeTheme,
                        themes = themeState.themes,
                        onToggleIsland = { islandExpanded = !islandExpanded },
                        onSelectThemeQuick = { id -> stateHolder.applyThemeQuick(id) },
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

                    Spacer(Modifier.height(12.dp))

                    // Swipeable iPhone 17 Pro Max Home Pages + App Library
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
                                        .padding(horizontal = 20.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // Dual 2x2 iOS 26 Liquid Glass Widgets with authentic labels underneath
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        IosWeatherClockWidget(
                                            timeText = timeText,
                                            dateShortText = dateShortText,
                                            isDaytime = isDaytime,
                                            themeName = themeState.activeTheme.name,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IosFourRingBatteriesWidget(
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

                                    // 4x3 Full-Size 62dp iOS 26 Squircle App Grid
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(4),
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        items(page0Apps, key = { it.packageName }) { app ->
                                            Ios17AppIconTile(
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
                                        .padding(horizontal = 20.dp),
                                    contentPadding = PaddingValues(top = 4.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(page1Apps, key = { it.packageName }) { app ->
                                        Ios17AppIconTile(
                                            app = app,
                                            onClick = { LauncherSystemHelper.launchApp(context, app) },
                                            onLongClick = { selectedAppMenu = app }
                                        )
                                    }
                                }
                            }

                            else -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                                    color = Color.White.copy(alpha = 0.70f),
                                                    fontSize = 15.sp
                                                )
                                            }
                                            BasicTextField(
                                                value = searchQuery,
                                                onValueChange = { searchQuery = it },
                                                singleLine = true,
                                                textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                                                cursorBrush = SolidColor(IosBlueColor),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }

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

                    // iPhone Centered Search Pill + Page Dots
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.20f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                                .clickable { spotlightOpen = true }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Search",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            repeat(3) { idx ->
                                Box(
                                    modifier = Modifier
                                        .size(if (pagerState.currentPage == idx) 7.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (pagerState.currentPage == idx) Color.White
                                            else Color.White.copy(alpha = 0.36f)
                                        )
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Floating iPhone 17 Pro Max Liquid Glass Dock (4 x 62dp Squircle Icons)
                    Ios17FloatingDock(
                        dockApps = dockApps,
                        onLaunch = { app -> LauncherSystemHelper.launchApp(context, app) },
                        onLongClick = { app -> selectedAppMenu = app },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    // iOS Home Indicator Bar
                    Box(
                        modifier = Modifier
                            .width(138.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.88f))
                    )
                    Spacer(Modifier.height(4.dp))
                }

                // iOS Spotlight Search Overlay
                AnimatedVisibility(
                    visible = spotlightOpen,
                    enter = fadeIn() + scaleIn(initialScale = 0.96f),
                    exit = fadeOut() + scaleOut(targetScale = 0.96f)
                ) {
                    Ios17SpotlightOverlay(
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

                // Authentic iPhone 17 Pro Max Control Center Overlay
                AnimatedVisibility(
                    visible = controlCenterOpen,
                    enter = fadeIn() + scaleIn(initialScale = 0.95f),
                    exit = fadeOut() + scaleOut(targetScale = 0.95f)
                ) {
                    IPhone17ControlCenterOverlay(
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

        // Long-press iOS Context Menu
        selectedAppMenu?.let { app ->
            val displayName = IosIconPackMapper.resolveDisplayName(app)
            val isPinned = app.packageName in pinnedPackages
            val isInDock = app.packageName in customDockPackages
            AlertDialog(
                onDismissRequest = { selectedAppMenu = null },
                containerColor = tokens.opaqueFallbackSurface,
                titleContentColor = Color.White,
                textContentColor = Color.White.copy(alpha = 0.72f),
                title = { Text(displayName, fontWeight = FontWeight.Bold) },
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
                                color = IosBlueColor,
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
private fun IosWeatherClockWidget(
    timeText: String,
    dateShortText: String,
    isDaytime: Boolean,
    themeName: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IosGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(162.dp),
            cornerRadius = 28.dp,
            contentPadding = PaddingValues(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jakarta",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Canvas(modifier = Modifier.size(22.dp)) {
                    if (isDaytime) {
                        drawCircle(Color(0xFFFFD60A), radius = size.minDimension * 0.42f)
                    } else {
                        drawCircle(Color(0xFFE0E7FF), radius = size.minDimension * 0.40f)
                        drawCircle(
                            Color(0xFF1E293B),
                            radius = size.minDimension * 0.34f,
                            center = Offset(size.width * 0.68f, size.height * 0.36f)
                        )
                    }
                }
            }
            Text(
                text = timeText,
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-1.0).sp
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = dateShortText,
                color = Color.White.copy(alpha = 0.90f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (isDaytime) "Clear · $themeName" else "Night · $themeName",
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(5.dp))
        IosIconLabel("Weather")
    }
}

@Composable
private fun IosFourRingBatteriesWidget(
    batteryPct: Int,
    onOpenControlCenter: () -> Unit,
    onOpenThemeStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safePct = batteryPct.coerceIn(0, 100)
    val ringColor = when {
        safePct <= 20 -> IosRedColor
        safePct <= 35 -> IosOrangeColor
        else -> IosGreenColor
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IosGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(162.dp)
                .clickable { onOpenControlCenter() },
            cornerRadius = 28.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BatteryRingSlot(
                        progress = safePct / 100f,
                        ringColor = ringColor,
                        centerText = if (batteryPct >= 0) "$safePct%" else "--",
                        onClick = onOpenControlCenter
                    )
                    BatteryRingSlot(
                        progress = 1f,
                        ringColor = IosBlueColor,
                        centerText = "iOS",
                        onClick = onOpenThemeStudio
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BatteryRingSlot(
                        progress = 0.78f,
                        ringColor = Color.White.copy(alpha = 0.55f),
                        centerText = "CC",
                        onClick = onOpenControlCenter
                    )
                    BatteryRingSlot(
                        progress = 0.90f,
                        ringColor = Color(0xFFAF52DE),
                        centerText = "UI",
                        onClick = onOpenThemeStudio
                    )
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        IosIconLabel("Batteries")
    }
}

@Composable
private fun BatteryRingSlot(
    progress: Float,
    ringColor: Color,
    centerText: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(58.dp)
            .clip(CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val stroke = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round)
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
                sweepAngle = (progress.coerceIn(0f, 1f)) * 360f,
                useCenter = false,
                style = stroke
            )
        }
        Text(
            text = centerText,
            color = Color.White,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Ios17AppIconTile(
    app: LaunchableApp,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val displayName = remember(app.packageName, app.label) {
        IosIconPackMapper.resolveDisplayName(app)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Ios17SquircleIcon(app = app, sizeDp = 62)
        Spacer(Modifier.height(5.dp))
        IosIconLabel(displayName)
    }
}

@Composable
private fun Ios17SquircleIcon(
    app: LaunchableApp,
    sizeDp: Int
) {
    val squircle = RoundedCornerShape(16.dp)
    val mappedKind = remember(app.packageName, app.label) {
        IosIconPackMapper.matchKind(app.packageName, app.label)
    }

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(squircle)
            .background(Color.White.copy(alpha = 0.12f))
    ) {
        if (mappedKind != null) {
            IosVectorAppIcon(kind = mappedKind, modifier = Modifier.fillMaxSize())
        } else {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(scaleX = 1.18f, scaleY = 1.18f)
            )
        }

        // iOS 26 Liquid Glass Specular Rim Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 0.9.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.62f),
                            Color.White.copy(alpha = 0.10f),
                            Color.White.copy(alpha = 0.26f)
                        )
                    ),
                    shape = squircle
                )
        )
    }
}

@Composable
private fun IosIconLabel(text: String) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        style = TextStyle(
            shadow = Shadow(
                color = Color.Black.copy(alpha = 0.72f),
                offset = Offset(0f, 1.5f),
                blurRadius = 4f
            )
        )
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Ios17FloatingDock(
    dockApps: List<LaunchableApp>,
    onLaunch: (LaunchableApp) -> Unit,
    onLongClick: (LaunchableApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val dockShape = RoundedCornerShape(34.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(dockShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.25f),
                        Color.White.copy(alpha = 0.13f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.62f),
                        Color.White.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.32f)
                    )
                ),
                shape = dockShape
            )
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        dockApps.forEach { app ->
            Box(
                modifier = Modifier.combinedClickable(
                    onClick = { onLaunch(app) },
                    onLongClick = { onLongClick(app) }
                )
            ) {
                Ios17SquircleIcon(app = app, sizeDp = 62)
            }
        }
    }
}

@Composable
private fun Ios17SpotlightOverlay(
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
            .background(Color(0xEA050812))
            .navigationBarsPadding()
            .padding(top = 44.dp, start = 20.dp, end = 20.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IosGlassSurface(
                modifier = Modifier.weight(1f),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text("Search", color = Color.White.copy(alpha = 0.6f), fontSize = 15.sp)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                        cursorBrush = SolidColor(IosBlueColor),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            TextButton(onClick = onClose) {
                Text("Cancel", color = IosBlueColor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Text(
            text = if (query.isBlank()) "SIRI SUGGESTIONS" else "APPLICATIONS (${apps.size})",
            color = Color.White.copy(alpha = 0.62f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                Ios17AppIconTile(
                    app = app,
                    onClick = { onLaunch(app) },
                    onLongClick = { onLongClick(app) }
                )
            }
        }
    }
}
