// App page: N/A — 테스트검사(137) 118 실제 전문 분석 회귀
package com.lovematchai

import com.lovematchai.MoodLifeContextBank.Facet
import org.junit.Assert.*
import org.junit.Test
import java.util.Base64
import kotlin.random.Random

class MoodCuriosityProfessionalReportTest {
    private val test = DraftAssessmentBank.tests.single { it.route == 118 }
    private val scored = test.questions.filter { it.id != "MOOD-13" }
    private fun signals(vararg choices: Pair<Int, Int>, default: Int = 1): Map<String, Int> =
        scored.associate { it.id to default }.toMutableMap().apply {
            choices.forEach { (i, value) -> this["MOOD-${i.toString().padStart(2, '0')}"] = value }
        }
    private fun life(vararg pairs: Pair<Facet, Int>): Map<String, Int?> {
        val scores = pairs.toMap()
        return MoodLifeContextBank.questions.filter { it.facet in scores }.associate { it.id to scores.getValue(it.facet) }
    }
    private fun archive(scores: Map<String, Int>, safetyIndex: Int = 0): ArchivedAssessmentReport {
        val result = DraftAssessmentEngine.analyze(test, test.questions.map { q ->
            if (q.id == "MOOD-13") safetyIndex else scores.getValue(q.id)
        })
        return ArchivedAssessmentReport(
            id = "mood-fixture", route = 118, title = test.title, art = test.art, createdAt = 0,
            answered = result.answered, total = result.total, preview = false, sample = false,
            generalHeading = "", generalText = result.generalText, professionalHeading = "",
            professionalText = result.professionalText, sections = emptyList(), disclaimer = result.disclaimer,
            answerEvidence = result.domains.flatMap { it.evidence }.map { e ->
                ArchivedAnswerEvidence(e.questionId,e.domain,e.prompt,e.selectedTexts,e.selectedScores.map { it.toDouble() },
                    e.interpretedScore,e.metric.name,e.meaning.name,e.questionTags.timeframe,e.questionTags.facetId,e.questionTags.facetLabel,
                    e.contextTags.sorted(),e.questionTags.semanticTags.sorted(),e.questionTags.polarity.name,e.questionTags.evidenceWeight,e.safetyConcern)
            })
    }
    @Test fun productionGeneralAndProfessionalUseOnlyNewVerifiedNarratives() {
        val record = archive(signals()).copy(generalText = "OBSOLETE_GENERAL", professionalText = "OBSOLETE_PRO")
        val general = requireNotNull(ActiveAssessmentReports.items(record, false))
        val professional = requireNotNull(ActiveAssessmentReports.items(record, true))
        assertEquals(6, general.size)
        assertEquals(7, professional.size)
        assertEquals(professional.take(6).map { it.paragraphs.take(1) }, general.map { it.paragraphs })
        assertTrue(!assessmentReportPlainText(record, false).contains("OBSOLETE_"))
        assertTrue(!assessmentReportPlainText(record, true).contains("OBSOLETE_"))
    }

    @Test fun realArchiveProducesSevenQuestionSpecificOrdinalAnswersAndKeepsSafetySeparate() {
        val scores = signals(1 to 4, 2 to 3, 6 to 3, 11 to 3, 12 to 4, 9 to 3, 10 to 3, 14 to 1, 15 to 4, 19 to 2)
        val r = archive(scores)
        val base = requireNotNull(MoodCuriosityProfessionalReport.generate(r))
        assertEquals(MoodCuriosityProfessionalReport.Safety.NO, base.safety)
        assertEquals(CuriosityReportCatalog.area(118)!!.questions.map { it.id } + listOf(null), base.items.map { it.questionId })
        assertTrue(base.items[0].body.contains("기분 저하 12~14일"))
        assertTrue(base.items[0].body.contains("흥미·만족 감소 7~11일"))
        assertEquals(listOf(4,3,3),base.items[0].references.first().values.map { it.value })
        assertTrue(base.items[3].body.contains("직접 묻지 않았습니다"))
        assertTrue(base.items[4].body.contains("실제 웃음의 빈도"))
        assertTrue(base.items[5].body.contains("외로움을 직접 측정하지 않았습니다"))
        assertTrue(base.items.take(6).all { it.references.isNotEmpty() })
        assertTrue(base.items.last().references.isEmpty())
        assertTrue(base.items.flatMap { it.references }.flatMap { it.values }.all {
            it.maximum == 4 && it.categoryLabel == MoodLifeContextBank.categoryLabels[it.value] && it.evidenceCount == 1
        })
        val positive = requireNotNull(MoodCuriosityProfessionalReport.generate(archive(scores,1)))
        assertEquals(MoodCuriosityProfessionalReport.Safety.YES, positive.safety)
        assertEquals(base.items, positive.items)
        assertEquals(MoodCuriosityProfessionalReport.Safety.UNCERTAIN,
            requireNotNull(MoodCuriosityProfessionalReport.generate(archive(scores,2))).safety)
        assertNull(MoodCuriosityProfessionalReport.generate(r.copy(sample=true)))
        assertNull(MoodCuriosityProfessionalReport.generate(r.copy(answerEvidence=r.answerEvidence.dropLast(1))))
        val invalid = r.answerEvidence.map { if (it.questionId == "MOOD-01") it.copy(interpretedScore=0.5) else it }
        assertNull(MoodCuriosityProfessionalReport.generate(r.copy(answerEvidence=invalid)))
        val unsafe = r.answerEvidence.map { if (it.questionId == "MOOD-13") it.copy(interpretedScore=4.0) else it }
        assertNull(MoodCuriosityProfessionalReport.generate(r.copy(answerEvidence=unsafe)))
    }

    @Test fun additionalPairsDirectlyMeasureDistinctExperiencesAndMissingIsNeverZero() {
        val scores = signals(1 to 3, 2 to 3, 12 to 3, 14 to 1, 15 to 3, 10 to 3, 19 to 3)
        val base = requireNotNull(MoodCuriosityProfessionalReport.fromVerifiedSignals(scores,MoodCuriosityProfessionalReport.Safety.NO))
        assertEquals(24,MoodLifeContextBank.questions.size)
        assertEquals(24,MoodLifeContextBank.questions.map { it.id }.distinct().size)
        assertTrue(MoodLifeContextBank.questions.groupBy { it.facet }.values.all { it.size == 3 })
        val extras = life(Facet.DESIRE to 4, Facet.ACTION to 0, Facet.MASKING to 4, Facet.DISCLOSURE to 0,
            Facet.SOCIAL_SMILE to 4, Facet.FELT_JOY to 0, Facet.LONELINESS to 4, Facet.CONNECTION_RELIEF to 4)
        val rows = requireNotNull(MoodCuriosityProfessionalReport.fromVerifiedSignals(scores,MoodCuriosityProfessionalReport.Safety.NO,extras)).items
        assertTrue(rows[1].body.contains("마음속 동기와 실제 행동 사이의 차이"))
        assertTrue(rows[3].body.contains("숨기는 행동은 자주"))
        assertTrue(rows[4].body.contains("속으로 기쁨을 느끼는 날은 드물었습니다"))
        assertTrue(rows[5].body.contains("교류한 뒤 마음이 편해진 날도 자주"))
        assertTrue(rows[6].body.contains("하고 싶은 마음과 실제 첫 행동"))
        assertTrue(rows[6].body.contains("교류 뒤 편안해지는 장면"))
        assertEquals(listOf(4,0),rows[1].references.last().values.map { it.value })
        assertEquals(listOf(3,3),rows[1].references.last().values.map { it.evidenceCount })
        assertEquals(base.items[1].references.first(),rows[1].references.first())
        assertEquals(base.items[2],rows[2])
        assertEquals(base, MoodCuriosityProfessionalReport.fromVerifiedSignals(scores,MoodCuriosityProfessionalReport.Safety.NO,extras.mapValues { null }))
        assertEquals(base, MoodCuriosityProfessionalReport.fromVerifiedSignals(scores,MoodCuriosityProfessionalReport.Safety.NO,extras + ("unknown" to 4)))
        val partial = life(Facet.LONELINESS to 4).toMutableMap()
        partial[partial.keys.first()] = null
        assertEquals(base,MoodCuriosityProfessionalReport.fromVerifiedSignals(scores,MoodCuriosityProfessionalReport.Safety.NO,partial))
        val single = requireNotNull(MoodCuriosityProfessionalReport.fromVerifiedSignals(scores,MoodCuriosityProfessionalReport.Safety.NO,life(Facet.LONELINESS to 4)))
        assertTrue(single.items[5].body.contains("자료는 아직 충분하지 않습니다"))
        assertEquals(listOf(4),single.items[5].references.last().values.map { it.value })
        assertEquals(listOf("12~14일"),single.items[5].references.last().values.map { it.categoryLabel })
    }

    @Test fun contrastingBaselineProfilesAndSyntheticResponsesKeepOrdinalMeaning() {
        fun rows(s: Map<String,Int>) = requireNotNull(MoodCuriosityProfessionalReport.fromVerifiedSignals(s,MoodCuriosityProfessionalReport.Safety.NO)).items
        val tired = rows(signals(6 to 4))
        assertTrue(tired[0].body.contains("기운이 돌아오지 않는 경험이 두드러집니다"))
        val lowExpectation = rows(signals(14 to 4))
        assertTrue(lowExpectation[2].body.contains("시작하기 전의 기대는 줄었지만"))
        val lowEnjoyment = rows(signals(2 to 4))
        assertTrue(lowEnjoyment[2].body.contains("기대는 비교적 남아 있지만"))
        val rand = Random(118)
        repeat(250) {
            val values = scored.associate { it.id to rand.nextInt(5) }
            val answers = MoodLifeContextBank.questions.associate { it.id to listOf(null,0,1,2,3,4)[rand.nextInt(6)] }
            val result = requireNotNull(MoodCuriosityProfessionalReport.fromVerifiedSignals(values,MoodCuriosityProfessionalReport.Safety.NO,answers))
            assertEquals(7,result.items.size)
            assertTrue(result.items.all { it.paragraphs.all(String::isNotBlank) && !it.body.contains('%') &&
                !it.body.contains("일였습니다") && !it.body.contains("일와") })
            val refs = result.items.flatMap { it.references }.flatMap { it.values }
            assertTrue(refs.all { it.value in 0..4 && it.categoryLabel == MoodLifeContextBank.categoryLabels[it.value] &&
                !it.display.contains('%') && it.evidenceCount in listOf(1,3) })
        }
    }

    @Test fun auditActualAndAdditionalParagraphs() {
        val scores = signals(1 to 4,2 to 3,3 to 3,6 to 3,9 to 3,10 to 3,11 to 3,12 to 4,14 to 2,15 to 3,18 to 3,19 to 2)
        val record = archive(scores)
        val extras = life(Facet.DESIRE to 4,Facet.ACTION to 1,Facet.MASKING to 4,Facet.DISCLOSURE to 0,
            Facet.SOCIAL_SMILE to 4,Facet.FELT_JOY to 1,Facet.LONELINESS to 3,Facet.CONNECTION_RELIEF to 3)
        listOf("ACTUAL" to emptyMap<String,Int?>(), "LIFE_V1" to extras).forEach { (name, answers) ->
            val rows = requireNotNull(MoodCuriosityProfessionalReport.generate(record,answers)).items
            rows.forEachIndexed { i, item -> item.paragraphs.forEachIndexed { j, para ->
                val b64 = Base64.getEncoder().encodeToString(para.toByteArray(Charsets.UTF_8))
                println("MOOD_AUDIT_V1|$name|${i+1}|${j+1}|$b64")
            } }
        }
    }

    @Test fun exportHighLowMixedProfilesForCrossReview() {
        val profiles = listOf(
            "HIGH" to signals(default = 4),
            "LOW" to signals(default = 0),
            "MIXED" to signals(1 to 4, 2 to 1, 6 to 3, 12 to 4, 14 to 0, 15 to 3, 19 to 1)
        )
        val outputs = profiles.map { (_, scores) ->
            requireNotNull(MoodCuriosityProfessionalReport.generate(archive(scores))).items.map { it.paragraphs.joinToString("\n") }
        }
        assertEquals(3, outputs.distinct().size)
        val encoder = java.util.Base64.getEncoder()
        profiles.forEach { (kind, scores) ->
            val rows = requireNotNull(MoodCuriosityProfessionalReport.generate(archive(scores))).items
            rows.forEachIndexed { index, item ->
                item.paragraphs.forEachIndexed { paragraph, body ->
                    val encoded = encoder.encodeToString(body.toByteArray(Charsets.UTF_8))
                    println("MOOD_AUDIT_V1|${kind}|${index+1}|${paragraph+1}|$encoded")
                }
            }
        }
    }
}
