// App page: N/A — 전문 리포트 광고 접근 정책 단위 테스트
package com.lovematchai

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AssessmentReportAdGateTest {
    @Test
    fun confirmedAdsOffPolicyAllowsProfessionalReportWithoutReward() {
        assertTrue(
            assessmentReportCanOpen(
                requested = true,
                visitRewardEarned = false,
                policyConfirmed = true,
                adsRequired = false
            )
        )
    }

    @Test
    fun adsOffDoesNotBypassAnUnconfirmedPolicy() {
        assertFalse(
            assessmentReportCanOpen(
                requested = true,
                visitRewardEarned = false,
                policyConfirmed = false,
                adsRequired = false
            )
        )
    }

    @Test
    fun enabledAdsRequireRewardForProfessionalReport() {
        assertFalse(
            assessmentReportCanOpen(
                requested = true,
                visitRewardEarned = false,
                policyConfirmed = true,
                adsRequired = true
            )
        )
    }

    @Test
    fun completedRewardUnlocksOnlyRequestedProfessionalReport() {
        assertTrue(
            assessmentReportCanOpen(
                requested = true,
                visitRewardEarned = true,
                policyConfirmed = false,
                adsRequired = true
            )
        )
        assertFalse(
            assessmentReportCanOpen(
                requested = false,
                visitRewardEarned = true,
                policyConfirmed = true,
                adsRequired = false
            )
        )
    }
    @Test
    fun reportEngineTestAccessShowsProfessionalOutputWithoutAdOrRemotePolicy() {
        assertTrue(
            assessmentReportCanOpen(
                requested = true,
                visitRewardEarned = false,
                policyConfirmed = false,
                adsRequired = true,
                testAccess = true
            )
        )
        assertFalse(
            assessmentReportCanOpen(
                requested = false,
                visitRewardEarned = false,
                policyConfirmed = false,
                adsRequired = true,
                testAccess = true
            )
        )
        assertFalse(
            assessmentReportCanOpen(
                requested = true,
                visitRewardEarned = false,
                policyConfirmed = false,
                adsRequired = true
            )
        )
    }

    @Test
    fun expiredSessionIsRefreshedAndAdPolicyRequestIsRetried() = runBlocking {
        val attemptedTokens = mutableListOf<String>()
        var refreshCount = 0
        val connection = SupabaseConnection("https://example.supabase.co", "anon", "expired-token") {
            refreshCount++
            "fresh-token" to "rotated-refresh-token"
        }

        val response = connection.authorizedRequest { token ->
            attemptedTokens += token
            if (token == "expired-token") SupabaseHttpResponse(401, "expired")
            else SupabaseHttpResponse(200, """{"global_enabled":false}""")
        }

        assertEquals(listOf("expired-token", "fresh-token"), attemptedTokens)
        assertEquals(1, refreshCount)
        assertEquals(200, response.statusCode)
        assertEquals("fresh-token", connection.accessToken)
    }

    @Test
    fun successfulRequestDoesNotRotateSession() = runBlocking {
        var refreshCount = 0
        val connection = SupabaseConnection("https://example.supabase.co", "anon", "valid-token") {
            refreshCount++
            "unexpected-token" to "unexpected-refresh-token"
        }

        val response = connection.authorizedRequest { token ->
            assertEquals("valid-token", token)
            SupabaseHttpResponse(200, "{}")
        }

        assertEquals(0, refreshCount)
        assertEquals(200, response.statusCode)
        assertEquals("valid-token", connection.accessToken)
    }

}
