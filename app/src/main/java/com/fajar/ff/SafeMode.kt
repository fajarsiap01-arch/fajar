package com.fajar.ff

import android.content.Context
import android.content.pm.PackageManager
import kotlin.random.Random

object SafeMode {
    const val RATE_LIMIT_MS = 60_000L
    const val PHASE_JITTER_MIN_MS = 2_000L
    const val PHASE_JITTER_MAX_MS = 5_000L
    const val WRITE_JITTER_MIN_MS = 50L
    const val WRITE_JITTER_MAX_MS = 200L

    const val RANGE_WARN_MIN = 90
    const val RANGE_WARN_MAX = 140
    const val RANGE_HARD_MIN = 0
    const val RANGE_HARD_MAX = 160

    private var lastApplyAt = 0L
    private var lastPhase1At = 0L
    private var lastPhase2At = 0L

    fun canApply(): Boolean = System.currentTimeMillis() - lastApplyAt >= RATE_LIMIT_MS
    fun remainingApplyMs(): Long = (RATE_LIMIT_MS - (System.currentTimeMillis() - lastApplyAt)).coerceAtLeast(0L)
    fun markApply() { lastApplyAt = System.currentTimeMillis() }

    fun canPhase1(): Boolean = System.currentTimeMillis() - lastPhase1At >= PHASE_JITTER_MIN_MS
    fun markPhase1() { lastPhase1At = System.currentTimeMillis() }

    fun canPhase2(): Boolean = System.currentTimeMillis() - lastPhase2At >= PHASE_JITTER_MIN_MS
    fun markPhase2() { lastPhase2At = System.currentTimeMillis() }

    fun phaseJitter() {
        val ms = Random.nextLong(PHASE_JITTER_MIN_MS, PHASE_JITTER_MAX_MS)
        try { Thread.sleep(ms) } catch (_: InterruptedException) {}
    }

    fun writeJitter() {
        val ms = Random.nextLong(WRITE_JITTER_MIN_MS, WRITE_JITTER_MAX_MS)
        try { Thread.sleep(ms) } catch (_: InterruptedException) {}
    }

    fun checkRange(sensi: Sensi): Pair<Boolean, String?> {
        if (sensi.x < RANGE_HARD_MIN || sensi.x > RANGE_HARD_MAX ||
            sensi.y < RANGE_HARD_MIN || sensi.y > RANGE_HARD_MAX) {
            return false to "Sensi di luar range aman (0–$RANGE_HARD_MAX). Turunin dulu."
        }
        if (sensi.x > RANGE_WARN_MAX || sensi.y > RANGE_WARN_MAX) {
            return true to "Warning: sensi > $RANGE_WARN_MAX bisa ke-flag behavioral classifier."
        }
        return true to null
    }

    fun checkFfCert(ctx: Context): String? {
        return try {
            val pm = ctx.packageManager
            val pkg = if (isInstalled(pm, ShizukuBridge.PKG_FF)) ShizukuBridge.PKG_FF
                      else if (isInstalled(pm, ShizukuBridge.PKG_FF_MAX)) ShizukuBridge.PKG_FF_MAX
                      else return "FF tidak terinstall"
            val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
            val signingInfo = info.signingInfo ?: return "Tidak bisa baca signing info"
            val sigs = if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners
                       else signingInfo.signingCertificateHistory
            if (sigs.isNullOrEmpty()) return "Tidak ada signature"
            val cert = sigs[0].toByteArray()
            val isDebug = cert.isNotEmpty() && String(cert, Charsets.ISO_8859_1).contains("Android Debug", ignoreCase = true)
            if (isDebug) "APK FF di-resign (debug cert) — instant ban risk. Install ulang dari Play Store."
            else null
        } catch (t: Throwable) {
            "Cert check error: ${t.message ?: t.javaClass.simpleName}"
        }
    }

    private fun isInstalled(pm: PackageManager, pkg: String): Boolean {
        return try { pm.getPackageInfo(pkg, 0); true } catch (_: Throwable) { false }
    }

    fun resetAll() {
        lastApplyAt = 0L; lastPhase1At = 0L; lastPhase2At = 0L
    }
}
