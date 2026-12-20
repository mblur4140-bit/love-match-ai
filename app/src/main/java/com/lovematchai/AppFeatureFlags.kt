package com.lovematchai

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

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

    // Remote ad policy is fail-closed: ads and their entry points stay hidden until enabled.
    var adRuntimeConfig by mutableStateOf(AdRuntimeConfig())
        private set
    fun updateAdRuntimeConfig(config: AdRuntimeConfig) { adRuntimeConfig = config }
    val pointsAdsEnabled: Boolean
        get() = adRuntimeConfig.globalEnabled && adRuntimeConfig.pointsEnabled && countryAdsEnabled && (!adminSessionActive || adminAdsEnabled)
    val reportAdsEnabled: Boolean
        get() = adRuntimeConfig.globalEnabled && adRuntimeConfig.reportsEnabled && countryAdsEnabled && (!adminSessionActive || adminAdsEnabled)
    val pointsAdUnitId: String
        get() = if (adRuntimeConfig.testMode) "ca-app-pub-3940256099942544/5224354917" else adRuntimeConfig.pointsAdUnitId
    val reportAdUnitId: String
        get() = if (adRuntimeConfig.testMode) "ca-app-pub-3940256099942544/5224354917" else adRuntimeConfig.reportAdUnitId

    // Loaded from the server; fail closed so hidden services never flash in the UI.
    var romanticDiscoveryEnabled by mutableStateOf(false)
        private set

    fun updateRomanticDiscoveryEnabled(enabled: Boolean) { romanticDiscoveryEnabled = enabled }

    const val pointsPerRewardedAd = 20
    const val maxRewardedAdsPerDay = 10

    // Session-only preview control. It never changes the production-wide ad policy.
    var countryAdsEnabled by mutableStateOf(false)
        private set
    var countryRomanticDiscoveryEnabled by mutableStateOf(false)
        private set
    var countryPaidServicesEnabled by mutableStateOf(false)
        private set

    fun updateCountryAdsEnabled(enabled: Boolean) { countryAdsEnabled = enabled }
    fun updateCountryRomanticDiscoveryEnabled(enabled: Boolean) { countryRomanticDiscoveryEnabled = enabled }
    fun updateCountryPaidServicesEnabled(enabled: Boolean) { countryPaidServicesEnabled = enabled }

    val romanticDiscoveryAvailable: Boolean
        get() = romanticDiscoveryEnabled && countryRomanticDiscoveryEnabled

    var adminSessionActive by mutableStateOf(false)
        private set
    var adminAdsEnabled by mutableStateOf(true)
        private set

    val adsEnabled: Boolean
        get() = adRuntimeConfig.globalEnabled && countryAdsEnabled && (!adminSessionActive || adminAdsEnabled)

    fun beginSession() {
        adminSessionActive = false
        adminAdsEnabled = true
    }

    fun setAdminSession(isAdmin: Boolean) {
        adminSessionActive = isAdmin
        if (!isAdmin) adminAdsEnabled = true
    }

    fun updateAdminAdsEnabled(enabled: Boolean) {
        if (adminSessionActive) adminAdsEnabled = enabled
    }
}
