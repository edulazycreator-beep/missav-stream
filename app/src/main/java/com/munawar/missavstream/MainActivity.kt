package com.munawar.missavstream

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.munawar.missavstream.ui.AppNav
import com.munawar.missavstream.ui.AppTheme
import com.munawar.missavstream.ui.ThemeController
import com.munawar.missavstream.ui.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemeController.init(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            val mode by ThemeController.mode.collectAsState()
            // Bilah sistem mengikuti tema: terang = ikon gelap.
            enableEdgeToEdge(
                statusBarStyle = if (mode == ThemeMode.Dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                },
                navigationBarStyle = if (mode == ThemeMode.Dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
            )
            AppTheme(mode = mode) {
                AppNav()
            }
        }
    }
}
