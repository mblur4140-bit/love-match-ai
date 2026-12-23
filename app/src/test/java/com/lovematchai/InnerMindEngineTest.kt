package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InnerMindEngineTest {
    @Test
    fun questionBankCoversSixDomainsWithoutDuplicateIds() {
        val questions = InnerMindQuestionEngine.allQuestions()
        assertEquals(6, InnerMindDomain.values().size)
        assertEquals(24, questions.size)
        assertEquals(questions.size, questions.map { it.id }.distinct().size)
        assertEquals(6, questions.map { it.domain }.distinct().size)
        InnerMindDomain.values().forEach { domain ->
            assertEquals(4, questions.count { it.domain == domain })
        }
    }

    @Test
    fun initialPlanBalancesDomainsAndHonorsAskedIds() {
        val first = InnerMindQuestionEngine.initialPlan(maxQuestions = 3)
        assertEquals(3, first.questions.size)
        assertEquals(3, first.questions.map { it.domain }.distinct().size)
        val next = InnerMindQuestionEngine.initialPlan(
            alreadyAskedIds = first.questions.map { it.id }.toSet(),
            maxQuestions = 3
        )
        assertTrue(next.questions.none { it.id in first.questions.map { q -> q.id }.toSet() })
        assertEquals(3, next.questions.size)
        assertEquals(
            setOf(InnerMindDomain.LOVE_NEEDS, InnerMindDomain.PROTECTIVE_PATTERNS, InnerMindDomain.INNER_CONFLICT),
            next.questions.map { it.domain }.toSet()
        )
    }

    @Test
    fun analysisMeasuresEvidenceCoverageWithoutPsychologicalDiagnosis() {
        val answers = listOf(
            InnerMindAnswer(
                "im_emotion_1",
                InnerMindDomain.EMOTIONAL_ROOTS,
                "최근 실제로 있었던 상황에서 서운함을 느꼈고 그때 상대에게 내 마음을 알아주길 바랐어요."
            )
        )
        val report = InnerMindAnalysisEngine.analyze(answers)
        assertEquals(1, report.answeredDomainCount)
        assertEquals(1, report.sufficientlyExploredDomainCount)
        assertTrue(report.limitations.contains("진단하지 않습니다"))
        assertFalse(report.limitations.contains("무의식의 원인을 발견"))
    }

    @Test
    fun shortOrAbstractAnswersRequestConcreteExamples() {
        val report = InnerMindAnalysisEngine.analyze(
            listOf(InnerMindAnswer("im_attachment_1", InnerMindDomain.ATTACHMENT_SECURITY, "불안해요"))
        )
        val evidence = report.domains.first { it.domain == InnerMindDomain.ATTACHMENT_SECURITY }
        assertTrue(evidence.needsConcreteExample)
        assertTrue(evidence.suggestedFollowUp!!.contains("실제로 있었던 장면"))
    }

    @Test
    fun cycleStopsAtRoundLimitAndNeverRepeatsAskedQuestions() {
        val first = InnerMindCycleEngine.nextPlan(emptyList(), emptySet(), roundsUsed = 0)
        assertEquals(3, first.questions.size)
        val second = InnerMindCycleEngine.nextPlan(
            first.questions.map { InnerMindAnswer(it.id, it.domain, "최근 실제 경험을 떠올려 설명한 충분히 구체적인 답변입니다.") },
            first.questions.map { it.id }.toSet(),
            roundsUsed = 1
        )
        assertEquals(3, second.questions.size)
        assertTrue(second.questions.none { q -> first.questions.any { it.id == q.id } })
        val stopped = InnerMindCycleEngine.nextPlan(emptyList(), emptySet(), roundsUsed = 3)
        assertTrue(stopped.shouldFinalize)
        assertTrue(stopped.questions.isEmpty())
    }

    @Test
    fun userCanStopWithoutBeingForcedToCompleteAllDomains() {
        val plan = InnerMindCycleEngine.nextPlan(
            answers = emptyList(),
            alreadyAskedIds = emptySet(),
            roundsUsed = 0,
            userRequestedStop = true
        )
        assertTrue(plan.shouldFinalize)
        assertTrue(plan.questions.isEmpty())
    }
}
