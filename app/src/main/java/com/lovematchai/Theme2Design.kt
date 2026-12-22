package com.lovematchai

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/**
 * Native visual identity for Theme 2 only. Its art, navigation and UI never
 * substitute for Theme 1. The administrator still selects a published theme.
 */
internal object Theme2Design {
    const val ID = "theme2"
    val active: Boolean get() = WorldThemeState.selectedId == ID
    val midnight = Color(0xFF18285F)
    val cream = Color(0xFFFFF3DB)
    val gold = Color(0xFFF8D36F)
    val palette = WorldPalette(
        primary = Color(0xFF6754B5), primaryDark = Color(0xFF322D70),
        primarySoft = Color(0xFFE8DFFF), secondary = Color(0xFFE8B855),
        secondaryInk = Color(0xFF62411C), background = Color(0xFFFFF5E9),
        surface = Color(0xFFFFFBF3), surfaceSoft = Color(0xFFF5E7F5),
        ink = Color(0xFF30284F), muted = Color(0xFF635A76),
        outline = Color(0xFFE5C593)
    )
    val tokens = SharedDesignTokens(
        typography = SharedTypography(
            family = FontFamily.SansSerif, display = 34f, headline = 26f, title = 19f,
            body = 15f, supporting = 13f, label = 11f
        ),
        spacing = SharedSpacingTokens(unit = 4f, screen = 16f, section = 18f, card = 16f),
        corners = SharedCornerTokens(control = 20f, card = 24f, feature = 28f, hero = 32f)
    )
}

/** Theme 2 owns presentation-only destinations. Business services keep their existing IDs. */
internal object Theme2Routes {
    const val SELF = 20
    const val POINTS = 21
    const val INNER = 22
    const val PAIR = 23
    const val MORE = 24
    const val ROMANCE = 25
    const val RECORDS = 26
    const val TRAINING = 27
    const val TALK = 28
    const val CHAT = 29
    const val STORY = 30
    const val GROWTH = 31
    const val TITLES = 32
    const val APPEARANCE = 33

    val primary = listOf(0, SELF, ROMANCE, RECORDS, TRAINING)
    val presentationOnly = (20..33).toSet()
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
