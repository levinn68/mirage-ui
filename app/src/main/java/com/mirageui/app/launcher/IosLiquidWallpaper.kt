package com.mirageui.app.launcher

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.mirageui.app.theme.ui.MirageTheme

/**
 * Animated procedural iPhone 17 Pro Max (iOS 26 Liquid Glass) flowing titanium & glass wallpaper.
 * Supports signature Apple-inspired palettes, automatic Theme Engine synchronization,
 * and selectable Obsidian Glass wallpaper rendering.
 */
@Composable
fun Ios17LiquidWallpaper(
    themeId: String,
    wallpaperStyle: IosWallpaperStyle = IosWallpaperStyle.THEME_SYNC,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tokens = MirageTheme.tokens
    val useObsidianAsset = wallpaperStyle == IosWallpaperStyle.OBSIDIAN_GLASS ||
        (themeId == "obsidian-glass" && wallpaperStyle == IosWallpaperStyle.THEME_SYNC)

    val obsidianWallpaper = remember(useObsidianAsset) {
        if (useObsidianAsset) ObsidianGlassAssetPack.loadWallpaper(context) else null
    }

    if (obsidianWallpaper != null) {
        Box(modifier = modifier.fillMaxSize()) {
            Image(
                bitmap = obsidianWallpaper,
                contentDescription = "Obsidian Glass Wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.22f))
            )
        }
        return
    }

    val transition = rememberInfiniteTransition(label = "liquidWallpaperBreath")
    val drift by transition.animateFloat(
        initialValue = -0.04f,
        targetValue = 0.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbDrift"
    )

    val effectiveStyle = if (wallpaperStyle == IosWallpaperStyle.THEME_SYNC) {
        when (themeId) {
            "obsidian-cyan" -> IosWallpaperStyle.GLACIAL_CYAN
            "violet-pulse" -> IosWallpaperStyle.COSMIC_VIOLET
            "obsidian-glass" -> IosWallpaperStyle.OBSIDIAN_CHROME
            else -> IosWallpaperStyle.SAPPHIRE_GLASS
        }
    } else {
        wallpaperStyle
    }

    val (baseDark, topGlow, midRibbon, bottomGlow, specularTint) = when (effectiveStyle) {
        IosWallpaperStyle.DESERT_TITANIUM -> listOf(
            Color(0xFF0E0906),
            Color(0xFFD99B66), // iPhone 17 Pro Desert Titanium Gold
            Color(0xFF8C5A3C), // Warm Bronze
            Color(0xFFE7C59B), // Champagne Glow
            Color(0xFFFFF5E8)
        )
        IosWallpaperStyle.GLACIAL_CYAN -> listOf(
            Color(0xFF030B12),
            Color(0xFF0EA5E9),
            Color(0xFF2DD4BF),
            Color(0xFF0369A1),
            Color(0xFFE0F2FE)
        )
        IosWallpaperStyle.COSMIC_VIOLET -> listOf(
            Color(0xFF0B0516),
            Color(0xFFA855F7),
            Color(0xFFEC4899),
            Color(0xFF581C87),
            Color(0xFFFCE7F3)
        )
        IosWallpaperStyle.EMERALD_AURORA -> listOf(
            Color(0xFF03100C),
            Color(0xFF10B981),
            Color(0xFF06B6D4),
            Color(0xFF047857),
            Color(0xFFD1FAE5)
        )
        IosWallpaperStyle.OBSIDIAN_GLASS,
        IosWallpaperStyle.OBSIDIAN_CHROME -> listOf(
            Color(0xFF050608),
            Color(0xFF94A3B8),
            Color(0xFF475569),
            Color(0xFFCBD5E1),
            Color(0xFFFFFFFF)
        )
        else -> listOf(
            Color(0xFF030712),
            Color(0xFF0A84FF), // Apple iOS Sapphire
            Color(0xFF5E5CE6), // Apple Indigo
            Color(0xFF32ADE6), // iOS 26 Crystal Cyan
            Color(0xFFEFF6FF)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(baseDark, tokens.background, Color(0xFF02040A))
            )
        )

        // Upper breathing titanium orb
        val orb1Center = Offset(w * (0.22f + drift), h * (0.16f - drift * 0.5f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    topGlow.copy(alpha = 0.66f),
                    midRibbon.copy(alpha = 0.30f),
                    Color.Transparent
                ),
                center = orb1Center,
                radius = w * 0.94f
            ),
            radius = w * 0.94f,
            center = orb1Center
        )

        // Right-side specular glass bloom
        val orb2Center = Offset(w * (0.86f - drift), h * (0.44f + drift * 0.7f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    midRibbon.copy(alpha = 0.58f),
                    topGlow.copy(alpha = 0.22f),
                    Color.Transparent
                ),
                center = orb2Center,
                radius = w * 0.88f
            ),
            radius = w * 0.88f,
            center = orb2Center
        )

        // Lower dock ambient glow
        val orb3Center = Offset(w * (0.48f + drift * 0.6f), h * 0.88f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    bottomGlow.copy(alpha = 0.54f),
                    topGlow.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                center = orb3Center,
                radius = w * 0.90f
            ),
            radius = w * 0.90f,
            center = orb3Center
        )

        // Sweeping Liquid Glass ribbon #1
        val wave1 = Path().apply {
            moveTo(0f, h * (0.35f + drift * 0.5f))
            cubicTo(w * 0.28f, h * 0.22f, w * 0.66f, h * 0.50f, w, h * (0.33f - drift * 0.5f))
            lineTo(w, h * 0.62f)
            cubicTo(w * 0.62f, h * 0.72f, w * 0.28f, h * 0.48f, 0f, h * 0.58f)
            close()
        }
        drawPath(
            path = wave1,
            brush = Brush.linearGradient(
                colors = listOf(
                    specularTint.copy(alpha = 0.18f),
                    topGlow.copy(alpha = 0.26f),
                    midRibbon.copy(alpha = 0.16f)
                ),
                start = Offset(0f, h * 0.28f),
                end = Offset(w, h * 0.64f)
            ),
            style = Fill
        )

        // Sweeping Liquid Glass ribbon #2
        val wave2 = Path().apply {
            moveTo(0f, h * (0.68f - drift * 0.4f))
            cubicTo(w * 0.34f, h * 0.54f, w * 0.72f, h * 0.80f, w, h * (0.65f + drift * 0.4f))
            lineTo(w, h * 0.90f)
            cubicTo(w * 0.65f, h * 0.98f, w * 0.30f, h * 0.76f, 0f, h * 0.88f)
            close()
        }
        drawPath(
            path = wave2,
            brush = Brush.linearGradient(
                colors = listOf(
                    bottomGlow.copy(alpha = 0.28f),
                    specularTint.copy(alpha = 0.15f),
                    Color.Transparent
                ),
                start = Offset(0f, h * 0.60f),
                end = Offset(w, h * 0.94f)
            ),
            style = Fill
        )
    }
}
