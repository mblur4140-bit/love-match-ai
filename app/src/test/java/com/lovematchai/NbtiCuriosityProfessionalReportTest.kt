// App page: N/A — 테스트검사(137) NBTI 개인화 리포트 검증
package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NbtiCuriosityProfessionalReportTest {
    private val bank = OneStageQuestionBank.questions(OneStageTestId.NBTI)
    private val domains = bank.associate { it.id to it.domain }
    private fun signals(ei: Double, sn: Double, tf: Double, jp: Double): Map<String, Double> =
        bank.associate { q ->
            q.id to when (q.domain) { "EI" -> ei; "SN" -> sn; "TF" -> tf; else -> jp }
        }

    private fun archive(scores: Map<String, Double>): ArchivedAssessmentReport {
        val evidence = bank.map { q ->
            val v = scores.getValue(q.id)
            val choice = q.choices.first { it.signal.toDouble() == v }
            ArchivedAnswerEvidence(
                questionId = q.id, domain = q.domain, prompt = q.prompt,
                selectedTexts = listOf(choice.text), selectedScores = listOf(v), interpretedScore = v,
                metric = EvidenceMetric.DIRECTIONAL_PREFERENCE.name, meaning = "PREFERENCE",
                timeframe = "평소", facetId = q.domain, facetLabel = q.domain,
                contextTags = emptyList(), semanticTags = emptyList(), polarity = "UNASSESSED",
                evidenceWeight = 1.0, safetyConcern = false
            )
        }
        return ArchivedAssessmentReport(
            id = "fixture", route = 114, title = "NBTI", art = "nbti", createdAt = 0L,
            answered = bank.size, total = bank.size, preview = false, sample = false,
            generalHeading = "", generalText = "", professionalHeading = "", professionalText = "",
            sections = emptyList(), disclaimer = "", answerEvidence = evidence
        )
    }

    @Test fun productionGeneralAndProfessionalUseOnlyNewVerifiedNarratives() {
        val record = archive(signals(1.0, 1.0, 1.0, 1.0)).copy(generalText = "OBSOLETE_GENERAL", professionalText = "OBSOLETE_PRO")
        val general = requireNotNull(ActiveAssessmentReports.items(record, false))
        val professional = requireNotNull(ActiveAssessmentReports.items(record, true))
        assertEquals(6, general.size)
        assertEquals(7, professional.size)
        assertEquals(professional.take(6).map { it.paragraphs.take(1) }, general.map { it.paragraphs })
        assertTrue(!assessmentReportPlainText(record, false).contains("OBSOLETE_"))
        assertTrue(!assessmentReportPlainText(record, true).contains("OBSOLETE_"))
    }

    @Test fun generatesSevenSectionsFromRealBankScoresAndDisplaysNearestDifferentType() {
        val scores = signals(-2.0, -2.0, -2.0, -1.0)
        val output = requireNotNull(NbtiCuriosityProfessionalReport.generate(archive(scores)))
        assertEquals(CuriosityReportCatalog.area(114)!!.questions.map { it.id } + listOf(null),
            output.map { it.questionId })
        assertTrue(output[0].body.startsWith("당신의 대표 유형은 INFP"))
        assertTrue(output[1].body.contains("INFJ"))
        assertTrue(output[1].body.contains("판단(J) 25%, 인식(P) 75%"))
        assertTrue(output[1].body.contains("스트레스"))
        assertTrue(output[2].body.contains("타인의 평가 자체를 조사한 점수는 아닙니다"))
        assertTrue(output[4].body.contains("행동 속도"))
        assertTrue(output.all { it.paragraphs.isNotEmpty() && it.paragraphs.all(String::isNotBlank) })
        assertTrue(output.first().body.contains("작은 영화관"))
        assertTrue(output.first().body.contains("친구가 고민"))
        assertTrue(output.first().body.contains("새로운 과제"))
        assertTrue(output.none { item ->
            CuriosityProfessionalReportGoals.forRoute(114).any { it.body == item.body }
        })
    }

    @Test fun questionTwoComparesEachClosestAxisWithMeasuredCommonPreferencesAndDifferentScenes() {
        data class Fixture(val values: List<Double>, val other: String, val axisLabel: String,
            val shared: String, val difference: String, val scene: String)
        val cases = listOf(
            Fixture(listOf(-0.4,-1.0,-1.0,-1.0), "ENFP", "외향(E) 40%, 내향(I) 60%",
                "직관(N) 75% · 감정(F) 75% · 인식(P) 75%", "에너지를 얻는 방식", "익숙한 동료"),
            Fixture(listOf(-1.0,-0.4,-1.0,-1.0), "ISFP", "감각(S) 40%, 직관(N) 60%",
                "내향(I) 75% · 감정(F) 75% · 인식(P) 75%", "정보를 받아들이는 방식", "새 프로젝트"),
            Fixture(listOf(-1.0,-1.0,-0.4,-1.0), "INTP", "사고(T) 40%, 감정(F) 60%",
                "내향(I) 75% · 직관(N) 75% · 인식(P) 75%", "무엇을 먼저 고려하느냐", "업무의 분담"),
            Fixture(listOf(-1.0,-1.0,-1.0,-0.4), "INFJ", "판단(J) 40%, 인식(P) 60%",
                "내향(I) 75% · 직관(N) 75% · 감정(F) 75%", "일정을 다루는 방식", "쉬는 날의 나들이")
        )
        cases.forEach { f ->
            val (e,s,t,j) = f.values
            val row = requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(signals(e,s,t,j), domains))[1]
            // Evidence and scene order matter; additional useful paragraphs are welcome.
            assertTrue(row.paragraphs.size >= 3)
            assertTrue(row.paragraphs[0].contains("INFP 유형이 현재 대표"))
            assertTrue(row.paragraphs[0].contains(f.other))
            assertTrue(row.paragraphs[0].contains(f.axisLabel))
            assertTrue(row.paragraphs[0].contains("차이 20%p"))
            assertTrue(row.paragraphs[0].contains(f.shared))
            assertTrue(row.paragraphs[0].contains(f.difference))
            assertTrue(row.paragraphs[1].contains(f.scene))
            assertTrue(row.paragraphs[2].contains("글자가 바뀔 수 있습니다"))
            listOf("직업", "관계", "생활환경", "스트레스", "피로", "기분").forEach {
                assertTrue(row.paragraphs[2].contains(it))
            }
        }
    }

    @Test fun questionTwoDistinguishesStrongGapsCentralAxesAndTiedAlternatives() {
        fun row(e: Double,s: Double,t: Double,j: Double) =
            requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(signals(e,s,t,j), domains))[1]
        val strong = row(-2.0,-2.0,-2.0,-1.0)
        assertTrue(strong.body.contains("차이 50%p"))
        assertTrue(strong.body.contains("현재 선호 차이는 상당합니다"))
        assertFalse(strong.body.contains("현재는 양쪽 선호의 차이가 작아"))
        val positive = row(1.0,1.0,1.0,0.4)
        assertTrue(positive.body.contains("ESTJ 유형이 현재 대표"))
        assertTrue(positive.body.contains("ESTP"))
        assertTrue(positive.body.contains("판단(J) 60%, 인식(P) 40%"))
        val tied = row(-0.4,-1.0,-1.0,-0.4)
        assertTrue(tied.body.contains("ENFP · INFJ"))
        assertTrue(tied.body.contains("두 번째 후보를 하나로 정할 근거가 없습니다"))
        assertTrue(tied.body.contains("직관(N) 75% · 감정(F) 75%"))
        val balanced = row(-1.0,-1.0,-1.0,0.0)
        assertTrue(balanced.body.contains("INFJ와 INFP"))
        assertTrue(balanced.body.contains("차이 0%p"))
        assertFalse(balanced.body.contains("현재 대표"))
        val multiple = row(0.0,-1.0,-1.0,0.0)
        assertTrue(multiple.body.contains("중앙에 가까운 축이 2개"))
        assertTrue(multiple.body.contains("두 유형만 골라낼 근거가 충분하지 않습니다"))
        assertTrue(multiple.body.contains("직관(N) 75% · 감정(F) 75%"))
        assertFalse(multiple.body.contains("현재 대표"))
    }

    @Test fun sameFourLettersWithDifferentContextSignalsProduceDifferentInsight() {
        val base = signals(-1.0, -1.0, -1.0, -1.0).toMutableMap()
        val alternate = base.toMutableMap()
        // Six social and private situations go in opposite directions; total EI unchanged.
        for (id in listOf("NBTI-01", "NBTI-04", "NBTI-08")) alternate[id] = 0.0
        for (id in listOf("NBTI-03", "NBTI-13", "NBTI-16")) alternate[id] = -2.0
        val first = requireNotNull(NbtiCuriosityProfessionalReport.generate(archive(base)))
        val second = requireNotNull(NbtiCuriosityProfessionalReport.generate(archive(alternate)))
        assertTrue(first[0].body.startsWith("당신의 대표 유형은 INFP"))
        assertTrue(second[0].body.startsWith("당신의 대표 유형은 INFP"))
        assertEquals(first[0].body, second[0].body)
        assertNotEquals(first[3].body, second[3].body)
        // Q6 must no longer recycle Q4's social/private contrast.
        assertEquals(first[5].body, second[5].body)
        assertTrue(second[3].body.contains("외향적 선택이 더 많이"))
    }

    @Test fun equalTypeAndAxisTotalsStillRespondToLocalLifeContext() {
        val base = signals(-1.0, -1.0, -1.0, -1.0)
        val alternate = base.toMutableMap()
        // Change two storytelling situations from -1 to +1; offset in four other SN questions.
        for (id in listOf("NBTI-23", "NBTI-25")) alternate[id] = 1.0
        for (id in listOf("NBTI-21", "NBTI-22", "NBTI-24", "NBTI-26")) alternate[id] = -2.0
        val first = requireNotNull(NbtiCuriosityProfessionalReport.generate(archive(base))).first()
        val second = requireNotNull(NbtiCuriosityProfessionalReport.generate(archive(alternate))).first()
        assertEquals(first.paragraphs[0], second.paragraphs[0])
        assertNotEquals(first.paragraphs[1], second.paragraphs[1])
        assertTrue(first.paragraphs[1].contains("작은 영화관"))
        assertFalse(second.paragraphs[1].contains("작은 영화관"))
        assertEquals(first.paragraphs[2], second.paragraphs[2])
    }

    @Test fun questionFiveDistinguishesPlanningActingAndWaitingOnTheOriginalChoiceWording() {
        fun row(jp: Double) = requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(
            signals(-1.0, -1.0, -1.0, jp), domains))[4].body
        val plan = row(1.0)
        val action = row(-1.0)
        val wait = row(-2.0)
        val situational = row(0.0)
        assertTrue(plan.startsWith("당신은 일을 시작하기 전에 목표와 순서를 정하는"))
        assertTrue(plan.contains("미리 순서 정하기 7개"))
        assertTrue(action.startsWith("당신은 큰 방향을 잡은 뒤 진행하면서"))
        assertTrue(action.contains("진행 중 조정 7개"))
        assertTrue(wait.startsWith("당신은 결정을 서두르기보다 필요한 정보가 더 들어올 때까지"))
        assertTrue(wait.contains("추가 정보 기다리기 7개"))
        assertTrue(wait.contains("진행 중 조정 0개"))
        assertTrue(situational.contains("상황별 선택 7개"))
        assertEquals(4, listOf(plan,action,wait,situational).distinct().size)
        assertTrue(listOf(plan,action,wait,situational).all { it.contains("행동 속도") })
    }

    @Test fun questionFiveMixedScenesNeverDescribeAChoiceWithZeroEvidence() {
        val scores = signals(-1.0, -1.0, -1.0, 0.0).toMutableMap()
        listOf(61,65,70).forEach { scores["NBTI-$it"] = 1.0 }
        listOf(69,78).forEach { scores["NBTI-$it"] = -1.0 }
        val row = requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(scores, domains))[4]
        assertTrue(row.paragraphs.first().contains("추가 정보 기다리기 0개"))
        assertTrue(row.paragraphs[1].contains("목표와 순서를 먼저"))
        assertTrue(row.paragraphs[1].contains("진행하면서 세부 방법"))
        assertFalse(row.paragraphs[1].contains("기다"))
        val balanced = requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(
            signals(-1.0,-1.0,-1.0,0.0), domains))[4]
        assertFalse(balanced.paragraphs[1].contains("다른 일은 진행하면서"))
        assertFalse(balanced.paragraphs[1].contains("기다"))
        assertTrue(balanced.paragraphs[1].contains("일의 성격에 맞춰"))
    }

    @Test fun questionSixUsesIndependentInformationAndDecisionContextContrastNotQ4OrQ5() {
        val base = signals(-1.0, -1.0, -1.0, -1.0)
        fun rows(scores: Map<String,Double>) = requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(scores, domains))
        val original = rows(base)
        val otherJp = rows(signals(-1.0, -1.0, -1.0, 1.0))
        assertNotEquals(original[4], otherJp[4])
        assertEquals(original[5], otherJp[5])

        val snScene = base.toMutableMap()
        listOf(21,24,31,34).forEach { snScene["NBTI-$it"] = 1.0 }
        listOf(22,26,27,29,30,33,35,36).forEach { snScene["NBTI-$it"] = -2.0 }
        val infoRows = rows(snScene)
        assertEquals(original[0].paragraphs.first(), infoRows[0].paragraphs.first())
        assertEquals(original[4], infoRows[4])
        assertNotEquals(original[5], infoRows[5])
        assertTrue(infoRows[5].paragraphs[0].contains("이야기나 경험을 돌아볼 때"))
        assertTrue(infoRows[5].paragraphs[2].contains("새 도구·길 찾기에서 75%, 이야기·기억에서 25%"))

        val tfScene = base.toMutableMap()
        listOf(44,46,47).forEach { tfScene["NBTI-$it"] = 1.0 }
        listOf(41,43,45,48,49,53).forEach { tfScene["NBTI-$it"] = -2.0 }
        val judgementRows = rows(tfScene)
        assertEquals(original[0].paragraphs.first(), judgementRows[0].paragraphs.first())
        assertNotEquals(original[5], judgementRows[5])
        assertTrue(judgementRows[5].paragraphs[0].contains("가까운 사람의 사정이 걸린 일"))
        assertFalse(judgementRows[5].body.contains("일정을 준비할 때와 변화에 대응할 때"))
    }

    @Test fun questionSixStartsWithPlainLanguageAndPlacesMeasuredEvidenceAfterTheLifeScene() {
        fun row(s: Double, t: Double) = requireNotNull(
            NbtiCuriosityProfessionalReport.fromVerifiedSignals(signals(-1.0,s,t,-1.0), domains))[5]
        val intuitive = row(-1.0,0.0)
        assertTrue(intuitive.paragraphs[0].contains("의미나 새로운 가능성"))
        assertTrue(intuitive.paragraphs[1].contains("영화를 볼 때"))
        assertTrue(intuitive.paragraphs[2].contains("직관 N)은 75%"))
        val concrete = row(1.0,0.0)
        assertTrue(concrete.paragraphs[0].contains("확인할 수 있는 사실"))
        assertTrue(concrete.paragraphs[2].contains("감각 S)은"))
        val principle = row(0.0,1.0)
        assertTrue(principle.paragraphs[0].contains("합리적이고 공평한지"))
        assertTrue(principle.paragraphs[2].contains("사고 T)은 공동 결정에서 75%"))
        val relation = row(0.0,-1.0)
        assertTrue(relation.paragraphs[0].contains("사람들에게 어떤 영향을"))
        assertTrue(relation.paragraphs[2].contains("감정 F)은 공동 결정에서 75%"))
        val centered = row(0.0,0.0)
        assertTrue(centered.paragraphs[2].contains("50%"))
        assertTrue(centered.paragraphs[0].contains("뚜렷하지 않습니다"))
        val reverseSn = signals(-1.0,0.0,0.0,-1.0).toMutableMap()
        listOf(21,24,31,34).forEach { reverseSn["NBTI-$it"] = -1.0 }
        listOf(23,25,28,32).forEach { reverseSn["NBTI-$it"] = 1.0 }
        val reverseInfo = requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(reverseSn, domains))[5]
        assertTrue(reverseInfo.paragraphs[0].contains("새로운 물건이나 방법"))
        assertTrue(reverseInfo.paragraphs[2].contains("새 도구·길 찾기에서 25%, 이야기·기억에서 75%"))
        val reverseTf = signals(-1.0,0.0,0.0,-1.0).toMutableMap()
        listOf(44,46,47,52,54,58).forEach { reverseTf["NBTI-$it"] = -1.0 }
        listOf(42,50,51,55,59,60).forEach { reverseTf["NBTI-$it"] = 1.0 }
        val reverseJudgement = requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(reverseTf, domains))[5]
        assertTrue(reverseJudgement.paragraphs[0].contains("오히려 분명한 기준"))
        assertTrue(reverseJudgement.paragraphs[2].contains("공동 결정에서 25%, 가까운 관계의 판단에서 75%"))
        listOf(intuitive, concrete, principle, relation, centered, reverseInfo, reverseJudgement).forEach {
            // Keep the plain opening and life scene before percentages, not a fixed total length.
            assertTrue(it.paragraphs.size >= 3)
            assertTrue(it.paragraphs.take(2).none { paragraph -> paragraph.contains("%") })
            assertTrue(it.paragraphs.drop(2).any { paragraph -> paragraph.contains("%") })
        }
    }

    @Test fun supportsAllSixteenTypesAndDoesNotInventTiedOrBalancedResults() {
        for (e in listOf(-1.0, 1.0)) for (s in listOf(-1.0, 1.0))
            for (t in listOf(-1.0, 1.0)) for (j in listOf(-1.0, 1.0)) {
                val expected = listOf(if (e > 0) "E" else "I", if (s > 0) "S" else "N",
                    if (t > 0) "T" else "F", if (j > 0) "J" else "P").joinToString("")
                val rows = requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(signals(e, s, t, j), domains))
                assertTrue(rows[0].body.startsWith("당신의 대표 유형은 $expected"))
                assertTrue(rows[1].body.contains("두 번째 후보를 하나로 정할 근거가 없습니다"))
            }
        val oneBalanced = requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(signals(-1.0, -1.0, -1.0, 0.0), domains))
        assertTrue(oneBalanced[0].body.contains("INF?"))
        assertTrue(oneBalanced[1].body.contains("INFJ와 INFP"))
        val allBalanced = requireNotNull(NbtiCuriosityProfessionalReport.fromVerifiedSignals(signals(0.0, 0.0, 0.0, 0.0), domains))
        assertFalse(allBalanced[0].body.contains("대표 유형은"))
        assertTrue(allBalanced[1].body.contains("두 유형만 골라낼 근거가 충분하지 않습니다"))
    }

    @Test fun rejectsMissingDuplicateOldAndFictionalArchiveEvidence() {
        val report = archive(signals(-1.0, -1.0, -1.0, -1.0))
        assertNotNull(NbtiCuriosityProfessionalReport.generate(report))
        assertNull(NbtiCuriosityProfessionalReport.generate(report.copy(sample = true)))
        assertNull(NbtiCuriosityProfessionalReport.generate(report.copy(preview = true)))
        assertNull(NbtiCuriosityProfessionalReport.generate(report.copy(route = 115)))
        assertNull(NbtiCuriosityProfessionalReport.generate(report.copy(answerEvidence = emptyList())))
        assertNull(NbtiCuriosityProfessionalReport.generate(report.copy(answerEvidence =
            report.answerEvidence.dropLast(1) + report.answerEvidence.first())))
        assertNull(NbtiCuriosityProfessionalReport.generate(report.copy(answerEvidence =
            listOf(report.answerEvidence.first().copy(prompt = "old version")) + report.answerEvidence.drop(1))))
        assertNull(NbtiCuriosityProfessionalReport.generate(report.copy(answerEvidence =
            listOf(report.answerEvidence.first().copy(interpretedScore = 2.0)) + report.answerEvidence.drop(1))))
    }

    @Test fun supplementalAnswersNeverBypassArchiveVerificationOrChangeTheType() {
        val report = archive(signals(-1.0, -1.0, -1.0, 0.0))
        val life = NbtiLifeContextBank.questions.associate { it.id to 3 }
        val original = requireNotNull(NbtiCuriosityProfessionalReport.generate(report))
        val enriched = requireNotNull(NbtiCuriosityProfessionalReport.generate(report, life))
        assertEquals(original[0].paragraphs.first(), enriched[0].paragraphs.first())
        assertNotEquals(original[4].body, enriched[4].body)
        assertNull(NbtiCuriosityProfessionalReport.generate(report.copy(sample = true), life))
        assertNull(NbtiCuriosityProfessionalReport.generate(report.copy(answerEvidence = emptyList()), life))
    }

    /** Extract the exact texts from the same generator used by the route-137 screen. */
    @Test fun exportProfessionalComparisonFixture() {
        val profile = signals(-1.0, -1.0, -1.0, 0.0).toMutableMap()
        fun set(ids: List<Int>, value: Double) {
            ids.forEach { number ->
                profile["NBTI-${number.toString().padStart(2, '0')}"] = value
            }
        }
        // Synthetic, valid current-bank scores. Context differences are intentional.
        set(listOf(1, 4, 8), 0.0)
        set(listOf(3, 13, 16, 17, 20), -2.0)
        set(listOf(21, 22), 0.0)
        set(listOf(42, 44, 45, 46, 47, 48, 50, 52), 0.0)
        set(listOf(61, 65, 67, 68, 70), 1.0)
        set(listOf(62, 63), -2.0)
        set(listOf(64, 69, 73, 76, 77, 78, 80), -1.0)

        val actual = requireNotNull(NbtiCuriosityProfessionalReport.generate(archive(profile)))
        val goals = CuriosityProfessionalReportGoals.forRoute(114)
        assertEquals(7, actual.size)
        assertEquals(actual.map { it.questionId }, goals.map { it.questionId })
        assertTrue(actual.first().body.startsWith("당신의 대표 유형은 INFP"))
        assertTrue(actual[1].body.contains("INFJ"))
        val encoder = java.util.Base64.getEncoder()
        fun emit(kind: String, index: Int, paragraph: Int, body: String) {
            val encoded = encoder.encodeToString(body.toByteArray(Charsets.UTF_8))
            println("NBTI_AUDIT_V1|$kind|$index|$paragraph|$encoded")
        }
        actual.forEachIndexed { index, item ->
            item.paragraphs.forEachIndexed { paragraph, body ->
                emit("ACTUAL", index + 1, paragraph + 1, body)
            }
            goals[index].body.split("\n\n").forEachIndexed { paragraph, body ->
                emit("GOAL", index + 1, paragraph + 1, body)
            }
        }
    }

    @Test fun exportHighLowMixedProfilesForCrossReview() {
        val profiles = listOf(
            "HIGH" to signals(1.0, 1.0, 1.0, 1.0),
            "LOW" to signals(-1.0, -1.0, -1.0, -1.0),
            "MIXED" to signals(1.0, -1.0, 1.0, -1.0)
        )
        val outputs = profiles.map { (_, scores) ->
            requireNotNull(NbtiCuriosityProfessionalReport.generate(archive(scores))).map { it.paragraphs.joinToString("\n") }
        }
        assertEquals(3, outputs.distinct().size)
        val encoder = java.util.Base64.getEncoder()
        profiles.forEach { (kind, scores) ->
            val rows = requireNotNull(NbtiCuriosityProfessionalReport.generate(archive(scores)))
            rows.forEachIndexed { index, item ->
                item.paragraphs.forEachIndexed { paragraph, body ->
                    val encoded = encoder.encodeToString(body.toByteArray(Charsets.UTF_8))
                    println("NBTI_AUDIT_V1|${kind}|${index+1}|${paragraph+1}|$encoded")
                }
            }
        }
    }
}
