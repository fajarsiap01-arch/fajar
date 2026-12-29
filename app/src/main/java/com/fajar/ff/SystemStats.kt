package com.fajar.ff

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import java.io.File
import java.io.FileFilter
import java.net.InetSocketAddress
import java.net.Socket
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.ceil

object SystemStats {
    private const val GB = 1_000_000_000.0
    private const val GIB = 1_073_741_824.0

    fun collect(ctx: Context): DeviceStats {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
        val ramPct = if (mi.totalMem > 0) (((mi.totalMem - mi.availMem) * 100) / mi.totalMem).toInt() else 0

        val st = StatFs(Environment.getDataDirectory().path)
        val storagePct = if (st.totalBytes > 0) (((st.totalBytes - st.availableBytes) * 100) / st.totalBytes).toInt() else 0

        return DeviceStats(
            ramPct = ramPct,
            ramTotalGb = ceil(mi.totalMem / GIB).toInt(),
            storagePct = storagePct,
            storageTotalGb = ceil(st.totalBytes / GB).toInt(),
            cpuGhz = maxCpuGhz(),
            pingMs = pingMs(),
            model = Build.MODEL ?: "Unknown",
            androidVersion = Build.VERSION.RELEASE ?: "?"
        )
    }

    private fun maxCpuGhz(): String {
        var maxKhz = 0L
        try {
            val cpus = File("/sys/devices/system/cpu")
                .listFiles(FileFilter { it.name.matches(Regex("cpu[0-9]+")) }) ?: emptyArray()
            for (c in cpus) {
                val f = File(c, "cpufreq/cpuinfo_max_freq")
                if (f.canRead()) {
                    val v = f.readText().trim().toLongOrNull() ?: 0L
                    if (v > maxKhz) maxKhz = v
                }
            }
        } catch (e: Exception) {
            // device blocks sysfs access; fall through to "--"
        }
        return if (maxKhz > 0) String.format(Locale.US, "%.1f", maxKhz / 1_000_000.0) else "--"
    }

    // Ping dijalankan di thread terpisah (network di main thread dilarang Android),
    // main thread menunggu maksimal ~1 detik.
    private fun pingMs(): Int {
        val result = AtomicInteger(-1)
        val t = Thread {
            try {
                val t0 = System.nanoTime()
                Socket().use { it.connect(InetSocketAddress("1.1.1.1", 443), 800) }
                result.set(((System.nanoTime() - t0) / 1_000_000).toInt())
            } catch (e: Exception) {
                result.set(-1)
            }
        }
        t.start()
        try { t.join(1000) } catch (e: InterruptedException) { /* ignore */ }
        return result.get()
    }
}
