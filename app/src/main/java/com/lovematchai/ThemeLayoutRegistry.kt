package com.lovematchai

import androidx.compose.runtime.Composable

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
    // Every shipped theme owns an explicit layout namespace. A shared family is only
    // a temporary renderer implementation; it never shares identity or theme assets.
    private val registrations = listOf(
        "forest", "garden", "moon", "atelier", "afterglow", "pixel",
        "theme1", "starlight", "celestial"
    ).associateWith { id ->
        ThemeLayoutRenderer(
            layoutId = id,
            family = if (id == "theme1") ThemeLayoutRenderer.Family.THEME1
                else ThemeLayoutRenderer.Family.CLASSIC
        )
    }

    val registeredLayoutIds: Set<String> get() = registrations.keys

    fun resolve(layoutId: String): ThemeLayoutRenderer {
        val safeId = layoutId.trim().takeIf {
            it.matches(Regex("^[a-z0-9][a-z0-9_-]{1,63}$"))
        } ?: "forest"
        return registrations[safeId]
            ?: ThemeLayoutRenderer(safeId, ThemeLayoutRenderer.Family.CLASSIC)
    }

    /** Stable key for a genuinely dedicated home composition, independent of style tokens. */
    fun homeRendererId(layoutId: String): String = when (resolve(layoutId).layoutId) {
        "theme1" -> "theme1"
        "pixel" -> "pixel"
        "starlight" -> "starlight"
        "celestial" -> "celestial"
        "forest" -> "forest"
        "garden" -> "garden"
        "moon" -> "moon"
        "atelier" -> "atelier"
        "afterglow" -> "afterglow"
        else -> "world"
    }
}

/**
 * Home-screen renderer boundary. Theme-specific home layouts are supplied as
 * independent composable slots; shared navigation and business callbacks stay
 * owned by the app shell.
 */
@Composable
internal fun ThemeHomeRenderer(
    layoutId: String,
    theme1Content: @Composable () -> Unit,
    pixelContent: @Composable () -> Unit,
    starlightContent: @Composable () -> Unit,
    celestialContent: @Composable () -> Unit,
    forestContent: @Composable () -> Unit,
    gardenContent: @Composable () -> Unit,
    moonContent: @Composable () -> Unit,
    atelierContent: @Composable () -> Unit,
    afterglowContent: @Composable () -> Unit,
    fallbackContent: @Composable () -> Unit
) {
    when (ThemeLayoutRegistry.homeRendererId(layoutId)) {
        "theme1" -> theme1Content()
        "pixel" -> pixelContent()
        "starlight" -> starlightContent()
        "celestial" -> celestialContent()
        "forest" -> forestContent()
        "garden" -> gardenContent()
        "moon" -> moonContent()
        "atelier" -> atelierContent()
        "afterglow" -> afterglowContent()
        else -> fallbackContent()
    }
}

/**
 * Independent top-bar slot. The caller owns menu actions and session state;
 * each theme owns only its visual composition.
 */
@Composable
internal fun ThemeTopBarRenderer(
    layoutId: String,
    theme1Content: @Composable () -> Unit,
    fallbackContent: @Composable () -> Unit
) {
    if (ThemeLayoutRegistry.resolve(layoutId).isTheme1) {
        theme1Content()
    } else {
        fallbackContent()
    }
}

/**
 * Independent bottom-navigation slot. Routing is based only on stable theme
 * identity, never on mutable navigation style or palette tokens.
 */
@Composable
internal fun ThemeBottomNavigationRenderer(
    layoutId: String,
    theme1Content: @Composable () -> Unit,
    fallbackContent: @Composable () -> Unit
) {
    if (ThemeLayoutRegistry.resolve(layoutId).isTheme1) {
        theme1Content()
    } else {
        fallbackContent()
    }
}

/**
 * Independent backdrop slot so a theme can change its world/background without
 * affecting another theme's shell or content layout.
 */
@Composable
internal fun ThemeBackdropRenderer(
    layoutId: String,
    theme1Content: @Composable () -> Unit,
    fallbackContent: @Composable () -> Unit
) {
    if (ThemeLayoutRegistry.resolve(layoutId).isTheme1) {
        theme1Content()
    } else {
        fallbackContent()
    }
}
