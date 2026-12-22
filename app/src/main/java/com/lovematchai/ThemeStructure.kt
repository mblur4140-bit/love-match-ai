package com.lovematchai

import org.json.JSONObject

/**
 * Declarative layout policy. A theme can compose the existing feature slots
 * in a different order and container without access to their business logic.
 * Every required host slot must occur exactly once.
 */
internal data class ThemeStructure(
    val headerLayout: String = "inline",
    val navigationLayout: String = "horizontal",
    val homeOrder: List<String> = DEFAULT_HOME_ORDER,
    val homeSpacing: Float = 0f,
    val homePadding: Float = 0f,
    val backdropEffect: String = "default",
    val headerTitle: String? = null,
    val headerSubtitle: String? = null,
    val headerSymbol: String? = null
) {
    init {
        require(headerLayout in setOf("inline", "stacked")) { "Unsupported header layout" }
        require(navigationLayout in setOf("horizontal", "grid")) { "Unsupported navigation layout" }
        require(homeOrder.size == DEFAULT_HOME_ORDER.size && homeOrder.toSet() == DEFAULT_HOME_ORDER.toSet()) {
            "Home must contain every host slot exactly once"
        }
        require(homeSpacing.isFinite() && homeSpacing in 0f..16f) { "Invalid home spacing" }
        require(homePadding.isFinite() && homePadding in 0f..24f) { "Invalid home padding" }
        require(backdropEffect in setOf("default", "none", "fireflies")) { "Unsupported backdrop effect" }
        require(headerTitle == null || headerTitle.isNotBlank() && headerTitle.length <= 40) { "Invalid header title" }
        require(headerSubtitle == null || headerSubtitle.isNotBlank() && headerSubtitle.length <= 80) { "Invalid header subtitle" }
        require(headerSymbol == null || headerSymbol.isNotBlank() && headerSymbol.length <= 8) { "Invalid header symbol" }
    }

    companion object {
        val DEFAULT_HOME_ORDER = listOf("profile", "title", "world", "attendance", "premium")

        fun fromJson(json: JSONObject?): ThemeStructure {
            if (json == null) return ThemeStructure()
            for (key in json.keys()) {
                require(key in setOf("header", "navigation", "home_order", "home_spacing", "home_padding", "backdrop_effect", "header_title", "header_subtitle", "header_symbol")) {
                    "Unknown layout property: $key"
                }
            }
            val order = if (json.has("home_order")) {
                val array = json.getJSONArray("home_order")
                List(array.length()) { array.getString(it) }
            } else DEFAULT_HOME_ORDER
            return ThemeStructure(
                headerLayout = if (json.has("header")) json.getString("header") else "inline",
                navigationLayout = if (json.has("navigation")) json.getString("navigation") else "horizontal",
                homeOrder = order,
                homeSpacing = if (json.has("home_spacing")) json.getDouble("home_spacing").toFloat() else 0f,
                homePadding = if (json.has("home_padding")) json.getDouble("home_padding").toFloat() else 0f,
                backdropEffect = if (json.has("backdrop_effect")) json.getString("backdrop_effect") else "default",
                headerTitle = if (json.has("header_title")) json.getString("header_title") else null,
                headerSubtitle = if (json.has("header_subtitle")) json.getString("header_subtitle") else null,
                headerSymbol = if (json.has("header_symbol")) json.getString("header_symbol") else null
            )
        }
    }
}

internal fun ThemePackageDefinition.backgroundAssetFor(screen: String): ThemeAssetReference? {
    val scene = scenes[screen] ?: if (screen == "home") scenes["world"] else null
    val sceneLayout = scene?.let { layouts[it.layoutKey] }
    val keys = listOfNotNull(
        scene?.backgroundAssetKey,
        sceneLayout?.assetKey,
        layouts[screen]?.assetKey,
        if (screen == "home") "home_background" else "screen_background",
        if (screen != "home") scenes["screen"]?.backgroundAssetKey else null
    )
    return keys.firstNotNullOfOrNull { key ->
        assets[key]?.takeIf { it.contentType.startsWith("image/") }
    }
}


/** Stable presentation keys, not navigable destinations. The host owns all routes. */
internal fun themeScreenKey(tab: Int): String = when (tab) {
    0 -> "home"
    1 -> "assessment"
    2 -> "compatibility"
    3 -> "profile"
    4 -> "support"
    5 -> "announcements"
    6 -> "premium"
    7 -> "admin"
    8 -> "guess_other"
    9 -> "attendance"
    10 -> "notes"
    11 -> "reports"
    12 -> "relationship_quest"
    13 -> "romance_garden"
    14 -> "friends"
    15 -> "discovery"
    16 -> "settings"
    17 -> "journal"
    18 -> "training"
    19 -> "romance_story"
    Theme2Routes.SELF -> "self_discovery"
    Theme2Routes.POINTS -> "points"
    Theme2Routes.INNER -> "inner_mind"
    Theme2Routes.PAIR -> "pair_landing"
    Theme2Routes.MORE -> "feature_directory"
    Theme2Routes.ROMANCE -> "romance_landing"
    Theme2Routes.RECORDS -> "records_landing"
    Theme2Routes.TRAINING -> "training_landing"
    Theme2Routes.TALK -> "training_talk"
    Theme2Routes.CHAT -> "training_chat"
    Theme2Routes.STORY -> "training_story"
    Theme2Routes.GROWTH -> "training_growth"
    Theme2Routes.TITLES -> "record_titles"
    Theme2Routes.APPEARANCE -> "record_appearance"
    else -> "profile"
}
