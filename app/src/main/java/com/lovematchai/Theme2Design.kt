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

/** The new landing tabs are presentation entry points, not new services. */
internal object Theme2Routes {
    const val SELF = 20
    const val POINTS = 21
    const val INNER = 22
    const val PAIR = 23
    const val MORE = 24
    val presentationOnly = setOf(SELF, POINTS, INNER, PAIR, MORE)
    fun bottomSelected(tab: Int): Int = when (tab) {
        1, INNER, SELF -> SELF
        2, 13, PAIR -> PAIR
        9, 6, POINTS -> POINTS
        3, 16 -> 3
        else -> 0
    }
    fun title(tab: Int): String = when (tab) {
        0 -> ""
        SELF -> "나를 알기"
        POINTS -> "포인트"
        INNER -> "심층분석"
        PAIR -> "궁합 분석"
        MORE -> "전체 메뉴"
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
    fun parent(tab: Int): Int = when (tab) {
        1, INNER -> SELF
        2 -> SELF
        6, 9 -> POINTS
        8, 13, 15, 19 -> PAIR
        4, 5, 7, 10, 11, 12, 14, 17, 18 -> MORE
        else -> 0
    }
    fun hideBottom(tab: Int): Boolean = tab in setOf(1, 2, INNER)
}
