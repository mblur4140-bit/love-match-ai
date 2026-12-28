/*
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
App page: N/A — 테스트검사(137) 질문 목차 무결성 검증
*/
package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CuriosityReportCatalogTest {
    @Test fun catalogContainsExactlyTwentyOneAreasAndOneHundredTwentySixQuestions() {
        assertEquals(21, CuriosityReportCatalog.areas.size)
        assertEquals(126, CuriosityReportCatalog.questions.size)
        assertTrue(CuriosityReportCatalog.areas.all { it.questions.size == 6 })
        assertEquals(126, CuriosityReportCatalog.questions.map { it.id }.distinct().size)
    }

    @Test fun areaRoutesMatchTheTwentyOneExistingAssessmentsInTheirPublicOrder() {
        val expected = listOf(114, 115, 116) + (118..135).toList()
        assertEquals(expected, CuriosityReportCatalog.areas.map { it.route })
        assertTrue(CuriosityReportCatalog.areas.all { AssessmentMenuCatalog.entry(it.route).route == it.route })
    }

    @Test fun nbtiSecondQuestionRetainsTheUserApprovedWording() {
        assertEquals(
            "나는 왜 검사할 때마다 성격 유형이 다르게 나올까?",
            CuriosityReportCatalog.area(114)!!.questions[1].title
        )
    }
    @Test fun nbtiSampleTypeIsAValidFourAxisExampleAndNotAProbability() {
        val goals = CuriosityReportCatalog.nbtiSampleGoals
        val exampleTypes = goals.mapNotNull { it.exampleType }
        assertEquals(listOf("INFP"), exampleTypes)
        assertTrue(exampleTypes.all { it.matches(Regex("[EI][SN][TF][JP]")) })
        assertEquals("INFP", goals.first().exampleType)
        assertEquals(listOf("내향 성향", "직관 성향"), goals.first().metrics.map { it.label })
        assertTrue(goals.flatMap { it.metrics }.none { "대표 유형" in it.label })
    }

    @Test fun nbtiSampleReportGoalsCoverAllSixQuestionsWithIllustrativePairedMetrics() {
        val goals = CuriosityReportCatalog.nbtiSampleGoals
        assertEquals(
            CuriosityReportCatalog.area(114)!!.questions.map { it.id },
            goals.map { it.questionId }
        )
        assertTrue(goals.all { goal ->
            goal.metrics.size == 2 &&
                goal.metrics.all { it.percent in 0..100 } &&
                goal.body.length in 135..160
        })
    }
}

