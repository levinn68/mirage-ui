package com.mirageui.app.theme.ui

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mirageui.app.BuildConfig
import com.mirageui.app.core.MirageRustBridge
import com.mirageui.app.launcher.DynamicIslandConfig
import com.mirageui.app.launcher.Ios17LiquidWallpaper
import com.mirageui.app.launcher.IosIconStyle
import com.mirageui.app.launcher.IosWallpaperStyle
import com.mirageui.app.launcher.LauncherAppearanceConfig
import com.mirageui.app.launcher.LauncherAppearanceStore
import com.mirageui.app.launcher.LauncherSystemHelper
import com.mirageui.app.launcher.MirageHomeActivity
import com.mirageui.app.theme.catalog.BuiltInPresets
import com.mirageui.app.theme.diagnostics.ThemeDiagnosticCode
import com.mirageui.app.theme.ui.components.ActiveThemeSummary
import com.mirageui.app.theme.ui.components.ApplyStatusMessage
import com.mirageui.app.theme.ui.components.EmptyThemeCatalog
import com.mirageui.app.theme.ui.components.GlassBottomNavBar
import com.mirageui.app.theme.ui.components.GlassSurfaceCard
import com.mirageui.app.theme.ui.components.GlassTopBar
import com.mirageui.app.theme.ui.components.PrimaryGlassButton
import com.mirageui.app.theme.ui.components.ResetThemeRow
import com.mirageui.app.theme.ui.components.ThemeLoadError
import com.mirageui.app.theme.ui.components.ThemePresetCard
import com.mirageui.app.theme.ui.components.ThemePreviewSurface
import com.mirageui.app.theme.ui.components.ThemeTokenSwatches

@Composable
fun MirageApp(stateHolder: ThemeStateHolder) {
    val context = LocalContext.current
    val state by stateHolder.uiState.collectAsState()
    val appearanceStore = remember { LauncherAppearanceStore(context) }
    var appearance by remember { mutableStateOf(appearanceStore.load()) }
    var showResetConfirm by remember { mutableStateOf(false) }

    fun updateAppearance(next: LauncherAppearanceConfig) {
        appearance = next
        appearanceStore.save(next)
    }

    MirageThemeProvider(tokens = state.activeTheme.tokens) {
        val tokens = MirageTheme.tokens

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = tokens.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Ios17LiquidWallpaper(
                    themeId = state.activeTheme.id,
                    wallpaperStyle = appearance.wallpaperStyle
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    GlassTopBar(
                        versionName = BuildConfig.VERSION_NAME.removeSuffix("-debug"),
                        subtitle = "Rust Core · Universal Android"
                    )
                    Spacer(Modifier.height(14.dp))

                    AnimatedContent(
                        targetState = state.activeTab,
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.97f, animationSpec = tween(220)))
                                .togetherWith(fadeOut(tween(150)))
                        },
                        modifier = Modifier.weight(1f),
                        label = "mirageTabTransition"
                    ) { currentTab ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            val restoreState = state.restoreState
                            if (restoreState is RestoreState.Fallback &&
                                restoreState.code != ThemeDiagnosticCode.RESTORE_FALLBACK_MISSING
                            ) {
                                ThemeLoadError(message = restoreState.reason)
                            }

                            when (currentTab) {
                                MirageTab.OVERVIEW -> HomeOverviewSection(
                                    state = state,
                                    appearance = appearance,
                                    onOpenStudio = { stateHolder.selectTab(MirageTab.STUDIO) }
                                )
                                MirageTab.STUDIO -> ThemeStudioSection(
                                    state = state,
                                    onSelectTheme = stateHolder::selectTheme,
                                    onApplyTheme = stateHolder::applySelectedTheme,
                                    onRetryApply = stateHolder::retryApply
                                )
                                MirageTab.CUSTOMIZE -> CustomizeSection(
                                    appearance = appearance,
                                    onUpdate = ::updateAppearance
                                )
                                MirageTab.ISLAND -> DynamicIslandSection(
                                    config = appearance.dynamicIsland,
                                    onUpdate = { nextIsland ->
                                        updateAppearance(appearance.copy(dynamicIsland = nextIsland))
                                    }
                                )
                                MirageTab.SETTINGS -> ThemeSettingsSection(
                                    state = state,
                                    onRequestReset = {
                                        if (state.activeTheme.id != BuiltInPresets.DEFAULT_THEME_ID) {
                                            showResetConfirm = true
                                        } else {
                                            stateHolder.resetToDefault()
                                        }
                                    },
                                    onRetryApply = stateHolder::retryApply
                                )
                            }

                            Spacer(Modifier.height(6.dp))
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    GlassBottomNavBar(
                        activeTab = state.activeTab,
                        onSelectTab = stateHolder::selectTab
                    )
                }
            }
        }

        if (showResetConfirm) {
            AlertDialog(
                onDismissRequest = { showResetConfirm = false },
                containerColor = tokens.opaqueFallbackSurface,
                titleContentColor = tokens.textPrimary,
                textContentColor = tokens.textSecondary,
                title = {
                    Text(
                        text = "Reset to Obsidian Glass?",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "This will switch the active style from ${state.activeTheme.name} back to Obsidian Glass (Style #1) and save it on this device."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showResetConfirm = false
                            stateHolder.resetToDefault()
                        }
                    ) {
                        Text("Reset Style", color = tokens.accentPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetConfirm = false }) {
                        Text("Cancel", color = tokens.textSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun HomeLauncherActivationCard() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val tokens = MirageTheme.tokens
    var isDefault by remember { mutableStateOf(LauncherSystemHelper.isDefaultHomeLauncher(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isDefault = LauncherSystemHelper.isDefaultHomeLauncher(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    GlassSurfaceCard(accentBorder = tokens.accentSecondary.copy(alpha = 0.6f)) {
        Text(
            text = "UNIVERSAL HOME LAUNCHER",
            color = tokens.accentSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isDefault) {
                "MIRAGE Universal Launcher is active as your default Home Screen."
            } else {
                "Set MIRAGE UI as your default Home app to enjoy Obsidian Glass, Liquid Glass, and future Android styles without root."
            },
            color = tokens.textSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
        Spacer(Modifier.height(12.dp))
        PrimaryGlassButton(
            label = if (isDefault) "Change Default Home App" else "Set as Default Home Launcher",
            enabled = true,
            loading = false,
            onClick = { LauncherSystemHelper.openHomeLauncherPicker(context) }
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                context.startActivity(
                    Intent(context, MirageHomeActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.textPrimary)
        ) {
            Text("Open MIRAGE Home Screen Now", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeOverviewSection(
    state: ThemeUiState,
    appearance: LauncherAppearanceConfig,
    onOpenStudio: () -> Unit
) {
    val tokens = MirageTheme.tokens
    val rustProfile = remember {
        MirageRustBridge.deviceProfile(Build.VERSION.SDK_INT, Build.MANUFACTURER ?: "Android")
    }

    GlassSurfaceCard(accentBorder = tokens.accentSecondary.copy(alpha = 0.55f)) {
        Text(
            text = "ONE PLATFORM · MULTIPLE STYLES",
            color = tokens.accentSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "One MIRAGE.\nAll Android.",
            color = tokens.textPrimary,
            fontSize = 30.sp,
            lineHeight = 35.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Powered by Rust Core (${MirageRustBridge.engineVersion()}) + Kotlin Jetpack Compose. Obsidian Glass is ready as Style #1.",
            color = tokens.textSecondary,
            fontSize = 13.sp,
            lineHeight = 20.sp
        )
    }

    HomeLauncherActivationCard()

    ActiveThemeSummary(
        activeTheme = state.activeTheme,
        onOpenStudio = onOpenStudio
    )

    GlassSurfaceCard {
        Text(
            text = "RUST DEVICE COMPATIBILITY ENGINE",
            color = tokens.accentSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "${Build.MANUFACTURER.uppercase()} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            color = tokens.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Rust Profile: $rustProfile",
            color = tokens.textSecondary,
            fontSize = 12.sp
        )
        Text(
            text = "Dynamic Island: ${if (appearance.dynamicIsland.enabled) "ON" else "OFF"} · Wallpaper: ${appearance.wallpaperStyle.label}",
            color = tokens.textSecondary,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(12.dp))
        ThemeTokenSwatches()
    }
}

@Composable
private fun ThemeStudioSection(
    state: ThemeUiState,
    onSelectTheme: (String) -> Unit,
    onApplyTheme: () -> Unit,
    onRetryApply: () -> Unit
) {
    val tokens = MirageTheme.tokens

    ActiveThemeSummary(activeTheme = state.activeTheme)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Style Catalog",
            color = tokens.textPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Kumpulan tema siap pakai gratis. Obsidian Glass hadir sebagai Style #1 dengan aset ikon, wallpaper, Lock Screen, dan Control Center otentik.",
            color = tokens.textSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
    }

    if (state.themes.isEmpty()) {
        EmptyThemeCatalog()
    } else {
        val groupedThemes = remember(state.themes) { state.themes.groupBy { it.category } }
        groupedThemes.forEach { (categoryName, presets) ->
            Text(
                text = "CATEGORY · ${categoryName.uppercase()}",
                color = tokens.accentSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
            presets.forEach { preset ->
                ThemePresetCard(
                    theme = preset,
                    isActive = preset.id == state.activeTheme.id,
                    isSelected = preset.id == state.selectedThemeId,
                    isDefault = preset.id == BuiltInPresets.DEFAULT_THEME_ID,
                    onSelect = { onSelectTheme(preset.id) }
                )
            }
        }
    }

    val selected = state.selectedTheme
    if (selected != null) {
        ThemePreviewSurface(
            selectedTheme = selected,
            isAlreadyActive = state.isSelectedThemeActive
        )

        PrimaryGlassButton(
            label = if (state.isSelectedThemeActive) {
                "Already Active (${selected.name})"
            } else {
                "Apply ${selected.name}"
            },
            enabled = !state.isSelectedThemeActive && !state.isApplying,
            loading = state.isApplying,
            onClick = onApplyTheme
        )
    }

    ApplyStatusMessage(
        applyState = state.applyState,
        activeThemeName = state.activeTheme.name,
        onRetry = onRetryApply
    )
}

@Composable
private fun CustomizeSection(
    appearance: LauncherAppearanceConfig,
    onUpdate: (LauncherAppearanceConfig) -> Unit
) {
    val tokens = MirageTheme.tokens

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Customize",
            color = tokens.textPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Atur wallpaper, gaya ikon, dan ukuran ikon langsung dari MIRAGE UI.",
            color = tokens.textSecondary,
            fontSize = 13.sp
        )
    }

    GlassSurfaceCard {
        Text(
            text = "WALLPAPER PRESET",
            color = tokens.accentSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(10.dp))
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
                        .background(if (active) tokens.accentPrimary.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.10f))
                        .border(1.dp, if (active) tokens.accentPrimary else tokens.borderSubtle, RoundedCornerShape(16.dp))
                        .clickable { onUpdate(appearance.copy(wallpaperStyle = style)) }
                        .padding(horizontal = 13.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = style.label,
                        color = tokens.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }

    GlassSurfaceCard {
        Text(
            text = "ICON TREATMENT",
            color = tokens.accentSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IosIconStyle.entries.forEach { style ->
                val active = appearance.iconStyle == style
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) tokens.accentPrimary.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.10f))
                        .border(1.dp, if (active) tokens.accentPrimary else tokens.borderSubtle, RoundedCornerShape(14.dp))
                        .clickable { onUpdate(appearance.copy(iconStyle = style)) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = style.label,
                        color = tokens.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Large Icons (Hide Labels)", color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("Enlarge icons cleanly without text labels.", color = tokens.textSecondary, fontSize = 12.sp)
            }
            Switch(
                checked = appearance.largeIcons,
                onCheckedChange = { onUpdate(appearance.copy(largeIcons = it)) }
            )
        }
    }
}

@Composable
private fun DynamicIslandSection(
    config: DynamicIslandConfig,
    onUpdate: (DynamicIslandConfig) -> Unit
) {
    val context = LocalContext.current
    val tokens = MirageTheme.tokens
    val hasOverlayPerm = remember(config.enabled) { Settings.canDrawOverlays(context) }
    val rustOverlayState = remember(config.enabled, hasOverlayPerm) {
        MirageRustBridge.overlayStatus(config.enabled, hasOverlayPerm)
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Dynamic Island",
            color = tokens.textPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Independen dari Style & Launcher. Rust Overlay State: $rustOverlayState",
            color = tokens.textSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
    }

    GlassSurfaceCard(accentBorder = if (config.enabled) tokens.success.copy(alpha = 0.6f) else tokens.borderSubtle) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Enable Dynamic Island", color = tokens.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = if (config.enabled) "Active on MIRAGE Home Launcher" else "Off by default (PRD 5.4)",
                    color = tokens.textSecondary,
                    fontSize = 12.sp
                )
            }
            Switch(
                checked = config.enabled,
                onCheckedChange = { onUpdate(config.copy(enabled = it)) }
            )
        }
    }

    GlassSurfaceCard {
        Text(
            text = "ACTIVITY SOURCES",
            color = tokens.accentSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(10.dp))
        IslandToggleRow("Media Activity", "Show equalizer when audio is playing", config.mediaActivity) {
            onUpdate(config.copy(mediaActivity = it))
        }
        IslandToggleRow("Timer Activity", "Show live countdown pills", config.timerActivity) {
            onUpdate(config.copy(timerActivity = it))
        }
        IslandToggleRow("Call Activity", "Show active call status", config.callActivity) {
            onUpdate(config.copy(callActivity = it))
        }
        IslandToggleRow("Notification Activity", "Opt-in notification banners", config.notificationActivity) {
            onUpdate(config.copy(notificationActivity = it))
        }
        IslandToggleRow("Compact Mode", "Keep capsule minimal when idle", config.compactMode) {
            onUpdate(config.copy(compactMode = it))
        }
    }
}

@Composable
private fun IslandToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val tokens = MirageTheme.tokens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = tokens.textSecondary, fontSize = 11.5.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ThemeSettingsSection(
    state: ThemeUiState,
    onRequestReset: () -> Unit,
    onRetryApply: () -> Unit
) {
    val tokens = MirageTheme.tokens

    HomeLauncherActivationCard()

    ActiveThemeSummary(activeTheme = state.activeTheme)

    ResetThemeRow(
        isDefaultActive = state.activeTheme.id == BuiltInPresets.DEFAULT_THEME_ID,
        isApplying = state.isApplying,
        onRequestReset = onRequestReset
    )

    ApplyStatusMessage(
        applyState = state.applyState,
        activeThemeName = state.activeTheme.name,
        onRetry = onRetryApply
    )

    GlassSurfaceCard {
        Text(
            text = "BUILD & RUST CORE INFO",
            color = tokens.accentSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            color = tokens.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Rust Core: ${MirageRustBridge.engineVersion()} (JNI Loaded: ${MirageRustBridge.isNativeLoaded})",
            color = tokens.textSecondary,
            fontSize = 12.sp
        )
        Text(
            text = "Package: ${BuildConfig.APPLICATION_ID}",
            color = tokens.textSecondary,
            fontSize = 12.sp
        )
        Text(
            text = "Active Style ID: ${state.activeTheme.id} (Schema v${state.activeTheme.schemaVersion})",
            color = tokens.textSecondary,
            fontSize = 12.sp
        )
    }

    GlassSurfaceCard {
        Text(
            text = "THEME DIAGNOSTICS (NON-SENSITIVE)",
            color = tokens.accentSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(8.dp))
        val recentEvents = state.diagnostics.takeLast(6).reversed()
        if (recentEvents.isEmpty()) {
            Text(
                text = "No diagnostic events recorded yet.",
                color = tokens.textSecondary,
                fontSize = 12.sp
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                recentEvents.forEach { event ->
                    Text(
                        text = "• ${event.code.name}" +
                            (event.themeId?.let { " [$it]" } ?: ""),
                        color = tokens.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
