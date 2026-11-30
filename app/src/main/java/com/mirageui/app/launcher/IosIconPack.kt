package com.mirageui.app.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class IosAppIconKind(val iosDisplayName: String) {
    PHONE("Phone"),
    MESSAGES("Messages"),
    SAFARI("Safari"),
    CAMERA("Camera"),
    PHOTOS("Photos"),
    SETTINGS("Settings"),
    CLOCK("Clock"),
    CALENDAR("Calendar"),
    CALCULATOR("Calculator"),
    NOTES("Notes"),
    APP_STORE("App Store"),
    FILES("Files"),
    MAIL("Mail"),
    MAPS("Maps"),
    CONTACTS("Contacts"),
    MIRAGE("MIRAGE")
}

object IosIconPackMapper {

    fun matchKind(packageName: String, label: String): IosAppIconKind? {
        val pkg = packageName.lowercase()
        val lbl = label.lowercase().trim()

        return when {
            pkg.startsWith("com.mirageui.app") -> IosAppIconKind.MIRAGE
            pkg == "com.android.vending" -> IosAppIconKind.APP_STORE
            pkg == "com.android.settings" -> IosAppIconKind.SETTINGS
            pkg == "com.google.android.dialer" || pkg == "com.android.dialer" || pkg == "com.android.phone" || pkg == "com.asus.contacts" && (lbl == "phone" || lbl == "telepon") -> IosAppIconKind.PHONE
            pkg == "com.google.android.apps.messaging" || pkg == "com.android.mms" || pkg == "com.asus.message" -> IosAppIconKind.MESSAGES
            pkg == "com.android.chrome" -> IosAppIconKind.SAFARI
            pkg == "com.asus.camera" || pkg == "com.android.camera" || pkg == "com.android.camera2" || pkg == "com.google.android.GoogleCamera".lowercase() -> IosAppIconKind.CAMERA
            pkg == "com.google.android.apps.photos" || pkg == "com.asus.gallery" || pkg == "com.android.gallery3d" -> IosAppIconKind.PHOTOS
            pkg == "com.google.android.deskclock" || pkg == "com.android.deskclock" || pkg == "com.asus.deskclock" -> IosAppIconKind.CLOCK
            pkg == "com.google.android.calendar" || pkg == "com.android.calendar" || pkg == "com.asus.calendar" -> IosAppIconKind.CALENDAR
            pkg == "com.google.android.calculator" || pkg == "com.android.calculator2" || pkg == "com.asus.calculator" -> IosAppIconKind.CALCULATOR
            pkg == "com.google.android.keep" || pkg == "com.asus.supernote" -> IosAppIconKind.NOTES
            pkg == "com.google.android.documentsui" || pkg == "com.android.documentsui" || pkg == "com.google.android.apps.nbu.files" || pkg == "com.asus.filemanager" -> IosAppIconKind.FILES
            pkg == "com.google.android.gm" -> IosAppIconKind.MAIL
            pkg == "com.google.android.apps.maps" -> IosAppIconKind.MAPS
            pkg == "com.google.android.contacts" || pkg == "com.android.contacts" || (pkg == "com.asus.contacts" && lbl != "phone" && lbl != "telepon") -> IosAppIconKind.CONTACTS
            else -> null
        }
    }

    fun resolveDisplayName(app: LaunchableApp): String {
        return matchKind(app.packageName, app.label)?.iosDisplayName ?: app.label
    }
}

@Composable
fun IosVectorAppIcon(
    kind: IosAppIconKind,
    nowMillis: Long,
    modifier: Modifier = Modifier
) {
    when (kind) {
        IosAppIconKind.PHONE -> PhoneIcon(modifier)
        IosAppIconKind.MESSAGES -> MessagesIcon(modifier)
        IosAppIconKind.SAFARI -> SafariIcon(modifier)
        IosAppIconKind.CAMERA -> CameraIcon(modifier)
        IosAppIconKind.PHOTOS -> PhotosIcon(modifier)
        IosAppIconKind.SETTINGS -> SettingsIcon(modifier)
        IosAppIconKind.CLOCK -> ClockIcon(nowMillis, modifier)
        IosAppIconKind.CALENDAR -> CalendarIcon(nowMillis, modifier)
        IosAppIconKind.CALCULATOR -> CalculatorIcon(modifier)
        IosAppIconKind.NOTES -> NotesIcon(modifier)
        IosAppIconKind.APP_STORE -> AppStoreIcon(modifier)
        IosAppIconKind.FILES -> FilesIcon(modifier)
        IosAppIconKind.MAIL -> MailIcon(modifier)
        IosAppIconKind.MAPS -> MapsIcon(modifier)
        IosAppIconKind.CONTACTS -> ContactsIcon(modifier)
        IosAppIconKind.MIRAGE -> MiragePrismIcon(modifier)
    }
}

@Composable
private fun PhoneIcon(modifier: Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF6BF07A), Color(0xFF1EC944))))
    ) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.30f, h * 0.24f)
            cubicTo(w * 0.24f, h * 0.34f, w * 0.28f, h * 0.56f, w * 0.44f, h * 0.70f)
            cubicTo(w * 0.56f, h * 0.80f, w * 0.70f, h * 0.80f, w * 0.78f, h * 0.72f)
            lineTo(w * 0.70f, h * 0.58f)
            lineTo(w * 0.60f, h * 0.62f)
            cubicTo(w * 0.52f, h * 0.58f, w * 0.44f, h * 0.50f, w * 0.41f, h * 0.42f)
            lineTo(w * 0.46f, h * 0.33f)
            close()
        }
        drawPath(path, Color.White)
    }
}

@Composable
private fun MessagesIcon(modifier: Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF6BF07A), Color(0xFF1EC944))))
    ) {
        val w = size.width
        val h = size.height
        drawOval(
            color = Color.White,
            topLeft = Offset(w * 0.18f, h * 0.22f),
            size = Size(w * 0.64f, h * 0.50f)
        )
        val tail = Path().apply {
            moveTo(w * 0.30f, h * 0.66f)
            lineTo(w * 0.20f, h * 0.80f)
            lineTo(w * 0.44f, h * 0.70f)
            close()
        }
        drawPath(tail, Color.White)
    }
}

@Composable
private fun SafariIcon(modifier: Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEFF3F8))))
    ) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2f, h / 2f)
        val r = w * 0.40f
        drawCircle(
            brush = Brush.verticalGradient(listOf(Color(0xFF39C0FF), Color(0xFF007AFF))),
            radius = r,
            center = c
        )
        for (i in 0 until 24) {
            val angle = i * (2.0 * PI / 24.0)
            val inner = if (i % 3 == 0) r * 0.74f else r * 0.84f
            val outer = r * 0.94f
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(c.x + (cos(angle) * inner).toFloat(), c.y + (sin(angle) * inner).toFloat()),
                end = Offset(c.x + (cos(angle) * outer).toFloat(), c.y + (sin(angle) * outer).toFloat()),
                strokeWidth = 1.5f
            )
        }
        val redNeedle = Path().apply {
            moveTo(c.x + r * 0.52f, c.y - r * 0.52f)
            lineTo(c.x + r * 0.14f, c.y + r * 0.14f)
            lineTo(c.x - r * 0.14f, c.y - r * 0.14f)
            close()
        }
        drawPath(redNeedle, Color(0xFFFF3B30))
        val whiteNeedle = Path().apply {
            moveTo(c.x - r * 0.52f, c.y + r * 0.52f)
            lineTo(c.x + r * 0.14f, c.y + r * 0.14f)
            lineTo(c.x - r * 0.14f, c.y - r * 0.14f)
            close()
        }
        drawPath(whiteNeedle, Color.White)
    }
}

@Composable
private fun CameraIcon(modifier: Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE5E7EB), Color(0xFF9CA3AF))))
    ) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = Color(0xFF1F242D),
            topLeft = Offset(w * 0.16f, h * 0.30f),
            size = Size(w * 0.68f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.10f)
        )
        drawRoundRect(
            color = Color(0xFF1F242D),
            topLeft = Offset(w * 0.35f, h * 0.22f),
            size = Size(w * 0.30f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.05f)
        )
        drawCircle(color = Color(0xFF6B7280), radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.52f))
        drawCircle(color = Color(0xFF0F172A), radius = w * 0.11f, center = Offset(w * 0.50f, h * 0.52f))
        drawCircle(color = Color(0xFF38BDF8).copy(alpha = 0.7f), radius = w * 0.035f, center = Offset(w * 0.46f, h * 0.48f))
        drawCircle(color = Color(0xFFFFCC00), radius = w * 0.035f, center = Offset(w * 0.72f, h * 0.38f))
    }
}

@Composable
private fun PhotosIcon(modifier: Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val petalColors = listOf(
            Color(0xFFFF9500), Color(0xFFFFCC00), Color(0xFF34C759), Color(0xFF32ADE6),
            Color(0xFF007AFF), Color(0xFFAF52DE), Color(0xFFFF2D55), Color(0xFFFF3B30)
        )
        val dist = size.width * 0.19f
        val r = size.width * 0.135f
        petalColors.forEachIndexed { idx, color ->
            val angle = idx * (2.0 * PI / 8.0) - PI / 2.0
            val pCenter = Offset(c.x + (cos(angle) * dist).toFloat(), c.y + (sin(angle) * dist).toFloat())
            drawCircle(color = color.copy(alpha = 0.85f), radius = r, center = pCenter)
        }
    }
}

@Composable
private fun SettingsIcon(modifier: Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFD1D5DB), Color(0xFF6B7280))))
    ) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val outer = size.width * 0.36f
        val inner = size.width * 0.27f
        for (i in 0 until 12) {
            val angle = i * (2.0 * PI / 12.0)
            drawLine(
                color = Color(0xFF2C2F36),
                start = Offset(c.x + (cos(angle) * inner).toFloat(), c.y + (sin(angle) * inner).toFloat()),
                end = Offset(c.x + (cos(angle) * outer).toFloat(), c.y + (sin(angle) * outer).toFloat()),
                strokeWidth = size.width * 0.08f,
                cap = StrokeCap.Round
            )
        }
        drawCircle(color = Color(0xFF2C2F36), radius = size.width * 0.28f, center = c)
        drawCircle(color = Color(0xFFE5E7EB), radius = size.width * 0.17f, center = c, style = Stroke(width = size.width * 0.055f))
        drawCircle(color = Color(0xFF4B5563), radius = size.width * 0.07f, center = c)
    }
}

@Composable
private fun ClockIcon(nowMillis: Long, modifier: Modifier) {
    val (hour, minute, second) = remember(nowMillis) {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        Triple(cal.get(Calendar.HOUR), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND))
    }
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF111216))
    ) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.width * 0.42f
        drawCircle(color = Color.White, radius = r, center = c)
        val hourAngle = ((hour + minute / 60.0) * 30.0 - 90.0) * PI / 180.0
        val minAngle = (minute * 6.0 - 90.0) * PI / 180.0
        val secAngle = (second * 6.0 - 90.0) * PI / 180.0
        drawLine(
            color = Color.Black,
            start = c,
            end = Offset(c.x + (cos(hourAngle) * r * 0.52f).toFloat(), c.y + (sin(hourAngle) * r * 0.52f).toFloat()),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.Black,
            start = c,
            end = Offset(c.x + (cos(minAngle) * r * 0.76f).toFloat(), c.y + (sin(minAngle) * r * 0.76f).toFloat()),
            strokeWidth = 3.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFFF9500),
            start = c,
            end = Offset(c.x + (cos(secAngle) * r * 0.80f).toFloat(), c.y + (sin(secAngle) * r * 0.80f).toFloat()),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
        drawCircle(color = Color(0xFFFF9500), radius = 3.5f, center = c)
    }
}

@Composable
private fun CalendarIcon(nowMillis: Long, modifier: Modifier) {
    val date = remember(nowMillis) { Date(nowMillis) }
    val dayShort = remember(date) { SimpleDateFormat("EEE", Locale.getDefault()).format(date).uppercase() }
    val dayNum = remember(date) { SimpleDateFormat("d", Locale.getDefault()).format(date) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = dayShort,
            color = Color(0xFFFF3B30),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = dayNum,
            color = Color(0xFF111827),
            fontSize = 26.sp,
            fontWeight = FontWeight.Light,
            lineHeight = 28.sp
        )
    }
}

@Composable
private fun CalculatorIcon(modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1C1C1E))
            .padding(8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .background(Color(0xFF2C2C2E))
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(Modifier.height(12.dp).weight(1f).padding(end = 2.dp).clip(CircleShape).background(Color(0xFF505052)))
            Box(Modifier.height(12.dp).weight(1f).padding(start = 2.dp).clip(CircleShape).background(Color(0xFFFF9F0A)))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(Modifier.height(12.dp).weight(1f).padding(end = 2.dp).clip(CircleShape).background(Color(0xFF505052)))
            Box(Modifier.height(12.dp).weight(1f).padding(start = 2.dp).clip(CircleShape).background(Color(0xFFFF9F0A)))
        }
    }
}

@Composable
private fun NotesIcon(modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .background(Brush.verticalGradient(listOf(Color(0xFFFFD60A), Color(0xFFF5B700))))
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = size.height / 4f
            for (i in 1..3) {
                drawLine(
                    color = Color(0xFFE5E7EB),
                    start = Offset(0f, step * i),
                    end = Offset(size.width, step * i),
                    strokeWidth = 2f
                )
            }
        }
    }
}

@Composable
private fun AppStoreIcon(modifier: Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF21B1FF), Color(0xFF0064F4))))
    ) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.085f
        drawLine(Color.White, Offset(w * 0.50f, h * 0.22f), Offset(w * 0.27f, h * 0.74f), stroke, StrokeCap.Round)
        drawLine(Color.White, Offset(w * 0.50f, h * 0.22f), Offset(w * 0.73f, h * 0.74f), stroke, StrokeCap.Round)
        drawLine(Color.White, Offset(w * 0.22f, h * 0.60f), Offset(w * 0.78f, h * 0.60f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun FilesIcon(modifier: Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF47C1FF), Color(0xFF007AFF))),
            topLeft = Offset(w * 0.16f, h * 0.30f),
            size = Size(w * 0.68f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.10f)
        )
        drawRoundRect(
            color = Color(0xFF007AFF),
            topLeft = Offset(w * 0.16f, h * 0.22f),
            size = Size(w * 0.30f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.06f)
        )
    }
}

@Composable
private fun MailIcon(modifier: Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF33B7FF), Color(0xFF007AFF))))
    ) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.16f, h * 0.28f),
            size = Size(w * 0.68f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.08f)
        )
        drawLine(Color(0xFF007AFF), Offset(w * 0.20f, h * 0.32f), Offset(w * 0.50f, h * 0.54f), 3.5f, StrokeCap.Round)
        drawLine(Color(0xFF007AFF), Offset(w * 0.80f, h * 0.32f), Offset(w * 0.50f, h * 0.54f), 3.5f, StrokeCap.Round)
    }
}

@Composable
private fun MapsIcon(modifier: Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFEAF7E8))
    ) {
        val w = size.width
        val h = size.height
        drawRect(Color(0xFF70D679), topLeft = Offset(0f, 0f), size = Size(w * 0.5f, h * 0.5f))
        drawRect(Color(0xFF47B5FF), topLeft = Offset(w * 0.52f, 0f), size = Size(w * 0.48f, h * 0.46f))
        drawLine(Color(0xFFFFD60A), Offset(0f, h * 0.62f), Offset(w, h * 0.44f), w * 0.14f)
        drawCircle(Color(0xFF007AFF), radius = w * 0.18f, center = Offset(w * 0.55f, h * 0.62f))
        drawCircle(Color.White, radius = w * 0.08f, center = Offset(w * 0.55f, h * 0.62f))
    }
}

@Composable
private fun ContactsIcon(modifier: Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF3F4F6), Color(0xFFD1D5DB))))
    ) {
        val w = size.width
        val h = size.height
        drawCircle(Color(0xFF6B7280), radius = w * 0.14f, center = Offset(w * 0.45f, h * 0.38f))
        drawOval(Color(0xFF6B7280), topLeft = Offset(w * 0.22f, h * 0.56f), size = Size(w * 0.46f, h * 0.30f))
        drawRect(Color(0xFF007AFF), topLeft = Offset(w * 0.82f, 0f), size = Size(w * 0.18f, h * 0.33f))
        drawRect(Color(0xFF34C759), topLeft = Offset(w * 0.82f, h * 0.33f), size = Size(w * 0.18f, h * 0.33f))
        drawRect(Color(0xFFFF9500), topLeft = Offset(w * 0.82f, h * 0.66f), size = Size(w * 0.18f, h * 0.34f))
    }
}

@Composable
private fun MiragePrismIcon(modifier: Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0A84FF), Color(0xFF5E5CE6), Color(0xFF32ADE6))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "M",
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Black
        )
    }
}
