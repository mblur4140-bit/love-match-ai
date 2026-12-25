// App page: N/A — ACTIVE 21개 검사 공통 이야기 자료 라이브러리 단위 테스트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentNarrativeStoryCatalogTest {
    @Test fun catalogContainsMultipleDistinctEvidenceGroundedScenarios() {
        val stories = AssessmentNarrativeStoryCatalog.all()
        assertTrue(stories.size >= 18)
        assertEquals(stories.size, stories.map { it.id }.distinct().size)
        assertTrue(stories.all { it.tags.isNotEmpty() && it.evidenceRequirements.isNotEmpty() })
    }

    @Test fun everyStoryHasItsOwnConcreteDifficultyContext() {
        val stories = AssessmentNarrativeStoryCatalog.all()
        assertEquals(stories.size, stories.map { it.difficulty }.distinct().size)
        assertFalse(stories.any { it.difficulty == "관련 특성이 부담으로 나타나는 상황" })
    }

    @Test fun exactSemanticTagsReturnRelevantStoriesOnly() {
        val matches = AssessmentNarrativeStoryCatalog.findByTags(setOf("thinking.perfectionism"))
        assertEquals(listOf("slow-start"), matches.map { it.id })
        assertTrue(AssessmentNarrativeStoryCatalog.findByTags(emptySet()).isEmpty())
    }

    @Test fun weaknessToStrengthStoriesIncludeActivationAndAdditionalBenefit() {
        val story = AssessmentNarrativeStoryCatalog.findById("careful-review")!!
        assertTrue(story.difficulty.isNotBlank())
        assertTrue(story.activationCondition.isNotBlank())
        assertTrue(story.additionalBenefit.isNotBlank())
        assertTrue(story.caution.isNotBlank())
    }

    @Test fun illustrativeCompositesAreNotPresentedAsHistoricalFacts() {
        assertTrue(AssessmentNarrativeStoryCatalog.all().all {
            it.sourceKind == AssessmentStorySourceKind.COMPOSITE_EVERYDAY &&
                it.sourceNote.contains("가상 예시")
        })
    }

    @Test fun symptomAndRiskSignalsAreNotReframedAsStrengths() {
        val impulse = AssessmentNarrativeStoryCatalog.findById("impulse-pause")!!
        val stress = AssessmentNarrativeStoryCatalog.findById("recovery-rhythm")!!
        assertTrue(impulse.caution.contains("미화하지 않는다"))
        assertTrue(stress.caution.contains("안전 신호"))
    }
}
