package com.lovematchai

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreDnaNbtiCumulativeReportBuilderTest {

    @Test
    fun retakingStageOneReplacesOnlyItsCurrentContribution() {
        val stageOneOld = AssessmentQuestionRotation.select(0, emptySet(), Random(11))
        val stageTwo = AssessmentQuestionRotation.select(
            1, stageOneOld.map { it.id }.toSet(), Random(22)
        )
        val stageThree = AssessmentQuestionRotation.select(
            2, (stageOneOld + stageTwo).map { it.id }.toSet(), Random(33)
        )
        val stageOneRetake = AssessmentQuestionRotation.select(
            0, (stageOneOld + stageTwo + stageThree).map { it.id }.toSet(), Random(44)
        )

        val archivedStageThreeAnswers = stageThree.associate { it.id to 4 }
        val sessions = listOf(
            CoreDnaNbtiCumulativeReportBuilder.StageSession(
                1, 100L, stageOneOld.map { it.id }, stageOneOld.associate { it.id to 1 }
            ),
            CoreDnaNbtiCumulativeReportBuilder.StageSession(
                2, 200L, stageTwo.map { it.id }, stageTwo.associate { it.id to 2 }
            ),
            CoreDnaNbtiCumulativeReportBuilder.StageSession(
                3, 300L, stageThree.map { it.id }, archivedStageThreeAnswers
            ),
            CoreDnaNbtiCumulativeReportBuilder.StageSession(
                1, 400L, stageOneRetake.map { it.id }, stageOneRetake.associate { it.id to 5 }
            )
        )

        val report = CoreDnaNbtiCumulativeReportBuilder.build(sessions)
            ?: error("Expected a cumulative report")
        val includedIds = report.responses.map { it.questionId }.toSet()

        assertEquals(192, report.answeredCount)
        assertTrue(stageOneRetake.all { it.id in includedIds })
        assertFalse(stageOneOld.any { it.id in includedIds })
        assertTrue(stageTwo.all { it.id in includedIds })
        assertTrue(stageThree.all { it.id in includedIds })
        assertEquals(192, report.nbtiResult!!.answeredCount)
        assertEquals(3, report.nbtiStageResults.size)
        val originalStageThreeType = LoveDnaEngine.buildReport(
            2, stageThree.map { LoveAnswer(it.id, 4) }, stageThree
        ).nbtiResult!!.type
        assertEquals(originalStageThreeType, report.nbtiStageResults.single { it.stage == 3 }.type)
        // The archived stage-three session remains unchanged after the stage-one retake.
        assertEquals(archivedStageThreeAnswers, sessions.first { it.stage == 3 }.answers)
    }

    @Test
    fun cumulativeNbtiKeepsAllFourAxesAndRanksTopThreeTypes() {
        val stageOne = AssessmentQuestionRotation.select(0, emptySet(), Random(55))
        val report = CoreDnaNbtiCumulativeReportBuilder.build(
            listOf(
                CoreDnaNbtiCumulativeReportBuilder.StageSession(
                    1, 100L, stageOne.map { it.id }, stageOne.associate { it.id to 3 }
                )
            )
        ) ?: error("Expected a stage-one report")
        val nbti = report.nbtiResult ?: error("Expected NBTI result")

        assertEquals(16, nbti.answeredCount)
        assertEquals(setOf("EI", "SN", "TF", "JP"), nbti.responses.map { it.axis }.toSet())
        assertEquals(3, RomanticMbtiEngine.topThreeTypes(nbti).size)
    }
}


class CoreDnaGeneralNarrativeBuilderTest {
    @Test
    fun combinesSixteenBasicResponsesIntoOneConciseNarrative() {
        val questions = LoveDnaEngine.questionsForDepth(0)
        val report = LoveDnaEngine.buildReport(
            depth = 0,
            answers = questions.map { LoveAnswer(it.id, 1) },
            selectedQuestions = questions
        )
        val narrative = CoreDnaGeneralNarrativeBuilder.build(report)

        assertTrue(narrative.contains("감정과 문제를 다루는 방식"))
        assertTrue(narrative.contains("소통과 관계를 형성하는 방식"))
        assertTrue(narrative.contains("안정감과 관계의 기준"))
        assertTrue(narrative.contains("일상과 변화에 대응하는 방식"))
        assertTrue(narrative.contains("총 16개 응답"))
        assertTrue(narrative.contains("실제 선택을 보면"))
        assertFalse(narrative.contains("선택도 관찰됐습니다."))
        assertFalse(narrative.contains("서로 다른 방향의 선호가 함께 관찰됩니다."))
        assertFalse(narrative.contains("상대에게 이렇게 말해보세요"))
        assertFalse(narrative.contains("내 마음에 숨어 있을 수 있는 필요"))
        assertTrue(narrative.length < 2_400)
    }

    @Test
    fun omitsUnansweredDimensionsAndMarksLimitedEvidence() {
        val question = LoveDnaEngine.questionsForDepth(0).first()
        val report = LoveDnaEngine.buildReport(
            depth = 0,
            answers = listOf(LoveAnswer(question.id, 1)),
            selectedQuestions = listOf(question)
        )
        val narrative = CoreDnaGeneralNarrativeBuilder.build(report)

        assertTrue(narrative.contains("총 1개 응답"))
        assertTrue(narrative.contains("직접 응답이 아직 적거나 비어"))
        assertTrue(narrative.contains("감정과 문제를 다루는 방식"))
        assertFalse(narrative.contains("소통과 관계를 형성하는 방식"))
        assertFalse(narrative.contains("일상과 변화에 대응하는 방식"))
    }
}
