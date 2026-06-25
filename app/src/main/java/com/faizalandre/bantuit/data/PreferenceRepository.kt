package com.faizalandre.bantuit.data

import android.content.Context
import com.faizalandre.bantuit.model.AccessibilitySettings

class PreferenceRepository(context: Context) {

    private val prefs = context.getSharedPreferences(
        "bantuit_accessibility",
        Context.MODE_PRIVATE
    )

    fun getSettings(): AccessibilitySettings {
        return AccessibilitySettings(
            darkMode = prefs.getBoolean("darkMode", false),
            largeText = prefs.getBoolean("largeText", false),
            highContrast = prefs.getBoolean("highContrast", false),
            speechGuide = prefs.getBoolean("speechGuide", false)
        )
    }

    fun saveSettings(settings: AccessibilitySettings) {
        prefs.edit()
            .putBoolean("darkMode", settings.darkMode)
            .putBoolean("largeText", settings.largeText)
            .putBoolean("highContrast", settings.highContrast)
            .putBoolean("speechGuide", settings.speechGuide)
            .apply()
    }
}