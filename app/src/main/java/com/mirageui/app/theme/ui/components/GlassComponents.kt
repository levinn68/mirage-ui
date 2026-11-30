package com.mirageui.app.theme.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mirageui.app.theme.model.ThemeDefinition
import com.mirageui.app.theme.ui.ApplyState
import com.mirageui.app.theme.ui.MirageTab
import com.mirageui.app.theme.ui.MirageTheme
import com.mirageui.app.theme.ui.MirageThemeProvider
import com.mirageui.app.theme.ui.ThemeTokenResolver

/**
 * Full Liquid Glass Material Level 1/2 container consuming semantic theme tokens only.
 */
@Composable
fun GlassSurfaceCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    accentBorder: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = MirageTheme.tokens
    val shape = RoundedCornerShape(24.dp)
    val baseFill = if (elevated) tokens.surfaceElevated else tokens.surface
    val borderColor = accentBorder ?: tokens.borderSubtle

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(tokens.opaqueFallbackSurface)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        baseFill,
                        tokens.opaqueFallbackSurface.copy(alpha = 0.94f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        tokens.highlight.copy(alpha = 0.55f),
                        borderColor
                    )
                ),
                shape = shape
            )
            .padding(18.dp),
        content = content
    )
}

@Composable
fun GlassTopBar(
    versionName: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val tokens = MirageTheme.tokens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "MIRAGE UI version $versionName, $subtitle"
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(
                    Brush.linearGradient(listOf(tokens.accentPrimary, tokens.accentSecondary))
                )
                .border(1.dp, tokens.highlight, RoundedCornerShape(15.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "M",
                color = tokens.background,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "MIRAGE UI",
                color = tokens.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle.uppercase(),
                color = tokens.accentSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
        }
        StatusPill(
            text = versionName,
            containerColor = tokens.surfaceElevated,
            contentColor = tokens.textSecondary,
            borderColor = tokens.borderSubtle
        )
    }
}

@Composable
fun ActiveThemeSummary(
    activeTheme: ThemeDefinition,
    onOpenStudio: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = MirageTheme.tokens
    GlassSurfaceCard(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "Active theme ${activeTheme.name}, applied on this device"
        },
        accentBorder = tokens.accentPrimary.copy(alpha = 0.6f)
    ) {
        Text(
            text = "ACTIVE THEME",
            color = tokens.accentSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                tokens.accentPrimary,
                                tokens.accentSecondary,
                                tokens.background
                            )
                        )
                    )
                    .border(1.dp, tokens.highlight, RoundedCornerShape(15.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = activeTheme.name,
                    color = tokens.textPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Applied on this device",
                    color = tokens.textSecondary,
                    fontSize = 13.sp
                )
            }
            StatusPill(
                text = "ACTIVE",
                containerColor = tokens.success.copy(alpha = 0.18f),
                contentColor = tokens.success,
                borderColor = tokens.success.copy(alpha = 0.55f)
            )
        }
        if (onOpenStudio != null) {
            Spacer(Modifier.height(14.dp))
            PrimaryGlassButton(
                label = "Open Theme Studio",
                enabled = true,
                loading = false,
                onClick = onOpenStudio
            )
        }
    }
}

@Composable
fun ThemePresetCard(
    theme: ThemeDefinition,
    isActive: Boolean,
    isSelected: Boolean,
    isDefault: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = MirageTheme.tokens
    val previewTokens = ThemeTokenResolver.resolve(theme.tokens)
    val stateLabel = when {
        isActive && isSelected -> "Active and selected for preview"
        isActive -> "Active theme"
        isSelected -> "Selected for preview"
        else -> "Available preset"
    }

    GlassSurfaceCard(
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = "${theme.name}. ${theme.description}"
                stateDescription = stateLabel
            }
            .clickable(onClick = onSelect),
        elevated = isSelected,
        accentBorder = when {
            isSelected -> tokens.accentPrimary
            isActive -> tokens.success.copy(alpha = 0.7f)
            else -> tokens.borderSubtle
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                previewTokens.accentPrimary,
                                previewTokens.accentSecondary,
                                previewTokens.background
                            )
                        )
                    )
                    .border(1.dp, previewTokens.highlight, RoundedCornerShape(16.dp))
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = theme.name,
                        color = tokens.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (isDefault) {
                        StatusPill(
                            text = "DEFAULT",
                            containerColor = tokens.surfaceElevated,
                            contentColor = tokens.textSecondary,
                            borderColor = tokens.borderSubtle
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = theme.description,
                    color = tokens.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isActive) {
                        StatusPill(
                            text = "ACTIVE",
                            containerColor = tokens.success.copy(alpha = 0.18f),
                            contentColor = tokens.success,
                            borderColor = tokens.success.copy(alpha = 0.55f)
                        )
                    }
                    if (isSelected) {
                        StatusPill(
                            text = "SELECTED",
                            containerColor = tokens.accentPrimary.copy(alpha = 0.2f),
                            contentColor = tokens.accentPrimary,
                            borderColor = tokens.accentPrimary.copy(alpha = 0.65f)
                        )
                    }
                    if (!isActive && !isSelected) {
                        StatusPill(
                            text = theme.toneTag.uppercase(),
                            containerColor = tokens.surfaceElevated,
                            contentColor = tokens.textSecondary,
                            borderColor = tokens.borderSubtle
                        )
                    }
                }
            }
        }
    }
}

/**
 * Real-component preview rendered inside its own scoped [MirageThemeProvider]
 * so previewing never mutates the active app-wide theme (MTH-010, MTH-011, MTH-012).
 */
@Composable
fun ThemePreviewSurface(
    selectedTheme: ThemeDefinition,
    isAlreadyActive: Boolean,
    modifier: Modifier = Modifier
) {
    val outerTokens = MirageTheme.tokens
    GlassSurfaceCard(
        modifier = modifier,
        elevated = true,
        accentBorder = outerTokens.accentSecondary.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PREVIEW · ${selectedTheme.name.uppercase()}",
                color = outerTokens.accentSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            StatusPill(
                text = if (isAlreadyActive) "MATCHES ACTIVE" else "PREVIEW ONLY",
                containerColor = outerTokens.surface,
                contentColor = outerTokens.textSecondary,
                borderColor = outerTokens.borderSubtle
            )
        }
        Spacer(Modifier.height(12.dp))

        MirageThemeProvider(tokens = selectedTheme.tokens, animate = false) {
            val preview = MirageTheme.tokens
            val containerShape = RoundedCornerShape(20.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(containerShape)
                    .background(preview.background)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                preview.accentPrimary.copy(alpha = 0.22f),
                                preview.background,
                                preview.surface
                            )
                        )
                    )
                    .border(1.dp, preview.borderSubtle, containerShape)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "MIRAGE Surface",
                            color = preview.textPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Translucent depth · Semantic tokens",
                            color = preview.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                    StatusPill(
                        text = "READY",
                        containerColor = preview.success.copy(alpha = 0.2f),
                        contentColor = preview.success,
                        borderColor = preview.success.copy(alpha = 0.55f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(preview.accentPrimary)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Primary Action",
                            color = preview.background,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(preview.surfaceElevated)
                            .border(1.dp, preview.accentSecondary.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Secondary",
                            color = preview.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                ThemeTokenSwatches()
            }
        }
    }
}

@Composable
fun ThemeTokenSwatches(modifier: Modifier = Modifier) {
    val tokens = MirageTheme.tokens
    val swatches = listOf(
        "Accent" to tokens.accentPrimary,
        "Second" to tokens.accentSecondary,
        "Surface" to tokens.surfaceElevated,
        "Success" to tokens.success,
        "Warn" to tokens.warning,
        "Error" to tokens.error
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        swatches.forEach { (label, color) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(1.dp, tokens.highlight, CircleShape)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = label,
                    color = tokens.textSecondary,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
fun PrimaryGlassButton(
    label: String,
    enabled: Boolean,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = MirageTheme.tokens
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = tokens.accentPrimary,
            contentColor = tokens.background,
            disabledContainerColor = tokens.surfaceElevated,
            disabledContentColor = tokens.textSecondary
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = tokens.accentSecondary
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Applying Theme...",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        } else {
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ApplyStatusMessage(
    applyState: ApplyState,
    activeThemeName: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = MirageTheme.tokens
    val (statusTitle, statusBody, accentColor) = when (applyState) {
        is ApplyState.Idle -> Triple(
            "STATUS · READY",
            "Active theme on this device: $activeThemeName",
            tokens.accentSecondary
        )
        is ApplyState.Applying -> Triple(
            "STATUS · APPLYING",
            "Validating and saving theme configuration to device storage...",
            tokens.warning
        )
        is ApplyState.Success -> Triple(
            "STATUS · APPLIED",
            applyState.message,
            tokens.success
        )
        is ApplyState.Failure -> Triple(
            "STATUS · FAILED (${applyState.code.name})",
            applyState.message,
            tokens.error
        )
    }

    GlassSurfaceCard(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "$statusTitle. $statusBody"
        },
        accentBorder = accentColor.copy(alpha = 0.65f)
    ) {
        Text(
            text = statusTitle,
            color = accentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = statusBody,
            color = tokens.textPrimary,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
        if (applyState is ApplyState.Failure && applyState.canRetry) {
            Spacer(Modifier.height(10.dp))
            RetryAction(onRetry = onRetry)
        }
    }
}

@Composable
fun RetryAction(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = MirageTheme.tokens
    OutlinedButton(
        onClick = onRetry,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.error)
    ) {
        Text(
            text = "Retry Apply",
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ResetThemeRow(
    isDefaultActive: Boolean,
    isApplying: Boolean,
    onRequestReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = MirageTheme.tokens
    GlassSurfaceCard(modifier = modifier) {
        Text(
            text = "RESET THEME",
            color = tokens.accentSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Restore the compiled-in Liquid Glass default preset through the validated apply pipeline.",
            color = tokens.textSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onRequestReset,
            enabled = !isApplying,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = if (isDefaultActive) tokens.textSecondary else tokens.accentPrimary
            )
        ) {
            Text(
                text = if (isDefaultActive) "Default Liquid Glass Active" else "Reset to Liquid Glass",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EmptyThemeCatalog(modifier: Modifier = Modifier) {
    val tokens = MirageTheme.tokens
    GlassSurfaceCard(modifier = modifier, accentBorder = tokens.warning.copy(alpha = 0.6f)) {
        Text(
            text = "NO ADDITIONAL PRESETS",
            color = tokens.warning,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "The theme catalog is empty. MIRAGE UI is safely using the compiled-in Liquid Glass theme.",
            color = tokens.textSecondary,
            fontSize = 13.sp
        )
    }
}

@Composable
fun ThemeLoadError(
    message: String,
    modifier: Modifier = Modifier
) {
    val tokens = MirageTheme.tokens
    GlassSurfaceCard(modifier = modifier, accentBorder = tokens.warning.copy(alpha = 0.65f)) {
        Text(
            text = "FALLBACK ACTIVE",
            color = tokens.warning,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = message,
            color = tokens.textPrimary,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
fun GlassBottomNavBar(
    activeTab: MirageTab,
    onSelectTab: (MirageTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = MirageTheme.tokens
    val barShape = RoundedCornerShape(24.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(barShape)
            .background(tokens.opaqueFallbackSurface)
            .background(tokens.surfaceElevated)
            .border(1.dp, tokens.borderSubtle, barShape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        MirageTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val pillShape = RoundedCornerShape(18.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(pillShape)
                    .background(
                        if (selected) tokens.accentPrimary.copy(alpha = 0.22f) else Color.Transparent
                    )
                    .border(
                        width = if (selected) 1.dp else 0.dp,
                        color = if (selected) tokens.accentPrimary else Color.Transparent,
                        shape = pillShape
                    )
                    .semantics(mergeDescendants = true) {
                        role = Role.Tab
                        contentDescription = tab.label
                        stateDescription = if (selected) "Selected" else "Not selected"
                    }
                    .clickable { onSelectTab(tab) }
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab.label,
                    color = if (selected) tokens.textPrimary else tokens.textSecondary,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp
        )
    }
}
