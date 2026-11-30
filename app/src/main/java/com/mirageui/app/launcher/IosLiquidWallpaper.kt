package com.mirageui.app.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import com.mirageui.app.theme.ui.MirageTheme

/**
 * Procedural iPhone 17 Pro Max (iOS 26 Liquid Glass) flowing titanium & glass mesh wallpaper.
 * Dynamically reflects the active MIRAGE Theme Engine preset with luminous depth and specular waves.
 */
@Composable
fun Ios17LiquidWallpaper(
    themeId: String,
    modifier: Modifier = Modifier
) {
    val tokens = MirageTheme.tokens

    val (topGlow, midRibbon, bottomGlow, specularTint) = when (themeId) {
        "obsidian-cyan" -> listOf(
            Color(0xFF0EA5E9),
            Color(0xFF2DD4BF),
            Color(0xFF0369A1),
            Color(0xFFE0F2FE)
        )
        "violet-pulse" -> listOf(
            Color(0xFFA855F7),
            Color(0xFFEC4899),
            Color(0xFF581C87),
            Color(0xFFFCE7F3)
        )
        else -> listOf(
            Color(0xFF0A84FF), // Apple iOS Sapphire
            Color(0xFF5E5CE6), // Apple Indigo
            Color(0xFF32ADE6), // iOS 26 Crystal Cyan
            Color(0xFFEFF6FF)  // Titanium Pearl Specular
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Deep obsidian titanium foundation
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF030712),
                    tokens.background,
                    Color(0xFF02040A)
                )
            )
        )

        // Upper luminous liquid orb (behind widgets)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    topGlow.copy(alpha = 0.62f),
                    midRibbon.copy(alpha = 0.28f),
                    Color.Transparent
                ),
                center = Offset(w * 0.22f, h * 0.16f),
                radius = w * 0.92f
            ),
            radius = w * 0.92f,
            center = Offset(w * 0.22f, h * 0.16f)
        )

        // Right-side iPhone 17 Pro flowing specular bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    midRibbon.copy(alpha = 0.56f),
                    topGlow.copy(alpha = 0.20f),
                    Color.Transparent
                ),
                center = Offset(w * 0.88f, h * 0.42f),
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = Offset(w * 0.88f, h * 0.42f)
        )

        // Lower ambient glow behind iOS Floating Dock
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    bottomGlow.copy(alpha = 0.52f),
                    topGlow.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                center = Offset(w * 0.46f, h * 0.88f),
                radius = w * 0.88f
            ),
            radius = w * 0.88f,
            center = Offset(w * 0.46f, h * 0.88f)
        )

        // Flowing translucent Liquid Glass ribbon curve #1
        val wave1 = Path().apply {
            moveTo(0f, h * 0.36f)
            cubicTo(w * 0.28f, h * 0.24f, w * 0.66f, h * 0.50f, w, h * 0.34f)
            lineTo(w, h * 0.62f)
            cubicTo(w * 0.62f, h * 0.72f, w * 0.28f, h * 0.48f, 0f, h * 0.58f)
            close()
        }
        drawPath(
            path = wave1,
            brush = Brush.linearGradient(
                colors = listOf(
                    specularTint.copy(alpha = 0.16f),
                    topGlow.copy(alpha = 0.24f),
                    midRibbon.copy(alpha = 0.14f)
                ),
                start = Offset(0f, h * 0.28f),
                end = Offset(w, h * 0.64f)
            ),
            style = Fill
        )

        // Flowing translucent Liquid Glass ribbon curve #2 (crisp glass fold)
        val wave2 = Path().apply {
            moveTo(0f, h * 0.68f)
            cubicTo(w * 0.34f, h * 0.54f, w * 0.72f, h * 0.80f, w, h * 0.66f)
            lineTo(w, h * 0.90f)
            cubicTo(w * 0.65f, h * 0.98f, w * 0.30f, h * 0.76f, 0f, h * 0.88f)
            close()
        }
        drawPath(
            path = wave2,
            brush = Brush.linearGradient(
                colors = listOf(
                    bottomGlow.copy(alpha = 0.26f),
                    specularTint.copy(alpha = 0.13f),
                    Color.Transparent
                ),
                start = Offset(0f, h * 0.60f),
                end = Offset(w, h * 0.94f)
            ),
            style = Fill
        )
    }
}
