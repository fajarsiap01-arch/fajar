package com.fajar.ff.ui

// Structure: state (sensi, resolution, fake island, shizuku) -> FeatureCard list -> BottomNav
// Semua shell lewat ShizukuBridge, dijalankan di Dispatchers.IO

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fajar.ff.Sensi
import com.fajar.ff.SensiStore
import com.fajar.ff.ShizukuBridge
import com.fajar.ff.ui.theme.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private const val FAKE_ISLAND_KEY = "fake_island"

// Sensi disimpan sebagai Int x10 (1.0 -> 10), sesuai model Sensi
private fun fmtSens(v: Int): String = String.format(Locale.US, "%.1f", v / 10f)

private fun parseSens(s: String): Int? =
    s.trim().replace(',', '.').toFloatOrNull()
        ?.takeIf { it in 1f..20f }
        ?.let { Math.round(it * 10f) }

private fun parseDim(s: String): Int? = s.trim().toIntOrNull()?.takeIf { it in 240..4096 }

@Composable
fun FeaturesScreen(onHome: () -> Unit, onProfile: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { ctx.getSharedPreferences("fajar_ff_settings", Context.MODE_PRIVATE) }

    val saved = remember { SensiStore.load(ctx) }
    var sensX by remember { mutableStateOf(fmtSens(saved.x)) }
    var sensY by remember { mutableStateOf(fmtSens(saved.y)) }
    var sensStatus by remember { mutableStateOf("") }

    var resW by remember { mutableStateOf("") }
    var resH by remember { mutableStateOf("") }
    var resStatus by remember { mutableStateOf("") }

    var fakeIsland by remember { mutableStateOf(prefs.getBoolean(FAKE_ISLAND_KEY, false)) }
    var shizukuOk by remember { mutableStateOf(ShizukuBridge.granted()) }

    fun applySens() {
        val x = parseSens(sensX)
        val y = parseSens(sensY)
        if (x == null || y == null) {
            sensStatus = "Nilai harus antara 1.0 - 20.0"
            return
        }
        val s = Sensi(x, y)
        SensiStore.save(ctx, s)
        scope.launch {
            val r = withContext(Dispatchers.IO) { ShizukuBridge.apply(s) }
            sensStatus = r.message
            shizukuOk = ShizukuBridge.granted()
        }
    }

    fun resetSens() {
        sensX = "1.0"
        sensY = "1.0"
        SensiStore.save(ctx, Sensi(10, 10))
        sensStatus = "Di-reset ke 1.0"
    }

    fun applyRes() {
        val w = parseDim(resW)
        val h = parseDim(resH)
        if (w == null || h == null) {
            resStatus = "Width dan height harus 240 - 4096"
            return
        }
        scope.launch {
            val r = withContext(Dispatchers.IO) {
                ShizukuBridge.run("wm size ${w}x${h}", "Resolusi ${w}x${h}")
            }
            resStatus = r.message
            shizukuOk = ShizukuBridge.granted()
        }
    }

    fun resetRes() {
        scope.launch {
            val r = withContext(Dispatchers.IO) {
                ShizukuBridge.run("wm size reset", "Resolusi di-reset")
            }
            resStatus = r.message
            resW = ""
            resH = ""
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Palette.PageTop, Palette.PageBottom)))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Features",
                    color = Palette.Text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    modifier = Modifier.weight(1f)
                )
                Text("By Jar", color = Palette.TextDim, fontSize = 13.sp)
            }

            Row(
                Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (shizukuOk) "Shizuku: siap" else "Shizuku: belum granted",
                    color = if (shizukuOk) Palette.Ok else Palette.TextDim,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                if (!shizukuOk) {
                    TextButton(onClick = {
                        ShizukuBridge.request()
                        shizukuOk = ShizukuBridge.granted()
                    }) {
                        Text("REQUEST", color = Palette.Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            FeatureCard(
                title = "Sensitivity X / Y",
                subtitle = "Atur sensitivitas X/Y sentuhan langsung ke game secara real-time."
            ) {
                Spacer(Modifier.height(14.dp))
                LabeledField(
                    label = "Sensitivity X (1.0 - 20.0)",
                    value = sensX,
                    onValueChange = { sensX = it },
                    placeholder = "1.0"
                )
                Spacer(Modifier.height(12.dp))
                LabeledField(
                    label = "Sensitivity Y (1.0 - 20.0)",
                    value = sensY,
                    onValueChange = { sensY = it },
                    placeholder = "1.0"
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PillButton("APPLY", { applySens() }, primary = true, modifier = Modifier.weight(1f))
                    PillButton("RESET", { resetSens() }, primary = false, modifier = Modifier.weight(1f))
                }
                if (sensStatus.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(sensStatus, color = Palette.TextDim, fontSize = 12.sp)
                }
            }

            FeatureCard(
                title = "Resolution Changer",
                subtitle = "Change screen resolution (Width x Height)"
            ) {
                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LabeledField(
                        label = "Width",
                        value = resW,
                        onValueChange = { resW = it },
                        modifier = Modifier.weight(1f),
                        placeholder = "1080",
                        keyboard = KeyboardType.Number
                    )
                    Text("x", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    LabeledField(
                        label = "Height",
                        value = resH,
                        onValueChange = { resH = it },
                        modifier = Modifier.weight(1f),
                        placeholder = "2408",
                        keyboard = KeyboardType.Number
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PillButton("APPLY", { applyRes() }, primary = true, modifier = Modifier.weight(1f))
                    PillButton("RESET", { resetRes() }, primary = false, modifier = Modifier.weight(1f))
                }
                if (resStatus.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(resStatus, color = Palette.TextDim, fontSize = 12.sp)
                }
            }

            FeatureCard(
                title = "Fake Dynamic Island",
                subtitle = "Memunculkan dynamic island palsu",
                trailing = {
                    Switch(
                        checked = fakeIsland,
                        onCheckedChange = {
                            fakeIsland = it
                            prefs.edit().putBoolean(FAKE_ISLAND_KEY, it).apply()
                        },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = Palette.Red,
                            checkedThumbColor = Color.White
                        )
                    )
                }
            )
        }

        BottomNav(
            selected = NavTab.FEATURES,
            onFeatures = {},
            onHome = onHome,
            onProfile = onProfile,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
