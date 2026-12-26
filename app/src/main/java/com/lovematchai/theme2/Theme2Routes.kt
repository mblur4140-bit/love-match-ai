package com.lovematchai.theme2

/**
 * Presentation-only adapter to the existing host tab IDs.
 * No feature state, permissions or navigation side effects are owned here.
 */
internal enum class Theme2Route(val tabId: Int) {
    HOME(0),
    ASSESSMENT(1),
    COMPATIBILITY(2),
    PROFILE(3),
    SUPPORT(4),
    ANNOUNCEMENTS(5),
    PREMIUM(6),
    ADMIN(7),
    GUESS_OTHER(8),
    ATTENDANCE(9),
    NOTES(10),
    REPORTS(11),
    RELATIONSHIP_QUEST(12),
    ROMANCE_GARDEN(13),
    FRIEND_REQUESTS(14),
    DISCOVERY(15),
    SETTINGS(16),
    TRAINING(18);

    companion object {
        fun fromTab(tabId: Int): Theme2Route? =
            values().firstOrNull { it.tabId == tabId }
    }
}

internal fun Theme2Route.isVisible(
    romanceEnabled: Boolean,
    premiumEnabled: Boolean,
    isAdmin: Boolean
): Boolean = when (this) {
    Theme2Route.ASSESSMENT -> false
    Theme2Route.ROMANCE_GARDEN, Theme2Route.DISCOVERY,
    Theme2Route.RELATIONSHIP_QUEST -> romanceEnabled
    Theme2Route.PREMIUM -> premiumEnabled
    Theme2Route.ADMIN -> isAdmin
    else -> true
}
