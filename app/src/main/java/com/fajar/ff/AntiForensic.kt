package com.fajar.ff

import android.content.Context
import android.content.pm.PackageManager
import kotlin.random.Random

object AntiForensic {
    // 1. Random delay sebelum setiap shell command (0–400ms) — pola timing tidak identik
    fun preCommandJitter() {
        val ms = Random.nextLong(0, 400)
        try { Thread.sleep(ms) } catch (_: InterruptedException) {}
    }

    // 2. Kurangi jumlah shell call — batch command dalam satu sh invocation
    //    1x panggil sh dengan banyak command = 1x /proc/<pid>/mem open, bukan N kali
    fun batchCommands(cmds: List<String>): String {
        return cmds.joinToString(" ; ")
    }

    // 3. Sensor apakah ada app lain yang monitor kita (ACE bisa scan /proc/<self>/maps)
    //    Ini warning only — tidak bisa block
    fun selfCheck(ctx: Context): String {
        return try {
            val pm = ctx.packageManager
            val packages = pm.getInstalledPackages(0)
            val suspicious = packages.filter {
                it.packageName.contains("garena", ignoreCase = true) ||
                    it.packageName.contains("anticheat", ignoreCase = true) ||
                    it.packageName.contains("ace", ignoreCase = true)
            }.map { it.packageName }
            if (suspicious.isEmpty()) "OK" else "Detected: ${suspicious.joinToString(", ")}"
        } catch (t: Throwable) {
            "Check error: ${t.message ?: t.javaClass.simpleName}"
        }
    }

    // 4. Clear cache / trace setelah apply — hapus file temporary yang mungkin di-log
    fun postApplyCleanup(ctx: Context) {
        try {
            ctx.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
            val prefs = ctx.getSharedPreferences("fajar_ff_last_apply", 0)
            prefs.edit().clear().apply()
        } catch (_: Throwable) {}
    }

    // 5. Delay antar phase random 4–8s (lebih besar dari SafeMode 2–5s)
    fun bigPhaseJitter() {
        val ms = Random.nextLong(4_000, 8_000)
        try { Thread.sleep(ms) } catch (_: InterruptedException) {}
    }

    // 6. Anti-fingerprint: clear PID cache tiap 30 detik otomatis
    private var lastPidClear = 0L
    fun maybeClearPid() {
        val now = System.currentTimeMillis()
        if (now - lastPidClear > 30_000L) {
            ShizukuBridge.resetPidCache()
            lastPidClear = now
        }
    }
}
