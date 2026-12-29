package com.fajar.ff.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fajar.ff.R
import com.fajar.ff.ui.theme.Palette
import kotlinx.coroutines.delay

// OvershootEasing isn't in androidx.compose.animation.core — defined locally.
private val OvershootEasing = Easing { fraction ->
    val t = fraction - 1f
    val tension = 1.7f
    t * t * ((tension + 1f) * t + tension) + 1f
}

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val scale = remember { Animatable(0.7f) }
    val alpha = remember { Animatable(0f) }
    val glow = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        scale.animateTo(1f, tween(900, easing = OvershootEasing))
        while (progress.value < 1f) {
            glow.animateTo(1f, tween(400, easing = LinearEasing))
            glow.animateTo(0.4f, tween(400, easing = LinearEasing))
            progress.animateTo(
                (progress.value + 0.12f).coerceAtMost(1f),
                tween(300, easing = LinearEasing)
            )
        }
        delay(200)
        onDone()
    }

    val infinite = rememberInfiniteTransition(label = "roar")
    val roar by infinite.animateFloat(
        0.97f, 1.04f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "roarPulse"
    )

    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Palette.BgTop, Palette.Bg0))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(340.dp)) {
            val r = size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Palette.Red.copy(alpha = 0.40f * glow.value),
                        Palette.Red.copy(alpha = 0.10f * glow.value),
                        Color.Transparent
                    ),
                    center = center,
                    radius = r
                ),
                radius = r,
                center = center
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer(
                alpha = alpha.value,
                scaleX = scale.value * roar,
                scaleY = scale.value * roar
            )
        ) {
            Image(
                painter = painterResource(R.drawable.lion_logo),
                contentDescription = "Fajar FF",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(220.dp)
            )
            Spacer(Modifier.height(20.dp))
            Text("FAJAR FF", color = Palette.RedSoft, fontWeight = FontWeight.Black, fontSize = 28.sp, letterSpacing = 6.sp)
            Spacer(Modifier.height(6.dp))
            Text("SYSTEM TOOL", color = Palette.TextDim, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 4.sp)
            Spacer(Modifier.height(26.dp))
            Box(
                Modifier.width(160.dp).height(3.dp)
                    .background(Palette.Border, RoundedCornerShape(50))
            ) {
                Box(
                    Modifier.fillMaxWidth(progress.value).fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(listOf(Palette.RedDeep, Palette.Red)),
                            RoundedCornerShape(50)
                        )
                )
            }
        }

        Text(
            "MADE BY : JAR",
            color = Palette.RedSoft.copy(alpha = 0.8f),
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 36.dp)
        )
    }
}
