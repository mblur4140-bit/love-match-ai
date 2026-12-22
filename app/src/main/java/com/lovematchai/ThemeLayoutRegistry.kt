package com.lovematchai

import androidx.compose.runtime.Composable

/**
 * Shared layout boundary.
 *
 * Server theme IDs are retained as catalog metadata only. They must never select
 * a different screen composition; all members use the same application layout.
 */
internal data class ThemeLayoutRenderer(
    val layoutId: String,
    val family: Family
) {
    enum class Family { THEME1, CLASSIC }

    val isTheme1: Boolean get() = false
}

internal object ThemeLayoutRegistry {
    const val SHARED_LAYOUT_ID = "world"

    /** A single stable renderer identity, independent of server theme IDs. */
    val registeredLayoutIds: Set<String> get() = setOf(SHARED_LAYOUT_ID)

    fun resolve(layoutId: String): ThemeLayoutRenderer =
        ThemeLayoutRenderer(SHARED_LAYOUT_ID, ThemeLayoutRenderer.Family.CLASSIC)

    fun homeRendererId(layoutId: String): String = SHARED_LAYOUT_ID
}

/**
 * Compatibility boundary for the existing app shell.
 * Legacy slots remain in the signature temporarily so navigation callbacks and
 * business flows can be preserved while the shell is simplified in later steps.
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
    fallbackContent()
}

/** Shared app-shell top bar; legacy content slots are retained during migration. */
@Composable
internal fun ThemeTopBarRenderer(
    layoutId: String,
    theme1Content: @Composable () -> Unit,
    fallbackContent: @Composable () -> Unit
) {
    fallbackContent()
}

/** Shared app-shell navigation; destination callbacks remain owned by the caller. */
@Composable
internal fun ThemeBottomNavigationRenderer(
    layoutId: String,
    theme1Content: @Composable () -> Unit,
    fallbackContent: @Composable () -> Unit
) {
    fallbackContent()
}

/** Shared backdrop boundary; legacy theme-specific backdrop slots are not selected. */
@Composable
internal fun ThemeBackdropRenderer(
    layoutId: String,
    theme1Content: @Composable () -> Unit,
    fallbackContent: @Composable () -> Unit
) {
    fallbackContent()
}
