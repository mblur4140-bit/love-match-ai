package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import java.security.MessageDigest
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
        assertTrue(reports.all { it.isPairReport })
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
            assertEquals(ProfessionalReportKind.PAIR_COMPATIBILITY, report.kind)
            assertTrue(report.sections.isNotEmpty())
            assertTrue(report.sections.all { it.evidence.contains("첫 번째 응답 경향") })
            assertTrue(report.weeklyPractice.isNotEmpty())
            assertTrue(report.limitations.contains("숨은 의도"))
            assertTrue(report.firstPersonStrengths.isNotEmpty())
            assertTrue(report.secondPersonStrengths.isNotEmpty())
            assertTrue(report.firstPersonGrowthAreas.isNotEmpty())
            assertTrue(report.secondPersonGrowthAreas.isNotEmpty())
            assertTrue(report.mutualDynamics.isNotEmpty())
        }
    }

    @Test
    fun pairReportWithSparseResponsesDoesNotInventRelationshipPatterns() {
        val sparseQuestions = LoveDnaEngine.questionsForDepth(2)
            .groupBy { it.dimensionId }
            .values.mapNotNull { it.firstOrNull() }
        val first = LoveDnaEngine.buildReport(
            2, sparseQuestions.map { LoveAnswer(it.id, 2) }, sparseQuestions
        )
        val second = LoveDnaEngine.buildReport(
            2, sparseQuestions.map { LoveAnswer(it.id, 4) }, sparseQuestions
        )
        val compatibility = RelationshipCompatibilityEngine.analyze(
            first, second, RelationshipContext.ROMANTIC
        )
        val report = ProfessionalRelationshipReportEngine.create(
            compatibility, first, second, RelationshipCoachEngine.create(first, second)
        )

        assertEquals("추가 응답이 필요한 이유", report.sections.first().title)
        assertTrue(report.sharedStrengths.isEmpty())
        assertTrue(report.adjustmentPoints.isEmpty())
        assertTrue(report.firstPersonStrengths.isEmpty())
        assertTrue(report.firstPersonGrowthAreas.isEmpty())
        assertTrue(report.secondPersonGrowthAreas.isEmpty())
        assertTrue(report.mutualDynamics.isEmpty())
        assertTrue(report.limitations.contains("자기보고"))
    }

    @Test
    fun coreProfessionalReportUsesMeasuredEvidenceAndSeparateUnlockScope() {
        val questions = LoveDnaEngine.questionsForDepth(1)
        val answers = questions.map { LoveAnswer(it.id, 4) }
        val report = LoveDnaEngine.buildReport(1, answers, questions)
        assertEquals(questions.size, report.responses.size)
        val professional = ProfessionalAssessmentReportEngine.createCore(report)
        assertTrue(professional.sections.any { it.finding.contains(report.responses.first().prompt) })
        assertEquals("core", professional.unlockScope)
        assertEquals(null, professional.context)
        assertEquals(ProfessionalReportKind.CORE_DNA, professional.kind)
        assertFalse(professional.isPairReport)
        assertTrue(professional.sections.size >= 13)
        assertEquals("영역 간 패턴과 해석", professional.sections[0].title)
        assertEquals("성향의 조합과 서로 다른 반응", professional.sections[1].title)
        assertTrue(professional.sections.any { it.title == "나를 더 깊이 이해하기 위한 탐색 지점" })
        assertTrue(professional.sections.any { it.title == "나의 본질과 핵심 작동 방식" })
        assertTrue(professional.sections.first { it.title == "나의 본질과 핵심 작동 방식" }.evidence.contains("직접 응답"))
        assertTrue(professional.sections.any { it.evidence.contains("직접 측정된 세부 항목") })
        assertTrue(professional.weeklyPractice.any { it.contains("이번 주 실제 상황") })
        assertTrue(professional.limitations.contains("자기보고"))
    }

    @Test
    fun coreProfessionalReportConnectsContrastingAreasWithoutAssumingCause() {
        val questions = LoveDnaEngine.questionsForDepth(1)
        val answers = questions.map { question ->
            val value = when (question.dimensionId) {
                "emotion" -> 5
                "conflict" -> 1
                else -> 3
            }
            LoveAnswer(question.id, value)
        }
        val report = LoveDnaEngine.buildReport(1, answers, questions)
        val professional = ProfessionalAssessmentReportEngine.createCore(report)
        val interaction = professional.sections.firstOrNull {
            it.title == "성향의 조합과 서로 다른 반응"
        }

        val section = interaction ?: error("성향 조합 분석 섹션이 생성되지 않았습니다.")
        assertTrue(section.finding.contains("정서 인식과 표현"))
        assertTrue(section.finding.contains("갈등·문제 대처"))
        assertTrue(section.evidence.contains("인과관계"))
        assertTrue(section.practicalGuidance.contains("실제"))
    }

    @Test
    fun coreProfessionalReportDescribesWithinDimensionResponseVariation() {
        val questions = LoveDnaEngine.questionsForDepth(1)
        val targetGroup = questions.groupBy { it.dimensionId }.values.first { it.size >= 2 }
        val targetId = targetGroup.first().dimensionId
        val answers = questions.map { question ->
            val value = if (question.dimensionId == targetId) {
                if (targetGroup.indexOf(question) % 2 == 0) 1 else 5
            } else 3
            LoveAnswer(question.id, value)
        }
        val report = LoveDnaEngine.buildReport(1, answers, questions)
        val professional = ProfessionalAssessmentReportEngine.createCore(report)
        val flow = professional.sections.firstOrNull {
            it.title == "상황에 따라 달라지는 선택의 흐름"
        } ?: error("응답 흐름 분석 섹션이 생성되지 않았습니다.")
        val targetTitle = report.dimensions.first { it.dimension.id == targetId }.dimension.title

        assertTrue(flow.finding.contains("같은 영역 안에서도 질문에 따라"))
        assertTrue(flow.finding.contains(targetTitle))
        assertTrue(flow.evidence.contains("자기보고"))
        assertTrue(flow.practicalGuidance.contains("실제 경험"))
    }

    @Test
    fun contextProfessionalReportsRemainSpecificAndEvidenceBounded() {
        RelationshipContext.values().forEach { context ->
            val questions = RelationshipNbtiQuestionBank.selectFresh(
                context, 0, emptySet(), kotlin.random.Random(41)
            )
            val answers = questions.associate { it.id to 4 }
            val nuance = MbtiNuanceEngine.analyze(answers, questions)
            val insight = RelationshipContextInsightEngine.analyze(context, nuance)
            val professional = ProfessionalAssessmentReportEngine.createContext(insight, nuance)
            assertEquals(context.name.lowercase(), professional.unlockScope)
            assertEquals(context, professional.context)
            assertEquals(ProfessionalReportKind.RELATIONSHIP_NBTI, professional.kind)
            assertFalse(professional.isPairReport)
            assertTrue(professional.sections.isNotEmpty())
            assertTrue(professional.sections.all { it.evidence.isNotBlank() })
            assertTrue(nuance.responses.isNotEmpty())
            assertTrue(professional.sections.any { section ->
                nuance.responses.any { response ->
                    section.finding.contains(response.selectedChoice) || section.evidence.contains(response.selectedChoice)
                }
            })
            val responseStory = professional.sections.firstOrNull {
                it.title == "실제 선택으로 읽는 나의 관계 행동 이야기"
            }
            assertTrue(responseStory != null)
            assertTrue(nuance.responses.any { response ->
                responseStory!!.finding.contains(response.prompt) &&
                    responseStory.finding.contains(response.selectedChoice)
            })
            assertFalse(responseStory!!.finding.contains("$" + "{"))
            assertTrue(professional.confidence.contains("응답"))
            assertTrue(professional.limitations.contains("자기보고"))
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
        assertFalse(first == reportUnlockFingerprint(report.copy(unlockScope = "friendship")))
    }

    @Test
    fun pairedProfessionalReportShowsBothStrongestAndLowestAlignmentAreas() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val first = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 1) })
        val second = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 5) })
        val base = RelationshipCompatibilityEngine.analyze(first, second, RelationshipContext.ROMANTIC)
        val deliberatelyRanked = base.dimensions.mapIndexed { index, fit ->
            fit.copy(alignmentPercent = 100 - index * 6)
        }
        val compatibility = base.copy(
            dimensions = deliberatelyRanked,
            strongestAlignment = deliberatelyRanked.sortedByDescending { it.alignmentPercent }.take(3),
            areasToDiscuss = deliberatelyRanked.sortedBy { it.alignmentPercent }.take(3)
        )
        val report = ProfessionalRelationshipReportEngine.create(
            compatibility, first, second, RelationshipCoachEngine.create(first, second)
        )
        val expectedTitles = listOf(
            deliberatelyRanked[0].title,
            deliberatelyRanked[1].title,
            deliberatelyRanked.last().title,
            deliberatelyRanked[deliberatelyRanked.lastIndex - 1].title
        )
        assertEquals(expectedTitles, report.sections.map { it.title })
    }

    @Test
    fun coreProfessionalReportBuildsAnIntegratedNarrativeFromActualChoices() {
        val questions = LoveDnaEngine.questionsForDepth(1)
        val answers = questions.map { question ->
            val value = when (question.dimensionId) {
                "emotion" -> 5
                "conflict" -> 1
                else -> 3
            }
            LoveAnswer(question.id, value)
        }
        val report = LoveDnaEngine.buildReport(1, answers, questions)
        val professional = ProfessionalAssessmentReportEngine.createCore(report)
        val story = professional.sections.firstOrNull {
            it.title == "나의 본질과 핵심 작동 방식"
        } ?: error("통합 성향 서사 섹션이 생성되지 않았습니다.")

        assertTrue(report.responses.any { story.finding.contains(it.prompt) })
        assertTrue(story.finding.contains("실제 경험"))
        assertTrue(story.finding.contains("유형으로 고정"))
        assertTrue(story.evidence.contains("실제 문항별 응답"))
    }

    @Test
    fun fiveChoiceEvidenceTagsReachTheProfessionalCoreNarrative() {
        val question = CoreDnaQuestionBank.allQuestions.first {
            it.dimensionId == "emotion" && it.facetIndex == 0
        }
        val report = LoveDnaEngine.buildReport(
            depth = 0,
            answers = listOf(LoveAnswer(question.id, 5)),
            selectedQuestions = listOf(question)
        )
        val response = report.responses.single()
        assertTrue(response.evidenceTags.contains("감정_명료화"))
        val professional = ProfessionalAssessmentReportEngine.createCore(report)
        val emotionSection = professional.sections.first { it.title == "정서 인식과 표현" }
        assertTrue(emotionSection.finding.contains("감정 명료화"))
    }

}
.toString() + "{"))
            assertTrue(professional.confidence.contains("응답"))
            assertTrue(professional.limitations.contains("자기보고"))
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
        assertFalse(first == reportUnlockFingerprint(report.copy(unlockScope = "friendship")))
    }

    @Test
    fun pairedProfessionalReportShowsBothStrongestAndLowestAlignmentAreas() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val first = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 1) })
        val second = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 5) })
        val base = RelationshipCompatibilityEngine.analyze(first, second, RelationshipContext.ROMANTIC)
        val deliberatelyRanked = base.dimensions.mapIndexed { index, fit ->
            fit.copy(alignmentPercent = 100 - index * 6)
        }
        val compatibility = base.copy(
            dimensions = deliberatelyRanked,
            strongestAlignment = deliberatelyRanked.sortedByDescending { it.alignmentPercent }.take(3),
            areasToDiscuss = deliberatelyRanked.sortedBy { it.alignmentPercent }.take(3)
        )
        val report = ProfessionalRelationshipReportEngine.create(
            compatibility, first, second, RelationshipCoachEngine.create(first, second)
        )
        val expectedTitles = listOf(
            deliberatelyRanked[0].title,
            deliberatelyRanked[1].title,
            deliberatelyRanked.last().title,
            deliberatelyRanked[deliberatelyRanked.lastIndex - 1].title
        )
        assertEquals(expectedTitles, report.sections.map { it.title })
    }

    @Test
    fun coreProfessionalReportBuildsAnIntegratedNarrativeFromActualChoices() {
        val questions = LoveDnaEngine.questionsForDepth(1)
        val answers = questions.map { question ->
            val value = when (question.dimensionId) {
                "emotion" -> 5
                "conflict" -> 1
                else -> 3
            }
            LoveAnswer(question.id, value)
        }
        val report = LoveDnaEngine.buildReport(1, answers, questions)
        val professional = ProfessionalAssessmentReportEngine.createCore(report)
        val story = professional.sections.firstOrNull {
            it.title == "나의 본질과 핵심 작동 방식"
        } ?: error("통합 성향 서사 섹션이 생성되지 않았습니다.")

        assertTrue(report.responses.any { story.finding.contains(it.prompt) })
        assertTrue(story.finding.contains("실제 경험"))
        assertTrue(story.finding.contains("유형으로 고정"))
        assertTrue(story.evidence.contains("실제 문항별 응답"))
    }

    @Test
    fun fiveChoiceEvidenceTagsReachTheProfessionalCoreNarrative() {
        val question = CoreDnaQuestionBank.allQuestions.first {
            it.dimensionId == "emotion" && it.facetIndex == 0
        }
        val report = LoveDnaEngine.buildReport(
            depth = 0,
            answers = listOf(LoveAnswer(question.id, 5)),
            selectedQuestions = listOf(question)
        )
        val response = report.responses.single()
        assertTrue(response.evidenceTags.contains("감정_명료화"))
        val professional = ProfessionalAssessmentReportEngine.createCore(report)
        val emotionSection = professional.sections.first { it.title == "정서 인식과 표현" }
        assertTrue(emotionSection.finding.contains("감정 명료화"))
    }

}
