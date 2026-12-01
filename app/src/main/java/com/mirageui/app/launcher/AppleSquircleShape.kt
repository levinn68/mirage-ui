package com.mirageui.app.launcher

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * True Apple continuous superellipse (squircle) shape used across iOS 26 icons, widgets,
 * folders, and floating dock surfaces.
 */
class AppleSquircleShape(
    private val cornerRadius: Dp? = null,
    private val cornerRatio: Float = 0.225f,
    private val exponent: Double = 4.6
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return Outline.Generic(Path())

        // For non-square cards (widgets/dock), blend rounded rect with continuous curve smoothness;
        // for square icons, use exact superellipse curve.
        val minDim = minOf(w, h)
        val radiusPx = cornerRadius?.let { with(density) { it.toPx() } }
            ?: (minDim * cornerRatio)

        val path = if (abs(w - h) < 2f) {
            buildSuperellipsePath(w, h, exponent)
        } else {
            buildContinuousRectPath(w, h, radiusPx.coerceAtMost(minDim / 2f))
        }
        return Outline.Generic(path)
    }

    private fun buildSuperellipsePath(w: Float, h: Float, n: Double): Path {
        val a = w / 2.0
        val b = h / 2.0
        val steps = 96
        val path = Path()
        for (i in 0..steps) {
            val t = (i.toDouble() / steps) * (2.0 * PI)
            val cosT = cos(t)
            val sinT = sin(t)
            val x = a + a * sign(cosT) * abs(cosT).pow(2.0 / n)
            val y = b + b * sign(sinT) * abs(sinT).pow(2.0 / n)
            if (i == 0) path.moveTo(x.toFloat(), y.toFloat())
            else path.lineTo(x.toFloat(), y.toFloat())
        }
        path.close()
        return path
    }

    private fun buildContinuousRectPath(w: Float, h: Float, r: Float): Path {
        // Apple continuous curvature extends ~1.28x further along straight edges than standard circular arcs.
        val c = (r * 1.28f).coerceAtMost(minOf(w, h) / 2f)
        val k = r * 0.42f
        return Path().apply {
            moveTo(c, 0f)
            lineTo(w - c, 0f)
            cubicTo(w - k, 0f, w, k, w, c)
            lineTo(w, h - c)
            cubicTo(w, h - k, w - k, h, w - c, h)
            lineTo(c, h)
            cubicTo(k, h, 0f, h - k, 0f, h - c)
            lineTo(0f, c)
            cubicTo(0f, k, k, 0f, c, 0f)
            close()
        }
    }
}
