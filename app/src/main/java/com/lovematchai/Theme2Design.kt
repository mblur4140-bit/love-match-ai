package com.lovematchai

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Native visual identity for the sole supported product theme, Theme 2.
 * Its art, navigation and UI are the canonical app presentation.
 */
internal object Theme2Design {
    // This is the persisted slot ID returned by get_world_theme_render_id; do not alias it.
    const val ID = "theme2"
    const val BRAND_NAME = "NBTI 종합심리검사"
    val active: Boolean get() = WorldThemeState.selectedId == ID
    val midnight = Color(0xFFF6F0FA)
    val cream = Color(0xFFFFFFFF)
    val gold = Color(0xFFD9C5ED)

    // Shared visual resources are derived from the approved eight-screen showcase.
    // They are references, not a page template: each screen must have its own
    // composition, hierarchy, graphic language and information rhythm based on
    // its purpose. Do not force every page into the same card layout or decoration.
    // Keep the Theme 2 atmosphere coherent while allowing each page to feel distinct.
    val canvasTop = Color(0xFFEDE2FF)
    val canvasMiddle = Color(0xFFF8F2FF)
    val canvasBottom = Color(0xFFFFF0F7)
    val violet = Color(0xFF8848DA)
    val violetDeep = Color(0xFF351577)
    val violetSoft = Color(0xFFEDE3FF)
    val pinkSoft = Color(0xFFFFEAF3)
    val textPrimary = Color(0xFF27204C)
    val textSecondary = Color(0xFF716482)
    val cardSurface = Color(0xFFFFFAFF)
    val cardOutline = Color(0xFFE6D8F4)
    val orbitLavender = Color(0x66BDA0F4)
    val orbitGold = Color(0x66F4D69A)

    const val pageHorizontalPadding = 16
    const val pageVerticalPadding = 16
    const val cardCornerRadius = 22
    const val buttonCornerRadius = 28
    const val compactCornerRadius = 16
    const val sectionGap = 14
    val palette = WorldPalette(
        primary = violet, primaryDark = violetDeep,
        primarySoft = violetSoft, secondary = Color(0xFFE8B8CE),
        secondaryInk = Color(0xFF70465E), background = canvasMiddle,
        surface = cardSurface, surfaceSoft = Color(0xFFF5EFFA),
        ink = textPrimary, muted = textSecondary,
        outline = cardOutline
    )
}

/** Theme 2 owns presentation-only destinations. Business services keep their existing IDs. */
internal object Theme2Routes {
    const val SELF = 100
    const val POINTS = 101
    const val INNER = 102
    const val PAIR = 103
    const val MORE = 104
    const val ROMANCE = 105
    const val RECORDS = 106
    const val TRAINING = 107
    const val TALK = 108
    const val QUESTION = 109
    const val STORY = 110
    const val GROWTH = 111
    const val TITLES = 112
    const val APPEARANCE = 113
    const val NBTI_TEST = 114
    const val ADHD_TEST = 115
    const val PSYCHOPATHY_TEST = 116
    const val TESTS = 117

    const val BPD_TEST = 132
    const val EMOTION_TEST = 133
    const val EMPATHY_TEST = 134
    const val AUTISM_TEST = 135
    val draftRoutes = (118..AUTISM_TEST).toSet()
    val testCategoryRoutes = listOf(
        "성격과 관계" to listOf(NBTI_TEST,122,123,EMOTION_TEST,EMPATHY_TEST),
        "주의력과 행동" to listOf(ADHD_TEST,120,AUTISM_TEST),
        "마음 건강" to listOf(118,119,129,121,130,131),
        "심리 특성과 대처" to listOf(PSYCHOPATHY_TEST,BPD_TEST,124),
        "생활 습관" to listOf(125,126,127,128)
    )
    val assessmentRoutes = setOf(NBTI_TEST, ADHD_TEST, PSYCHOPATHY_TEST) + draftRoutes
    fun usesNeon(tab:Int) = tab in assessmentRoutes || tab in setOf(0, TESTS, 11, 16)
    val primary = listOf(0, TESTS, 11, 16)
    val presentationOnly = (100..AUTISM_TEST).toSet()
    val modeRoutes = setOf(TALK, QUESTION, STORY, GROWTH)

    // Reopening an ancestor returns to it instead of adding a circular history entry.
    fun historyAfterOpen(current: Int, target: Int, history: List<Int>, reset: Boolean): ArrayList<Int> {
        if (reset) return arrayListOf()
        if (current == target) return ArrayList(history)
        val ancestor = history.indexOf(target)
        return if (ancestor >= 0) ArrayList(history.take(ancestor))
            else ArrayList((history + current).takeLast(32))
    }

    fun trainingMode(tab: Int): String? = when (tab) {
        TALK -> "talk"
        STORY -> "story"
        GROWTH -> "growth"
        else -> null
    }
    fun bottomSelected(tab: Int, history: List<Int> = emptyList(), pairMode: Boolean = false): Int {
        if (tab in primary) return tab
        if (tab in assessmentRoutes && TESTS in history) return TESTS
        if ((tab == 1 || tab == 2) && 11 in history) return 11
        return when (tab) {
            4, 5 -> 16
            else -> history.lastOrNull { it in primary } ?: 0
        }
    }
    fun title(tab: Int): String = when (tab) {
        0 -> ""
        SELF -> "나를 알기"
        POINTS -> "포인트"
        INNER -> "심층분석"
        PAIR -> "궁합 분석"
        MORE -> "전체 메뉴"
        ROMANCE -> "로맨스 가든"
        RECORDS -> "검사 기록"
        TRAINING -> "러브트레이닝"
        TALK -> "우정 대화"
        QUESTION -> "연인 대화"
        STORY -> "직장 대화"
        GROWTH -> "가족 대화"
        TITLES -> "나의 칭호"
        APPEARANCE -> "나의 꾸미기"
        NBTI_TEST -> "NBTI 성향 검사"
        ADHD_TEST -> "ADHD 성향 체크"
        PSYCHOPATHY_TEST -> "사이코패스 성향 체크"
        TESTS -> "검사"
        BPD_TEST -> "경계선 성격 특성"
        in draftRoutes -> DraftAssessmentBank.byRoute(tab)?.title ?: "검사"
        1 -> "CORE DNA"
        2 -> "관계별 분석"
        3 -> "내 프로필"
        4 -> "고객센터"
        5 -> "공지사항"
        6 -> "프리미엄"
        7 -> "관리자"
        8 -> "상대 성향 알아보기"
        9 -> "출석"
        10 -> "쪽지함"
        11 -> "내 리포트"
        12 -> "관계 분석"
        13 -> "인연과 궁합"
        14 -> "친구"
        15 -> "인연 탐색"
        16 -> "설정"
        17 -> "관계 기록"
        18 -> "러브트레이닝"
        19 -> "관계 이야기"
        else -> Theme2Design.BRAND_NAME
    }
    fun parent(tab: Int, pairMode: Boolean = false): Int = when (tab) {
        1, INNER -> SELF
        2 -> if (pairMode) PAIR else SELF
        6, 9 -> POINTS
        PAIR, 8, 12, 13, 14, 15 -> ROMANCE
        11 -> 0
        TESTS -> 0
        4, 5 -> 16
        TITLES, APPEARANCE, 17 -> RECORDS
        18, in modeRoutes -> TRAINING
        7, 10, 16, 3, POINTS, MORE -> 0
        else -> 0
    }
    // Core app navigation: home, test discovery, reports, and settings.
    val bottomDestinations = listOf(0, TESTS, 11, 16)
    fun hideBottom(tab: Int): Boolean = tab !in primary && tab != 4 && tab != 5
}

internal val LocalThemeScreenKey = staticCompositionLocalOf { "home" }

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
    17 -> "romance_story"
    18 -> "training"
    19 -> "romance_story"
    Theme2Routes.SELF -> "self_discovery"
    Theme2Routes.POINTS -> "points"
    Theme2Routes.INNER -> "inner_mind"
    Theme2Routes.PAIR -> "pair_landing"
    Theme2Routes.MORE -> "more"
    Theme2Routes.ROMANCE -> "romance_garden"
    Theme2Routes.RECORDS -> "reports"
    Theme2Routes.TRAINING -> "training_landing"
    Theme2Routes.TALK -> "training_talk"
    Theme2Routes.QUESTION -> "training_question"
    Theme2Routes.STORY -> "training_story"
    Theme2Routes.GROWTH -> "training_growth"
    Theme2Routes.TITLES -> "record_titles"
    Theme2Routes.APPEARANCE -> "record_appearance"
    Theme2Routes.NBTI_TEST -> "nbti_single_test"
    Theme2Routes.ADHD_TEST -> "adhd_self_check"
    Theme2Routes.PSYCHOPATHY_TEST -> "psychopathy_self_check"
    Theme2Routes.TESTS -> "test_hub"
    in Theme2Routes.draftRoutes -> "draft_assessment_${tab}"
    else -> "home"
}

