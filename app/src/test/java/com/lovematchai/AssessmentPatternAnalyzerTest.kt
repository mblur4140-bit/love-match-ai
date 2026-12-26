// App page: N/A — ACTIVE 21개 검사 공통 응답 패턴 분석 단위 테스트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentPatternAnalyzerTest {
    @Test
    fun sameMeanWithDifferentResponseSpreadProducesDifferentPatternStates() {
        val consistent = profile(EvidenceMetric.FREQUENCY, listOf(2.0, 2.0, 2.0, 2.0))
        val mixed = profile(EvidenceMetric.FREQUENCY, listOf(0.0, 0.0, 4.0, 4.0))

        val consistentPattern = AssessmentPatternAnalyzer.analyze(consistent).facets.single()
        val mixedPattern = AssessmentPatternAnalyzer.analyze(mixed).facets.single()

        assertEquals(2.0, consistentPattern.meanSignal!!, 0.0)
        assertEquals(2.0, mixedPattern.meanSignal!!, 0.0)
        assertEquals(AssessmentFacetPatternState.CONSISTENT_RESPONSES, consistentPattern.state)
        assertEquals(AssessmentFacetPatternState.OPPOSING_RESPONSES, mixedPattern.state)
        assertTrue(mixedPattern.hasOpposingResponses)
    }

    @Test
    fun opposingResponseThresholdMatchesTheNarrativeEngine() {
        val middleSpread = profile(EvidenceMetric.FREQUENCY, listOf(1.0, 3.0, 2.0))
        val extremeSpread = profile(EvidenceMetric.FREQUENCY, listOf(0.5, 3.5, 2.0))

        val middlePattern = AssessmentPatternAnalyzer.analyze(middleSpread).facets.single()
        val extremePattern = AssessmentPatternAnalyzer.analyze(extremeSpread).facets.single()

        assertFalse(middlePattern.hasOpposingResponses)
        assertEquals(AssessmentFacetPatternState.VARIABLE_RESPONSES, middlePattern.state)
        assertTrue(extremePattern.hasOpposingResponses)
        assertEquals(AssessmentFacetPatternState.OPPOSING_RESPONSES, extremePattern.state)
    }

    @Test
    fun twoQuestionFacetRetainsItsSignalAsLimitedEvidence() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.BPD_TEST)!!
        val answers = test.questions.map { 0 }
        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)

        val facet = profile.facets.single { it.facetLabel == "자기 이미지와 정체감" }
        val pattern = AssessmentPatternAnalyzer.analyze(profile).facets.single {
            it.facetId == facet.facetId && it.meaning == facet.meaning && it.metric == facet.metric
        }

        assertEquals(5, pattern.totalQuestionCount)
        assertEquals(5, pattern.scoredEvidenceCount)
        assertEquals(AssessmentFacetPatternState.CONSISTENT_RESPONSES, pattern.state)
        assertNotEquals(AssessmentSignalBand.UNAVAILABLE, pattern.signalBand)
        assertNotNull(pattern.meanSignal)
    }

    @Test
    fun oneQuestionFacetRetainsItsSingleResponseSignal() {
        val profile = profile(EvidenceMetric.FREQUENCY, listOf(4.0), totalQuestions = 3)
        val pattern = AssessmentPatternAnalyzer.analyze(profile).facets.single()

        assertEquals(AssessmentFacetPatternState.SINGLE_RESPONSE, pattern.state)
        assertEquals(AssessmentSignalBand.HIGHER_SIGNAL, pattern.signalBand)
        assertEquals(1, pattern.scoredEvidenceCount)
        assertEquals(4.0, pattern.meanSignal!!, 0.0)
    }

    @Test
    fun balancedNbtiAxisIsDistinctFromLowOrHighEndorsement() {
        val profile = profile(
            EvidenceMetric.DIRECTIONAL_PREFERENCE,
            listOf(-1.0, 1.0, -1.0, 1.0)
        )
        val pattern = AssessmentPatternAnalyzer.analyze(profile).facets.single()

        assertEquals(AssessmentSignalBand.BALANCED_PREFERENCE, pattern.signalBand)
        assertEquals(AssessmentFacetPatternState.OPPOSING_RESPONSES, pattern.state)
    }

    @Test
    fun unansweredFacetHasNoInventedSignalBand() {
        val profile = profile(EvidenceMetric.FREQUENCY, emptyList(), totalQuestions = 4)
        val pattern = AssessmentPatternAnalyzer.analyze(profile).facets.single()

        assertEquals(AssessmentFacetPatternState.INSUFFICIENT_EVIDENCE, pattern.state)
        assertEquals(AssessmentSignalBand.UNAVAILABLE, pattern.signalBand)
        assertNull(pattern.meanSignal)
    }


    @Test
    fun crossFacetAnalysisRequiresExplicitConstructCompatibility() {
        val base = profile(EvidenceMetric.FREQUENCY, listOf(4.0, 4.0, 4.0))
        val facets = base.facets.mapIndexed { index, facet ->
            facet.copy(
                facetId = "facet-$index",
                facetLabel = "영역 $index",
                comparisonGroup = null
            )
        }
        val first = facets.single().copy(facetId = "facet-a")
        val second = facets.single().copy(facetId = "facet-b")
        val noMetadata = AssessmentFacetInteractionAnalyzer.analyze(
            base.copy(facets = listOf(first, second))
        )
        assertTrue(noMetadata.interactions.isEmpty())

        val explicitlyComparable = base.copy(
            facets = listOf(
                first.copy(comparisonGroup = "same-reviewed-construct"),
                second.copy(comparisonGroup = "same-reviewed-construct")
            )
        )
        val result = AssessmentFacetInteractionAnalyzer.analyze(explicitlyComparable)
        assertEquals(1, result.interactions.size)
        assertEquals(
            AssessmentFacetInteractionState.SIMILAR_SIGNAL,
            result.interactions.single().state
        )
    }

    @Test
    fun crossFacetAnalysisPreservesOneAndTwoAnswerSignalsAsLimited() {
        val base = profile(EvidenceMetric.FREQUENCY, listOf(4.0, 4.0))
        val first = base.facets.single().copy(
            facetId = "facet-a",
            facetLabel = "두 응답 영역",
            totalQuestions = 2,
            scoredResponses = 2,
            comparisonGroup = "reviewed-group"
        )
        val secondEvidence = first.evidence.take(1).map {
            it.copy(questionId = "single-response-question", facetId = "facet-b", facetLabel = "한 응답 영역")
        }
        val second = first.copy(
            facetId = "facet-b",
            facetLabel = "한 응답 영역",
            totalQuestions = 1,
            answeredQuestions = 1,
            scoredResponses = 1,
            meanSignal = 0.0,
            signalRange = null,
            evidence = secondEvidence
        )
        val result = AssessmentFacetInteractionAnalyzer.analyze(
            base.copy(facets = listOf(first, second))
        )
        val finding = result.interactions.single()

        assertEquals(2, finding.firstEvidenceCount)
        assertEquals(1, finding.secondEvidenceCount)
        assertEquals(AssessmentFacetInteractionState.LIMITED_DIFFERENT_SIGNAL, finding.state)
        assertEquals(4.0, finding.firstMeanSignal, 0.0)
        assertEquals(0.0, finding.secondMeanSignal, 0.0)
    }

    @Test
    fun crossFacetAnalysisDoesNotMixDifferentMetricsEvenWithSameGroupName() {
        val base = profile(EvidenceMetric.FREQUENCY, listOf(1.0, 1.0, 1.0))
        val first = base.facets.single().copy(comparisonGroup = "same-group")
        val second = first.copy(
            facetId = "impact",
            facetLabel = "영향",
            metric = EvidenceMetric.IMPACT
        )
        val result = AssessmentFacetInteractionAnalyzer.analyze(
            base.copy(facets = listOf(first, second))
        )
        assertTrue(result.interactions.isEmpty())
    }

    private fun profile(
        metric: EvidenceMetric,
        signals: List<Double>,
        totalQuestions: Int = signals.size
    ): AssessmentEvidenceProfile {
        val evidence = signals.mapIndexed { index, signal ->
            AssessmentEvidenceUnit(
                questionId = "SYN-${index + 1}",
                facetId = "synthetic-facet",
                facetLabel = "합성 영역",
                prompt = "합성 질문 ${index + 1}",
                selectedResponses = emptyList(),
                rawSignals = listOf(signal.toInt()),
                interpretedSignal = signal,
                meaning = "SYNTHETIC",
                metric = metric,
                polarity = EvidencePolarity.UNASSESSED,
                contextTags = setOf("self_report"),
                signalDirections = emptyList(),
                isContextOnly = false,
                isSafetySignal = false
            )
        }
        val facet = AssessmentFacetProfile(
            facetId = "synthetic-facet",
            facetLabel = "합성 영역",
            meaning = "SYNTHETIC",
            metric = metric,
            totalQuestions = totalQuestions,
            answeredQuestions = evidence.size,
            scoredResponses = evidence.size,
            meanSignal = signals.takeIf { it.isNotEmpty() }?.average(),
            signalRange = signals.takeIf { it.size >= 2 }?.let { it.maxOrNull()!! - it.minOrNull()!! },
            evidence = evidence
        )
        return AssessmentEvidenceProfile(
            assessmentId = "synthetic-assessment",
            title = "합성 검사",
            timeframe = "합성 기준",
            totalQuestions = totalQuestions,
            answeredQuestions = evidence.size,
            answerCoverage = if (totalQuestions == 0) 0.0 else evidence.size.toDouble() / totalQuestions,
            facets = listOf(facet),
            evidence = evidence
        )
    }
}
