package com.lovematchai.theme2

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key

/**
 * Hosts existing feature content through injected renderers.
 * Authorization must also remain enforced by the underlying feature.
 */
@Composable
internal fun Theme2FeatureHost(
    route: Theme2Route,
    romanceEnabled: Boolean,
    premiumEnabled: Boolean,
    isAdmin: Boolean,
    screens: Map<Theme2Route, @Composable () -> Unit>,
    unavailable: @Composable () -> Unit
) {
    val renderer = screens[route]
    key(route) {
        if (route.isVisible(romanceEnabled, premiumEnabled, isAdmin) && renderer != null) {
            renderer()
        } else {
            unavailable()
        }
    }
}
