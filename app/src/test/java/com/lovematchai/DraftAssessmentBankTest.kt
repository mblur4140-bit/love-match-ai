// App page: 검사 허브·추가 18개 검사 질문·진행·리포트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class DraftAssessmentBankTest {
    @Test fun audienceFacetDiscoveriesRequireRepeatedDirectHighSignalsAndAdequateCoverage() {
        data class Case(val route: Int, val anchor: String, val general: String, val professional: String,
                        val metric: EvidenceMetric, val meaning: DraftSignalMeaning)
        val cases = listOf(
            Case(119, "ANX-02", "마음이 그 자리로 되돌아오는 경험", "쉬는 중 생각의 재개",
                EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE),
            Case(125, "BO-02", "다음 일을 감당할 기운이 좀처럼 돌아오지 않는 경험", "회복이 늦어진 원인을 측정한 것은 아닙니다",
                EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE),
            Case(126, "SL-19", "침대에 머문 시간과 아침에 느끼는 회복감", "주관적 수면 시간이 충분하다는 느낌",
                EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE),
            Case(135, "AUT-04", "대화에 들이는 이러한 노력과 다른 사람이 보는 모습", "실제 외부에 보이는 모습이나 위장 행동의 동기",
                EvidenceMetric.AGREEMENT, DraftSignalMeaning.PATTERN_ENDORSEMENT),
            Case(118, "MOOD-02", "좋아하던 일에서 느끼는 만족감의 변화", "활동 전 기대감의 저하",
                EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE),
            Case(120, "OCD-04", "단순히 꼼꼼하다는 성격 평가", "완료 후 남는 불확실감",
                EvidenceMetric.IMPACT, DraftSignalMeaning.SYMPTOM_EXPERIENCE),
            Case(121, "SOC-01", "타인의 평가가 부담스러운지는 별개의 문제", "대화 중 평가 신호에 주의를 두는 부담",
                EvidenceMetric.IMPACT, DraftSignalMeaning.SYMPTOM_EXPERIENCE),
            Case(124, "STR-09", "이미 가지고 있는 대처 자원", "휴식이나 활동을 통한 긴장 완화",
                EvidenceMetric.FREQUENCY, DraftSignalMeaning.PERSONAL_RESOURCE),
            Case(127, "ALC-08", "미리 정한 계획을 지키기 어렵고 음주 생각", "중단 의도와 실제 행동의 차이",
                EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE),
            Case(128, "ATE-05", "감정과 식사에서 겪는 부담", "식사 후 정서적 부담",
                EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE),
            Case(129, "PAN-05", "실제 반응이 일어나는 순간과 재발을 걱정하는 시간", "증상이 없는 때의 재발 우려",
                EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE),
            Case(130, "TR-13", "예상하지 못한 소리와 움직임에 크게 반응", "경계와 놀람에 따른 피로",
                EvidenceMetric.IMPACT, DraftSignalMeaning.SYMPTOM_EXPERIENCE),
            Case(132, "BPD-06", "친밀감과 상처받지 않으려는 마음을 함께 이해할 단서", "상처를 피하려는 관계 내 거리 조절",
                EvidenceMetric.AGREEMENT, DraftSignalMeaning.PATTERN_ENDORSEMENT)
        )
        cases.forEach { case ->
            val test = DraftAssessmentBank.byRoute(case.route)!!
            val question = test.questions.single { it.id == case.anchor }
            val facet = question.domain
            fun report(overrides: Map<String, Int> = emptyMap(), signal: Int = 4): DraftAssessmentResult {
                val answers = test.questions.map { q ->
                    val rule = DraftAssessmentEngine.ruleFor(test, q)
                    val value = overrides[q.id] ?: if (q.domain == facet && rule.metric == case.metric && rule.meaning == case.meaning) signal else DraftAssessmentEngine.SKIPPED_ANSWER
                    if (value == DraftAssessmentEngine.SKIPPED_ANSWER) value
                    else {
                        val raw = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - value else value
                        rule.options.indexOfFirst { it.score == raw }.also { assertTrue(q.id, it >= 0) }
                    }
                }
                return DraftAssessmentEngine.analyze(test, answers)
            }
            val high = report()
            val measured = high.domains.single { it.domain == facet && it.metric == case.metric && it.meaning == case.meaning }
            assertEquals(case.meaning, measured.meaning)
            assertEquals(4.0, measured.meanScore!!, 0.0)
            assertTrue("general route ${case.route}: ${high.generalText}", high.generalText.contains(case.general))
            assertTrue("professional route ${case.route}: ${high.professionalText}", high.professionalText.contains(case.professional))
            assertTrue(high.professionalText.contains("측정 요약:"))
            assertFalse(high.generalText.contains(case.professional))
            assertFalse(high.professionalText.contains(case.general))
            val alternatives = listOf(
                report(mapOf(case.anchor to DraftAssessmentEngine.SKIPPED_ANSWER)),
                report(mapOf(case.anchor to 0)),
                report(signal = 1),
                report(signal = DraftAssessmentEngine.SKIPPED_ANSWER)
            )
            alternatives.forEach { limited ->
                assertFalse("route ${case.route}: unsupported general discovery", limited.generalText.contains(case.general))
                assertFalse("route ${case.route}: unsupported professional discovery", limited.professionalText.contains(case.professional))
            }
        }
    }

    @Test fun everyDraftAssessmentHasItsOwnGeneralAndProfessionalReadingFrameVoice() {
        val routes = DraftAssessmentBank.tests.map { it.route }
        assertEquals(18, routes.size)

        val generalHeadings = routes.map { route ->
            DraftAssessmentEngine.reportVoiceHeading(route, professional = false)
                ?: error("Missing general reading-frame heading for route=$route")
        }
        val professionalHeadings = routes.map { route ->
            DraftAssessmentEngine.reportVoiceHeading(route, professional = true)
                ?: error("Missing professional reading-frame heading for route=$route")
        }

        assertEquals("Each Draft test needs a topic-specific general opening",
            routes.size, generalHeadings.distinct().size)
        assertEquals("Each Draft test needs a topic-specific professional opening",
            routes.size, professionalHeadings.distinct().size)
        assertTrue(generalHeadings.none { it == "읽을 핵심" })
        assertTrue(professionalHeadings.none { it == "측정 구조와 해석 범위" })
        assertTrue(generalHeadings[routes.indexOf(122)].contains("가까워지고"))
        assertTrue(generalHeadings[routes.indexOf(133)].contains("감정"))
        assertTrue(generalHeadings[routes.indexOf(135)].contains("발달"))
        assertTrue(professionalHeadings[routes.indexOf(127)].contains("음주"))
        assertTrue(professionalHeadings[routes.indexOf(131)].contains("시간"))
    }

    @Test fun actualReadingFramesUseDistinctSecondSentenceStructuresWithoutEditorialRepetition() {
        val expected = mapOf(
            118 to "하루가 늘 같은 빛깔인 것은 아니에요.",
            119 to "걱정이 많다는 말만으로는 그 차이를 알기 어려워요.",
            120 to "하루에 차지하는 시간 역시 별개의 이야기예요.",
            121 to "시선이 부담스럽다고 해서 꼭 대화까지 피하는 것은 아니죠.",
            122 to "두 마음은 한 줄의 양 끝이 아니라 독립된 방향이에요.",
            123 to "자기 수용과 자기 신뢰, 자기 대우와 비교는 서로 다른 성장의 단서예요.",
            124 to "할 일이 많다는 사실과 마음을 돌볼 방법이 있다는 사실은 함께 존재할 수 있어요.",
            125 to "피곤해도 맡은 역할에 마음은 남아 있을 수 있죠.",
            126 to "밤의 리듬, 아침의 회복감, 낮의 컨디션은 서로 다른 단서예요.",
            127 to "마시는 날의 수만 같다고 생활에 남는 영향도 같은 것은 아니에요.",
            128 to "음식이나 몸을 잘하고 못하는 기준으로 판단하려는 이야기는 아니에요.",
            129 to "발생 빈도, 최고조까지의 시간",
            130 to "어느 한 모습만으로 그 사람의 전체 경험을 설명할 수는 없습니다.",
            131 to "한 번의 변화가 오래 이어지는 것과 짧은 변화가 여러 차례 생기는 것은 다릅니다.",
            Theme2Routes.BPD_TEST to "감정이 출렁인 순간만으로 그 사람을 설명할 수는 없어요.",
            Theme2Routes.EMOTION_TEST to "반대도 가능해요.",
            Theme2Routes.EMPATHY_TEST to "그것이 공감의 부족을 뜻하지는 않죠.",
            Theme2Routes.AUTISM_TEST to "실제 생활에서 얼마나 불편을 느끼는지는 별개의 정보예요."
        )
        assertEquals(DraftAssessmentBank.publicRoutes.toSet(), expected.keys)
        val openingSentences = mutableListOf<String>()
        DraftAssessmentBank.tests.forEach { assessment ->
            val result = DraftAssessmentEngine.analyze(
                assessment, List(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            )
            val heading = requireNotNull(DraftAssessmentEngine.reportVoiceHeading(assessment.route, false))
            val marker = "$heading\n"
            assertTrue("Missing reading frame for route=${assessment.route}", result.generalText.contains(marker))
            val frame = result.generalText.substringAfter(marker).substringBefore("\n\n")
            assertTrue("route=${assessment.route}: $frame", frame.contains(expected.getValue(assessment.route)))
            assertFalse("route=${assessment.route}: $frame", frame.contains("나누어 살펴봐요") || frame.contains("나누어 이해해요"))
            openingSentences += frame.substringBefore(".").substringBefore("?").trim()
        }
        assertEquals("Each assessment needs its own actual narrative opening", 18, openingSentences.distinct().size)
        assertTrue("Opening cadence should not be uniform", openingSentences.maxOf { it.length } - openingSentences.minOf { it.length } >= 20)
    }

    @Test fun professionalReportStatesSharedFrequencyBoundaryOnceWithoutDroppingFacetMeasurements() {
        val assessment = DraftAssessmentBank.byRoute(119)!!
        val answers = assessment.questions.map { question ->
            val options = DraftAssessmentEngine.optionsFor(assessment, question)
            options.indexOfFirst { it.score != null }.takeIf { it >= 0 } ?: DraftAssessmentEngine.SKIPPED_ANSWER
        }
        val report = DraftAssessmentEngine.analyze(assessment, answers)
        val boundary = "강도나 지속 기간과는 다른 지표입니다."
        assertEquals("Shared frequency boundary must remain visible once, not repeat in every section",
            1, report.professionalText.windowed(boundary.length).count { it == boundary })
        val summarized = report.domains.filter { it.scoredCount >= 3 }
        assertTrue("Fixture must cover several comparable facets", summarized.size >= 3)
        assertEquals(summarized.size, report.professionalText.lineSequence().count { it.startsWith("측정 요약: ") })
        summarized.forEach { domain ->
            val paragraph = report.professionalText.substringAfter("${domain.domain}에서는\n").substringBefore("\n\n")
            assertTrue("${domain.domain}: $paragraph", paragraph.contains("${domain.scoredCount}/${domain.total}개"))
            assertTrue("${domain.domain}: $paragraph", paragraph.contains("중앙") && paragraph.contains("범주"))
        }
        report.professionalText.lineSequence().filter { it.startsWith("측정 요약: ") }.forEach {
            assertFalse(it, it.contains("응답을 보면") || it.contains("값을 종합하면"))
        }
    }

    @Test fun emotionResourceFacetsHaveDistinctSelfAssessmentVoicesAndDoNotOverstateMixedEvidence() {
        val assessment = DraftAssessmentBank.byRoute(Theme2Routes.EMOTION_TEST)!!
        fun report(signal: (Int) -> Int): DraftAssessmentResult {
            val answers = assessment.questions.mapIndexed { index, question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                val value = signal(index)
                val raw = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - value else value
                rule.options.indexOfFirst { it.score == raw }.also { assertTrue(question.id, it >= 0) }
            }
            return DraftAssessmentEngine.analyze(assessment, answers)
        }
        val high = report { 4 }
        val low = report { 0 }
        val expectedHigh = mapOf(
            "감정 알아차림" to "마음이 움직이기 시작하는 순간",
            "감정에 이름 붙이기" to "내 마음을 구체적인 말로 풀어내는 기술",
            "타인에게 표현하기" to "상대가 이해할 수 있는 방식으로 전하는 일",
            "표현 조절" to "내 마음과 상대의 상황을 함께 고려해 표현 방식"
        )
        val expectedLow = mapOf(
            "감정 알아차림" to "마음의 변화가 시작되는 순간",
            "감정에 이름 붙이기" to "복잡한 기분을 정확한 말로 옮기는 일",
            "타인에게 표현하기" to "마음을 밖으로 전하는 일",
            "표현 조절" to "솔직한 마음과 상황에 맞는 표현 사이에서 균형"
        )
        expectedHigh.forEach { (facet, phrase) ->
            val heading = "${facet}에서는\n"
            val highParagraph = high.generalText.substringAfter(heading).substringBefore("\n\n")
            val lowParagraph = low.generalText.substringAfter(heading).substringBefore("\n\n")
            assertTrue("$facet high: $highParagraph", highParagraph.contains(phrase))
            assertTrue("$facet low: $lowParagraph", lowParagraph.contains(expectedLow.getValue(facet)))
            assertNotEquals(highParagraph, lowParagraph)
            assertFalse("Professional report should keep its separate measurement narrative", high.professionalText.contains(phrase))
        }
        // Alternate within each individual facet, so each facet has genuinely
        // mixed evidence even if its aggregate happens to land in another band.
        val positions = mutableMapOf<String, Int>()
        val mixed = report { index ->
            val facet = assessment.questions[index].domain
            val pos = positions.getOrDefault(facet, 0)
            positions[facet] = pos + 1
            if (pos % 2 == 0) 0 else 4
        }
        expectedHigh.values.forEach { assertFalse(mixed.generalText.contains(it)) }
        expectedLow.values.forEach { assertFalse(mixed.generalText.contains(it)) }
    }

    @Test fun relationshipSelfWorthAndEmpathyFacetsUseEvidenceGatedDistinctAgreementVoices() {
        val expectations = mapOf(
            "관계 불안" to listOf(
                "가까운 사이에서 연락이나 의견이 엇갈려도 관계 자체가 위태로워졌다고 느끼는 쪽은 아니에요.",
                "상대의 반응이 달라질 때 관계를 다시 확인하고 싶은 마음에는 대체로 크게 공감하지 않는 편이에요.",
                "관계가 멀어질까 걱정하고 상대의 마음을 확인하려는 모습은 어느 한쪽으로 선명하게 기울지 않아요.",
                "답장이 늦거나 갈등이 생길 때는, 관계가 여전히 괜찮은지 확신을 얻고 싶은 마음에 비교적 가까워요.",
                "가까운 사람과 의견이 엇갈릴 때는, 갈등 자체만큼 관계가 계속 이어질지에 대한 확신이 중요하게 느껴지는 편이에요. 상대의 마음을 확인하고 싶다는 쪽에 매우 가까워요."
            ),
            "친밀감 회피" to listOf(
                "속마음을 나누거나 서로에게 기대는 과정에서 정서적인 거리를 먼저 확보하고 싶다는 설명은 자신과 거리가 있어요.",
                "가까운 사람에게 기대기보다 혼자 해결하는 편을 택한다는 설명에는 다소 낮게 공감하는 편이에요.",
                "가까운 관계에서도 혼자 정리할 시간과 정서적인 거리를 얼마나 원하는지는 한쪽으로 단정하기 어려워요.",
                "마음을 나눠야 하는 순간에는, 혼자 생각하고 감정을 정리할 공간을 비교적 중요하게 여기는 편이에요.",
                "관계가 가까워지더라도 혼자 정리할 공간을 지키고 감정적으로 기대지 않으려는 모습에 매우 가깝다고 느껴요. 이 거리감은 관계에 대한 애정의 크기와는 별개예요."
            ),
            "자기 수용과 기본 가치감" to listOf(
                "성과나 인정과 별개로 자신에게 가치가 있다고 여기는 일은 스스로 매우 어렵게 느끼는 편이에요.",
                "마음에 들지 않는 자신의 모습까지 받아들이는 데는 아직 어려움을 느끼는 쪽에 가까워요.",
                "잘하는 점만이 아니라 부족한 점까지 받아들이는 태도가 상황에 따라 달라진다고 느끼는 편이에요.",
                "기대에 못 미친 날에도 자신의 가치를 성과와 구별해 인정하는 일은 비교적 익숙하게 느껴져요.",
                "성과를 내지 못한 날에도, 나라는 사람의 가치는 그것으로 결정되지 않는다고 느끼는 편이에요. 자신을 지지할 수 있는 든든한 바탕이에요."
            ),
            "자기 신뢰와 유능감 인식" to listOf(
                "낯선 일 앞에서 자신의 판단이나 배워 나갈 힘을 믿는 일은 아직 스스로 어렵게 느껴지는 편이에요.",
                "필요한 방법을 찾아 문제를 해결할 수 있다는 믿음에 대해서는 다소 낮게 평가하는 편이에요.",
                "자신의 판단을 존중하고 해결 방법을 찾아갈 수 있다는 믿음은 상황에 따라 달라지는 쪽에 가까워요.",
                "아직 답을 모르는 문제라도 필요한 것을 배우며 해결해 갈 수 있다는 자신감을 비교적 가깝게 느껴요.",
                "처음부터 정답을 알아야 한다는 뜻은 아니에요. 부족한 점이 있어도 배우고 판단해 나갈 수 있다는 믿음을 자신의 뚜렷한 자원으로 느껴요."
            ),
            "실수 후 자기 대우" to listOf(
                "일이 뜻대로 풀리지 않았을 때 자신을 존중하면서 다시 도전할 기회를 주는 일은 스스로 매우 어렵게 느껴지는 편이에요.",
                "실수를 돌아보면서도 자신을 지나치게 몰아붙이지 않는 일에는 아직 어려움을 느끼는 편이에요.",
                "실수한 행동을 돌아보되 자신의 가치까지 낮추지 않는 태도를 항상 같다고 느끼지는 않아요.",
                "실수 뒤에도 배울 점을 찾고 다시 시도할 기회를 주는 자기 대우가 비교적 익숙하게 느껴져요.",
                "잘못된 행동은 돌아보되, 나라는 사람을 통째로 비난하는 것과는 구별할 수 있다고 느껴요. 실수 다음의 한 걸음을 허락하는 태도가 자신에게 매우 가까워요."
            ),
            "비교와 외부 평가의 영향" to listOf(
                "다른 사람의 성과나 평가를 접하고도 자신의 가치를 별도로 지키는 일은 스스로 매우 어렵게 느끼는 편이에요.",
                "주변의 평가와 나만의 기준을 분리하는 일은 아직 편안하지 않은 쪽에 가까워요.",
                "다른 사람의 반응과 별개로 자신의 기준과 속도를 인정하는 태도는 맥락에 따라 다르게 느껴지는 쪽이에요.",
                "다른 사람의 성과를 보거나 조언을 듣더라도, 자신의 기준을 유지하는 데 비교적 자신감이 있어요.",
                "비판에서 고칠 점을 찾는 것과 자신의 가치를 낮게 보는 것은 다른 일이에요. 주변 평가 속에서도 나름의 기준을 지킬 수 있다고 강하게 느껴요."
            ),
            "관점 수용" to listOf(
                "의견이 다른 사람의 입장에서 그 선택의 이유를 헤아리는 일은 스스로 매우 어렵게 느끼는 편이에요.",
                "내 판단과 상대가 처한 상황을 따로 생각해 보는 기술은 아직 다소 낯설게 느껴져요.",
                "서로 다른 사람의 입장에서 상황을 바라보는 일이 얼마나 편안한지는 맥락에 따라 다르다고 느껴요.",
                "동의하지 않는 의견이라도 그 사람의 상황과 이유를 헤아리는 일은 비교적 익숙하게 느껴져요.",
                "상대와 생각이 다를 때는, 동의하지 않더라도 그 선택에 이른 이유를 이해할 수 있다고 느끼는 편이에요. 상대와 나의 관점을 구별하는 일이 자신에게 익숙해요."
            ),
            "정서적 공감" to listOf(
                "상대가 표현하는 기쁨이나 어려움에 정서적으로 반응하고 그 마음을 헤아리는 일은 스스로 매우 어렵게 느끼는 편이에요.",
                "다른 사람의 감정 변화를 살피고 마음을 함께 느끼는 일에는 다소 낮게 자신을 평가하는 편이에요.",
                "상대의 감정을 헤아리고 필요한 반응을 고르는 일에는 상황에 따른 차이가 있다고 느껴요.",
                "상대가 기쁘거나 힘들어하는 모습을 살피고 마음을 헤아리는 일은 비교적 익숙하게 느껴져요.",
                "기쁜 소식에는 함께 기뻐하고 힘든 이야기에는 마음을 헤아리는 정서적 반응이 자신의 모습과 매우 가깝게 느껴져요."
            ),
            "공감 행동과 경계" to listOf(
                "상대가 원하는 도움을 확인하면서 자신의 시간과 에너지 한계도 지키는 일은 스스로 매우 어렵게 느껴지는 편이에요.",
                "도와주고 싶은 마음과 내가 감당할 수 있는 범위를 구별하는 일은 아직 익숙하지 않은 쪽이에요.",
                "도움이 필요한 순간에 상대의 선택과 자신의 한계를 함께 존중하는 일은 맥락에 따라 다르게 느껴져요.",
                "필요한 도움을 먼저 물어보고 감당할 수 있는 범위를 고려하는 일은 비교적 편안하게 느껴져요.",
                "마음을 이해한다고 모든 요구를 들어줄 필요는 없죠. 상대가 바라는 도움과 자신의 한계를 함께 존중하는 태도를 뚜렷한 자원으로 느껴요."
            ),
            "공감 후 정서 회복" to listOf(
                "감정적으로 무거운 대화 뒤 내 마음을 알아차리고 회복할 여유를 마련하는 일은 스스로 매우 어렵게 느껴지는 편이에요.",
                "다른 사람의 어려움이 오래 마음에 남을 때 자신을 돌볼 방법을 찾는 일이 아직 다소 낯설어요.",
                "공감 뒤 자신의 감정을 알아차리고 회복 시간을 마련하는 일이 얼마나 익숙한지는 상황에 따라 다르게 느껴져요.",
                "무거운 대화가 끝난 뒤 내 마음에 남은 감정을 살피고 회복할 여유를 찾는 일이 비교적 익숙하게 느껴져요.",
                "다른 사람의 이야기를 들은 뒤 내 마음에도 관심을 돌릴 수 있다고 느껴요. 필요한 회복 시간과 자신의 진정 방법을 찾는 일이 뚜렷한 자원이에요."
            )
        )
        var checkedFacets = 0
        listOf(122, 123, Theme2Routes.EMPATHY_TEST).forEach { route ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            fun report(signal: (DraftQuestion, Int) -> Int?): DraftAssessmentResult {
                return DraftAssessmentEngine.analyze(assessment, assessment.questions.mapIndexed { index, question ->
                    val value = signal(question, index) ?: return@mapIndexed DraftAssessmentEngine.SKIPPED_ANSWER
                    val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                    val raw = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - value else value
                    rule.options.indexOfFirst { it.score == raw }.takeIf { it >= 0 } ?: DraftAssessmentEngine.SKIPPED_ANSWER
                }, assessment.contextOptions.firstOrNull())
            }
            val full = (0..4).map { band -> report { _, _ -> band } }
            val domains = full.last().domains.filter {
                it.domain in expectations && it.scoredCount >= 3 &&
                    it.metric == EvidenceMetric.AGREEMENT && it.scoredCoverage >= 0.75 &&
                    it.meaning in setOf(DraftSignalMeaning.PERSONAL_RESOURCE, DraftSignalMeaning.PATTERN_ENDORSEMENT)
            }
            for (domain in domains) {
                val expected = expectations.getValue(domain.domain)
                full.forEachIndexed { band, result ->
                    val measured = result.domains.single { it.domain == domain.domain && it.meaning == domain.meaning && it.metric == domain.metric }
                    assertEquals(band.toDouble(), measured.meanScore!!, 0.0)
                    assertTrue("$route ${domain.domain} band=$band: ${result.generalText}", result.generalText.contains(expected[band]))
                    assertFalse("Professional evidence must not repeat the general interpretation", result.professionalText.contains(expected[band]))
                }
                val positions = mutableMapOf<String, Int>()
                val mixed = report { question, _ ->
                    val position = positions.getOrDefault(question.domain, 0)
                    positions[question.domain] = position + 1
                    if (position % 2 == 0) 0 else 4
                }
                val sparse = report { question, index -> if (question.domain == domain.domain && index == assessment.questions.indexOfFirst { it.domain == domain.domain }) 4 else null }
                expected.forEach { phrase ->
                    assertFalse("Mixed evidence must not trigger a uniform facet interpretation", mixed.generalText.contains(phrase))
                    assertFalse("Sparse evidence must not trigger a uniform facet interpretation", sparse.generalText.contains(phrase))
                }
                checkedFacets++
            }
        }
        assertEquals("All ten authored facet voices must be exercised", expectations.size, checkedFacets)
    }

    @Test fun savedDraftAnswerListsGrowWithoutChangingExistingAnswersOrDiscardingOverflow() {
        val oldAnswers = listOf(4, 1, DraftAssessmentEngine.SKIPPED_ANSWER, 2)
        assertEquals(oldAnswers + listOf(-1, -1, -1), normalizeDraftAnswerList(oldAnswers, 7))
        assertEquals(oldAnswers, normalizeDraftAnswerList(oldAnswers, oldAnswers.size))
        assertEquals(oldAnswers, normalizeDraftAnswerList(oldAnswers, 2))
    }

    @Test fun ordinalFrequencyReportsDoNotExposeMeanBasedVisualIndex() {
        val routes = listOf(125, 126, 129)
        routes.forEach { route ->
            val record = ArchivedAssessmentReport(
                id = "ordinal-frequency-$route",
                route = route,
                title = "순서형 빈도 검사",
                art = "sleep",
                createdAt = 1L,
                answered = 20,
                total = 20,
                preview = false,
                sample = false,
                generalHeading = "결과 요약",
                generalText = "순서형 빈도 범주 대비",
                professionalHeading = "심층 해석",
                professionalText = "순서형 빈도 프로필",
                sections = listOf(
                    ArchivedReportSection(
                        title = "영역 A · 빈도",
                        answered = 5,
                        total = 5,
                        commonLines = listOf("빈도 · 증상 경험·생활 영향"),
                        signal = null,
                        ordinalSignal = 4
                    ),
                    ArchivedReportSection(
                        title = "영역 B · 빈도",
                        answered = 5,
                        total = 5,
                        commonLines = listOf("빈도 · 증상 경험·생활 영향"),
                        signal = null,
                        ordinalSignal = 1
                    )
                ),
                disclaimer = "자기이해를 위한 결과입니다."
            )

            assertTrue("route=$route must not create arithmetic mean groups", reportDraftIndexGroups(record).isEmpty())
            assertNull("route=$route must not expose mean section signal",
                reportSectionSignal(record, record.sections.first()))
            assertEquals("route=$route must expose ordinal median", 4,
                reportOrdinalSectionSignal(record, record.sections.first()))
            assertEquals("route=$route must expose both ordinal facets", 2,
                reportOrdinalSignals(record).size)
        }
    }

    @Test fun ordinalBorderlineAgreementReportDoesNotExposeMeanBasedVisualIndex() {
        val record = ArchivedAssessmentReport(
            id = "ordinal-report",
            route = Theme2Routes.BPD_TEST,
            title = "경계선 성격 특성",
            art = "bpd",
            createdAt = 1L,
            answered = 24,
            total = 24,
            preview = false,
            sample = false,
            generalHeading = "결과 요약",
            generalText = "영역별 자기서술 동의 범주 대비",
            professionalHeading = "심층 해석",
            professionalText = "영역 간 자기서술 동의 프로필",
            sections = listOf(
                ArchivedReportSection(
                    title = "감정의 강도와 회복 · 동의",
                    answered = 7,
                    total = 7,
                    commonLines = listOf("동의 · 경험 패턴 동의"),
                    signal = 3.4
                ),
                ArchivedReportSection(
                    title = "관계의 안정감과 거리 · 동의",
                    answered = 7,
                    total = 7,
                    commonLines = listOf("동의 · 경험 패턴 동의"),
                    signal = 1.2
                )
            ),
            disclaimer = "자기이해를 위한 결과입니다."
        )

        assertTrue(reportDraftIndexGroups(record).isEmpty())
    }

    @Test fun allEighteenDraftAssessmentsHaveItemSpecificResponseDefinitions() {
        assertEquals(18, DraftAssessmentBank.tests.size)
        assertEquals(385, DraftAssessmentBank.tests.sumOf { it.questions.size })
        assertEquals(25, DraftAssessmentBank.byRoute(Theme2Routes.BPD_TEST)?.questions?.size)
        assertEquals((118..135).toSet(), DraftAssessmentBank.tests.map { it.route }.toSet())
        val ids = DraftAssessmentBank.tests.flatMap { it.questions }.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
        assertEquals(19, DraftAssessmentBank.byRoute(118)?.questions?.size)
        assertTrue(DraftAssessmentBank.tests.all { test ->
            test.questions.all { question ->
                question.prompt.isNotBlank() && question.domain.isNotBlank() &&
                    DraftAssessmentEngine.optionsFor(test, question).size >= 2
            }
        })
        assertTrue(DraftAssessmentBank.tests.none(DraftAssessmentBank::usesMockOptions))
        assertTrue(DraftAssessmentBank.placeholderRoutes.isEmpty())
        assertTrue(DraftAssessmentBank.tests.all { test ->
            test.questions.all { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                rule.options.all { it.text.isNotBlank() }
            }
        })
    }

    @Test fun all21MenuRoutesRemainUniqueAndEveryDraftQuestionCanBeAnswered() {
        val routes = Theme2Routes.testCategoryRoutes.flatMap { it.second }
        assertEquals(21, routes.size)
        assertEquals(21, routes.toSet().size)
        assertEquals(Theme2Routes.assessmentRoutes, routes.toSet())
        assertEquals(18, DraftAssessmentBank.tests.size)
        assertEquals(145, OneStageTestId.values().sumOf { OneStageQuestionBank.questions(it).size })
        for (test in DraftAssessmentBank.tests) {
            val answers = test.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(test, question, setOf(0, 1))
                } else 0
            }
            assertEquals(test.questions.indices.toList(), DraftAssessmentBank.answeredIndexes(test, answers))
            assertTrue(DraftAssessmentBank.answeredIndexes(test, List(test.questions.size) { -1 }).isEmpty())
            assertTrue(DraftAssessmentBank.answeredIndexes(test, emptyList()).isEmpty())
        }
    }

    @Test fun reverseScoringContextAndSafetyItemsAreExplicit() {
        val depression = DraftAssessmentBank.byRoute(118)!!
        val depressionSafety = depression.questions.single { it.id == "MOOD-13" }
        assertEquals(DraftSignalMeaning.SAFETY_CHECK,
            DraftAssessmentEngine.ruleFor(depression, depressionSafety).meaning)
        val depressionAnswers = depression.questions.map { if (it.id == "MOOD-13") 1 else 0 }
        val depressionResult = DraftAssessmentEngine.analyze(depression, depressionAnswers)
        assertEquals(listOf("MOOD-13"), depressionResult.safetyFlags.map { it.questionId })
        assertNull(depressionResult.domains.single { domain ->
            domain.evidence.any { it.questionId == "MOOD-13" }
        }.meanScore)
        val selfEsteem = DraftAssessmentBank.byRoute(123)!!
        val negative = selfEsteem.questions.first { it.id == "SE-04" }
        val positive = selfEsteem.questions.first { it.id == "SE-01" }
        assertEquals(DraftScorePolarity.REVERSE, DraftAssessmentEngine.ruleFor(selfEsteem, negative).polarity)
        assertEquals(DraftScorePolarity.FORWARD, DraftAssessmentEngine.ruleFor(selfEsteem, positive).polarity)

        val ocd = DraftAssessmentBank.byRoute(120)!!
        assertEquals(20, ocd.questions.size)
        assertEquals(EvidenceMetric.DURATION,
            DraftAssessmentEngine.ruleFor(ocd, ocd.questions.first { it.id == "OCD-13" }).metric)

        val alcohol = DraftAssessmentBank.byRoute(127)!!
        val context = alcohol.questions.first { it.id == "ALC-04" }
        assertEquals(DraftAnswerMode.MULTI_SELECT, DraftAssessmentEngine.ruleFor(alcohol, context).mode)
        assertEquals(2, DraftAssessmentEngine.ruleFor(alcohol, context).exclusiveOptionIndexes.size)
        assertEquals(DraftSignalMeaning.CONTEXT_ONLY, DraftAssessmentEngine.ruleFor(alcohol, context).meaning)
        val safety = alcohol.questions.first { it.id == "ALC-12" }
        assertEquals(DraftSignalMeaning.SAFETY_CHECK, DraftAssessmentEngine.ruleFor(alcohol, safety).meaning)

        val eating = DraftAssessmentBank.byRoute(128)!!
        assertEquals(DraftSignalMeaning.SAFETY_CHECK,
            DraftAssessmentEngine.ruleFor(eating, eating.questions.first { it.id == "ATE-16" }).meaning)

        val panic = DraftAssessmentBank.byRoute(129)!!
        assertEquals(24, panic.questions.size)
        assertEquals(DraftSignalMeaning.CONTEXT_ONLY,
            DraftAssessmentEngine.ruleFor(panic, panic.questions.first { it.id == "PAN-17" }).meaning)
        val panicContextRule = DraftAssessmentEngine.ruleFor(panic, panic.questions.first { it.id == "PAN-16" })
        val panicPeakRule = DraftAssessmentEngine.ruleFor(panic, panic.questions.first { it.id == "PAN-17" })
        assertEquals(DraftSignalMeaning.CONTEXT_ONLY, panicPeakRule.meaning)
        assertEquals(DraftScorePolarity.NONE, panicPeakRule.polarity)
        assertEquals(DraftAnswerMode.MULTI_SELECT, panicContextRule.mode)
        assertEquals(2, panicContextRule.exclusiveOptionIndexes.size)

        val autism = DraftAssessmentBank.byRoute(Theme2Routes.AUTISM_TEST)!!
        assertEquals(23, autism.questions.size)
        val autismImpact = DraftAssessmentEngine.ruleFor(autism, autism.questions.first { it.id == "AUT-17" })
        assertEquals(DraftSignalMeaning.SYMPTOM_EXPERIENCE, autismImpact.meaning)
        assertEquals(EvidenceMetric.IMPACT, autismImpact.metric)
        assertEquals(5, autismImpact.options.size)

        val ptsd = DraftAssessmentBank.byRoute(130)!!
        assertEquals(DraftSignalMeaning.CONTEXT_ONLY,
            DraftAssessmentEngine.ruleFor(ptsd, ptsd.questions.first { it.id == "TR-00" }).meaning)

        assertEquals(DraftSignalMeaning.PERSONAL_RESOURCE,
            DraftAssessmentEngine.ruleFor(eating, eating.questions.first { it.id == "ATE-17" }).meaning)
        assertEquals(DraftSignalMeaning.PERSONAL_RESOURCE,
            DraftAssessmentEngine.ruleFor(eating, eating.questions.first { it.id == "ATE-19" }).meaning)
        assertEquals(DraftSignalMeaning.SYMPTOM_EXPERIENCE,
            DraftAssessmentEngine.ruleFor(eating, eating.questions.first { it.id == "ATE-20" }).meaning)
        assertEquals(EvidenceMetric.FREQUENCY,
            DraftAssessmentEngine.ruleFor(panic, panic.questions.first { it.id == "PAN-24" }).metric)
        val bipolar = DraftAssessmentBank.byRoute(131)!!
        assertEquals(DraftSignalMeaning.CONTEXT_ONLY,
            DraftAssessmentEngine.ruleFor(bipolar, bipolar.questions.first { it.id == "BIP-17" }).meaning)
        assertEquals(DraftSignalMeaning.CONTEXT_ONLY,
            DraftAssessmentEngine.ruleFor(bipolar, bipolar.questions.first { it.id == "BIP-16" }).meaning)
        assertEquals(EvidenceMetric.DURATION,
            DraftAssessmentEngine.ruleFor(bipolar, bipolar.questions.first { it.id == "BIP-13" }).metric)
        assertNull(DraftAssessmentEngine.ruleFor(bipolar, bipolar.questions.first { it.id == "BIP-01" })
            .options[5].score)

        val alcoholAnswers = alcohol.questions.map { question ->
            if (question.id == "ALC-04") DraftAssessmentEngine.encodeSelection(alcohol, question, setOf(0, 1))
            else 0
        }
        val alcoholResult = DraftAssessmentEngine.analyze(alcohol, alcoholAnswers)
        val contextEvidence = alcoholResult.domains.flatMap { it.evidence }.first { it.questionId == "ALC-04" }
        assertEquals(2, contextEvidence.selectedTexts.size)
        assertNull(contextEvidence.interpretedScore)

        val relationship = DraftAssessmentBank.byRoute(122)!!
        assertEquals(DraftSignalMeaning.PATTERN_ENDORSEMENT,
            DraftAssessmentEngine.ruleFor(relationship, relationship.questions.first()).meaning)
        val bpd = DraftAssessmentBank.byRoute(Theme2Routes.BPD_TEST)!!
        assertEquals(DraftSignalMeaning.PATTERN_ENDORSEMENT,
            DraftAssessmentEngine.ruleFor(bpd, bpd.questions.first()).meaning)
        val relationshipResult = DraftAssessmentEngine.analyze(
            relationship,
            relationship.questions.map { 0 },
            relationship.contextOptions.first()
        )
        assertFalse(relationshipResult.generalText.contains(relationship.contextOptions.first()))
        assertFalse(relationshipResult.professionalText.contains(relationship.contextOptions.first()))
        assertTrue(relationshipResult.generalText.contains("생활 맥락은 점수와 종합지수에 더하지 않고, 상황을 이해하는 별도 정보로 활용합니다."))
        assertTrue(relationshipResult.professionalText.contains("생활 맥락은 점수와 종합지수에 더하지 않고, 상황을 이해하는 별도 정보로 활용합니다."))
    }

    @Test fun uncertainSafetyResponsesAreNotSilentlyTreatedAsNoConcern() {
        val cases = listOf(
            Triple(118, "MOOD-13", listOf("위험이 없다는 뜻이 아닙니다", "109", "혼자 있지")),
            Triple(127, "ALC-12", listOf("위험이 없다는 뜻이 아닙니다", "운전", "중독 관련 전문기관")),
            Triple(128, "ATE-16", listOf("위험이 없다는 뜻이 아닙니다", "하제 사용", "의료·정신건강 전문가"))
        )
        cases.forEach { (route, questionId, expected) ->
            val test = DraftAssessmentBank.byRoute(route)!!
            val question = test.questions.single { it.id == questionId }
            val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            answers[test.questions.indexOf(question)] =
                DraftAssessmentEngine.optionsFor(test, question).indexOfFirst { it.text == "답하기 어렵다" }
            val result = DraftAssessmentEngine.analyze(test, answers)
            assertTrue("An uncertain safety response is not a confirmed concern", result.safetyFlags.isEmpty())
            val safetyDomain = result.domains.single { domain ->
                domain.evidence.any { it.questionId == questionId }
            }
            assertNull(safetyDomain.meanScore)
            listOf(result.generalText, result.professionalText).forEach { report ->
                expected.forEach { fragment ->
                    assertTrue("$questionId uncertainty guidance must include '$fragment'", report.contains(fragment))
                }
            }
        }
    }

    @Test fun safetyConcernReportsGiveQuestionSpecificActionableGuidance() {
        val cases = listOf(
            Triple(118, "MOOD-13", listOf("109", "24시간", "112·119", "혼자 있지")),
            Triple(127, "ALC-12", listOf("운전", "기계 조작", "중독 관련 전문기관")),
            Triple(128, "ATE-16", listOf("하제 사용", "비난", "응급 진료"))
        )

        cases.forEach { (route, questionId, expectedGuidance) ->
            val test = DraftAssessmentBank.byRoute(route)!!
            val question = test.questions.single { it.id == questionId }
            val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            val index = test.questions.indexOf(question)
            answers[index] = DraftAssessmentEngine.encodeSelection(test, question, setOf(1))

            val result = DraftAssessmentEngine.analyze(test, answers)
            assertEquals(listOf(questionId), result.safetyFlags.map { it.questionId })
            val safetyDomain = result.domains.single { domain ->
                domain.evidence.any { it.questionId == questionId }
            }
            assertNull(safetyDomain.meanScore)
            assertEquals(0, safetyDomain.scoredCount)

            listOf(result.generalText, result.professionalText).forEach { report ->
                expectedGuidance.forEach { fragment ->
                    assertTrue("$questionId guidance must include '$fragment'", report.contains(fragment))
                }
                if (questionId != "MOOD-13") {
                    assertFalse("Only the self-harm check should show the 109 crisis line",
                        report.contains("자살예방상담전화 109"))
                }
            }
        }
    }

    @Test fun safetyGuidanceAppearsBeforeLongDomainInterpretation() {
        val assessment = DraftAssessmentBank.byRoute(118)!!
        val question = assessment.questions.single { it.id == "MOOD-13" }
        val answers = MutableList(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        val firstDomainQuestion = assessment.questions.first()
        val firstDomainRule = DraftAssessmentEngine.ruleFor(assessment, firstDomainQuestion)
        val firstDomainScore = firstDomainRule.options.indexOfFirst { it.score == 3 }
        assertTrue("The first domain needs a scoreable option", firstDomainScore >= 0)
        answers[assessment.questions.indexOf(firstDomainQuestion)] =
            DraftAssessmentEngine.encodeSelection(assessment, firstDomainQuestion, setOf(firstDomainScore))
        answers[assessment.questions.indexOf(question)] =
            DraftAssessmentEngine.encodeSelection(assessment, question, setOf(1))
        val result = DraftAssessmentEngine.analyze(assessment, answers)
        listOf(result.generalText, result.professionalText).forEach { report ->
            val safetyHeading = report.indexOf("건강과 안전을 위한 안내")
            val firstDomain = report.indexOf("기분과 흥미에서는")
            assertTrue("Safety guidance must be present", safetyHeading >= 0)
            assertTrue("Safety guidance must precede domain interpretation", firstDomain > safetyHeading)
            assertEquals("Safety guidance must appear once", 1,
                "건강과 안전을 위한 안내".toRegex().findAll(report).count())
        }
    }

    private fun assertSafetyGuidanceStates(
        route: Int, questionId: String,
        noConcernText: String, uncertainText: String, concernText: String
    ) {
        val assessment = DraftAssessmentBank.byRoute(route)!!
        val question = assessment.questions.single { it.id == questionId }
        val options = DraftAssessmentEngine.optionsFor(assessment, question)
        assertEquals("$questionId no-concern option", "없었다", options[0].text)
        assertEquals("$questionId concern option", "있었다", options[1].text)
        assertEquals("$questionId uncertain option", "답하기 어렵다", options[2].text)

        fun resultFor(optionIndex: Int): DraftAssessmentResult {
            val answers = MutableList(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            answers[assessment.questions.indexOf(question)] =
                DraftAssessmentEngine.encodeSelection(assessment, question, setOf(optionIndex))
            return DraftAssessmentEngine.analyze(assessment, answers)
        }
        val noConcern = resultFor(0)
        listOf(noConcern.generalText, noConcern.professionalText).forEach { report ->
            assertTrue("$questionId no-concern response", report.contains(noConcernText))
            assertFalse("$questionId no-concern must not be labeled uncertain", report.contains(uncertainText))
        }
        val uncertain = resultFor(2)
        listOf(uncertain.generalText, uncertain.professionalText).forEach { report ->
            assertTrue("$questionId uncertain response", report.contains(uncertainText))
            assertFalse("$questionId uncertain must not be labeled no-concern", report.contains(noConcernText))
        }
        val concern = resultFor(1)
        listOf(concern.generalText, concern.professionalText).forEach { report ->
            assertTrue("$questionId concern response", report.contains(concernText))
            assertFalse("$questionId concern must not use uncertain wording", report.contains(uncertainText))
        }
    }

    @Test fun moodSafetyGuidanceDistinguishesNoConcernFromUncertainResponse() {
        assertSafetyGuidanceStates(
            118, "MOOD-13",
            "최근 2주 동안 해당 생각이 없었다는 점은 현재의 안전 확인 정보로만 다룹니다.",
            "현재 안전 여부가 불확실한 경우는 위험이 없다는 뜻이 아닙니다",
            "최근 2주 동안 죽고 싶거나 스스로를 다치게 할 생각이 있었다면, 지금은 괜찮더라도"
        )
    }

    @Test fun alcoholSafetyGuidanceDistinguishesNoConcernFromUncertainResponse() {
        assertSafetyGuidanceStates(
            127, "ALC-12",
            "최근 12개월 동안 음주와 관련한 안전 우려는 일반 점수와 분리해 안전 정보로만 다룹니다.",
            "음주 관련 안전 여부가 불확실한 경우는 위험이 없다는 뜻이 아닙니다",
            "음주 후에는 운전이나 기계 조작을 하지 말고"
        )
    }

    @Test fun eatingSafetyGuidanceDistinguishesNoConcernFromUncertainResponse() {
        assertSafetyGuidanceStates(
            128, "ATE-16",
            "최근 4주 동안 몸을 해칠 수 있는 섭식 행동은 확인되지 않았으며, 이 정보는 안전 확인에만 활용합니다.",
            "섭식 관련 안전 여부가 불확실한 경우는 위험이 없다는 뜻이 아닙니다",
            "구토 유도·하제 사용·장시간 금식·몸을 해칠 정도의 운동이 있었다면"
        )
    }

    @Test fun contextOnlySelectionsAppearInBothReportsWithoutEnteringScoresOrIndices() {
        val alcohol = DraftAssessmentBank.byRoute(127)!!
        val answers = MutableList(alcohol.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        val contextQuestion = alcohol.questions.first { it.id == "ALC-04" }
        val contextIndex = alcohol.questions.indexOf(contextQuestion)
        answers[contextIndex] = DraftAssessmentEngine.encodeSelection(alcohol, contextQuestion, setOf(0, 1))

        val result = DraftAssessmentEngine.analyze(alcohol, answers)
        val contextDomain = result.domains.first { domain ->
            domain.evidence.any { it.questionId == "ALC-04" }
        }
        val contextEvidence = contextDomain.evidence.first { it.questionId == "ALC-04" }

        assertNull(contextEvidence.interpretedScore)
        assertNull(contextDomain.meanScore)
        assertEquals(0, contextDomain.scoredCount)
        contextEvidence.selectedTexts.forEach { selected ->
            assertFalse(result.generalText.contains(selected))
            assertFalse(result.professionalText.contains(selected))
        }
        assertTrue(result.generalText.contains("맥락 정보 1건"))
        assertTrue(result.professionalText.contains("맥락 정보 1건"))
        assertTrue(result.generalText.contains("점수나 종합지수에 더하지 않고"))
        assertTrue(result.professionalText.contains("점수나 종합지수에 더하지 않고"))
    }

    @Test fun bpdRecoveryContextQuestionAppendsWithoutChangingExistingSavedAnswers() {
        val assessment = DraftAssessmentBank.byRoute(Theme2Routes.BPD_TEST)!!
        val oldAnswers = (0 until 24).toList()
        val expanded = normalizeDraftAnswerList(oldAnswers, assessment.questions.size)
        assertEquals(25, assessment.questions.size)
        assertEquals(oldAnswers, expanded.take(24))
        assertEquals(-1, expanded.last())
        assertEquals("BPD-25", assessment.questions.last().id)
    }

    @Test fun borderlineRecoveryResourceIsContextOnlyAndDoesNotClaimAnUnmeasuredEffect() {
        val assessment = DraftAssessmentBank.byRoute(Theme2Routes.BPD_TEST)!!
        val question = assessment.questions.single { it.id == "BPD-25" }
        val rule = DraftAssessmentEngine.ruleFor(assessment, question)
        assertEquals(DraftAnswerMode.MULTI_SELECT, rule.mode)
        assertEquals(DraftSignalMeaning.CONTEXT_ONLY, rule.meaning)
        assertEquals(DraftScorePolarity.NONE, rule.polarity)
        assertEquals(setOf(5, 6), rule.exclusiveOptionIndexes)
        assertTrue(rule.options.all { it.score == null })

        val answers = MutableList(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        answers[assessment.questions.indexOf(question)] =
            DraftAssessmentEngine.encodeSelection(assessment, question, setOf(0, 3))
        val result = DraftAssessmentEngine.analyze(assessment, answers)
        val resourceDomain = result.domains.single { it.evidence.any { item -> item.questionId == "BPD-25" } }
        assertNull(resourceDomain.meanScore)
        assertEquals(0, resourceDomain.scoredCount)
        assertEquals(1, resourceDomain.answered)
        assertTrue(result.safetyFlags.isEmpty())
        assertTrue(result.generalText.contains("자기 조절을 위한 단독 시간"))
        assertTrue(result.generalText.contains("신체 긴장을 낮추는 활동"))
        assertTrue(result.professionalText.contains("선택된 범주 2개"))
        assertTrue(result.professionalText.contains("실제 효과·지속성"))
        listOf(0, 3).map { rule.options[it].text }.forEach { selected ->
            assertFalse(result.generalText.contains(selected))
            assertFalse(result.professionalText.contains(selected))
        }

        listOf(5, 6).forEach { optionIndex ->
            val uncertainAnswers = MutableList(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            uncertainAnswers[assessment.questions.indexOf(question)] =
                DraftAssessmentEngine.encodeSelection(assessment, question, setOf(optionIndex))
            val uncertain = DraftAssessmentEngine.analyze(assessment, uncertainAnswers)
            assertNull(uncertain.domains.single { it.evidence.any { item -> item.questionId == "BPD-25" } }.meanScore)
            assertTrue(uncertain.generalText.contains("회복"))
            assertTrue(uncertain.professionalText.contains("회복"))
        }
    }

    @Test fun bpdRecoveryContextArchiveSectionIsNotMislabelledAsOrdinalAgreement() {
        val assessment = DraftAssessmentBank.byRoute(Theme2Routes.BPD_TEST)!!
        val question = assessment.questions.single { it.id == "BPD-25" }
        val answers = MutableList(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        answers[assessment.questions.indexOf(question)] =
            DraftAssessmentEngine.encodeSelection(assessment, question, setOf(0, 3))
        val result = DraftAssessmentEngine.analyze(assessment, answers)
        val domain = result.domains.single { it.evidence.any { item -> item.questionId == "BPD-25" } }

        val section = archivedDraftReportSection(Theme2Routes.BPD_TEST, domain)
        assertEquals("감정 회복을 돕는 방법 · 맥락 정보", section.title)
        assertTrue(section.generalLines.any { it.contains("비점수화 맥락 정보") })
        assertTrue(section.professionalLines.first().contains("비점수화 맥락 정보"))
        assertFalse(section.professionalLines.first().contains("5단계 동의 범주"))
        assertEquals(listOf("맥락 정보 · 비점수화 맥락 정보"), section.commonLines)
        assertNull(section.signal)
        assertNull(section.ordinalSignal)
    }

    @Test fun sparseDomainsDescribeObservedSignalsWithoutClaimingAStablePattern() {
        val test = DraftAssessmentBank.byRoute(119)!!
        for (count in 1..2) {
            val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            repeat(count) { answers[it] = 4 }

            val result = DraftAssessmentEngine.analyze(test, answers)
            val domain = result.domains.first { it.evidence.any { evidence -> evidence.questionId == test.questions[0].id } }

            assertEquals(count, domain.scoredCount)
            assertTrue(result.generalText.contains("확인 가능한 응답의 중앙 범주는"))
            assertTrue(result.professionalText.contains("${count}/${domain.total}개"))
            assertTrue(result.professionalText.contains("중앙 응답 범주"))
            assertTrue(result.professionalText.contains("걱정이 한 가지 문제에서 다른 문제로 번지는 것과, 이미 지나간 생각에서 벗어나기 어려운 경험을 함께 다룹니다.\n"))
            assertFalse(result.professionalText.contains(", 측정 요약:"))
            assertTrue(result.professionalText.contains("근거가 적어 영역 전체를 대표하지 않으며"))
            assertFalse(result.generalText.contains("추가 응답이 쌓인 뒤"))
            assertFalse(result.professionalText.contains("해석을 유보합니다"))
        }
    }

    @Test fun empathyDiscomfortAndCopingDomainsRetainDistinctScenesAndMeanings() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.EMPATHY_TEST)!!
        assertEquals("공감 상황의 불편감", test.questions.single { it.id == "EMP-09" }.domain)
        assertEquals("공감 상황의 감정 구분·대처 자원",
            test.questions.single { it.id == "EMP-17" }.domain)

        val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        listOf("EMP-09", "EMP-10", "EMP-17", "EMP-18").forEach { id ->
            val index = test.questions.indexOfFirst { it.id == id }
            answers[index] = 4
        }

        val result = DraftAssessmentEngine.analyze(test, answers)
        val discomfortScene = "상대의 감정이 낯설거나 부담스럽게 느껴질 때는,"
        val copingScene = "상대의 감정과 내 감정을 구분하고, 필요한 도움의 범위를 판단해야 할 때는,"
        val professionalDiscomfortScene =
            "타인의 감정에 마음이 움직이는 것과 그 상황에서 압도되거나 불편함을 느끼는 것은 구별해야 합니다."
        val professionalCopingScene =
            "상대의 감정과 내 감정을 구별하면서 실질적으로 도울 수 있는 범위를 판단하는 대처 자원입니다."

        assertEquals("General report must retain its two assessment-specific scenes",
            1, result.generalText.split(discomfortScene).size - 1)
        assertEquals(1, result.generalText.split(copingScene).size - 1)
        assertEquals("Professional report must introduce each complete scene once",
            1, result.professionalText.split(professionalDiscomfortScene).size - 1)
        assertEquals(1, result.professionalText.split(professionalCopingScene).size - 1)
        listOf(result.generalText, result.professionalText).forEach { report ->
            assertTrue(report.contains("공감 상황의 불편감에서는"))
            assertTrue(report.contains("공감 상황의 감정 구분·대처 자원에서는"))
            assertFalse(report.contains("해당 경험의 양상은 아직 일부 장면에서만 뚜렷합니다."))
            assertFalse(report.contains("활용 가능한 자원과 기술은 아직 일부 장면에서만 뚜렷합니다."))
        }
        assertTrue(result.generalText.contains("이 장면의 경험만으로 영역 전체의 반복 양상이라고 볼 수는 없어요."))
        assertTrue(result.professionalText.contains("이 세부 장면의 경험만으로 영역 전체의 반복 양상을 판단하지 않습니다."))
        assertTrue(result.generalText.contains("이 장면에서 확인되는 자원 신호이며"))
        assertTrue(result.professionalText.contains("이 자원 신호는 해당 세부 주제에 한정해 해석하며"))
    }

    @Test fun bipolarNarrativeSeparatesSamePeriodFromDifferentPeriods() {
        val test = DraftAssessmentBank.byRoute(131)!!
        val timingQuestion = test.questions.first { it.id == "BIP-17" }
        val cases = listOf(
            Triple(0, "변화가 겹친 구간을 이해하려면", "시간적 관계는 하나의 점수로 묶지 않습니다"),
            Triple(1, "변화마다 시작과 끝", "변화별 시점을 하나의 흐름으로 합치면"),
            Triple(2, "어떤 순서와 간격으로 이어졌는지 구성하기 어려워요", "시간적 연결을 구성하기 어렵습니다")
        )
        cases.forEach { (choice, expectedGeneral, expectedProfessional) ->
            val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            answers[test.questions.indexOf(timingQuestion)] = choice
            val result = DraftAssessmentEngine.analyze(test, answers)
            assertTrue(result.generalText.contains(expectedGeneral))
            assertTrue(result.professionalText.contains(expectedProfessional))
            assertTrue(result.generalText.contains("점수에 더하지 않는 맥락 정보"))
            assertTrue(result.professionalText.contains("점수에 합산하지 않는 맥락 정보"))
            val selectedText = DraftAssessmentEngine.optionsFor(test, timingQuestion)[choice].text
            assertFalse(result.generalText.contains(selectedText))
            assertFalse(result.professionalText.contains(selectedText))
            assertFalse(result.generalText.contains("양상이 확인돼요"))
            assertFalse(result.professionalText.contains("시기 확인 응답은"))
        }
    }


    @Test fun bipolarLowPeriodContextAddsInterpretiveBoundaryWithoutRepeatingTheChoice() {
        val test = DraftAssessmentBank.byRoute(131)!!
        val question = test.questions.single { it.id == "BIP-16" }
        val expected = listOf(
            "현재 확인된 변화만으로 별도의 저하 구간까지 가정하지는 않아요." to "별도의 저하 구간을 전제로 해석할 근거가 없습니다.",
            "기분과 활동의 변화 폭을 이해할 때는 활력이 높아진 구간만이 아니라" to "변화의 전체 폭을 이해하려면 활동이 높아진 구간뿐 아니라",
            "저하 구간의 존재 여부는 현재 자료만으로 정하기 어려워요." to "저하 구간의 존재 여부는 현재 자료에서 확정할 수 없습니다."
        )
        expected.forEachIndexed { choice, (general, professional) ->
            val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            answers[test.questions.indexOf(question)] = choice
            val result = DraftAssessmentEngine.analyze(test, answers)
            val selected = DraftAssessmentEngine.optionsFor(test, question)[choice].text
            assertTrue(result.generalText.contains(general))
            assertTrue(result.professionalText.contains(professional))
            assertFalse(result.generalText.contains(selected))
            assertFalse(result.professionalText.contains(selected))
        }
    }

    @Test fun bipolarUnquantifiedRecurrenceIsPreservedWithoutAnInventedCountOrScore() {
        val test = DraftAssessmentBank.byRoute(131)!!
        val recurrence = "반복되었으나 횟수는 기억하기 어렵다"
        fun resultFor(includeScoredAndUnknown: Boolean): DraftAssessmentResult {
            val answers = test.questions.map { question ->
                val text = when (question.id) {
                    "BIP-01", "BIP-02" -> recurrence
                    "BIP-03" -> "없었다".takeIf { includeScoredAndUnknown }
                    "BIP-04" -> "잘 모르겠다 / 판단하기 어렵다".takeIf { includeScoredAndUnknown }
                    else -> null
                }
                if (text == null) DraftAssessmentEngine.SKIPPED_ANSWER
                else DraftAssessmentEngine.optionsFor(test, question).indexOfFirst {
                    it.text.substringBefore(" · ") == text
                }.also { assertTrue(question.id, it >= 0) }
            }
            return DraftAssessmentEngine.analyze(test, answers)
        }
        for (mixed in listOf(false, true)) {
            val result = resultFor(mixed)
            val domain = result.domains.single()
            assertEquals(if (mixed) 4 else 2, result.answered)
            assertEquals(if (mixed) 1 else 0, domain.scoredCount)
            if (mixed) assertEquals(0.0, domain.meanScore!!, 0.0) else assertNull(domain.meanScore)
            assertTrue(result.generalText.contains("발생 횟수를 수치로 환산하기 어려운 2개 항목은 평균에서 제외했어요."))
            assertTrue(result.professionalText.contains("발생 횟수를 수치로 환산할 만큼의 정보가 없는 2개 항목은 평균에서 제외했습니다."))
            assertTrue(result.professionalText.contains("정확한 횟수나 서로 다른 시기의 수는 추정하지 않습니다."))
            assertFalse(result.generalText.contains(recurrence))
            assertFalse(result.professionalText.contains(recurrence))
            assertFalse(result.generalText.contains("반복됐다고 답한"))
            assertFalse(result.professionalText.contains("반복됐다고 보고했지만"))
            if (mixed) {
                assertTrue("Missing excluded-item note in GENERAL: ${result.generalText}", result.generalText.contains("점수화되지 않은 1개 항목은 점수에서 제외했어요."))
                assertTrue("Missing excluded-item note in PROFESSIONAL: ${result.professionalText}", result.professionalText.contains("점수화되지 않은 1개 항목은 점수 산출에서 제외했습니다."))
                assertFalse(result.generalText.contains("판단하기 어렵다고 답한 3개 항목"))
            }
        }
    }

    @Test fun bipolarTimingAnswerRemainsAuthoritativeWhenRecurrenceCountIsUnknown() {
        val test = DraftAssessmentBank.byRoute(131)!!
        val recurrence = "반복되었으나 횟수는 기억하기 어렵다"
        val timingCases = listOf(
            Triple(
                "여러 변화가 같은 시기에 함께 나타났다",
                "변화가 겹친 구간을 이해하려면",
                "시간적 관계는 하나의 점수로 묶지 않습니다"
            ),
            Triple(
                "각 변화가 서로 다른 시기에 나타났다",
                "변화마다 시작과 끝",
                "변화별 시점을 하나의 흐름으로 합치면"
            ),
            Triple(
                "기억하기 어렵다",
                "어떤 순서와 간격으로 이어졌는지 구성하기 어려워요",
                "시간적 연결을 구성하기 어렵습니다"
            )
        )
        timingCases.forEach { (timingAnswer, generalExpected, professionalExpected) ->
            val answers = test.questions.map { question ->
                val selectedText = when (question.id) {
                    "BIP-01", "BIP-02" -> recurrence
                    "BIP-17" -> timingAnswer
                    else -> null
                }
                if (selectedText == null) DraftAssessmentEngine.SKIPPED_ANSWER
                else DraftAssessmentEngine.optionsFor(test, question).indexOfFirst {
                    it.text.substringBefore(" · ") == selectedText
                }.also { assertTrue(question.id, it >= 0) }
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            assertTrue("$timingAnswer general: ${result.generalText}", result.generalText.contains(generalExpected))
            assertTrue("$timingAnswer professional: ${result.professionalText}", result.professionalText.contains(professionalExpected))
            assertTrue(result.generalText.contains("횟수나 서로 다른 시기의 수를 임의로 계산하지 않았어요."))
            assertTrue(result.professionalText.contains("정확한 횟수나 서로 다른 시기의 수는 추정하지 않습니다."))
            assertFalse(result.generalText.contains("양상이 확인돼요"))
            assertFalse(result.professionalText.contains("시기 확인 응답은"))
        }
    }

    @Test fun bipolarDurationNarrativeDistinguishesNoEpisodeFromShortDuration() {
        val test = DraftAssessmentBank.byRoute(131)!!

        fun resultFor(bip13: String, bip24: String): DraftAssessmentResult {
            val answers = test.questions.map { question ->
                val options = DraftAssessmentEngine.optionsFor(test, question)
                val selectedText = when (question.id) {
                    "BIP-13" -> bip13
                    "BIP-24" -> bip24
                    else -> null
                }
                if (selectedText == null) options.lastIndex
                else options.indexOfFirst { it.text == selectedText }
            }
            assertTrue("Every selected duration option must exist", answers.all { it >= 0 })
            return DraftAssessmentEngine.analyze(test, answers)
        }

        val noEpisode = resultFor("해당 시기가 없었다", "해당 시기가 없었다")
        val noEpisodeDuration = noEpisode.domains.single { it.metric == EvidenceMetric.DURATION }
        assertEquals(2, noEpisodeDuration.scoredCount)
        assertEquals(0.0, noEpisodeDuration.meanScore!!, 0.0)
        assertTrue(noEpisode.generalText.contains("지속 기간 점수가 낮다고 해서 경험이 짧게 이어졌다는 뜻은 아니에요."))
        assertTrue(noEpisode.professionalText.contains("지속 기간의 낮은 값이 곧 짧은 기간을 뜻하지는 않습니다."))
        assertFalse(noEpisode.professionalText.contains("점수화된 지속 기간 응답"))
        assertFalse(noEpisode.generalText.contains("해당 시기가 없었어요"))
        assertFalse(noEpisode.professionalText.contains("해당 시기가 없었다는 응답이 확인됩니다"))
        assertFalse(noEpisode.generalText.contains("그 장면이 오래 이어지는 일은 드물었어요."))
        assertFalse(noEpisode.professionalText.contains("그 장면이 오래 이어지는 일은 드물었어요."))

        val mixed = resultFor("해당 시기가 없었다", "4~6일")
        assertTrue(mixed.generalText.contains("경험 유무와 지속 길이를 혼동할 수 있어요."))
        assertTrue(mixed.professionalText.contains("단일 평균은 경험 여부와 지속 길이를 혼동시킬 수 있습니다."))
        assertFalse(mixed.professionalText.contains("점수화된 지속 기간 응답"))
        assertFalse(mixed.generalText.contains("해당 시기가 없었다는 답"))
        assertFalse(mixed.professionalText.contains("해당 시기가 없었다는 응답"))
        assertFalse(mixed.generalText.contains("대체로 짧게 지나가는 장면이었어요."))

        val partial = resultFor("해당 시기가 없었다", "잘 모르겠다 / 판단하기 어렵다")
        assertTrue(partial.generalText.contains("근거가 부족한 항목을 경험이 없었던 것으로 간주하지 말고"))
        assertTrue(partial.professionalText.contains("미확정 정보는 부재의 근거가 아니며"))
        assertFalse(partial.generalText.contains("최근 12개월 동안 해당 시기가 없었다고 답했어요."))
        assertFalse(partial.professionalText.contains("최근 12개월 동안 해당 시기가 없었다는 응답이 확인됩니다."))
    }

    private fun assertContextOnlyCase(
        route: Int,
        questionId: String,
        generalFragment: String,
        professionalFragment: String
    ) {
        val test = DraftAssessmentBank.byRoute(route)!!
        val question = test.questions.single { it.id == questionId }
        val selected = DraftAssessmentEngine.optionsFor(test, question).first().text
        val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        answers[test.questions.indexOf(question)] = DraftAssessmentEngine.encodeSelection(test, question, setOf(0))
        val result = DraftAssessmentEngine.analyze(test, answers)
        assertTrue("$questionId general context interpretation: ${result.generalText}",
            result.generalText.contains(generalFragment))
        assertTrue("$questionId professional context interpretation: ${result.professionalText}",
            result.professionalText.contains(professionalFragment))
        if (selected.length >= 16) {
            assertFalse("$questionId general must not repeat the selected choice",
                result.generalText.contains(selected))
            assertFalse("$questionId professional must not repeat the selected choice",
                result.professionalText.contains(selected))
        }
    }

    @Test fun traumaContextOnlyNarrativeExplainsItsRoleWithoutRepeatingChoices() =
        assertContextOnlyCase(130, "TR-00", "경험의 사건 맥락", "사건 맥락 항목")

    @Test fun panicTriggerContextOnlyNarrativeExplainsItsRoleWithoutRepeatingChoices() =
        assertContextOnlyCase(129, "PAN-16", "촉발 요인", "촉발 요인과 당시의 신체·생활 상태")

    @Test fun panicPeakTimingContextOnlyNarrativeExplainsItsRoleWithoutRepeatingChoices() =
        assertContextOnlyCase(129, "PAN-17", "반응이 가장 강해지기까지 걸린 시간", "반응이 가장 강해지기까지 걸린 시간")

    @Test fun alcoholSituationContextOnlyNarrativeExplainsItsRoleWithoutRepeatingChoices() =
        assertContextOnlyCase(127, "ALC-04", "음주 상황을 이해하는 보조 정보", "음주 상황을 이해하는 보조 정보")

    @Test fun alcoholControlContextOnlyNarrativeExplainsItsRoleWithoutRepeatingChoices() =
        assertContextOnlyCase(127, "ALC-07", "줄이거나 쉬려는 실행은 확인되지 않았어요", "줄이거나 쉬려는 실행 시도는 확인되지 않았습니다")

    @Test fun panicPeakContextDoesNotAssumeAnEpisodeOrInventPeakTiming() {
        val test = DraftAssessmentBank.byRoute(129)!!
        val question = test.questions.single { it.id == "PAN-17" }
        val questionIndex = test.questions.indexOf(question)
        val options = DraftAssessmentEngine.optionsFor(test, question)
        fun resultFor(optionText: String): DraftAssessmentResult {
            val optionIndex = options.indexOfFirst { it.text == optionText }
            assertTrue("PAN-17 option must exist: $optionText", optionIndex >= 0)
            val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            answers[questionIndex] = optionIndex
            return DraftAssessmentEngine.analyze(test, answers)
        }

        val noEpisode = resultFor("갑작스러운 불안 경험이 없었다")
        assertTrue(noEpisode.generalText.contains("해당 기간에 갑작스러운 불안 반응이 없었던 경우는 빈도 점수와 분리해 다뤄요."))
        assertTrue(noEpisode.professionalText.contains("최고조까지 걸리는 시간을 산출하거나 해석하지 않으며"))
        assertFalse(noEpisode.generalText.contains("반응이 가장 강해지기까지 걸린 시간은"))

        val uncertain = resultFor("기억하기 어렵다")
        assertTrue(uncertain.generalText.contains("미확정으로 남겨 두었어요"))
        assertTrue(uncertain.professionalText.contains("미확정 정보로 남겨 두었습니다"))
        assertFalse(uncertain.generalText.contains("빠르게 높아지는 양상"))

        val timed = resultFor("시작한 뒤 몇 분 안에 가장 강해졌다")
        assertTrue(timed.generalText.contains("반응이 가장 강해지기까지 걸린 시간"))
        assertTrue(timed.professionalText.contains("빈도·생활 영향 점수와 분리한 시간 맥락"))
    }

    @Test fun contextOnlyNarrativesRespectNoEventAndUncertainResponses() {
        data class Case(
            val route: Int, val questionId: String, val answer: String,
            val general: String, val professional: String
        )
        val cases = listOf(
            Case(130, "TR-00", "아니오", "사건 맥락은 증상 점수와 분리해 이해합니다", "사건 맥락은 증상 점수와 분리해 해석합니다"),
            Case(130, "TR-00", "판단하기 어렵다", "사건 맥락 여부는 미확정으로 남겨 두었어요", "사건 맥락은 미확정 상태로 남아 있습니다"),
            Case(129, "PAN-16", "해당 없음", "특정 촉발 요인에 관한 정보는 점수에 더하지 않는 맥락 정보", "특정 촉발 요인에 관한 정보는 비점수화 맥락 정보"),
            Case(129, "PAN-16", "판단하기 어려움", "촉발 요인은 미확정으로 남겨 두었어요", "촉발 요인은 미확정 정보로 남겨 두었습니다"),
            Case(127, "ALC-04", "해당 없음", "특정 음주 상황에 관한 맥락 정보는 점수에 더하지 않아요", "특정 음주 상황에 관한 맥락 정보는 점수화하지 않습니다"),
            Case(127, "ALC-04", "판단하기 어려움", "음주 상황은 미확정으로 남겨 두었어요", "음주 상황은 미확정 정보로 남겨 두었습니다"),
            Case(127, "ALC-07", "줄이거나 쉬려고 시도한 적이 없다", "줄이거나 쉬려는 실행은 확인되지 않았어요", "줄이거나 쉬려는 실행 시도는 확인되지 않았습니다"),
            Case(127, "ALC-07", "생각만 해보았다", "조절을 생각해 본 단계로, 실제 실행 시도는 확인되지 않았어요", "조절을 고려한 단계와 실제 실행은 구분됩니다"),
            Case(127, "ALC-07", "시도했지만 계획한 기간보다 일찍 중단했다", "계획한 기간을 채우지 못한 조절 경험", "계획한 기간을 채우지 못한 조절 경험"),
            Case(127, "ALC-07", "계획한 기간 동안 줄이거나 쉬는 것을 이어갔다", "계획한 기간 동안 조절을 이어간 경험은", "계획한 기간 동안 조절을 이어간 경험은"),
            Case(127, "ALC-07", "판단하기 어렵다", "미확정으로 남겨 두었어요", "미확정 정보로 남겨 두었습니다"),
            Case(131, "BIP-16", "별도의 기분·에너지 저하 시기는 없었다", "별도의 기분·에너지 저하 시기에 관한 정보는 점수에 더하지 않는 시간 맥락", "별도의 기분·에너지 저하 시기에 관한 정보는 점수에 합산하지 않는 시간 맥락"),
            Case(131, "BIP-16", "그런 시기가 있었다", "별도의 기분·에너지 저하 시기는 점수에 더하지 않는 시간 맥락", "별도의 기분·에너지 저하 시기는 점수에 합산하지 않는 시간 맥락"),
            Case(131, "BIP-16", "잘 모르겠다", "저하 시기 여부는 미확정", "저하 시기 여부는 미확정"),
            Case(131, "BIP-17", "여러 변화가 같은 시기에 함께 나타났다", "한 시기에 함께 나타났다는 시간 관계", "한 시기에 함께 나타났다는 시간 관계"),
            Case(131, "BIP-17", "각 변화가 서로 다른 시기에 나타났다", "서로 다른 시기로 나뉘었다는 시간 관계", "서로 다른 시기로 나뉘었다는 시간 관계"),
            Case(131, "BIP-17", "기억하기 어렵다", "변화 시기의 관계는 미확정", "변화 시기의 관계는 미확정")
        )
        cases.forEach { case ->
            val assessment = DraftAssessmentBank.byRoute(case.route)!!
            val question = assessment.questions.single { it.id == case.questionId }
            val options = DraftAssessmentEngine.optionsFor(assessment, question)
            val selected = options.indexOfFirst { it.text == case.answer }
            assertTrue("${case.questionId} option exists: ${case.answer}", selected >= 0)
            val answers = MutableList(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            answers[assessment.questions.indexOf(question)] =
                DraftAssessmentEngine.encodeSelection(assessment, question, setOf(selected))
            val result = DraftAssessmentEngine.analyze(assessment, answers)
            assertTrue("${case.questionId} general: ${case.answer}", result.generalText.contains(case.general))
            assertTrue("${case.questionId} professional: ${case.answer}", result.professionalText.contains(case.professional))
            if (case.answer.length >= 16) {
                assertFalse("${case.questionId} must not repeat selected choice", result.generalText.contains(case.answer))
                assertFalse("${case.questionId} professional must not repeat selected choice", result.professionalText.contains(case.answer))
            }
        }
    }

    @Test fun autismOverviewSeparatesNeutralTraitsFromFunctionalImpact() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.AUTISM_TEST)!!
        listOf("AUT-01", "AUT-06", "AUT-10", "AUT-11", "AUT-15", "AUT-16").forEach { id ->
            val rule = DraftAssessmentEngine.ruleFor(test, test.questions.single { it.id == id })
            assertEquals("$id is a neutral trait or developmental-context indicator", DraftSignalMeaning.PATTERN_ENDORSEMENT, rule.meaning)
            assertEquals("$id uses agreement", EvidenceMetric.AGREEMENT, rule.metric)
        }
        listOf("AUT-17", "AUT-22", "AUT-23").forEach { id ->
            val rule = DraftAssessmentEngine.ruleFor(test, test.questions.single { it.id == id })
            assertEquals("$id is functional impact", DraftSignalMeaning.SYMPTOM_EXPERIENCE, rule.meaning)
            assertEquals("$id uses impact", EvidenceMetric.IMPACT, rule.metric)
        }
        val answers = test.questions.map { question -> DraftAssessmentEngine.optionsFor(test, question).lastIndex }.toMutableList()
        listOf("AUT-15", "AUT-16").forEach { id ->
            val index = test.questions.indexOfFirst { it.id == id }
            val options = DraftAssessmentEngine.optionsFor(test, test.questions[index])
            answers[index] = options.indexOfFirst { it.score == 4 }
            assertTrue("$id must have a scored high-agreement option", answers[index] >= 0)
        }
        val result = DraftAssessmentEngine.analyze(test, answers)
        listOf("그 자체로 장애를 뜻하지 않는 특성", "실제 생활 영향은 구분", "발달 시기").forEach { phrase ->
            assertTrue("General report should distinguish trait from impact: $phrase", result.generalText.contains(phrase))
            assertTrue("Professional report should distinguish trait from impact: $phrase", result.professionalText.contains(phrase))
        }
        assertTrue(result.generalText.contains("발달 초기부터 이어짐과 여러 생활 장면에서의 반복에 관한 동의는 높게"))
        assertTrue(result.professionalText.contains("발달 초기부터 이어짐과 여러 생활 장면에서의 반복에 관한 동의 수준은 높게"))

        val lowAnswers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        listOf("AUT-15", "AUT-16").forEach { id ->
            val index = test.questions.indexOfFirst { it.id == id }
            lowAnswers[index] = 0
        }
        val lowResult = DraftAssessmentEngine.analyze(test, lowAnswers)
        assertTrue(lowResult.generalText.contains("발달 초기부터 이어짐과 여러 생활 장면에서의 반복에 관한 동의는 낮게"))
        assertTrue(lowResult.professionalText.contains("발달 초기부터 이어짐과 여러 생활 장면에서의 반복에 관한 동의 수준은 낮게"))

        val partialAnswers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        val childhoodIndex = test.questions.indexOfFirst { it.id == "AUT-15" }
        val childhoodOptions = DraftAssessmentEngine.optionsFor(test, test.questions[childhoodIndex])
        partialAnswers[childhoodIndex] = childhoodOptions.indexOfFirst { it.score == 4 }
        assertTrue(partialAnswers[childhoodIndex] >= 0)
        val partialResult = DraftAssessmentEngine.analyze(test, partialAnswers)
        assertTrue(partialResult.generalText.contains("발달 초기부터 이어짐에 관한 동의는 높게"))
        assertTrue(partialResult.professionalText.contains("하나의 근거만으로"))
        assertFalse(partialResult.generalText.contains("여러 생활 장면에서의 반복에 관한 동의"))
    }

    @Test fun autismTraitEndorsementAndLowFunctionalImpactAreReportedAsDistinctSignals() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.AUTISM_TEST)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val options = DraftAssessmentEngine.optionsFor(test, question)
            when {
                rule.meaning == DraftSignalMeaning.CONTEXT_ONLY ||
                    rule.meaning == DraftSignalMeaning.SAFETY_CHECK ->
                    options.indices.firstOrNull() ?: DraftAssessmentEngine.SKIPPED_ANSWER
                rule.mode == DraftAnswerMode.MULTI_SELECT ->
                    DraftAssessmentEngine.SKIPPED_ANSWER
                else -> {
                    val target = when (question.domain) {
                        "사회적 의사소통" -> 4
                        "생활 기능 영향" -> 0
                        else -> 2
                    }
                    val rawTarget = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - target else target
                    options.indices.firstOrNull { options[it].score == rawTarget }
                        ?: DraftAssessmentEngine.SKIPPED_ANSWER
                }
            }
        }
        val result = DraftAssessmentEngine.analyze(
            test, answers, selectedContext = test.contextOptions.firstOrNull()
        )

        assertTrue(result.generalText.contains("특성과 생활 영향의 간격"))
        assertTrue(result.generalText.contains("사회적 의사소통 특성에 대한 동의는 높은 편"))
        assertTrue(result.generalText.contains("현재 생활 기능에 미치는 영향은 낮은 편"))
        assertTrue(result.professionalText.contains("높은 동의 범주(5/5개 점수화 근거)"))
        assertTrue(result.professionalText.contains("낮은 영향 범주(3/3개 점수화 근거)"))
        assertTrue(result.professionalText.contains("서로 다른 구성개념과 응답 기준"))
        assertTrue(result.professionalText.contains("진단 여부나 지원 필요성을 단정하지 않습니다"))
    }

    @Test fun autismTraitImpactDivergenceRequiresRepeatedNonPolarizedEvidenceAndThresholds() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.AUTISM_TEST)!!
        fun report(traitSignals: List<Int>, impactSignals: List<Int>): DraftAssessmentResult {
            val ordinals = mutableMapOf<String, Int>()
            val answers = test.questions.map { question ->
                val targets = when (question.domain) {
                    "사회적 의사소통" -> traitSignals
                    "생활 기능 영향" -> impactSignals
                    else -> null
                } ?: return@map DraftAssessmentEngine.SKIPPED_ANSWER
                val ordinal = ordinals[question.domain] ?: 0
                ordinals[question.domain] = ordinal + 1
                val target = targets.getOrNull(ordinal) ?: return@map DraftAssessmentEngine.SKIPPED_ANSWER
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                val rawTarget = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - target else target
                DraftAssessmentEngine.optionsFor(test, question).indexOfFirst { it.score == rawTarget }
                    .takeIf { it >= 0 } ?: DraftAssessmentEngine.SKIPPED_ANSWER
            }
            return DraftAssessmentEngine.analyze(
                test, answers, selectedContext = test.contextOptions.firstOrNull()
            )
        }

        val cases = listOf(
            report(listOf(4, 4), listOf(0, 0, 0)),
            report(listOf(4, 4, 4, 4, 4), listOf(4, 4, 4)),
            report(listOf(2, 2, 2, 2, 2), listOf(0, 0, 0)),
            report(listOf(4, 4, 0, 0, 4), listOf(0, 0, 0))
        )
        cases.forEach { result ->
            assertFalse(result.generalText.contains("특성과 생활 영향의 간격"))
            assertFalse(result.professionalText.contains("특성 자기보고와 기능 영향의 분리"))
        }
    }

    @Test fun symptomNarrativeUsesTheActualMeasurementMetric() {
        val score = 4.0
        assertTrue(DraftAssessmentEngine.storyLevel(score, DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.FREQUENCY).contains("자주"))
        assertTrue(DraftAssessmentEngine.storyLevel(score, DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.DURATION).contains("기간"))
        assertTrue(DraftAssessmentEngine.storyLevel(score, DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.IMPACT).contains("일상에 미치는 영향"))
        assertTrue(DraftAssessmentEngine.storyLevel(score, DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.EXPERIENCE_INTENSITY).contains("강도"))
        assertTrue(DraftAssessmentEngine.storyLevel(score, DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.AGREEMENT).contains("동의"))
        assertFalse(DraftAssessmentEngine.storyLevel(score, DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.IMPACT).contains("자주"))
        assertFalse(DraftAssessmentEngine.storyLevel(score, DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.EXPERIENCE_INTENSITY).contains("자주"))
    }

    @Test fun obsessiveDailyTimeBurdenIsNotDescribedAsEpisodeDuration() {
        val test = DraftAssessmentBank.byRoute(120)!!
        val question = test.questions.single { it.id == "OCD-13" }
        val rule = DraftAssessmentEngine.ruleFor(test, question)
        assertEquals(EvidenceMetric.DURATION, rule.metric)
        assertTrue(rule.interpretation.contains("하루 중 반복 사고·행동이 차지한 시간 부담"))

        val answers = test.questions.map { item ->
            if (item.id == "OCD-13") {
                DraftAssessmentEngine.optionsFor(test, item).indexOfFirst { it.text == "하루 1~3시간" }
            } else {
                4
            }
        }
        val result = DraftAssessmentEngine.analyze(test, answers)
        val timeDomain = result.domains.single { domain ->
            domain.evidence.any { it.questionId == "OCD-13" }
        }
        assertEquals(3.0, timeDomain.meanScore!!, 0.0)
        assertEquals("하루 시간 부담", draftMetricDisplayLabel(timeDomain))
        assertTrue(result.generalText.contains("하루 중 반복 사고·행동이 차지하는 시간 부담"))
        assertTrue(result.professionalText.contains("하루의 시간 사용량"))
        assertTrue(result.professionalText.contains("근거가 제한적이므로"))
        assertFalse(result.generalText.contains("하루 1~3시간"))
        assertFalse(result.professionalText.contains("하루 1~3시간"))
        assertFalse(result.generalText.contains("경험은 짧게 이어졌어요"))
        assertFalse(result.generalText.contains("지속 기간 점수"))
    }

    @Test fun bipolarAnnualEpisodeCountsAndExternalObservationsUseDistinctNarrativeLabels() {
        val occurrence = DraftAssessmentEngine.storyLevel(
            3.0, DraftSignalMeaning.PATTERN_ENDORSEMENT, EvidenceMetric.OCCURRENCE_COUNT
        )
        val observation = DraftAssessmentEngine.storyLevel(
            3.0, DraftSignalMeaning.PATTERN_ENDORSEMENT, EvidenceMetric.OBSERVATION_COUNT
        )
        val monthly = DraftAssessmentEngine.storyLevel(
            3.0, DraftSignalMeaning.PATTERN_ENDORSEMENT, EvidenceMetric.FREQUENCY
        )
        assertTrue(occurrence.contains("변화 시기"))
        assertTrue(observation.contains("주변"))
        assertTrue(monthly.contains("자주"))
        assertFalse(occurrence.contains("자주"))
        assertFalse(observation.contains("발생 횟수"))
    }

    @Test fun eatingRestrictionAndAlcoholControlUseTheirOwnNarrativeScenes() {
        val eating = DraftAssessmentBank.byRoute(128)!!
        val alcohol = DraftAssessmentBank.byRoute(127)!!
        val eatingAnswers = MutableList(eating.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        val alcoholAnswers = MutableList(alcohol.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }

        listOf("ATE-13", "ATE-14", "ATE-15").forEach { id ->
            val question = eating.questions.single { it.id == id }
            val index = eating.questions.indexOf(question)
            eatingAnswers[index] = DraftAssessmentEngine.encodeSelection(eating, question, setOf(0))
        }
        listOf("ALC-07", "ALC-08", "ALC-09").forEach { id ->
            val question = alcohol.questions.single { it.id == id }
            val index = alcohol.questions.indexOf(question)
            alcoholAnswers[index] = DraftAssessmentEngine.encodeSelection(alcohol, question, setOf(0))
        }

        val eatingResult = DraftAssessmentEngine.analyze(eating, eatingAnswers)
        val alcoholResult = DraftAssessmentEngine.analyze(alcohol, alcoholAnswers)
        val eatingScene = "먹는 양이나 종류를 조절하려는 순간에는,"
        val alcoholScene = "마시는 양이나 횟수를 조절해 보려는 순간에는,"

        assertTrue(eatingResult.generalText.contains(eatingScene))
        assertTrue(eatingResult.professionalText.contains("식사 규칙이 주는 불안과 먹는 과정에서 느끼는 조절의 어려움이 초점입니다. 먹은 양만으로 판단하지 않습니다."))
        assertFalse(eatingResult.generalText.contains(alcoholScene))
        assertFalse(eatingResult.professionalText.contains("술을 줄이려는 계획이 있었는지와 실제로 계획을 이어 가기 어려웠는지는 별개의 정보입니다."))
        assertTrue(alcoholResult.generalText.contains(alcoholScene))
        assertTrue(alcoholResult.professionalText.contains("술을 줄이려는 계획이 있었는지와 실제로 계획을 이어 가기 어려웠는지는 별개의 정보입니다."))
        assertFalse(alcoholResult.generalText.contains(eatingScene))
        assertFalse(alcoholResult.professionalText.contains("식사 규칙이 주는 불안과 먹는 과정에서 느끼는 조절의 어려움이 초점입니다. 먹은 양만으로 판단하지 않습니다."))
    }

    @Test fun alcoholQuantityMetricUsesDrinkAmountLanguageInReports() {
        val test = DraftAssessmentBank.byRoute(127)!!
        val question = test.questions.single { it.id == "ALC-02" }
        val rule = DraftAssessmentEngine.ruleFor(test, question)
        assertEquals(EvidenceMetric.QUANTITY, rule.metric)
        assertTrue(rule.interpretation.contains("술을 마신 날의 음주량"))
        assertTrue(DraftAssessmentEngine.storyLevel(
            4.0, DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.QUANTITY
        ).contains("술을 마신 날의 음주량"))

        val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        answers[test.questions.indexOf(question)] = 4
        val result = DraftAssessmentEngine.analyze(test, answers)
        assertTrue(result.generalText.contains("음주량"))
        assertTrue(result.professionalText.contains("음주량"))
        assertFalse(result.generalText.contains("경험 강도"))
        assertFalse(result.professionalText.contains("경험 강도"))
    }

    @Test fun resourceNarrativeUsesAgreementOrFrequencyLanguageAccordingToItsMetric() {
        val score = 4.0
        val agreement = DraftAssessmentEngine.storyLevel(
            score, DraftSignalMeaning.PERSONAL_RESOURCE, EvidenceMetric.AGREEMENT
        )
        val frequency = DraftAssessmentEngine.storyLevel(
            score, DraftSignalMeaning.PERSONAL_RESOURCE, EvidenceMetric.FREQUENCY
        )
        val quantity = DraftAssessmentEngine.storyLevel(
            score, DraftSignalMeaning.PERSONAL_RESOURCE, EvidenceMetric.QUANTITY
        )

        assertTrue(agreement.contains("설명"))
        assertFalse(agreement.contains("꺼내 쓰는"))
        assertTrue(frequency.contains("꺼내 쓰는"))
        assertTrue(quantity.contains("자원의 활용량"))
        assertFalse(quantity.contains("술을 마신 날"))
    }

    @Test fun fallbackNarrativesStaySpecificToTheirMeasurementMetric() {
        val score = 4.0
        assertTrue(DraftAssessmentEngine.storyLevel(
            score, DraftSignalMeaning.PERSONAL_RESOURCE, EvidenceMetric.IMPACT
        ).contains("버팀목"))
        assertTrue(DraftAssessmentEngine.storyLevel(
            score, DraftSignalMeaning.PATTERN_ENDORSEMENT, EvidenceMetric.DIRECTIONAL_PREFERENCE
        ).contains("선호 방향"))
        assertTrue(DraftAssessmentEngine.storyLevel(
            score, DraftSignalMeaning.PATTERN_ENDORSEMENT, EvidenceMetric.ENDORSED_BEHAVIOR
        ).contains("반복"))
        assertTrue(DraftAssessmentEngine.storyLevel(
            score, DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.DIRECTIONAL_PREFERENCE
        ).contains("선택 방향"))
        assertTrue(DraftAssessmentEngine.storyLevel(
            score, DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.ENDORSED_BEHAVIOR
        ).contains("행동"))
    }

    @Test fun middleAverageDoesNotInventVariationAcrossDraftMeaningsAndMetrics() {
        val scoredMeanings = listOf(
            DraftSignalMeaning.PERSONAL_RESOURCE,
            DraftSignalMeaning.PATTERN_ENDORSEMENT,
            DraftSignalMeaning.SYMPTOM_EXPERIENCE
        )
        for (meaning in scoredMeanings) {
            for (metric in EvidenceMetric.values()) {
                val text = DraftAssessmentEngine.storyLevel(2.0, meaning, metric)
                assertTrue("$meaning/$metric: $text", text.contains("중간"))
                listOf("상황에 따라", "장면마다", "달라", "함께 있어", "균형을 이루").forEach {
                    assertFalse("$meaning/$metric invented variation: $text", text.contains(it))
                }
            }
        }
    }

    @Test fun lowAverageDoesNotInventVariationAcrossDraftMeaningsAndMetrics() {
        val scoredMeanings = listOf(
            DraftSignalMeaning.PERSONAL_RESOURCE,
            DraftSignalMeaning.PATTERN_ENDORSEMENT,
            DraftSignalMeaning.SYMPTOM_EXPERIENCE
        )
        val unsupportedVariation = listOf(
            "상황에 따라", "장면마다", "달라", "일부 상황에서", "일부 장면에서는"
        )
        for (meaning in scoredMeanings) {
            for (metric in EvidenceMetric.values()) {
                val text = DraftAssessmentEngine.storyLevel(1.0, meaning, metric)
                assertTrue("$meaning/$metric: $text", text.isNotBlank())
                unsupportedVariation.forEach { phrase ->
                    assertFalse("$meaning/$metric invented variation: $text", text.contains(phrase))
                }
            }
        }
    }

    @Test fun symptomBehaviorStoryLevelKeepsTheSelfReportBoundaryAcrossAllBands() {
        val expected = listOf(
            0.0 to "이 행동 경험은 거의 나타나지 않는 편이에요.",
            1.0 to "이 행동 경험은 드물게 나타나는 편이에요.",
            2.0 to "이 행동 경험은 중간 수준으로 나타나요.",
            3.0 to "이 행동 경험은 비교적 자주 나타나는 편이에요.",
            4.0 to "이 행동 경험은 여러 생활 장면에서 자주 나타나는 편이에요."
        )
        expected.forEach { (signal, sentence) ->
            assertEquals(
                sentence,
                DraftAssessmentEngine.storyLevel(
                    signal, DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.ENDORSED_BEHAVIOR
                )
            )
        }
    }

    @Test fun lowerBehaviorAverageDescribesResponseLevelRatherThanAnswerCount() {
        val text = DraftAssessmentEngine.storyLevel(
            1.0, DraftSignalMeaning.SYMPTOM_EXPERIENCE, EvidenceMetric.ENDORSED_BEHAVIOR
        )
        assertTrue(text.contains("이 행동 경험은 드물게 나타나는 편이에요."))
        assertFalse(text.contains("보고한 정도"))
        assertFalse(text.contains("응답은 적은 편"))
        for (meaning in listOf(
            DraftSignalMeaning.PERSONAL_RESOURCE,
            DraftSignalMeaning.PATTERN_ENDORSEMENT,
            DraftSignalMeaning.SYMPTOM_EXPERIENCE
        )) {
            for (metric in EvidenceMetric.values()) {
                val lower = DraftAssessmentEngine.storyLevel(1.0, meaning, metric)
                assertFalse("$meaning/$metric: $lower", lower.contains("응답은 적은 편"))
                assertFalse("$meaning/$metric: $lower", lower.contains("응답이 적은 편"))
            }
        }
    }

    @Test fun actualUniformMidpointAnswersDoNotInventSituationalDifferences() {
        var validatedDomains = 0
        for (test in DraftAssessmentBank.tests) {
            val answers = test.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                if (rule.meaning == DraftSignalMeaning.CONTEXT_ONLY ||
                    rule.meaning == DraftSignalMeaning.SAFETY_CHECK ||
                    rule.polarity == DraftScorePolarity.NONE) {
                    DraftAssessmentEngine.SKIPPED_ANSWER
                } else {
                    val index = rule.options.indexOfFirst { it.score == 2 && !it.safetyConcern }
                    if (index < 0) DraftAssessmentEngine.SKIPPED_ANSWER
                    else DraftAssessmentEngine.encodeSelection(test, question, setOf(index))
                }
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            for (domain in result.domains.filter { it.scoredCount >= 3 }) {
                assertEquals(2.0, domain.meanScore!!, 0.0)
                assertTrue(domain.evidence.mapNotNull { it.interpretedScore }.all { it == 2.0 })
                val expected = if (test.route == Theme2Routes.EMOTION_TEST &&
                    domain.meaning == DraftSignalMeaning.PERSONAL_RESOURCE &&
                    domain.metric == EvidenceMetric.AGREEMENT &&
                    domain.scoredCoverage >= 0.75
                ) {
                    when (domain.domain) {
                        "감정 알아차림" -> "마음의 변화를 알아차리는 일에 대해서는 스스로 중간 정도로 평가하고 있어요."
                        "감정에 이름 붙이기" -> "복잡한 감정 사이에서 알맞은 단어를 찾는 일은 스스로 평가하기에 중간 수준이에요."
                        "타인에게 표현하기" -> "내 마음을 상대에게 전달하는 기술에 대한 자기평가는 중간 정도예요."
                        "표현 조절" -> "감정을 솔직하면서도 상황에 맞게 표현하는 기술에 대해서는 스스로 중간 수준으로 평가하고 있어요."
                        else -> error("Unknown emotion facet: ${domain.domain}")
                    }
                } else if (test.route in setOf(122, 123, Theme2Routes.EMPATHY_TEST) &&
                    domain.metric == EvidenceMetric.AGREEMENT &&
                    domain.scoredCoverage >= 0.75 &&
                    domain.meaning in setOf(DraftSignalMeaning.PERSONAL_RESOURCE, DraftSignalMeaning.PATTERN_ENDORSEMENT)
                ) {
                    when (domain.domain) {
                        "관계 불안" -> "관계가 멀어질까 걱정하고 상대의 마음을 확인하려는 모습은 어느 한쪽으로 선명하게 기울지 않아요."
                        "친밀감 회피" -> "가까운 관계에서도 혼자 정리할 시간과 정서적인 거리를 얼마나 원하는지는 한쪽으로 단정하기 어려워요."
                        "자기 수용과 기본 가치감" -> "잘하는 점만이 아니라 부족한 점까지 받아들이는 태도가 상황에 따라 달라진다고 느끼는 편이에요."
                        "자기 신뢰와 유능감 인식" -> "자신의 판단을 존중하고 해결 방법을 찾아갈 수 있다는 믿음은 상황에 따라 달라지는 쪽에 가까워요."
                        "실수 후 자기 대우" -> "실수한 행동을 돌아보되 자신의 가치까지 낮추지 않는 태도를 항상 같다고 느끼지는 않아요."
                        "비교와 외부 평가의 영향" -> "다른 사람의 반응과 별개로 자신의 기준과 속도를 인정하는 태도는 맥락에 따라 다르게 느껴지는 쪽이에요."
                        "관점 수용" -> "서로 다른 사람의 입장에서 상황을 바라보는 일이 얼마나 편안한지는 맥락에 따라 다르다고 느껴요."
                        "정서적 공감" -> "상대의 감정을 헤아리고 필요한 반응을 고르는 일에는 상황에 따른 차이가 있다고 느껴요."
                        "공감 행동과 경계" -> "도움이 필요한 순간에 상대의 선택과 자신의 한계를 함께 존중하는 일은 맥락에 따라 다르게 느껴져요."
                        "공감 후 정서 회복" -> "공감 뒤 자신의 감정을 알아차리고 회복 시간을 마련하는 일이 얼마나 익숙한지는 상황에 따라 다르게 느껴져요."
                        else -> DraftAssessmentEngine.storyLevel(2.0, domain.meaning, domain.metric)
                    }
                } else DraftAssessmentEngine.storyLevel(2.0, domain.meaning, domain.metric)
                assertTrue(test.title + ": " + expected, result.generalText.contains(expected))
                assertFalse("${test.title}: professional report must not repeat the general story", result.professionalText.contains(expected))
                assertTrue("${test.title}: professional report must provide a metric/evidence summary", result.professionalText.contains("측정 요약:"))
                assertFalse("${test.title}: professional metric summary must follow a complete scene sentence",
                    result.professionalText.contains(", 측정 요약:"))
                assertTrue("${test.title}: professional report must retain the scored evidence count", result.professionalText.contains("${domain.scoredCount}/${domain.total}개"))
                validatedDomains++
            }
        }
        assertTrue("Expected real repeated midpoint evidence", validatedDomains > 0)
    }

    @Test fun professionalMetricSummaryUsesMultipleStableSentenceStructures() {
        val firstSentences = DraftAssessmentBank.publicRoutes.flatMap { route ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val answers = assessment.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                val options = DraftAssessmentEngine.optionsFor(assessment, question)
                options.indices.firstOrNull { options[it].score != null }
                    ?: DraftAssessmentEngine.SKIPPED_ANSWER
            }
            val report = DraftAssessmentEngine.analyze(assessment, answers).professionalText
            report.lineSequence()
                .filter { it.startsWith("측정 요약: ") }
                .map { it.removePrefix("측정 요약: ").substringBefore(".") }
                .toList()
        }
        val sentenceShapes = firstSentences.map { sentence ->
            when {
                sentence.startsWith("점수화된 ") -> "evidence-first"
                sentence.startsWith("확인 가능한 ") -> "coverage-first"
                Regex("^\\d+/\\d+개 항목의").containsMatchIn(sentence) -> "item-first"
                else -> "metric-first"
            }
        }.toSet()
        assertEquals("All four professional metric-summary structures should be represented: $firstSentences",
            setOf("evidence-first", "coverage-first", "item-first", "metric-first"), sentenceShapes)
    }

    @Test fun lowEvidenceDoesNotProduceDefinitiveGeneralOrProfessionalStory() {
        val test = DraftAssessmentBank.byRoute(119)!!
        for (count in 1..2) {
            val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            repeat(count) { answers[it] = 4 }
            val result = DraftAssessmentEngine.analyze(test, answers)
            val domain = result.domains.first { it.scoredCount == count }
            assertTrue(result.generalText.contains("확인 가능한 응답의 중앙 범주는"))
            assertTrue(result.professionalText.contains("${count}/${domain.total}개"))
            assertTrue(result.professionalText.contains("중앙 응답 범주"))
            assertTrue(result.professionalText.contains("근거가 적어 영역 전체를 대표하지 않으며"))
            assertFalse(result.professionalText.contains("해당 문항에서 관찰된 범위만 설명"))
            assertFalse(result.generalText.contains("하루의 흐름에 자주 끼어들 만큼"))
            assertFalse(result.professionalText.contains("하루의 흐름에 자주 끼어들 만큼"))
            assertFalse(result.generalText.contains("반복적으로 경험하는 일이 많았어요"))
            assertFalse(result.professionalText.contains("반복적으로 경험하는 일이 많았어요"))
            assertEquals(count, domain.scoredCount)
        }
    }

    @Test fun limitedEvidenceNarrativesUseTheActiveDomainMeasurementMetric() {
        val candidates = mutableListOf<Triple<DraftTest, List<DraftQuestion>, DraftQuestionRule>>()
        DraftAssessmentBank.tests.forEach { test ->
            val groups = test.questions.groupBy { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                Triple(question.domain, rule.meaning, rule.metric)
            }
            groups.values.forEach { questions ->
                val rule = DraftAssessmentEngine.ruleFor(test, questions.first())
                val eligible = questions.filter { question ->
                    val itemRule = DraftAssessmentEngine.ruleFor(test, question)
                    itemRule.mode == DraftAnswerMode.SINGLE_CHOICE &&
                        itemRule.polarity != DraftScorePolarity.NONE &&
                        itemRule.meaning != DraftSignalMeaning.CONTEXT_ONLY &&
                        itemRule.meaning != DraftSignalMeaning.SAFETY_CHECK &&
                        itemRule.options.any { it.score != null && !it.safetyConcern }
                }
                if (eligible.isNotEmpty()) candidates += Triple(test, eligible, rule)
            }
        }

        val representatives = candidates.distinctBy { (_, _, rule) -> rule.meaning to rule.metric }
        assertTrue("Expected active measurement meaning/metric combinations", representatives.isNotEmpty())

        val metricLabels = mapOf(
            EvidenceMetric.FREQUENCY to "경험 빈도",
            EvidenceMetric.OCCURRENCE_COUNT to "발생 횟수",
            EvidenceMetric.OBSERVATION_COUNT to "주변 관찰 횟수",
            EvidenceMetric.AGREEMENT to "동의 정도",
            EvidenceMetric.IMPACT to "불편·생활 영향",
            EvidenceMetric.DURATION to "지속 기간",
            EvidenceMetric.EXPERIENCE_INTENSITY to "경험 강도",
            EvidenceMetric.QUANTITY to "음주량",
            EvidenceMetric.DIRECTIONAL_PREFERENCE to "선호 방향",
            EvidenceMetric.ENDORSED_BEHAVIOR to "행동 경험 정도"
        )

        fun professionalMetricLabel(rule: DraftQuestionRule): String = when {
            rule.meaning == DraftSignalMeaning.PERSONAL_RESOURCE && rule.metric == EvidenceMetric.FREQUENCY -> "자원 활용 빈도"
            rule.meaning == DraftSignalMeaning.PERSONAL_RESOURCE && rule.metric == EvidenceMetric.AGREEMENT -> "자원 설명 동의"
            rule.meaning == DraftSignalMeaning.PATTERN_ENDORSEMENT && rule.metric == EvidenceMetric.FREQUENCY -> "패턴 빈도"
            rule.meaning == DraftSignalMeaning.PATTERN_ENDORSEMENT && rule.metric == EvidenceMetric.AGREEMENT -> "특성·패턴 동의"
            else -> metricLabels.getValue(rule.metric)
        }

        representatives.forEach { (test, questions, rule) ->
            val metricLabel = metricLabels.getValue(rule.metric)
            val professionalMetric = professionalMetricLabel(rule)
            for (count in 1..minOf(2, questions.size)) {
                val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
                questions.take(count).forEach { question ->
                    val itemRule = DraftAssessmentEngine.ruleFor(test, question)
                    val selectedIndex = itemRule.options.indexOfLast { it.score != null && !it.safetyConcern }
                    assertTrue("${question.id}: expected a scored option", selectedIndex >= 0)
                    answers[test.questions.indexOf(question)] =
                        DraftAssessmentEngine.encodeSelection(test, question, setOf(selectedIndex))
                }
                val result = DraftAssessmentEngine.analyze(test, answers)
                val domain = result.domains.single {
                    it.domain == questions.first().domain && it.meaning == rule.meaning && it.metric == rule.metric
                }
                assertEquals("${test.route}/${rule.meaning}/${rule.metric}", count, domain.scoredCount)
                if (questions.any { it.id == "OCD-13" }) {
                    assertTrue(result.generalText.contains("하루 중 반복 사고·행동이 차지하는 시간 부담"))
                    assertTrue(result.professionalText.contains("하루의 시간 사용량"))
                } else if (result.professionalText.contains("중앙 응답 범주")) {
                    assertTrue(
                        "${test.route}/${rule.meaning}/${rule.metric}: ${result.generalText}",
                        result.generalText.contains("확인 가능한 응답의 중앙 범주는")
                    )
                    assertTrue(result.professionalText.contains("$count/${domain.total}개"))
                    assertTrue(result.professionalText.contains(professionalMetric))
                    assertTrue(result.professionalText.contains("중앙 응답 범주"))
                } else {
                    assertTrue(
                        "${test.route}/${rule.meaning}/${rule.metric}: ${result.generalText}",
                        result.generalText.contains("이 장면의 ${metricLabel} 값은")
                    )
                    assertTrue(result.professionalText.contains("$count/${domain.total}개"))
                    assertTrue(result.professionalText.contains(professionalMetric))
                    assertTrue(result.professionalText.contains("값은"))
                    assertFalse(result.generalText.contains("현재 확보된 ${count}개 항목"))
                    assertFalse(result.generalText.contains("근거가 제한적이므로 이 영역 전체의 반복 특성으로 일반화하지 않는 편이 정확해요."))
                }
            }
        }
    }
    @Test fun professionalDraftNarrativesCompleteTheSceneBeforeTheMetricSummary() {
        val cases = listOf(
            Triple(
                119,
                "걱정이 한 가지 문제에서 다른 문제로 번지는 것과, 이미 지나간 생각에서 벗어나기 어려운 경험을 함께 다룹니다.",
                "경험 빈도"
            ),
            Triple(
                120,
                "깨끗한 상태를 좋아하는 것과 청결에 관한 걱정이 활동을 방해하는 것은 다릅니다. 여기서는 후자의 불편감과 생활 영향을 다룹니다.",
                "생활 영향"
            )
        )
        cases.forEach { (route, expectedScene, expectedMetric) ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val answers = assessment.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                val options = DraftAssessmentEngine.optionsFor(assessment, question)
                options.indices.firstOrNull { options[it].score != null }
                    ?: DraftAssessmentEngine.SKIPPED_ANSWER
            }
            val result = DraftAssessmentEngine.analyze(
                assessment, answers, selectedContext = assessment.contextOptions.firstOrNull()
            )
            assertTrue("${assessment.title}: complete professional scene",
                result.professionalText.contains("$expectedScene\n측정 요약:"))
            assertTrue("${assessment.title}: metric-specific measured sentence",
                result.professionalText.contains(expectedMetric))
            assertFalse("${assessment.title}: no clause fragment before summary",
                result.professionalText.contains(", 측정 요약:"))
            if (route == 119) {
                assertFalse(result.professionalText.contains("경험이 나타난 빈도이므로"))
                assertTrue(result.professionalText.contains("강도나 지속 기간과는 다른 지표입니다."))
            }
        }

        val emotionAssessment = DraftAssessmentBank.byRoute(133)!!
        val emotionAnswers = emotionAssessment.questions.map { question ->
            val options = DraftAssessmentEngine.optionsFor(emotionAssessment, question)
            options.indices.firstOrNull { options[it].score != null }
                ?: DraftAssessmentEngine.SKIPPED_ANSWER
        }
        val emotionResult = DraftAssessmentEngine.analyze(emotionAssessment, emotionAnswers)
        assertTrue(emotionResult.professionalText.contains("자원 설명 동의"))
        assertTrue(emotionResult.professionalText.contains("평균"))
        assertTrue(Regex("\\d+\\.\\d+").containsMatchIn(emotionResult.professionalText))
        assertFalse(emotionResult.professionalText.contains("평균 4.00로 산출됐습니다."))
    }

    @Test fun reportDomainSectionsFollowAssessmentAuthoredQuestionOrder() {
        fun analyzeWithScoreableAnswers(route: Int): DraftAssessmentResult {
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val answers = MutableList(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            assessment.questions.forEachIndexed { index, question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                if (rule.meaning == DraftSignalMeaning.SAFETY_CHECK) return@forEachIndexed
                val options = DraftAssessmentEngine.optionsFor(assessment, question)
                val selected = if (rule.meaning == DraftSignalMeaning.CONTEXT_ONLY) {
                    0
                } else {
                    options.indexOfFirst { it.score != null }.also {
                        assertTrue("${assessment.title} / ${question.id} needs a scoreable option", it >= 0)
                    }
                }
                answers[index] = DraftAssessmentEngine.encodeSelection(assessment, question, setOf(selected))
            }
            return DraftAssessmentEngine.analyze(assessment, answers)
        }

        DraftAssessmentBank.publicRoutes.forEach { route ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val expectedOrder = assessment.questions
                .filter { DraftAssessmentEngine.ruleFor(assessment, it).meaning != DraftSignalMeaning.SAFETY_CHECK }
                .map { it.domain }
                .distinct()
            val actualOrder = analyzeWithScoreableAnswers(route).domains
                .filter { it.meaning != DraftSignalMeaning.SAFETY_CHECK }
                .map { it.domain }
                .distinct()
            assertEquals("${assessment.title} report section order", expectedOrder, actualOrder)
        }

    }

    private fun assertDraftReportQuality(route: Int) {
        val test = DraftAssessmentBank.byRoute(route)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            if (rule.mode == DraftAnswerMode.MULTI_SELECT)
                DraftAssessmentEngine.encodeSelection(test, question, setOf(0, 1))
            else 0
        }
        val result = DraftAssessmentEngine.analyze(test, answers, test.contextOptions.firstOrNull())
        assertEquals(test.route, result.route)
        assertEquals(test.questions.size, result.answered)
        assertEquals(1.0, result.coverage, 0.0)
        assertTrue(result.generalText.isNotBlank())
        assertTrue(result.professionalText.isNotBlank())
        assertTrue("${test.title}: general report must retain the assessment title",
            result.generalText.contains(test.title))
        assertNotEquals("${test.title}: general and professional reports must remain distinct. GENERAL=${result.generalText} PROFESSIONAL=${result.professionalText}",
            result.generalText, result.professionalText)
        assertFalse("${test.title}: general report contains an unresolved template", result.generalText.contains("${'$'}{"))
        assertFalse("${test.title}: professional report contains an unresolved template", result.professionalText.contains("${'$'}{"))
        result.domains.flatMap { it.evidence }.flatMap { it.selectedTexts }.filter { it.length >= 16 }.forEach { selected ->
            assertFalse("${test.title}: general report must not copy a selected answer", result.generalText.contains(selected))
            assertFalse("${test.title}: professional report must not copy a selected answer", result.professionalText.contains(selected))
        }
        test.contextOptions.firstOrNull()?.let { selectedContext ->
            val contextNote = "생활 맥락은 점수와 종합지수에 더하지 않고, 상황을 이해하는 별도 정보로 활용합니다."
            assertFalse("${test.title}: general report must not echo the selected context", result.generalText.contains(selectedContext))
            assertFalse("${test.title}: professional report must not echo the selected context", result.professionalText.contains(selectedContext))
            assertTrue(result.generalText.contains(contextNote))
            assertTrue(result.professionalText.contains(contextNote))
        }
        assertTrue(result.professionalText.contains(test.title))
        assertTrue(result.professionalText.contains("에서는"))
        assertFalse("${test.title}: professional report must not leave a scene opener unfinished",
            result.professionalText.contains(",\n\n"))
        assertFalse("${test.title}: general report must not expose internal signal jargon",
            result.generalText.contains("응답 신호"))
        assertFalse("${test.title}: professional report must not expose internal signal jargon",
            result.professionalText.contains("응답 신호"))
        assertFalse("${test.title}: reports must not describe the item-analysis process",
            result.generalText.contains("세부 주제에 따라 차이가 크게 나타나요") ||
                result.generalText.contains("여러 문항에서 비슷한 수준으로 모여 있어요"))
        assertFalse(result.professionalText.contains("질문 태그:"))
        assertFalse(result.professionalText.contains("선택 응답:"))
        assertFalse(result.professionalText.contains("응답 근거"))
        result.domains.flatMap { it.evidence }.forEach { evidence ->
            assertTrue(evidence.choiceTags.isNotEmpty())
            assertEquals(evidence.selectedTexts.size, evidence.choiceTags.size)
            assertEquals(evidence.domain, evidence.questionTags.facetLabel)
            assertTrue(evidence.choiceTags.all { it.interpretationNote.isNotBlank() })
        }
        assertTrue("${test.title} should retain its concise assessment-specific notice", result.disclaimer.isNotBlank())
        assertTrue(result.domains.isNotEmpty())
    }

    @Test fun moodReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(118)
    @Test fun anxietyReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(119)
    @Test fun ocdReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(120)
    @Test fun socialAnxietyReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(121)
    @Test fun attachmentReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(122)
    @Test fun selfEsteemReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(123)
    @Test fun stressReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(124)
    @Test fun burnoutReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(125)
    @Test fun sleepReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(126)
    @Test fun alcoholReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(127)
    @Test fun eatingReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(128)
    @Test fun panicReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(129)
    @Test fun traumaReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(130)
    @Test fun bipolarReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(131)
    @Test fun borderlineTraitReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(Theme2Routes.BPD_TEST)
    @Test fun emotionExpressionReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(Theme2Routes.EMOTION_TEST)
    @Test fun empathyReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(Theme2Routes.EMPATHY_TEST)
    @Test fun autismTraitReportQualityAndGeneralProfessionalDistinctness() = assertDraftReportQuality(Theme2Routes.AUTISM_TEST)

    @Test fun skippedAnswersAreNotScoredAndSafetyFlagsStayOutsideDomainScores() {
        val selfEsteem = DraftAssessmentBank.byRoute(123)!!
        val answers = selfEsteem.questions.map { question ->
            if (question.id == "SE-04") 4 else 0
        }.toMutableList()
        answers[0] = DraftAssessmentEngine.SKIPPED_ANSWER
        val result = DraftAssessmentEngine.analyze(selfEsteem, answers)
        assertEquals(selfEsteem.questions.size - 1, result.answered)
        val reverseEvidence = result.domains.flatMap { it.evidence }.first { it.questionId == "SE-04" }
        assertEquals(0.0, reverseEvidence.interpretedScore!!, 0.0)

        val eating = DraftAssessmentBank.byRoute(128)!!
        val safetyAnswers = eating.questions.map { if (it.id == "ATE-16") 1 else 0 }
        val safetyResult = DraftAssessmentEngine.analyze(eating, safetyAnswers)
        assertEquals(listOf("ATE-16"), safetyResult.safetyFlags.map { it.questionId })
        val safetyDomain = safetyResult.domains.first { it.evidence.any { item -> item.questionId == "ATE-16" } }
        assertNull(safetyDomain.meanScore)
    }

    @Test fun professionalReportOmitsUnscoredSafetyAndUncertainDomainHeadings() {
        val depression = DraftAssessmentBank.byRoute(118)!!
        val safetyAnswers = MutableList(depression.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        val safetyQuestion = depression.questions.single { it.id == "MOOD-13" }
        safetyAnswers[depression.questions.indexOf(safetyQuestion)] = 1

        val safetyResult = DraftAssessmentEngine.analyze(depression, safetyAnswers)
        assertTrue(safetyResult.professionalText.contains("점수화할 근거가 충분하지 않아"))
        assertFalse(safetyResult.professionalText.contains("안전 확인에서는"))
        assertEquals(1, "건강과 안전을 위한 안내".toRegex().findAll(safetyResult.professionalText).count())

        val alcohol = DraftAssessmentBank.byRoute(127)!!
        val uncertainQuestion = alcohol.questions.first { it.id == "ALC-02" }
        val uncertainAnswers = MutableList(alcohol.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        uncertainAnswers[alcohol.questions.indexOf(uncertainQuestion)] = 5

        val uncertainResult = DraftAssessmentEngine.analyze(alcohol, uncertainAnswers)
        assertTrue(uncertainResult.professionalText.contains("점수화할 근거가 충분하지 않아"))
        assertFalse(uncertainResult.professionalText.contains("${uncertainQuestion.domain}에서는"))
    }

    @Test fun fullyUnscoredDomainDisclosesUncertainResponsesWithoutInventingDomainNarrative() {
        val alcohol = DraftAssessmentBank.byRoute(127)!!
        val uncertainQuestion = alcohol.questions.first { it.id == "ALC-02" }
        val answers = MutableList(alcohol.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        answers[alcohol.questions.indexOf(uncertainQuestion)] = 5

        val result = DraftAssessmentEngine.analyze(alcohol, answers)

        assertEquals(1, result.answered)
        assertEquals(0, result.domains.single().scoredCount)
        assertNull(result.domains.single().meanScore)
        assertTrue(result.generalText.contains("점수화되지 않은 1개 항목은 영역 점수에서 제외했어요."))
        assertTrue(result.professionalText.contains("점수화되지 않은 1개 항목은 영역 점수에서 제외했습니다."))
        assertFalse(result.generalText.contains("${uncertainQuestion.domain}에서는"))
        assertFalse(result.professionalText.contains("${uncertainQuestion.domain}에서는"))
    }

    @Test fun fullyUnscoredRememberDifficultyIsDisclosedWithoutDomainInference() {
        val test = DraftAssessmentBank.byRoute(131)!!
        val question = test.questions.single { it.id == "BIP-14" }
        val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        answers[test.questions.indexOf(question)] = 5 // "기억하기 어렵다"

        val result = DraftAssessmentEngine.analyze(test, answers)

        assertEquals(1, result.answered)
        assertEquals(0, result.domains.single().scoredCount)
        assertNull(result.domains.single().meanScore)
        assertTrue(result.generalText.contains("점수화되지 않은 1개 항목은 영역 점수에서 제외했어요."))
        assertTrue(result.professionalText.contains("점수화되지 않은 1개 항목은 영역 점수에서 제외했습니다."))
        assertFalse(result.generalText.contains("${question.domain}에서는"))
        assertFalse(result.professionalText.contains("${question.domain}에서는"))
    }

    @Test fun uncertainResponsesRemainAnsweredButDoNotCreateScores() {
        val alcohol = DraftAssessmentBank.byRoute(127)!!
        val answers = MutableList(alcohol.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        val quantityIndex = alcohol.questions.indexOfFirst { it.id == "ALC-02" }
        answers[quantityIndex] = 5 // "잘 모르겠다 / 판단하기 어렵다"
        val result = DraftAssessmentEngine.analyze(alcohol, answers)
        assertEquals(1, result.answered)
        assertEquals(1.0 / alcohol.questions.size, result.coverage, 0.0001)
        val quantity = result.domains.single()
        assertEquals(0, quantity.scoredCount)
        assertNull(quantity.meanScore)
        assertTrue(result.professionalText.contains("점수화할 근거가 충분하지 않아"))
    }

    @Test fun bipolarNoEpisodeAndUncertainDurationDiscloseExcludedResponse() {
        val test = DraftAssessmentBank.byRoute(131)!!
        val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        answers[test.questions.indexOfFirst { it.id == "BIP-13" }] = 0 // "해당 시기가 없었다"
        answers[test.questions.indexOfFirst { it.id == "BIP-24" }] = 5 // "잘 모르겠다 / 판단하기 어렵다"

        val result = DraftAssessmentEngine.analyze(test, answers)
        val duration = result.domains.single()

        assertEquals(2, result.answered)
        assertEquals(1, duration.scoredCount)
        assertEquals(0.0, duration.meanScore!!, 0.0001)
        assertTrue(result.generalText.contains("근거가 부족한 항목을 경험이 없었던 것으로 간주하지 말고"))
        assertTrue(result.professionalText.contains("미확정 정보는 부재의 근거가 아니며"))
        assertFalse(result.generalText.contains("해당 시기가 없었다고 답했지만"))
        assertFalse(result.professionalText.contains("해당 시기가 없었다는 응답이 확인됐지만"))
        assertTrue(result.generalText.contains("점수화되지 않은 1개 항목은 점수에서 제외했어요."))
        assertTrue(result.professionalText.contains("점수화되지 않은 1개 항목은 점수 산출에서 제외했습니다."))
    }

    @Test fun limitedBipolarTimeEvidenceNeverDescribesEpisodesAsStablePreferences() {
        val assessment = DraftAssessmentBank.byRoute(131)!!
        val question = assessment.questions.single { it.id == "BIP-18" }
        val answers = MutableList(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        val option = DraftAssessmentEngine.optionsFor(assessment, question).indexOfFirst { it.score == 4 }
        assertTrue(option >= 0)
        answers[assessment.questions.indexOf(question)] = option
        val result = DraftAssessmentEngine.analyze(assessment, answers)
        assertTrue(result.generalText.contains("이 변화의 단서만으로 다른 변화가 같은 시기에 함께 있었는지나 전체 변화 양상을 알 수는 없어요."))
        assertTrue(result.professionalText.contains("이 세부 변화 신호만으로 다른 변화가 같은 시기에 나타났는지나 전체 변화 양상을 확정하지 않습니다."))
        assertFalse(result.generalText.contains("늘 같은 선호"))
        assertFalse(result.professionalText.contains("안정된 선호"))
    }

    @Test fun generalAndProfessionalReportsDiscloseExcludedUncertainResponses() {
        val test = DraftAssessmentBank.byRoute(131)!!
        val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        answers[test.questions.indexOfFirst { it.id == "BIP-13" }] = 3
        answers[test.questions.indexOfFirst { it.id == "BIP-24" }] = 5

        val result = DraftAssessmentEngine.analyze(test, answers)
        val domain = result.domains.single()
        val expectedGeneralBoundary = when (domain.meaning) {
            DraftSignalMeaning.SYMPTOM_EXPERIENCE -> "이 장면의 경험만으로 영역 전체의 반복 양상이라고 볼 수는 없어요."
            DraftSignalMeaning.PERSONAL_RESOURCE -> "이 장면에서 확인되는 자원 신호이며"
            DraftSignalMeaning.PATTERN_ENDORSEMENT -> "이 변화의 단서만으로 다른 변화가 같은 시기에 함께 있었는지나 전체 변화 양상을 알 수는 없어요."
            else -> "근거가 아직 적어 이 영역 전체의 특징으로 일반화하지 않는 편이 정확해요."
        }

        assertTrue(result.generalText.contains("점수화되지 않은 1개 항목은 점수에서 제외했어요."))
        assertTrue(result.generalText.contains(expectedGeneralBoundary))
        assertFalse(result.generalText.contains("점수화된 근거가 뒷받침하는 범위 안에서 이해해 주세요."))
        assertTrue(result.professionalText.contains(
            "점수화되지 않은 1개 항목은 점수 산출에서 제외했습니다."
        ))
    }


    @Test fun responsePatternAnalysisUsesComparableEvidenceAndReportsWithinFacetVariation() {
        val candidate = DraftAssessmentBank.tests.asSequence().mapNotNull { test ->
            val eligible = test.questions.filter { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                rule.mode == DraftAnswerMode.SINGLE_CHOICE && rule.options.size >= 5 &&
                    rule.polarity != DraftScorePolarity.NONE
            }
            val group = eligible.groupBy { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                val facetId = AssessmentEvidenceTagger.forDraft(test, question).facetId
                listOf(question.domain, rule.meaning.name, rule.metric.name, facetId)
            }.values.firstOrNull { it.size >= 3 }
            group?.let { test to it }
        }.first()
        val (test, questions) = candidate
        val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        val selected = questions.take(3)
        selected.forEachIndexed { index, question ->
            val questionIndex = test.questions.indexOf(question)
            answers[questionIndex] = if (index == 1) 4 else 0
        }

        val result = DraftAssessmentEngine.analyze(test, answers)
        val finding = result.patternFindings.firstOrNull {
            it.facetId == AssessmentEvidenceTagger.forDraft(test, selected.first()).facetId &&
                it.state == DraftPatternState.VARIABLE
        }

        assertNotNull(finding)
        val confirmedFinding = requireNotNull(finding)
        assertEquals(3, confirmedFinding.evidenceCount)
        assertTrue((confirmedFinding.scoreRange ?: 0.0) >= 2.0)
        assertEquals(3, confirmedFinding.opposingQuestionIds.size)
        // The report-level facet aggregates every scored item sharing this tagged facet,
        // while the domain-level finding above is intentionally scoped to the selected domain.
        val reportFacet = AssessmentEvidenceProfileBuilder.fromDraft(test, result).facets.single {
            it.facetId == confirmedFinding.facetId &&
                it.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE.name &&
                it.metric == EvidenceMetric.FREQUENCY
        }
        assertTrue(reportFacet.scoredResponses >= 3)
        assertTrue(result.professionalText.contains(
            "동일한 5단계 경험 빈도 범주에서 ${reportFacet.scoredResponses}개 지표는 0~4 범위"
        ))
        assertTrue(result.professionalText.contains(confirmedFinding.facetLabel))
        // 0, 4, 0 is a majority with one opposing response, not two concentrated groups.
        assertTrue(result.generalText.contains("다만 1개 세부 주제에서는"))
        assertTrue(result.professionalText.contains("낮은 범주와 높은 범주가 함께 나타나, 중앙 범주 하나로 세부 양상을 대표하기 어렵습니다."))
        assertFalse(result.professionalText.contains("평균만으로 세부 양상의 차이를 대표하기 어렵습니다"))
        assertTrue(result.generalText.contains(confirmedFinding.facetLabel))
    }


    @Test fun professionalDomainRangeIsReportedOnlyOnce() {
        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT)
                    DraftAssessmentEngine.encodeSelection(test, question, setOf(0))
                else rule.options.indices.lastOrNull { rule.options[it].score != null }
                    ?: DraftAssessmentEngine.SKIPPED_ANSWER
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            val evidenceProfile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
            val expectedDistributions = evidenceProfile.facets.count { facet ->
                facet.scoredResponses >= 3 &&
                    facet.meaning !in setOf(
                        DraftSignalMeaning.PERSONAL_RESOURCE.name,
                        DraftSignalMeaning.CONTEXT_ONLY.name,
                        DraftSignalMeaning.SAFETY_CHECK.name
                    ) &&
                    !(
                        test.route in setOf(120, 121, 130) &&
                            facet.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE.name &&
                            facet.metric == EvidenceMetric.IMPACT
                    ) &&
                    !(test.route == Theme2Routes.BPD_TEST &&
                        facet.meaning == DraftSignalMeaning.PATTERN_ENDORSEMENT.name &&
                        facet.metric == EvidenceMetric.AGREEMENT) &&
                    !(
                        test.route in setOf(118, 119, 125, 126, 127, 128, 129) &&
                            facet.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE.name &&
                            facet.metric == EvidenceMetric.FREQUENCY
                    )
            }
            val actualDistributions = Regex("같은 기준으로 산출한 \\d+개 지표는")
                .findAll(result.professionalText).count()
            assertEquals("${test.title} should report one distribution per sufficiently answered interval-scale domain",
                expectedDistributions, actualDistributions)
            // Routes 118/119/125/126/127/128/129 use ordinal-frequency categories,
            // and routes 120/121/130 use ordinal impact categories; dedicated tests cover them.
            assertFalse("${test.title} should not repeat the same min/max range in a reflection paragraph",
                result.professionalText.contains("같은 영역 안에서도"))
        }
    }


    @Test fun draftAssessmentsDoNotCompareUnreviewedDomainsEvenWhenMetricsMatch() {
        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(test, question, setOf(0))
                } else {
                    rule.options.indices.lastOrNull { rule.options[it].score != null }
                        ?: DraftAssessmentEngine.SKIPPED_ANSWER
                }
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            assertTrue("${test.title} must not compare unreviewed facets", result.crossDomainFindings.isEmpty())
            assertFalse(result.generalText.contains("전체 답변을 함께 보면"))
            assertFalse(result.professionalText.contains("동일한 측정 기준을 적용한 두 영역의 평균 차이는"))
        }
    }


    @Test fun moodAndAnxietyAnswersCollectRicherNarrativeEvidenceWithoutChangingScoring() {
        listOf(118, 119).forEach { route ->
            val test = DraftAssessmentBank.byRoute(route)!!
            test.questions.forEach { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                if (rule.meaning == DraftSignalMeaning.SAFETY_CHECK) {
                    assertEquals(DraftScorePolarity.NONE, rule.polarity)
                    assertTrue(rule.options.any { it.safetyConcern })
                } else {
                    assertEquals(listOf(0, 1, 2, 3, 4), rule.options.map { it.score })
                    assertEquals(DraftScorePolarity.FORWARD, rule.polarity)
                    assertEquals(EvidenceMetric.FREQUENCY, rule.metric)
                    assertTrue(rule.options.all { it.text.startsWith(test.options[rule.options.indexOf(it)]) })
                    assertTrue(rule.options.all { it.text.contains(" · ") })
                }
            }
            val answers = test.questions.indices.map { 2 }
            val result = DraftAssessmentEngine.analyze(test, answers)
            val evidence = result.domains.flatMap { it.evidence }
            assertEquals(test.questions.size, evidence.size)
            val scoredEvidence = evidence.filter { it.meaning != DraftSignalMeaning.SAFETY_CHECK }
            assertTrue(scoredEvidence.all { item -> item.selectedTexts.single().contains(" · ") })
            assertTrue(scoredEvidence.all { item -> item.selectedScores == listOf(2) })
            assertTrue(evidence.all { item -> item.choiceTags.size == 1 })
        }
    }


    @Test fun attachmentBurnoutSleepTraumaBpdAndAutismAnswersCollectContextWithoutScoreOrTagRemapping() {
        val routes = listOf(
            122, 125, 126, 130, Theme2Routes.BPD_TEST, Theme2Routes.AUTISM_TEST
        )
        routes.forEach { route ->
            val test = DraftAssessmentBank.byRoute(route)!!
            test.questions.forEach { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                if (question.id == "BPD-25") {
                    assertEquals(DraftAnswerMode.MULTI_SELECT, rule.mode)
                    assertEquals(DraftSignalMeaning.CONTEXT_ONLY, rule.meaning)
                } else {
                    assertEquals(DraftAnswerMode.SINGLE_CHOICE, rule.mode)
                }
                if (rule.meaning == DraftSignalMeaning.CONTEXT_ONLY || rule.meaning == DraftSignalMeaning.SAFETY_CHECK) {
                    assertEquals(DraftScorePolarity.NONE, rule.polarity)
                    assertTrue(rule.options.all { it.score == null })
                } else {
                    assertEquals(listOf(0, 1, 2, 3, 4), rule.options.map { it.score })
                    assertTrue(rule.options.all { it.text.contains(" · ") })
                }
            }
            val result = DraftAssessmentEngine.analyze(test, test.questions.map { 2 })
            val evidence = result.domains.flatMap { it.evidence }
            assertEquals(test.questions.size, evidence.size)
            val scoredEvidence = evidence.filter { it.meaning != DraftSignalMeaning.CONTEXT_ONLY && it.meaning != DraftSignalMeaning.SAFETY_CHECK }
            assertTrue(scoredEvidence.all { it.selectedTexts.single().contains(" · ") })
            assertTrue(scoredEvidence.all { it.selectedScores == listOf(2) })
            assertTrue(evidence.all { it.choiceTags.size == 1 })
        }
    }


    @Test fun sameScoreResponsesBecomeStableNarrativeWithoutRepeatingSelectedAnswers() {
        val test = DraftAssessmentBank.byRoute(119)!!
        val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        val targetDomains = setOf("걱정의 확장과 지속", "회피와 일상 영향")
        test.questions.forEachIndexed { index, question ->
            if (question.domain in targetDomains) answers[index] = 2
        }

        val result = DraftAssessmentEngine.analyze(test, answers)
        val selectedDomains = result.domains.filter { it.domain in targetDomains }
        assertEquals(2, selectedDomains.size)
        assertTrue(selectedDomains.all { it.meanScore == 2.0 })
        assertFalse(result.generalText.contains("이런 경험은 여러 장면에서 비슷한 빈도로 나타나요."))
        assertTrue(result.professionalText.contains("2~2 범위"))
        assertTrue(
            result.professionalText.contains("중앙 응답 범주는 2") ||
                result.professionalText.contains("중앙 범주는 2") ||
                result.professionalText.contains("중앙 범주가 2")
        )
        assertFalse(result.generalText.contains("몇 차례 같은 생각이나 연쇄 걱정이 다시 떠올랐다."))
        assertFalse(result.professionalText.contains("몇 차례 일을 미루거나 재확인하고 집중을 되찾는 데 시간이 걸렸다."))
    }

    @Test fun allEighteenDraftAssessmentsArePublicButSamplePreviewRemainsRestricted() {
        assertEquals(18, DraftAssessmentBank.publicRoutes.size)
        DraftAssessmentBank.tests.forEach { assessment ->
            assertTrue(assessment.title, DraftAssessmentBank.isPubliclyAvailable(assessment.route))
        }
        assertFalse(DraftAssessmentBank.isPubliclyAvailable(114))
        assertFalse(DraftAssessmentBank.isPubliclyAvailable(116))
        assertTrue(DraftAssessmentBank.canPreviewSample(false, true))
        assertTrue(DraftAssessmentBank.canPreviewSample(true, false))
        assertFalse(DraftAssessmentBank.canPreviewSample(false, false))
    }
    @Test fun multiSelectContextNarrativeCountsAnsweredQuestionsNotSelectedOptions() {
        val test = DraftAssessmentBank.byRoute(127)!!
        val question = test.questions.first { it.id == "ALC-04" }
        val answers = MutableList(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        val index = test.questions.indexOf(question)
        answers[index] = DraftAssessmentEngine.encodeSelection(test, question, setOf(0, 1))
        listOf("ALC-05", "ALC-06").forEach { id ->
            val scoredQuestion = test.questions.single { it.id == id }
            val options = DraftAssessmentEngine.optionsFor(test, scoredQuestion)
            val scoredIndex = options.indexOfFirst { it.score == 4 }
            assertTrue("$id must have a scored high-agreement option", scoredIndex >= 0)
            answers[test.questions.indexOf(scoredQuestion)] =
                DraftAssessmentEngine.encodeSelection(test, scoredQuestion, setOf(scoredIndex))
        }

        val result = DraftAssessmentEngine.analyze(test, answers)

        assertTrue(result.generalText.contains("맥락 정보 1건"))
        assertTrue(result.professionalText.contains("맥락 정보 1건"))
        assertFalse(result.generalText.contains("맥락 확인 응답 3건"))
        assertFalse(result.professionalText.contains("맥락 확인 응답 3건"))
        assertFalse(result.generalText.contains("관련 생활 맥락 2개"))
        assertFalse(result.professionalText.contains("관련 생활 맥락 2개"))
    }

    @Test fun eatingAndBipolarPromptsMatchTheirFrequencyAndImpactScales() {
        val eating = DraftAssessmentBank.byRoute(128)!!
        val eatingQuestion = eating.questions.single { it.id == "ATE-04" }
        assertTrue("ATE-04 must explicitly ask how often the difficulty occurs",
            eatingQuestion.prompt.contains("얼마나 자주"))
        assertEquals(EvidenceMetric.FREQUENCY,
            DraftAssessmentEngine.ruleFor(eating, eatingQuestion).metric)

        val bipolar = DraftAssessmentBank.byRoute(131)!!
        (1..12).forEach { number ->
            val id = "BIP-%02d".format(number)
            val question = bipolar.questions.single { it.id == id }
            val rule = DraftAssessmentEngine.ruleFor(bipolar, question)
            assertTrue("$id must ask for the number of distinct annual episodes",
                question.prompt.contains("몇 차례"))
            assertEquals("$id counts annual episode occurrences",
                EvidenceMetric.OCCURRENCE_COUNT, rule.metric)
            assertTrue("$id response labels must represent occurrence counts",
                rule.options.filter { it.score != null }.all {
                    it.text.contains("없었다") || it.text.contains("없다") || it.text.contains("차례") || it.text.contains("반복")
                })
        }
        val observed = bipolar.questions.single { it.id == "BIP-14" }
        assertEquals(EvidenceMetric.OBSERVATION_COUNT,
            DraftAssessmentEngine.ruleFor(bipolar, observed).metric)
        (18..23).forEach { number ->
            val id = "BIP-%02d".format(number)
            val question = bipolar.questions.single { it.id == id }
            assertTrue("$id uses a monthly frequency reference", question.prompt.contains("한 달 평균"))
            assertEquals(EvidenceMetric.FREQUENCY, DraftAssessmentEngine.ruleFor(bipolar, question).metric)
        }

        val separatedAnswers = MutableList(bipolar.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
        listOf("BIP-01" to 4, "BIP-18" to 0, "BIP-14" to 2).forEach { (id, score) ->
            val question = bipolar.questions.single { it.id == id }
            val index = bipolar.questions.indexOf(question)
            separatedAnswers[index] = DraftAssessmentEngine.optionsFor(bipolar, question)
                .indexOfFirst { it.score == score }
        }
        val separated = DraftAssessmentEngine.analyze(bipolar, separatedAnswers)
        val energyDomains = separated.domains.filter { it.domain == "기분·에너지·수면 욕구 변화" }
        assertEquals(2, energyDomains.size)
        assertEquals(4.0, energyDomains.single { it.metric == EvidenceMetric.OCCURRENCE_COUNT }.meanScore!!, 0.0)
        assertEquals(0.0, energyDomains.single { it.metric == EvidenceMetric.FREQUENCY }.meanScore!!, 0.0)
        val externalObservation = separated.domains.single { it.metric == EvidenceMetric.OBSERVATION_COUNT }
        assertEquals(2.0, externalObservation.meanScore!!, 0.0)
        assertTrue(separated.generalText.contains("발생 횟수"))
        assertTrue(separated.generalText.contains("경험 빈도"))
        assertTrue(separated.professionalText.contains("주변 관찰 횟수"))

        val impactQuestion = bipolar.questions.single { it.id == "BIP-15" }
        assertTrue("BIP-15 must ask about degree of impact",
            impactQuestion.prompt.contains("어느 정도로"))
        assertEquals(EvidenceMetric.IMPACT,
            DraftAssessmentEngine.ruleFor(bipolar, impactQuestion).metric)
    }

    @Test fun attachmentAnxietyAndIntimacyAvoidanceAreNotCollapsedIntoOneNarrativeScore() {
        val test = DraftAssessmentBank.byRoute(122)!!
        val answers = test.questions.map { question ->
            if (question.id.startsWith("ATT-A")) 4 else 0
        }
        val result = DraftAssessmentEngine.analyze(test, answers, test.contextOptions.first())
        assertTrue(result.domains.any { it.domain == "관계 불안" && it.meanScore == 4.0 })
        assertTrue(result.domains.any { it.domain == "친밀감 회피" && it.meanScore == 0.0 })
        assertTrue(result.crossDomainFindings.isEmpty())
        assertTrue(result.professionalText.contains("각 축에 6개 이상의 점수화 근거가 있을 때만 조합을 해석"))
        assertFalse(result.professionalText.contains("점수화 근거이"))
        listOf(result.generalText, result.professionalText).forEach { report ->
            assertTrue(report.contains("관계 불안"))
            assertTrue(report.contains("친밀감 회피"))
            assertFalse(report.contains(test.contextOptions.first()))
            assertFalse(report.contains("전체 답변을 함께 보면"))
            assertFalse(report.contains("동일한 측정 기준을 적용한 두 영역의 평균 차이는"))
        }
    }

    @Test fun moodAnxietyOcdAndSocialPromptsMatchTheirResponseMetrics() {
        val mood = DraftAssessmentBank.byRoute(118)!!
        (1..19).filter { it != 13 }.forEach { number ->
            val id = "MOOD-%02d".format(number)
            val question = mood.questions.single { it.id == id }
            assertTrue("$id must ask for the number of days",
                question.prompt.contains("날은 며칠 정도 있었나요?"))
            assertEquals("$id uses a day-frequency scale",
                EvidenceMetric.FREQUENCY, DraftAssessmentEngine.ruleFor(mood, question).metric)
        }

        val anxiety = DraftAssessmentBank.byRoute(119)!!
        (1..19).forEach { number ->
            val id = "ANX-%02d".format(number)
            val question = anxiety.questions.single { it.id == id }
            assertTrue("$id must ask for the number of days",
                question.prompt.contains("날은 며칠 정도 있었나요?"))
            assertEquals("$id uses a day-frequency scale",
                EvidenceMetric.FREQUENCY, DraftAssessmentEngine.ruleFor(anxiety, question).metric)
        }

        val ocd = DraftAssessmentBank.byRoute(120)!!
        (1..20).filter { it != 13 }.forEach { number ->
            val id = "OCD-%02d".format(number)
            val question = ocd.questions.single { it.id == id }
            assertTrue("$id must ask about the degree of daily-life impact",
                question.prompt.contains("일상에 영향을 받은 정도는 어느 정도였나요?"))
            assertEquals("$id uses an impact scale",
                EvidenceMetric.IMPACT, DraftAssessmentEngine.ruleFor(ocd, question).metric)
        }
        val ocdDuration = ocd.questions.single { it.id == "OCD-13" }
        assertEquals(EvidenceMetric.DURATION,
            DraftAssessmentEngine.ruleFor(ocd, ocdDuration).metric)

        val social = DraftAssessmentBank.byRoute(121)!!
        (1..20).forEach { number ->
            val id = "SOC-%02d".format(number)
            val question = social.questions.single { it.id == id }
            assertTrue("$id must ask about tension/discomfort and participation impact",
                question.prompt.contains("행동·참여에 미친 영향은 어느 정도였나요?"))
            assertEquals("$id uses an impact scale",
                EvidenceMetric.IMPACT, DraftAssessmentEngine.ruleFor(social, question).metric)
        }
    }

    @Test fun engineAlignedQuestionCountsCoverEveryMeasurementFacet() {
        val expectedDraftCounts = mapOf(
            118 to 19, 119 to 19, 120 to 20, 121 to 20, 122 to 24,
            123 to 20, 124 to 20, 125 to 20, 126 to 20, 127 to 20,
            128 to 20, 129 to 24, 130 to 24, 131 to 24,
            Theme2Routes.BPD_TEST to 25, Theme2Routes.EMOTION_TEST to 20,
            Theme2Routes.EMPATHY_TEST to 23, Theme2Routes.AUTISM_TEST to 23
        )
        expectedDraftCounts.forEach { (route, expected) ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            assertEquals("${assessment.title} total items", expected, assessment.questions.size)
            assertEquals("${assessment.title} question IDs must be unique",
                assessment.questions.size, assessment.questions.map { it.id }.toSet().size)
        }

        val adhd = OneStageQuestionBank.all.filter { it.id.startsWith("ADHD-") }
        val psychopathy = OneStageQuestionBank.all.filter { it.id.startsWith("PSY-") }
        val nbti = OneStageQuestionBank.all.filter { it.id.startsWith("NBTI-") }
        assertEquals(30, adhd.size)
        assertEquals(35, psychopathy.size)
        assertEquals(80, nbti.size)
        assertTrue(adhd.groupBy { it.domain }.values.all { it.size == 5 })
        assertEquals(setOf(8, 9), psychopathy.groupBy { it.domain }.values.map { it.size }.toSet())

        val expectedTotal = DraftAssessmentBank.tests.sumOf { it.questions.size } +
            adhd.size + psychopathy.size + nbti.size
        assertEquals(530, expectedTotal)

        val alcohol = DraftAssessmentBank.byRoute(127)!!
        listOf("ALC-13").forEach { id ->
            val question = alcohol.questions.first { it.id == id }
            assertTrue("$id explicitly asks for occurrence frequency", question.prompt.contains("얼마나 자주"))
            assertEquals("$id uses the shared three-month frequency categories",
                EvidenceMetric.FREQUENCY, DraftAssessmentEngine.ruleFor(alcohol, question).metric)
        }
        listOf("ALC-11", "ALC-20").forEach { id ->
            val question = alcohol.questions.first { it.id == id }
            assertTrue("$id explicitly asks for occurrence frequency", question.prompt.contains("얼마나 자주"))
            val rule = DraftAssessmentEngine.ruleFor(alcohol, question)
            assertEquals("$id uses event-count options, not the monthly-frequency scale",
                EvidenceMetric.OCCURRENCE_COUNT, rule.metric)
            assertTrue("$id interpretation must name the counted alcohol-related event",
                rule.interpretation.contains("발생 횟수") || rule.interpretation.contains("발생한 횟수"))
        }
        val panic = DraftAssessmentBank.byRoute(129)!!
        assertEquals(EvidenceMetric.FREQUENCY,
            DraftAssessmentEngine.ruleFor(panic, panic.questions.first { it.id == "PAN-18" }).metric)
        val bipolar = DraftAssessmentBank.byRoute(131)!!
        assertEquals(EvidenceMetric.DURATION,
            DraftAssessmentEngine.ruleFor(bipolar, bipolar.questions.first { it.id == "BIP-24" }).metric)
        val autism = DraftAssessmentBank.byRoute(Theme2Routes.AUTISM_TEST)!!
        assertEquals(EvidenceMetric.IMPACT,
            DraftAssessmentEngine.ruleFor(autism, autism.questions.first { it.id == "AUT-22" }).metric)
        val stress = DraftAssessmentBank.byRoute(124)!!
        assertEquals(DraftSignalMeaning.PERSONAL_RESOURCE,
            DraftAssessmentEngine.ruleFor(stress, stress.questions.first { it.id == "STR-07" }).meaning)
        assertEquals(DraftSignalMeaning.PERSONAL_RESOURCE,
            DraftAssessmentEngine.ruleFor(stress, stress.questions.first { it.id == "STR-19" }).meaning)

        val bpd = DraftAssessmentBank.byRoute(Theme2Routes.BPD_TEST)!!
        assertEquals(EvidenceMetric.AGREEMENT,
            DraftAssessmentEngine.ruleFor(bpd, bpd.questions.first { it.id == "BPD-01" }).metric)
        val emotion = DraftAssessmentBank.byRoute(Theme2Routes.EMOTION_TEST)!!
        assertEquals(EvidenceMetric.AGREEMENT,
            DraftAssessmentEngine.ruleFor(emotion, emotion.questions.first { it.id == "EMO-01" }).metric)
        val empathy = DraftAssessmentBank.byRoute(Theme2Routes.EMPATHY_TEST)!!
        assertEquals(EvidenceMetric.AGREEMENT,
            DraftAssessmentEngine.ruleFor(empathy, empathy.questions.first { it.id == "EMP-01" }).metric)
        assertEquals(EvidenceMetric.AGREEMENT,
            DraftAssessmentEngine.ruleFor(empathy, empathy.questions.first { it.id == "EMP-09" }).metric)
        val trauma = DraftAssessmentBank.byRoute(130)!!
        assertEquals(EvidenceMetric.IMPACT,
            DraftAssessmentEngine.ruleFor(trauma, trauma.questions.first { it.id == "TR-01" }).metric)
        assertEquals(EvidenceMetric.IMPACT,
            DraftAssessmentEngine.ruleFor(trauma, trauma.questions.first { it.id == "TR-18" }).metric)
        assertTrue(DraftAssessmentEngine.ruleFor(trauma, trauma.questions.first { it.id == "TR-01" })
            .interpretation.contains("일상에 미친 영향"))

        assertEquals(EvidenceMetric.AGREEMENT,
            DraftAssessmentEngine.ruleFor(autism, autism.questions.first { it.id == "AUT-01" }).metric)
        val emp08 = DraftAssessmentEngine.ruleFor(empathy, empathy.questions.first { it.id == "EMP-08" })
        assertEquals(DraftSignalMeaning.PATTERN_ENDORSEMENT, emp08.meaning)
        assertEquals(EvidenceMetric.AGREEMENT, emp08.metric)
        assertEquals(DraftScorePolarity.FORWARD, emp08.polarity)
        assertTrue(emp08.interpretation.contains("반복되는 경험이나 선호 패턴"))
        listOf("EMP-17", "EMP-18", "EMP-21", "EMP-22", "EMP-23").forEach { id ->
            val rule = DraftAssessmentEngine.ruleFor(empathy, empathy.questions.first { it.id == id })
            assertEquals(DraftSignalMeaning.PERSONAL_RESOURCE, rule.meaning)
            assertEquals(EvidenceMetric.AGREEMENT, rule.metric)
            assertEquals(DraftScorePolarity.FORWARD, rule.polarity)
        }
        listOf("EMP-21", "EMP-22", "EMP-23").forEach { id ->
            val question = empathy.questions.single { it.id == id }
            assertEquals("공감 후 정서 회복", question.domain)
            val rule = DraftAssessmentEngine.ruleFor(empathy, question)
            assertEquals(DraftSignalMeaning.PERSONAL_RESOURCE, rule.meaning)
            assertEquals(EvidenceMetric.AGREEMENT, rule.metric)
            assertEquals(DraftScorePolarity.FORWARD, rule.polarity)
        }
        assertEquals(3, empathy.questions.count { it.domain == "공감 후 정서 회복" })
        val emp09 = DraftAssessmentEngine.ruleFor(empathy, empathy.questions.first { it.id == "EMP-09" })
        assertEquals(DraftSignalMeaning.SYMPTOM_EXPERIENCE, emp09.meaning)
        assertEquals(EvidenceMetric.AGREEMENT, emp09.metric)
        assertTrue(emp09.interpretation.contains("동의") || emp09.interpretation.contains("가까운지"))

        val allNewDraftItems = DraftAssessmentBank.tests.flatMap { assessment ->
            assessment.questions.filter { question ->
                question.id.substringAfterLast("-").filter { it.isDigit() }.toIntOrNull()?.let { it >= 13 } == true &&
                    question.id !in setOf("MOOD-13", "BIP-17", "TR-17", "PAN-17", "AUT-17")
            }.map { assessment to it }
        }
        assertTrue(allNewDraftItems.isNotEmpty())
        allNewDraftItems.forEach { (assessment, question) ->
            val rule = DraftAssessmentEngine.ruleFor(assessment, question)
            if (rule.meaning == DraftSignalMeaning.CONTEXT_ONLY ||
                rule.meaning == DraftSignalMeaning.SAFETY_CHECK) {
                assertTrue("${question.id} must remain non-scored",
                    rule.options.all { it.score == null })
            } else {
                assertTrue("${question.id} must have scored evidence", rule.options.any { it.score != null })
            }
            assertTrue("${question.id} must retain an interpretable domain", question.domain.isNotBlank())
        }
    }

    @Test fun bipolarFollowUpPromptsMatchMonthlyFrequencyScale() {
        val test = DraftAssessmentBank.byRoute(131)!!
        val expectedOptions = listOf(
            "없었다",
            "한 달에 1회 미만",
            "한 달에 1~3회",
            "일주일에 1~2회",
            "일주일에 3회 이상"
        )
        (18..23).forEach { number ->
            val id = "BIP-%02d".format(number)
            val question = test.questions.single { it.id == id }
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            assertTrue("$id must define the 12-month observation period",
                question.prompt.contains("최근 12개월 동안"))
            assertTrue("$id must ask for average monthly frequency",
                question.prompt.contains("한 달 평균 얼마나 자주"))
            assertEquals("$id must use a monthly-frequency metric",
                EvidenceMetric.FREQUENCY, rule.metric)
            assertEquals("$id response options must match the monthly-frequency scale",
                expectedOptions, rule.options.map { it.text })
        }
        val durationQuestion = test.questions.single { it.id == "BIP-24" }
        val durationRule = DraftAssessmentEngine.ruleFor(test, durationQuestion)
        assertTrue("BIP-24 must define the 12-month observation period",
            durationQuestion.prompt.contains("최근 12개월 동안"))
        assertTrue("BIP-24 must directly ask how long the change lasted",
            durationQuestion.prompt.contains("얼마나 오래 지속되었나요?"))
        assertEquals("BIP-24 must use a duration metric",
            EvidenceMetric.DURATION, durationRule.metric)
        assertEquals("BIP-24 options must express duration bands",
            listOf("해당 시기가 없었다", "하루 이내", "2~3일", "4~6일", "일주일 이상", "잘 모르겠다 / 판단하기 어렵다"),
            durationRule.options.map { it.text })

    }

    @Test fun traumaFollowUpPromptsMatchTheImpactResponseScale() {
        val test = DraftAssessmentBank.byRoute(130)!!
        val expectedFinalDetailByDomain = mapOf(
            "원치 않는 기억과 재경험" to
                "기억·꿈·단서가 크게 압도해 현재 상황에 머물거나 일상을 이어가기 어려웠다.",
            "회피와 거리두기" to
                "불편한 기억을 피하려고 중요한 활동이나 관계까지 지속적으로 제한했다.",
            "감정·생각과 관계의 변화" to
                "감정과 관계의 변화가 오래 이어져 가까운 사람과 일상을 유지하기 어려웠다.",
            "경계·각성과 일상 영향" to
                "긴장과 경계가 대부분의 날 이어져 수면·업무·관계 등 생활 전반에 영향을 주었다."
        )
        (18..24).forEach { number ->
            val id = "TR-%02d".format(number)
            val question = test.questions.single { it.id == id }
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            assertTrue("$id must ask about discomfort and daily-life impact",
                question.prompt.contains("불편과 일상 영향은 어느 정도였나요?"))
            assertEquals("$id must use an impact metric",
                EvidenceMetric.IMPACT, rule.metric)
            assertEquals("$id must expose five ordered response bands",
                (0..4).toList(), rule.options.map { it.score })
            val details = rule.options.map { it.text.substringAfter(" · ", missingDelimiterValue = "") }
            assertTrue("$id must use domain-specific qualitative response details",
                details.all { it.isNotBlank() })
            assertEquals("$id must end with the expected highest-impact description",
                expectedFinalDetailByDomain[question.domain], details.last())
        }
    }

    @Test fun baseQuestionMetricsMatchTheirDeclaredResponseScales() {
        val cases = listOf(
            Triple(118, "MOOD-01", EvidenceMetric.FREQUENCY),
            Triple(119, "ANX-01", EvidenceMetric.FREQUENCY),
            Triple(120, "OCD-01", EvidenceMetric.IMPACT),
            Triple(121, "SOC-01", EvidenceMetric.IMPACT),
            Triple(122, "ATT-A01", EvidenceMetric.AGREEMENT),
            Triple(123, "SE-01", EvidenceMetric.AGREEMENT),
            Triple(124, "STR-01", EvidenceMetric.FREQUENCY),
            Triple(125, "BO-01", EvidenceMetric.FREQUENCY),
            Triple(126, "SL-01", EvidenceMetric.FREQUENCY),
            Triple(127, "ALC-01", EvidenceMetric.FREQUENCY),
            Triple(128, "ATE-01", EvidenceMetric.FREQUENCY),
            Triple(129, "PAN-01", EvidenceMetric.FREQUENCY),
            Triple(130, "TR-01", EvidenceMetric.IMPACT),
            Triple(131, "BIP-01", EvidenceMetric.OCCURRENCE_COUNT),
            Triple(Theme2Routes.BPD_TEST, "BPD-01", EvidenceMetric.AGREEMENT),
            Triple(Theme2Routes.EMOTION_TEST, "EMO-01", EvidenceMetric.AGREEMENT),
            Triple(Theme2Routes.EMPATHY_TEST, "EMP-01", EvidenceMetric.AGREEMENT),
            Triple(Theme2Routes.AUTISM_TEST, "AUT-01", EvidenceMetric.AGREEMENT)
        )
        cases.forEach { (route, questionId, expectedMetric) ->
            val test = DraftAssessmentBank.byRoute(route)!!
            val question = test.questions.single { it.id == questionId }
            assertEquals(
                "$questionId must use the metric represented by its response scale",
                expectedMetric,
                DraftAssessmentEngine.ruleFor(test, question).metric
            )
        }
    }

    @Test fun everyDraftQuestionResolvesToAUsableScoringRule() {
        val questions = DraftAssessmentBank.tests.flatMap { assessment ->
            assessment.questions.map { assessment to it }
        }
        assertEquals(385, questions.size)

        questions.forEach { (assessment, question) ->
            val rule = DraftAssessmentEngine.ruleFor(assessment, question)
            assertTrue("${question.id}: every item must resolve through an item override or a facet profile",
                DraftAssessmentEngine.hasExplicitItemOrFacetRule(assessment, question))
            assertTrue("${question.id}: answer options must be available", rule.options.size >= 2)
            assertTrue("${question.id}: measurement domain must be explicit", question.domain.isNotBlank())
            assertTrue("${question.id}: interpretation must be explicit", rule.interpretation.isNotBlank())
            assertTrue("${question.id}: metric must be defined", rule.metric in EvidenceMetric.values())

            val scoredOptions = rule.options.mapNotNull { it.score }
            assertTrue("${question.id}: score must stay within the shared 0–4 range",
                scoredOptions.all { it in 0..4 })
            when (rule.meaning) {
                DraftSignalMeaning.CONTEXT_ONLY, DraftSignalMeaning.SAFETY_CHECK ->
                    assertEquals("${question.id}: non-score evidence must not carry numeric values",
                        0, scoredOptions.size)
                else -> assertTrue("${question.id}: scored evidence needs at least one scored choice",
                    scoredOptions.isNotEmpty())
            }
            if (rule.meaning == DraftSignalMeaning.CONTEXT_ONLY ||
                rule.meaning == DraftSignalMeaning.SAFETY_CHECK) {
                assertEquals("${question.id}: non-score evidence must not affect polarity",
                    DraftScorePolarity.NONE, rule.polarity)
            }
        }
    }


    @Test fun firstDraftReportGroupUsesAssessmentSpecificReadingFrames() {
        val cases = listOf(
            Triple(118, "눈을 뜨자마자 하루가 길게 느껴지는 날", "최근 2주 동안 각 경험이 나타난 날의 빈도"),
            Triple(119, "문득 떠오른 걱정 하나.", "걱정·긴장·초조·회피는 최근 2주 동안 경험이 나타난 날의 빈도"),
            Triple(130, "기억이 불쑥 떠오르는 경험", "불편감과 일상 영향의 정도")
        )
        cases.forEach { (route, generalFocus, professionalFocus) ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val answers = assessment.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(assessment, question, setOf(0, 1))
                } else {
                    rule.options.indexOfFirst { it.score != null }.coerceAtLeast(0)
                }
            }
            val result = DraftAssessmentEngine.analyze(
                assessment, answers, assessment.contextOptions.firstOrNull()
            )
            assertTrue("${assessment.title} general reading frame", result.generalText.contains(generalFocus))
            assertTrue("${assessment.title} professional measurement frame",
                result.professionalText.contains(DraftAssessmentEngine.reportVoiceHeading(route, professional = true)!!) &&
                    result.professionalText.contains(professionalFocus))
            if (route == 118) {
                assertFalse(result.generalText.contains(
                    "기분과 흥미, 신체 리듬, 자기평가, 관계와 일상 기능에 나타난 변화를 함께 살펴봅니다."
                ))
                assertTrue(result.generalText.contains(
                    "눈을 뜨자마자 하루가 길게 느껴지는 날이 있는가 하면, 평소 좋아하던 일에 다시 마음이 움직이는 날도 있어요."
                ))
                assertFalse(result.professionalText.contains(
                    "기분과 흥미, 신체 리듬, 자기평가, 관계와 일상 기능에 나타난 변화를 함께 살펴봅니다."
                ))
                assertTrue(result.professionalText.substringAfter("\n\n")
                    .startsWith("2주 빈도 지표의 해석 범위\n"))
            }
            assertNotEquals(result.generalText, result.professionalText)
        }
    }

    @Test fun firstDraftReportGroupUsesDistinctEverydayOpeningVoices() {
        val cases = listOf(
            118 to "눈을 뜨자마자 하루가 길게 느껴지는 날",
            119 to "문득 떠오른 걱정 하나.",
            120 to "문을 잠갔는지 한 번 더 확인하는 행동",
            121 to "발표대에 서는 일과 친한 사람과 대화를 나누는 일"
        )
        val openings = mutableListOf<String>()
        cases.forEach { (route, opening) ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val answers = assessment.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(assessment, question, setOf(0, 1))
                } else {
                    rule.options.indexOfFirst { it.score != null }.coerceAtLeast(0)
                }
            }
            val result = DraftAssessmentEngine.analyze(
                assessment, answers, assessment.contextOptions.firstOrNull()
            )
            assertTrue("${assessment.title}: topic-specific opening missing",
                result.generalText.contains(opening))
            openings += opening
        }
        assertEquals("Each opening must enter through a different everyday perspective",
            cases.size, openings.distinct().size)
    }

    @Test fun allDraftGeneralAndProfessionalReadingFramesUseDistinctFirstSentences() {
        val generalFirstSentences = mutableListOf<String>()
        val professionalFirstSentences = mutableListOf<String>()

        DraftAssessmentBank.tests.forEach { assessment ->
            val answers = assessment.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(assessment, question, setOf(0, 1))
                } else {
                    rule.options.indexOfFirst { it.score != null }.coerceAtLeast(0)
                }
            }
            val result = DraftAssessmentEngine.analyze(
                assessment, answers, assessment.contextOptions.firstOrNull()
            )

            fun firstSentence(narrative: String, professional: Boolean): String {
                val heading = DraftAssessmentEngine.reportVoiceHeading(
                    assessment.route, professional
                ) ?: error("${assessment.title}: missing assessment-specific opening heading")
                val marker = "$heading\n"
                assertTrue("${assessment.title}: missing opening marker", narrative.contains(marker))
                val frame = narrative.substringAfter(marker).substringBefore("\n\n")
                val sentenceEnd = frame.indexOf(". ")
                return if (sentenceEnd >= 0) frame.substring(0, sentenceEnd + 1) else frame
            }

            generalFirstSentences += firstSentence(result.generalText, professional = false)
            professionalFirstSentences += firstSentence(result.professionalText, professional = true)
        }

        assertEquals("All 18 general openings must begin differently",
            DraftAssessmentBank.tests.size, generalFirstSentences.distinct().size)
        assertEquals("All 18 professional openings must begin differently",
            DraftAssessmentBank.tests.size, professionalFirstSentences.distinct().size)
    }

    @Test fun secondDraftReportGroupKeepsConstructsAndMeasurementScalesDistinct() {
        val cases = listOf(
            Triple(120, "청결, 책임과 확인", "반복 사고·행동이 하루를 차지하는 시간"),
            Triple(121, "다른 사람의 평가를 걱정하는 마음", "긴장·불편과 행동·참여에 미친 영향"),
            Triple(122, "가까움을 잃을까 하는 걱정", "각각 별도로 산출하는 두 차원")
        )
        cases.forEach { (route, generalFocus, professionalFocus) ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val answers = assessment.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(assessment, question, setOf(0, 1))
                } else {
                    rule.options.indexOfFirst { it.score != null }.coerceAtLeast(0)
                }
            }
            val result = DraftAssessmentEngine.analyze(
                assessment, answers, assessment.contextOptions.firstOrNull()
            )
            assertTrue("${assessment.title} general reading frame", result.generalText.contains(generalFocus))
            assertTrue("${assessment.title} professional measurement frame",
                result.professionalText.contains(DraftAssessmentEngine.reportVoiceHeading(route, professional = true)!!) &&
                    result.professionalText.contains(professionalFocus))
            assertNotEquals(result.generalText, result.professionalText)
        }
    }

    @Test fun thirdDraftReportGroupUsesDistinctSelfStressAndBurnoutPerspectives() {
        val cases = listOf(
            Triple(123, "실수를 했을 때 스스로에게 어떤 말을 건네나요?", "자기 수용, 판단에 대한 신뢰"),
            Triple(124, "하루에 해야 할 일의 양만큼 중요한 것은 그 일을 조정할 여지", "부담의 누적, 통제감과 예측 가능성"),
            Triple(125, "휴식을 마쳤는데도 에너지가 돌아오지 않는 순간", "에너지 고갈, 심리적 거리")
        )
        cases.forEach { (route, generalFocus, professionalFocus) ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val answers = assessment.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(assessment, question, setOf(0, 1))
                } else {
                    rule.options.indexOfFirst { it.score != null }.coerceAtLeast(0)
                }
            }
            val result = DraftAssessmentEngine.analyze(
                assessment, answers, assessment.contextOptions.firstOrNull()
            )
            assertTrue("${assessment.title} general reading frame", result.generalText.contains(generalFocus))
            assertTrue("${assessment.title} professional measurement frame",
                result.professionalText.contains(DraftAssessmentEngine.reportVoiceHeading(route, professional = true)!!) &&
                    result.professionalText.contains(professionalFocus))
            assertNotEquals(result.generalText, result.professionalText)
        }
    }

    @Test fun fourthDraftReportGroupDistinguishesSleepAlcoholAndEatingPatterns() {
        val cases = listOf(
            Triple(126, "잠들기 전, 한밤중, 눈을 뜬 아침", "지난 한 달의 수면 관련 경험은 발생 빈도 범주"),
            Triple(127, "한 번에 마시는 양만으로 음주 경험 전체", "음주 빈도와 음주량은 서로 다른 지표"),
            Triple(128, "식사라는 일상에는 몸의 신호, 감정, 주변 환경", "최근 4주의 식사 관련 경험")
        )
        cases.forEach { (route, generalFocus, professionalFocus) ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val answers = assessment.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(assessment, question, setOf(0, 1))
                } else {
                    rule.options.indexOfFirst { it.score != null }.coerceAtLeast(0)
                }
            }
            val result = DraftAssessmentEngine.analyze(
                assessment, answers, assessment.contextOptions.firstOrNull()
            )
            assertTrue("${assessment.title} general reading frame", result.generalText.contains(generalFocus))
            assertTrue("${assessment.title} professional measurement frame",
                result.professionalText.contains(DraftAssessmentEngine.reportVoiceHeading(route, professional = true)!!) &&
                    result.professionalText.contains(professionalFocus))
            assertNotEquals(result.generalText, result.professionalText)
        }
    }

    @Test fun fifthDraftReportGroupSeparatesPanicBipolarAndRelationshipTraits() {
        val cases = listOf(
            Triple(129, "갑작스러운 몸의 변화가 느껴지는 순간", "공황 관련 경험의 발생 빈도와 생활 영향"),
            Triple(131, "여기서 중요한 것은 변화의 속도와 시간", "기분·에너지·수면 욕구"),
            Triple(Theme2Routes.BPD_TEST, "감정이 높아지는 순간과 다시 평소의 리듬을 찾는 과정", "감정 회복, 관계 안정감")
        )
        cases.forEach { (route, generalFocus, professionalFocus) ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val answers = assessment.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(assessment, question, setOf(0, 1))
                } else {
                    rule.options.indexOfFirst { it.score != null }.coerceAtLeast(0)
                }
            }
            val result = DraftAssessmentEngine.analyze(
                assessment, answers, assessment.contextOptions.firstOrNull()
            )
            assertTrue("${assessment.title} general reading frame", result.generalText.contains(generalFocus))
            assertTrue("${assessment.title} professional measurement frame",
                result.professionalText.contains(DraftAssessmentEngine.reportVoiceHeading(route, professional = true)!!) &&
                    result.professionalText.contains(professionalFocus))
            assertNotEquals(result.generalText, result.professionalText)
        }
    }

    @Test fun sixthDraftReportGroupDistinguishesEmotionEmpathyAndAutismConstructs() {
        val cases = listOf(
            Triple(Theme2Routes.EMOTION_TEST, "마음에 이름을 붙인다고 해서 그 마음을 상대에게 전하기까지 쉬운 것은 아니에요", "감정 알아차림, 감정에 이름 붙이기"),
            Triple(Theme2Routes.EMPATHY_TEST, "상대의 입장을 이해하는 것", "관점 수용, 정서적 공감"),
            Triple(Theme2Routes.AUTISM_TEST, "정보 처리와 소통의 방식은 모두 같지 않습니다", "사회적 의사소통, 변화와 예측 가능성")
        )
        cases.forEach { (route, generalFocus, professionalFocus) ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val answers = assessment.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(assessment, question, setOf(0, 1))
                } else {
                    rule.options.indexOfFirst { it.score != null }.coerceAtLeast(0)
                }
            }
            val result = DraftAssessmentEngine.analyze(
                assessment, answers, assessment.contextOptions.firstOrNull()
            )
            assertTrue("${assessment.title} general reading frame", result.generalText.contains(generalFocus))
            assertTrue("${assessment.title} professional measurement frame",
                result.professionalText.contains(DraftAssessmentEngine.reportVoiceHeading(route, professional = true)!!) &&
                    result.professionalText.contains(professionalFocus))
            assertNotEquals(result.generalText, result.professionalText)
        }
    }

    @Test fun everyDraftReportAvoidsNarratingTheCompletedTestProcess() {
        val forbidden = listOf(
            "이번 응답", "이번 검사", "이번 문항", "이번 응답은", "보고하지 않았다는 응답", "응답을 살펴보면",
            "질문을 살펴보면", "답변을 살펴보면", "응답을 바탕으로",
            "답변을 바탕으로", "질문에서 드러난", "답변에서 드러난",
            "응답에서 나타난", "응답에서 확인된", "검토한 결과",
            "분석해 보면", "문항 사이에서 드러난 차이", "문항 간 응답 구조", "문항별", "문항 간", "이번 응답에서", "이번 응답은",
            "선택한 생활 맥락은", "현재 확인된 응답은", "응답이 더 쌓이면", "응답을 중심으로", "문항 수가 적으므로", "이 문항은", "응답이 나타난 배경", "점수화된 응답", "점수화 가능한 응답"
        )
        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                if (DraftAssessmentEngine.ruleFor(test, question).mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(test, question, setOf(0, 1))
                } else 0
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            listOf(result.generalText, result.professionalText).forEach { report ->
                forbidden.forEach { phrase ->
                    assertFalse("\${test.route}: report must not narrate the completed test process: $phrase",
                        report.contains(phrase))
                }
            }
        }
    }

    @Test fun reportSubtitlesDropAnswerProcessInstructionsAndKeepUsefulContext() {
        val tests = DraftAssessmentBank.tests.filter { it.instructions.endsWith("답하기") }
        assertTrue(tests.isNotEmpty())
        tests.forEach { test ->
            val result = DraftAssessmentEngine.analyze(
                test,
                List(test.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            )
            val cleaned = test.instructions
                .replace(Regex("(?:을|를) 떠올리며 답하기$"), "")
                .replace(Regex("에 대해 답하기$"), "")
                .replace(Regex("답하기$"), "")
                .trim()
            listOf(result.generalText, result.professionalText).forEach { report ->
                assertFalse("${test.route}: $report", report.contains("답하기"))
                assertFalse(report.contains(test.instructions))
                if (cleaned.length >= 8) assertTrue(report.contains(cleaned))
            }
        }
    }
    @Test fun professionalDraftSceneOpeningsUseDistinctSentenceStructures() {
        val domains = DraftAssessmentBank.tests
            .flatMap { assessment -> assessment.questions.map { it.domain } }
            .distinct()
        val scenes = domains.map(DraftAssessmentEngine::professionalStoryScene)
        assertEquals("Every current facet has its own explanatory lens", domains.size, scenes.distinct().size)
        assertFalse(scenes.any { it == "이 영역의 측정값은 해당 주제의 범위 안에서만 해석할 수 있습니다." })
        val vagueEndings = listOf(
            "때의 경험을 영역별로 구분합니다.",
            "때 나타나는 반응을 확인합니다.",
            "때 어떤 특징이 두드러지는지 정리합니다.",
            "때 생활에 남는 양상을 살펴봅니다.",
            "때의 경험을 살펴봅니다."
        )
        assertTrue(scenes.none { scene -> vagueEndings.any { scene.endsWith(it) } })
        assertTrue(scenes.all { it.endsWith(".") })
        assertTrue(scenes.any { it.contains("다릅니다. ") })
        assertTrue(scenes.any { it.length < 60 })
        assertTrue(scenes.any { it.length > 75 })
        assertEquals(
            "역할을 시작하기 전의 기운과 쉬고 난 뒤 돌아오는 에너지를 함께 다룹니다. 이때 피로의 원인까지 확정할 수는 없습니다.",
            DraftAssessmentEngine.professionalStoryScene("에너지 고갈과 회복 지연")
        )
    }

    @Test fun actualProfessionalDraftReportsAvoidVagueSceneFillersAcrossAllRoutes() {
        val forbidden = listOf(
            "때의 경험을 영역별로 구분합니다.",
            "때 나타나는 반응을 확인합니다.",
            "때 어떤 특징이 두드러지는지 정리합니다.",
            "때 생활에 남는 양상을 살펴봅니다."
        )
        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                DraftAssessmentEngine.optionsFor(test, question).indices
                    .firstOrNull { DraftAssessmentEngine.optionsFor(test, question)[it].score != null }
                    ?: DraftAssessmentEngine.SKIPPED_ANSWER
            }
            val result = DraftAssessmentEngine.analyze(
                test, answers, selectedContext = test.contextOptions.firstOrNull()
            )
            val professional = result.professionalText
            assertTrue("${test.route}: no vague scene fillers", forbidden.none { professional.contains(it) })
            assertTrue("${test.route}: distinct construct explanation",
                test.questions.map { it.domain }.distinct().any {
                    professional.contains(DraftAssessmentEngine.professionalStoryScene(it))
                })
            assertTrue("${test.route}: measurement summary preserved", professional.contains("측정 요약:"))
        }
    }


}
