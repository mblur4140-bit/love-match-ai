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
    fun contextPairReportDoesNotCompareInsufficientAxesOrSparseCompatibility() {
        val context = RelationshipContext.ROMANTIC
        val coreQuestions = LoveDnaEngine.questionsForDepth(0)
        val firstDna = LoveDnaEngine.buildReport(
            0, coreQuestions.map { LoveAnswer(it.id, 1) }, coreQuestions
        )
        val secondDna = LoveDnaEngine.buildReport(
            0, coreQuestions.map { LoveAnswer(it.id, 5) }, coreQuestions
        )
        val compatibility = RelationshipCompatibilityEngine.analyze(firstDna, secondDna, context)
        val contextQuestions = RelationshipNbtiQuestionBank.selectFresh(
            context, 0, emptySet(), kotlin.random.Random(73)
        ).groupBy { it.axis }.values.map { it.first() }
        val insight = RelationshipContextInsightEngine.analyze(
            context,
            MbtiNuanceEngine.analyze(contextQuestions.associate { it.id to 3 }, contextQuestions)
        )

        val report = ProfessionalRelationshipReportEngine.create(compatibility, insight, insight)

        assertTrue(report.sharedStrengths.isEmpty())
        assertTrue(report.adjustmentPoints.isEmpty())
        assertTrue(report.firstPersonStrengths.isEmpty())
        assertTrue(report.firstPersonGrowthAreas.isEmpty())
        assertTrue(report.secondPersonStrengths.isEmpty())
        assertTrue(report.secondPersonGrowthAreas.isEmpty())
        assertTrue(report.sections.all { it.finding.contains("응답 근거가 부족") })
        assertTrue(report.sections.all { it.finding.contains("아직 비교하지 않았습니다") })
        assertTrue(report.conversationPlan.isEmpty())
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
            assertFalse(report.mutualDynamics.any { it.contains("차이가 관찰됐어요") })
            assertFalse(report.mutualDynamics.any { it.contains("관찰됐습니다") })
        }
    }

    @Test
    fun pairReportDoesNotPromoteTwoAnswerDomainsWhenCoverageIsBroad() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val selectedQuestions = questions.groupBy { it.dimensionId }.flatMap { (dimensionId, items) ->
            items.take(if (dimensionId == "emotion" || dimensionId == "conflict") 2 else 3)
        }
        val sparseIds = setOf("emotion", "conflict")
        val first = LoveDnaEngine.buildReport(
            2,
            selectedQuestions.map { LoveAnswer(it.id, if (it.dimensionId in sparseIds) 1 else 3) },
            selectedQuestions
        )
        val second = LoveDnaEngine.buildReport(
            2,
            selectedQuestions.map { LoveAnswer(it.id, if (it.dimensionId in sparseIds) 5 else 3) },
            selectedQuestions
        )
        val compatibility = RelationshipCompatibilityEngine.analyze(
            first, second, RelationshipContext.ROMANTIC
        )
        val report = ProfessionalRelationshipReportEngine.create(
            compatibility, first, second, RelationshipCoachEngine.create(first, second)
        )
        val sparseTitles = sparseIds.map { id ->
            first.dimensions.first { it.dimension.id == id }.dimension.title
        }.toSet()

        assertTrue(compatibility.observedCoveragePercent >= 35)
        assertTrue(compatibility.dimensions.filter { it.dimensionId in sparseIds }.all {
            it.observedFacetCount == 2
        })
        assertFalse(compatibility.strongestAlignment.any { it.dimensionId in sparseIds })
        assertFalse(compatibility.areasToDiscuss.any { it.dimensionId in sparseIds })
        assertFalse(report.sections.any { it.title in sparseTitles })
        assertFalse(report.sharedStrengths.any { note -> sparseTitles.any(note::contains) })
        assertFalse(report.adjustmentPoints.any { note -> sparseTitles.any(note::contains) })
        assertFalse(report.firstPersonStrengths.any { note -> sparseTitles.any(note::contains) })
        assertFalse(report.firstPersonGrowthAreas.any { note -> sparseTitles.any(note::contains) })
        assertFalse(report.secondPersonStrengths.any { note -> sparseTitles.any(note::contains) })
        assertFalse(report.secondPersonGrowthAreas.any { note -> sparseTitles.any(note::contains) })
        assertFalse(report.mutualDynamics.any { note -> sparseTitles.any(note::contains) })
        assertFalse(report.conversationPlan.any { note -> sparseTitles.any(note::contains) })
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
        assertTrue(professional.conversationPlan.isNotEmpty())
        assertTrue(professional.weeklyPractice.any { it.contains("필요한 순간이었는지") })
        assertEquals("core", professional.unlockScope)
        assertEquals(null, professional.context)
        assertEquals(ProfessionalReportKind.CORE_DNA, professional.kind)
        assertFalse(professional.isPairReport)
        assertEquals(1, professional.sections.size)
        assertEquals("통합 심층 분석", professional.sections.single().title)
        assertTrue(professional.sections.single().evidence.contains("실제 문항별 응답"))
        assertTrue(professional.sections.single().evidence.contains("직접 측정된 세부 항목"))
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
        val section = professional.sections.single()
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
        val flow = professional.sections.single()
        val targetTitle = report.dimensions.first { it.dimension.id == targetId }.dimension.title

        assertTrue(flow.finding.contains("같은 영역 안에서도 질문에 따라"))
        assertFalse(flow.finding.contains("응답 차이가 관찰됐습니다."))
        assertFalse(flow.finding.contains("선택 방향이 관찰됐다는 뜻"))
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
    fun contextProfessionalReportSeparatesOverviewEvidenceAndAxisGuidanceWithoutRepeatingChoices() {
        RelationshipContext.values().forEach { context ->
            val questions = RelationshipNbtiQuestionBank.selectFresh(
                context, 0, emptySet(), kotlin.random.Random(41)
            )
            val answers = questions.associate { it.id to 4 }
            val nuance = MbtiNuanceEngine.analyze(answers, questions)
            val insight = RelationshipContextInsightEngine.analyze(context, nuance)
            val professional = ProfessionalAssessmentReportEngine.createContext(insight, nuance)

            val summary = professional.sections.first()
            assertEquals("전체 프로필 · 관계 행동의 일관성과 상황별 변화", summary.title)
            assertFalse(summary.finding.contains(insight.overview))
            insight.axisInsights.forEachIndexed { index, axis ->
                assertFalse(summary.finding.contains(axis.tendency))
                val section = professional.sections.first { it.title == axis.axisLabel }
                assertTrue(section.finding.contains(axis.tendency))
                assertTrue(section.finding.contains(axis.helpfulSide))
                assertFalse(section.evidence.contains("자기보고"))
                assertFalse(section.evidence.contains("고정된 성격"))
                assertFalse(section.finding.contains(axis.watchPoint))
                assertFalse(section.practicalGuidance.contains(axis.helpfulSide))
                assertTrue(section.practicalGuidance.contains(axis.watchPoint))
                assertTrue(section.practicalGuidance.contains(axis.conversationPrompt))
                val axisCode = listOf("EI", "SN", "TF", "JP")[index]
                nuance.responses.filter { it.axis == axisCode }.forEach { response ->
                    assertFalse(section.finding.contains(response.prompt))
                    assertFalse(section.evidence.contains(response.prompt))
                }
            }
            val responseStory = professional.sections.first {
                it.title == "실제 선택으로 읽는 나의 관계 행동 이야기"
            }
            assertTrue(nuance.responses.any { response ->
                responseStory.finding.contains(response.prompt) &&
                    responseStory.finding.contains(response.selectedChoice)
            })
            assertTrue(professional.limitations.contains("자기보고 응답에 기반"))
            assertTrue(professional.limitations.contains("실제 행동을 직접 관찰한 결과도 아닙니다."))
            val learningSections = professional.sections.filter { it.evidence.contains("참고 이론:") }
            assertTrue(learningSections.isNotEmpty())
            assertTrue(learningSections.all { !it.evidence.contains("진단하는 근거") })
            assertTrue(professional.limitations.contains("교육 자료이며 개인의 심리 상태를 진단하는 근거가 아닙니다."))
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
    fun pairedReportStrengthNotesDescribeResponseEvidenceWithoutObservationLanguage() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val first = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 4) })
        val second = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 2) })
        val compatibility = RelationshipCompatibilityEngine.analyze(first, second, RelationshipContext.ROMANTIC)
        val report = ProfessionalRelationshipReportEngine.create(
            compatibility, first, second, RelationshipCoachEngine.create(first, second)
        )

        assertTrue(report.firstPersonStrengths.isNotEmpty())
        assertTrue(report.firstPersonStrengths.all { it.contains("확인됐어요") })
        assertFalse(report.firstPersonStrengths.any { it.contains("관찰됐어요") })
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
        val story = professional.sections.single()

        assertTrue(report.responses.any { story.finding.contains(it.prompt) })
        assertTrue(story.finding.contains("정서 인식과 표현에서는 '감정을 적극 표현하는 편' 쪽 선택이 상대적으로 나타났습니다."))
        assertTrue(story.finding.contains("갈등·문제 대처에서는 '숙고 후 대응' 쪽 선택이 상대적으로 나타났습니다."))
        assertTrue(story.finding.contains("실제 경험"))
        assertTrue(story.finding.contains("유형으로 고정"))
        assertTrue(story.evidence.contains("실제 문항별 응답"))
    }

    @Test
    fun coreProfessionalReportDoesNotPromoteTwoAnswersToDomainLevelClaims() {
        val selectedQuestions = LoveDnaEngine.questionsForDepth(1)
            .filter { it.dimensionId == "emotion" || it.dimensionId == "conflict" }
            .groupBy { it.dimensionId }
            .values
            .flatMap { it.take(2) }
        assertEquals(4, selectedQuestions.size)
        val answers = selectedQuestions.map { question ->
            LoveAnswer(question.id, if (question.dimensionId == "emotion") 1 else 5)
        }
        val report = LoveDnaEngine.buildReport(1, answers, selectedQuestions)
        assertEquals(2, report.responses.count { it.dimensionId == "emotion" })
        assertEquals(2, report.responses.count { it.dimensionId == "conflict" })
        assertTrue(report.dimensions.first { it.dimension.id == "emotion" }.rightPercent <= 40)
        assertTrue(report.dimensions.first { it.dimension.id == "conflict" }.rightPercent >= 60)

        val professional = ProfessionalAssessmentReportEngine.createCore(report)
        val narrative = professional.sections.single().finding

        assertTrue(narrative.contains("직접 응답이 3개 미만"))
        assertFalse(narrative.contains("두 영역의 점수 차이는"))
        assertFalse(narrative.contains("비슷한 방향을 선택한 영역도 있습니다."))
        assertTrue(professional.sharedStrengths.isEmpty())
        assertTrue(professional.adjustmentPoints.isEmpty())
        assertTrue(professional.conversationPlan.isEmpty())
        assertFalse(professional.weeklyPractice.any { it.contains("필요했던 순간인지") })
    }

    @Test
    fun coreProfessionalContextComparisonRequiresThreeAnswersPerContext() {
        val questions = LoveDnaEngine.questionsForDepth(0)
        val base = LoveDnaEngine.buildReport(
            0, questions.map { LoveAnswer(it.id, 3) }, questions
        )
        val emotionTitle = base.dimensions.first { it.dimension.id == "emotion" }.dimension.title
        fun profile(contextKey: String, count: Int, percent: Int) = CoreDnaContextProfile(
            contextKey,
            count,
            listOf(CoreDnaContextDimensionResult("emotion", emotionTitle, percent, count, emptyList()))
        )

        val sparse = base.copy(
            contextProfiles = listOf(profile("daily", 2, 0), profile("work", 2, 100))
        )
        val sparseFinding = ProfessionalAssessmentReportEngine.createCore(sparse).sections.single().finding
        assertTrue(sparseFinding.contains("각 생활 맥락에서 같은 영역에 직접 응답한 문항이 3개 이상 확보된 비교 대상이 없어"))
        assertFalse(sparseFinding.contains("맥락 간 범위 100%p"))

        val supported = base.copy(
            contextProfiles = listOf(profile("daily", 3, 0), profile("work", 3, 100))
        )
        val supportedFinding = ProfessionalAssessmentReportEngine.createCore(supported).sections.single().finding
        assertTrue(supportedFinding.contains("맥락 간 범위 100%p"))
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
        val dimension = LoveDnaEngine.dimensions.first { it.id == question.dimensionId }
        assertTrue(response.evidenceTags.contains("감정_명료화"))
        val general = CoreDnaGeneralNarrativeBuilder.build(report)
        val professional = ProfessionalAssessmentReportEngine.createCore(report)
        val generalDirectionalClaim =
            "${dimension.title}에서는 ${dimension.rightPole} 쪽 선택이 상대적으로 나타났습니다."
        val professionalDirectionalClaim =
            "${dimension.title}에서는 '${dimension.rightPole}' 쪽 선택이 상대적으로 나타났습니다."

        assertTrue(general.contains(question.prompt))
        assertTrue(general.contains(response.selectedChoice))
        assertTrue(general.contains("직접 응답이 3개 미만"))
        assertFalse(general.contains(generalDirectionalClaim))
        assertEquals(1, professional.sections.size)
        assertTrue(professional.overview.contains("직접 응답한 범위와 근거 수준"))
        assertTrue(professional.overview.contains("응답이 충분한 영역만 선호 방향을 설명"))
        assertFalse(professional.overview.contains("확인된 16개 핵심 영역"))
        assertTrue(professional.sections.single().finding.contains(question.prompt))
        assertTrue(professional.sections.single().finding.contains(response.selectedChoice))
        assertTrue(professional.sections.single().finding.contains("직접 응답이 3개 미만"))
        assertTrue(professional.sections.single().finding.contains("감정 명료화"))
        assertFalse(professional.sections.single().finding.contains(professionalDirectionalClaim))
        assertTrue(professional.conversationPlan.isEmpty())
        assertFalse(professional.weeklyPractice.any { it.contains("필요했던 순간인지") })
    }



}