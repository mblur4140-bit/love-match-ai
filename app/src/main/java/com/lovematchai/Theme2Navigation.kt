package com.lovematchai

import androidx.compose.runtime.*

/** Theme-local internal page back actions. The host owns the outer feature route. */
internal class Theme2BackRegistry {
    private val handlers = LinkedHashMap<Any, () -> Unit>()
    fun register(owner: Any, handler: () -> Unit) { handlers[owner] = handler }
    fun remove(owner: Any) { handlers.remove(owner) }
    fun dispatch(): Boolean {
        val handler = handlers.values.lastOrNull() ?: return false
        handler()
        return true
    }
}
internal val LocalTheme2BackRegistry = staticCompositionLocalOf<Theme2BackRegistry?> { null }

@Composable
internal fun Theme2InterceptBack(enabled: Boolean, onBack: () -> Unit) {
    val registry = LocalTheme2BackRegistry.current
    val owner = remember { Any() }
    val current by rememberUpdatedState(onBack)
    DisposableEffect(registry, enabled, owner) {
        if (enabled) registry?.register(owner) { current() }
        onDispose { registry?.remove(owner) }
    }
}
