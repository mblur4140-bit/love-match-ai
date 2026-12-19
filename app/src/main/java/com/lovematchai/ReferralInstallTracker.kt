package com.lovematchai

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

private val Context.referralDataStore by preferencesDataStore(name = "love_match_referral")
private val PendingReferralCodeKey = stringPreferencesKey("pending_referral_code")

internal object ReferralInstallTracker {
    suspend fun captureFromPlayInstall(context: Context) {
        val existing = context.referralDataStore.data.first()[PendingReferralCodeKey]
        if (!existing.isNullOrBlank()) return
        val code = withTimeoutOrNull(5000) {
            suspendCancellableCoroutine { continuation ->
                val client = InstallReferrerClient.newBuilder(context.applicationContext).build()
                continuation.invokeOnCancellation { runCatching { client.endConnection() } }
                client.startConnection(object : InstallReferrerStateListener {
                    override fun onInstallReferrerSetupFinished(responseCode: Int) {
                        val referral = if (responseCode == InstallReferrerClient.InstallReferrerResponse.OK) {
                            runCatching { client.installReferrer.installReferrer }.getOrNull().orEmpty()
                        } else ""
                        val parsed = runCatching {
                            Uri.parse("https://local.invalid/?$referral").getQueryParameter("referral_code")
                        }.getOrNull().orEmpty()
                        runCatching { client.endConnection() }
                        if (continuation.isActive) continuation.resume(parsed.uppercase().takeIf { it.matches(Regex("[A-Z0-9]{8,16}")) }.orEmpty())
                    }
                    override fun onInstallReferrerServiceDisconnected() {
                        if (continuation.isActive) continuation.resume("")
                    }
                })
            }
        }.orEmpty()
        if (code.isNotBlank()) context.referralDataStore.edit { it[PendingReferralCodeKey] = code }
    }

    suspend fun pendingCode(context: Context): String =
        context.referralDataStore.data.first()[PendingReferralCodeKey].orEmpty()

    suspend fun clearPendingCode(context: Context) {
        context.referralDataStore.edit { it.remove(PendingReferralCodeKey) }
    }

    fun playStoreInviteUrl(code: String): String {
        val referrer = "utm_source=love_match_ai&utm_medium=share&utm_campaign=member_invite&referral_code=$code"
        return Uri.parse("https://play.google.com/store/apps/details")
            .buildUpon()
            .appendQueryParameter("id", "com.lovematchai")
            .appendQueryParameter("referrer", referrer)
            .build()
            .toString()
    }
}
