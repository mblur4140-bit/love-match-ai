package com.lovematchai

/**
 * Evidence imported into the sixth, portfolio-style INNER MIND assessment.
 * Each assessment remains independently scored; this layer only organizes
 * observations and identifies gaps. It never averages unlike score systems.
 */
enum class InnerMindAssessmentSource(val label: String) {
    CORE_DNA("CORE DNA"),
    LOVE_DNA("LOVE DNA"),
    FRIEND_DNA("FRIEND DNA"),
    WORK_DNA("WORK DNA"),
    FAMILY_DNA("FAMILY DNA")
}

data class InnerMindAssessmentEvidence(
    val source: InnerMindAssessmentSource,
    val completionPercent: Int,
    val evidenceByDomain: Map<InnerMindDomain, List<String>>,
    val completed: Boolean = completionPercent >= 100
)

data class InnerMindPortfolioSourceStatus(
    val source: InnerMindAssessmentSource,
    val completionPercent: Int,
    val completed: Boolean,
    val evidenceCount: Int
)

data class InnerMindPortfolioDomainStatus(
    val domain: InnerMindDomain,
    val sourceCount: Int,
    val evidenceCount: Int,
    val sourceLabels: List<String>,
    val needsFollowUp: Boolean
)

data class InnerMindPortfolioReport(
    val sources: List<InnerMindPortfolioSourceStatus>,
    val domains: List<InnerMindPortfolioDomainStatus>,
    val completedSourceCount: Int,
    val totalEvidenceCount: Int,
    val coveragePercent: Int,
    val missingSources: List<InnerMindAssessmentSource>,
    val limitations: String
) {
    val isReadyForIntegratedReview: Boolean
        get() = completedSourceCount == InnerMindAssessmentSource.values().size &&
            domains.all { !it.needsFollowUp }
}

/**
 * Builds the sixth menu from the five existing assessments. Missing assessments
 * remain visible as missing; evidence is grouped by topic, never converted into
 * a synthetic combined personality score.
 */
object InnerMindPortfolioEngine {
    fun analyze(evidence: List<InnerMindAssessmentEvidence>): InnerMindPortfolioReport {
        val bySource = evidence.groupBy { it.source }
        val sourceStatuses = InnerMindAssessmentSource.values().map { source ->
            val items = bySource[source].orEmpty()
            val best = items.maxByOrNull { it.completionPercent }
            InnerMindPortfolioSourceStatus(
                source = source,
                completionPercent = best?.completionPercent?.coerceIn(0, 100) ?: 0,
                completed = best?.completed == true,
                evidenceCount = items.sumOf { item ->
                    item.evidenceByDomain.values.sumOf { it.count(String::isNotBlank) }
                }
            )
        }
        val domains = InnerMindDomain.values().map { domain ->
            val observations = evidence.flatMap { item ->
                item.evidenceByDomain[domain].orEmpty()
                    .filter(String::isNotBlank)
                    .map { item.source to it.trim() }
            }
            val sources = observations.map { it.first }.distinct()
            InnerMindPortfolioDomainStatus(
                domain = domain,
                sourceCount = sources.size,
                evidenceCount = observations.size,
                sourceLabels = sources.map { it.label },
                needsFollowUp = observations.size < 2 || sources.size < 2
            )
        }
        val completed = sourceStatuses.count { it.completed }
        val totalEvidence = domains.sumOf { it.evidenceCount }
        val coverage = if (domains.isEmpty()) 0 else
            (domains.count { !it.needsFollowUp } * 100 / domains.size)
        return InnerMindPortfolioReport(
            sources = sourceStatuses,
            domains = domains,
            completedSourceCount = completed,
            totalEvidenceCount = totalEvidence,
            coveragePercent = coverage,
            missingSources = sourceStatuses.filterNot { it.completed }.map { it.source },
            limitations = "다섯 검사는 서로 다른 질문과 측정 기준을 사용하므로 점수를 합산하거나 서로 같은 척도로 비교하지 않습니다. 이 메뉴는 각 검사에서 확인된 응답 근거를 주제별로 연결하고, 근거가 부족한 부분만 추가로 탐색합니다. 미완료 검사는 완료된 것처럼 취급하지 않습니다."
        )
    }

    fun nextQuestions(
        report: InnerMindPortfolioReport,
        alreadyAskedIds: Set<String> = emptySet(),
        maxQuestions: Int = 3
    ): InnerMindQuestionPlan {
        require(maxQuestions > 0)
        val selected = report.domains
            .filter { it.needsFollowUp }
            .sortedWith(compareBy<InnerMindPortfolioDomainStatus> { it.sourceCount }
                .thenBy { it.evidenceCount })
            .mapNotNull { status ->
                InnerMindQuestionEngine.allQuestions()
                    .firstOrNull { it.domain == status.domain && it.id !in alreadyAskedIds }
            }
            .distinctBy { it.id }
            .take(maxQuestions)
        return InnerMindQuestionPlan(
            questions = selected,
            explanation = if (selected.isEmpty()) {
                "현재 질문 풀에서 추가로 확인할 수 있는 미응답 문항이 없습니다. 부족한 근거는 결과에 한계로 표시합니다."
            } else {
                "다섯 검사에서 연결 근거가 적은 주제부터 확인합니다. 이미 답한 문항은 다시 출제하지 않습니다."
            },
            shouldFinalize = selected.isEmpty()
        )
    }
}
