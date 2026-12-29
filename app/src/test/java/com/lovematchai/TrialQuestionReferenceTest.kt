// App page: N/A — 테스트검사(137) 질문별 시각 근거 회귀
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class TrialQuestionReferenceTest {
    @Test fun nbtiUsesSameAxesContextAndDecisionCountsAsNarrative() {
        val bank = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        val scores = bank.associate { it.id to when (it.domain) {
            "EI" -> -2.0; "SN" -> 2.0; "TF" -> 0.0; else -> 1.0
        } }
        val domains = bank.associate { it.id to it.domain }
        val rows = requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(scores, domains))
        assertEquals(listOf(0,100,50,75), rows[0].references.single().values.map { it.value })
        assertEquals(50, rows[1].references.single().values.single().value)
        assertEquals(listOf(0,0), rows[3].references.single().values.map { it.value })
        assertEquals(listOf(7,0,0,0), rows[4].references.single().values.map { it.value })
        assertTrue(rows[0].references.single().values.all { it.opposite != null })
        assertTrue(rows.take(6).all { it.references.isNotEmpty() })
        assertTrue(rows.last().references.isEmpty())
        assertEquals("외향(E) 0% · 내향(I) 100%", rows[0].references.single().values.first().display)
        val life = NbtiLifeContextBank.questions.filter { it.facet in listOf(NbtiLifeContextBank.Facet.DELIBERATION, NbtiLifeContextBank.Facet.TRIAL) }
            .associate { it.id to if (it.facet == NbtiLifeContextBank.Facet.DELIBERATION) 3 else 0 }
        val withLife = requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(scores, domains, life))
        assertEquals(listOf(100,0), withLife[4].references.last().values.map { it.value })
        assertEquals(rows[4].references.first(), withLife[4].references.first())
    }

    @Test fun adhdSeparatesSingleSceneFromAdditionalFrequencyAndDoesNotInventAbsentValues() {
        val bank = OneStageQuestionBank.questions(OneStageTestId.ADHD)
        val scores = bank.associate { it.id to if (it.id == "ADHD-06") 3 else 2 }
        val base = requireNotNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(scores))
        assertEquals(6, base[0].references.single().values.size)
        val scene = base[3].references.last().values.single()
        assertEquals(3, scene.value)
        assertEquals(4, scene.maximum)
        assertEquals(1, scene.evidenceCount)
        val life = AdhdLifeContextBank.questions.filter { it.facet in listOf(AdhdLifeContextBank.Facet.INTEREST, AdhdLifeContextBank.Facet.ROUTINE) }
            .associate { it.id to if (it.facet == AdhdLifeContextBank.Facet.INTEREST) 3 else 0 }
        val enriched = requireNotNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(scores, life))
        assertEquals(listOf(100,0), enriched[2].references.last().values.map { it.value })
        assertEquals(listOf(3,3), enriched[2].references.last().values.map { it.evidenceCount })
        assertEquals(base[2].references.first(), enriched[2].references.first())
        assertEquals(base[2].references, requireNotNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(scores, life.mapValues { null }))[2].references)
        assertTrue(base.take(6).all { it.references.isNotEmpty() })
        assertTrue(base.last().references.isEmpty())
    }

    @Test fun psychopathyKeepsIndependentDirectionsAndNoSyntheticTotal() {
        val scores = OneStageQuestionBank.questions(OneStageTestId.PSYCHOPATHY).associate { it.id to 2 }
        val base = requireNotNull(PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(scores))
        assertEquals(listOf(50,50,50,50), base[0].references.single().values.map { it.value })
        assertEquals(4, base[4].references.single().values.single().maximum)
        val life = PsychopathyLifeContextBank.questions.filter { it.facet in listOf(PsychopathyLifeContextBank.Facet.RESONANCE, PsychopathyLifeContextBank.Facet.CARE) }
            .associate { it.id to if (it.facet == PsychopathyLifeContextBank.Facet.RESONANCE) 0 else 3 }
        val enriched = requireNotNull(PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(scores, life))
        assertEquals(listOf(0,100), enriched[1].references.last().values.map { it.value })
        assertEquals(listOf("정서 함께 느끼기","배려·실질적 도움"), enriched[1].references.last().values.map { it.label })
        assertEquals(base[1].references.first(), enriched[1].references.first())
        assertTrue(base.take(6).all { it.references.isNotEmpty() })
        assertTrue(base.last().references.isEmpty())
        assertEquals(base, PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(scores, life + ("unknown" to 3)))
    }
}
