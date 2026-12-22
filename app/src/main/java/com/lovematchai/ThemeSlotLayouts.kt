package com.lovematchai

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val LocalThemeScreenKey = staticCompositionLocalOf { "screen" }

/**
 * The theme chooses physical layout; the host supplies all functionality.
 * Layout variants never filter, add, or replace routes or actions.
 */
@Composable
internal fun ThemeHeaderSlots(
    structure: ThemeStructure,
    modifier: Modifier,
    brand: @Composable () -> Unit,
    shortcuts: @Composable () -> Unit,
    controls: @Composable () -> Unit
) {
    if (structure.headerLayout == "stacked" && LocalConfiguration.current.screenHeightDp >= 600) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { brand() }
                controls()
            }
            Box(Modifier.fillMaxWidth()) { shortcuts() }
        }
    } else {
        Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1.2f)) { brand() }
            Box(Modifier.weight(.8f)) { shortcuts() }
            controls()
        }
    }
}

@Composable
internal fun <T> ThemeNavigationSlots(
    structure: ThemeStructure,
    destinations: List<T>,
    horizontalPadding: Dp,
    verticalPadding: Dp,
    content: @Composable (T) -> Unit
) {
    val rows = if (structure.navigationLayout == "grid" && LocalConfiguration.current.screenHeightDp >= 600) destinations.chunked(3) else listOf(destinations)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = horizontalPadding, vertical = verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        rows.forEach { row ->
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                row.forEach { destination ->
                    key(destination) { content(destination) }
                }
            }
        }
    }
}
