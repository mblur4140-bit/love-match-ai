// App page: N/A — 테스트검사(137) 생활 지표 및 서술 검증
package com.lovematchai

import com.lovematchai.NbtiLifeContextBank.Facet
import com.lovematchai.NbtiLifeContextBank.Level
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class NbtiLifeContextBankTest {
    private val questions = NbtiLifeContextBank.questions
    private val baseBank = OneStageQuestionBank.questions(OneStageTestId.NBTI)
    private val domains = baseBank.associate { it.id to it.domain }
    private val base = baseBank.associate { it.id to if (it.domain == "JP") -0.5 else -1.0 }

    private fun fixture(vararg values: Pair<Facet, Int>): Map<String, Int?> {
        val selected = values.toMap()
        return questions.filter { it.facet in selected }.associate { it.id to selected[it.facet] }
    }
    private fun generate(answers: Map<String, Int?> = emptyMap(), scores: Map<String, Double> = base) =
        requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(scores, domains, answers))

    @Test fun bankHasDistinctStableQuestionIdsAndThreeDifferentContextsPerFacet() {
        assertEquals(36, Facet.values().size)
        assertEquals(108, questions.size)
        assertEquals(108, questions.map { it.id }.distinct().size)
        assertEquals(108, questions.map { it.prompt }.distinct().size)
        assertTrue(questions.groupBy { it.facet }.values.all { it.size == 3 && it.map { q -> q.context }.distinct().size == 3 })
        assertEquals(listOf(0, 1, 2, 3, null), NbtiLifeContextBank.choices.map { it.score })
        assertEquals(80, baseBank.size)
    }

    @Test fun threeValidAnswersAreRequiredAndUnknownIsNotZero() {
        val items = questions.filter { it.facet == Facet.DELIBERATION }
        val partial = mapOf(items[0].id to 3, items[1].id to 3, items[2].id to null)
        assertFalse(requireNotNull(NbtiLifeContextBank.analyze(partial)).containsKey(Facet.DELIBERATION))
        assertEquals(generate(), generate(partial))
        assertNull(NbtiLifeContextBank.analyze(mapOf("unknown-id" to 3)))
        assertNull(NbtiLifeContextBank.analyze(mapOf(items[0].id to 4)))
        assertEquals(generate(), generate(mapOf("unknown-id" to 3)))
    }

    @Test fun frequencyScoringAndOppositeExtremesDoNotInventAStableDirection() {
        val items = questions.filter { it.facet == Facet.FEELING }
        fun score(a: Int, b: Int, c: Int) = requireNotNull(NbtiLifeContextBank.analyze(
            mapOf(items[0].id to a, items[1].id to b, items[2].id to c)
        ))[Facet.FEELING]!!
        assertEquals(100, score(3,3,3).percent)
        assertEquals(Level.HIGH, score(3,2,2).level)
        assertEquals(0, score(0,0,0).percent)
        assertEquals(Level.LOW, score(0,1,1).level)
        assertEquals(Level.MIXED, score(3,3,0).level)
        assertEquals(Level.MIXED, score(0,0,3).level)
    }

    @Test fun sameTypeDifferentDirectBehaviorAnswersChangeTheRightQuestions() {
        val first = generate(fixture(Facet.DELIBERATION to 3, Facet.TRIAL to 0,
            Facet.FEELING to 3, Facet.EXPRESSION to 0, Facet.CONSIDERATION to 3, Facet.ASSERTION to 0))
        val second = generate(fixture(Facet.DELIBERATION to 0, Facet.TRIAL to 3,
            Facet.FEELING to 0, Facet.EXPRESSION to 3, Facet.CONSIDERATION to 0, Facet.ASSERTION to 3))
        assertEquals(first[0].paragraphs.first(), second[0].paragraphs.first())
        assertNotEquals(generate()[0], first[0])
        assertTrue(first[0].body.contains("정작 내 취향을 밝혀야 하는 순간"))
        assertTrue(first[0].body.contains("머릿속으로 선택을 정리"))
        assertTrue(second[0].body.contains("작은 실행으로 정보를 얻는"))
        assertEquals(generate()[1], first[1])
        assertNotEquals(first[2].body, second[2].body)
        assertTrue(first[2].body.contains("상대 입장 확인 100%"))
        assertTrue(first[2].body.contains("자기 의견 표현 0%"))
        assertTrue(first[4].body.startsWith("당신은 행동하기 전에 생각을 정리"))
        assertTrue(second[4].body.startsWith("당신은 작게 행동해 보고"))
        assertTrue(first[5].body.contains("간격"))
        assertTrue(second[5].body.contains("표현 빈도"))
        assertFalse(first[5].body.contains("일정을 준비할 때와 변화"))
    }

    @Test fun imaginationInterestAndPublicPrivateEvidenceChangeSeparateSections() {
        val a = generate(fixture(Facet.NARRATIVE to 3, Facet.MEANING to 3, Facet.INTEREST to 3,
            Facet.RECOVERY to 3, Facet.ADAPTATION to 3, Facet.FLEXIBILITY to 3))
        val b = generate(fixture(Facet.NARRATIVE to 0, Facet.MEANING to 0, Facet.INTEREST to 0,
            Facet.RECOVERY to 0, Facet.ADAPTATION to 0, Facet.FLEXIBILITY to 0))
        assertEquals(a[0].paragraphs.first(), b[0].paragraphs.first())
        assertTrue(a[0].body.contains("퇴근길"))
        assertTrue(a[0].body.contains("흥미 기반 자발적 탐색 100%"))
        assertTrue(b[0].body.contains("흥미 기반 자발적 탐색 0%"))
        assertNotEquals(a[1].body, b[1].body)
        assertNotEquals(a[3].body, b[3].body)
        assertEquals(a[4], b[4])
        assertEquals(a[5], b[5])
    }

    @Test fun oneThousandSyntheticProfilesKeepTypeAndNeverFabricateMissingScores() {
        val r = Random(137)
        val targets = listOf(null, 0, 1, 2, 3)
        repeat(1000) {
            val scores = baseBank.associate { q -> q.id to r.nextInt(-2, 3).toDouble() }
            val baseline = generate(scores = scores)
            val answers = questions.associate { q -> q.id to targets[r.nextInt(targets.size)] }
            val findings = requireNotNull(NbtiLifeContextBank.analyze(answers))
            val rows = generate(answers, scores)
            assertEquals(7, rows.size)
            assertEquals(baseline.map { it.questionId }, rows.map { it.questionId })
            assertEquals(baseline[0].paragraphs.first(), rows[0].paragraphs.first())
            assertTrue(rows.all { row -> row.paragraphs.all { it.isNotBlank() } })
            val full = rows.joinToString("\n") { it.body }
            for (facet in Facet.values()) {
                val numeric = Regex(Regex.escape(facet.label) + " (\\d+)%").findAll(full).map { m -> m.groupValues[1].toInt() }.toList()
                val actual = findings[facet]
                if (actual == null) assertTrue(numeric.isEmpty())
                else assertTrue(numeric.all { n -> n == actual.percent })
            }
        }
    }

    @Test fun blocksCoverAllItemsAndPreserveV1Ids() {
        assertEquals(3, NbtiLifeContextBank.VERSION)
        val blocks = NbtiLifeContextBank.blocks
        assertEquals(6, blocks.size)
        assertEquals(questions.indices.toList(), blocks.flatMap { it.start until it.endExclusive })
        assertTrue(blocks.all { it.endExclusive - it.start == 18 })
        assertEquals("NLC-NARRATIVE-01", questions[0].id)
        assertEquals("NLC-FLEXIBILITY-03", questions[35].id)
        assertEquals("NLC-ROUTINE-01", questions[36].id)
        assertEquals("NLC-ACHIEVEMENT-03", questions[71].id)
        assertEquals("NLC-VALUE_CONSISTENCY-01", questions[72].id)
        assertEquals("NLC-SELF_CORRECTION-03", questions.last().id)
        assertNull(NbtiLifeContextBank.blockFor(-1))
        assertNull(NbtiLifeContextBank.blockFor(questions.size))
    }

    @Test fun newPairsIndependentlyChangeOnlyTheirTargetSections() {
        val pairs = listOf(
            Triple(Facet.ROUTINE, Facet.NOVELTY, 0),
            Triple(Facet.HELP_OFFER, Facet.HELP_SEEK, 2),
            Triple(Facet.SOCIAL_START, Facet.CLOSE_DISCLOSURE, 3),
            Triple(Facet.TASK_START, Facet.FOLLOW_THROUGH, 4),
            Triple(Facet.EVENT_REVISIT, Facet.REPAIR, 5),
            Triple(Facet.AUTONOMY, Facet.ACHIEVEMENT, 6)
        )
        val baseline = generate()
        for ((a,b,index) in pairs) {
            val mixed = fixture(a to 3, b to 2).toMutableMap()
            mixed[questions.first { it.facet == a }.id] = 0
            val profiles = listOf(fixture(a to 3,b to 3), fixture(a to 3,b to 0),
                fixture(a to 0,b to 3), fixture(a to 0,b to 0), mixed)
            val variant = profiles.map { input ->
                    val result = generate(input)
                    assertEquals(baseline[0].paragraphs.first(), result[0].paragraphs.first())
                    val portraitAlsoChanges = a == Facet.SOCIAL_START || a == Facet.TASK_START
                    for (other in baseline.indices.filter { it != index && !(it == 0 && portraitAlsoChanges) }) assertEquals(baseline[other], result[other])
                    assertNotEquals(baseline[index].body, result[index].body)
                    val actual = result[index].body
                    assertTrue(actual.contains(a.label + " "))
                    assertTrue(actual.contains(b.label + " "))
                    actual
                }
            assertEquals(5, variant.distinct().size)
            assertEquals(baseline, generate(fixture(a to 3)))
            assertEquals(baseline, generate(fixture(b to 0)))
        }
    }

    @Test fun motivationAndExecutionCrossEvidenceUsesMeasuredBehavior() {
        val freeButLate = fixture(Facet.AUTONOMY to 3, Facet.ACHIEVEMENT to 1,
            Facet.TASK_START to 0, Facet.FOLLOW_THROUGH to 3)
        val results = generate(freeButLate)
        assertTrue(results[6].body.contains("하고 싶은 마음이 생기는 것과 실제 시작하는 시점"))
        assertTrue(results[4].body.contains("예정한 시점에 일을 시작하는 빈도는 낮지만"))
        assertTrue(results[0].body.contains("일에 손을 대는 시점은 예정과 달라질 수 있지만"))
        assertFalse(results[0].body.contains("새로운 과제의 큰 방향을 잡은 뒤 실제로 시작하며"))
        assertFalse(generate(fixture(Facet.AUTONOMY to 3, Facet.ACHIEVEMENT to 1))[6].body.contains("실제 시작하는 시점"))
    }

    @Test fun v3PairsProduceFiveDifferentDirectionsAndDoNotInventMissingEvidence() {
        val pairs = listOf(
            Triple(Facet.VALUE_CONSISTENCY, Facet.VALUE_REASSESS, 0),
            Triple(Facet.TRUST_GRANT, Facet.TRUST_CHECK, 2),
            Triple(Facet.SHARED_TIME, Facet.PRIVATE_TIME, 3),
            Triple(Facet.PROMISE_TRACK, Facet.PROMISE_UPDATE, 4),
            Triple(Facet.PRESSURE_PLAN, Facet.PRESSURE_PAUSE, 5),
            Triple(Facet.SELF_RECOGNITION, Facet.SELF_CORRECTION, 6)
        )
        val baseline = generate()
        for ((a,b,index) in pairs) {
            val mixed = fixture(a to 3, b to 2).toMutableMap()
            mixed[questions.first { it.facet == a }.id] = 0
            val inputs = listOf(fixture(a to 3,b to 3), fixture(a to 3,b to 0),
                fixture(a to 0,b to 3), fixture(a to 0,b to 0), mixed)
            val bodies = inputs.map { input ->
                val actual = generate(input)
                assertEquals(baseline[0].paragraphs.first(), actual[0].paragraphs.first())
                for (other in baseline.indices.filter { it != index }) assertEquals(baseline[other], actual[other])
                assertTrue(actual[index].body.contains(a.label + " "))
                assertTrue(actual[index].body.contains(b.label + " "))
                assertNotEquals(baseline[index], actual[index])
                actual[index].body
            }
            assertEquals(5, bodies.distinct().size)
            assertTrue(bodies.last().contains("상황에 따른 차이"))
            assertEquals(baseline, generate(fixture(a to 3)))
            assertEquals(baseline, generate(fixture(b to 0)))
            val unknown = fixture(a to 3,b to 3).toMutableMap()
            unknown[questions.first { it.facet == b }.id] = null
            assertEquals(baseline, generate(unknown))
        }
    }

    @Test fun v3SelfEvaluationAndMotivationSynthesisKeepsExistingEvidence() {
        val motivation = fixture(Facet.AUTONOMY to 1, Facet.ACHIEVEMENT to 3)
        val self = fixture(Facet.SELF_RECOGNITION to 0, Facet.SELF_CORRECTION to 3)
        val without = generate(motivation)
        val with = generate(motivation + self)
        assertEquals(without.take(6), with.take(6))
        assertTrue(with[6].body.contains("진척과 완료에서 얻는 동기 100%"))
        assertTrue(with[6].body.contains("자신의 잘한 점 알아차리기 0%"))
        assertTrue(with[6].body.contains("눈에 보이는 진척에서 의욕을 얻는 모습과 자신의 잘한 점을 알아차리는 행동 사이에 차이가 있습니다."))
        assertFalse(generate(self)[6].body.contains("눈에 보이는 진척에서"))
    }

    @Test fun v3TrustAndEarlierRelationshipEvidenceBothRemainVisible() {
        val prior = fixture(Facet.CONSIDERATION to 3, Facet.ASSERTION to 0, Facet.HELP_OFFER to 3, Facet.HELP_SEEK to 0)
        val added = fixture(Facet.TRUST_GRANT to 3, Facet.TRUST_CHECK to 3)
        val oldText = generate(prior)[2].body
        val newText = generate(prior + added)[2].body
        assertTrue(newText.startsWith(oldText))
        assertTrue(newText.contains("작은 신뢰 먼저 건네기 100%"))
        assertTrue(newText.contains("신뢰의 근거 확인하기 100%"))
    }

    @Test fun partialLaterDataDoesNotReplaceQuestionFiveMainAnswer() {
        val baseline = generate()[4]
        val execution = fixture(Facet.TASK_START to 3, Facet.FOLLOW_THROUGH to 0)
        val promise = fixture(Facet.PROMISE_TRACK to 3, Facet.PROMISE_UPDATE to 0)
        for (answers in listOf(execution, promise, execution + promise)) {
            val row = generate(answers)[4]
            assertEquals(baseline.paragraphs.first(), row.paragraphs.first())
            assertTrue(row.body.contains("행동 속도"))
        }
        val core = fixture(Facet.DELIBERATION to 3, Facet.TRIAL to 0)
        val direct = generate(core)[4]
        val with = generate(core + execution + promise)[4]
        assertEquals(direct.paragraphs.first(), with.paragraphs.first())
        assertTrue(with.body.contains("사전 숙고 행동 100%"))
        assertTrue(with.body.contains("계획한 일 시작 100%"))
        assertTrue(with.body.contains("다른 사람과의 약속 챙기기 100%"))
    }

    @Test fun questionSixKeepsDirectHiddenInsightWhenLaterContextIsAvailable() {
        val core = fixture(Facet.FEELING to 3, Facet.EXPRESSION to 0)
        val follow = fixture(Facet.EVENT_REVISIT to 3, Facet.REPAIR to 0,
            Facet.PRESSURE_PLAN to 3, Facet.PRESSURE_PAUSE to 0)
        val direct = generate(core)[5]
        val with = generate(core + follow)[5]
        assertEquals(direct.paragraphs.first(), with.paragraphs.first())
        assertEquals(5, with.paragraphs.size)
        assertTrue(direct.paragraphs.first().contains("겉으로 보이는 것보다"))
        assertTrue(direct.paragraphs.take(2).none { it.contains("%") })
        assertTrue(direct.paragraphs.last().contains("감정 체감 강도 100%"))
        assertTrue(with.paragraphs[3].indexOf("지나간 갈등 돌아보기") > with.paragraphs[3].indexOf("당신은"))
        assertTrue(with.paragraphs[4].indexOf("부담을 작은 과제로 나누기") > with.paragraphs[4].indexOf("당신은"))
        assertTrue(with.body.contains("감정 체감 강도 100%"))
        assertTrue(with.body.contains("지나간 갈등 돌아보기 100%"))
        assertTrue(with.body.contains("부담을 작은 과제로 나누기 100%"))
        assertFalse(with.body.contains("일정을 준비할 때와 변화에 대응할 때"))
    }

    @Test fun exportV3ContextCounterfactualSample() {
        val profile = fixture(
            Facet.NARRATIVE to 3, Facet.MEANING to 2, Facet.INTEREST to 3,
            Facet.CONSIDERATION to 3, Facet.ASSERTION to 1, Facet.RECOVERY to 3,
            Facet.ADAPTATION to 2, Facet.DELIBERATION to 3, Facet.TRIAL to 0,
            Facet.FEELING to 3, Facet.EXPRESSION to 1, Facet.FLEXIBILITY to 3,
            Facet.ROUTINE to 1, Facet.NOVELTY to 3, Facet.HELP_OFFER to 3, Facet.HELP_SEEK to 0,
            Facet.SOCIAL_START to 0, Facet.CLOSE_DISCLOSURE to 3, Facet.TASK_START to 0,
            Facet.FOLLOW_THROUGH to 3, Facet.EVENT_REVISIT to 3, Facet.REPAIR to 0,
            Facet.AUTONOMY to 3, Facet.ACHIEVEMENT to 1,
            Facet.VALUE_CONSISTENCY to 3, Facet.VALUE_REASSESS to 2,
            Facet.TRUST_GRANT to 0, Facet.TRUST_CHECK to 3,
            Facet.SHARED_TIME to 3, Facet.PRIVATE_TIME to 3,
            Facet.PRESSURE_PLAN to 3, Facet.PRESSURE_PAUSE to 0,
            Facet.PROMISE_TRACK to 3, Facet.PROMISE_UPDATE to 0,
            Facet.SELF_RECOGNITION to 0, Facet.SELF_CORRECTION to 3
        )
        val opposite = profile.mapValues { (_, v) -> v?.let { 3 - it } }
        val encoder = java.util.Base64.getEncoder()
        listOf("LIFE_V3" to generate(profile), "LIFE_V3_COUNTER" to generate(opposite)).forEach { (kind, rows) ->
            rows.forEachIndexed { index, row ->
                row.paragraphs.forEachIndexed { paragraph, body ->
                    val encoded = encoder.encodeToString(body.toByteArray(Charsets.UTF_8))
                    println("NBTI_AUDIT_V1|$kind|${index + 1}|${paragraph + 1}|$encoded")
                }
            }
        }
    }

    @Test fun exportV2FullContextCounterfactualSample() {
        val profile = fixture(
            Facet.NARRATIVE to 3, Facet.MEANING to 2, Facet.INTEREST to 3,
            Facet.CONSIDERATION to 3, Facet.ASSERTION to 1, Facet.RECOVERY to 3,
            Facet.ADAPTATION to 2, Facet.DELIBERATION to 3, Facet.TRIAL to 0,
            Facet.FEELING to 3, Facet.EXPRESSION to 1, Facet.FLEXIBILITY to 3,
            Facet.ROUTINE to 1, Facet.NOVELTY to 3, Facet.HELP_OFFER to 3, Facet.HELP_SEEK to 0,
            Facet.SOCIAL_START to 0, Facet.CLOSE_DISCLOSURE to 3,
            Facet.TASK_START to 0, Facet.FOLLOW_THROUGH to 3, Facet.EVENT_REVISIT to 3,
            Facet.REPAIR to 0, Facet.AUTONOMY to 3, Facet.ACHIEVEMENT to 1
        )
        val opposite = profile.mapValues { (_, v) -> v?.let { 3 - it } }
        val encoder = java.util.Base64.getEncoder()
        listOf("LIFE_V2" to generate(profile), "LIFE_V2_COUNTER" to generate(opposite)).forEach { (kind, rows) ->
            rows.forEachIndexed { index, row ->
                row.paragraphs.forEachIndexed { paragraph, body ->
                    val encoded = encoder.encodeToString(body.toByteArray(Charsets.UTF_8))
                    println("NBTI_AUDIT_V1|$kind|${index + 1}|${paragraph + 1}|$encoded")
                }
            }
        }
    }

    @Test fun exportLifeContextCounterfactualSample() {
        val profile = fixture(
            Facet.NARRATIVE to 3, Facet.MEANING to 2, Facet.INTEREST to 3,
            Facet.CONSIDERATION to 3, Facet.ASSERTION to 1,
            Facet.RECOVERY to 3, Facet.ADAPTATION to 2,
            Facet.DELIBERATION to 3, Facet.TRIAL to 0, Facet.FEELING to 3, Facet.EXPRESSION to 1,
            Facet.FLEXIBILITY to 3
        )
        val opposite = profile.mapValues { (_, v) -> v?.let { 3 - it } }
        val encoder = java.util.Base64.getEncoder()
        listOf("LIFE" to generate(profile), "LIFE_COUNTER" to generate(opposite)).forEach { (kind, rows) ->
            rows.forEachIndexed { index, row ->
                row.paragraphs.forEachIndexed { paragraph, text ->
                    val encoded = encoder.encodeToString(text.toByteArray(Charsets.UTF_8))
                    println("NBTI_AUDIT_V1|$kind|${index + 1}|${paragraph + 1}|$encoded")
                }
            }
        }
    }
}
