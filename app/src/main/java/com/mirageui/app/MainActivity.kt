package com.mirageui.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val PREFS = "mirage_preferences"
private const val ACTIVE_THEME = "active_theme_id"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        setContent {
            MirageApp(prefs.getString(ACTIVE_THEME, "liquid-glass") ?: "liquid-glass") {
                prefs.edit().putString(ACTIVE_THEME, it).apply()
            }
        }
    }
}

private data class ThemePreset(val id: String, val name: String, val description: String, val accent: Color, val secondary: Color, val background: Color, val surface: Color)
private val presets = listOf(
    ThemePreset("liquid-glass", "Liquid Glass", "Obsidian glass · silver · violet · cyan", Color(0xFF9B8CFF), Color(0xFF66D9F2), Color(0xFF080A12), Color(0xFF252938)),
    ThemePreset("obsidian-cyan", "Obsidian Cyan", "Dark glass with a crisp cyan highlight", Color(0xFF54DDF2), Color(0xFF9ABEFF), Color(0xFF050D14), Color(0xFF172832)),
    ThemePreset("violet-pulse", "Violet Pulse", "Violet and magenta ambient glass", Color(0xFFB59AFF), Color(0xFFE39BD8), Color(0xFF100A18), Color(0xFF2A2037))
)

@Composable
private fun MirageApp(initialId: String, onApply: (String) -> Unit) {
    var activeId by remember { mutableStateOf(initialId) }
    var selectedId by remember { mutableStateOf(initialId) }
    var message by remember { mutableStateOf("Tema aktif dimuat dari penyimpanan perangkat.") }
    val active = presets.firstOrNull { it.id == activeId } ?: presets.first()
    val selected = presets.firstOrNull { it.id == selectedId } ?: presets.first()

    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = active.background) {
            Column(
                Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(active.accent.copy(alpha = .2f), active.background, Color(0xFF05060A))))
                    .verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(46.dp).background(Brush.linearGradient(listOf(active.accent, active.secondary)), RoundedCornerShape(15.dp)).border(1.dp, Color.White.copy(alpha = .4f), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                        Text("M", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("MIRAGE UI", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("PERSONALIZATION SYSTEM", color = active.secondary, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("0.2.0", color = Color.LightGray, fontSize = 12.sp)
                }
                GlassPanel(active.accent) {
                    Text("FULL LIQUID GLASS ECOSYSTEM", color = active.secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Your device.\nYour atmosphere.", color = Color.White, fontSize = 32.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(9.dp))
                    Text("Pilih preset, lihat preview, lalu terapkan untuk mengubah tampilan MIRAGE UI.", color = Color(0xFFB7BDCD), fontSize = 14.sp, lineHeight = 21.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("NON-ROOT  ·  THEME ENGINE TEST", color = active.secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Theme Studio", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Pilih salah satu preset Liquid Glass.", color = Color(0xFF969CAF), fontSize = 13.sp)
                }
                presets.forEach { preset ->
                    GlassPanel(if (selectedId == preset.id) preset.accent else Color.White.copy(alpha = .2f), Modifier.clickable { selectedId = preset.id }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(52.dp).background(Brush.linearGradient(listOf(preset.accent, preset.secondary, preset.background)), RoundedCornerShape(16.dp)).border(1.dp, Color.White.copy(alpha = .4f), RoundedCornerShape(16.dp)))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(preset.name, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Text(preset.description, color = Color(0xFFADB4C5), fontSize = 12.sp)
                                Spacer(Modifier.height(5.dp))
                                Text(if (activeId == preset.id) "ACTIVE ON DEVICE" else if (selectedId == preset.id) "SELECTED FOR PREVIEW" else "LIQUID GLASS PRESET", color = preset.secondary, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
                            }
                            if (selectedId == preset.id) Box(Modifier.size(9.dp).background(preset.secondary, CircleShape))
                        }
                    }
                }
                GlassPanel(selected.accent) {
                    Text("LIVE PREVIEW", color = selected.secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.fillMaxWidth().height(100.dp).background(Brush.linearGradient(listOf(selected.surface, selected.accent.copy(alpha = .35f), selected.background)), RoundedCornerShape(20.dp)).border(1.dp, Color.White.copy(alpha = .25f), RoundedCornerShape(20.dp)).padding(15.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("MIRAGE", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("Glass surface · Ambient depth · Soft reflections", color = Color.White.copy(alpha = .75f), fontSize = 10.sp)
                        }
                    }
                }
                Button(onClick = {
                    onApply(selected.id)
                    activeId = selected.id
                    message = "${selected.name} berhasil diterapkan dan disimpan."
                }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = selected.accent, contentColor = Color(0xFF10121B))) {
                    Text(if (activeId == selected.id) "Tema Sedang Aktif" else "Terapkan Tema", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                GlassPanel(active.secondary) {
                    Text(message, color = Color(0xFFD9DCE8), fontSize = 13.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("Tema aktif: ${active.name}", color = active.secondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Text("MIRAGE UI · Theme Engine Test Build 0.2.0", color = Color(0xFF777D90), fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 14.dp))
            }
        }
    }
}

@Composable
private fun GlassPanel(accent: Color, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF303443).copy(alpha = .82f), Color(0xFF171B28).copy(alpha = .94f))), RoundedCornerShape(25.dp)).border(1.dp, accent.copy(alpha = .42f), RoundedCornerShape(25.dp)).padding(17.dp), content = content)
}
