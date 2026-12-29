package com.fajar.ff.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.fajar.ff.AuthStore

@Composable
fun AppRoot(ctx: Context) {
    var loggedIn by remember { mutableStateOf(AuthStore.isLoggedIn(ctx)) }
    var user by remember { mutableStateOf(AuthStore.currentUser(ctx) ?: "") }
    var screen by remember { mutableStateOf("home") }

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF07070A), Color(0xFF0F1014), Color(0xFF07070A)))
        )
    ) {
        when {
            !loggedIn -> LoginScreen(onSuccess = { u -> user = u; loggedIn = true; screen = "home" })
            screen == "sensi" -> FeaturesScreen(onHome = { screen = "home" }, onProfile = { screen = "profile" })
            screen == "profile" -> ProfileScreen(user = user, onBack = { screen = "home" }, onLogout = {
                AuthStore.logout(ctx); loggedIn = false; user = ""; screen = "home"
            })
            screen == "loading" -> LoadingOverlayScreen(onBack = { screen = "home" })
            screen == "shizuku" -> ShizukuBridgeScreen(onBack = { screen = "home" })
            else -> HomeScreen(
                user = user,
                onOpenSensi = { screen = "sensi" },
                onOpenProfile = { screen = "profile" },
                onOpenLoading = { screen = "loading" },
                onOpenShizuku = { screen = "shizuku" },
                onLogout = {
                    AuthStore.logout(ctx); loggedIn = false; user = ""; screen = "home"
                }
            )
        }
    }
}
