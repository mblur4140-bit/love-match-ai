package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.json.JSONObject

class ThemeLayoutIsolationTest {
    @Test
    fun applicationUsesOneStableBuiltInDesign() {
        assertEquals("forest", WorldThemeState.selectedId)
        assertEquals("world", WorldThemeState.layoutId)
        assertEquals("classic", WorldThemeState.shellStyle)
        assertEquals("standard", WorldThemeState.navigationStyle)
        assertFalse(WorldThemeState.isEditorialShell)
    }

    @Test
    fun remoteThemeUpdatesCannotChangeTheSharedRuntimeDesign() {
        val paletteBefore = WorldThemeState.palette
        WorldThemeState.update(
            "celestial",
            JSONObject().put("presentation", JSONObject().put("shell", "editorial")),
            JSONObject().put("home_background", "themes/celestial/home.jpg"),
            99L
        )

        assertEquals("forest", WorldThemeState.selectedId)
        assertEquals("world", WorldThemeState.layoutId)
        assertEquals(paletteBefore, WorldThemeState.palette)
        assertFalse(WorldThemeState.isEditorialShell)
        assertNull(WorldThemeState.asset("home_background"))
    }
}
