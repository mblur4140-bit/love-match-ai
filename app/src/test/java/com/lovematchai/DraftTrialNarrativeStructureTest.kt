// App page: N/A — 테스트검사 (137) 독립 서사 구조 검증
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class DraftTrialNarrativeStructureTest {
    private fun fixture(test: DraftTest): ArchivedAssessmentReport {
        val rows = test.questions.map { q ->
            val rule = DraftAssessmentEngine.ruleFor(test, q)
            val chosen = rule.options.first()
            val scores = if (rule.polarity == DraftScorePolarity.NONE) emptyList() else listOfNotNull(chosen.score?.toDouble())
            val interpreted = scores.firstOrNull()?.let { if (rule.polarity == DraftScorePolarity.REVERSE) 4.0 - it else it }
            ArchivedAnswerEvidence(q.id, q.domain, q.prompt, listOf(chosen.text), scores, interpreted,
                rule.metric.name, rule.meaning.name, test.instructions, "", "", emptyList(), emptyList(),
                rule.polarity.name, 1.0, chosen.safetyConcern)
        }
        return ArchivedAssessmentReport("trial-fixture", test.route, test.title, test.art, 0L,
            rows.size, rows.size, false, false, "", "", "", "", emptyList(), "",
            answerEvidence = rows, selectedContext = test.contextOptions.firstOrNull())
    }

    @Test fun allSeventeenRoutesHaveSevenSectionsAndRealEvidenceIds() {
        assertEquals((119..135).toSet(), DraftTrialNarratives.routes)
        for (route in DraftTrialNarratives.routes) {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            val sections = requireNotNull(DraftTrialNarratives.generate(fixture(bank)))
            val catalog = requireNotNull(CuriosityReportCatalog.area(route))
            assertEquals(catalog.questions.map { it.id } + "SUMMARY", sections.map { it.id })
            assertTrue(sections.all { section -> section.evidenceIds.isNotEmpty() &&
                section.evidenceIds.all { id -> bank.questions.any { it.id == id } } &&
                section.paragraphs.isNotEmpty() })
        }
    }

    @Test fun inconsistentEvidenceAndSampleNeverGenerate() {
        val test = DraftAssessmentBank.tests.single { it.route == 119 }
        val original = fixture(test)
        assertNull(DraftTrialNarratives.generate(original.copy(sample = true)))
        assertNull(DraftTrialNarratives.generate(original.copy(answerEvidence = original.answerEvidence.dropLast(1))))
        val changed = original.answerEvidence.toMutableList()
        changed[0] = changed[0].copy(selectedTexts = listOf("not a recorded option"))
        assertNull(DraftTrialNarratives.generate(original.copy(answerEvidence = changed)))
    }
}
