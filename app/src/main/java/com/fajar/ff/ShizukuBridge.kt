package com.fajar.ff

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuRemoteProcess

object ShizukuBridge {
    const val REQ = 7741
    const val PKG_FF = "com.dts.freefireth"
    const val PKG_FF_MAX = "com.dts.freefiremax"

    fun available(): Boolean = Shizuku.pingBinder()
    fun granted(): Boolean =
        available() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    fun request() { if (available() && !granted()) Shizuku.requestPermission(REQ) }

    data class ApplyResult(val ok: Boolean, val message: String)
    data class ScanResult(val ok: Boolean, val message: String, val candidates: List<Long> = emptyList())

    private var phase1: Map<Long, Float> = emptyMap()
    private var phase2: Map<Long, Float> = emptyMap()
    private var pidCached: Int = -1

    fun runShell(cmd: String): Pair<Int, String> = sh(cmd)

    private fun sh(cmd: String): Pair<Int, String> {
        return try {
            AntiForensic.preCommandJitter()
            val clazz = Class.forName("rikka.shizuku.Shizuku")
            val method = clazz.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            val remoteProcess = method.invoke(
                null, arrayOf("sh", "-c", cmd), null, null
            ) as ShizukuRemoteProcess
            val out = remoteProcess.inputStream.bufferedReader().use { it.readText() }
            val err = remoteProcess.errorStream.bufferedReader().use { it.readText() }
            val exit = remoteProcess.waitFor()
            remoteProcess.destroy()
            exit to (out + err).trim()
        } catch (t: Throwable) {
            -1 to (t.message ?: t.javaClass.simpleName)
        }
    }

    private fun findPid(): Int {
        if (pidCached > 0) return pidCached
        val (code, out) = sh("pidof $PKG_FF $PKG_FF_MAX")
        if (code != 0 || out.isBlank()) return -1
        val pid = out.split("\\s+".toRegex()).firstOrNull()?.toIntOrNull() ?: -1
        if (pid > 0) pidCached = pid
        return pid
    }

    fun resetPidCache() { pidCached = -1 }

    private fun floatToHexLE(f: Float): String {
        val bits = java.lang.Float.floatToRawIntBits(f)
        return "%02x%02x%02x%02x".format(
            bits and 0xFF,
            (bits shr 8) and 0xFF,
            (bits shr 16) and 0xFF,
            (bits shr 24) and 0xFF
        )
    }

    private fun hexLEToFloat(hex: String): Float? {
        if (hex.length < 8) return null
        val b = hex.substring(0, 8).chunked(2).map { it.toInt(16).toByte() }
        val bits = (b[0].toInt() and 0xFF) or
                ((b[1].toInt() and 0xFF) shl 8) or
                ((b[2].toInt() and 0xFF) shl 16) or
                ((b[3].toInt() and 0xFF) shl 24)
        return java.lang.Float.intBitsToFloat(bits)
    }

    private fun rwRegions(pid: Int): List<Pair<Long, Long>> {
        val (_, maps) = sh("cat /proc/$pid/maps")
        if (maps.isBlank()) return emptyList()
        return maps.lineSequence()
            .filter { it.contains("libil2cpp.so") && it.contains("rw-p") }
            .mapNotNull { line ->
                val range = line.substringBefore(" ").trim()
                val parts = range.split("-")
                val s = parts.getOrNull(0)?.toLongOrNull(16) ?: return@mapNotNull null
                val e = parts.getOrNull(1)?.toLongOrNull(16) ?: return@mapNotNull null
                s to e
            }.toList()
    }

    private fun scanValue(pid: Int, value: Float): Map<Long, Float> {
        val hex = floatToHexLE(value)
        val result = mutableMapOf<Long, Float>()
        for ((start, end) in rwRegions(pid)) {
            val size = minOf(end - start, 48L * 1024 * 1024)
            val cmd = "dd if=/proc/$pid/mem bs=1 skip=$start count=$size 2>/dev/null | grep -oba '$hex' | head -200"
            val (_, out) = sh(cmd)
            if (out.isBlank()) continue
            out.lineSequence().forEach { l ->
                val idx = l.substringBefore(":").toLongOrNull() ?: return@forEach
                result[start + idx] = value
            }
        }
        return result
    }

    fun startPhase1(valueInFF: Float): ScanResult {
        if (!granted()) return ScanResult(false, "Shizuku belum granted")
        if (!SafeMode.canPhase1()) return ScanResult(false, "Tunggu ${SafeMode.PHASE_JITTER_MIN_MS/1000}s antar phase")
        AntiForensic.bigPhaseJitter()
        AntiForensic.maybeClearPid()
        resetPidCache()
        val pid = findPid()
        if (pid < 0) return ScanResult(false, "FF tidak jalan")
        phase1 = scanValue(pid, valueInFF)
        SafeMode.markPhase1()
        if (phase1.isEmpty()) return ScanResult(false, "Fase 1: nilai $valueInFF tidak ditemukan")
        return ScanResult(true, "Fase 1 OK: ${phase1.size} kandidat dari nilai $valueInFF", phase1.keys.toList())
    }

    fun startPhase2(valueInFF: Float): ScanResult {
        if (!granted()) return ScanResult(false, "Shizuku belum granted")
        if (!SafeMode.canPhase2()) return ScanResult(false, "Tunggu ${SafeMode.PHASE_JITTER_MIN_MS/1000}s antar phase")
        AntiForensic.bigPhaseJitter()
        val pid = findPid()
        if (pid < 0) return ScanResult(false, "FF tidak jalan")
        phase2 = scanValue(pid, valueInFF)
        SafeMode.markPhase2()
        if (phase2.isEmpty()) return ScanResult(false, "Fase 2: nilai $valueInFF tidak ditemukan")
        return ScanResult(true, "Fase 2 OK: ${phase2.size} kandidat dari nilai $valueInFF", phase2.keys.toList())
    }

    fun intersect(): ScanResult {
        if (phase1.isEmpty() || phase2.isEmpty()) return ScanResult(false, "Jalankan Fase 1 dan Fase 2 dulu")
        val common = phase1.keys.intersect(phase2.keys).toList()
        if (common.isEmpty()) return ScanResult(false, "Tidak ada alamat yang cocok — pastikan ubah slider di FF sebelum Fase 2")
        return ScanResult(true, "Intersect: ${common.size} kandidat", common)
    }

    fun writeCandidatesHardened(candidates: List<Long>, sensi: Sensi): ApplyResult {
        if (!granted()) return ApplyResult(false, "Shizuku belum granted")
        if (!SafeMode.canApply()) {
            val s = (SafeMode.remainingApplyMs() / 1000).coerceAtLeast(1)
            return ApplyResult(false, "Rate limit: tunggu ${s}s sebelum apply lagi")
        }
        val (rangeOk, warn) = SafeMode.checkRange(sensi)
        if (!rangeOk) return ApplyResult(false, warn ?: "Range ditolak")
        val pid = findPid()
        if (pid < 0) return ApplyResult(false, "FF tidak jalan")
        if (candidates.isEmpty()) return ApplyResult(false, "Tidak ada kandidat untuk ditulis")
        var ok = 0
        for (addr in candidates) {
            if (WriteHelper.writeFloatHardened(pid, addr, sensi.x.toFloat())) ok++
            SafeMode.writeJitter()
            if (WriteHelper.writeFloatHardened(pid, addr + 4, sensi.y.toFloat())) ok++
            SafeMode.writeJitter()
        }
        SafeMode.markApply()
        val baseMsg = "Tulis $ok alamat (dari ${candidates.size} kandidat)."
        val fullMsg = if (warn != null) "$baseMsg $warn" else baseMsg
        return ApplyResult(ok > 0, fullMsg)
    }

    fun writeCandidates(candidates: List<Long>, sensi: Sensi): ApplyResult {
        if (!granted()) return ApplyResult(false, "Shizuku belum granted")
        val pid = findPid()
        if (pid < 0) return ApplyResult(false, "FF tidak jalan")
        if (candidates.isEmpty()) return ApplyResult(false, "Tidak ada kandidat untuk ditulis")
        var ok = 0
        for (addr in candidates) {
            if (writeFloatDirect(pid, addr, sensi.x.toFloat())) ok++
            if (writeFloatDirect(pid, addr + 4, sensi.y.toFloat())) ok++
        }
        return ApplyResult(ok > 0, "Tulis $ok alamat (dari ${candidates.size} kandidat).")
    }

    private fun writeFloatDirect(pid: Int, addr: Long, value: Float): Boolean {
        val hex = floatToHexLE(value)
        val py = "python3 -c \"import os; fd=os.open('/proc/$pid/mem', os.O_RDWR); os.pwrite(fd, bytes.fromhex('$hex'), $addr); os.close(fd)\""
        val (c1, _) = sh(py)
        if (c1 == 0) return true
        val cmd = "printf '$(echo '$hex' | sed 's/../\\\\x&/g')' | dd of=/proc/$pid/mem bs=1 seek=$addr conv=notrunc 2>/dev/null"
        val (c2, _) = sh(cmd)
        return c2 == 0
    }

    fun verify(addr: Long): Float? {
        val pid = findPid()
        if (pid < 0) return null
        val (_, hex) = sh("dd if=/proc/$pid/mem bs=1 skip=$addr count=4 2>/dev/null | xxd -p")
        return hexLEToFloat(hex)
    }

    fun clearScanner() {
        phase1 = emptyMap()
        phase2 = emptyMap()
    }

    fun debugDump(): String {
        if (!granted()) return "Shizuku belum granted"
        val pid = findPid()
        if (pid < 0) return "FF tidak jalan"
        val (_, maps) = sh("cat /proc/$pid/maps")
        val lines = maps.lineSequence()
            .filter { it.contains("libil2cpp") }
            .take(20)
            .toList()
            .joinToString("\n")
        return "PID=$pid\n$lines"
    }
}
