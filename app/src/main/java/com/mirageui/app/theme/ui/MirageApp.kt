package com.mirageui.app.theme.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mirageui.app.BuildConfig
import com.mirageui.app.launcher.Ios17LiquidWallpaper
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
    val state by stateHolder.uiState.collectAsState()
    var showResetConfirm by remember { mutableStateOf(false) }

    MirageThemeProvider(tokens = state.activeTheme.tokens) {
        val tokens = MirageTheme.tokens

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = tokens.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Unified iPhone 17 Pro Max Liquid Glass Wallpaper behind Theme Studio
                Ios17LiquidWallpaper(themeId = state.activeTheme.id)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    GlassTopBar(
                        versionName = BuildConfig.VERSION_NAME.removeSuffix("-debug"),
                        subtitle = "iOS 26 Liquid Glass · Launcher"
                    )
                    Spacer(Modifier.height(14.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val restoreState = state.restoreState
                        if (restoreState is RestoreState.Fallback &&
                            restoreState.code != ThemeDiagnosticCode.RESTORE_FALLBACK_MISSING
                        ) {
                            ThemeLoadError(message = restoreState.reason)
                        }

                        when (state.activeTab) {
                            MirageTab.OVERVIEW -> HomeOverviewSection(
                                state = state,
                                onOpenStudio = { stateHolder.selectTab(MirageTab.STUDIO) }
                            )
                            MirageTab.STUDIO -> ThemeStudioSection(
                                state = state,
                                onSelectTheme = stateHolder::selectTheme,
                                onApplyTheme = stateHolder::applySelectedTheme,
                                onRetryApply = stateHolder::retryApply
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
                        text = "Reset to Liquid Glass?",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "This will switch the active theme from ${state.activeTheme.name} back to Liquid Glass and save it on this device."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showResetConfirm = false
                            stateHolder.resetToDefault()
                        }
                    ) {
                        Text("Reset Theme", color = tokens.accentPrimary, fontWeight = FontWeight.Bold)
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
            text = "IPHONE 17 PRO MAX HOME LAUNCHER",
            color = tokens.accentSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isDefault) {
                "MIRAGE Home Launcher is active as your default phone Home Screen."
            } else {
                "Set MIRAGE UI as your default Home app so your phone's Home Screen, Dynamic Island, iOS icons, dock, and Control Center stay active."
            },
            color = tokens.textSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
        Spacer(Modifier.height(12.dp))
        PrimaryGlassButton(
            label = if (isDefault) "Change Default Home App" else "Set as Phone Home Launcher",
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
    onOpenStudio: () -> Unit
) {
    val tokens = MirageTheme.tokens

    GlassSurfaceCard(accentBorder = tokens.accentSecondary.copy(alpha = 0.55f)) {
        Text(
            text = "FULL LIQUID GLASS ECOSYSTEM",
            color = tokens.accentSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Your device.\nYour atmosphere.",
            color = tokens.textPrimary,
            fontSize = 30.sp,
            lineHeight = 35.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Every MIRAGE surface—including MIRAGE Home Launcher—consumes one canonical semantic theme state, persisted locally with zero root access.",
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
            text = "ACTIVE SEMANTIC TOKENS",
            color = tokens.accentSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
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
            text = "Theme Studio",
            color = tokens.textPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Tap a preset to preview safely. Active theme changes across Theme Studio and MIRAGE Home Launcher when you press Apply.",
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
            text = "BUILD & ENGINE INFO",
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
            text = "Package: ${BuildConfig.APPLICATION_ID}",
            color = tokens.textSecondary,
            fontSize = 12.sp
        )
        Text(
            text = "Active Theme ID: ${state.activeTheme.id} (Schema v${state.activeTheme.schemaVersion})",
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
