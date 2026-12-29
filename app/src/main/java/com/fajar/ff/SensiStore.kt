package com.fajar.ff

import android.content.Context

object SensiStore {
    private const val PREF = "fajar_ff_sensi"
    const val MIN = 0
    const val MAX = 200

    fun load(ctx: Context): Sensi {
        val p = ctx.getSharedPreferences(PREF, 0)
        return Sensi(
            x = p.getInt("x", 100).coerceIn(MIN, MAX),
            y = p.getInt("y", 100).coerceIn(MIN, MAX)
        )
    }

    fun save(ctx: Context, s: Sensi) {
        ctx.getSharedPreferences(PREF, 0).edit()
            .putInt("x", s.x.coerceIn(MIN, MAX))
            .putInt("y", s.y.coerceIn(MIN, MAX))
            .apply()
    }
}
