package com.fajar.ff

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

object OverlayPrefs {
    private const val PREF = "fajar_ff_overlay"
    private fun p(ctx: Context) = ctx.getSharedPreferences(PREF, 0)

    var isRunning = false
    var buttonX by androidx.compose.runtime.mutableIntStateOf(0)
    var buttonY by androidx.compose.runtime.mutableIntStateOf(0)
    var panelOpen by androidx.compose.runtime.mutableStateOf(false)

    fun saveButton(ctx: Context, x: Int, y: Int) {
        p(ctx).edit().putInt("bx", x).putInt("by", y).apply()
    }
    fun loadButton(ctx: Context): Pair<Int, Int> {
        val pr = p(ctx)
        return pr.getInt("bx", 200) to pr.getInt("by", 400)
    }
}