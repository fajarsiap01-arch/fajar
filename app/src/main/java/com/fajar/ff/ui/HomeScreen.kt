package com.fajar.ff.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fajar.ff.SystemStats
import com.fajar.ff.ui.theme.Palette

@Composable
fun HomeScreen(
    user: String,
    onOpenSensi: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenLoading: () -> Unit,
    onOpenShizuku: () -> Unit,
    onLogout: () -> Unit
) {
    val ctx = LocalContext.current
    val stats = remember { SystemStats.collect(ctx) }

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF0A0B0F), Color(0xFF12141A), Color(0xFF07070A)))
            )
        )
        Box(
            Modifier.size(420.dp).align(Alignment.TopEnd).offset(x = 120.dp, y = -140.dp)
                .background(Brush.radialGradient(listOf(Color(0x33FF2E3B), Color(0x11FF2E3B), Color.Transparent)))
        )

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("FAJAR FF", color = Palette.Red, fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 3.sp)
                    Text("System Tool", color = Palette.TextDim, fontSize = 11.sp)
                }
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(Palette.Surface)
                        .border(1.dp, Palette.Border, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = onLogout, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.PowerSettingsNew, null, tint = Palette.Red, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Hero
            Box(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF1A1D24), Color(0xFF14161B))))
                    .border(1.dp, Palette.Border, RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenProfile)
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(64.dp).clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(Palette.Red, Palette.RedDeep)))
                            .border(1.dp, Palette.RedGlow, RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(user.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 26.sp)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Welcome back,", color = Palette.TextDim, fontSize = 12.sp)
                        Text(user, color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF25D366)))
                            Spacer(Modifier.width(6.dp))
                            Text("Active", color = Color(0xFF25D366), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = Palette.TextDim)
                }
            }

            Spacer(Modifier.height(18.dp))

            // Real stats
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(Modifier.weight(1f), Icons.Default.Memory, "RAM", "${stats.ramPct}%", Palette.Red)
                StatTile(Modifier.weight(1f), Icons.Default.Speed, "Ping", if (stats.pingMs >= 0) "${stats.pingMs} ms" else "--", Palette.Text)
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(Modifier.weight(1f), Icons.Default.Storage, "Storage", "${stats.storagePct}%", Palette.Text)
                StatTile(Modifier.weight(1f), Icons.Default.Memory, "CPU", "${stats.cpuGhz} GHz", Palette.Text)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "${stats.model} · Android ${stats.androidVersion} · RAM ${stats.ramTotalGb} GB · Storage ${stats.storageTotalGb} GB",
                color = Palette.TextFaint, fontSize = 10.sp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Modules", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Text("Tap to open", color = Palette.Red, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))

            ModuleTile(Icons.Default.Tune, "Sensitivity X / Y", "Atur sensi horizontal & vertikal", badge = "OPEN", onClick = onOpenSensi)
            Spacer(Modifier.height(10.dp))
            ModuleTile(Icons.Default.Timer, "Loading Overlay", "Splash screen khusus", badge = "OPEN", onClick = onOpenLoading)
            Spacer(Modifier.height(10.dp))
            ModuleTile(Icons.Default.Security, "Shizuku Bridge", "Akses shell elevated", badge = "OPEN", onClick = onOpenShizuku)

            Spacer(Modifier.height(100.dp))
        }

        Row(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 22.dp, start = 20.dp, end = 20.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xF215171C))
                .border(1.dp, Palette.Border, RoundedCornerShape(28.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(Icons.Default.Home, "Home", active = true, onClick = {})
            NavItem(Icons.Default.Build, "Tools", active = false, onClick = onOpenSensi)
            NavItem(Icons.Default.Person, "Profile", active = false, onClick = onOpenProfile)
        }
    }
}

@Composable
private fun StatTile(modifier: Modifier, icon: ImageVector, label: String, value: String, valueColor: Color) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp))
            .background(Palette.Surface).border(1.dp, Palette.Border, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(Palette.Red.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = Palette.Red, modifier = Modifier.size(16.dp)) }
            Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Text(label, color = Palette.TextDim, fontSize = 11.sp)
        Spacer(Modifier.height(2.dp))
        Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
private fun ModuleTile(icon: ImageVector, title: String, sub: String, badge: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Palette.Surface)
            .border(1.dp, Palette.Border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Palette.Red.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = Palette.Red, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(sub, color = Palette.TextDim, fontSize = 11.sp)
        }
        Box(
            Modifier.clip(RoundedCornerShape(50))
                .background(Palette.Red.copy(alpha = 0.25f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) { Text(badge, color = Palette.Red, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = 1.sp) }
    }
}

@Composable
private fun RowScope.NavItem(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.padding(horizontal = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) Palette.Red else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (active) Color.White else Palette.TextDim, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = if (active) Color.White else Palette.TextDim, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
    }
}
