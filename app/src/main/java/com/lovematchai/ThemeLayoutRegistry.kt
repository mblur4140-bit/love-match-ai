package com.lovematchai

/**
 * Stable routing contract between a theme identity and its screen layout.
 *
 * Renderer selection is intentionally independent from palette, shell, style,
 * typography, and other remotely editable presentation tokens. Each theme ID
 * owns a namespace; a theme without a dedicated renderer stays on the isolated
 * classic fallback until its own renderer is registered.
 */
internal data class ThemeLayoutRenderer(
    val layoutId: String,
    val family: Family
) {
    enum class Family { THEME1, CLASSIC }

    val isTheme1: Boolean get() = family == Family.THEME1
}

internal object ThemeLayoutRegistry {
    private val registrations = mapOf(
        "theme1" to ThemeLayoutRenderer("theme1", ThemeLayoutRenderer.Family.THEME1)
    )

    fun resolve(layoutId: String): ThemeLayoutRenderer {
        val safeId = layoutId.trim().takeIf {
            it.matches(Regex("^[a-z0-9][a-z0-9_-]{1,63}$"))
        } ?: "forest"
        return registrations[safeId]
            ?: ThemeLayoutRenderer(safeId, ThemeLayoutRenderer.Family.CLASSIC)
    }
}
