package com.fajar.ff.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.fajar.ff.*
import com.fajar.ff.ui.theme.Palette

@Composable
fun SensiScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var sensi by remember { mutableStateOf(SensiStore.load(ctx)) }
    var status by remember { mutableStateOf("Idle") }
    var error by remember { mutableStateOf<String?>(null) }
    var shizukuGranted by remember { mutableStateOf(ShizukuBridge.granted()) }

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A0B0F), Color(0xFF12141A), Color(0xFF07070A))))
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, tint = Palette.Text)
            }
            Column(Modifier.weight(1f)) {
                Text("Sensitivity", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Nebula-style X / Y control", color = Palette.TextDim, fontSize = 11.sp)
            }
        }

        // Shizuku status card
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Palette.Surface)
                .border(1.dp, Palette.Border, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Shizuku Permission", color = Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(if (shizukuGranted) "GRANTED" else "Not granted", color = if (shizukuGranted) Palette.Red else Palette.TextDim, fontSize = 11.sp)
            }
            if (!shizukuGranted) {
                Button(
                    onClick = { ShizukuBridge.request() },
                    colors = ButtonDefaults.buttonColors(containerColor = Palette.Red),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("Request", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            } else {
                Text("✓", color = Palette.Red, fontSize = 18.sp)
            }
        }
        Spacer(Modifier.height(12.dp))

        SensiSliderCard("Sensitivity X", "Horizontal", sensi.x) {
            sensi = sensi.copy(x = it); error = null; status = "Edited"
        }
        Spacer(Modifier.height(12.dp))
        SensiSliderCard("Sensitivity Y", "Vertical", sensi.y) {
            sensi = sensi.copy(y = it); error = null; status = "Edited"
        }

        Spacer(Modifier.height(18.dp))
        Text("Presets", color = Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Preset("Low", 40, 60, Palette.TextDim) { sensi = it; status = "Low" }
            Preset("Med", 100, 100, Palette.TextDim) { sensi = it; status = "Med" }
            Preset("High", 150, 140, Palette.TextDim) { sensi = it; status = "High" }
            Preset("Pro", 200, 200, Palette.Red) { sensi = it; status = "Pro" }
        }

        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = {
                    sensi = Sensi(100, 100); status = "Reset to default"
                    SensiStore.save(ctx, sensi); error = null
                },
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Palette.Border),
                modifier = Modifier.weight(1f).height(52.dp)
            ) { Text("RESET", color = Palette.TextDim, fontWeight = FontWeight.Bold) }

            Button(
                onClick = {
                    SensiStore.save(ctx, sensi)
                    shizukuGranted = ShizukuBridge.granted()
                    val res = ShizukuBridge.apply(sensi)
                    if (res.ok) {
                        status = res.message; error = null
                    } else {
                        error = res.message
                        status = "Failed"
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Palette.Red),
                modifier = Modifier.weight(1.4f).height(52.dp)
            ) { Text("APPLY", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.Center) {
            Box(
                Modifier.clip(RoundedCornerShape(50))
                    .background(Palette.Surface)
                    .border(1.dp, Palette.Border, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) { Text(status, color = Palette.TextDim, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
        }
        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(error!!, color = Palette.Error, fontSize = 12.sp, modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun SensiSliderCard(label: String, hint: String, value: Int, onChange: (Int) -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Palette.Surface)
            .border(1.dp, Palette.Border, RoundedCornerShape(20.dp))
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(label, color = Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(hint, color = Palette.TextDim, fontSize = 11.sp)
            }
            OutlinedTextField(
                value = value.toString(),
                onValueChange = { s -> s.toIntOrNull()?.let { v -> onChange(v.coerceIn(SensiStore.MIN, SensiStore.MAX)) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = LocalTextStyle.current.copy(color = Palette.Red, fontWeight = FontWeight.Bold, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Palette.Red,
                    unfocusedBorderColor = Palette.Border,
                    focusedContainerColor = Color(0xFF1E2128),
                    unfocusedContainerColor = Color(0xFF1E2128),
                    cursorColor = Palette.Red
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.width(84.dp).height(56.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = SensiStore.MIN.toFloat()..SensiStore.MAX.toFloat(),
            steps = 19,
            colors = SliderDefaults.colors(
                thumbColor = Palette.Red,
                activeTrackColor = Palette.Red,
                inactiveTrackColor = Palette.Border
            )
        )
        Row(Modifier.fillMaxWidth()) {
            Text("${SensiStore.MIN}", color = Palette.TextFaint, fontSize = 10.sp)
            Spacer(Modifier.weight(1f))
            Text("${SensiStore.MAX}", color = Palette.TextFaint, fontSize = 10.sp)
        }
    }
}

@Composable
private fun RowScope.Preset(label: String, x: Int, y: Int, tint: Color, onClick: (Sensi) -> Unit) {
    Box(
        Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
            .background(Palette.Surface)
            .border(1.dp, Palette.Border, RoundedCornerShape(12.dp))
            .clickable { onClick(Sensi(x, y)) }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = tint, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("$x / $y", color = Palette.TextDim, fontSize = 10.sp)
        }
    }
}
