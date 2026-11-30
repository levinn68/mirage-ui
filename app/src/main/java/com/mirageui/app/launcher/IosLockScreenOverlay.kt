package com.mirageui.app.launcher

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mirageui.app.theme.model.ThemeDefinition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Interactive iPhone 17 Pro Max (iOS 26 Liquid Glass) Lock Screen with massive depth clock,
 * inline glass widgets, Liquid Glass notification stack, real Flashlight & Camera buttons,
 * and Swipe-Up-to-Unlock drag physics.
 */
@Composable
fun Ios17LockScreenOverlay(
    nowMillis: Long,
    telemetry: DeviceTelemetry,
    flashlightOn: Boolean,
    activeTheme: ThemeDefinition,
    wallpaperStyle: IosWallpaperStyle,
    onToggleFlashlight: () -> Unit,
    onOpenCamera: () -> Unit,
    onUnlock: () -> Unit
) {
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var notificationsVisible by remember { mutableStateOf(true) }
    val animatedOffsetY by animateFloatAsState(
        targetValue = dragOffsetY,
        animationSpec = spring(),
        label = "lockDragY"
    )

    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val fullDateText = remember(nowMillis) {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date(nowMillis))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = animatedOffsetY.coerceAtMost(0f)
                alpha = (1f + (animatedOffsetY / 900f)).coerceIn(0.35f, 1f)
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        dragOffsetY = (dragOffsetY + dragAmount).coerceAtMost(0f)
                    },
                    onDragEnd = {
                        if (dragOffsetY < -180f) {
                            onUnlock()
                        }
                        dragOffsetY = 0f
                    },
                    onDragCancel = { dragOffsetY = 0f }
                )
            }
    ) {
        Ios17LiquidWallpaper(
            themeId = activeTheme.id,
            wallpaperStyle = wallpaperStyle
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .displayCutoutPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Dynamic Island Lock Pill
            Box(
                modifier = Modifier
                    .width(126.dp)
                    .height(34.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(0.8.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Face ID",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(30.dp))

            // iOS 26 Date Header
            Text(
                text = fullDateText,
                color = Color.White.copy(alpha = 0.90f),
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )

            // Massive iPhone 17 Pro Max Liquid Glass Depth Clock
            Text(
                text = timeText,
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 94.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-3.5).sp,
                lineHeight = 96.sp
            )

            Spacer(Modifier.height(10.dp))

            // Inline Lock Screen Glass Widgets Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LockInlinePill("BAT ${if (telemetry.batteryPct >= 0) "${telemetry.batteryPct}%" else "--"}")
                LockInlinePill("RAM ${telemetry.ramUsedPct}%")
                LockInlinePill(activeTheme.name)
            }

            Spacer(Modifier.weight(1f))

            // Liquid Glass Notification Stack
            if (notificationsVisible) {
                IosGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { notificationsVisible = false },
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(15.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MIRAGE UI · iOS 26",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "now",
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 11.sp
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${activeTheme.name} Liquid Glass aktif di Home Screen. Tap untuk sembunyikan.",
                        color = Color.White,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
                Spacer(Modifier.height(22.dp))
            }

            // Bottom Lock Screen Quick Actions (Real Flashlight + Real Camera)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            if (flashlightOn) Color.White
                            else Color.White.copy(alpha = 0.22f)
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                        .clickable { onToggleFlashlight() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (flashlightOn) "ON" else "Flash",
                        color = if (flashlightOn) Color(0xFF111827) else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Swipe up to unlock",
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onUnlock() }
                )

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                        .clickable { onOpenCamera() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Cam",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // iOS Lock Screen Home Indicator
            Box(
                modifier = Modifier
                    .width(142.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.90f))
                    .clickable { onUnlock() }
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun LockInlinePill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.10f))
                )
            )
            .border(0.8.dp, Color.White.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
