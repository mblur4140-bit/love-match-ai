package com.lovematchai

import androidx.compose.runtime.Composable

/**
 * Immutable registry of theme-owned layout renderers.
 *
 * Each theme id owns its own definition. Creating a registry without one theme
 * returns a new registry and leaves every other theme definition untouched.
 * Shared app features and navigation callbacks remain outside this registry.
 */
internal class ThemeLayoutRegistry private constructor(
    private val definitions: Map<String, ThemeLayoutDefinition>
) {
    fun withTheme(themeId: String, definition: ThemeLayoutDefinition): ThemeLayoutRegistry {
        require(themeId.isNotBlank()) { "themeId must not be blank" }
        return ThemeLayoutRegistry(definitions + (themeId to definition))
    }

    fun withoutTheme(themeId: String): ThemeLayoutRegistry =
        ThemeLayoutRegistry(definitions - themeId)

    fun containsTheme(themeId: String): Boolean = definitions.containsKey(themeId)

    @Composable
    fun renderTopBar(themeId: String, fallbackContent: @Composable () -> Unit) {
        val renderer = definitions[themeId]?.topBar
        if (renderer == null) fallbackContent() else renderer(fallbackContent)
    }

    @Composable
    fun renderBottomNavigation(themeId: String, fallbackContent: @Composable () -> Unit) {
        val renderer = definitions[themeId]?.bottomNavigation
        if (renderer == null) fallbackContent() else renderer(fallbackContent)
    }

    @Composable
    fun renderBackdrop(themeId: String, fallbackContent: @Composable () -> Unit) {
        val renderer = definitions[themeId]?.backdrop
        if (renderer == null) fallbackContent() else renderer(fallbackContent)
    }

    companion object {
        val Empty = ThemeLayoutRegistry(emptyMap())
    }
}

/**
 * A theme may replace only the visual slots it owns. Missing slots always use
 * the caller's existing implementation, preserving the current screen flow.
 */
internal data class ThemeLayoutDefinition(
    val topBar: (@Composable (fallbackContent: @Composable () -> Unit) -> Unit)? = null,
    val bottomNavigation: (@Composable (fallbackContent: @Composable () -> Unit) -> Unit)? = null,
    val backdrop: (@Composable (fallbackContent: @Composable () -> Unit) -> Unit)? = null
)

/**
 * The active catalog starts empty during migration. Existing layouts therefore
 * remain the fallback until a theme is explicitly registered.
 */
private val ActiveThemeLayouts = ThemeLayoutRegistry.Empty

/** Shared app-shell top bar; each theme can own this slot independently. */
@Composable
internal fun ThemeTopBarRenderer(
    layoutId: String,
    fallbackContent: @Composable () -> Unit
) {
    ActiveThemeLayouts.renderTopBar(layoutId, fallbackContent)
}

/** Shared app-shell navigation; destination callbacks remain owned by the caller. */
@Composable
internal fun ThemeBottomNavigationRenderer(
    layoutId: String,
    fallbackContent: @Composable () -> Unit
) {
    ActiveThemeLayouts.renderBottomNavigation(layoutId, fallbackContent)
}

/** Shared backdrop boundary; a theme can replace its backdrop without changing others. */
@Composable
internal fun ThemeBackdropRenderer(
    layoutId: String,
    fallbackContent: @Composable () -> Unit
) {
    ActiveThemeLayouts.renderBackdrop(layoutId, fallbackContent)
}
