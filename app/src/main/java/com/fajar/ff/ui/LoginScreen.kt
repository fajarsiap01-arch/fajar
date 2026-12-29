package com.fajar.ff.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fajar.ff.AuthStore
import com.fajar.ff.R
import com.fajar.ff.ui.theme.Palette

private val LoginBgTop = Palette.BgTop
private val LoginBgBottom = Palette.Bg0
private val CardBg = Palette.Bg1
private val FieldBg = Palette.Surface
private val RedLine = Color(0x66FF2E3B)
private val RedSoft = Palette.RedSoft

@Composable
fun LoginScreen(onSuccess: (String) -> Unit) {
    val ctx = LocalContext.current
    val focus = LocalFocusManager.current
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val breathe by rememberInfiniteTransition(label = "glow").animateFloat(
        0.6f, 1f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "glowAlpha"
    )
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    fun submit() {
        if (busy) return
        if (user.isBlank() || pass.isBlank()) {
            error = "Username dan password wajib diisi"
            return
        }
        busy = true
        val ok = AuthStore.login(ctx, user, pass, true)
        busy = false
        if (ok) onSuccess(user.trim()) else error = "Username atau password salah"
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(LoginBgTop, LoginBgBottom)))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(36.dp))

            // Logo: red/black lion with soft red glow
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(190.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    val r = size.minDimension / 2f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55FF2E3B).copy(alpha = 0.33f * breathe), Color.Transparent),
                            center = center,
                            radius = r
                        ),
                        radius = r,
                        center = center
                    )
                }
                Image(
                    painter = painterResource(R.drawable.lion_logo),
                    contentDescription = "Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(140.dp)
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                "FAJAR FF",
                color = RedSoft,
                fontWeight = FontWeight.Black,
                fontSize = 34.sp,
                letterSpacing = 6.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "SYSTEM TOOL  •  V1.0",
                color = Palette.TextDim,
                fontSize = 13.sp,
                letterSpacing = 4.sp
            )

            Spacer(Modifier.height(30.dp))

            AnimatedVisibility(
                visible = shown,
                enter = fadeIn(tween(650)) + slideInVertically(tween(650)) { it / 6 }
            ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(CardBg)
                    .border(1.dp, RedLine, RoundedCornerShape(26.dp))
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(FieldBg)
                            .border(1.dp, RedLine, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Fingerprint, null, tint = RedSoft, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("LOGIN", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 1.sp)
                        Text("Enter credentials to continue", color = Palette.Text, fontSize = 13.sp)
                    }
                }

                Spacer(Modifier.height(18.dp))

                OutlinedTextField(
                    value = user,
                    onValueChange = { user = it; error = null },
                    placeholder = { Text("Enter your username", color = Palette.TextDim) },
                    leadingIcon = { Icon(Icons.Default.Person, null, tint = Palette.TextDim) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = loginFieldColors()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it; error = null },
                    placeholder = { Text("Enter your password", color = Palette.TextDim) },
                    leadingIcon = { Icon(Icons.Default.Key, null, tint = Palette.TextDim) },
                    singleLine = true,
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focus.clearFocus(); submit() }),
                    trailingIcon = {
                        IconButton(onClick = { showPass = !showPass }) {
                            Icon(
                                if (showPass) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                null,
                                tint = Palette.TextDim
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = loginFieldColors()
                )

                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error!!, color = Palette.Error, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp))
                }

                Spacer(Modifier.height(18.dp))

                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(Palette.Red, Palette.RedDeep, Color(0xFF8A0A1E))))
                        .clickable(enabled = !busy) { submit() }
                        .padding(horizontal = 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (busy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Bolt, null, tint = Color.White, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(14.dp))
                            Text(
                                "SIGN IN",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 1.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }

            }

            Spacer(Modifier.height(36.dp))
            Text("MADE BY : JAR", color = RedSoft, fontSize = 13.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun loginFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Palette.Red,
    unfocusedBorderColor = RedLine,
    focusedTextColor = Palette.Text,
    unfocusedTextColor = Palette.Text,
    cursorColor = Palette.Red,
    focusedContainerColor = FieldBg,
    unfocusedContainerColor = FieldBg
)
