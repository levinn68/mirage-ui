package com.mirageui.app.launcher

import android.content.Intent
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun MirageHomeScreen(
    stateHolder: ThemeStateHolder,
    appsRepository: InstalledAppsRepository,
    resumeSignal: StateFlow<Int>
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val themeState by stateHolder.uiState.collectAsState()
    val resumeTick by resumeSignal.collectAsState()

    val appearanceStore = remember { LauncherAppearanceStore(context) }
    var appearance by remember { mutableStateOf(appearanceStore.load()) }

    var allApps by remember { mutableStateOf<List<LaunchableApp>>(emptyList()) }
    var pinnedPackages by remember { mutableStateOf(appsRepository.getPinnedPackages()) }
    var hiddenPackages by remember { mutableStateOf(appsRepository.getHiddenPackages()) }
    var customDockPackages by remember { mutableStateOf(appsRepository.getDockPackages()) }
    var searchQuery by remember { mutableStateOf("") }
    var spotlightOpen by remember { mutableStateOf(false) }
    var controlCenterOpen by remember { mutableStateOf(false) }
    var lockScreenOpen by remember { mutableStateOf(false) }
    var customizeOpen by remember { mutableStateOf(false) }
    var jiggleMode by remember { mutableStateOf(false) }
    var islandExpanded by remember { mutableStateOf(false) }
    var expandedFolder by remember { mutableStateOf<AppLibraryCategory?>(null) }
    var liveBannerText by remember { mutableStateOf<String?>(null) }
    var flashlightOn by remember { mutableStateOf(false) }
    var selectedAppMenu by remember { mutableStateOf<LaunchableApp?>(null) }
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var telemetry by remember { mutableStateOf(LauncherSystemHelper.readTelemetry(context)) }

    val isObsidianGlass = themeState.activeTheme.id == "obsidian-glass"
    val showDynamicIsland = appearance.dynamicIsland.enabled || !isObsidianGlass

    fun updateAppearance(next: LauncherAppearanceConfig) {
        appearance = next
        appearanceStore.save(next)
        liveBannerText = "${next.iconStyle.label} · ${next.wallpaperStyle.label}"
    }

    LaunchedEffect(resumeTick) {
        allApps = appsRepository.loadLaunchableApps()
        telemetry = LauncherSystemHelper.readTelemetry(context)
        appearance = appearanceStore.load()
    }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            telemetry = LauncherSystemHelper.readTelemetry(context)
            delay(5_000L)
        }
    }

    LaunchedEffect(liveBannerText) {
        if (liveBannerText != null) {
            delay(2_200L)
            liveBannerText = null
        }
    }

    BackHandler(enabled = true) {
        when {
            lockScreenOpen -> lockScreenOpen = false
            customizeOpen -> customizeOpen = false
            expandedFolder != null -> expandedFolder = null
            spotlightOpen -> {
                spotlightOpen = false
                searchQuery = ""
            }
            controlCenterOpen -> controlCenterOpen = false
            islandExpanded -> islandExpanded = false
            jiggleMode -> jiggleMode = false
        }
    }

    val dockApps = remember(allApps, customDockPackages) {
        appsRepository.pickSmartDockApps(allApps, customDockPackages)
    }
    val orderedApps = remember(allApps, pinnedPackages, hiddenPackages, dockApps) {
        appsRepository.sortForIosHomePages(allApps, pinnedPackages, hiddenPackages, dockApps)
    }

    val page1Apps = remember(orderedApps) { orderedApps.take(12) }
    val page2Apps = remember(orderedApps) { orderedApps.drop(12).take(20) }
    val page3Apps = remember(orderedApps) { orderedApps.drop(32).take(20) }
    val totalPages = if (page3Apps.isNotEmpty()) 5 else 4
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { totalPages })

    val filteredApps = remember(allApps, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) allApps else allApps.filter { app ->
            val iosName = IosIconPackMapper.resolveDisplayName(app).lowercase()
            iosName.contains(q) || app.label.lowercase().contains(q) || app.packageName.lowercase().contains(q)
        }
    }

    val is24Hour = remember(context) { DateFormat.is24HourFormat(context) }
    val timeText = remember(nowMillis, is24Hour) {
        val pattern = if (is24Hour) "HH:mm" else "h:mm"
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(nowMillis))
    }
    val dateShortText = remember(nowMillis) {
        SimpleDateFormat("EEE, MMM dd", Locale.getDefault()).format(Date(nowMillis))
    }
    val isDaytime = remember(nowMillis) {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        cal.get(Calendar.HOUR_OF_DAY) in 6..17
    }

    MirageThemeProvider(tokens = themeState.activeTheme.tokens) {
        val tokens = MirageTheme.tokens

        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF030712)) {
            Box(modifier = Modifier.fillMaxSize()) {
                Ios17LiquidWallpaper(
                    themeId = themeState.activeTheme.id,
                    wallpaperStyle = appearance.wallpaperStyle
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IPhone17StatusBarWithIsland(
                        timeText = timeText,
                        telemetry = telemetry,
                        islandExpanded = islandExpanded,
                        liveBannerText = liveBannerText,
                        jiggleMode = jiggleMode,
                        activeTheme = themeState.activeTheme,
                        themes = themeState.themes,
                        showDynamicIsland = showDynamicIsland,
                        onToggleIsland = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            islandExpanded = !islandExpanded
                        },
                        onSelectThemeQuick = { id ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            stateHolder.applyThemeQuick(id)
                            val name = themeState.themes.firstOrNull { it.id == id }?.name ?: id
                            liveBannerText = name
                            islandExpanded = false
                        },
                        onOpenControlCenter = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            islandExpanded = false
                            controlCenterOpen = true
                        },
                        onOpenCustomize = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            islandExpanded = false
                            customizeOpen = true
                        },
                        onOpenLockScreen = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            islandExpanded = false
                            lockScreenOpen = true
                        },
                        onOpenThemeStudio = {
                            islandExpanded = false
                            context.startActivity(
                                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        },
                        onExitJiggle = { jiggleMode = false }
                    )

                    Spacer(Modifier.height(10.dp))

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { page ->
                        val isLastPage = page == totalPages - 1
                        when {
                            page == 0 -> {
                                IosTodayViewPage(
                                    nowMillis = nowMillis,
                                    telemetry = telemetry,
                                    activeTheme = themeState.activeTheme,
                                    appearance = appearance,
                                    onUpdateAppearance = ::updateAppearance,
                                    onOpenCustomize = { customizeOpen = true },
                                    onOpenLockScreen = { lockScreenOpen = true },
                                    onOpenThemeStudio = {
                                        context.startActivity(
                                            Intent(context, MainActivity::class.java)
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                )
                            }

                            page == 1 -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 20.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    if (isObsidianGlass) {
                                        // Authentic OX+G4 HyperOS Home Header: centered date + large clock + frosted search bar
                                        ObsidianGlassHomeHeader(
                                            dateText = dateShortText,
                                            timeText = timeText,
                                            onOpenClock = {
                                                LauncherSystemHelper.launchByKind(context, allApps, IosAppIconKind.CLOCK)
                                            },
                                            onOpenSearch = { spotlightOpen = true }
                                        )
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            IosWeatherClockWidget(
                                                timeText = timeText,
                                                dateShortText = dateShortText,
                                                isDaytime = isDaytime,
                                                themeName = themeState.activeTheme.name,
                                                hideLabel = appearance.largeIcons,
                                                onClick = {
                                                    LauncherSystemHelper.launchByKind(context, allApps, IosAppIconKind.CLOCK)
                                                },
                                                onLongClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    jiggleMode = true
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            IosFourRingTelemetryWidget(
                                                telemetry = telemetry,
                                                hideLabel = appearance.largeIcons,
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
                                    }

                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(4),
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(if (appearance.largeIcons) 14.dp else 12.dp)
                                    ) {
                                        items(page1Apps, key = { it.packageName }) { app ->
                                            Ios17AppIconTile(
                                                app = app,
                                                nowMillis = nowMillis,
                                                appearance = appearance,
                                                jiggle = jiggleMode,
                                                themeId = themeState.activeTheme.id,
                                                onRemoveFromHome = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    hiddenPackages = appsRepository.hideFromHome(app.packageName)
                                                },
                                                onClick = {
                                                    if (jiggleMode) {
                                                        selectedAppMenu = app
                                                    } else {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        LauncherSystemHelper.launchApp(context, app)
                                                    }
                                                },
                                                onLongClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    selectedAppMenu = app
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            !isLastPage -> {
                                val appsForPage = if (page == 2) page2Apps else page3Apps
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(4),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 20.dp),
                                    contentPadding = PaddingValues(top = 4.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(appsForPage, key = { it.packageName }) { app ->
                                        Ios17AppIconTile(
                                            app = app,
                                            nowMillis = nowMillis,
                                            appearance = appearance,
                                            jiggle = jiggleMode,
                                            themeId = themeState.activeTheme.id,
                                            onRemoveFromHome = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                hiddenPackages = appsRepository.hideFromHome(app.packageName)
                                            },
                                            onClick = {
                                                if (jiggleMode) selectedAppMenu = app
                                                else LauncherSystemHelper.launchApp(context, app)
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                selectedAppMenu = app
                                            }
                                        )
                                    }
                                }
                            }

                            else -> {
                                IosAppLibraryPage(
                                    allApps = allApps,
                                    searchQuery = searchQuery,
                                    onSearchChange = { searchQuery = it },
                                    appearance = appearance,
                                    nowMillis = nowMillis,
                                    onLaunchApp = { app -> LauncherSystemHelper.launchApp(context, app) },
                                    onLongClickApp = { app ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        selectedAppMenu = app
                                    },
                                    onOpenFolder = { folder -> expandedFolder = folder }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isObsidianGlass) Color(0x8814161A) else Color.White.copy(alpha = 0.20f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                                .clickable { spotlightOpen = true }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text("Search", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            repeat(totalPages) { idx ->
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
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isObsidianGlass) Color(0x8814161A) else Color.White.copy(alpha = 0.16f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.32f), CircleShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    jiggleMode = !jiggleMode
                                }
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                        ) {
                            Text(if (jiggleMode) "Done" else "Edit", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Ios17FloatingDock(
                        dockApps = dockApps,
                        nowMillis = nowMillis,
                        appearance = appearance,
                        themeId = themeState.activeTheme.id,
                        onLaunch = { app ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            LauncherSystemHelper.launchApp(context, app)
                        },
                        onLongClick = { app ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedAppMenu = app
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .width(138.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.88f))
                    )
                    Spacer(Modifier.height(4.dp))
                }

                if (islandExpanded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 215.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { islandExpanded = false }
                    )
                }

                expandedFolder?.let { folder ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xD9030712))
                            .clickable { expandedFolder = null }
                            .padding(horizontal = 24.dp, vertical = 88.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        IosGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = false) {},
                            cornerRadius = 34.dp,
                            contentPadding = PaddingValues(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(folder.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Close",
                                    color = IosBlueColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { expandedFolder = null }
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(4),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(360.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(folder.apps, key = { it.packageName }) { app ->
                                    Ios17AppIconTile(
                                        app = app,
                                        nowMillis = nowMillis,
                                        appearance = appearance,
                                        jiggle = false,
                                        themeId = themeState.activeTheme.id,
                                        onClick = {
                                            expandedFolder = null
                                            LauncherSystemHelper.launchApp(context, app)
                                        },
                                        onLongClick = { selectedAppMenu = app }
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = spotlightOpen,
                    enter = fadeIn() + scaleIn(initialScale = 0.96f),
                    exit = fadeOut() + scaleOut(targetScale = 0.96f)
                ) {
                    Ios17SpotlightOverlay(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        apps = filteredApps,
                        appearance = appearance,
                        nowMillis = nowMillis,
                        themeId = themeState.activeTheme.id,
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

                AnimatedVisibility(
                    visible = controlCenterOpen,
                    enter = fadeIn() + scaleIn(initialScale = 0.95f),
                    exit = fadeOut() + scaleOut(targetScale = 0.95f)
                ) {
                    IPhone17ControlCenterOverlay(
                        telemetry = telemetry,
                        flashlightOn = flashlightOn,
                        activeTheme = themeState.activeTheme,
                        themes = themeState.themes,
                        onToggleFlashlight = {
                            val next = !flashlightOn
                            if (LauncherSystemHelper.setFlashlight(context, next)) {
                                flashlightOn = next
                                liveBannerText = if (next) "Flashlight On" else "Flashlight Off"
                            }
                        },
                        onSelectTheme = { id ->
                            stateHolder.applyThemeQuick(id)
                            val name = themeState.themes.firstOrNull { it.id == id }?.name ?: id
                            liveBannerText = name
                        },
                        onOpenInternet = { LauncherSystemHelper.openInternetPanel(context) },
                        onOpenAirplane = { LauncherSystemHelper.openAirplaneSettings(context) },
                        onOpenBluetooth = { LauncherSystemHelper.openBluetoothSettings(context) },
                        onOpenDisplay = { LauncherSystemHelper.openDisplaySettings(context) },
                        onOpenSound = { LauncherSystemHelper.openSoundSettings(context) },
                        onOpenCustomize = {
                            controlCenterOpen = false
                            customizeOpen = true
                        },
                        onOpenLockScreen = {
                            controlCenterOpen = false
                            lockScreenOpen = true
                        },
                        onLaunchQuickTool = { kind ->
                            controlCenterOpen = false
                            LauncherSystemHelper.launchByKind(context, allApps, kind)
                        },
                        onOpenThemeStudio = {
                            controlCenterOpen = false
                            context.startActivity(
                                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        },
                        onClose = { controlCenterOpen = false }
                    )
                }

                AnimatedVisibility(
                    visible = customizeOpen,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
                ) {
                    IosCustomizeBottomSheet(
                        appearance = appearance,
                        onUpdate = ::updateAppearance,
                        onDone = { customizeOpen = false }
                    )
                }

                AnimatedVisibility(
                    visible = lockScreenOpen,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 3 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { -it })
                ) {
                    Ios17LockScreenOverlay(
                        nowMillis = nowMillis,
                        telemetry = telemetry,
                        flashlightOn = flashlightOn,
                        activeTheme = themeState.activeTheme,
                        wallpaperStyle = appearance.wallpaperStyle,
                        onToggleFlashlight = {
                            val next = !flashlightOn
                            if (LauncherSystemHelper.setFlashlight(context, next)) {
                                flashlightOn = next
                            }
                        },
                        onOpenCamera = {
                            lockScreenOpen = false
                            LauncherSystemHelper.launchByKind(context, allApps, IosAppIconKind.CAMERA)
                        },
                        onUnlock = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            lockScreenOpen = false
                        }
                    )
                }
            }
        }

        selectedAppMenu?.let { app ->
            val displayName = if (isObsidianGlass) app.label else IosIconPackMapper.resolveDisplayName(app)
            val isPinned = app.packageName in pinnedPackages
            val isHidden = app.packageName in hiddenPackages
            val isInDock = app.packageName in customDockPackages
            AlertDialog(
                onDismissRequest = { selectedAppMenu = null },
                containerColor = tokens.opaqueFallbackSurface,
                titleContentColor = Color.White,
                textContentColor = Color.White.copy(alpha = 0.72f),
                title = { Text(displayName, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(app.packageName, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        TextButton(onClick = {
                            pinnedPackages = appsRepository.togglePinnedPackage(app.packageName)
                            if (isHidden) hiddenPackages = appsRepository.unhideFromHome(app.packageName)
                            selectedAppMenu = null
                        }) {
                            Text(
                                text = if (isPinned) "Remove from Top of Home" else "Pin to Home Page 1",
                                color = IosBlueColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        TextButton(onClick = {
                            customDockPackages = appsRepository.toggleDockPackage(app.packageName)
                            selectedAppMenu = null
                        }) {
                            Text(
                                text = if (isInDock) "Remove from Dock" else "Add to Floating Dock",
                                color = tokens.accentSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        TextButton(onClick = {
                            hiddenPackages = if (isHidden) {
                                appsRepository.unhideFromHome(app.packageName)
                            } else {
                                appsRepository.hideFromHome(app.packageName)
                            }
                            selectedAppMenu = null
                        }) {
                            Text(
                                text = if (isHidden) "Restore to Home Screen" else "Remove from Home Screen",
                                color = Color(0xFFFF6B6B),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        TextButton(onClick = {
                            selectedAppMenu = null
                            jiggleMode = true
                            customizeOpen = true
                        }) {
                            Text(
                                text = "Edit Home & Customize Icons",
                                color = Color.White,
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
private fun ObsidianGlassHomeHeader(
    dateText: String,
    timeText: String,
    onOpenClock: () -> Unit,
    onOpenSearch: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.clickable { onOpenClock() },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = dateText,
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = timeText,
                color = Color.White,
                fontSize = 62.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-1.5).sp
            )
        }
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xD9E5E7EB))
                .border(0.8.dp, Color.White.copy(alpha = 0.70f), RoundedCornerShape(24.dp))
                .clickable { onOpenSearch() }
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Search apps...",
                color = Color(0xFF374151),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "G",
                color = Color(0xFF1F2937),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IosWeatherClockWidget(
    timeText: String,
    dateShortText: String,
    isDaytime: Boolean,
    themeName: String,
    hideLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IosGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(158.dp)
                .combinedClickable(onClick = onClick, onLongClick = onLongClick),
            cornerRadius = 28.dp,
            contentPadding = PaddingValues(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isDaytime) "Daylight" else "Night",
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
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = themeName,
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!hideLabel) {
            Spacer(Modifier.height(5.dp))
            IosIconLabel("Clock")
        }
    }
}

@Composable
private fun IosFourRingTelemetryWidget(
    telemetry: DeviceTelemetry,
    hideLabel: Boolean,
    onOpenControlCenter: () -> Unit,
    onOpenThemeStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeBat = telemetry.batteryPct.coerceIn(0, 100)
    val batColor = when {
        telemetry.isCharging -> IosGreenColor
        safeBat <= 20 -> IosRedColor
        safeBat <= 35 -> IosOrangeColor
        else -> IosGreenColor
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IosGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(158.dp),
            cornerRadius = 28.dp,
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
                    TelemetryRingSlot(
                        progress = safeBat / 100f,
                        ringColor = batColor,
                        topLabel = if (telemetry.isCharging) "CHG" else "BAT",
                        valueText = if (telemetry.batteryPct >= 0) "$safeBat%" else "--",
                        onClick = onOpenControlCenter
                    )
                    TelemetryRingSlot(
                        progress = telemetry.ramUsedPct / 100f,
                        ringColor = IosBlueColor,
                        topLabel = "RAM",
                        valueText = "${telemetry.ramUsedPct}%",
                        onClick = onOpenControlCenter
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TelemetryRingSlot(
                        progress = telemetry.storageUsedPct / 100f,
                        ringColor = Color(0xFF32ADE6),
                        topLabel = "SSD",
                        valueText = "${telemetry.storageUsedPct}%",
                        onClick = onOpenControlCenter
                    )
                    TelemetryRingSlot(
                        progress = 1f,
                        ringColor = Color(0xFFAF52DE),
                        topLabel = "UI",
                        valueText = "iOS",
                        onClick = onOpenThemeStudio
                    )
                }
            }
        }
        if (!hideLabel) {
            Spacer(Modifier.height(5.dp))
            IosIconLabel("Batteries")
        }
    }
}

@Composable
private fun TelemetryRingSlot(
    progress: Float,
    ringColor: Color,
    topLabel: String,
    valueText: String,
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
            val stroke = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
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
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = topLabel,
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = valueText,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Ios17AppIconTile(
    app: LaunchableApp,
    nowMillis: Long,
    appearance: LauncherAppearanceConfig,
    jiggle: Boolean,
    themeId: String = "",
    onRemoveFromHome: (() -> Unit)? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val isObsidianGlass = themeId == "obsidian-glass"
    val displayName = remember(app.packageName, app.label, isObsidianGlass) {
        if (isObsidianGlass) app.label else IosIconPackMapper.resolveDisplayName(app)
    }
    val jiggleAngle = if (jiggle) {
        val infinite = rememberInfiniteTransition(label = "jiggle")
        val angle by infinite.animateFloat(
            initialValue = -2.2f,
            targetValue = 2.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(140),
                repeatMode = RepeatMode.Reverse
            ),
            label = "jiggleRot"
        )
        angle
    } else 0f

    val iconSizeDp = if (appearance.largeIcons) 68 else 62

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { rotationZ = jiggleAngle }
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Ios17SquircleIcon(
                app = app,
                nowMillis = nowMillis,
                appearance = appearance,
                sizeDp = iconSizeDp,
                themeId = themeId
            )
            if (jiggle && onRemoveFromHome != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-5).dp, y = (-5).dp)
                        .size(21.dp)
                        .clip(CircleShape)
                        .background(Color(0xE6E5E7EB))
                        .border(0.6.dp, Color.White, CircleShape)
                        .clickable { onRemoveFromHome() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "-",
                        color = Color(0xFF111827),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 14.sp
                    )
                }
            }
        }
        if (!appearance.largeIcons) {
            Spacer(Modifier.height(5.dp))
            IosIconLabel(displayName)
        }
    }
}

@Composable
fun Ios17SquircleIcon(
    app: LaunchableApp,
    nowMillis: Long,
    appearance: LauncherAppearanceConfig,
    sizeDp: Int,
    themeId: String = ""
) {
    val context = LocalContext.current
    val tokens = MirageTheme.tokens
    val isObsidianGlass = themeId == "obsidian-glass"
    val squircle = AppleSquircleShape(cornerRatio = 0.225f)
    val packIcon = remember(themeId, app.packageName, app.label) {
        if (isObsidianGlass) ObsidianGlassAssetPack.loadIcon(context, app.packageName, app.label) else null
    }
    val mappedKind = remember(app.packageName, app.label, isObsidianGlass) {
        if (isObsidianGlass) null else IosIconPackMapper.matchKind(app.packageName, app.label)
    }

    val colorFilter = remember(appearance.iconStyle, tokens.accentPrimary) {
        when (appearance.iconStyle) {
            IosIconStyle.DEFAULT -> null
            IosIconStyle.DARK -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.72f, 0f, 0f, 0f, -18f,
                        0f, 0.72f, 0f, 0f, -18f,
                        0f, 0f, 0.78f, 0f, -12f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            IosIconStyle.CLEAR_GLASS -> ColorFilter.colorMatrix(
                ColorMatrix().apply { setToSaturation(0f) }
            )
            IosIconStyle.TINTED -> ColorFilter.tint(
                tokens.accentPrimary.copy(alpha = 0.45f),
                BlendMode.SrcAtop
            )
        }
    }

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(squircle)
            .background(
                when {
                    isObsidianGlass -> Color(0xB3101216)
                    appearance.iconStyle == IosIconStyle.CLEAR_GLASS -> Color.White.copy(alpha = 0.16f)
                    else -> Color(0xFF141824)
                }
            )
    ) {
        if (packIcon != null) {
            Image(
                bitmap = packIcon,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter,
                modifier = Modifier.fillMaxSize()
            )
        } else if (mappedKind != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = if (appearance.iconStyle == IosIconStyle.CLEAR_GLASS) 0.76f else 1f
                    }
            ) {
                IosVectorAppIcon(kind = mappedKind, nowMillis = nowMillis, modifier = Modifier.fillMaxSize())
            }
            if (appearance.iconStyle == IosIconStyle.DARK) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.28f)))
            } else if (appearance.iconStyle == IosIconStyle.CLEAR_GLASS) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.08f))
                            )
                        )
                )
            } else if (appearance.iconStyle == IosIconStyle.TINTED) {
                Box(Modifier.fillMaxSize().background(tokens.accentPrimary.copy(alpha = 0.34f)))
            }
        } else {
            val cropScale = if (isObsidianGlass) 0.84f else if (app.isAdaptive) 1.06f else 1.28f
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = cropScale,
                        scaleY = cropScale,
                        alpha = if (appearance.iconStyle == IosIconStyle.CLEAR_GLASS) 0.78f else 0.92f
                    )
            )
            if (isObsidianGlass) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.14f), Color.Black.copy(alpha = 0.28f))
                            )
                        )
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = if (isObsidianGlass || appearance.iconStyle == IosIconStyle.CLEAR_GLASS) 1.15.dp else 0.9.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = if (isObsidianGlass || appearance.iconStyle == IosIconStyle.CLEAR_GLASS) 0.78f else 0.62f),
                            Color.White.copy(alpha = 0.12f),
                            Color.White.copy(alpha = 0.34f)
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
                color = Color.Black.copy(alpha = 0.75f),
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
    nowMillis: Long,
    appearance: LauncherAppearanceConfig,
    themeId: String = "",
    onLaunch: (LaunchableApp) -> Unit,
    onLongClick: (LaunchableApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val isObsidianGlass = themeId == "obsidian-glass"
    val dockShape = AppleSquircleShape(cornerRadius = 34.dp)
    val iconSize = if (appearance.largeIcons) 66 else 62
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(94.dp)
            .clip(dockShape)
            .background(
                if (isObsidianGlass) {
                    Brush.linearGradient(listOf(Color(0xA614161A), Color(0x8C0B0C0E)))
                } else {
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.25f), Color.White.copy(alpha = 0.13f)))
                }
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
                Ios17SquircleIcon(
                    app = app,
                    nowMillis = nowMillis,
                    appearance = appearance,
                    sizeDp = iconSize,
                    themeId = themeId
                )
            }
        }
    }
}

@Composable
private fun Ios17SpotlightOverlay(
    query: String,
    onQueryChange: (String) -> Unit,
    apps: List<LaunchableApp>,
    appearance: LauncherAppearanceConfig,
    nowMillis: Long,
    themeId: String = "",
    onLaunch: (LaunchableApp) -> Unit,
    onLongClick: (LaunchableApp) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEA050812))
            .displayCutoutPadding()
            .navigationBarsPadding()
            .padding(top = 18.dp, start = 20.dp, end = 20.dp, bottom = 14.dp),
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
            text = if (query.isBlank()) "SUGGESTED APPS" else "APPLICATIONS (${apps.size})",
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
                    nowMillis = nowMillis,
                    appearance = appearance,
                    jiggle = false,
                    themeId = themeId,
                    onClick = { onLaunch(app) },
                    onLongClick = { onLongClick(app) }
                )
            }
        }
    }
}
