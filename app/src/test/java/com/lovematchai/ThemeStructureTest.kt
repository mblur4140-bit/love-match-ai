package com.lovematchai

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class ThemeStructureTest {
    private fun order(vararg items: String) = JSONArray(items.toList())
    private fun manifest(id: String, structure: JSONObject = JSONObject()) = JSONObject()
        .put("id", id).put("display_name", id)
        .put("design_tokens", JSONObject().put("structure", structure))

    @Test fun oldManifestsKeepOriginalShellAndHomeOrder() {
        val pkg = ThemePackageParser.fromServerJson(JSONObject().put("id", "theme1"))!!
        assertEquals(ThemeStructure(), pkg.structure)
    }

    @Test fun remoteLayoutChangesPhysicalCompositionWithoutChangingFeatureSlots() {
        val reordered = listOf("title", "attendance", "profile", "world", "premium")
        val pkg = ThemePackageParser.fromServerJson(manifest("dashboard", JSONObject()
            .put("header", "stacked")
            .put("navigation", "grid")
            .put("home_order", JSONArray(reordered))
            .put("home_padding", 8)
            .put("home_spacing", 6)
            .put("backdrop_effect", "none")))!!
        assertEquals("stacked", pkg.structure.headerLayout)
        assertEquals("grid", pkg.structure.navigationLayout)
        assertEquals(8f, pkg.structure.homePadding, 0f)
        assertEquals(6f, pkg.structure.homeSpacing, 0f)
        assertEquals(reordered, pkg.structure.homeOrder)
        assertEquals(ThemeStructure.DEFAULT_HOME_ORDER.toSet(), reordered.toSet())
    }

    @Test fun manifestCannotRemoveDuplicateOrInventFeatureSlots() {
        listOf(
            order("profile", "title", "world", "attendance"),
            order("profile", "title", "world", "attendance", "attendance"),
            order("profile", "title", "world", "attendance", "admin")
        ).forEach {
            assertNull(ThemePackageParser.fromServerJson(manifest("theme2", JSONObject().put("home_order", it))))
        }
    }

    @Test fun unsupportedStructureAndUnsafeSpacingAreRejected() {
        assertNull(ThemePackageParser.fromServerJson(manifest("theme2", JSONObject().put("navigation", "script"))))
        assertNull(ThemePackageParser.fromServerJson(manifest("theme2", JSONObject().put("home_padding", 1000))))
        assertNull(ThemePackageParser.fromServerJson(manifest("theme2", JSONObject().put("home_order", "world"))))
    }

    @Test fun replacingThemeStructureCannotChangeOtherTheme() {
        val first = ThemePackageParser.fromServerJson(manifest("theme1"))!!
        val second = ThemePackageParser.fromServerJson(manifest("theme2", JSONObject().put("header", "stacked")))!!
        val registry = ThemePackageRegistry.Empty.withPackage(first).withPackage(second)
        val edited = registry.withPackage(second.copy(structure = ThemeStructure(navigationLayout = "grid")))
        assertSame(first, edited.packageFor("theme1"))
        assertSame(first, edited.withoutPackage("theme2").packageFor("theme1"))
        assertEquals("stacked", registry.packageFor("theme2")?.structure?.headerLayout)
        assertEquals("grid", edited.packageFor("theme2")?.structure?.navigationLayout)
    }

    @Test fun eachPackageResolvesOwnBackgroundAndNeverBorrowsAnother() {
        val first = ThemePackageDefinition("theme1", 1, "one", assets = mapOf(
            "home_background" to ThemeAssetReference("themes/theme1/a.webp", "image/webp")
        ))
        val second = ThemePackageDefinition("theme2", 1, "two", assets = mapOf(
            "scene" to ThemeAssetReference("themes/theme2/b.webp", "image/webp")
        ), layouts = mapOf("map" to ThemeLayoutReference("home", "scene")),
            scenes = mapOf("world" to ThemeSceneReference("map", "scene")))
        assertEquals("themes/theme1/a.webp", first.backgroundAssetFor("home")?.path)
        assertEquals("themes/theme2/b.webp", second.backgroundAssetFor("home")?.path)
        assertNull(second.backgroundAssetFor("screen"))
        assertNull(first.backgroundAssetFor("screen"))
    }

    @Test fun encodedTraversalAndQueriesAreRejected() {
        listOf("themes/theme1/%2e%2e/theme2/x.webp", "themes/theme1/x.webp?redirect=other").forEach {
            val json = manifest("theme1").put("assets", JSONObject().put("logo", it))
            assertNull(ThemePackageParser.fromServerJson(json))
        }
    }
}
