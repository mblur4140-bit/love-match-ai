package com.lovematchai

/**
 * Release switches for monetization.
 *
 * Cash purchases and subscriptions must remain disabled until the publisher
 * completes Korean business/e-commerce registration and Google Play seller setup.
 * Free point earning through rewarded ads remains available.
 */
internal object AppFeatureFlags {
    const val paidPointPurchasesEnabled = false
    const val paidSubscriptionsEnabled = false
    const val rewardedAdsEnabled = true

    const val pointsPerRewardedAd = 20
    const val maxRewardedAdsPerDay = 10
}
