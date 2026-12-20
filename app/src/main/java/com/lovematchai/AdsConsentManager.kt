package com.lovematchai

import android.app.Activity
import android.content.Context\nimport android.content.ContextWrapper
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

/**
 * Centralizes UMP consent collection. Ads are not requested until the current
 * launch's consent information update and any required form have completed.
 */
internal object AdsConsentManager {
    @Volatile private var consentInformation: ConsentInformation? = null

    fun requestConsent(activity: Activity, onComplete: () -> Unit) {
        val info = UserMessagingPlatform.getConsentInformation(activity)
        consentInformation = info
        info.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    onComplete()
                }
            },
            {
                // UMP retains the previous session's consent state on request failure.
                onComplete()
            }
        )
    }

    fun canRequestAds(context: Context): Boolean =
        consentInformation?.canRequestAds() == true

    fun privacyOptionsRequired(): Boolean =
        consentInformation?.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun showPrivacyOptions(context: Context, onComplete: () -> Unit = {}) {
        var current = context
        while (current is ContextWrapper && current !is Activity) {
            current = current.baseContext
        }
        val activity = current as? Activity ?: return
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { onComplete() }
    }
}
