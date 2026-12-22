package com.lovematchai

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier

/**
 * Theme 1 owns the app-shell visual slots. The existing screen content and
 * navigation callbacks are passed through unchanged; only presentation
 * ownership is switched to this theme-specific renderer set.
 */
internal fun theme1LayoutDefinition() = ThemeLayoutDefinition(
    topBar = { existingContent ->
        Theme1TopBarLayout { existingContent() }
    },
    bottomNavigation = { existingContent ->
        Theme1BottomNavigationLayout { existingContent() }
    },
    backdrop = { _ ->
        ThemeAwareBackdrop(Modifier.fillMaxSize())
    }
)

@Composable
private fun Theme1TopBarLayout(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalContentColor provides WorldThemeState.definitionFor("theme1").palette.ink) {
        Box { content() }
    }
}

@Composable
private fun Theme1BottomNavigationLayout(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalContentColor provides WorldThemeState.definitionFor("theme1").palette.ink) {
        Box { content() }
    }
}
