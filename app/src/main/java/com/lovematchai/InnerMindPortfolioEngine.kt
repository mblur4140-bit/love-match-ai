package com.lovematchai

/**
 * INNER MIND supplies auxiliary self-reflection indicators to the integrated
 * report. It is not a sixth scored personality test and never changes DNA/NBTI scores.
 */
data class InnerMindAuxiliaryDomain(
    val domain: InnerMindDomain,
    val answerCount: Int,
    val substantiveAnswerCount: Int,
    val hasConcreteExample: Boolean,
    val evidenceLevel: String,
    val interpretationHint: String
)

data class InnerMindAuxiliaryIndicator(
    val domains: List<InnerMindAuxiliaryDomain>,
    val answeredDomainCount: Int,
    val sufficientlyExploredDomainCount: Int,
    val totalAnswerCount: Int,
    val evidenceLevel: String,
    val summary: String,
    val limitations: String
) {
    val hasEvidence: Boolean get() = totalAnswerCount > 0
}

/**
 * Converts existing INNER MIND answers into cautious interpretive context.
 * This engine never creates questions and never infers missing answers.
 */
object InnerMindAuxiliaryIndicatorEngine {
    fun analyze(answers: List<InnerMindAnswer>): InnerMindAuxiliaryIndicator {
        val report = InnerMindAnalysisEngine.analyze(answers)
        val domains = report.domains.map { evidence ->
            val level = when {
                evidence.answerCount == 0 -> "자료 없음"
                evidence.substantiveAnswerCount > 0 && !evidence.needsConcreteExample -> "구체적 근거"
                else -> "초기 단서"
            }
            val hint = when (evidence.domain) {
                InnerMindDomain.EMOTIONAL_ROOTS -> "감정 반응을 해석할 때 실제 상황과 감정 표현을 함께 참고합니다."
                InnerMindDomain.ATTACHMENT_SECURITY -> "친밀감과 거리 조절을 해석할 때 안전감에 관한 자기보고를 참고합니다."
                InnerMindDomain.RELATIONSHIP_REPETITION -> "반복되는 관계 패턴을 해석할 때 직접 기술한 경험을 참고합니다."
                InnerMindDomain.LOVE_NEEDS -> "관계에서 중요하게 여기는 욕구와 기대를 해석할 때 참고합니다."
                InnerMindDomain.PROTECTIVE_PATTERNS -> "갈등 시 자기보호 반응을 해석할 때 직접 보고한 행동을 참고합니다."
                InnerMindDomain.INNER_CONFLICT -> "생각·감정·행동 사이의 차이를 해석할 때 자기보고 내용을 참고합니다."
            }
            InnerMindAuxiliaryDomain(
                domain = evidence.domain,
                answerCount = evidence.answerCount,
                substantiveAnswerCount = evidence.substantiveAnswerCount,
                hasConcreteExample = evidence.substantiveAnswerCount > 0 && !evidence.needsConcreteExample,
                evidenceLevel = level,
                interpretationHint = hint
            )
        }
        val answered = report.answeredDomainCount
        val explored = report.sufficientlyExploredDomainCount
        val total = report.domains.sumOf { it.answerCount }
        val level = when {
            explored >= 4 -> "여러 영역에서 구체적 자기보고 근거 확보"
            answered >= 2 -> "일부 영역의 보조 단서 확보"
            answered == 1 -> "제한적인 초기 단서"
            else -> "보조지표 자료 없음"
        }
        return InnerMindAuxiliaryIndicator(
            domains = domains,
            answeredDomainCount = answered,
            sufficientlyExploredDomainCount = explored,
            totalAnswerCount = total,
            evidenceLevel = level,
            summary = if (total == 0) {
                "심층분석 응답이 아직 없어 통합 해석의 보조지표로 사용하지 않았습니다."
            } else {
                "심층분석에서 ${answered}/6개 영역, 총 ${total}개 응답을 확인했습니다. 구체적인 경험이 담긴 영역만 통합 리포트의 해석 맥락을 보완하는 데 사용합니다."
            },
            limitations = "심층분석은 자기성찰을 위한 보조지표입니다. 정신질환, 트라우마, 무의식, 애착유형을 진단하지 않으며 CORE DNA·LOVE DNA·FRIEND DNA·WORK DNA·FAMILY DNA의 점수를 변경하거나 대신하지 않습니다. 응답이 없거나 구체성이 낮은 영역은 추정하지 않습니다."
        )
    }
}
