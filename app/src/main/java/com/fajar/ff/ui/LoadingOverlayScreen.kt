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
import com.fajar.ff.ui.theme.Palette

@Composable
fun LoadingOverlayScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("fajar_ff_settings", 0) }
    var skipSplash by remember { mutableStateOf(prefs.getBoolean("skip_splash", false)) }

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
                Text("Loading Overlay", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Atur splash screen saat app dibuka", color = Palette.TextDim, fontSize = 11.sp)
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
                Text("Skip Splash on Launch", color = Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("Langsung ke Home tanpa animasi singa", color = Palette.TextDim, fontSize = 11.sp)
            }
            Switch(
                checked = skipSplash,
                onCheckedChange = {
                    skipSplash = it
                    prefs.edit().putBoolean("skip_splash", it).apply()
                },
                colors = SwitchDefaults.colors(checkedTrackColor = Palette.Red, checkedThumbColor = Color.White)
            )
        }

        Spacer(Modifier.height(16.dp))
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Palette.Surface)
                .border(1.dp, Palette.Border, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column {
                Text("Animasi splash", color = Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                Text("Silhouette singa + glow pulse + progress bar tipis. Durasi ~2.2 detik.", color = Palette.TextDim, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(30.dp))
    }
}
