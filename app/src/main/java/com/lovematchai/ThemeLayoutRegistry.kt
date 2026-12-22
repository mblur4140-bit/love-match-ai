package com.lovematchai

import androidx.compose.runtime.Composable

/** Shared app-shell top bar; legacy content slots are retained during migration. */
@Composable
internal fun ThemeTopBarRenderer(
    layoutId: String,
    fallbackContent: @Composable () -> Unit
) {
    fallbackContent()
}

/** Shared app-shell navigation; destination callbacks remain owned by the caller. */
@Composable
internal fun ThemeBottomNavigationRenderer(
    layoutId: String,
    fallbackContent: @Composable () -> Unit
) {
    fallbackContent()
}

/** Shared backdrop boundary; legacy theme-specific backdrop slots are not selected. */
@Composable
internal fun ThemeBackdropRenderer(
    layoutId: String,
    fallbackContent: @Composable () -> Unit
) {
    fallbackContent()
}
