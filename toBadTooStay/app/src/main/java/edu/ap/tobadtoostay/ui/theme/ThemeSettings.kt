package edu.ap.tobadtoostay.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Remembers the dark mode choice. Until the user chooses, the phone setting is used.
object ThemeSettings {
    private const val PREFS_NAME = "theme_settings"
    private const val KEY_DARK = "dark_mode"

    // null means: no choice yet
    private var darkChoice by mutableStateOf<Boolean?>(null)
    private var isLoaded = false

    fun isDark(context: Context, systemIsDark: Boolean): Boolean {
        if (!isLoaded) {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            darkChoice = if (prefs.contains(KEY_DARK)) prefs.getBoolean(KEY_DARK, false) else null
            isLoaded = true
        }
        return darkChoice ?: systemIsDark
    }

    fun setDark(context: Context, dark: Boolean) {
        darkChoice = dark
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DARK, dark)
            .apply()
    }
}
