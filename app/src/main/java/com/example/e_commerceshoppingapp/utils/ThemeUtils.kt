package com.example.e_commerceshoppingapp.utils

import androidx.appcompat.app.AppCompatDelegate

object ThemeUtils {
    fun applyDarkMode(enabled: Boolean) {
        AppCompatDelegate.setDefaultNightMode(
            if (enabled) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}
