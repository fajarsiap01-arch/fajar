package com.fajar.ff

import android.app.*
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import com.fajar.ff.ui.theme.Palette

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var floatingView: ComposeView? = null
    private var floatingLp: WindowManager.LayoutParams? = null
    private var panelView: ComposeView? = null
    private var panelOpen by mutableStateOf(false)
    private var ffVisible by mutableStateOf(false)
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        startForeground(7741, buildNotification())
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
        showFloatingButton()
        startFfWatcher()
    }

    private fun buildNotification(): Notification {
        val chId = "fajar_ff_overlay_ch"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(chId, "Fajar FF Overlay", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        }
        val intent = Intent(this, MainActivity::class.java)
        val pi = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        return Notification.Builder(this, chId)
            .setContentTitle("Fajar FF Overlay")
            .setContentText("Floating control aktif")
            .setSmallIcon(android.R.drawable.ic_menu_manage)
            .setContentIntent(pi)
            .setOngoing(true)
            .build()
    }

    private fun showFloatingButton() {
        val (bx, by) = OverlayPrefs.loadButton(this)
        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@OverlayService as LifecycleOwner)
            setContent {
                MaterialTheme(colorScheme = darkColorScheme(
                    primary = Palette.Red, background = Color.Transparent, surface = Palette.Surface
                )) {
                    FloatingButton(
                        onClick = { togglePanel() },
                        onDrag = { dx, dy -> moveFloating(dx.toInt(), dy.toInt()) },
                        onDragEnd = { saveFloatingPosition() }
                    )
                }
            }
        }
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = bx; y = by
        }
        windowManager.addView(view, lp)
        floatingView = view
        floatingLp = lp
    }

    // Drag update real: ubah WindowManager.LayoutParams.x/y + updateViewLayout
    private fun moveFloating(dx: Int, dy: Int) {
        val lp = floatingLp ?: return
        lp.x += dx
        lp.y += dy
        try {
            windowManager.updateViewLayout(floatingView, lp)
        } catch (_: Throwable) {}
    }

    private fun saveFloatingPosition() {
        val lp = floatingLp ?: return
        OverlayPrefs.saveButton(this, lp.x, lp.y)
    }

    private fun togglePanel() { if (panelOpen) closePanel() else openPanel() }

    private fun openPanel() {
        if (panelOpen) return
        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@OverlayService as LifecycleOwner)
            setContent {
                MaterialTheme(colorScheme = darkColorScheme(
                    primary = Palette.Red, background = Palette.Bg0,
                    surface = Palette.Surface, onSurface = Palette.Text
                )) {
                    SidebarPanel(onClose = { closePanel() })
                }
            }
        }
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            // Panel focusable supaya keyboard muncul untuk numeric input
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        }
        windowManager.addView(view, lp)
        panelView = view
        panelOpen = true
    }

    private fun closePanel() {
        panelView?.let {
            try { windowManager.removeView(it) } catch (_: Throwable) {}
        }
        panelView = null
        panelOpen = false
    }

    private fun startFfWatcher() {
        val runnable = object : Runnable {
            override fun run() {
                val running = isFfForeground()
                if (running != ffVisible) {
                    ffVisible = running
                    floatingView?.visibility = if (running) View.VISIBLE else View.GONE
                    if (!running) closePanel()
                }
                mainHandler.postDelayed(this, 800)
            }
        }
        mainHandler.post(runnable)
    }

    // Deteksi FF foreground via UsageStatsManager — akurat untuk Android 10+
    private fun isFfForeground(): Boolean {
        return try {
            val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val end = System.currentTimeMillis()
            val start = end - 10_000 // 10 detik terakhir
            val events = usm.queryEvents(start, end)
            var lastPkg: String? = null
            val e = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(e)
                if (e.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                    e.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    lastPkg = e.packageName
                }
            }
            lastPkg == ShizukuBridge.PKG_FF || lastPkg == ShizukuBridge.PKG_FF_MAX
        } catch (_: Throwable) {
            // Fallback ke runningAppProcesses
            val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            am.runningAppProcesses?.any {
                it.processName == ShizukuBridge.PKG_FF || it.processName == ShizukuBridge.PKG_FF_MAX
            } ?: false
        }
    }

    override fun onDestroy() {
        closePanel()
        floatingView?.let {
            try { windowManager.removeView(it) } catch (_: Throwable) {}
        }
        floatingView = null
        floatingLp = null
        OverlayPrefs.isRunning = false
        super.onDestroy()
    }
}