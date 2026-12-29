package com.fajar.ff.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fajar.ff.SystemStats
import com.fajar.ff.ui.theme.Palette

@Composable
fun ProfileScreen(user: String, onBack: () -> Unit, onLogout: () -> Unit) {
    val ctx = LocalContext.current
    val stats = remember { SystemStats.collect(ctx) }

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
                Text("Profile", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Akun & device info", color = Palette.TextDim, fontSize = 11.sp)
            }
        }

        // Avatar card
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF1A1D24), Color(0xFF14161B))))
                .border(1.dp, Palette.Border, RoundedCornerShape(22.dp))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(64.dp).clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(Palette.Red, Palette.RedDeep))),
                    contentAlignment = Alignment.Center
                ) { Text(user.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 26.sp) }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(user, color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Verified Access", color = Palette.Red, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("Member since today", color = Palette.TextDim, fontSize = 10.sp)
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        SectionTitle("Device")
        InfoRow("Model", stats.model)
        InfoRow("Android", stats.androidVersion)
        InfoRow("RAM", "${stats.ramTotalGb} GB")
        InfoRow("Storage", "${stats.storageTotalGb} GB")

        Spacer(Modifier.height(18.dp))
        SectionTitle("Account")
        InfoRow("Username", user)
        InfoRow("Plan", "Free · Lifetime")
        InfoRow("Status", "Active")

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = Palette.Red),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(52.dp)
        ) {
            Icon(Icons.Default.Logout, null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text("LOGOUT", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 13.sp,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp))
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Palette.Surface)
            .border(1.dp, Palette.Border, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Palette.TextDim, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(value, color = Palette.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
