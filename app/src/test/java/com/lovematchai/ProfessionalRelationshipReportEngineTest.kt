package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfessionalRelationshipReportEngineTest {
    private fun fixture(context: RelationshipContext): ProfessionalRelationshipReport {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val firstDna = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 2) })
        val secondDna = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 4) })
        val compatibility = RelationshipCompatibilityEngine.analyze(firstDna, secondDna, context)
        fun insight(seed: Int): RelationshipContextInsightReport {
            val selected = RelationshipNbtiQuestionBank.selectFresh(
                context, 2, emptySet(), kotlin.random.Random(seed)
            )
            val answers = selected.associate { it.id to if (seed % 2 == 0) 2 else 5 }
            return RelationshipContextInsightEngine.analyze(context, MbtiNuanceEngine.analyze(answers, selected))
        }
        return ProfessionalRelationshipReportEngine.create(compatibility, insight(22), insight(23))
    }

    @Test
    fun generatesDistinctProfessionalReportsForAllFourContexts() {
        val reports = RelationshipContext.values().map { fixture(it) }
        assertEquals(4, reports.map { it.headline }.distinct().size)
        assertTrue(reports.all { it.sections.size == 4 })
        assertTrue(reports.all { it.sharedStrengths.isNotEmpty() })
        assertTrue(reports.all { it.adjustmentPoints.isNotEmpty() })
        assertTrue(reports.all { it.weeklyPractice.isNotEmpty() })
    }

    @Test
    fun reportExplainsEvidenceAndAvoidsClaimsAboutHiddenMotives() {
        val report = fixture(RelationshipContext.ROMANTIC)
        assertTrue(report.sections.all { it.evidence.contains("첫 번째 응답") })
        assertTrue(report.limitations.contains("숨은 의도"))
        assertFalse(report.overview.contains("성공 확률"))
    }

    @Test
    fun rejectsProfilesFromDifferentRelationshipContexts() {
        val questions = LoveDnaEngine.questionsForDepth(0)
        val a = LoveDnaEngine.buildReport(0, questions.map { LoveAnswer(it.id, 3) })
        val compatibility = RelationshipCompatibilityEngine.analyze(a, a, RelationshipContext.FRIENDSHIP)
        val selected = RelationshipNbtiQuestionBank.selectFresh(
            RelationshipContext.ROMANTIC, 0, emptySet(), kotlin.random.Random(7)
        )
        val nuance = MbtiNuanceEngine.analyze(selected.associate { it.id to 3 }, selected)
        val wrongContext = RelationshipContextInsightEngine.analyze(RelationshipContext.ROMANTIC, nuance)
        assertTrue(runCatching {
            ProfessionalRelationshipReportEngine.create(compatibility, wrongContext, wrongContext)
        }.isFailure)
    }
    @Test
    fun createsPairedLoveDnaReportForEachRelationshipContext() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val first = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 2) })
        val second = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 4) })
        RelationshipContext.values().forEach { context ->
            val compatibility = RelationshipCompatibilityEngine.analyze(first, second, context)
            val coach = RelationshipCoachEngine.create(first, second)
            val report = ProfessionalRelationshipReportEngine.create(compatibility, first, second, coach)
            assertEquals(context, report.context)
            assertTrue(report.sections.isNotEmpty())
            assertTrue(report.sections.all { it.evidence.contains("첫 번째 응답 경향") })
            assertTrue(report.weeklyPractice.isNotEmpty())
            assertTrue(report.limitations.contains("숨은 의도"))
        }
    }

    @Test
    fun reportUnlockFingerprintIsStableAndTracksConfidence() {
        val report = fixture(RelationshipContext.ROMANTIC)
        val first = reportUnlockFingerprint(report)
        assertEquals(first, reportUnlockFingerprint(report))
        assertEquals(64, first.length)
        assertTrue(first.matches(Regex("[0-9a-f]{64}")))
        assertFalse(first == reportUnlockFingerprint(report.copy(confidence = report.confidence + " 변경")))
    }

}
