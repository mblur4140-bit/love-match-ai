package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SharedDesignSystemTest {
    @Test
    fun applicationUsesOneStableBuiltInDesign() {
        assertEquals("forest", WorldThemeState.selectedId)
        assertEquals("world", WorldThemeState.layoutId)
        assertEquals("classic", WorldThemeState.shellStyle)
        assertEquals("standard", WorldThemeState.navigationStyle)
        assertFalse(WorldThemeState.isEditorialShell)
        assertEquals(34f, WorldThemeState.definition.typography.display)
        assertEquals(20f, WorldThemeState.definition.spacing.screen)
        assertEquals(20f, WorldThemeState.definition.corners.card)
    }
}
