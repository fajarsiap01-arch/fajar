package com.fajar.ff

import android.content.Context
import kotlin.random.Random

object AntiForensic {
    private var lastPidClear = 0L

    fun preCommandJitter() {
        val ms = Random.nextLong(0, 400)
        try { Thread.sleep(ms) } catch (_: InterruptedException) {}
    }

    fun bigPhaseJitter() {
        val ms = Random.nextLong(4_000, 8_000)
        try { Thread.sleep(ms) } catch (_: InterruptedException) {}
    }

    fun batchCommands(cmds: List<String>): String = cmds.joinToString(" ; ")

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

    fun postApplyCleanup(ctx: Context) {
        try {
            ctx.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
            val prefs = ctx.getSharedPreferences("fajar_ff_last_apply", 0)
            prefs.edit().clear().apply()
        } catch (_: Throwable) {}
    }

    fun maybeClearPid() {
        val now = System.currentTimeMillis()
        if (now - lastPidClear > 30_000L) {
            ShizukuBridge.resetPidCache()
            lastPidClear = now
        }
    }
}
