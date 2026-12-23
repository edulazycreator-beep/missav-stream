package com.munawar.missavstream.data

import android.content.Context

object Prefs {
    private const val FILE = "settings"
    private const val KEY_BASE = "base_url"
    private const val KEY_THEME = "theme_mode"
    const val DEFAULT_BASE = "https://missav.ws"

    fun baseUrl(context: Context): String {
        val v = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getString(KEY_BASE, DEFAULT_BASE) ?: DEFAULT_BASE
        return v.trimEnd('/').ifBlank { DEFAULT_BASE }
    }

    fun setBaseUrl(context: Context, url: String) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putString(KEY_BASE, url.trim().trimEnd('/'))
            .apply()
    }

    /** "dark" (bawaan) atau "light". */
    fun themeMode(context: Context): String =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getString(KEY_THEME, "dark") ?: "dark"

    fun setThemeMode(context: Context, mode: String) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putString(KEY_THEME, mode)
            .apply()
    }
}
