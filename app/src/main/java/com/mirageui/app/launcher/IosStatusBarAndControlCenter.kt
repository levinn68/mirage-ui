package com.mirageui.app.launcher

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.view.KeyEvent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.displayCutoutPadding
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mirageui.app.theme.model.ThemeDefinition
import com.mirageui.app.theme.ui.MirageTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
    val shape = AppleSquircleShape(cornerRadius = cornerRadius)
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

@Composable
fun IPhone17StatusBarWithIsland(
    timeText: String,
    telemetry: DeviceTelemetry,
    islandExpanded: Boolean,
    liveBannerText: String?,
    jiggleMode: Boolean,
    activeTheme: ThemeDefinition,
    themes: List<ThemeDefinition>,
    showDynamicIsland: Boolean = true,
    onToggleIsland: () -> Unit,
    onSelectThemeQuick: (String) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onOpenThemeStudio: () -> Unit,
    onExitJiggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .displayCutoutPadding()
            .padding(top = 10.dp, start = 20.dp, end = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (jiggleMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.24f))
                        .border(0.9.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                        .clickable { onOpenCustomize() }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text("Customize", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(IosBlueColor)
                        .clickable { onExitJiggle() }
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    Text("Done", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else if (!islandExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .fillMaxHeight()
                        .pointerInput(Unit) {
                            var drag = 0f
                            detectVerticalDragGestures(
                                onDragStart = { drag = 0f },
                                onVerticalDrag = { _, dy ->
                                    drag += dy
                                    if (drag > 44f) {
                                        onOpenLockScreen()
                                        drag = 0f
                                    }
                                }
                            )
                        }
                        .clickable { onOpenLockScreen() },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = timeText,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp
                    )
                }

                if (showDynamicIsland) {
                    CompactDynamicIsland(
                        liveBannerText = liveBannerText,
                        isCharging = telemetry.isCharging,
                        isMusicPlaying = telemetry.isMusicPlaying,
                        onClick = onToggleIsland
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }

                Column(
                    modifier = Modifier
                        .width(82.dp)
                        .fillMaxHeight()
                        .pointerInput(Unit) {
                            var drag = 0f
                            detectVerticalDragGestures(
                                onDragStart = { drag = 0f },
                                onVerticalDrag = { _, dy ->
                                    drag += dy
                                    if (drag > 44f) {
                                        onOpenControlCenter()
                                        drag = 0f
                                    }
                                }
                            )
                        }
                        .clickable { onOpenControlCenter() },
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center
                ) {
                    IosStatusGlyphs(batteryPct = telemetry.batteryPct, isCharging = telemetry.isCharging)
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.42f))
                    )
                }
            }
        } else {
            ExpandedDynamicIsland(
                timeText = timeText,
                telemetry = telemetry,
                activeTheme = activeTheme,
                themes = themes,
                onCollapse = onToggleIsland,
                onSelectThemeQuick = onSelectThemeQuick,
                onOpenControlCenter = onOpenControlCenter,
                onOpenCustomize = onOpenCustomize,
                onOpenLockScreen = onOpenLockScreen,
                onOpenThemeStudio = onOpenThemeStudio
            )
        }
    }
}

@Composable
private fun CompactDynamicIsland(
    liveBannerText: String?,
    isCharging: Boolean,
    isMusicPlaying: Boolean,
    onClick: () -> Unit
) {
    val tokens = MirageTheme.tokens
    val hasBanner = !liveBannerText.isNullOrBlank()
    val targetWidth = when {
        hasBanner -> 208.dp
        isMusicPlaying -> 164.dp
        else -> 124.dp
    }
    val pillWidth by animateDpAsState(
        targetValue = targetWidth,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "compactIslandWidth"
    )

    Row(
        modifier = Modifier
            .width(pillWidth)
            .height(34.dp)
            .clip(CircleShape)
            .background(Color.Black)
            .border(
                width = 0.75.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.08f))
                ),
                shape = CircleShape
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(
                    if (isCharging) Brush.linearGradient(listOf(IosGreenColor, Color(0xFF6BF07A)))
                    else Brush.linearGradient(listOf(tokens.accentPrimary, tokens.accentSecondary))
                )
        )
        if (hasBanner) {
            Text(
                text = liveBannerText.orEmpty(),
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        } else if (isMusicPlaying) {
            DynamicIslandEqualizer()
        }
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(CircleShape)
                .background(Color(0xFF0A1428))
                .border(0.8.dp, Color(0xFF1E3A8A).copy(alpha = 0.75f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF60A5FA).copy(alpha = 0.70f))
            )
        }
    }
}

@Composable
private fun DynamicIslandEqualizer() {
    val transition = rememberInfiniteTransition(label = "islandEq")
    val bar1 by transition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse), label = "b1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 1f, targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(280), RepeatMode.Reverse), label = "b2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.4f, targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(390), RepeatMode.Reverse), label = "b3"
    )
    val bar4 by transition.animateFloat(
        initialValue = 0.85f, targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(310), RepeatMode.Reverse), label = "b4"
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(14.dp)
    ) {
        listOf(bar1, bar2, bar3, bar4).forEach { frac ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .fillMaxHeight(frac)
                    .clip(CircleShape)
                    .background(Color(0xFFFB7185))
            )
        }
    }
}

@Composable
private fun ExpandedDynamicIsland(
    timeText: String,
    telemetry: DeviceTelemetry,
    activeTheme: ThemeDefinition,
    themes: List<ThemeDefinition>,
    onCollapse: () -> Unit,
    onSelectThemeQuick: (String) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenLockScreen: () -> Unit,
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
                    Text("MIRAGE Dynamic Island", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${activeTheme.name} · ${if (telemetry.batteryPct >= 0) "${telemetry.batteryPct}%" else "Ready"}" +
                            if (telemetry.isCharging) " ⚡" else "",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 11.sp
                    )
                }
            }
            Text(timeText, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(10.dp))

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
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IslandPillAction("Control", IosBlueColor, onOpenControlCenter, Modifier.weight(1f))
            IslandPillAction("Customize", Color.White.copy(alpha = 0.18f), onOpenCustomize, Modifier.weight(1f))
            IslandPillAction("Lock", Color.White.copy(alpha = 0.18f), onOpenLockScreen, Modifier.weight(1f))
            IslandPillAction("Styles", Color.White.copy(alpha = 0.18f), onOpenThemeStudio, Modifier.weight(1f))
        }
    }
}

@Composable
private fun IslandPillAction(
    label: String,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun IosStatusGlyphs(batteryPct: Int, isCharging: Boolean) {
    val safePct = batteryPct.coerceIn(0, 100)
    val fillColor = when {
        isCharging -> IosGreenColor
        safePct <= 20 -> IosRedColor
        safePct <= 35 -> IosOrangeColor
        else -> Color.White
    }
    Canvas(modifier = Modifier.size(width = 74.dp, height = 16.dp)) {
        val h = size.height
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
        drawRoundRect(
            color = Color.White.copy(alpha = 0.55f),
            topLeft = Offset(batLeft + batW + 1.5.dp.toPx(), batTop + batH * 0.30f),
            size = Size(2.dp.toPx(), batH * 0.40f),
            cornerRadius = CornerRadius(1.dp.toPx())
        )
    }
}

private enum class CcGlyph {
    AIRPLANE, CELLULAR, WIFI, BLUETOOTH, FLASHLIGHT, CLOCK, CALCULATOR, CAMERA
}

/**
 * Style-aware Control Center:
 * - Obsidian Glass: Authentic OX+G4 HyperOS smoked-glass Control Center (2 wide connectivity pills,
 *   Media card + vertical Brightness/Volume pills, Hub bar, circular smoked-glass toggles).
 * - Liquid Glass: Authentic iOS 26 Control Center.
 */
@Composable
fun IPhone17ControlCenterOverlay(
    telemetry: DeviceTelemetry,
    flashlightOn: Boolean,
    activeTheme: ThemeDefinition,
    themes: List<ThemeDefinition>,
    onToggleFlashlight: () -> Unit,
    onSelectTheme: (String) -> Unit,
    onOpenInternet: () -> Unit,
    onOpenAirplane: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenDisplay: () -> Unit,
    onOpenSound: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onLaunchQuickTool: (IosAppIconKind) -> Unit,
    onOpenThemeStudio: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val tokens = MirageTheme.tokens
    val isObsidianGlass = activeTheme.id == "obsidian-glass"
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    val maxVol = remember { audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15 }
    var volumeFrac by remember {
        val current = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8
        mutableFloatStateOf((current.toFloat() / maxVol).coerceIn(0f, 1f))
    }
    var brightnessFrac by remember { mutableFloatStateOf(0.72f) }

    if (isObsidianGlass) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE80B0C0E))
                .displayCutoutPadding()
                .navigationBarsPadding()
                .padding(top = 16.dp, start = 20.dp, end = 20.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Obsidian Glass", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x6622252A))
                        .border(0.9.dp, Color.White.copy(alpha = 0.40f), CircleShape)
                        .clickable { onClose() }
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    Text("Close", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Row 1: Wide HyperOS Connectivity Pills (Wi-Fi frosted light + Mobile Data smoked dark)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(70.dp)
                        .clip(RoundedCornerShape(35.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xD9D4D8DF), Color(0xBF9CA3AF))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(35.dp))
                        .clickable { onOpenInternet() }
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text("Wi-Fi", color = Color(0xFF111318), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Connected", color = Color(0xFF374151), fontSize = 11.sp)
                    }
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(70.dp)
                        .clip(RoundedCornerShape(35.dp))
                        .background(Color(0x991C1F24))
                        .border(1.dp, Color.White.copy(alpha = 0.32f), RoundedCornerShape(35.dp))
                        .clickable { onOpenInternet() }
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text("Mobile data", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Network", color = Color(0xFF9CA3AF), fontSize = 11.sp)
                    }
                }
            }

            // Row 2: Media Card + 2 Vertical Sliders (Brightness & Volume)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color(0x991A1D22))
                        .border(1.dp, Color.White.copy(alpha = 0.34f), RoundedCornerShape(30.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (telemetry.isMusicPlaying) "Now playing" else "Not playing",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${Build.MODEL ?: "Android"} · ${if (telemetry.batteryPct >= 0) "${telemetry.batteryPct}%" else "--"}",
                            color = Color(0xFF9CA3AF),
                            fontSize = 11.sp
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MediaKeyButton("<<") { LauncherSystemHelper.sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS) }
                        MediaKeyButton(if (telemetry.isMusicPlaying) "||" else ">", primary = true) {
                            LauncherSystemHelper.sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                        }
                        MediaKeyButton(">>") { LauncherSystemHelper.sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT) }
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VerticalIosGlassSlider(
                        isBrightness = true,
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
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    VerticalIosGlassSlider(
                        isBrightness = false,
                        fraction = volumeFrac,
                        onFractionChange = { next ->
                            volumeFrac = next
                            val targetVol = (next * maxVol).toInt().coerceIn(0, maxVol)
                            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                        },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }

            // Row 3: Wide Hub Bar (matching OX+G4 Smart Hub pill)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(27.dp))
                    .background(Color(0x991C1F24))
                    .border(1.dp, Color.White.copy(alpha = 0.34f), RoundedCornerShape(27.dp))
                    .clickable { onOpenThemeStudio() }
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("MIRAGE Smart Hub", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("Styles ->", color = Color(0xFFBDFA00), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            // Row 4: 4x2 Circular Smoked-Glass Quick Toggles
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    VectorControlCircle(CcGlyph.BLUETOOTH, Color(0x991C1F24), Color.White, onOpenBluetooth)
                    VectorControlCircle(CcGlyph.AIRPLANE, Color(0x991C1F24), Color.White, onOpenAirplane)
                    VectorControlCircle(
                        CcGlyph.FLASHLIGHT,
                        if (flashlightOn) Color.White else Color(0x991C1F24),
                        if (flashlightOn) Color(0xFF111318) else Color.White,
                        onToggleFlashlight
                    )
                    VectorControlCircle(CcGlyph.CAMERA, Color(0x991C1F24), Color.White) {
                        onLaunchQuickTool(IosAppIconKind.CAMERA)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    VectorControlCircle(CcGlyph.CLOCK, Color(0x991C1F24), Color.White) {
                        onLaunchQuickTool(IosAppIconKind.CLOCK)
                    }
                    VectorControlCircle(CcGlyph.CALCULATOR, Color(0x991C1F24), Color.White) {
                        onLaunchQuickTool(IosAppIconKind.CALCULATOR)
                    }
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Color(0x991C1F24))
                            .border(0.8.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .clickable { onOpenLockScreen() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Lock", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Color(0x991C1F24))
                            .border(0.8.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .clickable { onOpenCustomize() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Edit", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEB040712))
            .displayCutoutPadding()
            .navigationBarsPadding()
            .padding(top = 14.dp, start = 20.dp, end = 20.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Control Center", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { onOpenLockScreen() }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text("Lock", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                        .clickable { onClose() }
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    Text("Done", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            IosGlassSurface(
                modifier = Modifier
                    .weight(1f)
                    .height(162.dp),
                cornerRadius = 30.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        VectorControlCircle(CcGlyph.AIRPLANE, Color.White.copy(alpha = 0.20f), Color.White, onOpenAirplane)
                        VectorControlCircle(CcGlyph.CELLULAR, IosGreenColor, Color.White, onOpenInternet)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        VectorControlCircle(CcGlyph.WIFI, IosBlueColor, Color.White, onOpenInternet)
                        VectorControlCircle(CcGlyph.BLUETOOTH, IosBlueColor, Color.White, onOpenBluetooth)
                    }
                }
            }

            IosGlassSurface(
                modifier = Modifier
                    .weight(1f)
                    .height(162.dp),
                cornerRadius = 30.dp,
                contentPadding = PaddingValues(15.dp)
            ) {
                Text(
                    text = if (telemetry.isMusicPlaying) "NOW PLAYING" else "MEDIA & ENGINE",
                    color = if (telemetry.isMusicPlaying) IosGreenColor else Color.White.copy(alpha = 0.62f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (telemetry.isMusicPlaying) "Audio Active" else activeTheme.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "${Build.MODEL ?: "Android"} · ${if (telemetry.batteryPct >= 0) "${telemetry.batteryPct}%" else "Ready"}",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp
                )
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MediaKeyButton("<<") {
                        LauncherSystemHelper.sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                    }
                    MediaKeyButton(if (telemetry.isMusicPlaying) "||" else ">", primary = true) {
                        LauncherSystemHelper.sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                    }
                    MediaKeyButton(">>") {
                        LauncherSystemHelper.sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp),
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
                        .clickable { onOpenCustomize() },
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Spacer(Modifier.weight(1f))
                    Text("Customize Icons", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Clear Glass · Dark · Size", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                }
                IosGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clickable { onOpenThemeStudio() },
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Spacer(Modifier.weight(1f))
                    Text("Style Catalog", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("RAM ${telemetry.ramUsedPct}% · Disk ${telemetry.storageUsedPct}%", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VerticalIosGlassSlider(
                    isBrightness = true,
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
                    isBrightness = false,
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            VectorControlCircle(
                glyph = CcGlyph.FLASHLIGHT,
                bgColor = if (flashlightOn) Color.White else Color.White.copy(alpha = 0.18f),
                iconColor = if (flashlightOn) Color(0xFF111827) else Color.White,
                onClick = onToggleFlashlight
            )
            VectorControlCircle(CcGlyph.CLOCK, Color.White.copy(alpha = 0.18f), Color.White) {
                onLaunchQuickTool(IosAppIconKind.CLOCK)
            }
            VectorControlCircle(CcGlyph.CALCULATOR, Color.White.copy(alpha = 0.18f), Color.White) {
                onLaunchQuickTool(IosAppIconKind.CALCULATOR)
            }
            VectorControlCircle(CcGlyph.CAMERA, Color.White.copy(alpha = 0.18f), Color.White) {
                onLaunchQuickTool(IosAppIconKind.CAMERA)
            }
        }

        IosGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("MIRAGE STYLE PRESET", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Display", color = IosBlueColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { onOpenDisplay() })
                    Text("Sound", color = IosBlueColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { onOpenSound() })
                }
            }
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
                            .defaultMinSize(minHeight = 44.dp)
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
                            .padding(horizontal = 6.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.name,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaKeyButton(
    symbol: String,
    primary: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(if (primary) 42.dp else 36.dp)
            .clip(CircleShape)
            .background(if (primary) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.12f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun VectorControlCircle(
    glyph: CcGlyph,
    bgColor: Color,
    iconColor: Color,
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
        Canvas(modifier = Modifier.size(26.dp)) {
            val w = size.width
            val h = size.height
            val c = Offset(w / 2f, h / 2f)
            when (glyph) {
                CcGlyph.AIRPLANE -> {
                    val p = Path().apply {
                        moveTo(w * 0.50f, h * 0.10f)
                        lineTo(w * 0.58f, h * 0.42f)
                        lineTo(w * 0.90f, h * 0.62f)
                        lineTo(w * 0.90f, h * 0.72f)
                        lineTo(w * 0.58f, h * 0.60f)
                        lineTo(w * 0.56f, h * 0.82f)
                        lineTo(w * 0.70f, h * 0.92f)
                        lineTo(w * 0.50f, h * 0.88f)
                        lineTo(w * 0.30f, h * 0.92f)
                        lineTo(w * 0.44f, h * 0.82f)
                        lineTo(w * 0.42f, h * 0.60f)
                        lineTo(w * 0.10f, h * 0.72f)
                        lineTo(w * 0.10f, h * 0.62f)
                        lineTo(w * 0.42f, h * 0.42f)
                        close()
                    }
                    drawPath(p, iconColor)
                }
                CcGlyph.CELLULAR -> {
                    drawLine(iconColor, Offset(w * 0.50f, h * 0.25f), Offset(w * 0.50f, h * 0.88f), 2.4.dp.toPx(), StrokeCap.Round)
                    drawCircle(iconColor, radius = 2.6.dp.toPx(), center = Offset(w * 0.50f, h * 0.24f))
                    drawArc(iconColor, -40f, 80f, false, Offset(w * 0.22f, h * 0.08f), Size(w * 0.56f, h * 0.42f), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                    drawArc(iconColor, 140f, 80f, false, Offset(w * 0.22f, h * 0.08f), Size(w * 0.56f, h * 0.42f), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                }
                CcGlyph.WIFI -> {
                    val wc = Offset(w * 0.50f, h * 0.78f)
                    drawCircle(iconColor, radius = 2.2.dp.toPx(), center = wc)
                    drawArc(iconColor, -135f, 90f, false, Offset(wc.x - w * 0.24f, wc.y - w * 0.24f), Size(w * 0.48f, w * 0.48f), style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round))
                    drawArc(iconColor, -135f, 90f, false, Offset(wc.x - w * 0.44f, wc.y - w * 0.44f), Size(w * 0.88f, w * 0.88f), style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round))
                }
                CcGlyph.BLUETOOTH -> {
                    val p = Path().apply {
                        moveTo(w * 0.34f, h * 0.30f)
                        lineTo(w * 0.70f, h * 0.66f)
                        lineTo(w * 0.50f, h * 0.86f)
                        lineTo(w * 0.50f, h * 0.14f)
                        lineTo(w * 0.70f, h * 0.34f)
                        lineTo(w * 0.34f, h * 0.70f)
                    }
                    drawPath(p, iconColor, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round))
                }
                CcGlyph.FLASHLIGHT -> {
                    drawRoundRect(iconColor, Offset(w * 0.36f, h * 0.38f), Size(w * 0.28f, h * 0.48f), CornerRadius(3.dp.toPx()))
                    drawRoundRect(iconColor, Offset(w * 0.28f, h * 0.18f), Size(w * 0.44f, h * 0.22f), CornerRadius(3.dp.toPx()))
                }
                CcGlyph.CLOCK -> {
                    drawCircle(iconColor, radius = w * 0.40f, center = c, style = Stroke(2.2.dp.toPx()))
                    drawLine(iconColor, c, Offset(c.x, c.y - h * 0.22f), 2.2.dp.toPx(), StrokeCap.Round)
                    drawLine(iconColor, c, Offset(c.x + w * 0.18f, c.y + h * 0.08f), 2.2.dp.toPx(), StrokeCap.Round)
                }
                CcGlyph.CALCULATOR -> {
                    drawRoundRect(iconColor, Offset(w * 0.20f, h * 0.12f), Size(w * 0.60f, h * 0.76f), CornerRadius(4.dp.toPx()), style = Stroke(2.dp.toPx()))
                    drawLine(iconColor, Offset(w * 0.30f, h * 0.34f), Offset(w * 0.70f, h * 0.34f), 2.dp.toPx())
                    drawCircle(iconColor, 2.dp.toPx(), Offset(w * 0.36f, h * 0.54f))
                    drawCircle(iconColor, 2.dp.toPx(), Offset(w * 0.64f, h * 0.54f))
                    drawCircle(iconColor, 2.dp.toPx(), Offset(w * 0.36f, h * 0.72f))
                    drawCircle(iconColor, 2.dp.toPx(), Offset(w * 0.64f, h * 0.72f))
                }
                CcGlyph.CAMERA -> {
                    drawRoundRect(iconColor, Offset(w * 0.14f, h * 0.30f), Size(w * 0.72f, h * 0.48f), CornerRadius(4.dp.toPx()), style = Stroke(2.2.dp.toPx()))
                    drawCircle(iconColor, w * 0.14f, Offset(w * 0.50f, h * 0.54f), style = Stroke(2.dp.toPx()))
                    drawLine(iconColor, Offset(w * 0.38f, h * 0.24f), Offset(w * 0.62f, h * 0.24f), 2.5.dp.toPx(), StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
private fun VerticalIosGlassSlider(
    isBrightness: Boolean,
    fraction: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = AppleSquircleShape(cornerRadius = 26.dp)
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
        Canvas(
            modifier = Modifier
                .padding(bottom = 14.dp)
                .size(22.dp)
        ) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val tint = Color(0xFF1F2937)
            if (isBrightness) {
                drawCircle(tint, radius = size.width * 0.20f, center = c)
                for (i in 0 until 8) {
                    val a = i * (2.0 * PI / 8.0)
                    val r1 = size.width * 0.30f
                    val r2 = size.width * 0.44f
                    drawLine(
                        tint,
                        Offset(c.x + (cos(a) * r1).toFloat(), c.y + (sin(a) * r1).toFloat()),
                        Offset(c.x + (cos(a) * r2).toFloat(), c.y + (sin(a) * r2).toFloat()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            } else {
                val p = Path().apply {
                    moveTo(size.width * 0.16f, size.height * 0.38f)
                    lineTo(size.width * 0.36f, size.height * 0.38f)
                    lineTo(size.width * 0.58f, size.height * 0.18f)
                    lineTo(size.width * 0.58f, size.height * 0.82f)
                    lineTo(size.width * 0.36f, size.height * 0.62f)
                    lineTo(size.width * 0.16f, size.height * 0.62f)
                    close()
                }
                drawPath(p, tint)
                drawArc(tint, -45f, 90f, false, Offset(size.width * 0.54f, size.height * 0.28f), Size(size.width * 0.32f, size.height * 0.44f), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            }
        }
    }
}
