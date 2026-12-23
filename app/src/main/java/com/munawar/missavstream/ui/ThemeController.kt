package com.munawar.missavstream.ui

import android.content.Context
import com.munawar.missavstream.data.Prefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Sumber tunggal mode tema: dibaca MainActivity, diubah dari Pengaturan. */
object ThemeController {
    private val _mode = MutableStateFlow(ThemeMode.Dark)
    val mode: StateFlow<ThemeMode> = _mode.asStateFlow()

    fun init(context: Context) {
        _mode.value = if (Prefs.themeMode(context) == "light") ThemeMode.Light else ThemeMode.Dark
    }

    fun set(context: Context, mode: ThemeMode) {
        _mode.value = mode
        Prefs.setThemeMode(context, if (mode == ThemeMode.Light) "light" else "dark")
    }

    fun toggle(context: Context) {
        set(context, if (_mode.value == ThemeMode.Dark) ThemeMode.Light else ThemeMode.Dark)
    }
}
