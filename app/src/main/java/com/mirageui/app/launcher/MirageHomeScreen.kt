package com.mirageui.app.launcher

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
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
import com.mirageui.app.theme.ui.components.GlassSurfaceCard
import com.mirageui.app.theme.ui.components.StatusPill
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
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
    var searchQuery by remember { mutableStateOf("") }
    var drawerOpen by remember { mutableStateOf(false) }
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
        if (drawerOpen) {
            drawerOpen = false
            searchQuery = ""
        }
    }

    val homeApps = remember(allApps, pinnedPackages) {
        if (pinnedPackages.isNotEmpty()) {
            allApps.filter { it.packageName in pinnedPackages }.ifEmpty { allApps.take(8) }
        } else {
            allApps.filter { it.packageName != context.packageName }.take(8)
        }
    }

    val dockApps = remember(allApps) {
        allApps.filter { it.packageName != context.packageName }.take(4)
    }

    val filteredDrawerApps = remember(allApps, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) allApps else allApps.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
    }

    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(Date(nowMillis))
    }

    MirageThemeProvider(tokens = themeState.activeTheme.tokens) {
        val tokens = MirageTheme.tokens

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = tokens.background
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                tokens.accentPrimary.copy(alpha = 0.28f),
                                tokens.background,
                                tokens.accentSecondary.copy(alpha = 0.14f)
                            )
                        )
                    )
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Top bar: Theme badge + Quick Theme Studio + Settings
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = "MIRAGE HOME · ${themeState.activeTheme.name.uppercase()}",
                                containerColor = tokens.surfaceElevated,
                                contentColor = tokens.accentSecondary,
                                borderColor = tokens.accentPrimary.copy(alpha = 0.55f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill(
                                    text = "THEME STUDIO",
                                    containerColor = tokens.accentPrimary.copy(alpha = 0.22f),
                                    contentColor = tokens.textPrimary,
                                    borderColor = tokens.accentPrimary,
                                    modifier = Modifier.clickable {
                                        context.startActivity(
                                            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                )
                                StatusPill(
                                    text = "SETTINGS",
                                    containerColor = tokens.surface,
                                    contentColor = tokens.textSecondary,
                                    borderColor = tokens.borderSubtle,
                                    modifier = Modifier.clickable {
                                        LauncherSystemHelper.openDeviceSettings(context)
                                    }
                                )
                            }
                        }

                        // Liquid Glass Clock & Status Hero
                        GlassSurfaceCard(accentBorder = tokens.accentPrimary.copy(alpha = 0.55f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = timeText,
                                        color = tokens.textPrimary,
                                        fontSize = 52.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-1.5).sp
                                    )
                                    Text(
                                        text = dateText,
                                        color = tokens.textSecondary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                if (batteryPct >= 0) {
                                    StatusPill(
                                        text = "BAT $batteryPct%",
                                        containerColor = tokens.success.copy(alpha = 0.18f),
                                        contentColor = tokens.success,
                                        borderColor = tokens.success.copy(alpha = 0.55f)
                                    )
                                }
                            }
                        }

                        // Search Pill (tapping opens drawer with search)
                        GlassSurfaceCard(
                            modifier = Modifier.clickable { drawerOpen = true },
                            elevated = true
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Search ${allApps.size} installed apps...",
                                    color = tokens.textSecondary,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "ALL APPS",
                                    color = tokens.accentSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        // Pinned / Quick Launch Grid
                        Text(
                            text = if (pinnedPackages.isNotEmpty()) "PINNED APPS" else "QUICK LAUNCH (LONG-PRESS IN DRAWER TO PIN)",
                            color = tokens.accentSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        )

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(homeApps, key = { it.packageName }) { app ->
                                LauncherAppTile(
                                    app = app,
                                    onClick = { LauncherSystemHelper.launchApp(context, app) },
                                    onLongClick = { selectedAppMenu = app }
                                )
                            }
                        }
                    }

                    // Liquid Glass Bottom Dock
                    val dockShape = RoundedCornerShape(26.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(dockShape)
                            .background(tokens.opaqueFallbackSurface)
                            .background(tokens.surfaceElevated)
                            .border(1.dp, tokens.highlight.copy(alpha = 0.55f), dockShape)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dockApps.forEach { app ->
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .clickable { LauncherSystemHelper.launchApp(context, app) }
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = app.icon,
                                    contentDescription = app.label,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                        }

                        // App Drawer Trigger
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(tokens.accentPrimary.copy(alpha = 0.25f))
                                .border(1.dp, tokens.accentPrimary, CircleShape)
                                .clickable { drawerOpen = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "::: ",
                                color = tokens.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                // Full Liquid Glass App Drawer Overlay
                AnimatedVisibility(
                    visible = drawerOpen,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(tokens.scrim)
                            .background(tokens.background.copy(alpha = 0.92f))
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "All Apps (${filteredDrawerApps.size})",
                                color = tokens.textPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            StatusPill(
                                text = "CLOSE",
                                containerColor = tokens.surfaceElevated,
                                contentColor = tokens.textPrimary,
                                borderColor = tokens.borderSubtle,
                                modifier = Modifier.clickable {
                                    drawerOpen = false
                                    searchQuery = ""
                                }
                            )
                        }

                        // Search Input
                        val searchShape = RoundedCornerShape(18.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(searchShape)
                                .background(tokens.surfaceElevated)
                                .border(1.dp, tokens.accentPrimary.copy(alpha = 0.6f), searchShape)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Type app name...",
                                    color = tokens.textSecondary,
                                    fontSize = 14.sp
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = tokens.textPrimary,
                                    fontSize = 14.sp
                                ),
                                cursorBrush = SolidColor(tokens.accentSecondary),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(filteredDrawerApps, key = { it.packageName }) { app ->
                                LauncherAppTile(
                                    app = app,
                                    onClick = {
                                        LauncherSystemHelper.launchApp(context, app)
                                        drawerOpen = false
                                    },
                                    onLongClick = { selectedAppMenu = app }
                                )
                            }
                        }
                    }
                }
            }
        }

        selectedAppMenu?.let { app ->
            val isPinned = app.packageName in pinnedPackages
            AlertDialog(
                onDismissRequest = { selectedAppMenu = null },
                containerColor = tokens.opaqueFallbackSurface,
                titleContentColor = tokens.textPrimary,
                textContentColor = tokens.textSecondary,
                title = { Text(app.label, fontWeight = FontWeight.Bold) },
                text = { Text(app.packageName, fontSize = 12.sp) },
                confirmButton = {
                    TextButton(onClick = {
                        pinnedPackages = appsRepository.togglePinnedPackage(app.packageName)
                        selectedAppMenu = null
                    }) {
                        Text(
                            text = if (isPinned) "Unpin from Home" else "Pin to Home",
                            color = tokens.accentPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        LauncherSystemHelper.openAppInfo(context, app.packageName)
                        selectedAppMenu = null
                    }) {
                        Text("App Info", color = tokens.textSecondary)
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LauncherAppTile(
    app: LaunchableApp,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val tokens = MirageTheme.tokens
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(tokens.surface)
                .border(1.dp, tokens.borderSubtle, RoundedCornerShape(16.dp))
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = app.label,
            color = tokens.textPrimary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
