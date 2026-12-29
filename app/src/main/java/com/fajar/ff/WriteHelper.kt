package com.fajar.ff

import kotlin.random.Random

object WriteHelper {
    fun writeFloatHardened(pid: Int, addr: Long, value: Float): Boolean {
        val hex = floatToHexLE(value)
        val methods = listOf(
            "python3 -c \"import os; fd=os.open('/proc/$pid/mem', os.O_RDWR); os.pwrite(fd, bytes.fromhex('$hex'), $addr); os.close(fd)\"",
            "printf '$(echo '$hex' | sed 's/../\\\\x&/g')' | dd of=/proc/$pid/mem bs=1 seek=$addr conv=notrunc 2>/dev/null",
            "echo '$hex' | xxd -r -p | dd of=/proc/$pid/mem bs=4 seek=$(( $addr / 4 )) conv=notrunc 2>/dev/null"
        )
        val order = methods.shuffled(Random(System.nanoTime()))
        for (cmd in order) {
            val (code, _) = ShizukuBridge.runShell(cmd)
            if (code == 0) return true
        }
        return false
    }

    private fun floatToHexLE(f: Float): String {
        val bits = java.lang.Float.floatToRawIntBits(f)
        return "%02x%02x%02x%02x".format(
            bits and 0xFF,
            (bits shr 8) and 0xFF,
            (bits shr 16) and 0xFF,
            (bits shr 24) and 0xFF
        )
    }
}
