package com.faizalandre.bantuit.model

data class AccessibilitySettings(
    val darkMode: Boolean = false,
    val largeText: Boolean = false,
    val highContrast: Boolean = false,
    val speechGuide: Boolean = false
)