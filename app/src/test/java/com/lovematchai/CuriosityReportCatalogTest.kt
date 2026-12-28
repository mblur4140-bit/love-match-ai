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

    @Test fun professionalGoalsCoverEveryAreaAndRetainQuestionOrderAndLength() {
        val catalog = CuriosityReportCatalog.areas
        assertEquals(147, catalog.sumOf { CuriosityProfessionalReportGoals.forRoute(it.route).size })
        catalog.forEach { area ->
            val goals = CuriosityProfessionalReportGoals.forRoute(area.route)
            assertEquals(7, goals.size)
            assertEquals(area.questions.map { it.id }, goals.take(6).map { it.questionId })
            assertEquals(null, goals.last().questionId)
            goals.forEach { goal ->
                val expanded = goal.questionId == "NBTI-01"
                assertEquals(if (expanded) 5 else 3, goal.body.split("\n\n").size)
                val range = if (expanded) 450..850 else if (goal.questionId == area.questions.first().id) 280..370 else 280..320
                assertTrue(goal.body.replace("\n", "").length in range)
            }
        }
        assertTrue(CuriosityProfessionalReportGoals.forRoute(137).isEmpty())
    }

    @Test fun professionalNbtiFirstGoalLeadsWithValidRepresentativeType() {
        val first = CuriosityProfessionalReportGoals.forRoute(114).first()
        assertEquals("NBTI-01", first.questionId)
        assertTrue(first.body.startsWith("당신의 대표 성격은 INFP"))
        assertTrue(first.body.contains("내향성 78%"))
        assertTrue(first.body.contains("직관 성향 72%"))
        assertTrue(first.body.contains("감정 중심 판단 65%"))
        assertTrue(first.body.contains("유연성 57%"))
        assertTrue(!first.body.contains("INFP 78%"))
        // The user's accepted sample is the comparison baseline, not runtime copy.
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(first.body.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        assertEquals("44685e3a9c82a7adbf58df4c93b8870e305579f2a1986854e9198933986ecfe7", digest)
    }

    @Test fun professionalNbtiSecondGoalComparesClosestTypesAndContextVariables() {
        val second = CuriosityProfessionalReportGoals.forRoute(114)[1]
        assertEquals("NBTI-02", second.questionId)
        assertTrue(second.body.startsWith("당신에게 가장 가까운 유형은 INFP와 INFJ"))
        assertTrue(second.body.contains("인식(P) 58%, 판단(J) 42%"))
        listOf("직업", "관계", "생활환경", "스트레스", "기분").forEach {
            assertTrue(second.body.contains(it))
        }
        assertTrue(second.body.contains("마지막 글자가 바뀔 수 있습니다"))
    }

    @Test fun firstProfessionalGoalInEachAreaAnswersBeforePresentingMetrics() {
        CuriosityReportCatalog.areas.forEach { area ->
            val goal = CuriosityProfessionalReportGoals.forRoute(area.route).first()
            assertEquals(area.questions.first().id, goal.questionId)
            val opening = goal.body.substringBefore(".")
            assertTrue(opening.isNotBlank())
            assertTrue(listOf("주목할 점수", "이번 응답", "두 항목을 비교하면", "응답에서", "이번 결과").none { opening.startsWith(it) })
            assertTrue(goal.body.split("\n\n").first().contains("%"))
            assertTrue(goal.body.replace("\n", "").length in (if (goal.questionId == "NBTI-01") 450..850 else 280..370))
        }
    }
}
