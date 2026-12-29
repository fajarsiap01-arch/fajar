package com.fajar.ff

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import com.fajar.ff.ui.AppRoot
import com.fajar.ff.ui.SplashScreen
import com.fajar.ff.ui.theme.Palette

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7742)
            }
        }

        val prefs = getSharedPreferences("fajar_ff_settings", 0)
        val skipSplash = prefs.getBoolean("skip_splash", false)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Palette.Red, background = Palette.Bg0,
                surface = Palette.Surface, onPrimary = Color.White,
                onBackground = Palette.Text, onSurface = Palette.Text
            )) {
                var splashDone by remember { mutableStateOf(skipSplash) }
                if (!splashDone) SplashScreen(onDone = { splashDone = true })
                else AppRoot(applicationContext)
            }
        }
    }
}