package com.mirageui.app.launcher

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mirageui.app.theme.model.ThemeDefinition
import com.mirageui.app.theme.ui.MirageTheme

val IosBlueColor = Color(0xFF0A84FF)
val IosGreenColor = Color(0xFF34C759)
val IosOrangeColor = Color(0xFFFF9F0A)
val IosRedColor = Color(0xFFFF3B30)

@Composable
fun IosGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = MirageTheme.tokens
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        tokens.surface.copy(alpha = 0.44f),
                        Color.Black.copy(alpha = 0.26f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.62f),
                        Color.White.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.28f)
                    )
                ),
                shape = shape
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * Authentic iPhone 17 Pro Max top bar:
 * Left: SF-style time | Center: Integrated Dynamic Island | Right: Signal + Wi-Fi + Battery capsule.
 */
@Composable
fun IPhone17StatusBarWithIsland(
    timeText: String,
    batteryPct: Int,
    islandExpanded: Boolean,
    activeTheme: ThemeDefinition,
    themes: List<ThemeDefinition>,
    onToggleIsland: () -> Unit,
    onSelectThemeQuick: (String) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenThemeStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, start = 20.dp, end = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!islandExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: iPhone crisp bold time
                Text(
                    text = timeText,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                    modifier = Modifier.width(66.dp)
                )

                // Center: Matte-black Dynamic Island with sapphire camera lens dot
                CompactDynamicIsland(
                    activeTheme = activeTheme,
                    onClick = onToggleIsland
                )

                // Right: iOS Signal bars + Wi-Fi + Battery capsule (tap opens Control Center)
                Row(
                    modifier = Modifier
                        .width(78.dp)
                        .clickable { onOpenControlCenter() },
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IosStatusGlyphs(batteryPct = batteryPct)
                }
            }
        } else {
            ExpandedDynamicIsland(
                timeText = timeText,
                batteryPct = batteryPct,
                activeTheme = activeTheme,
                themes = themes,
                onCollapse = onToggleIsland,
                onSelectThemeQuick = onSelectThemeQuick,
                onOpenControlCenter = onOpenControlCenter,
                onOpenThemeStudio = onOpenThemeStudio
            )
        }
    }
}

@Composable
private fun CompactDynamicIsland(
    activeTheme: ThemeDefinition,
    onClick: () -> Unit
) {
    val tokens = MirageTheme.tokens
    Row(
        modifier = Modifier
            .width(122.dp)
            .height(34.dp)
            .clip(CircleShape)
            .background(Color.Black)
            .border(
                width = 0.7.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.06f))
                ),
                shape = CircleShape
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Subtle glowing theme indicator dot
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(tokens.accentPrimary, tokens.accentSecondary))
                )
        )
        // Front camera sapphire lens reflection dot
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(CircleShape)
                .background(Color(0xFF0A1428))
                .border(0.8.dp, Color(0xFF1E3A8A).copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF60A5FA).copy(alpha = 0.65f))
            )
        }
    }
}

@Composable
private fun ExpandedDynamicIsland(
    timeText: String,
    batteryPct: Int,
    activeTheme: ThemeDefinition,
    themes: List<ThemeDefinition>,
    onCollapse: () -> Unit,
    onSelectThemeQuick: (String) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenThemeStudio: () -> Unit
) {
    val tokens = MirageTheme.tokens
    val width by animateDpAsState(
        targetValue = 352.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "expandedIslandWidth"
    )
    Column(
        modifier = Modifier
            .width(width)
            .clip(RoundedCornerShape(34.dp))
            .background(Color.Black.copy(alpha = 0.96f))
            .border(
                width = 0.9.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.08f))
                ),
                shape = RoundedCornerShape(34.dp)
            )
            .clickable { onCollapse() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(tokens.accentPrimary, tokens.accentSecondary))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("M", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("iOS 26 Liquid Glass", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${activeTheme.name} · ${if (batteryPct >= 0) "$batteryPct%" else "Ready"}",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 11.sp
                    )
                }
            }
            Text(timeText, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            themes.forEach { preset ->
                val isActive = preset.id == activeTheme.id
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isActive) tokens.accentPrimary.copy(alpha = 0.38f)
                            else Color.White.copy(alpha = 0.11f)
                        )
                        .border(
                            1.dp,
                            if (isActive) tokens.accentPrimary else Color.White.copy(alpha = 0.16f),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectThemeQuick(preset.id) }
                        .padding(vertical = 7.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = preset.name.substringBefore(" "),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(IosBlueColor)
                    .clickable { onOpenControlCenter() }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Control Center", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .clickable { onOpenThemeStudio() }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Theme Studio", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun IosStatusGlyphs(batteryPct: Int) {
    val safePct = batteryPct.coerceIn(0, 100)
    val fillColor = when {
        safePct <= 20 -> IosRedColor
        safePct <= 35 -> IosOrangeColor
        else -> Color.White
    }
    Canvas(modifier = Modifier.size(width = 74.dp, height = 16.dp)) {
        val h = size.height
        // 4 iOS Cellular Signal Bars
        val barWidth = 3.dp.toPx()
        val barGap = 1.6.dp.toPx()
        val heights = listOf(0.38f, 0.56f, 0.76f, 0.96f)
        heights.forEachIndexed { i, frac ->
            val bh = h * frac
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(i * (barWidth + barGap), h - bh),
                size = Size(barWidth, bh),
                cornerRadius = CornerRadius(1.2.dp.toPx())
            )
        }

        // iOS Wi-Fi Arcs
        val wifiCenter = Offset(28.dp.toPx(), h * 0.86f)
        drawCircle(Color.White, radius = 1.6.dp.toPx(), center = wifiCenter)
        drawArc(
            color = Color.White,
            startAngle = -135f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(wifiCenter.x - 5.dp.toPx(), wifiCenter.y - 5.dp.toPx()),
            size = Size(10.dp.toPx(), 10.dp.toPx()),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = Color.White,
            startAngle = -135f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(wifiCenter.x - 8.5.dp.toPx(), wifiCenter.y - 8.5.dp.toPx()),
            size = Size(17.dp.toPx(), 17.dp.toPx()),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )

        // iOS Battery Capsule
        val batLeft = 42.dp.toPx()
        val batW = 27.dp.toPx()
        val batH = 13.dp.toPx()
        val batTop = (h - batH) / 2f
        drawRoundRect(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(batLeft, batTop),
            size = Size(batW, batH),
            cornerRadius = CornerRadius(4.dp.toPx()),
            style = Stroke(width = 1.2.dp.toPx())
        )
        val innerPad = 2.dp.toPx()
        val innerW = (batW - innerPad * 2f) * (safePct / 100f)
        drawRoundRect(
            color = fillColor,
            topLeft = Offset(batLeft + innerPad, batTop + innerPad),
            size = Size(innerW.coerceAtLeast(2f), batH - innerPad * 2f),
            cornerRadius = CornerRadius(2.2.dp.toPx())
        )
        // Battery cap nub
        drawRoundRect(
            color = Color.White.copy(alpha = 0.55f),
            topLeft = Offset(batLeft + batW + 1.5.dp.toPx(), batTop + batH * 0.30f),
            size = Size(2.dp.toPx(), batH * 0.40f),
            cornerRadius = CornerRadius(1.dp.toPx())
        )
    }
}

/**
 * Authentic iPhone 17 Pro Max (iOS 26 Liquid Glass) Control Center with interactive Brightness & Volume sliders.
 */
@Composable
fun IPhone17ControlCenterOverlay(
    batteryPct: Int,
    activeTheme: ThemeDefinition,
    themes: List<ThemeDefinition>,
    onSelectTheme: (String) -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenDisplay: () -> Unit,
    onOpenSound: () -> Unit,
    onOpenThemeStudio: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val tokens = MirageTheme.tokens
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    val maxVol = remember { audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15 }
    var volumeFrac by remember {
        val current = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8
        mutableFloatStateOf((current.toFloat() / maxVol).coerceIn(0f, 1f))
    }
    var brightnessFrac by remember { mutableFloatStateOf(0.72f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE8040712))
            .navigationBarsPadding()
            .padding(top = 44.dp, start = 20.dp, end = 20.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Control Center",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.20f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                    .clickable { onClose() }
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Text("Done", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // Row 1: 2x2 Connectivity Cluster + Atmosphere Now-Playing Card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            IosGlassSurface(
                modifier = Modifier
                    .weight(1f)
                    .height(166.dp),
                cornerRadius = 30.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CircularControlButton("Air", Color.White.copy(alpha = 0.20f), onOpenSettings)
                        CircularControlButton("5G", IosGreenColor, onOpenSettings)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CircularControlButton("Wi-Fi", IosBlueColor, onOpenWifi)
                        CircularControlButton("BT", IosBlueColor, onOpenBluetooth)
                    }
                }
            }

            IosGlassSurface(
                modifier = Modifier
                    .weight(1f)
                    .height(166.dp),
                cornerRadius = 30.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = "MIRAGE ENGINE",
                    color = Color.White.copy(alpha = 0.62f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = activeTheme.name,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${Build.MODEL ?: "Android"} · ${if (batteryPct >= 0) "$batteryPct%" else "Ready"}",
                    color = IosGreenColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(IosBlueColor)
                        .clickable { onOpenThemeStudio() }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Theme Studio", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Row 2: Quick Tiles + Authentic Vertical iOS Brightness & Volume Glass Sliders
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IosGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clickable { onOpenDisplay() },
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Spacer(Modifier.weight(1f))
                    Text("Display & Glass", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Brightness & Refresh", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                }
                IosGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clickable { onOpenSound() },
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Spacer(Modifier.weight(1f))
                    Text("Focus & Sound", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Ring & Haptics", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                }
            }

            // Vertical Brightness & Volume Sliders
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VerticalIosGlassSlider(
                    label = "SUN",
                    fraction = brightnessFrac,
                    onFractionChange = { next ->
                        brightnessFrac = next
                        val activity = context as? Activity
                        activity?.window?.let { win ->
                            val lp = win.attributes
                            lp.screenBrightness = next.coerceIn(0.08f, 1f)
                            win.attributes = lp
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                VerticalIosGlassSlider(
                    label = "VOL",
                    fraction = volumeFrac,
                    onFractionChange = { next ->
                        volumeFrac = next
                        val targetVol = (next * maxVol).toInt().coerceIn(0, maxVol)
                        audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }

        // Row 3: 1-Tap Liquid Glass Theme Switcher Module
        IosGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            Text(
                text = "LIQUID GLASS PRESET",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                themes.forEach { preset ->
                    val isActive = preset.id == activeTheme.id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isActive) tokens.accentPrimary.copy(alpha = 0.42f)
                                else Color.White.copy(alpha = 0.12f)
                            )
                            .border(
                                1.dp,
                                if (isActive) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.16f),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectTheme(preset.id) }
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.name,
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularControlButton(
    label: String,
    bgColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(62.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(0.8.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun VerticalIosGlassSlider(
    label: String,
    fraction: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.White.copy(alpha = 0.16f))
            .border(1.dp, Color.White.copy(alpha = 0.36f), shape)
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = -dragAmount / size.height.coerceAtLeast(1).toFloat()
                    onFractionChange((fraction + delta).coerceIn(0.05f, 1f))
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(fraction.coerceIn(0.08f, 1f))
                .background(Color.White.copy(alpha = 0.90f))
        )
        Text(
            text = label,
            color = Color(0xFF111827),
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(bottom = 14.dp)
        )
    }
}
