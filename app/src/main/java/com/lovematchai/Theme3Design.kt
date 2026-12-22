package com.lovematchai

import androidx.compose.ui.graphics.Color

/**
 * Independent visual identity for Theme 3.
 * Theme 3 deliberately has its own slot check and palette; it never changes
 * Theme2Design or aliases the Theme 2 slot.
 */
internal object Theme3Design {
    const val ID = "theme3"
    val active: Boolean get() = WorldThemeState.selectedId == ID

    val midnight = Color(0xFF18285F)
    val cream = Color(0xFFFFF3DB)
    val gold = Color(0xFFF8D36F)
    val palette = WorldPalette(
        primary = Color(0xFF6754B5), primaryDark = Color(0xFF322D70),
        primarySoft = Color(0xFFE8DFFF), secondary = Color(0xFFE8B855),
        secondaryInk = Color(0xFF62411C), background = Color(0xFFFFF5E9),
        surface = Color(0xFFFFFBF3), surfaceSoft = Color(0xFFF5E7F5),
        ink = Color(0xFF30284F), muted = Color(0xFF635A76),
        outline = Color(0xFFE5C593)
    )
}
