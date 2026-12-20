package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportLengthPolicyTest {
    @Test
    fun everyAssessmentLevelUsesTheSameGeneralAndProfessionalRanges() {
        val expected = mapOf(
            1 to Pair(700..1_000, 2_000..2_500),
            2 to Pair(1_200..1_600, 3_500..4_500),
            3 to Pair(1_800..2_400, 5_500..7_000)
        )

        (1..3).forEach { level ->
            val core = ReportLengthPolicy.forAssessment(level)
            assertEquals(expected.getValue(level).first, core.general.minimum..core.general.maximum)
            assertEquals(expected.getValue(level).second, core.professional.minimum..core.professional.maximum)

            RelationshipContext.values().forEach { context ->
                val relationship = ReportLengthPolicy.forAssessment(level, context)
                assertEquals(core.general, relationship.general)
                assertEquals(core.professional, relationship.professional)
            }
        }
    }

    @Test
    fun higherLevelsAlwaysHaveLongerTargets() {
        val policies = (1..3).map(ReportLengthPolicy::forLevel)
        assertTrue(policies[0].general.target < policies[1].general.target)
        assertTrue(policies[1].general.target < policies[2].general.target)
        assertTrue(policies[0].professional.target < policies[1].professional.target)
        assertTrue(policies[1].professional.target < policies[2].professional.target)
    }

    @Test
    fun visibleCharacterCountIncludesSpacesAndPunctuation() {
        assertEquals(8, ReportLengthPolicy.visibleCharacterCount("가 나! abc"))
    }
}
