// App page: 관리자 검사 노출 설정, 홈, 검사 허브
package com.lovematchai

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Visibility is independent of clinical readiness and existing assessment data. */
internal data class AssessmentVisibility(val visible: Set<Int>, val featured: List<Int>) {
    val requiredFeaturedCount get() = minOf(4, visible.size)
    val canSave get() = visible.all { it in Theme2Routes.assessmentRoutes } &&
        featured.size == requiredFeaturedCount && featured.distinct().size == featured.size &&
        featured.all { it in visible }

    fun setVisible(route: Int, enabled: Boolean): AssessmentVisibility {
        if (route !in Theme2Routes.assessmentRoutes) return this
        return if (enabled) copy(visible = visible + route)
        else copy(visible = visible - route, featured = featured.filterNot { it == route })
    }
    fun toggleFeatured(route: Int): AssessmentVisibility = when {
        route in featured -> copy(featured = featured.filterNot { it == route })
        route in visible && featured.size < 4 -> copy(featured = featured + route)
        else -> this
    }
    fun moveFeatured(route: Int, offset: Int): AssessmentVisibility {
        val from = featured.indexOf(route)
        val to = from + offset
        if (from < 0 || to !in featured.indices) return this
        val next = featured.toMutableList()
        next.add(to, next.removeAt(from))
        return copy(featured = next)
    }
    fun categories(): List<Pair<String, List<Int>>> = Theme2Routes.testCategoryRoutes.mapNotNull { (title, routes) ->
        val shown = routes.filter { it in visible }
        if (shown.isEmpty()) null else title to shown
    }
    companion object {
        val empty = AssessmentVisibility(emptySet(), emptyList())
        val defaults get() = AssessmentVisibility(Theme2Routes.assessmentRoutes,
            listOf(Theme2Routes.NBTI_TEST, Theme2Routes.ADHD_TEST, 118, Theme2Routes.BPD_TEST))

        fun fromJson(json: JSONObject): AssessmentVisibility {
            fun read(key: String): List<Int> {
                val array = json.getJSONArray(key)
                return (0 until array.length()).map { array.getInt(it) }
            }
            val visible = read("visible")
            require(visible.size == visible.distinct().size)
            return AssessmentVisibility(visible.toSet(), read("featured")).also { require(it.canSave) }
        }
    }
    fun toJson(): JSONObject = JSONObject()
        .put("visible", JSONArray(visible.sorted()))
        .put("featured", JSONArray(featured))
}

internal object AssessmentVisibilityCache {
    private fun prefs(context: Context, baseUrl: String) =
        context.getSharedPreferences("assessment_visibility_v1_" + baseUrl.trimEnd('/').hashCode(), Context.MODE_PRIVATE)

    fun load(context: Context, baseUrl: String): AssessmentVisibility? = runCatching {
        prefs(context, baseUrl).getString("settings", null)?.let { AssessmentVisibility.fromJson(JSONObject(it)) }
    }.getOrNull()

    fun save(context: Context, baseUrl: String, settings: AssessmentVisibility) {
        if (settings.canSave) prefs(context, baseUrl).edit().putString("settings", settings.toJson().toString()).apply()
    }
}

internal data class AssessmentMenuEntry(val route: Int, val title: String, val description: String, val art: String) {
    val draft get() = route in Theme2Routes.draftRoutes
    val featuredTitle get() = when (route) {
        Theme2Routes.NBTI_TEST -> "NBTI"
        Theme2Routes.ADHD_TEST -> "ADHD"
        118 -> "우울감 검사"
        else -> title
    }
}

/** All 21 labels/actions use one catalog in the home, hub and admin. */
internal object AssessmentMenuCatalog {
    private val descriptions = mapOf(
        118 to "기분과 의욕, 일상 활력", 119 to "걱정과 긴장", 120 to "반복되는 생각과 행동",
        121 to "사람들 앞에서 느끼는 부담", 122 to "가까운 관계에서 느끼는 거리와 편안함",
        123 to "자기 평가와 자기 존중", 124 to "부담감과 대처", 125 to "소진감과 회복",
        126 to "수면의 질과 리듬", 127 to "음주와 생활 영향", 128 to "식습관과 생활 영향",
        129 to "갑작스러운 불안 반응", 130 to "힘든 경험 이후의 반응", 131 to "기분과 에너지 변화",
        132 to "감정과 관계 반응", 133 to "감정을 전하는 방식", 134 to "관점과 마음 이해",
        135 to "감각과 소통"
    )
    fun entry(route: Int): AssessmentMenuEntry = when (route) {
        Theme2Routes.NBTI_TEST -> AssessmentMenuEntry(route, "NBTI 성향 검사", "나의 성격과 선택", "nbti")
        Theme2Routes.ADHD_TEST -> AssessmentMenuEntry(route, "ADHD 성향 체크", "주의력과 실행 습관", "adhd")
        Theme2Routes.PSYCHOPATHY_TEST -> AssessmentMenuEntry(route, "사이코패스 관련 성향", "대인관계와 감정 반응", assessmentArt(route))
        else -> requireNotNull(DraftAssessmentBank.byRoute(route)).let {
            AssessmentMenuEntry(route, it.title, descriptions.getValue(route), assessmentArt(route))
        }
    }
}
