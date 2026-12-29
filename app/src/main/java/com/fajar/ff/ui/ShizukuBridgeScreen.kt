package com.fajar.ff.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fajar.ff.ShizukuBridge
import com.fajar.ff.ui.theme.Palette

@Composable
fun ShizukuBridgeScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var available by remember { mutableStateOf(ShizukuBridge.available()) }
    var granted by remember { mutableStateOf(ShizukuBridge.granted()) }

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A0B0F), Color(0xFF12141A), Color(0xFF07070A))))
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Palette.Text) }
            Column(Modifier.weight(1f)) {
                Text("Shizuku Bridge", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Akses shell elevated (ADB-level)", color = Palette.TextDim, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Palette.Surface)
                .border(1.dp, Palette.Border, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Shizuku Service", color = Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(
                    if (!available) "Tidak terdeteksi — install Shizuku app dulu"
                    else if (!granted) "Terdeteksi, izin belum granted"
                    else "Terdeteksi + izin granted",
                    color = if (!available) Palette.Error else if (!granted) Palette.TextDim else Palette.Red,
                    fontSize = 11.sp
                )
            }
            Box(
                Modifier.size(12.dp).clip(RoundedCornerShape(50))
                    .background(if (!available) Palette.Error else if (!granted) Palette.TextDim else Color(0xFF25D366))
            )
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                ShizukuBridge.request()
                available = ShizukuBridge.available()
                granted = ShizukuBridge.granted()
            },
            enabled = available && !granted,
            colors = ButtonDefaults.buttonColors(containerColor = Palette.Red),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(52.dp)
        ) { Text(if (granted) "GRANTED ✓" else "REQUEST PERMISSION", color = Color.White, fontWeight = FontWeight.Bold) }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                available = ShizukuBridge.available()
                granted = ShizukuBridge.granted()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Palette.Surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(48.dp)
        ) { Text("REFRESH STATUS", color = Palette.Text, fontWeight = FontWeight.SemiBold) }

        Spacer(Modifier.height(20.dp))
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Palette.Surface)
                .border(1.dp, Palette.Border, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column {
                Text("Apa ini?", color = Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Shizuku memberi app akses shell ADB-level tanpa root. Dipakai untuk kirim command ke proses lain (misal apply sensi). Izin harus di-approve manual oleh user lewat app Shizuku.",
                    color = Palette.TextDim, fontSize = 11.sp
                )
            }
        }
        Spacer(Modifier.height(30.dp))
    }
}
