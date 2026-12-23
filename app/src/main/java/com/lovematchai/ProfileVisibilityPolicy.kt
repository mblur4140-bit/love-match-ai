package com.lovematchai

/**
 * General profile visibility decision for non-romantic-discovery surfaces.
 * Romantic discovery has a separate explicit allow_discovery consent enforced by the server.
 */
enum class ProfileVisibility {
    ALL_MEMBERS,
    MATCHED_MEMBERS,
    HIGH_COMPATIBILITY_ONLY,
    PRIVATE
}

object ProfileVisibilityPolicy {
    fun canViewProfile(
        visibility: ProfileVisibility,
        similarityPercent: Int?,
        minimumMatchPercent: Int,
        isConfirmedMatch: Boolean,
        viewerBlockedByOwner: Boolean,
        ownerBlockedByViewer: Boolean
    ): Boolean {
        // Blocking is always stronger than any public visibility preference.
        if (viewerBlockedByOwner || ownerBlockedByViewer) return false

        return when (visibility) {
            ProfileVisibility.ALL_MEMBERS -> true
            ProfileVisibility.MATCHED_MEMBERS -> isConfirmedMatch
            ProfileVisibility.HIGH_COMPATIBILITY_ONLY -> {
                val score = similarityPercent ?: return false
                score in 0..100 && score >= minimumMatchPercent.coerceIn(0, 100)
            }
            ProfileVisibility.PRIVATE -> false
        }
    }
}
