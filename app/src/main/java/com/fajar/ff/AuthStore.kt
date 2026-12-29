package com.fajar.ff

import android.content.Context

object AuthStore {
    private const val PREF = "fajar_ff_auth"
    private const val DEFAULT_USER = "fajar"
    private const val DEFAULT_PASS = "fajar123"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREF, 0)

    fun currentUser(ctx: Context): String? = prefs(ctx).getString("user", null)

    // Remember me beneran expire: kalau remember=false, sesi dianggap tidak login.
    fun isLoggedIn(ctx: Context): Boolean {
        val p = prefs(ctx)
        val user = p.getString("user", null)
        val remember = p.getBoolean("remember", false)
        return !user.isNullOrBlank() && remember
    }

    fun login(ctx: Context, user: String, pass: String, remember: Boolean): Boolean {
        val u = user.trim()
        if (u != DEFAULT_USER || pass != DEFAULT_PASS) return false
        prefs(ctx).edit().apply {
            putString("user", u)
            putBoolean("remember", remember)
        }.apply()
        return true
    }

    fun logout(ctx: Context) {
        prefs(ctx).edit().remove("user").remove("remember").apply()
    }
}
