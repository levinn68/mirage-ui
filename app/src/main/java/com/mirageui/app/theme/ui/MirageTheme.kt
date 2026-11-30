package com.mirageui.app.theme.ui

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.mirageui.app.theme.catalog.BuiltInPresets
import com.mirageui.app.theme.model.ThemeTokens

@Immutable
data class MirageColorTokens(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val opaqueFallbackSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val borderSubtle: Color,
    val highlight: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val focus: Color,
    val scrim: Color
)

object ThemeTokenResolver {
    fun resolve(tokens: ThemeTokens): MirageColorTokens = MirageColorTokens(
        background = Color(tokens.background),
        surface = Color(tokens.surface),
        surfaceElevated = Color(tokens.surfaceElevated),
        opaqueFallbackSurface = Color(tokens.opaqueFallbackSurface),
        textPrimary = Color(tokens.textPrimary),
        textSecondary = Color(tokens.textSecondary),
        borderSubtle = Color(tokens.borderSubtle),
        highlight = Color(tokens.highlight),
        accentPrimary = Color(tokens.accentPrimary),
        accentSecondary = Color(tokens.accentSecondary),
        success = Color(tokens.success),
        warning = Color(tokens.warning),
        error = Color(tokens.error),
        focus = Color(tokens.focus),
        scrim = Color(tokens.scrim)
    )
}

val LocalMirageTokens = staticCompositionLocalOf {
    ThemeTokenResolver.resolve(BuiltInPresets.LiquidGlass.tokens)
}

object MirageTheme {
    val tokens: MirageColorTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalMirageTokens.current
}

@Composable
fun MirageThemeProvider(
    tokens: ThemeTokens,
    animate: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val reducedMotion = remember(context) {
        try {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        } catch (_: Exception) {
            false
        }
    }

    val target = remember(tokens) { ThemeTokenResolver.resolve(tokens) }
    val resolved = if (animate && !reducedMotion) {
        val spec = tween<Color>(durationMillis = 220)
        val background by animateColorAsState(target.background, spec, label = "bg")
        val surface by animateColorAsState(target.surface, spec, label = "surface")
        val surfaceElevated by animateColorAsState(target.surfaceElevated, spec, label = "surfaceElevated")
        val opaqueFallback by animateColorAsState(target.opaqueFallbackSurface, spec, label = "fallback")
        val textPrimary by animateColorAsState(target.textPrimary, spec, label = "textPrimary")
        val textSecondary by animateColorAsState(target.textSecondary, spec, label = "textSecondary")
        val borderSubtle by animateColorAsState(target.borderSubtle, spec, label = "border")
        val highlight by animateColorAsState(target.highlight, spec, label = "highlight")
        val accentPrimary by animateColorAsState(target.accentPrimary, spec, label = "accentPrimary")
        val accentSecondary by animateColorAsState(target.accentSecondary, spec, label = "accentSecondary")
        val success by animateColorAsState(target.success, spec, label = "success")
        val warning by animateColorAsState(target.warning, spec, label = "warning")
        val error by animateColorAsState(target.error, spec, label = "error")
        val focus by animateColorAsState(target.focus, spec, label = "focus")
        val scrim by animateColorAsState(target.scrim, spec, label = "scrim")
        MirageColorTokens(
            background = background,
            surface = surface,
            surfaceElevated = surfaceElevated,
            opaqueFallbackSurface = opaqueFallback,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            borderSubtle = borderSubtle,
            highlight = highlight,
            accentPrimary = accentPrimary,
            accentSecondary = accentSecondary,
            success = success,
            warning = warning,
            error = error,
            focus = focus,
            scrim = scrim
        )
    } else {
        target
    }

    val materialScheme = darkColorScheme(
        primary = resolved.accentPrimary,
        onPrimary = resolved.background,
        secondary = resolved.accentSecondary,
        onSecondary = resolved.background,
        background = resolved.background,
        onBackground = resolved.textPrimary,
        surface = resolved.opaqueFallbackSurface,
        onSurface = resolved.textPrimary,
        surfaceVariant = resolved.surfaceElevated,
        onSurfaceVariant = resolved.textSecondary,
        error = resolved.error,
        onError = resolved.background,
        outline = resolved.borderSubtle,
        scrim = resolved.scrim
    )

    CompositionLocalProvider(LocalMirageTokens provides resolved) {
        MaterialTheme(
            colorScheme = materialScheme,
            content = content
        )
    }
}
