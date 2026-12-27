// App page: N/A — 전문 리포트 광고 접근 정책 단위 테스트
package com.lovematchai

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
}
