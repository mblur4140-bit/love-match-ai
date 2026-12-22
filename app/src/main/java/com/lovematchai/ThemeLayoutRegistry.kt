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

    /** Returns the exact immutable definition owned by a theme, if registered. */
    fun definitionFor(themeId: String): ThemeLayoutDefinition? = definitions[themeId]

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
 * Process-local active catalog. Updates replace one immutable snapshot, so a
 * theme removal cannot mutate definitions belonging to any other theme.
 */
internal object ThemeLayoutCatalog {
    @Volatile
    private var registry: ThemeLayoutRegistry = ThemeLayoutRegistry.Empty

    @Synchronized
    fun register(themeId: String, definition: ThemeLayoutDefinition) {
        registry = registry.withTheme(themeId, definition)
    }

    @Synchronized
    fun unregister(themeId: String) {
        registry = registry.withoutTheme(themeId)
    }

    fun contains(themeId: String): Boolean = registry.containsTheme(themeId)

    @Composable
    fun renderTopBar(themeId: String, fallbackContent: @Composable () -> Unit) {
        registry.renderTopBar(themeId, fallbackContent)
    }

    @Composable
    fun renderBottomNavigation(themeId: String, fallbackContent: @Composable () -> Unit) {
        registry.renderBottomNavigation(themeId, fallbackContent)
    }

    @Composable
    fun renderBackdrop(themeId: String, fallbackContent: @Composable () -> Unit) {
        registry.renderBackdrop(themeId, fallbackContent)
    }
}

/** Shared app-shell top bar; each theme can own this slot independently. */
@Composable
internal fun ThemeTopBarRenderer(
    layoutId: String,
    fallbackContent: @Composable () -> Unit
) {
    ThemeLayoutCatalog.renderTopBar(layoutId, fallbackContent)
}

/** Shared app-shell navigation; destination callbacks remain owned by the caller. */
@Composable
internal fun ThemeBottomNavigationRenderer(
    layoutId: String,
    fallbackContent: @Composable () -> Unit
) {
    ThemeLayoutCatalog.renderBottomNavigation(layoutId, fallbackContent)
}

/** Shared backdrop boundary; a theme can replace its backdrop without changing others. */
@Composable
internal fun ThemeBackdropRenderer(
    layoutId: String,
    fallbackContent: @Composable () -> Unit
) {
    ThemeLayoutCatalog.renderBackdrop(layoutId, fallbackContent)
}
