// App page: N/A — 테스트검사(137) ADHD 실제 전문 분석 검증
package com.lovematchai

import com.lovematchai.AdhdLifeContextBank.Facet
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

    @Test fun productionGeneralAndProfessionalUseOnlyNewVerifiedNarratives() {
        val record = archive(profile()).copy(generalText = "OBSOLETE_GENERAL", professionalText = "OBSOLETE_PRO")
        val general = requireNotNull(ActiveAssessmentReports.items(record, false))
        val professional = requireNotNull(ActiveAssessmentReports.items(record, true))
        assertEquals(6, general.size)
        assertEquals(7, professional.size)
        assertEquals(professional.take(6).map { it.paragraphs.take(1) }, general.map { it.paragraphs })
        assertTrue(!assessmentReportPlainText(record, false).contains("OBSOLETE_"))
        assertTrue(!assessmentReportPlainText(record, true).contains("OBSOLETE_"))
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

    private fun life(vararg values: Pair<Facet, Int>): Map<String, Int?> {
        val byFacet = values.toMap()
        return AdhdLifeContextBank.questions.filter { it.facet in byFacet }
            .associate { it.id to byFacet.getValue(it.facet) }
    }

    @Test fun lifeBankHasSixteenIndependentFacetsAndFortyEightDistinctScenes() {
        val questions = AdhdLifeContextBank.questions
        assertEquals(48, questions.size)
        assertEquals(48, questions.map { it.id }.distinct().size)
        assertEquals(48, questions.map { it.prompt }.distinct().size)
        assertEquals(16, Facet.values().size)
        assertEquals(Facet.values().toSet(), questions.map { it.facet }.toSet())
        assertTrue(questions.groupBy { it.facet }.values.all { it.size == 3 })
        assertEquals(4, AdhdLifeContextBank.blocks.size)
        assertEquals((0..47).toList(), AdhdLifeContextBank.blocks.flatMap { (it.start until it.endExclusive).toList() })
        assertEquals(listOf(0,1,2,3,null), AdhdLifeContextBank.choices.map { it.score })
        val desire = life(Facet.DESIRE to 3)
        assertEquals(100, AdhdLifeContextBank.analyze(desire)!!.getValue(Facet.DESIRE).percent)
        assertTrue(AdhdLifeContextBank.analyze(desire - desire.keys.first())!!.isEmpty())
        assertTrue(AdhdLifeContextBank.analyze(desire + (desire.keys.first() to null))!!.isEmpty())
        assertNull(AdhdLifeContextBank.analyze(desire + ("unknown" to 3)))
        assertNull(AdhdLifeContextBank.analyze(desire + (desire.keys.first() to 4)))
    }

    @Test fun measuredInterestDistractionAndMotivationProduceDistinctReversedAnswers() {
        val r = archive(profile())
        val baseline = requireNotNull(AdhdCuriosityProfessionalReport.generate(r))
        val forward = life(Facet.INTEREST to 3, Facet.ROUTINE to 0, Facet.EXTERNAL to 3, Facet.INTERNAL to 0,
            Facet.DESIRE to 3, Facet.INITIATION to 0)
        val reverse = life(Facet.INTEREST to 0, Facet.ROUTINE to 3, Facet.EXTERNAL to 0, Facet.INTERNAL to 3,
            Facet.DESIRE to 0, Facet.INITIATION to 3)
        val a = requireNotNull(AdhdCuriosityProfessionalReport.generate(r, forward))
        val b = requireNotNull(AdhdCuriosityProfessionalReport.generate(r, reverse))
        assertTrue(a[2].body.contains("관심 활동 집중 유지 100%"))
        assertTrue(a[2].body.contains("반복 과제 집중 유지 0%"))
        assertTrue(a[2].body.contains("단조로운 일에서는"))
        assertTrue(b[2].body.contains("오히려 반복 과제"))
        assertTrue(b[2].body.contains("반복 과제 집중 유지 100%"))
        assertTrue(a[4].body.contains("외부 자극 분산 100%"))
        assertTrue(b[4].body.contains("내부 생각 분산 100%"))
        assertTrue(b[4].body.contains("조용한 상태에서도"))
        assertTrue(a[5].body.contains("수행 의욕 100%"))
        assertTrue(a[5].body.contains("실제 착수 0%"))
        assertTrue(a[5].body.contains("마음은 있는데 행동이 늦어지는"))
        assertTrue(b[5].body.contains("실제 착수 100%"))
        assertTrue(a[2].body.contains("직접 측정하지 않았습니다"))
        assertFalse(a[4].body.contains("별도 점수로 나눌 수는 없습니다"))
        assertFalse(a[5].body.contains("의욕이나 게으름을 직접 평가한 자료는 아니므로"))
        listOf(2,4,5).forEach { assertNotEquals(a[it],b[it]) }
        listOf(0,1,3).forEach { assertEquals(baseline[it],a[it]); assertEquals(baseline[it],b[it]) }
        assertEquals(baseline, AdhdCuriosityProfessionalReport.generate(r, forward.mapValues { null }))
        assertEquals(baseline, AdhdCuriosityProfessionalReport.generate(r, forward + ("unknown" to 3)))
        assertNull(AdhdCuriosityProfessionalReport.generate(r.copy(sample=true), forward))
        assertNull(AdhdCuriosityProfessionalReport.generate(r.copy(answerEvidence=emptyList()), forward))
    }

    @Test fun independentFacetEvidenceAndPairsDoNotLeakToUnrelatedAnswers() {
        val base = requireNotNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(profile()))
        val target = mapOf(Facet.DELAY to 1, Facet.URGENCY to 1, Facet.DESIRE to 5, Facet.INITIATION to 5,
            Facet.INTEREST to 2, Facet.ROUTINE to 2, Facet.EXTERNAL to 4, Facet.INTERNAL to 4,
            Facet.BELONGINGS to 3, Facet.SCHEDULE to 3, Facet.RESUME to 6, Facet.COMPLETION to 6,
            Facet.IMPACT to 0, Facet.MOOD to 0, Facet.SLEEP to 0, Facet.STRUCTURE to 6)
        Facet.values().forEach { facet ->
            val rows = requireNotNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(profile(), life(facet to 3)))
            val index = target.getValue(facet)
            assertTrue(rows[index].body.contains("${facet.label} 100%"))
            assertNotEquals(base[index], rows[index])
            (0..6).filter { it != index }.forEach { assertEquals(base[it], rows[it]) }
        }
        val pairs = listOf(Facet.DELAY to Facet.URGENCY, Facet.INTEREST to Facet.ROUTINE,
            Facet.EXTERNAL to Facet.INTERNAL, Facet.DESIRE to Facet.INITIATION,
            Facet.BELONGINGS to Facet.SCHEDULE, Facet.RESUME to Facet.COMPLETION, Facet.MOOD to Facet.SLEEP)
        pairs.forEach { (a,b) ->
            val index = target.getValue(a)
            val shapes = listOf(3 to 3,3 to 0,0 to 3,0 to 0,3 to 1)
            val bodies = shapes.map { (first,second) ->
                val answers = life(a to first,b to second)
                requireNotNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(profile(),answers))[index].body
            }
            // In addition to the four directional cases, a within-facet mixed context changes the narrative.
            val mixed = life(a to 3,b to 0).toMutableMap().apply {
                this[AdhdLifeContextBank.questions.first { it.facet == a }.id] = 0
            }
            val mixedBody = requireNotNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(profile(),mixed))[index].body
            assertEquals(4, bodies.take(4).distinct().size)
            assertFalse(mixedBody in bodies.take(4))
        }
    }

    @Test fun combinedProfilesKeepOriginalScoresAndActualFrequencyEvidence() {
        val random = kotlin.random.Random(20261229)
        repeat(1000) {
            val original = bank.associate { it.id to random.nextInt(5) }
            val extra = AdhdLifeContextBank.questions.associate { it.id to random.nextInt(5).takeIf { v -> v < 4 } }
            val rows = requireNotNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(original, extra))
            assertEquals(7, rows.size)
            assertTrue(rows.all { row -> row.paragraphs.all(String::isNotBlank) })
            val focus = listOf(1,2,3,19,20).sumOf { original.getValue(id(it)) } * 5
            assertTrue(rows[0].body.contains("집중 유지 ${focus}%"))
            assertTrue(rows[0].body.contains("진단 확률이 아닙니다") || rows[0].body.contains("판단할 수는 없습니다"))
            assertTrue(rows[6].body.contains("어린 시절"))
            val findings = AdhdLifeContextBank.analyze(extra).orEmpty()
            findings.values.forEach { assertTrue(rows.any { row -> row.body.contains(it.evidence) }) }
        }
    }

    @Test fun narrativeExplainsDivergentMemoryEvidenceWithoutReplacingOriginalScores() {
        fun rows(s: Map<String, Int>, vararg extra: Pair<Facet, Int>) =
            requireNotNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(s, life(*extra)))
        val conflicting = rows(profile(), Facet.BELONGINGS to 3, Facet.SCHEDULE to 0)
        val q4 = conflicting[3].body
        assertTrue(q4.contains("일정 기억 한 장면은 3/4"))
        assertTrue(q4.contains("일정·약속 기억 실수 0%"))
        assertTrue(q4.contains("방향이 다릅니다"))
        assertTrue(q4.contains("같은 측정이 아닙니다"))
        val reverse = rows(uniform(0), Facet.BELONGINGS to 3, Facet.SCHEDULE to 3)[3].body
        assertTrue(reverse.contains("일정 기억 한 장면은 0/4"))
        assertTrue(reverse.contains("일정·약속 기억 실수 100%"))
        assertTrue(reverse.contains("물건 위치·준비 실수의 방향이 다릅니다"))
        assertTrue(reverse.contains("일정·약속 지표는 방향이 다릅니다"))
        val consistent = rows(profile(), Facet.BELONGINGS to 3, Facet.SCHEDULE to 3)[3].body
        assertFalse(consistent.contains("방향이 다릅니다"))
        val missing = rows(profile(), Facet.BELONGINGS to 3)[3].body
        assertFalse(missing.contains("보강 일정·약속 지표는 방향이 다릅니다"))
    }

    @Test fun supplementedNarrativeAddsDistinctScenesAndCompactResourceSynthesis() {
        val lifeAnswers = life(Facet.DELAY to 3, Facet.URGENCY to 3, Facet.DESIRE to 3, Facet.INITIATION to 0,
            Facet.INTEREST to 3, Facet.ROUTINE to 0, Facet.EXTERNAL to 3, Facet.INTERNAL to 0,
            Facet.BELONGINGS to 3, Facet.SCHEDULE to 0, Facet.RESUME to 2, Facet.COMPLETION to 3,
            Facet.IMPACT to 2, Facet.MOOD to 1, Facet.SLEEP to 2, Facet.STRUCTURE to 3)
        val rows = requireNotNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(profile(), lifeAnswers))
        assertTrue(rows[0].paragraphs.first().contains("집중 유지 65%"))
        assertTrue(rows[0].paragraphs.first().contains("즉각 반응 조절 25%"))
        assertTrue(rows[2].body.contains("끝이 잘 보이지 않는 서류 작업"))
        assertTrue(rows[4].body.contains("읽던 줄을 다시 찾아야"))
        assertTrue(rows[5].body.contains("의욕은 목적지를 정하는 나침반"))
        assertFalse(rows[5].body.contains("마감"))
        assertTrue(rows[6].body.contains("중단 후 복귀 67%"))
        assertTrue(rows[6].body.contains("마무리 행동 100%"))
        assertTrue(rows[6].body.contains("구조화 환경 활용 100%"))
        assertTrue(rows[6].body.contains("어린 시절"))
        assertFalse(rows[6].body.contains("관심 활동 집중 유지"))
        assertFalse(rows[6].body.contains("활동 조절 25%"))
        assertFalse(rows[6].body.contains("해내고 싶은 마음과 첫 행동은 엇갈리지만"))
        assertEquals(1, rows[6].paragraphs.count { it.contains("어린 시절") })
        // The same question order and unaffected Q2 baseline are retained without length gates.
        assertEquals(requireNotNull(AdhdCuriosityProfessionalReport.fromVerifiedSignals(profile())).map { it.questionId },
            rows.map { it.questionId })
    }

    @Test fun exportSupplementedProfessionalFixture() {
        val extra = life(Facet.DELAY to 3, Facet.URGENCY to 3, Facet.DESIRE to 3, Facet.INITIATION to 0,
            Facet.INTEREST to 3, Facet.ROUTINE to 0, Facet.EXTERNAL to 3, Facet.INTERNAL to 0,
            Facet.BELONGINGS to 3, Facet.SCHEDULE to 0, Facet.RESUME to 2, Facet.COMPLETION to 3,
            Facet.IMPACT to 2, Facet.MOOD to 1, Facet.SLEEP to 2, Facet.STRUCTURE to 3)
        val rows = requireNotNull(AdhdCuriosityProfessionalReport.generate(archive(profile()),extra))
        val encoder = java.util.Base64.getEncoder()
        rows.forEachIndexed { index,row -> row.paragraphs.forEachIndexed { paragraph,body ->
            println("ADHD_AUDIT_V1|LIFE_V1|${index+1}|${paragraph+1}|${encoder.encodeToString(body.toByteArray(Charsets.UTF_8))}")
        } }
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

    @Test fun exportHighLowMixedProfilesForCrossReview() {
        val mixed = uniform(2).toMutableMap().apply {
            listOf(1,2,3,19,20,16,17,18,29,30).forEach { this[id(it)] = 4 }
            listOf(4,5,6,21,22,10,11,12,25,26).forEach { this[id(it)] = 0 }
        }
        val profiles = listOf("HIGH" to uniform(4), "LOW" to uniform(0), "MIXED" to mixed)
        val outputs = profiles.map { (_, scores) ->
            requireNotNull(AdhdCuriosityProfessionalReport.generate(archive(scores))).map { it.paragraphs.joinToString("\n") }
        }
        assertEquals(3, outputs.distinct().size)
        val mixedRows = requireNotNull(AdhdCuriosityProfessionalReport.generate(archive(mixed)))
        assertTrue(mixedRows[0].paragraphs.joinToString(" ").contains("집중 유지"))
        assertTrue(mixedRows[0].paragraphs.joinToString(" ").contains("기다림·전환"))
        assertTrue(mixedRows[0].paragraphs.joinToString(" ").contains("정리·기억"))
        val encoder = java.util.Base64.getEncoder()
        profiles.forEach { (kind, scores) ->
            val rows = requireNotNull(AdhdCuriosityProfessionalReport.generate(archive(scores)))
            rows.forEachIndexed { index, item ->
                item.paragraphs.forEachIndexed { paragraph, body ->
                    val encoded = encoder.encodeToString(body.toByteArray(Charsets.UTF_8))
                    println("ADHD_AUDIT_V1|${kind}|${index+1}|${paragraph+1}|$encoded")
                }
            }
        }
    }
}
