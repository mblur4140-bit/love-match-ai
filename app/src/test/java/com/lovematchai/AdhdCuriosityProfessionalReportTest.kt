// App page: N/A — 테스트검사(137) ADHD 실제 전문 분석 검증
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AdhdCuriosityProfessionalReportTest {
    private val bank = OneStageQuestionBank.questions(OneStageTestId.ADHD)
    private fun id(n: Int) = "ADHD-${n.toString().padStart(2, '0')}"
    private fun uniform(value: Int) = bank.associate { it.id to value }
    private fun profile(): Map<String, Int> = uniform(1).toMutableMap().apply {
        listOf(1,2,19).forEach { this[id(it)] = 3 }
        listOf(3,20).forEach { this[id(it)] = 2 }
        listOf(7,9,23).forEach { this[id(it)] = 4 }
        listOf(4,22,6).forEach { this[id(it)] = 3 }
        this[id(8)] = 0
        this[id(24)] = 1
        this[id(16)] = 3
    }

    private fun archive(scores: Map<String, Int>): ArchivedAssessmentReport {
        val answers = bank.map { q -> q.choices.indexOfFirst { it.signal == scores.getValue(q.id) } }
        val result = OneStageScoring.analyze(OneStageTestId.ADHD, bank, answers)
        val evidence = result.domains.flatMap { it.evidence }.map {
            val raw = it.choiceTags.rawSignal!!.toDouble()
            ArchivedAnswerEvidence(
                questionId = it.questionId, domain = it.questionTags.facetLabel, prompt = it.prompt,
                selectedTexts = listOf(it.selectedText), selectedScores = listOf(raw), interpretedScore = raw,
                metric = it.choiceTags.metric.name, meaning = "SELF_REPORT", timeframe = it.questionTags.timeframe,
                facetId = it.questionTags.facetId, facetLabel = it.questionTags.facetLabel,
                contextTags = it.questionTags.contextTags.sorted(),
                semanticTags = (it.questionTags.semanticTags + it.choiceTags.semanticTags).distinct().sorted(),
                polarity = it.questionTags.polarity.name, evidenceWeight = it.questionTags.evidenceWeight, safetyConcern = false
            )
        }
        return ArchivedAssessmentReport(id = "adhd-fixture", route = 115, title = "ADHD", art = "adhd",
            createdAt = 0L, answered = bank.size, total = bank.size, preview = false, sample = false,
            generalHeading = "", generalText = result.generalText, professionalHeading = "",
            professionalText = result.professionalText, sections = emptyList(), disclaimer = "",
            answerEvidence = evidence)
    }

    @Test fun realCurrentBankArchiveProducesSevenIndividualAnswers() {
        val report = archive(profile())
        val rows = requireNotNull(AdhdCuriosityProfessionalReport.generate(report))
        assertEquals(CuriosityReportCatalog.area(115)!!.questions.map { it.id } + listOf(null), rows.map { it.questionId })
        assertTrue(rows.all { it.paragraphs.isNotEmpty() && it.paragraphs.all(String::isNotBlank) })
        assertTrue(rows[0].body.contains("집중 유지 65%"))
        assertTrue(rows[0].body.contains("정리·기억 55%"))
        assertTrue(rows[0].body.contains("시작·마무리 65%"))
        assertTrue(rows[1].body.contains("착수 100%"))
        assertTrue(rows[1].body.contains("마무리는 별개의 두 장면에서 반복 부담 0개"))
        assertTrue(rows[2].body.contains("흥미나 과제 방식에 따라"))
        assertTrue(rows[2].body.contains("직접 측정하지 않았습니다"))
        assertTrue(rows[3].body.contains("물건을 챙기는 두 장면 중 반복 부담은 2개"))
        assertTrue(rows[4].body.contains("읽기·긴 설명 75%"))
        assertTrue(rows[4].body.contains("별도 점수로 나눌 수는 없습니다"))
        assertTrue(rows[5].body.contains("의욕이나 게으름을 직접 평가한 자료는 아니므로"))
        assertTrue(rows[6].body.contains("어린 시절"))
        assertTrue(rows.none { row -> CuriosityProfessionalReportGoals.forRoute(115).any { it.body == row.body } })
    }

    @Test fun separatesStartingFromSustainingAndDoesNotInventInterestOrMotivation() {
        fun rows(s: Map<String,Int>) = requireNotNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(s))
        val easy = uniform(0)
        val startHard = easy.toMutableMap().apply { listOf(7,9,23).forEach { this[id(it)] = 4 } }
        val focusHard = easy.toMutableMap().apply { listOf(1,2,3,19,20).forEach { this[id(it)] = 4 } }
        assertTrue(rows(startHard)[5].body.contains("첫발을 떼는 과정에서 더 많은 부담"))
        assertTrue(rows(focusHard)[5].body.contains("시작하는 것은 비교적 수월"))
        assertEquals(rows(easy)[3], rows(startHard)[3])
        assertEquals(rows(easy)[4], rows(startHard)[4])
        val all = rows(uniform(4))
        assertTrue(all[0].body.contains("집중 유지 100%"))
        assertTrue(all[0].body.contains("진단 확률이 아닙니다"))
        assertTrue(all[2].body.contains("직접 측정하지 않았습니다"))
        assertTrue(rows(uniform(2))[1].body.contains("세 가지 시작 장면 모두"))
        assertTrue(rows(easy)[0].body.contains("ADHD가 없다고 확정할 수는 없습니다"))
    }

    @Test fun rejectsUnverifiedRecordsAndInvalidSignals() {
        val r = archive(profile())
        assertNotNull(AdhdCuriosityProfessionalReport.generate(r))
        assertNull(AdhdCuriosityProfessionalReport.generate(r.copy(sample=true)))
        assertNull(AdhdCuriosityProfessionalReport.generate(r.copy(preview=true)))
        assertNull(AdhdCuriosityProfessionalReport.generate(r.copy(route=114)))
        assertNull(AdhdCuriosityProfessionalReport.generate(r.copy(answerEvidence=r.answerEvidence.dropLast(1))))
        assertNull(AdhdCuriosityProfessionalReport.generate(r.copy(answerEvidence=r.answerEvidence.dropLast(1)+r.answerEvidence.first())))
        assertNull(AdhdCuriosityProfessionalReport.generate(r.copy(answerEvidence=listOf(r.answerEvidence.first().copy(prompt="old"))+r.answerEvidence.drop(1))))
        assertNull(AdhdCuriosityProfessionalReport.generate(r.copy(answerEvidence=listOf(r.answerEvidence.first().copy(meaning="PREFERENCE"))+r.answerEvidence.drop(1))))
        assertNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(uniform(5)))
        assertNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(uniform(1)-id(1)))
    }

    @Test fun syntheticProfilesRetainActualScoresAndSectionOrder() {
        val random = kotlin.random.Random(115)
        repeat(500) {
            val s = bank.associate { it.id to random.nextInt(5) }
            val rows = requireNotNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(s))
            assertEquals(7, rows.size)
            assertTrue(rows.all { it.paragraphs.isNotEmpty() && it.paragraphs.all(String::isNotBlank) })
            val focus = listOf(1,2,3,19,20).sumOf { s.getValue(id(it)) } * 5
            assertTrue(rows[0].body.contains("집중 유지 ${focus}%"))
        }
    }

    @Test fun exportActualProfessionalFixture() {
        val rows = requireNotNull(AdhdCuriosityProfessionalReport.generate(archive(profile())))
        val encoder = java.util.Base64.getEncoder()
        rows.forEachIndexed { index, row ->
            row.paragraphs.forEachIndexed { paragraph, body ->
                println("ADHD_AUDIT_V1|ACTUAL|${index+1}|${paragraph+1}|${encoder.encodeToString(body.toByteArray(Charsets.UTF_8))}")
            }
        }
    }
}
