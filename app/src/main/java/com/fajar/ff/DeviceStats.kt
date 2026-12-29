package com.fajar.ff

data class DeviceStats(
    val ramPct: Int,
    val ramTotalGb: Int,
    val storagePct: Int,
    val storageTotalGb: Int,
    val cpuGhz: String,
    val pingMs: Int,
    val model: String,
    val androidVersion: String
)
