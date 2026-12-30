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

    @Test fun allSeventeenProductionReportsUseOnlyNewNarratives() {
        for (route in DraftTrialNarratives.routes) {
            val report = fixture(DraftAssessmentBank.tests.single { it.route == route }).copy(
                generalHeading = "OBSOLETE_HEADING", generalText = "OBSOLETE_GENERAL",
                professionalText = "OBSOLETE_PRO")
            val professional = requireNotNull(ActiveAssessmentReports.items(report, true))
            val general = requireNotNull(ActiveAssessmentReports.items(report, false))
            assertEquals(7, professional.size)
            assertEquals(6, general.size)
            assertEquals(professional.take(6).map { it.title }, general.map { it.title })
            val independent = DraftGeneralNarratives.generate(report)
            if (route in DraftGeneralNarratives.routes) {
                val questionIds = requireNotNull(CuriosityReportCatalog.area(route)).questions.map { it.id }
                assertEquals(questionIds.toSet(), independent.keys)
                assertEquals(questionIds.map { listOf(independent.getValue(it)) }, general.map { it.paragraphs })
                assertTrue(general.indices.all { general[it].paragraphs != professional[it].paragraphs.take(1) })
            } else {
                assertEquals(professional.take(6).map { it.paragraphs.take(1) }, general.map { it.paragraphs })
            }
            assertTrue(general.all { it.references.isEmpty() && it.evidenceLabels.isEmpty() })
            for (mode in listOf(false, true)) {
                val copied = assessmentReportPlainText(report, mode)
                assertTrue(!copied.contains("OBSOLETE_"))
                assertTrue(!copied.contains(ActiveAssessmentReports.unavailable))
            }
        }
    }

    @Test fun everydayExamplesRemainInHighAndLowProfilesOfEmotionEmpathyAndAutism() {
        val cases = mapOf(
            133 to (listOf("약속이 갑자기 취소", "친구가 무심하게", "회의 뒤 어깨", "가족과 말다툼", "짧은 메시지", "지금은 해결책보다") to
                listOf("퇴근 후 마음이 무거운데", "가족 모임에서", "친구와 통화를 마치고", "대화가 끝난 후", "가족이 도와줄 수", "평소처럼 행동하는")),
            134 to (listOf("이직을 고민하는", "동료의 대답이 짧아졌을", "가족이 격하게", "다른 업무 방식을", "조용히 차를", "혼자 있고 싶어") to
                listOf("문제를 고치는 방법", "친구가 평소보다", "친구가 실망한 일을", "자신이 기다린 시간", "친구와 통화를 끝내고", "오늘은 좀 지쳤어")),
            135 to (listOf("학창 시절 단체 활동", "식탁에서 빠르게", "여기 좀 춥네", "변경된 장소의 주소", "식사 시간이 지나갔다는", "조명이 강한 매장") to
                listOf("혼자 하는 익숙한 업무", "친구가 말을 멈췄을", "오늘 일이 많네", "교통편을 바꿔", "식사 시간이 되면", "밝은 매장"))
        )
        for ((route, pair) in cases) {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            for ((profile, markers) in listOf("HIGH" to pair.first, "LOW" to pair.second)) {
                val sections = requireNotNull(DraftTrialNarratives.generate(profileFixture(bank, profile)))
                for ((index, marker) in markers.withIndex()) {
                    assertTrue("route=$route profile=$profile question=${index+1} missing concrete example: $marker",
                        sections[index].paragraphs.joinToString(" ").contains(marker))
                }
            }
        }
    }

    @Test fun mixedFirstAnswersIdentifyContrastingEvidenceRatherThanOnlyListingPossibilities() {
        data class Case(val route: Int, val highId: String, val lead: String)
        val cases = listOf(
            Case(119, "ANX-01", "걱정이 다른 문제로 번지는 일은 잦지만"),
            Case(120, "OCD-05", "확인한 일에 의심이 남는 부담은 크지만"),
            Case(121, "SOC-02", "사람들의 평가를 의식하는 부담은 크지만"),
            Case(122, "ATT-A01", "관계가 멀어질까 걱정은 크지만"),
            Case(123, "SE-01", "자신의 부족한 면도 받아들이지만"),
            Case(124, "STR-02", "중요한 일을 처리할 시간이나 기운이 부족한 날은 잦았지만"),
            Case(125, "BO-02", "쉬어도 기운이 돌아오지 않는 날은 잦았지만"),
            Case(126, "SL-01", "잠들기까지 오래 걸리는 경험은 잦았지만"),
            Case(127, "ALC-08", "그만 마시기로 정한 뒤에도 음주를 이어간 경험은 잦았지만"),
            Case(128, "ATE-07", "지루할 때 음식을 찾는 경험은 잦았지만"),
            Case(129, "PAN-01", "불안이나 공포가 갑자기 강해지는 경험은 잦았지만"),
            Case(130, "TR-01", "원치 않는 기억이 떠오르는 부담은 크지만"),
            Case(131, "BIP-03", "활동성이 평소보다 크게 높아진 시기는 여러 차례 있었지만"),
            Case(132, "BPD-07", "실망 뒤 상대를 바라보는 마음이 크게 달라지는 편이지만"),
            Case(134, "EMP-01", "상대의 입장에서 생각하는 태도는 강하지만")
        )
        for (case in cases) {
            val bank = DraftAssessmentBank.tests.single { it.route == case.route }
            val context = if (case.route == 130) mapOf("TR-00" to "예") else emptyMap()
            val report = profileFixture(bank, "MIXED", mixedHighIds = setOf(case.highId), contextOverrides = context)
            val sections = requireNotNull(DraftTrialNarratives.generate(report))
            assertTrue("route=${case.route} missing first-answer contrast: ${case.lead}",
                sections.first().paragraphs.first().contains(case.lead))
        }
    }

    @Test fun generalInterpretationCautionsAreConcentratedInProfessionalSummary() {
        val cases = mapOf(
            122 to "답장의 속도만으로 상대의 사랑이나 관계 상태가 증명되는 것은 아닙니다.",
            124 to "최근 한 달 동안의 생활 부담은 스트레스 내성의 우열을 뜻하지 않습니다.",
            133 to "침묵이 곧 상대가 알아주길 바란다는 뜻은 아닙니다.",
            134 to "공감의 한 부분이 낮다고 해서 타인을 배려하지 않는 사람이라는 뜻은 아닙니다.",
            135 to "어떤 특징이 두드러져도 그것만으로 진단할 수 없고"
        )
        for ((route, caution) in cases) {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            for (profile in listOf("HIGH", "LOW", "MIXED")) {
                val sections = requireNotNull(DraftTrialNarratives.generate(profileFixture(bank, profile,
                    mixedHighIds = mixedHighIds(bank))))
                assertFalse("route=$route profile=$profile repeated general caution in questions",
                    sections.take(6).flatMap { it.paragraphs }.any { it.contains(caution) })
                assertTrue("route=$route profile=$profile summary missing caution",
                    sections.last().paragraphs.any { it.contains(caution) })
            }
        }
    }

    @Test fun questionGraphsForEveryDraftRouteUseExactComparableRawChoices() {
        for (route in DraftTrialNarratives.routes) {
            val test = DraftAssessmentBank.tests.single { it.route == route }
            val bank = test.questions.associateBy { it.id }
            for (profile in listOf("HIGH", "LOW", "MIXED")) {
                val report = profileFixture(test, profile, mixedHighIds = test.questions.map { it.id }.filterIndexed { i, _ -> i % 2 == 0 }.toSet())
                val evidence = report.answerEvidence.associateBy { it.questionId }
                val sections = requireNotNull(DraftTrialNarratives.generate(report))
                val production = requireNotNull(ActiveAssessmentReports.items(report, true))
                val general = requireNotNull(ActiveAssessmentReports.items(report, false))
                assertTrue("missing question graphs route=$route profile=$profile",
                    sections.take(6).count { it.references.isNotEmpty() } >= 4)
                assertTrue(sections.last().references.isEmpty())
                assertTrue(general.all { it.references.isEmpty() })
                assertEquals(sections.map { it.references }, production.map { it.references })
                for (section in sections) for (reference in section.references) {
                    assertTrue(reference.values.size >= 2)
                    val scales = reference.values.map { value ->
                        val id = requireNotNull(value.sourceQuestionId)
                        assertTrue(id in section.evidenceIds)
                        val answer = evidence.getValue(id)
                        val rule = DraftAssessmentEngine.ruleFor(test, bank.getValue(id))
                        assertEquals(DraftAnswerMode.SINGLE_CHOICE, rule.mode)
                        assertFalse(rule.meaning in setOf(DraftSignalMeaning.CONTEXT_ONLY, DraftSignalMeaning.SAFETY_CHECK))
                        assertFalse(answer.safetyConcern)
                        assertEquals(answer.selectedScores.single().toInt(), value.value)
                        assertEquals(answer.selectedTexts.single().substringBefore(" · "), value.categoryLabel)
                        assertEquals(4, value.maximum)
                        assertTrue(value.label.isNotBlank())
                        rule.metric to rule.options.filter { it.score != null }.sortedBy { it.score }.map { it.text.substringBefore(" · ") }
                    }
                    assertEquals("mixed response scales route=$route section=${section.id}", 1, scales.distinct().size)
                    assertEquals(reference.values.size, reference.values.map { it.sourceQuestionId }.distinct().size)
                }
            }
        }
    }

    @Test fun graphsPreserveReverseWordingAndExcludeUnknownMixedScalesAndSafety() {
        val self = DraftAssessmentBank.tests.single { it.route == 123 }
        val selfReport = profileFixture(self, "HIGH")
        val selfSections = requireNotNull(DraftTrialNarratives.generate(selfReport))
        val reverse = selfSections.flatMap { it.references }.flatMap { it.values }.first { it.sourceQuestionId == "SE-16" }
        assertEquals(0, reverse.value)
        assertEquals(4.0, selfReport.answerEvidence.single { it.questionId == "SE-16" }.interpretedScore!!, 0.0)

        val bipolar = DraftAssessmentBank.tests.single { it.route == 131 }
        val unknown = DraftAssessmentEngine.ruleFor(bipolar, bipolar.questions.single { it.id == "BIP-01" })
            .options.first { it.score == null }.text
        val bipolarReport = profileFixture(bipolar, "HIGH", contextOverrides = mapOf("BIP-01" to unknown))
        val bipolarSections = requireNotNull(DraftTrialNarratives.generate(bipolarReport))
        assertTrue(bipolarSections.flatMap { it.references }.flatMap { it.values }.none { it.sourceQuestionId == "BIP-01" })
        assertTrue(bipolarSections[2].references.isEmpty()) // Occurrence count vs monthly frequency.
        assertTrue(bipolarSections[5].references.isEmpty()) // Observation count, impact and frequency.

        val alcohol = DraftAssessmentBank.tests.single { it.route == 127 }
        val alcoholSections = requireNotNull(DraftTrialNarratives.generate(profileFixture(alcohol, "HIGH", positiveSafety = true)))
        assertTrue(alcoholSections.flatMap { it.references }.flatMap { it.values }.none { it.sourceQuestionId in setOf("ALC-02", "ALC-12") })
        assertEquals(setOf("ALC-11", "ALC-20"), alcoholSections[5].references.single().values.map { it.sourceQuestionId }.toSet())
        val eating = DraftAssessmentBank.tests.single { it.route == 128 }
        val eatingSections = requireNotNull(DraftTrialNarratives.generate(profileFixture(eating, "HIGH", positiveSafety = true)))
        assertTrue(eatingSections.flatMap { it.references }.flatMap { it.values }.none { it.sourceQuestionId == "ATE-16" })

        val trauma = DraftAssessmentBank.tests.single { it.route == 130 }
        for (answer in listOf("아니오", "판단하기 어렵다")) {
            val sections = requireNotNull(DraftTrialNarratives.generate(profileFixture(trauma, "HIGH", contextOverrides = mapOf("TR-00" to answer))))
            assertTrue(sections.all { it.references.isEmpty() })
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


    private fun profileFixture(test: DraftTest, profile: String, positiveSafety: Boolean = false, mixedHighIds: Set<String> = emptySet(), contextOverrides: Map<String, String> = emptyMap()): ArchivedAssessmentReport {
        val rows = test.questions.mapIndexed { index, q ->
            val rule = DraftAssessmentEngine.ruleFor(test, q)
            val scored = rule.options.filter { it.score != null }
            val chosen = contextOverrides[q.id]?.let { selectedText ->
                rule.options.single { it.text == selectedText }
            } ?: if (rule.meaning == DraftSignalMeaning.SAFETY_CHECK && positiveSafety) {
                rule.options.single { it.safetyConcern }
            } else if (scored.isEmpty() || rule.polarity == DraftScorePolarity.NONE) {
                rule.options.first()
            } else {
                val highRaw = when (profile) {
                    "HIGH" -> rule.polarity != DraftScorePolarity.REVERSE
                    "LOW" -> rule.polarity == DraftScorePolarity.REVERSE
                    else -> if (q.id in mixedHighIds) {
                        rule.polarity != DraftScorePolarity.REVERSE
                    } else {
                        rule.polarity == DraftScorePolarity.REVERSE
                    }
                }
                if (highRaw) scored.maxBy { it.score!! } else scored.minBy { it.score!! }
            }
            val scores = if (rule.polarity == DraftScorePolarity.NONE) emptyList()
                else listOfNotNull(chosen.score?.toDouble())
            val interpreted = scores.firstOrNull()?.let {
                if (rule.polarity == DraftScorePolarity.REVERSE) 4.0 - it else it
            }
            ArchivedAnswerEvidence(q.id, q.domain, q.prompt, listOf(chosen.text), scores, interpreted,
                rule.metric.name, rule.meaning.name, test.instructions, "", "", emptyList(), emptyList(),
                rule.polarity.name, 1.0, chosen.safetyConcern)
        }
        return ArchivedAssessmentReport("trial-audit-$profile", test.route, test.title, test.art, 0L,
            rows.size, rows.size, false, false, "", "", "", "", emptyList(), "",
            answerEvidence = rows, selectedContext = test.contextOptions.firstOrNull())
    }

    private fun mixedHighIds(test: DraftTest): Set<String> {
        val high = requireNotNull(DraftTrialNarratives.generate(profileFixture(test, "HIGH")))
            .map { it.paragraphs }
        val low = requireNotNull(DraftTrialNarratives.generate(profileFixture(test, "LOW")))
            .map { it.paragraphs }
        val ids = test.questions.map { it.id }
        for (seed in 0 until 256) {
            val candidate = ids.filter { id ->
                var hash = -2128831035 xor seed
                id.forEach { char -> hash = (hash xor char.code) * 16777619 }
                hash = hash xor (hash ushr 16)
                hash *= -2048144789
                hash = hash xor (hash ushr 13)
                hash *= -1028477387
                hash = hash xor (hash ushr 16)
                (hash and 1) == 0
            }.toSet()
            val mixed = requireNotNull(DraftTrialNarratives.generate(
                profileFixture(test, "MIXED", mixedHighIds = candidate))).map { it.paragraphs }
            if (mixed.indices.all { mixed[it] != high[it] && mixed[it] != low[it] }) return candidate
        }
        error("route=${test.route} has no deterministic MIXED output distinct from HIGH and LOW in every section")
    }

    @Test fun auditAllSeventeenRoutesAcrossHighLowAndMixedSyntheticSavedEvidence() {
        for (route in 119..135) {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            val mixedHigh = mixedHighIds(bank)
            val outputs = listOf("HIGH", "LOW", "MIXED").associateWith { profile ->
                requireNotNull(DraftTrialNarratives.generate(
                    profileFixture(bank, profile, mixedHighIds = mixedHigh)))
            }
            for ((profile, sections) in outputs) {
                assertEquals("route=$route profile=$profile", 7, sections.size)
                assertTrue("route=$route profile=$profile has blank text",
                    sections.all { section -> section.paragraphs.isNotEmpty() && section.paragraphs.all(String::isNotBlank) })
                assertTrue("route=$route profile=$profile has missing evidence",
                    sections.all { section -> section.evidenceIds.isNotEmpty() && section.evidenceLabels.isNotEmpty() })
                sections.forEachIndexed { index, section ->
                    section.paragraphs.forEachIndexed { paragraphIndex, paragraph ->
                        val encoded = java.util.Base64.getEncoder()
                            .encodeToString(paragraph.toByteArray(Charsets.UTF_8))
                        println("TRIAL_NARRATIVE_AUDIT_V1|$route|$profile|${index + 1}|${paragraphIndex + 1}|$encoded")
                    }
                }
            }
            assertNotEquals("route=$route high and low profiles must not collapse to identical output",
                outputs.getValue("HIGH").map { it.paragraphs },
                outputs.getValue("LOW").map { it.paragraphs })
        }
    }


    @Test fun narrativesAvoidQuestionnaireMetaLanguageAcross119To135() {
        val forbidden = listOf(
            "응답", "답변", "문항", "자기보고", "보고되었습니다", "보고했습니다",
            "보고된", "기록되어", "기록된 역할", "이번 기록", "기록에서",
            "별도 맥락 질문", "현재 지표", "이 검사는", "검사에서", "이번 결과",
            "선택한 방법", "표시되었습니다", "표시되어", "시험판", "직접 측정", "측정해야 합니다", "측정하지 않았습니다", "여기서 측정", "별도 측정", "별도로 묻는 것이 정확합니다", "기기로 측정한", "실제 원인을 판정하지 않습니다", "직접 확인하는 편이 더 정확합니다", "생각의 실제 내용이나 원인은 아직 확인하지 않았습니다", "별도 확인이 필요합니다", "확인되지 않았습니다", "이 결과만으로", "이 결과가", "이 결과는", "이 내용만으로", "이 항목만으로", "두 축은 단일 점수나 애착 유형으로 합치지 않습니다"
        )
        for (route in 119..135) {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            val mixedHigh = mixedHighIds(bank)
            for (profile in listOf("HIGH", "LOW", "MIXED")) {
                val sections = requireNotNull(DraftTrialNarratives.generate(
                    profileFixture(bank, profile, positiveSafety = route == 127 || route == 128,
                        mixedHighIds = mixedHigh)))
                val text = sections.flatMap { it.paragraphs }.joinToString("\n")
                for (phrase in forbidden) {
                    assertFalse("route=$route profile=$profile contains meta phrase: $phrase",
                        text.contains(phrase))
                }
            }
        }
    }


    @Test fun foodAndRelationshipLimitsAvoidTestProcessLanguage() {
        for (profile in listOf("HIGH", "LOW", "MIXED")) {
            val eating = DraftAssessmentBank.tests.single { it.route == 128 }
            val foodText = requireNotNull(DraftTrialNarratives.generate(
                profileFixture(eating, profile, positiveSafety = true)))
                .flatMap { it.paragraphs }.joinToString("\n")
            assertTrue("profile=$profile must explain flexible food needs",
                foodText.contains("식사의 양과 속도는 몸의 신호와 건강 상태, 식사 환경에 따라 달라질 수 있습니다."))
            assertFalse("profile=$profile must not mention the test process",
                foodText.contains("검사에서"))

            val relationship = DraftAssessmentBank.tests.single { it.route == 132 }
            val relationshipText = requireNotNull(DraftTrialNarratives.generate(
                profileFixture(relationship, profile)))
                .flatMap { it.paragraphs }.joinToString("\n")
            assertTrue("profile=$profile must avoid inferring another person's intent",
                relationshipText.contains("상대가 관계를 어떻게 생각하는지는 추측만으로 알 수 없습니다."))
            assertFalse("profile=$profile must not mention the test process",
                relationshipText.contains("이번 검사에서"))
        }
    }


    @Test fun selfWorthStressAndBurnoutBoundariesUseDomainLanguage() {
        for (route in 123..125) {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            val mixedHigh = mixedHighIds(bank)
            for (profile in listOf("HIGH", "LOW", "MIXED")) {
                val text = requireNotNull(DraftTrialNarratives.generate(
                    profileFixture(bank, profile, mixedHighIds = mixedHigh)))
                    .flatMap { it.paragraphs }.joinToString("\n")
                assertFalse("route=$route profile=$profile contains measurement meta-language",
                    listOf("측정하지 않았습니다", "직접 측정", "별도 측정", "여기서 분명히", "확인되지 않았습니다")
                        .any { text.contains(it) })
                when (route) {
                    123 -> {
                        assertTrue(text.contains("비판을 들은 뒤 불편함이 얼마나 오래 이어지는지는"))
                        assertTrue(text.contains("외모에 대한 만족은 능력이나 자기존중감과는 다른 주제입니다."))
                    }
                    124 -> {
                        assertTrue(text.contains("집중과 생활 리듬의 변화만으로 기분이나 신체 상태 전체를 설명할 수는 없습니다."))
                        assertTrue(text.contains("화를 참는 정도와 감정이 격해졌을 때 표현이 커지는 정도는 같은 특성이 아닙니다."))
                    }
                    125 -> {
                        assertTrue(text.contains("피로는 역할 부담뿐 아니라 수면, 신체 건강, 휴식 여건과도 함께 살펴야 합니다."))
                        assertTrue(text.contains("역할을 계속 맡는 이유가 자신의 선택인지"))
                    }
                }
            }
        }
    }


    @Test fun sleepAlcoholAndAttachmentBoundariesAvoidMeasurementMetaLanguage() {
        val expected = mapOf(
            122 to "관계에서 자신의 관심사를 포기하거나 상대에게 맞추는 행동은 애정의 크기와 같은 의미가 아닙니다.",
            126 to "잠자리에 머문 시간과 실제로 잠든 시간은 다를 수 있습니다.",
            127 to "술을 줄이거나 중단한 뒤 몸의 이상이나 조절하기 어려운 증상이 나타나면 금단 가능성을 의료진과 확인하세요."
        )
        val forbidden = listOf("직접 측정", "측정하지 않았습니다", "검사만으로",
            "현재 내용만으로 판단하지 않습니다", "이 지표만으로 추정하지 않습니다")
        for ((route, expectedPhrase) in expected) {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            val mixedHigh = mixedHighIds(bank)
            for (profile in listOf("HIGH", "LOW", "MIXED")) {
                val text = requireNotNull(DraftTrialNarratives.generate(
                    profileFixture(bank, profile, mixedHighIds = mixedHigh)))
                    .flatMap { it.paragraphs }.joinToString("\n")
                assertTrue("route=$route profile=$profile is missing domain-specific boundary",
                    text.contains(expectedPhrase))
                for (phrase in forbidden) {
                    assertFalse("route=$route profile=$profile contains meta phrase: $phrase",
                        text.contains(phrase))
                }
            }
        }
    }


    @Test fun healthMoodEmpathyBoundariesUseEverydayLanguage() {
        val expected = mapOf(
            129 to "건강에 대한 걱정이 반복되는 양상과 실제 신체 증상은 구분해서 살펴야 합니다.",
            131 to "수면 시간이 짧았다는 사실과 수면 욕구가 줄어든 상태는 다릅니다.",
            134 to "감정을 알아차리고 회복 방법을 찾거나 시간을 확보하는 자원과, 마음의 무거움이 몇 시간 또는 며칠 이어지는지는 서로 다른 측면입니다."
        )
        val forbidden = listOf("별도 측정", "여기서 측정하지 않았습니다",
            "직접 측정", "미확정입니다")
        for ((route, phrase) in expected) {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            val mixedHigh = mixedHighIds(bank)
            for (profile in listOf("HIGH", "LOW", "MIXED")) {
                val text = requireNotNull(DraftTrialNarratives.generate(
                    profileFixture(bank, profile, mixedHighIds = mixedHigh)))
                    .flatMap { it.paragraphs }.joinToString("\n")
                assertTrue("route=$route profile=$profile missing direct domain explanation",
                    text.contains(phrase))
                for (item in forbidden) {
                    assertFalse("route=$route profile=$profile contains meta phrase: $item",
                        text.contains(item))
                }
            }
        }
    }


    @Test fun emotionExpressionAvoidsMeasurementMetaLanguage() {
        val bank = DraftAssessmentBank.tests.single { it.route == 133 }
        val mixedHigh = mixedHighIds(bank)
        for (profile in listOf("HIGH", "LOW", "MIXED")) {
            val text = requireNotNull(DraftTrialNarratives.generate(
                profileFixture(bank, profile, mixedHighIds = mixedHigh)))
                .flatMap { it.paragraphs }.joinToString("\n")
            assertTrue("profile=$profile missing direct explanation of silence and expectation",
                text.contains("상대가 먼저 알아주기를 바라는 마음과 혼자 생각을 정리하려는 시간은 서로 다릅니다."))
            assertFalse("profile=$profile retains measurement meta language",
                text.contains("별도로 측정해야 합니다"))
        }
    }

    @Test fun traumaNarrativeRequiresConfirmedEventContext() {
        val trauma = DraftAssessmentBank.tests.single { it.route == 130 }
        fun output(contextAnswer: String) = requireNotNull(DraftTrialNarratives.generate(
            profileFixture(trauma, "HIGH", contextOverrides = mapOf("TR-00" to contextAnswer))))
            .flatMap { it.paragraphs }.joinToString("\n")

        val confirmed = output("예")
        val notConfirmed = output("아니오")
        val uncertain = output("판단하기 어렵다")
        val traumaSpecific = "경험과 관련된 기억이나 장면이 원치 않을 때 떠오르고"

        assertTrue(confirmed.contains(traumaSpecific))
        assertTrue(notConfirmed.contains("해당 경험은 외상 사건으로 단정하기 어렵습니다"))
        assertFalse(notConfirmed.contains(traumaSpecific))
        assertTrue(uncertain.contains("사건의 성격이 외상 맥락에 해당하는지는 판단하기 어렵습니다"))
        assertFalse(uncertain.contains(traumaSpecific))
    }

    @Test fun bipolarNarrativeKeepsDurationCooccurrenceAndLowMoodContextSeparate() {
        val bipolar = DraftAssessmentBank.tests.single { it.route == 131 }
        val report = profileFixture(bipolar, "HIGH", contextOverrides = mapOf(
            "BIP-13" to "2~3일",
            "BIP-16" to "그런 시기가 있었다",
            "BIP-17" to "각 변화가 서로 다른 시기에 나타났다",
            "BIP-24" to "일주일 이상"
        ))
        val summary = requireNotNull(DraftTrialNarratives.generate(report)).last()
            .paragraphs.last()

        assertTrue(summary.contains("가장 길게 이어진 변화 기간은 2~3일이었습니다."))
        assertTrue(summary.contains("주변에서도 알아차릴 만큼 이어진 상태의 기간은 일주일 이상이었습니다."))
        assertTrue(summary.contains("각 변화는 서로 다른 시기에 나타났으며"))
        assertTrue(summary.contains("상승 시기와는 별개로 기분·에너지가 낮아져 일상에 영향을 준 때도 있었습니다."))
        assertTrue(summary.contains("이 부분은 상승 관련 특성과 구분해 살펴야 합니다."))
    }

    @Test fun alcoholAndEatingSafetyAnswersAreSeparatedFromScoresAndShownInTheirOwnNarrative() {
        val alcohol = DraftAssessmentBank.tests.single { it.route == 127 }
        val alcoholBase = requireNotNull(DraftTrialNarratives.generate(profileFixture(alcohol, "MIXED")))
        val alcoholSafe = requireNotNull(DraftTrialNarratives.generate(profileFixture(alcohol, "MIXED", positiveSafety = true)))
        assertTrue(alcoholSafe.first().paragraphs.joinToString("\n").contains("음주와 관련해 안전이 걱정되는 경험이 있습니다"))
        assertEquals(alcoholBase.drop(1).map { it.paragraphs }, alcoholSafe.drop(1).map { it.paragraphs })

        val eating = DraftAssessmentBank.tests.single { it.route == 128 }
        val eatingBase = requireNotNull(DraftTrialNarratives.generate(profileFixture(eating, "MIXED")))
        val eatingSafe = requireNotNull(DraftTrialNarratives.generate(profileFixture(eating, "MIXED", positiveSafety = true)))
        assertTrue(eatingSafe.last().paragraphs.joinToString("\n").contains("구토·하제 사용·장시간 식사 제한"))
        assertEquals(eatingBase.dropLast(1).map { it.paragraphs }, eatingSafe.dropLast(1).map { it.paragraphs })
    }

    @Test fun routes133To135KeepTheirDistinctInterpretiveBoundaries() {
        val emotion = DraftAssessmentBank.tests.single { it.route == 133 }
        val emotionText = requireNotNull(DraftTrialNarratives.generate(profileFixture(emotion, "HIGH")))
            .joinToString("\n") { it.paragraphs.joinToString("\n") }
        assertTrue(emotionText.contains("감정 인식, 구체적인 언어화, 표현 시점의 선택"))
        assertTrue(emotionText.contains("침묵이 곧 상대가 알아주길 바란다는 뜻은 아닙니다"))

        val emotionSections = requireNotNull(DraftTrialNarratives.generate(profileFixture(emotion, "HIGH")))
        assertTrue(emotionSections[0].evidenceIds.containsAll(listOf("EMO-07", "EMO-08", "EMO-09")))
        assertTrue(emotionSections[2].evidenceIds.containsAll(listOf("EMO-14", "EMO-16")))

        val empathy = DraftAssessmentBank.tests.single { it.route == 134 }
        val empathyText = requireNotNull(DraftTrialNarratives.generate(profileFixture(empathy, "HIGH")))
            .joinToString("\n") { it.paragraphs.joinToString("\n") }
        assertTrue(empathyText.contains("표정과 말투는 이해를 돕는 단서이지 마음을 확정하는 증거는 아닙니다"))
        assertTrue(empathyText.contains("공감은 관점 이해, 정서적 반응, 도움 행동, 경계 설정"))

        val empathySections = requireNotNull(DraftTrialNarratives.generate(profileFixture(empathy, "HIGH")))
        assertTrue(empathySections[0].evidenceIds.contains("EMP-08"))
        assertTrue(empathySections[2].evidenceIds.containsAll(listOf("EMP-17", "EMP-18")))
        assertTrue(empathySections[3].evidenceIds.contains("EMP-15"))

        val autism = DraftAssessmentBank.tests.single { it.route == 135 }
        val autismText = requireNotNull(DraftTrialNarratives.generate(profileFixture(autism, "HIGH")))
            .joinToString("\n") { it.paragraphs.joinToString("\n") }
        assertTrue(autismText.contains("어떤 특징이 두드러져도 그것만으로 진단할 수 없고"))
        assertTrue(autismText.contains("관심의 깊이와 몰입을 멈추기 어려운 정도는 같은 정보가 아닙니다"))
        assertTrue(autismText.contains("진단 여부와 별개로"))

        val autismSections = requireNotNull(DraftTrialNarratives.generate(profileFixture(autism, "HIGH")))
        assertTrue(autismSections[1].evidenceIds.contains("AUT-06"))
        assertTrue(autismSections[3].evidenceIds.contains("AUT-07"))
        assertTrue(autismSections[4].evidenceIds.contains("AUT-11"))
        assertTrue(autismSections[5].evidenceIds.contains("AUT-14"))
    }


    @Test fun alcoholLowProfileUsesNeutralControlObservation() {
        val alcohol = DraftAssessmentBank.tests.single { it.route == 127 }
        val lowText = requireNotNull(DraftTrialNarratives.generate(profileFixture(alcohol, "LOW")))
            .joinToString("\n") { it.paragraphs.joinToString("\n") }

        assertTrue(lowText.contains("음주 계획이 달라지는 경험은 의지나 성격의 문제로 단정할 수 없습니다."))
        assertFalse(lowText.contains("조절에 어려움이 있어도"))
    }


    @Test fun anxietySummaryDoesNotRepeatQ1CautionVerbatim() {
        val anxiety = DraftAssessmentBank.tests.single { it.route == 119 }
        val sections = requireNotNull(DraftTrialNarratives.generate(profileFixture(anxiety, "HIGH")))

        assertNotEquals(sections.first().paragraphs.last(), sections.last().paragraphs.last())
        assertTrue(sections.last().paragraphs.dropLast(1).joinToString("\n").contains("걱정이 머무는 시간뿐 아니라"))
    }





    @Test fun stressBurnoutAndSleepNarrativesCoverAdditionalQuestionDimensions() {
        val stress = DraftAssessmentBank.tests.single { it.route == 124 }
        val stressSections = requireNotNull(DraftTrialNarratives.generate(profileFixture(stress, "HIGH")))
        assertTrue(stressSections[0].evidenceIds.containsAll(listOf("STR-07", "STR-17")))
        assertTrue(stressSections[3].evidenceIds.contains("STR-08"))
        assertTrue(stressSections[4].evidenceIds.containsAll(listOf("STR-03", "STR-05")))
        assertTrue(stressSections[4].paragraphs.joinToString(" ").contains("갑작스러운 일정 변화로 계획을 다시 세워야 할 때"))

        val burnout = DraftAssessmentBank.tests.single { it.route == 125 }
        val burnoutSections = requireNotNull(DraftTrialNarratives.generate(profileFixture(burnout, "HIGH")))
        assertTrue(burnoutSections[5].evidenceIds.containsAll(listOf("BO-13", "BO-19", "BO-20")))

        val sleep = DraftAssessmentBank.tests.single { it.route == 126 }
        val sleepSections = requireNotNull(DraftTrialNarratives.generate(profileFixture(sleep, "HIGH")))
        assertTrue(sleepSections[0].evidenceIds.contains("SL-04"))
        assertTrue(sleepSections[3].evidenceIds.contains("SL-07"))
        assertTrue(sleepSections[4].evidenceIds.containsAll(listOf("SL-10", "SL-12")))

        val text = stressSections.flatMap { it.paragraphs }.joinToString(" ") +
            burnoutSections.flatMap { it.paragraphs }.joinToString(" ") +
            sleepSections.flatMap { it.paragraphs }.joinToString(" ")
        assertTrue(text.contains("우선순위를 정하고 한 번에 하나씩 처리"))
        assertTrue(text.contains("간단한 판단이나 순서 정리"))
        assertTrue(text.contains("이른 아침에 깬 뒤 다시 잠들기 어려운지도"))
    }



    @Test fun stressBurnoutAndSleepMixedProfilesDistinguishOppositeEvidence() {
        fun first(route: Int, section: Int, vararg highIds: String): String {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            return requireNotNull(DraftTrialNarratives.generate(
                profileFixture(bank, "MIXED", mixedHighIds = highIds.toSet())
            ))[section - 1].paragraphs.first()
        }

        assertTrue(first(124, 3, "STR-09", "STR-19").contains("생활을 지탱하는 자원"))
        assertTrue(first(124, 3, "STR-16").contains("혼자 감당하는 부담"))
        assertTrue(first(124, 6, "STR-11").contains("쉴 틈이 부족한"))
        assertTrue(first(124, 6, "STR-12").contains("시간이 있는 것과 실제로 편안해지는"))
        assertTrue(first(124, 5, "STR-13").contains("화를 참는 편인지 한 번에 터뜨리는 편인지는 아직 구별하기 어렵습니다"))

        assertTrue(first(125, 2, "BO-01", "BO-03").contains("의욕보다 에너지 부족"))
        assertTrue(first(125, 2, "BO-07").contains("참여 의욕의 변화"))
        assertTrue(first(125, 5, "BO-03", "BO-04").contains("타인에게 반응할 여유와 자기 회복"))
        assertTrue(first(125, 5, "BO-16").contains("대인 상황의 부담"))
        assertTrue(first(126, 2, "SL-09", "SL-19").contains("아침의 회복감 부족"))
        assertTrue(first(126, 2, "SL-13").contains("낮 졸림이 더 두드러집니다"))
        assertTrue(first(126, 3, "SL-11").contains("잠을 못 잘까 하는 걱정이 더 눈에 띕니다"))
        assertTrue(first(126, 3, "SL-17").contains("잠들기 전 생각이 이어지는 경험"))
        assertTrue(first(126, 6, "SL-14").contains("기분을 망치고 있는지는 아직 직접 판단하기 어렵습니다"))
    }

    @Test fun alcoholEatingAndPanicMixedProfilesUseTheirDistinctEvidence() {
        fun first(route: Int, section: Int, vararg highIds: String): String {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            return requireNotNull(DraftTrialNarratives.generate(
                profileFixture(bank, "MIXED", mixedHighIds = highIds.toSet())
            ))[section - 1].paragraphs.first()
        }
        assertTrue(first(127, 2, "ALC-06", "ALC-17").contains("전자가 더 눈에 띕니다"))
        assertTrue(first(127, 2, "ALC-08").contains("멈춤 결정을 지키는 어려움"))
        assertTrue(first(128, 2, "ATE-14").contains("식사 중의 조절감이 더 두드러진"))
        assertTrue(first(128, 2, "ATE-15").contains("식사를 둘러싼 마음의 부담"))
        assertTrue(first(128, 6, "ATE-07").contains("식사 뒤의 심리적 부담은 두드러지지"))
        assertTrue(first(128, 6, "ATE-08").contains("식사 후에 남는 감정이 더 눈에 띕니다"))
        assertTrue(first(129, 3, "PAN-02").contains("위험에 대한 해석보다 신체 감각"))
        assertTrue(first(129, 3, "PAN-05", "PAN-08").contains("몸의 느낌을 위험하게 해석하는 경향"))
        assertTrue(first(129, 4, "PAN-07").contains("하고 싶던 활동을 이어가는 여지"))
        assertTrue(first(129, 4, "PAN-09", "PAN-21").contains("실제 이동이나 일정 선택이 제한"))

        val panic = DraftAssessmentBank.tests.single { it.route == 129 }
        val low = requireNotNull(DraftTrialNarratives.generate(profileFixture(panic, "LOW")))
        val sentence = "특정 장소나 시기에만 걱정이 커지는지, 실제 활동을 줄이는 일이 있는지는 별도로 살펴볼 수 있습니다."
        assertEquals(1, low[3].paragraphs.joinToString(" ").split(sentence).size - 1)

        val eating = DraftAssessmentBank.tests.single { it.route == 128 }
        val safety = requireNotNull(DraftTrialNarratives.generate(
            profileFixture(eating, "LOW", positiveSafety = true))).last().paragraphs.last()
        assertTrue(safety.contains("경험이 있다면 반복 여부나 점수와 무관하게"))
        assertEquals(1, safety.split("상의하세요").size - 1)
    }

    @Test fun emotionEmpathyAndAutisticTraitsKeepMixedEvidenceDistinct() {
        fun first(route: Int, section: Int, vararg highIds: String): String {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            return requireNotNull(DraftTrialNarratives.generate(
                profileFixture(bank, "MIXED", mixedHighIds = highIds.toSet())
            ))[section - 1].paragraphs.first()
        }
        assertTrue(first(132, 4, "BPD-01").contains("마음의 흔들림과 행동 조절"))
        assertTrue(first(132, 4, "BPD-03", "BPD-21", "BPD-23").contains("그 순간의 행동 선택"))
        assertTrue(first(133, 1, "EMO-05").contains("상대에게 건네는 과정"))
        assertTrue(first(133, 1, "EMO-10", "EMO-17").contains("필요한 말은 할 수 있는"))
        assertTrue(first(133, 2, "EMO-20").contains("상황에 따라 침묵을 선택"))
        assertTrue(first(133, 2, "EMO-12").contains("감정을 숨기지 않는 것"))
        assertTrue(first(134, 5, "EMP-21").contains("감정 인식보다 회복 과정"))
        assertTrue(first(134, 5, "EMP-22", "EMP-23").contains("실제 회복할 조건"))
        assertTrue(first(135, 1, "AUT-15", "AUT-16").contains("특징의 지속성과 생활 지원 필요"))
        assertTrue(first(135, 1, "AUT-17").contains("현재의 지원 필요에 관한 근거"))
        assertTrue(first(135, 5, "AUT-10").contains("주변 상황을 놓칠 정도의 몰입"))
        assertTrue(first(135, 5, "AUT-09", "AUT-20").contains("체계적인 탐구 선호와 몰입의 깊이"))
    }

    @Test fun traumaLowAvoidanceRetainsOneSafetyStatementWithoutRepeatingIt() {
        val trauma = DraftAssessmentBank.tests.single { it.route == 130 }
        val sections = requireNotNull(DraftTrialNarratives.generate(
            profileFixture(trauma, "LOW", contextOverrides = mapOf("TR-00" to "예"))))
        val text = sections[4].paragraphs.joinToString(" ")
        val caution = "실제로 안전하지 않은 장소를 피하는 것은 적절한 보호 행동입니다."
        assertEquals(1, text.split(caution).size - 1)
        assertTrue(text.contains("억지로 마주할 필요는 없습니다."))
    }

    @Test fun traumaAndMoodNarrativesCoverRemainingQuestionEvidence() {
        val trauma = DraftAssessmentBank.tests.single { it.route == 130 }
        val traumaSections = requireNotNull(DraftTrialNarratives.generate(profileFixture(trauma, "HIGH")))
        val traumaMapped = traumaSections.flatMap { it.evidenceIds }.toSet()
        val traumaMissing = trauma.questions.map { it.id }.toSet() - traumaMapped
        assertTrue("route=130 unmapped question IDs: $traumaMissing", traumaMissing.isEmpty())

        val multi = DraftAssessmentBank.tests.single { it.route == 131 }
        val evidence = requireNotNull(DraftTrialEvidence.read(profileFixture(multi, "HIGH")))
        val bipolar = TrialNarrative131.generate(evidence)
        val bipolarIds = multi.questions.map { it.id }.filter { it.startsWith("BIP-") }.toSet()
        val bipolarMapped = bipolar.flatMap { it.evidenceIds }.toSet() + bipolar.map { it.id }
        val bipolarMissing = bipolarIds - bipolarMapped
        assertTrue("BIP unmapped question IDs: $bipolarMissing", bipolarMissing.isEmpty())
        val bpdTest = DraftAssessmentBank.tests.single { it.route == 132 }
        val bpdEvidence = requireNotNull(DraftTrialEvidence.read(profileFixture(bpdTest, "HIGH")))
        val bpd = TrialNarrative132.generate(bpdEvidence)
        val bpdIds = bpdTest.questions.map { it.id }.filter { it.startsWith("BPD-") }.toSet()
        val bpdMapped = bpd.flatMap { it.evidenceIds }.toSet() + bpd.map { it.id }
        val bpdMissing = bpdIds - bpdMapped
        assertTrue("BPD unmapped question IDs: $bpdMissing", bpdMissing.isEmpty())
    }



    @Test fun traumaAndBipolarSafetyNotesAreNotRepeatedAcrossSections() {
        val trauma = DraftAssessmentBank.tests.single { it.route == 130 }
        fun traumaText(answer: String) = requireNotNull(DraftTrialNarratives.generate(
            profileFixture(trauma, "HIGH", contextOverrides = mapOf("TR-00" to answer))))
            .flatMap { it.paragraphs }.joinToString("\n")
        val notConfirmed = traumaText("아니오")
        val uncertain = traumaText("판단하기 어렵다")
        val confirmed = traumaText("예")
        assertEquals(1, notConfirmed.split("해당 경험은 외상 사건으로 단정하기 어렵습니다").size - 1)
        assertEquals(1, uncertain.split("사건의 성격이 외상 맥락에 해당하는지는 판단하기 어렵습니다").size - 1)
        assertFalse(confirmed.contains("사건의 성격과 현재의 반응은 구분해서 살펴야 합니다."))

        val bipolar = DraftAssessmentBank.tests.single { it.route == 131 }
        val sections = requireNotNull(DraftTrialNarratives.generate(profileFixture(bipolar, "HIGH")))
        val first = sections.first().paragraphs.joinToString("\n")
        assertEquals(1, first.split("양극성 장애 여부는 발생 시기").size - 1)
    }

    @Test fun attachmentNarrativeMapsBothAnxietyAndAvoidanceDimensions() {
        val bank = DraftAssessmentBank.tests.single { it.route == 122 }
        val sections = requireNotNull(DraftTrialNarratives.generate(profileFixture(bank, "HIGH")))
        val mapped = sections.flatMap { it.evidenceIds }.toSet()
        val missing = bank.questions.map { it.id }.toSet() - mapped
        assertTrue("route=122 unmapped question IDs: $missing", missing.isEmpty())
        val text = sections.flatMap { it.paragraphs }.joinToString(" ")
        assertTrue(text.contains("연락이 늦거나 의견이 엇갈리는 순간에는 관계 전체가 달라졌다고 느끼며 마음이 급해질 수 있습니다."))
        assertTrue(text.contains("도움을 부탁하면 부담을 주거나 약해 보일까"))
        assertTrue(text.contains("중요한 결정을 다른 사람과 상의하거나 의지할 때"))
    }

    @Test fun selfEsteemNarrativeCoversJudgmentAndGrowthBelief() {
        val bank = DraftAssessmentBank.tests.single { it.route == 123 }
        val sections = requireNotNull(DraftTrialNarratives.generate(profileFixture(bank, "HIGH")))
        assertTrue(sections[1].evidenceIds.contains("SE-05"))
        assertTrue(sections[3].evidenceIds.contains("SE-07"))
        val text = sections.flatMap { it.paragraphs }.joinToString(" ")
        assertTrue(text.contains("마지막에는 자신의 생각과 판단을 존중할 수 있는지"))
        assertTrue(text.contains("배우고 나아질 수 있다고 보는 태도"))
    }

    @Test fun anxietyNarrativeIncludesRestlessnessHypervigilanceAndSleepCarryover() {
        val bank = DraftAssessmentBank.tests.single { it.route == 119 }
        val sections = requireNotNull(DraftTrialNarratives.generate(profileFixture(bank, "HIGH")))
        assertTrue(sections[0].evidenceIds.containsAll(listOf("ANX-07", "ANX-08")))
        assertTrue(sections[2].evidenceIds.contains("ANX-15"))
        assertTrue(sections[5].evidenceIds.containsAll(listOf("ANX-14", "ANX-16")))
        val text = sections.flatMap { it.paragraphs }.joinToString(" ")
        assertTrue(text.contains("가만히 앉아 있기 어렵거나 작은 소리와 일정 변화"))
        assertTrue(text.contains("잠자리에 들기 전과 잠에서 깬 직후"))
    }

    @Test fun socialAnxietyNarrativeCoversPerformanceAndPhysicalSafetyBehaviors() {
        val bank = DraftAssessmentBank.tests.single { it.route == 121 }
        val sections = requireNotNull(DraftTrialNarratives.generate(profileFixture(bank, "HIGH")))
        assertTrue(sections[1].evidenceIds.containsAll(listOf("SOC-09", "SOC-17")))
        assertTrue(sections[5].evidenceIds.containsAll(listOf("SOC-11", "SOC-20")))
        val text = sections.flatMap { it.paragraphs }.joinToString(" ")
        assertTrue(text.contains("다른 사람이 지켜보는 가운데 글쓰기나 식사"))
        assertTrue(text.contains("얼굴이 달아오르거나 목소리가 떨리는 신체 반응"))
    }


    @Test fun anxietyAndSocialAnxietyNarrativesMapEveryQuestionToEvidence() {
        for (route in listOf(119, 121)) {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            val sections = requireNotNull(DraftTrialNarratives.generate(profileFixture(bank, "HIGH")))
            val mapped = sections.flatMap { it.evidenceIds }.toSet()
            val missing = bank.questions.map { it.id }.toSet() - mapped
            assertTrue("route=$route unmapped question IDs: $missing", missing.isEmpty())
        }
        val anxiety = DraftAssessmentBank.tests.single { it.route == 119 }
        val anxietySections = requireNotNull(DraftTrialNarratives.generate(profileFixture(anxiety, "HIGH")))
        assertTrue(anxietySections[0].paragraphs.joinToString(" ").contains("생각을 마친 뒤에도 같은 걱정이 다시 이어지는지"))
        assertTrue(anxietySections[2].paragraphs.joinToString(" ").contains("몸의 긴장이나 쉬는 시간에도 가라앉지 않는 초조"))
        val social = DraftAssessmentBank.tests.single { it.route == 121 }
        val socialSections = requireNotNull(DraftTrialNarratives.generate(profileFixture(social, "HIGH")))
        assertTrue(socialSections[0].paragraphs.joinToString(" ").contains("여러 사람이 함께 있는 자리에서 대화에 끼거나 의견을 말할 때"))
        assertTrue(socialSections[2].paragraphs.joinToString(" ").contains("질문하거나 부탁하고 반대 의견을 말할 때"))
    }


    @Test fun alcoholEatingAndPanicNarrativesMapEveryQuestionToEvidence() {
        for (route in listOf(127, 128, 129)) {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            val sections = requireNotNull(DraftTrialNarratives.generate(profileFixture(bank, "HIGH")))
            val mapped = sections.flatMap { it.evidenceIds }.toSet()
            val missing = bank.questions.map { it.id }.toSet() - mapped
            assertTrue("route=$route unmapped question IDs: $missing", missing.isEmpty())
        }
        val alcohol = DraftAssessmentBank.tests.single { it.route == 127 }
        val alcoholSections = requireNotNull(DraftTrialNarratives.generate(profileFixture(alcohol, "HIGH")))
        assertTrue(alcoholSections[1].evidenceIds.containsAll(listOf("ALC-07", "ALC-14")))
        assertTrue(alcoholSections[3].evidenceIds.contains("ALC-04"))
        assertTrue(alcoholSections[5].evidenceIds.contains("ALC-19"))

        val eating = DraftAssessmentBank.tests.single { it.route == 128 }
        val eatingSections = requireNotNull(DraftTrialNarratives.generate(profileFixture(eating, "HIGH")))
        assertTrue(eatingSections[0].evidenceIds.containsAll(listOf("ATE-11", "ATE-19")))
        assertTrue(eatingSections[2].evidenceIds.containsAll(listOf("ATE-01", "ATE-02", "ATE-03", "ATE-17")))
        assertTrue(eatingSections[5].evidenceIds.contains("ATE-18"))

        val panic = DraftAssessmentBank.tests.single { it.route == 129 }
        val panicSections = requireNotNull(DraftTrialNarratives.generate(profileFixture(panic, "HIGH")))
        assertTrue(panicSections[0].evidenceIds.contains("PAN-04"))
        assertTrue(panicSections[4].evidenceIds.containsAll(listOf("PAN-10", "PAN-11", "PAN-22", "PAN-23")))
        assertTrue(panicSections[6].evidenceIds.containsAll(listOf("PAN-13", "PAN-15")))
    }

    @Test fun ocdNarrativeConnectsIntrusionResponsibilityAndTimeBurden() {
        val bank = DraftAssessmentBank.tests.single { it.route == 120 }
        val sections = requireNotNull(DraftTrialNarratives.generate(profileFixture(bank, "HIGH")))
        assertTrue(sections[0].evidenceIds.contains("OCD-15"))
        assertTrue(sections[1].evidenceIds.contains("OCD-17"))
        assertTrue(sections[2].evidenceIds.contains("OCD-09"))
        assertTrue(sections[5].evidenceIds.contains("OCD-13"))
        val text = sections.flatMap { it.paragraphs }.joinToString("\\n")
        assertTrue(text.contains("실제 위험이 낮다는 것을 알아도 접촉 불편"))
        assertTrue(text.contains("다른 사람의 안전이나 결과까지 모두 책임져야 한다는 생각"))
        assertTrue(text.contains("하루 중 반복이 차지한 시간"))
    }

    @Test fun relationshipImpactUsesObservableEverydayLanguage() {
        val bank = DraftAssessmentBank.tests.single { it.route == 132 }
        val sections = requireNotNull(DraftTrialNarratives.generate(profileFixture(bank, "HIGH")))
        val text = sections.flatMap { it.paragraphs }.joinToString("\\n")
        assertTrue(text.contains("감정이 격해진 뒤 실제 관계에 어떤 변화가 있었는지는 행동과 상대의 반응을 따로 살펴야 합니다"))
    }

    @Test fun mixedSummariesDoNotRepeatTheirAppendedCaution() {
        for (route in listOf(120, 121)) {
            val test = DraftAssessmentBank.tests.single { it.route == route }
            val mixedHigh = mixedHighIds(test)
            val sections = requireNotNull(DraftTrialNarratives.generate(
                profileFixture(test, "MIXED", mixedHighIds = mixedHigh)))
            val summary = sections.last().paragraphs
            assertTrue("route=$route summary needs body and caution paragraphs", summary.size >= 2)
            assertNotEquals("route=$route summary body repeats its appended caution",
                summary[summary.lastIndex - 1], summary.last())
        }
    }


    @Test fun sleepNarrativesNeverEmitUndefinedPlaceholder() {
        val sleep = DraftAssessmentBank.tests.single { it.route == 126 }
        val mixedHigh = mixedHighIds(sleep)
        for (profile in listOf("HIGH", "LOW", "MIXED")) {
            val sections = requireNotNull(DraftTrialNarratives.generate(
                profileFixture(sleep, profile, mixedHighIds = mixedHigh)))
            assertFalse("profile=$profile contains an undefined placeholder",
                sections.any { section -> section.paragraphs.any { it.contains("undefined", ignoreCase = true) } })
        }
        val mixed = requireNotNull(DraftTrialNarratives.generate(
            profileFixture(sleep, "MIXED", mixedHighIds = mixedHigh)))
        assertTrue(mixed.last().paragraphs.dropLast(1).joinToString("\n").contains("취침·기상 시각, 밤중 각성, 낮 졸림"))
    }


    @Test fun directAnswersKeepQuestionSpecificScopeInGeneralAndProfessional() {
        data class Case(val route: Int, val question: Int, val high: String, val low: String)
        val cases = listOf(
            Case(121, 5, "실제 교류를 어렵게 하는 긴장", "사람을 얼마나 만나고 싶은지"),
            Case(124, 3, "괜찮은 척하는지", "괜찮은 척하는지"),
            Case(124, 4, "휴식에 남은 영향", "얼마나 빨리 알아차리는지"),
            Case(124, 5, "화를 참거나 터뜨리는 방식", "화를 참는 편인지 터뜨리는"),
            Case(125, 5, "부탁을 거절하지 못해", "자신의 한계를 넘어서"),
            Case(126, 6, "낮의 활동에 남는 부담", "기분이 나빠지는지"),
            Case(127, 5, "성격이 바뀌는지", "성격 변화"),
            Case(129, 5, "그 장소에서 실제 호흡 곤란", "특정 장소에서 실제로 호흡 곤란"),
            Case(134, 6, "감정을 얼마나 정확히", "실제 감정을 맞히는 정확도"),
            Case(135, 6, "다른 사람보다 예민한지는 비교 자료가 없습니다", "다른 사람보다 덜 예민한지는 비교 자료가 없습니다")
        )
        for (case in cases) {
            val bank = DraftAssessmentBank.tests.single { it.route == case.route }
            for ((profile, marker) in listOf("HIGH" to case.high, "LOW" to case.low)) {
                val report = profileFixture(bank, profile)
                val general = requireNotNull(ActiveAssessmentReports.items(report, false))
                val professional = requireNotNull(ActiveAssessmentReports.items(report, true))
                val lead = professional[case.question - 1].paragraphs.first()
                assertEquals(lead, general[case.question - 1].paragraphs.first())
                assertTrue("route=${case.route} profile=$profile question=${case.question}: $lead", lead.contains(marker))
            }
        }
    }


    @Test fun directDiagnosisQuestionsStateScopeInBothReportModes() {
        val expected = mapOf(
            125 to "여기서 드러난 경험만으로 번아웃 여부를 확정할 수는 없지만, 선택한 역할에서의 소진 경험은 살펴볼 수 있습니다.",
            126 to "여기서 드러난 경험만으로 수면장애를 진단할 수는 없지만, 수면에서 나타난 부담은 살펴볼 수 있습니다."
        )
        for ((route, phrase) in expected) {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            val mixedHigh = mixedHighIds(bank)
            for (profile in listOf("HIGH", "LOW", "MIXED")) {
                val record = profileFixture(bank, profile, mixedHighIds = mixedHigh)
                val general = requireNotNull(ActiveAssessmentReports.items(record, false))
                val professional = requireNotNull(ActiveAssessmentReports.items(record, true))
                assertTrue("general route=$route profile=$profile",
                    general.first().paragraphs.joinToString(" ").contains(phrase))
                assertTrue("professional route=$route profile=$profile",
                    professional.first().paragraphs.joinToString(" ").contains(phrase))
            }
        }
    }

    @Test fun independentGeneralSelfRespectAndEmotionEditionsUseVerifiedEvidenceForEveryTopic() {
        for (route in listOf(123, 133)) {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            val ids = requireNotNull(CuriosityReportCatalog.area(route)).questions.map { it.id }
            val outputs = mutableMapOf<String, List<String>>()
            for (profile in listOf("HIGH", "LOW", "MIXED")) {
                val record = profileFixture(bank, profile, mixedHighIds = mixedHighIds(bank))
                val source = DraftGeneralNarratives.generate(record)
                val general = requireNotNull(ActiveAssessmentReports.items(record, false))
                val professional = requireNotNull(ActiveAssessmentReports.items(record, true))
                assertEquals(ids.toSet(), source.keys)
                assertEquals(6, general.size)
                assertEquals(7, professional.size)
                val bodies = general.map { it.paragraphs.single() }
                assertEquals(ids.map { source.getValue(it) }, bodies)
                assertEquals(6, bodies.distinct().size)
                val copied = assessmentReportPlainText(record, false)
                for ((index, body) in bodies.withIndex()) {
                    assertTrue(body.isNotBlank())
                    assertTrue(body != professional[index].paragraphs.first())
                    assertTrue(body !in professional[index].paragraphs)
                    assertTrue(copied.contains(body))
                    assertTrue(general[index].references.isEmpty() && general[index].evidenceLabels.isEmpty())
                    val encoded = java.util.Base64.getEncoder().encodeToString(body.toByteArray(Charsets.UTF_8))
                    println("GENERAL_NARRATIVE_AUDIT_V1|$route|$profile|${index + 1}|$encoded")
                }
                assertFalse(copied.contains(professional.last().title))
                outputs[profile] = bodies
                val invalid = record.copy(answerEvidence = record.answerEvidence.dropLast(1))
                assertTrue(DraftGeneralNarratives.generate(invalid).isEmpty())
                assertNull(ActiveAssessmentReports.items(invalid, false))
                assertNull(ActiveAssessmentReports.items(invalid, true))
            }
            for (index in ids.indices) {
                assertNotEquals("route=$route topic=${ids[index]}", outputs.getValue("HIGH")[index], outputs.getValue("LOW")[index])
            }
        }
    }

    @Test fun oppositeSelfRespectProfilesDoNotReverseTheirOwnConclusion() {
        val bank = DraftAssessmentBank.tests.single { it.route == 123 }
        val a = profileFixture(bank, "MIXED", mixedHighIds = setOf("SE-01"))
        val b = profileFixture(bank, "MIXED", mixedHighIds = setOf("SE-02"))
        val professionalA = requireNotNull(ActiveAssessmentReports.items(a, true)).first().paragraphs.first()
        val professionalB = requireNotNull(ActiveAssessmentReports.items(b, true)).first().paragraphs.first()
        assertTrue(professionalA.contains("자신의 부족한 면도 받아들이지만"))
        assertTrue(professionalB.contains("성과가 없더라도 자신을 존중하는 편이지만"))
        assertFalse(professionalB.contains("아무 성과도 없는 날에는 자신을 존중하기 어려울 수 있습니다"))
        val generalA = requireNotNull(ActiveAssessmentReports.items(a, false)).first().paragraphs.single()
        val generalB = requireNotNull(ActiveAssessmentReports.items(b, false)).first().paragraphs.single()
        assertTrue(generalA.contains("성과나 인정이 없는 날에는 자기 존중이 흔들리는 편"))
        assertTrue(generalB.contains("성과나 인정이 없어도 자신의 가치를 인정하는 편"))
        assertNotEquals(generalA, generalB)
        val summary = requireNotNull(ActiveAssessmentReports.items(b, true)).last().paragraphs.joinToString(" ")
        assertFalse(summary.contains("공존하는지 자신을 존중하는 마음"))
        assertEquals(1, Regex("고정된 인격 특성").findAll(summary).count())
    }

    @Test fun independentEmotionEditionDistinguishesNamingFromDisclosureAndKeepsScope() {
        val bank = DraftAssessmentBank.tests.single { it.route == 133 }
        val a = profileFixture(bank, "MIXED", mixedHighIds = setOf("EMO-05"))
        val b = profileFixture(bank, "MIXED", mixedHighIds = setOf("EMO-10", "EMO-17"))
        val generalA = requireNotNull(ActiveAssessmentReports.items(a, false))
        val generalB = requireNotNull(ActiveAssessmentReports.items(b, false))
        assertTrue(generalA.first().paragraphs.single().contains("직접 전달하기는 어려운 편"))
        assertTrue(generalB.first().paragraphs.single().contains("필요한 마음을 직접 설명하는 편"))
        for (general in listOf(generalA, generalB)) {
            assertTrue(general[3].paragraphs.single().contains("화"))
            assertTrue(general[4].paragraphs.single().contains("약한 모습"))
            assertTrue(general[5].paragraphs.single().contains("별개") ||
                general[5].paragraphs.single().contains("알 수 없") ||
                general[5].paragraphs.single().contains("어느 쪽을 원하는지는"))
        }
    }


    @Test fun diagnosisAnswersAndUrgentGuidanceAreVisibleInTheGeneralEdition() {
        val scopes = mapOf(
            119 to "불안장애 여부는 이 내용으로 판정할 수 없지만",
            120 to "강박장애 여부는 판정할 수 없지만",
            121 to "사회불안장애 여부는 판정할 수 없지만",
            127 to "알코올 사용장애 여부는 판정할 수 없지만",
            129 to "공황장애 여부는 판정할 수 없습니다.",
            131 to "양극성 장애 여부는 발생 시기",
            135 to "자폐 스펙트럼 여부는 판정할 수 없지만"
        )
        for ((route, scope) in scopes) {
            val bank = DraftAssessmentBank.tests.single { it.route == route }
            for (profile in listOf("HIGH", "LOW", "MIXED")) {
                val record = profileFixture(bank, profile, mixedHighIds = mixedHighIds(bank))
                val general = requireNotNull(ActiveAssessmentReports.items(record, false))
                val professional = requireNotNull(ActiveAssessmentReports.items(record, true))
                val lead = general.first().paragraphs.single()
                val professionalFirst = professional.first().paragraphs.joinToString(" ")
                assertTrue("route=$route profile=$profile", lead.contains(scope))
                assertEquals(lead, professional.first().paragraphs.first())
                assertEquals("route=$route profile=$profile scope repeated",
                    1, professionalFirst.split(scope).size - 1)
                assertTrue(assessmentReportPlainText(record, false).contains(scope))
                if (route == 129) {
                    val urgent = "처음 발생한 심한 흉통·호흡곤란·실신 등은 즉시 의료 도움을 받으세요."
                    assertTrue(lead.contains(urgent))
                    assertEquals(1, professionalFirst.split(urgent).size - 1)
                }
            }
        }
        val alcohol = DraftAssessmentBank.tests.single { it.route == 127 }
        val safe = profileFixture(alcohol, "LOW", positiveSafety = true)
        val ordinary = profileFixture(alcohol, "LOW", positiveSafety = false)
        val specific = "위험한 이동·운전·기계 조작을 피하고"
        assertTrue(requireNotNull(ActiveAssessmentReports.items(safe, false)).first().paragraphs.single().contains(specific))
        assertFalse(requireNotNull(ActiveAssessmentReports.items(ordinary, false)).first().paragraphs.single().contains(specific))
        assertTrue(ActiveAssessmentReports.requiresSafetyNotice(safe))
    }

}
