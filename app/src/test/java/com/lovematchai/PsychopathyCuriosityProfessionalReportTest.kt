// App page: N/A — 테스트검사(137) PSYCHOPATHY 실제 전문 분석 검증
package com.lovematchai

import com.lovematchai.PsychopathyLifeContextBank.Facet
import org.junit.Assert.*
import org.junit.Test

class PsychopathyCuriosityProfessionalReportTest {
    private val bank = OneStageQuestionBank.questions(OneStageTestId.PSYCHOPATHY)
    private fun id(n: Int) = "PSY-${n.toString().padStart(2, '0')}"
    private fun uniform(value: Int) = bank.associate { it.id to value }
    private fun profile(): Map<String, Int> = uniform(1).toMutableMap().apply {
        listOf(5,8,11,15,16,18,20,28,29,31,32).forEach { this[id(it)] = 3 }
        listOf(17,33).forEach { this[id(it)] = 4 }
    }

    private fun archive(scores: Map<String, Int>): ArchivedAssessmentReport {
        val answers = bank.map { q -> q.choices.indexOfFirst { it.signal == scores.getValue(q.id) } }
        val result = OneStageScoring.analyze(OneStageTestId.PSYCHOPATHY, bank, answers)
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
        return ArchivedAssessmentReport(id = "psy-fixture", route = 116, title = "사이코패스 성향", art = "psych",
            createdAt = 0L, answered = bank.size, total = bank.size, preview = false, sample = false,
            generalHeading = "", generalText = result.generalText, professionalHeading = "",
            professionalText = result.professionalText, sections = emptyList(), disclaimer = "",
            answerEvidence = evidence)
    }

    private fun life(vararg values: Pair<Facet, Int>): Map<String, Int?> {
        val byFacet = values.toMap()
        return PsychopathyLifeContextBank.questions.filter { it.facet in byFacet }
            .associate { it.id to byFacet.getValue(it.facet) }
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

    @Test fun originalArchiveIsVerifiedAndSevenQuestionsUseActualResponseSignals() {
        assertEquals(35, bank.size)
        val rows = requireNotNull(PsychopathyCuriosityProfessionalReport.generate(archive(profile())))
        assertEquals(CuriosityReportCatalog.area(116)!!.questions.map { it.id } + listOf(null), rows.map { it.questionId })
        assertTrue(rows.all { it.paragraphs.isNotEmpty() && it.paragraphs.all(String::isNotBlank) })
        assertTrue(rows[0].paragraphs.first().startsWith("자기중심성 관련 선택"))
        assertTrue(rows[1].paragraphs.first().startsWith("속상하거나 곤란한 사람을 마주한 장면은"))
        assertTrue(rows[2].paragraphs.first().startsWith("내 말이나 선택이 상대에게 상처나 불편을 주었다는 사실을 알게 된 장면은"))
        assertTrue(rows[3].paragraphs.first().startsWith("공동의 이익과 부담을 나누는 장면은"))
        assertTrue(rows[4].paragraphs.first().startsWith("눈앞의 이익과 장기 신뢰가 맞서는 장면은"))
        assertTrue(rows[5].paragraphs.first().startsWith("다른 입장이나 곤란한 상대를 마주한 장면은"))
        assertTrue(rows[6].paragraphs.first().startsWith("네 영역은"))
        assertFalse(rows.any { it.body.contains("측정된 생활 지표는") })
        assertTrue(rows[0].body.contains("자기중심성 관련 선택 42%"))
        assertTrue(rows[0].paragraphs.first().contains("물질·보상 지향 관련 선택 42%"))
        assertTrue(rows[0].paragraphs.first().contains("냉담성 관련 선택 69%"))
        assertTrue(rows[0].paragraphs.first().contains("충동성 관련 선택 25%"))
        assertTrue(rows.none { row -> listOf("질문에서", "별도의 질문", "기존 질문", "응답이", "응답을", "응답은").any(row.body::contains) })
        assertTrue(rows[0].body.contains("자기중심성 관련 선택 42%"))
        assertTrue(rows[0].body.contains("물질·보상 지향 관련 선택 42%"))
        assertTrue(rows[0].body.contains("냉담성 관련 선택 69%"))
        assertTrue(rows[0].body.contains("충동성 관련 선택 25%"))
        assertTrue(rows[0].body.contains("사이코패스 여부를 판정할 수는 없습니다"))
        assertTrue(rows[1].body.contains("타인의 실제 감정을 함께 느낀 강도가 아니라"))
        assertTrue(rows[2].body.contains("죄책감 자체를 측정한 결과는 아닙니다"))
        assertTrue(rows[3].body.contains("실제 피해나 이용 행위를 이 결과만으로 단정할 수는 없습니다"))
        assertTrue(rows[4].body.contains("사실과 다른 말을 얼마나 자주 하는지"))
        assertTrue(rows[5].body.contains("감정을 정확히 읽는 능력"))
        // Each answer should add a concrete, question-specific scene rather than padding to a fixed length.
        assertTrue(rows[2].body.contains("공동 작업에서 전달이 늦어 동료 일정이 밀렸다면"))
        assertTrue(rows[3].body.contains("친구와 여행 경비를 나누거나 팀 과제의 역할을 정할 때"))
        assertTrue(rows[4].body.contains("예약 변경이나 업무 지연이 생겼을 때"))
        assertTrue(rows[5].body.contains("회의에서 동료가 말수가 줄었을 때"))
        assertTrue(rows[6].body.contains("범죄·위험도를 판정하지 않습니다"))
        assertTrue(rows.none { row -> CuriosityProfessionalReportGoals.forRoute(116).any { it.body == row.body } })
    }

    @Test fun rejectsWrongIncompleteOrTamperedArchiveAndInvalidSupplement() {
        val r = archive(profile())
        val extras = life(Facet.RESONANCE to 3)
        val baseline = requireNotNull(PsychopathyCuriosityProfessionalReport.generate(r))
        assertNull(PsychopathyCuriosityProfessionalReport.generate(r.copy(sample=true),extras))
        assertNull(PsychopathyCuriosityProfessionalReport.generate(r.copy(preview=true),extras))
        assertNull(PsychopathyCuriosityProfessionalReport.generate(r.copy(route=115),extras))
        assertNull(PsychopathyCuriosityProfessionalReport.generate(r.copy(answerEvidence=r.answerEvidence.dropLast(1)),extras))
        assertNull(PsychopathyCuriosityProfessionalReport.generate(r.copy(answerEvidence=r.answerEvidence.dropLast(1)+r.answerEvidence.first()),extras))
        assertNull(PsychopathyCuriosityProfessionalReport.generate(r.copy(answerEvidence=listOf(r.answerEvidence.first().copy(prompt="old"))+r.answerEvidence.drop(1)),extras))
        assertNull(PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(uniform(5)))
        assertNull(PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(uniform(1)-id(1)))
        assertEquals(baseline,PsychopathyCuriosityProfessionalReport.generate(r,extras + ("unknown" to 3)))
        assertEquals(baseline,PsychopathyCuriosityProfessionalReport.generate(r,extras.mapValues { null }))
    }

    @Test fun lifeBankHasSixteenIndependentFacetsFortyEightScenesAndCompleteEvidenceOnly() {
        val q = PsychopathyLifeContextBank.questions
        assertEquals(48, q.size)
        assertEquals(48, q.map { it.id }.distinct().size)
        assertEquals(48, q.map { it.prompt }.distinct().size)
        assertEquals(16,Facet.values().size)
        assertTrue(q.groupBy { it.facet }.values.all { it.size == 3 })
        assertEquals((0..47).toList(),PsychopathyLifeContextBank.blocks.flatMap { (it.start until it.endExclusive).toList() })
        assertEquals(listOf(0,1,2,3,null),PsychopathyLifeContextBank.choices.map { it.score })
        val one = life(Facet.RESONANCE to 3)
        assertEquals(100,PsychopathyLifeContextBank.analyze(one)!!.getValue(Facet.RESONANCE).percent)
        assertTrue(PsychopathyLifeContextBank.analyze(one-one.keys.first())!!.isEmpty())
        val partial = requireNotNull(PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(profile(), one))
        assertTrue(partial[1].body.contains("두 번째 지표는 확인 가능한 생활 정보가 부족해 비교하지 않습니다"))
        assertFalse(partial[1].body.contains("유효 응답"))
        val partialRemorse = requireNotNull(PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(profile(), life(Facet.REMORSE to 3)))
        assertTrue(partialRemorse[2].body.contains("잘못 뒤 미안함 100%"))
        assertFalse(partialRemorse.any { it.body.contains("null") })
        assertTrue(PsychopathyLifeContextBank.analyze(one+(one.keys.first() to null))!!.isEmpty())
        assertNull(PsychopathyLifeContextBank.analyze(one+(one.keys.first() to 4)))
        assertNull(PsychopathyLifeContextBank.analyze(one+("bad" to 3)))
    }

    @Test fun reversingTheIndependentFeelingsAndActionsChangesOnlyRelevantAnswers() {
        val r = archive(profile())
        val base = requireNotNull(PsychopathyCuriosityProfessionalReport.generate(r))
        val first = life(Facet.RESONANCE to 0,Facet.CARE to 3,Facet.REMORSE to 0,Facet.RESPONSIBILITY to 3,
            Facet.REPAIR to 3,Facet.REPEAT to 0,Facet.GAIN to 3,Facet.UNFAIR to 0,Facet.CONSENT to 3,Facet.FAIRNESS to 3,
            Facet.DECEPTION to 3,Facet.DISCOMFORT to 0,Facet.HONESTY to 2,Facet.TRUST to 3,
            Facet.PERSPECTIVE to 3,Facet.VERIFY to 0)
        val reverse = first.mapValues { 3-it.value!! }
        val a = requireNotNull(PsychopathyCuriosityProfessionalReport.generate(r,first))
        val b = requireNotNull(PsychopathyCuriosityProfessionalReport.generate(r,reverse))
        assertTrue(a[1].paragraphs.first().startsWith("속상하거나 곤란한 사람을 마주한 장면은"))
        assertTrue(a[1].paragraphs.first().contains("정서 함께 느끼기 0% · 배려·실질적 도움 100%라는 조합이 드러나"))
        assertTrue(a[2].paragraphs.first().startsWith("내 말이나 선택이 상대에게 상처나 불편을 주었다는 사실을 알게 된 장면은"))
        assertTrue(a[2].paragraphs.first().contains("잘못 뒤 미안함 0% · 책임 인정 100% · 피해 수습 행동 100% · 알고도 같은 실수 반복 0%라는 조합이 드러나"))
        assertTrue(a[2].paragraphs[1].contains("공동 작업에서 전달이 늦어 동료 일정이 밀렸다면"))
        assertTrue(a[2].paragraphs[2].contains("책임을 인정하고 피해를 수습하는 행동은 마음속 죄책감과 다른 차원"))
        assertTrue(a[3].paragraphs.first().startsWith("공동의 이익과 부담을 나누는 장면은"))
        assertTrue(a[3].paragraphs.first().contains("자기 이익 우선 100% · 상대 부담을 알면서 이득 취함 0%"))
        assertTrue(a[3].paragraphs[1].contains("친구와 여행 경비를 나누거나 팀 과제의 역할을 정할 때"))
        assertTrue(a[3].paragraphs[2].contains("공정성은 결과뿐 아니라 결정 전에 상대의 동의와 실제 부담을 확인하는 과정에서도 드러납니다"))
        assertTrue(a[4].paragraphs.first().startsWith("눈앞의 이익과 장기 신뢰가 맞서는 장면은"))
        assertTrue(a[4].paragraphs.first().contains("사실과 다른 말 100% · 거짓말 뒤 불편함 0%"))
        assertTrue(a[4].paragraphs[1].contains("예약 변경이나 업무 지연이 생겼을 때"))
        assertTrue(a[4].paragraphs[2].contains("눈앞의 이익을 택한 것만으로 거짓말을 단정할 수는 없습니다"))
        assertTrue(a[5].paragraphs.first().startsWith("다른 입장이나 곤란한 상대를 마주한 장면은"))
        assertTrue(a[5].paragraphs.first().contains("상대 관점 살피기 100% · 감정 직접 확인 0%"))
        assertTrue(a[5].paragraphs[1].contains("회의에서 동료가 말수가 줄었을 때"))
        assertTrue(a[5].paragraphs[2].contains("상대의 입장을 고려하려는 태도만으로 감정을 정확히 읽는 능력을 판단할 수는 없습니다"))
        assertTrue(a[6].paragraphs.first().startsWith("네 영역은"))
        assertTrue(a[6].paragraphs[1].contains("잘못 뒤 미안함 0% · 책임 인정 100% · 피해 수습 행동 100%라는 조합이 드러나"))
        assertFalse(a.any { row -> row.body.contains("측정된 생활 지표는") })
        assertTrue(a[1].paragraphs[1].contains("가까운 친구가 이별 이야기를 꺼냈을 때"))
        assertTrue(a[2].paragraphs[1].contains("공동 작업에서 전달이 늦어 동료 일정이 밀렸다면"))
        assertTrue(a[3].paragraphs[1].contains("친구와 여행 경비를 나누거나 팀 과제의 역할을 정할 때"))
        assertTrue(a[4].paragraphs[1].contains("예약 변경이나 업무 지연이 생겼을 때"))
        assertTrue(a[5].paragraphs[1].contains("회의에서 동료가 말수가 줄었을 때"))
        assertTrue(a[6].paragraphs[1].contains("공동 작업에서 일정에 차질을 만든 뒤"))
        assertTrue(a[1].body.contains("정서 함께 느끼기 0%") && a[1].body.contains("배려·실질적 도움 100%"))
        assertTrue(a[1].body.contains("같은 감정을 느끼지 않아도"))
        assertTrue(b[1].body.contains("실질적인 도움을 제안하거나 실행하는 경험은 적습니다"))
        assertTrue(a[2].body.contains("잘못 뒤 미안함 0%") && a[2].body.contains("책임 인정 100%"))
        assertTrue(b[2].body.contains("자신의 몫을 명확히 인정하는 경험은 적습니다"))
        assertTrue(a[3].body.contains("목표 지향과 부당한 이용을 구분"))
        assertTrue(b[3].body.contains("상대가 부당하게 부담") || b[3].body.contains("상대의 부당한 부담"))
        assertTrue(a[4].body.contains("사실과 다른 말 100%") && a[4].body.contains("거짓말 뒤 불편함 0%"))
        assertTrue(b[4].body.contains("사실과 다른 말을 한 경험은 적지만"))
        assertTrue(a[5].body.contains("추측이 맞는지 직접 확인하는 경험은 적습니다"))
        assertTrue(a[2].body.contains("공동 작업에서 전달이 늦어 동료 일정이 밀렸다면"))
        assertFalse(a[2].body.contains("약속을 어긴 뒤 미안했는지"))
        assertTrue(a[3].body.contains("친구와 여행 경비를 나누거나 팀 과제의 역할을 정할 때"))
        assertFalse(a[3].body.contains("공동의 성과를 정할 때 상대의 동의와 부담"))
        assertTrue(a[4].body.contains("예약 변경이나 업무 지연이 생겼을 때"))
        assertFalse(a[4].body.contains("실수나 불리한 상황에서 중요한 사실을 어떻게 설명했는지"))
        assertTrue(a[5].body.contains("회의에서 동료가 말수가 줄었을 때"))
        assertFalse(a[5].body.contains("상대가 말을 멈췄을 때 어떤 감정인지 추측할 수 있지만"))
        assertTrue(a.none { row -> row.body.contains("기존 응답:") || row.body.contains("추가 생활 응답") || row.body.contains("35개 기존 응답") })
        assertTrue(a.none { row -> row.body.contains("응답") || row.body.contains("질문에서") || row.body.contains("별도의 질문") || row.body.contains("보고했지만") })
        assertTrue(b.none { row -> row.body.contains("응답") || row.body.contains("질문에서") || row.body.contains("별도의 질문") })
        assertEquals(3, a[6].paragraphs.size)
        assertTrue(a[6].body.contains("미안함은 적어도 책임 인정과 피해 수습은 자주 나타납니다"))
        assertFalse(a[6].body.contains("자기 이익을 먼저 고려해도 상대의 부담을 줄이고 선택권과 공정성을 지키는 모습입니다"))
        assertFalse(a[6].body.contains("관계에서는 상대가 동의한 조건을 존중하는 것"))
        assertFalse(a[4].body.contains("보고했지만"))
        assertNotEquals(base[6],a[6])
        assertNotEquals(base[6],b[6])
        assertTrue(a[1].body.contains("속상하거나 곤란한 사람을 마주한 장면은"))
        assertTrue(a[2].body.contains("내 말이나 선택이 상대에게 상처나 불편을 주었다는 사실을 알게 된 장면은"))
        assertTrue(a[3].body.contains("공동의 이익과 부담을 나누는 장면은"))
        assertTrue(a[4].body.contains("눈앞의 이익과 장기 신뢰가 맞서는 장면은"))
        assertTrue(a[5].body.contains("다른 입장이나 곤란한 상대를 마주한 장면은"))
        assertTrue(b[5].body.contains("상대에게 직접 묻고 확인하는 행동은 많습니다"))
        (1..5).forEach { assertNotEquals(a[it],b[it]) }

    }

    @Test fun everyFacetChangesOnlyItsTargetUnlessAnEvidenceBasedCombinationExists() {
        val base = requireNotNull(PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(profile()))
        val target = mapOf(Facet.RESONANCE to 1,Facet.CARE to 1,Facet.PERSPECTIVE to 5,Facet.VERIFY to 5,
            Facet.REMORSE to 2,Facet.RESPONSIBILITY to 2,Facet.REPAIR to 2,Facet.REPEAT to 2,
            Facet.GAIN to 3,Facet.UNFAIR to 3,Facet.CONSENT to 3,Facet.FAIRNESS to 3,
            Facet.DECEPTION to 4,Facet.DISCOMFORT to 4,Facet.HONESTY to 4,Facet.TRUST to 4)
        target.forEach { (f,index) ->
            val rows = requireNotNull(PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(profile(), life(f to 3)))
            assertTrue(rows[index].body.contains("${f.label} 100%"))
            assertNotEquals(base[index],rows[index])
            (0..6).filter { it != index }.forEach { assertEquals(base[it],rows[it]) }
        }
        val pairs = listOf(Facet.RESONANCE to Facet.CARE,Facet.PERSPECTIVE to Facet.VERIFY,
            Facet.REMORSE to Facet.RESPONSIBILITY,Facet.REPAIR to Facet.REPEAT,
            Facet.GAIN to Facet.UNFAIR,Facet.CONSENT to Facet.FAIRNESS,
            Facet.DECEPTION to Facet.DISCOMFORT,Facet.HONESTY to Facet.TRUST)
        pairs.forEach { (a,b) ->
            val index = target.getValue(a)
            val bodies = listOf(3 to 3,3 to 0,0 to 3,0 to 0).map { (x,y) ->
                requireNotNull(PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(profile(),life(a to x,b to y)))[index].body
            }
            assertEquals(4,bodies.distinct().size)
            val mixed = life(a to 3,b to 0).toMutableMap().apply { this[PsychopathyLifeContextBank.questions.first { it.facet == a }.id] = 0 }
            assertFalse(requireNotNull(PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(profile(),mixed))[index].body in bodies)
        }
    }

    @Test fun q7UnfairBurdenCrossFindingMatchesTheMeasuredDirection() {
        val r = archive(profile())
        val unfair = requireNotNull(PsychopathyCuriosityProfessionalReport.generate(
            r, life(Facet.UNFAIR to 3, Facet.CONSENT to 0, Facet.REPAIR to 0)
        ))[6].body
        assertTrue(unfair.contains("상대의 부당한 부담을 알면서 선택을 유지하는 경험이 자주 나타나고"))
        assertTrue(unfair.contains("선택권 존중과 피해 수습 행동은 드물게 나타납니다"))
        assertFalse(unfair.contains("선택권·공정성은 자주 지켜집니다"))

        val fair = requireNotNull(PsychopathyCuriosityProfessionalReport.generate(
            r, life(Facet.UNFAIR to 0, Facet.CONSENT to 3, Facet.REPAIR to 3)
        ))[6].body
        assertFalse(fair.contains("상대의 부당한 부담을 알면서 선택을 유지하는 경험이 자주 나타나고"))
    }
    @Test fun syntheticProfilesRetainOriginalScoresAndAllCompleteSupplementEvidence() {
        val random = kotlin.random.Random(116)
        repeat(1000) {
            val original = bank.associate { it.id to random.nextInt(5) }
            val extra = PsychopathyLifeContextBank.questions.associate { it.id to random.nextInt(5).takeIf { v -> v < 4 } }
            val rows = requireNotNull(PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(original,extra))
            assertEquals(7,rows.size)
            assertTrue(rows.all { row -> row.paragraphs.isNotEmpty() && row.paragraphs.all(String::isNotBlank) })
            val self = kotlin.math.round((listOf(1,2,3,4,5,6,7,28,29).map { original.getValue(id(it)) }.average()*25)).toInt()
            assertTrue(rows[0].body.contains("자기중심성 관련 선택 ${self}%"))
            assertTrue(rows[0].body.contains("임상 확률이나 일반 인구 순위가 아닙니다"))
            assertTrue(rows[6].body.contains("범죄·위험도를 판정하지 않습니다"))
            PsychopathyLifeContextBank.analyze(extra).orEmpty().values.forEach { finding ->
                assertTrue(rows.any { row -> row.body.contains(finding.evidence) })
            }
        }
    }

    @Test fun actualAssessmentProfessionalCopyUsesTheSevenItemDiscoveryReport() {
        val report = archive(profile())
        val expected = requireNotNull(PsychopathyCuriosityProfessionalReport.generate(report))
        val copied = assessmentReportPlainText(report, professional = true)

        assertTrue(copied.contains(ActiveAssessmentReports.heading(report, true)))
        expected.forEachIndexed { index, item ->
            assertTrue("missing discovery report item ${index + 1}", item.paragraphs.all(copied::contains))
        }
        assertFalse(copied.contains("의견이 엇갈리는 장면에서 목표를 판단하는 경험"))
    }

    @Test fun empathyScenesFollowMeasuredDirectionsAndHaveCompleteSentences() {
        fun row(resonance: Int, care: Int) = requireNotNull(PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(
            profile(), life(Facet.RESONANCE to resonance, Facet.CARE to care)))[1]
        val lowFeelingHighCare = row(0, 3)
        val highFeelingLowCare = row(3, 0)
        val bothHigh = row(3, 3)
        val bothLow = row(0, 0)
        assertTrue(lowFeelingHighCare.paragraphs[1].contains("마음이 똑같이 가라앉지 않더라도"))
        assertTrue(highFeelingLowCare.paragraphs[1].contains("마음이 함께 무거워지더라도"))
        assertTrue(bothHigh.paragraphs[1].contains("실질적인 도움을 주는 모습이 함께"))
        assertTrue(bothLow.paragraphs[1].contains("감정을 억지로 흉내 내기보다"))
        assertEquals(4, listOf(lowFeelingHighCare, highFeelingLowCare, bothHigh, bothLow).map { it.paragraphs[1] }.distinct().size)
        assertTrue(listOf(lowFeelingHighCare, highFeelingLowCare, bothHigh, bothLow).all { it.paragraphs.first().endsWith(".") })
    }

    @Test fun synthesisKeepsSpecificUnfairnessAndTrustConcernsEvenWithPositiveEvidence() {
        val mixed = life(Facet.REMORSE to 0, Facet.RESPONSIBILITY to 3, Facet.REPAIR to 3,
            Facet.DECEPTION to 3, Facet.DISCOMFORT to 0, Facet.TRUST to 0)
        fun synthesis(extra: Map<String, Int?>) = requireNotNull(PsychopathyCuriosityProfessionalReport.fromVerifiedSignals(profile(), extra))[6]
        val one = synthesis(mixed)
        assertTrue(one.body.contains("신뢰를 지키는 행동도 드뭅니다"))
        assertFalse(one.body.contains("미안함은 적어도 책임 인정과 피해 수습은 자주 나타납니다"))
        val two = synthesis(life(Facet.UNFAIR to 3, Facet.CONSENT to 0, Facet.REPAIR to 0,
            Facet.DECEPTION to 3, Facet.DISCOMFORT to 0, Facet.TRUST to 0,
            Facet.PERSPECTIVE to 3, Facet.VERIFY to 3, Facet.CARE to 3))
        assertTrue(two.body.contains("선택권 존중과 피해 수습 행동은 드물게 나타납니다"))
        assertTrue(two.body.contains("신뢰를 지키는 행동도 드뭅니다"))
        assertTrue(two.body.contains("범죄·위험도를 판정하지 않습니다"))
        assertEquals(3, two.paragraphs.size)
        val repaired = synthesis(life(Facet.REMORSE to 0, Facet.RESPONSIBILITY to 3, Facet.REPAIR to 3))
        assertTrue(repaired.body.contains("이후 실제 변화"))
        assertFalse(repaired.body.contains("신뢰를 지키는 행동도 드뭅니다"))
    }

    @Test fun exportProfessionalFixtures() {
        val r = archive(profile())
        val extra = life(Facet.RESONANCE to 0,Facet.CARE to 3,Facet.PERSPECTIVE to 3,Facet.VERIFY to 0,
            Facet.REMORSE to 0,Facet.RESPONSIBILITY to 3,Facet.REPAIR to 3,Facet.REPEAT to 0,
            Facet.GAIN to 3,Facet.UNFAIR to 0,Facet.CONSENT to 3,Facet.FAIRNESS to 3,
            Facet.DECEPTION to 3,Facet.DISCOMFORT to 0,Facet.HONESTY to 2,Facet.TRUST to 3)
        val encoder = java.util.Base64.getEncoder()
        listOf("ACTUAL" to requireNotNull(PsychopathyCuriosityProfessionalReport.generate(r)),
            "LIFE_V1" to requireNotNull(PsychopathyCuriosityProfessionalReport.generate(r,extra))).forEach { (kind,rows) ->
            rows.forEachIndexed { index,row -> row.paragraphs.forEachIndexed { paragraph,body ->
                println("PSY_AUDIT_V1|$kind|${index+1}|${paragraph+1}|${encoder.encodeToString(body.toByteArray(Charsets.UTF_8))}")
            } }
        }
    }

    @Test fun exportHighLowMixedProfilesForCrossReview() {
        val mixed = uniform(2).toMutableMap().apply {
            listOf(8,9,10,11,12,13,14,30,31).forEach { this[id(it)] = 0 }
            listOf(15,16,17,18,19,20,21,32,33).forEach { this[id(it)] = 4 }
        }
        val profiles = listOf("HIGH" to uniform(4), "LOW" to uniform(0), "MIXED" to mixed)
        val outputs = profiles.map { (_, scores) ->
            requireNotNull(PsychopathyCuriosityProfessionalReport.generate(archive(scores))).map { it.paragraphs.joinToString("\n") }
        }
        assertEquals(3, outputs.distinct().size)
        val mixedRows = requireNotNull(PsychopathyCuriosityProfessionalReport.generate(archive(mixed)))
        assertTrue(mixedRows[0].paragraphs.joinToString(" ").contains("냉담성 관련 선택 100%"))
        assertTrue(mixedRows[0].paragraphs.joinToString(" ").contains("물질·보상 지향 관련 선택 0%"))
        val encoder = java.util.Base64.getEncoder()
        profiles.forEach { (kind, scores) ->
            val rows = requireNotNull(PsychopathyCuriosityProfessionalReport.generate(archive(scores)))
            rows.forEachIndexed { index, item ->
                item.paragraphs.forEachIndexed { paragraph, body ->
                    val encoded = encoder.encodeToString(body.toByteArray(Charsets.UTF_8))
                    println("PSY_AUDIT_V1|${kind}|${index+1}|${paragraph+1}|$encoded")
                }
            }
        }
    }
}
