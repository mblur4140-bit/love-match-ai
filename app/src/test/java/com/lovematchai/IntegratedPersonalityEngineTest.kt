package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IntegratedPersonalityEngineTest {

    private fun coreReport(depth: Int = 1): LoveDnaReport {
        val questions = LoveDnaEngine.questionsForDepth(depth)
        val answers = questions.map { LoveAnswer(it.id, 4) }
        return LoveDnaEngine.buildReport(depth, answers, questions)
    }

    private fun contextReport(
        context: RelationshipContext,
        valueByAxis: Map<String, Int>
    ): ContextNbtiProfile {
        val questions = RelationshipNbtiQuestionBank.questionsFor(context)
        val answers = questions.associate { question ->
            question.id to (valueByAxis[question.axis] ?: 3)
        }
        return ContextNbtiProfile(
            context,
            MbtiNuanceEngine.analyze(answers, questions)
        )
    }

    @Test
    fun differentContextResponsesCreateExploratoryDynamics() {
        val report = IntegratedPersonalityEngine.analyze(
            coreReport(),
            listOf(
                contextReport(RelationshipContext.ROMANTIC, mapOf("EI" to 1, "SN" to 2, "TF" to 2, "JP" to 2)),
                contextReport(RelationshipContext.WORKPLACE, mapOf("EI" to 5, "SN" to 4, "TF" to 4, "JP" to 4))
            )
        )

        assertEquals(2, report.contextCount)
        assertTrue(report.dynamics.any { it.axisCode == "EI" && it.scoreRange >= 20 })
        assertTrue(report.contextualPatterns.any { it.axisCode == "EI" })
        assertTrue(report.discoveryCandidates.isNotEmpty())
        assertTrue(report.hypotheses.isNotEmpty())
        assertTrue(report.limitations.contains("탐색적 가설"))
    }

    @Test
    fun oneContextIsNotEnoughToInferContextualTendencies() {
        val report = IntegratedPersonalityEngine.analyze(
            coreReport(),
            listOf(
                contextReport(RelationshipContext.ROMANTIC, mapOf("EI" to 1, "SN" to 2, "TF" to 2, "JP" to 2))
            )
        )

        assertEquals(1, report.contextCount)
        assertTrue(report.dynamics.isEmpty())
        assertTrue(report.stablePatterns.isEmpty())
        assertTrue(report.contextualPatterns.isEmpty())
        assertEquals("관계별 비교 자료 부족", report.dataReadinessLabel)
        assertTrue(report.hypotheses.isEmpty())
    }

    @Test
    fun similarContextProfilesDoNotProduceArtificialFindings() {
        val report = IntegratedPersonalityEngine.analyze(
            coreReport(),
            listOf(
                contextReport(RelationshipContext.ROMANTIC, mapOf("EI" to 2, "SN" to 2, "TF" to 2, "JP" to 2)),
                contextReport(RelationshipContext.FAMILY, mapOf("EI" to 2, "SN" to 2, "TF" to 2, "JP" to 2))
            )
        )

        assertFalse(report.dynamics.any { it.scoreRange >= 20 })
    }


    @Test
    fun stablePatternRequiresConsistentEvidenceAcrossContexts() {
        val report = IntegratedPersonalityEngine.analyze(
            coreReport(),
            listOf(
                contextReport(RelationshipContext.ROMANTIC, mapOf("EI" to 2, "SN" to 2, "TF" to 2, "JP" to 2)),
                contextReport(RelationshipContext.FAMILY, mapOf("EI" to 2, "SN" to 2, "TF" to 2, "JP" to 2))
            )
        )

        assertTrue(report.stablePatterns.any { it.axisCode == "EI" })
        assertTrue(report.stablePatterns.first { it.axisCode == "EI" }.scoreRange == 0)
        assertTrue(report.stablePatterns.first { it.axisCode == "EI" }.evidenceSummary.contains("응답"))
    }

    @Test
    fun lowWithinContextConsistencyDoesNotBecomeCrossContextPersonalityClaim() {
        fun inconsistent(context: RelationshipContext): ContextNbtiProfile {
            val profile = contextReport(
                context,
                mapOf("EI" to 1, "SN" to 2, "TF" to 2, "JP" to 2)
            )
            return profile.copy(
                report = profile.report.copy(
                    axes = profile.report.axes.map { it.copy(directionalConsistencyPercent = 45) }
                )
            )
        }

        val report = IntegratedPersonalityEngine.analyze(
            coreReport(),
            listOf(
                inconsistent(RelationshipContext.ROMANTIC),
                inconsistent(RelationshipContext.WORKPLACE)
            )
        )

        assertTrue(report.dynamics.isEmpty())
        assertTrue(report.stablePatterns.isEmpty())
        assertTrue(report.contextualPatterns.isEmpty())
    }

    @Test
    fun duplicateContextProfilesNeverInflateCrossContextCount() {
        val romantic = contextReport(
            RelationshipContext.ROMANTIC,
            mapOf("EI" to 1, "SN" to 2, "TF" to 2, "JP" to 2)
        )
        val workplace = contextReport(
            RelationshipContext.WORKPLACE,
            mapOf("EI" to 5, "SN" to 4, "TF" to 4, "JP" to 4)
        )
        val report = IntegratedPersonalityEngine.analyze(
            coreReport(),
            listOf(romantic, romantic, workplace, workplace)
        )

        assertEquals(2, report.contextCount)
        assertTrue(report.contextualPatterns.any { it.axisCode == "EI" })
    }

    @Test
    fun oneItemPerCoreDimensionIsNotLabeledAsValidatedReliability() {
        val report = IntegratedPersonalityEngine.analyze(
            coreReport(depth = 0),
            emptyList()
        )

        assertEquals("초기 참고 단계", report.coreEvidence.label)
        assertTrue(report.coreEvidence.medianObservedItemsPerDimension <= 1)
    }

    @Test
    fun completedNarrativeEvidenceIsScopedToItsAxis() {
        val profile = contextReport(
            RelationshipContext.ROMANTIC,
            mapOf("EI" to 2, "SN" to 2, "TF" to 2, "JP" to 2)
        )

        val plan = IntegratedPersonalityEngine.planFollowUpQuestions(
            contextProfiles = listOf(profile),
            maxQuestions = 20,
            completedFollowUpGaps = setOf("EI:BEHAVIORAL_VALIDATION")
        )

        assertFalse(plan.candidates.any {
            it.axisCode == "EI" && it.gap == QuestionEvidenceGap.BEHAVIORAL_VALIDATION
        })
        assertTrue(plan.candidates.any {
            it.axisCode == "SN" && it.gap == QuestionEvidenceGap.BEHAVIORAL_VALIDATION
        })
        assertTrue(plan.candidates.any {
            it.axisCode == "EI" && it.gap == QuestionEvidenceGap.MOTIVATION_AND_MEANING
        })
    }

    @Test
    fun integratedReportBuildsBehavioralFormulationFromCoreAndInnerMindEvidence() {
        val answers = listOf(
            InnerMindAnswer(
                "im_emotion_1",
                InnerMindDomain.EMOTIONAL_ROOTS,
                "최근 실제 상황에서 상대의 말이 오래 마음에 남았고 당시 서운함을 느꼈던 경험을 구체적으로 돌아보았습니다."
            ),
            InnerMindAnswer(
                "im_protection_1",
                InnerMindDomain.PROTECTIVE_PATTERNS,
                "지난 갈등 상황에서 바로 말하지 않고 거리를 두었던 경험을 적었습니다. 당시에는 감정을 정리할 시간이 필요했습니다."
            )
        )
        val report = IntegratedPersonalityEngine.analyze(
            coreReport(),
            listOf(
                contextReport(RelationshipContext.ROMANTIC, mapOf("EI" to 2, "SN" to 2, "TF" to 2, "JP" to 2)),
                contextReport(RelationshipContext.WORKPLACE, mapOf("EI" to 4, "SN" to 4, "TF" to 4, "JP" to 4))
            ),
            answers
        )
        val behavioral = report.behavioralPsychology
        assertTrue(behavioral != null)
        assertEquals(2, behavioral!!.findings.size)
        assertTrue(behavioral.findings.any { it.domainTitle == "감정의 뿌리" })
        assertTrue(behavioral.findings.all { it.evidenceSummary.contains("자기보고") })
        assertTrue(behavioral.limitations.contains("진단하지 않습니다"))
        assertTrue(behavioral.findings.all { it.practicalExperiment.isNotBlank() })
    }

    @Test
    fun behavioralFormulationKeepsSelfReportedEvidenceDistinctFromObservedBehavior() {
        val answers = listOf(
            InnerMindAnswer(
                "im_emotion_1",
                InnerMindDomain.EMOTIONAL_ROOTS,
                "최근 실제 상황에서 서운함을 느꼈던 경험과 당시의 반응을 구체적으로 돌아보았습니다."
            ),
            InnerMindAnswer(
                "im_attachment_1",
                InnerMindDomain.ATTACHMENT_SECURITY,
                "가까운 관계에서 혼자 생각할 시간과 대화로 확인하는 시간이 각각 필요했던 장면을 돌아보았습니다."
            ),
            InnerMindAnswer(
                "im_repetition_1",
                InnerMindDomain.RELATIONSHIP_REPETITION,
                "지난 갈등에서 반복된 시작 신호와 서로의 첫 반응이 어땠는지 실제 사례를 적었습니다."
            ),
            InnerMindAnswer(
                "im_love_1",
                InnerMindDomain.LOVE_NEEDS,
                "중요한 욕구를 구체적으로 표현했을 때와 말하지 못했을 때의 차이를 돌아보았습니다."
            )
        )
        val report = IntegratedPersonalityEngine.analyze(
            coreReport(),
            listOf(
                contextReport(RelationshipContext.ROMANTIC, mapOf("EI" to 2, "SN" to 2, "TF" to 2, "JP" to 2)),
                contextReport(RelationshipContext.FAMILY, mapOf("EI" to 2, "SN" to 2, "TF" to 2, "JP" to 2))
            ),
            answers
        )
        val behavioral = report.behavioralPsychology!!
        val finding = behavioral.findings.first { it.domainTitle == "감정의 뿌리" }

        assertTrue(behavioral.coreFoundation.contains("직접 응답한 세부 항목"))
        assertFalse(behavioral.coreFoundation.contains("직접 관찰된"))
        assertTrue(finding.coreDnaContext.contains("CORE DNA 응답에서 확인된"))
        assertFalse(finding.coreDnaContext.contains("직접 관찰된"))
        assertTrue(finding.relationshipContext.contains("여러 관계에서 비슷하게 나타난 응답 경향"))
        assertFalse(finding.relationshipContext.contains("관찰된 경향"))
        assertTrue(behavioral.synthesis.contains("기본 성향을 살펴보는 기준"))
        assertFalse(behavioral.synthesis.contains("관찰 축"))
    }

    @Test
    fun behavioralFormulationDoesNotInventInnerMindDomainsWithoutAnswers() {
        val report = IntegratedPersonalityEngine.analyze(coreReport(), emptyList(), emptyList())
        val behavioral = report.behavioralPsychology!!
        assertTrue(behavioral.findings.isEmpty())
        assertTrue(behavioral.synthesis.contains("응답이 없어"))
    }

    @Test
    fun behavioralCoreFoundationDoesNotPromoteSingleAnswerToDimensionTendency() {
        val question = CoreDnaQuestionBank.allQuestions.first {
            it.dimensionId == "emotion" && it.facetIndex == 0
        }
        val sparseCore = LoveDnaEngine.buildReport(
            depth = 0,
            answers = listOf(LoveAnswer(question.id, 5)),
            selectedQuestions = listOf(question)
        )

        val report = IntegratedPersonalityEngine.analyze(sparseCore, emptyList())
        val behavioral = report.behavioralPsychology!!

        assertTrue(behavioral.coreFoundation.contains("근거가 아직 충분하지 않습니다"))
        assertFalse(behavioral.coreFoundation.contains("정서 인식과 표현"))
    }

}
