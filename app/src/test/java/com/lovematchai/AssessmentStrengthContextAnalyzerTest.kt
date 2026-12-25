// App page: N/A — ACTIVE 21개 검사 자원·선호 근거 분석 단위 테스트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentStrengthContextAnalyzerTest {
    @Test
    fun explicitPersonalResourceResponsesCanSupportAResourceFinding() {
        val test = DraftAssessmentBank.byRoute(123)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            if (rule.polarity == DraftScorePolarity.REVERSE) 0 else 4
        }
        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val analysis = AssessmentStrengthContextAnalyzer.analyze(profile)

        assertEquals(4, analysis.resourceFindings.size)
        assertTrue(analysis.resourceFindings.all {
            it.state == AssessmentResourceEvidenceState.RESOURCE_SIGNAL_SUPPORTED
        })
    }

    @Test
    fun symptomExperienceIsNeverReclassifiedAsAResource() {
        val test = DraftAssessmentBank.byRoute(118)!!
        val result = DraftAssessmentEngine.analyze(test, test.questions.map { 4 })
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val analysis = AssessmentStrengthContextAnalyzer.analyze(profile)

        assertTrue(analysis.resourceFindings.isEmpty())
        assertTrue(analysis.preferenceFindings.isEmpty())
    }

    @Test
    fun nbtiPreferencesRemainSeparateFromDemonstratedResources() {
        val test = OneStageTestId.NBTI
        val questions = OneStageQuestionBank.questions(test)
        val answers = questions.map { question ->
            question.choices.indexOfFirst { it.signal == 2 }
        }
        val result = OneStageScoring.analyze(test, questions, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromOneStage(test, questions, result)
        val analysis = AssessmentStrengthContextAnalyzer.analyze(profile)

        assertTrue(analysis.resourceFindings.isEmpty())
        assertEquals(4, analysis.preferenceFindings.size)
        assertTrue(analysis.preferenceFindings.all {
            it.direction == AssessmentSignalBand.POSITIVE_PREFERENCE
        })
    }

    @Test
    fun empathyDiscomfortAndCopingResponsesRemainSeparateEvidence() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.EMPATHY_TEST)!!
        val answers = test.questions.map { question ->
            DraftAssessmentEngine.optionsFor(test, question).lastIndex
        }
        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val analysis = AssessmentStrengthContextAnalyzer.analyze(profile)

        val coping = analysis.resourceFindings.single { it.facetLabel == "공감 상황의 감정 구분·대처 자원" }
        assertEquals(2, coping.scoredEvidenceCount)
        assertEquals(AssessmentResourceEvidenceState.LIMITED_RESOURCE_SIGNAL, coping.state)
        assertEquals(4.0, coping.meanSignal!!, 0.0)
        val discomfort = profile.facets.single {
            it.facetLabel == "공감 상황의 불편감" &&
                it.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE.name
        }
        assertEquals(2, discomfort.scoredResponses)
        assertTrue(result.generalText.contains("공감 상황의 감정 구분·대처 자원에서는"))
        assertTrue(result.professionalText.contains("공감 상황의 감정 구분·대처 자원에서는"))
    }

    @Test
    fun twoQuestionResourceFacetRetainsLimitedSignalWithoutClaimingConfirmation() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.EMOTION_TEST)!!
        val answers = test.questions.map { 4 }
        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val analysis = AssessmentStrengthContextAnalyzer.analyze(profile)
        val finding = analysis.resourceFindings.single { it.facetLabel == "타인에게 표현하기" }

        assertEquals(4, finding.scoredEvidenceCount)
        assertEquals(AssessmentResourceEvidenceState.RESOURCE_SIGNAL_SUPPORTED, finding.state)
        assertEquals(4.0, finding.meanSignal!!, 0.0)
    }
}
