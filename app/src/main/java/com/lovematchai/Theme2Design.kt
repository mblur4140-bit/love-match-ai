package com.lovematchai

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Native visual identity for Theme 2 only. Its art, navigation and UI never
 * substitute for Theme 1. The administrator still selects a published theme.
 */
internal object Theme2Design {
    // This is the persisted slot ID returned by get_world_theme_render_id; do not alias it.
    const val ID = "theme2"
    val active: Boolean get() = WorldThemeState.selectedId == ID
    val midnight = Color(0xFF18285F)
    val cream = Color(0xFFFFF3DB)
    val gold = Color(0xFFF8D36F)
    val palette = WorldPalette(
        primary = Color(0xFF315FB2), primaryDark = Color(0xFF183A83),
        primarySoft = Color(0xFFDCE9FF), secondary = Color(0xFFFFD36C),
        secondaryInk = Color(0xFF62411C), background = Color(0xFF18285F),
        surface = Color(0xFFFFFBF3), surfaceSoft = Color(0xFFFFE8E7),
        ink = Color(0xFF30284F), muted = Color(0xFF635A76),
        outline = Color(0xFFEBCB83)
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
    const val CHAT = 109
    const val STORY = 110
    const val GROWTH = 111
    const val TITLES = 112
    const val APPEARANCE = 113

    val primary = listOf(0, SELF, ROMANCE, RECORDS, TRAINING)
    val presentationOnly = (100..113).toSet()
    val modeRoutes = setOf(TALK, CHAT, STORY, GROWTH)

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
        CHAT -> "chat"
        STORY -> "story"
        GROWTH -> "growth"
        else -> null
    }
    fun bottomSelected(tab: Int, history: List<Int> = emptyList(), pairMode: Boolean = false): Int {
        if (tab in primary) return tab
        // A saved report opened from Records belongs to Records, not to a new test.
        if ((tab == 1 || tab == 2) && RECORDS in history) return RECORDS
        return when (tab) {
            1, INNER -> SELF
            2 -> if (pairMode) ROMANCE else SELF
            PAIR, 8, 12, 13, 14, 15 -> ROMANCE
            11, TITLES, APPEARANCE, 17 -> RECORDS
            18, in modeRoutes -> TRAINING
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
        RECORDS -> "기억의 보물창고"
        TRAINING -> "러브트레이닝"
        TALK -> "관계 대화 훈련"
        CHAT -> "LOVE TALK"
        STORY -> "관계 상황극"
        GROWTH -> "능력 성장실"
        TITLES -> "나의 칭호"
        APPEARANCE -> "나의 꾸미기"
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
        else -> "LOVE MATCH"
    }
    fun parent(tab: Int, pairMode: Boolean = false): Int = when (tab) {
        1, INNER -> SELF
        2 -> if (pairMode) PAIR else SELF
        6, 9 -> POINTS
        PAIR, 8, 12, 13, 14, 15 -> ROMANCE
        11, TITLES, APPEARANCE, 17 -> RECORDS
        18, in modeRoutes -> TRAINING
        4, 5, 7, 10, 16, 3, POINTS -> MORE
        else -> 0
    }
    fun hideBottom(tab: Int): Boolean = tab in setOf(1, 2, INNER) || tab in modeRoutes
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
    Theme2Routes.CHAT -> "training_chat"
    Theme2Routes.STORY -> "training_story"
    Theme2Routes.GROWTH -> "training_growth"
    Theme2Routes.TITLES -> "record_titles"
    Theme2Routes.APPEARANCE -> "record_appearance"
    else -> "home"
}
