package com.fajar.ff.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fajar.ff.AntiForensic
import com.fajar.ff.SafeMode
import com.fajar.ff.Sensi
import com.fajar.ff.SensiStore
import com.fajar.ff.ShizukuBridge
import com.fajar.ff.ui.theme.Palette

@Composable
fun SidebarPanel(onClose: () -> Unit) {
    val ctx = LocalContext.current
    var sensi by remember { mutableStateOf(SensiStore.load(ctx)) }
    var status by remember { mutableStateOf("Idle") }
    var error by remember { mutableStateOf<String?>(null) }
    var shizukuGranted by remember { mutableStateOf(ShizukuBridge.granted()) }

    var val1 by remember { mutableStateOf("137") }
    var val2 by remember { mutableStateOf("168") }
    var candidates by remember { mutableStateOf<List<Long>>(emptyList()) }
    var phase1Done by remember { mutableStateOf(false) }
    var phase2Done by remember { mutableStateOf(false) }
    var scannerExpanded by remember { mutableStateOf(false) }
    var certWarn by remember { mutableStateOf<String?>(null) }
    var selfCheckMsg by remember { mutableStateOf<String?>(null) }
    var applyEnabled by remember { mutableStateOf(SafeMode.canApply()) }

    LaunchedEffect(Unit) {
        certWarn = SafeMode.checkFfCert(ctx)
        selfCheckMsg = AntiForensic.selfCheck(ctx)
    }

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color(0x99000000))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose
                )
        )
        Row(
            Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.End
        ) {
            Column(
                Modifier
                    .fillMaxHeight()
                    .width(320.dp)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF0A0B0F), Color(0xFF12141A), Color(0xFF07070A)))
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("NEXUS", color = Palette.Red, fontWeight = FontWeight.Black, fontSize = 18.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, null, tint = Palette.Text)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Live control · FF", color = Palette.TextDim, fontSize = 11.sp)
                Spacer(Modifier.height(12.dp))

                if (certWarn != null) {
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                            .background(Color(0x33FF5A63))
                            .border(1.dp, Palette.Error, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(certWarn!!, color = Palette.Error, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                }

                if (selfCheckMsg != null && selfCheckMsg != "OK") {
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                            .background(Color(0x22FFA500))
                            .border(1.dp, Color(0xFFFFA500), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(selfCheckMsg!!, color = Color(0xFFFFA500), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                }

                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(Palette.Surface)
                        .border(1.dp, Palette.Border, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Shizuku", color = Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text(
                            if (shizukuGranted) "GRANTED" else "Not granted",
                            color = if (shizukuGranted) Palette.Red else Palette.TextDim,
                            fontSize = 10.sp
                        )
                    }
                    if (!shizukuGranted) {
                        Button(
                            onClick = { ShizukuBridge.request() },
                            colors = ButtonDefaults.buttonColors(containerColor = Palette.Red),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) { Text("Request", color = Color.White, fontSize = 11.sp) }
                    } else Text("✓", color = Palette.Red, fontSize = 16.sp)
                }

                Spacer(Modifier.height(12.dp))

                SliderCard("Sensitivity X", "Horizontal", sensi.x) {
                    sensi = sensi.copy(x = it); error = null; status = "Edited"
                }
                Spacer(Modifier.height(8.dp))
                SliderCard("Sensitivity Y", "Vertical", sensi.y) {
                    sensi = sensi.copy(y = it); error = null; status = "Edited"
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniPreset("Low", 40, 60) { sensi = it; status = "Low" }
                    MiniPreset("Med", 100, 100) { sensi = it; status = "Med" }
                    MiniPreset("High", 130, 130) { sensi = it; status = "High" }
                    MiniPreset("Pro", 140, 140) { sensi = it; status = "Pro" }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(Palette.Surface)
                        .border(1.dp, Palette.Border, RoundedCornerShape(12.dp))
                        .clickable { scannerExpanded = !scannerExpanded }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dynamic Scanner", color = Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Text(if (scannerExpanded) "▲" else "▼", color = Palette.Red, fontSize = 14.sp)
                }

                if (scannerExpanded) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "1) Ubah slider FF ke nilai unik. 2) Fase 1. 3) Ubah lagi. 4) Fase 2. 5) Intersect → Apply.",
                        color = Palette.TextDim, fontSize = 10.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ScannerField("Fase 1", val1, { val1 = it }, Modifier.weight(1f))
                        ScannerField("Fase 2", val2, { val2 = it }, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ScannerButton("FASE 1", phase1Done) {
                            val v = val1.toFloatOrNull() ?: return@ScannerButton
                            val r = ShizukuBridge.startPhase1(v)
                            phase1Done = r.ok; status = r.message; error = if (r.ok) null else r.message
                        }
                        ScannerButton("FASE 2", phase2Done) {
                            val v = val2.toFloatOrNull() ?: return@ScannerButton
                            val r = ShizukuBridge.startPhase2(v)
                            phase2Done = r.ok; status = r.message; error = if (r.ok) null else r.message
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ScannerButton("INTERSECT", phase1Done && phase2Done) {
                            val r = ShizukuBridge.intersect()
                            candidates = r.candidates; status = r.message; error = if (r.ok) null else r.message
                        }
                        ScannerButton("APPLY WRITE", candidates.isNotEmpty() && applyEnabled, primary = true) {
                            SensiStore.save(ctx, sensi)
                            val r = ShizukuBridge.writeCandidatesHardened(candidates, sensi)
                            if (r.ok) AntiForensic.postApplyCleanup(ctx)
                            applyEnabled = SafeMode.canApply()
                            status = r.message; error = if (r.ok) null else r.message
                        }
                    }
                    if (candidates.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text("Kandidat: ${candidates.size}", color = Palette.Text, fontSize = 11.sp)
                        candidates.take(3).forEach { addr ->
                            Text("0x${java.lang.Long.toHexString(addr)}", color = Palette.TextDim, fontSize = 9.sp)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            sensi = Sensi(100, 100); status = "Reset"
                            SensiStore.save(ctx, sensi); error = null
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Palette.Border),
                        modifier = Modifier.weight(1f).height(44.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text("RESET", color = Palette.TextDim, fontWeight = FontWeight.Bold, fontSize = 11.sp) }

                    Button(
                        onClick = {
                            SensiStore.save(ctx, sensi)
                            shizukuGranted = ShizukuBridge.granted()
                            if (candidates.isNotEmpty()) {
                                val r = ShizukuBridge.writeCandidatesHardened(candidates, sensi)
                                if (r.ok) AntiForensic.postApplyCleanup(ctx)
                                applyEnabled = SafeMode.canApply()
                                status = r.message; error = if (r.ok) null else r.message
                            } else {
                                status = "Belum ada kandidat — jalankan scanner"
                            }
                        },
                        enabled = applyEnabled,
                        colors = ButtonDefaults.buttonColors(containerColor = Palette.Red),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.4f).height(44.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text("APPLY", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                }

                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(50)).background(Palette.Surface)
                        .border(1.dp, Palette.Border, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) { Text(status, color = Palette.TextDim, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) }

                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        error!!, color = Palette.Error, fontSize = 10.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun SliderCard(label: String, hint: String, value: Int, onChange: (Int) -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(Palette.Surface).border(1.dp, Palette.Border, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(label, color = Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text(hint, color = Palette.TextDim, fontSize = 10.sp)
            }
            OutlinedTextField(
                value = value.toString(),
                onValueChange = { s -> s.toIntOrNull()?.let { onChange(it.coerceIn(SensiStore.MIN, SensiStore.MAX)) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = LocalTextStyle.current.copy(color = Palette.Red, fontWeight = FontWeight.Bold, fontSize = 14.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Palette.Red, unfocusedBorderColor = Palette.Border,
                    focusedContainerColor = Color(0xFF1E2128), unfocusedContainerColor = Color(0xFF1E2128),
                    cursorColor = Palette.Red
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.width(70.dp).height(48.dp)
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = SensiStore.MIN.toFloat()..SensiStore.MAX.toFloat(),
            steps = 15,
            colors = SliderDefaults.colors(
                thumbColor = Palette.Red, activeTrackColor = Palette.Red, inactiveTrackColor = Palette.Border
            )
        )
    }
}

@Composable
private fun RowScope.MiniPreset(label: String, x: Int, y: Int, onClick: (Sensi) -> Unit) {
    Box(
        Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
            .background(Palette.Surface).border(1.dp, Palette.Border, RoundedCornerShape(8.dp))
            .clickable { onClick(Sensi(x, y)) }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) { Text(label, color = Palette.TextDim, fontWeight = FontWeight.Bold, fontSize = 10.sp) }
}

@Composable
private fun ScannerField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter { c -> c.isDigit() || c == '.' }) },
        label = { Text(label, color = Palette.TextDim, fontSize = 9.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Palette.Red, unfocusedBorderColor = Palette.Border,
            focusedTextColor = Palette.Text, unfocusedTextColor = Palette.Text,
            cursorColor = Palette.Red, focusedContainerColor = Color(0xFF1E2128),
            unfocusedContainerColor = Color(0xFF1E2128)
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.height(52.dp)
    )
}

@Composable
private fun RowScope.ScannerButton(label: String, enabled: Boolean, primary: Boolean = false, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) Palette.Red else Palette.Surface,
            contentColor = if (primary) Color.White else Palette.Red
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.weight(1f).height(40.dp)
    ) { Text(label, fontWeight = FontWeight.Bold, fontSize = 10.sp) }
}
