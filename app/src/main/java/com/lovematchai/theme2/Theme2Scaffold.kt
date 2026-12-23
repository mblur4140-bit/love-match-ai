package com.lovematchai.theme2

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Independent presentation entry point. The host owns navigation and business state.
 * Not registered as an active theme until the approved artwork and routes are wired.
 */
@Composable
internal fun Theme2Scaffold(
    destinations: List<Theme2Destination>,
    selectedId: String,
    onNavigate: (String) -> Unit,
    background: @Composable () -> Unit,
    navigationBackground: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    require(destinations.size == 4)
    require(destinations.map { it.id }.distinct().size == destinations.size)
    Box(Modifier.fillMaxSize()) {
        background()
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
            Box(Modifier.fillMaxWidth().heightIn(min = 64.dp)) {
                navigationBackground()
                NavigationBar(containerColor = androidx.compose.ui.graphics.Color.Transparent) {
                    destinations.forEach { destination ->
                        NavigationBarItem(
                            selected = selectedId == destination.id,
                            onClick = { onNavigate(destination.id) },
                            icon = destination.icon,
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        }
    }
}

internal data class Theme2Destination(
    val id: String,
    val label: String,
    val icon: @Composable () -> Unit
)
