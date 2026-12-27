// App page: 검사 허브·추가 18개 검사 질문·진행·일반/전문 리포트
package com.lovematchai

import java.util.Locale

internal enum class DraftAnswerMode { SINGLE_CHOICE, MULTI_SELECT }
internal enum class DraftSignalMeaning { SYMPTOM_EXPERIENCE, PERSONAL_RESOURCE, PATTERN_ENDORSEMENT, CONTEXT_ONLY, SAFETY_CHECK }
internal enum class DraftScorePolarity { FORWARD, REVERSE, NONE }

internal data class DraftAnswerOption(
    val text: String,
    val score: Int? = null,
    val safetyConcern: Boolean = false
)

internal data class DraftQuestionRule(
    val options: List<DraftAnswerOption>,
    val mode: DraftAnswerMode = DraftAnswerMode.SINGLE_CHOICE,
    val meaning: DraftSignalMeaning = DraftSignalMeaning.SYMPTOM_EXPERIENCE,
    val polarity: DraftScorePolarity = DraftScorePolarity.FORWARD,
    val metric: EvidenceMetric = EvidenceMetric.AGREEMENT,
    val interpretation: String = "",
    val exclusiveOptionIndexes: Set<Int> = emptySet()
)

internal data class DraftAnswerEvidence(
    val questionId: String,
    val domain: String,
    val prompt: String,
    val selectedTexts: List<String>,
    val selectedScores: List<Int>,
    val interpretedScore: Double?,
    val meaning: DraftSignalMeaning,
    val metric: EvidenceMetric,
    val contextTags: Set<String>,
    val questionTags: AssessmentQuestionTags,
    val choiceTags: List<AssessmentChoiceTags>,
    val safetyConcern: Boolean
)

internal data class DraftDomainResult(
    val domain: String,
    val meaning: DraftSignalMeaning,
    val metric: EvidenceMetric,
    val meanScore: Double?,
    val scoredCount: Int,
    val answered: Int,
    val total: Int,
    val scoredCoverage: Double,
    val evidence: List<DraftAnswerEvidence>
)

internal enum class DraftPatternState { CONSISTENT, VARIABLE, INSUFFICIENT }

internal data class DraftPatternFinding(
    val facetId: String,
    val facetLabel: String,
    val meaning: DraftSignalMeaning,
    val metric: EvidenceMetric,
    val state: DraftPatternState,
    val evidenceCount: Int,
    val scoreRange: Double?,
    val questionIds: List<String>,
    val opposingQuestionIds: List<String>
)

internal enum class DraftCrossDomainState { SIMILAR_LEVEL, DIFFERENT_LEVEL }

internal data class DraftCrossDomainFinding(
    val firstDomain: String,
    val secondDomain: String,
    val meaning: DraftSignalMeaning,
    val metric: EvidenceMetric,
    val firstMean: Double,
    val secondMean: Double,
    val difference: Double,
    val state: DraftCrossDomainState,
    val firstEvidenceCount: Int,
    val secondEvidenceCount: Int,
    val questionIds: List<String>
)

internal fun draftMetricDisplayLabel(domain: DraftDomainResult): String {
    if (domain.meaning == DraftSignalMeaning.CONTEXT_ONLY) return "맥락 정보"
    if (domain.meaning == DraftSignalMeaning.SAFETY_CHECK) return "안전 확인"
    if (domain.evidence.any { it.questionId == "OCD-13" }) return "하루 시간 부담"
    return when (domain.metric) {
        EvidenceMetric.FREQUENCY -> "빈도"
        EvidenceMetric.OCCURRENCE_COUNT -> "발생 횟수"
        EvidenceMetric.OBSERVATION_COUNT -> "주변 관찰 횟수"
        EvidenceMetric.AGREEMENT -> "동의"
        EvidenceMetric.IMPACT -> "영향"
        EvidenceMetric.DURATION -> "지속 기간"
        EvidenceMetric.EXPERIENCE_INTENSITY -> "경험 강도"
        EvidenceMetric.QUANTITY -> "음주량"
        EvidenceMetric.DIRECTIONAL_PREFERENCE -> "선호"
        EvidenceMetric.ENDORSED_BEHAVIOR -> "행동·경험"
    }
}

internal data class DraftAssessmentResult(
    val route: Int,
    val title: String,
    val answered: Int,
    val total: Int,
    val coverage: Double,
    val domains: List<DraftDomainResult>,
    val safetyFlags: List<DraftAnswerEvidence>,
    val patternFindings: List<DraftPatternFinding>,
    val crossDomainFindings: List<DraftCrossDomainFinding>,
    val selectedContext: String?,
    val generalText: String,
    val professionalText: String,
    val disclaimer: String
)

internal object DraftAssessmentEngine {
    const val SKIPPED_ANSWER = -2
    private val frequency = listOf(
        DraftAnswerOption("전혀 없었다", 0),
        DraftAnswerOption("드물게 있었다", 1),
        DraftAnswerOption("때때로 있었다", 2),
        DraftAnswerOption("자주 있었다", 3),
        DraftAnswerOption("거의 항상 있었다", 4)
    )
    private val monthlyFrequency = listOf(
        DraftAnswerOption("없었다", 0),
        DraftAnswerOption("한 달에 1회 미만", 1),
        DraftAnswerOption("한 달에 1~3회", 2),
        DraftAnswerOption("일주일에 1~2회", 3),
        DraftAnswerOption("일주일에 3회 이상", 4)
    )
    private val unsure = DraftAnswerOption("잘 모르겠다 / 판단하기 어렵다", null)
    private val safetyOptions = listOf(
        DraftAnswerOption("없었다", null),
        DraftAnswerOption("있었다", null, safetyConcern = true),
        DraftAnswerOption("답하기 어렵다", null)
    )


    // App page: 검사 허브·추가 검사 질문·일반/전문 리포트
    // Qualitative wording is report evidence only; score, polarity, metric and choice-tag index stay unchanged.
    private fun qualitativeResponseDetails(test: DraftTest, question: DraftQuestion): List<String>? {
        if (test.route == 118) return when (question.domain) {
            "기분과 흥미" -> listOf(
                "마음이 가라앉거나 즐거움이 줄어드는 경험은 없었다.",
                "특정한 날에만 잠깐 나타났고, 지나간 뒤에는 평소 관심사로 돌아갈 수 있었다.",
                "몇 차례 반복되어 하루의 시작이나 즐기던 활동에서 차이를 느꼈다.",
                "여러 날 이어져 기분이나 흥미를 의식하며 일정을 보내는 일이 잦았다.",
                "대부분의 날 나타나 평소 좋아하던 일에서도 마음이 잘 움직이지 않았다."
            )
            "몸과 생활 리듬" -> listOf(
                "수면·식사·기운의 흐름은 평소와 다르지 않았다.",
                "잠, 식사, 회복 중 한 부분에서만 드물게 변화가 있었다.",
                "생활 리듬의 일부가 여러 차례 달라져 컨디션 차이를 느꼈다.",
                "여러 날 리듬이 흔들려 하루 일정을 조정하는 일이 있었다.",
                "대부분의 날 잠·식사·회복 중 하나 이상에서 변화가 이어졌다."
            )
            "생각과 자기평가" -> listOf(
                "집중·결정·자기평가에서 평소와 다른 어려움은 없었다.",
                "특정한 순간에만 잠깐 막히거나 자신을 탓하는 생각이 들었다.",
                "몇 차례 집중이나 결정이 늦어지거나 실수를 되짚는 일이 있었다.",
                "여러 날 생각을 이어가거나 결정을 내리는 데 자주 힘이 들었다.",
                "대부분의 날 집중·결정·자기평가가 일상에 계속 걸림돌이 되었다."
            )
            "관계와 일상 기능" -> listOf(
                "연락·만남이나 기본적인 일상 활동을 평소처럼 이어갔다.",
                "일부 연락이나 일을 한두 번 미뤘지만 곧 평소 흐름으로 돌아왔다.",
                "몇 차례 사람들과의 교류나 기본 활동을 시작하는 데 망설임이 있었다.",
                "여러 날 만남·집안일·출근·등교 중 일부를 줄이거나 미뤘다.",
                "대부분의 날 관계나 기본 일상 활동을 시작하고 유지하는 데 큰 부담이 있었다."
            )
            else -> null
        }
        if (test.route == 119) return when (question.domain) {
            "걱정의 확장과 지속" -> listOf(
                "걱정이 다른 문제로 번지거나 되풀이되는 일이 없었다.",
                "특정한 걱정이 잠깐 떠올랐다가 자연스럽게 지나갔다.",
                "몇 차례 같은 생각이나 연쇄 걱정이 다시 떠올랐다.",
                "여러 날 걱정이 이어져 다른 일로 주의를 돌리기 어려웠다.",
                "대부분의 날 걱정이 꼬리를 물고 이어져 생각을 멈추기 어려웠다."
            )
            "긴장과 경계" -> listOf(
                "몸의 긴장이나 주변을 살피는 경계가 특별히 남지 않았다.",
                "특정 순간에 어깨·턱 등의 긴장이나 경계가 잠깐 생겼다.",
                "몇 차례 쉬는 중에도 긴장을 풀기 어렵거나 주변을 살폈다.",
                "여러 날 몸과 마음이 긴장된 상태로 유지되는 일이 잦았다.",
                "대부분의 날 주변 반응을 살피고 긴장을 풀기 어려웠다."
            )
            "초조와 감정 반응" -> listOf(
                "초조하거나 예민해지지 않고 상황에 머물 수 있었다.",
                "작은 자극이나 기다림에 잠깐 불편함을 느꼈다.",
                "몇 차례 한 가지 일에 집중하거나 마음을 안정시키기 어려웠다.",
                "여러 날 작은 변화에도 쉽게 긴장하거나 초조해졌다.",
                "대부분의 날 진정하거나 한 가지 일에 머무르기 어려웠다."
            )
            "회피와 일상 영향" -> listOf(
                "걱정 때문에 일을 미루거나 다시 확인하고 활동을 줄이는 일은 없었다.",
                "한두 번 망설였지만 시작·결정·확인을 이어갈 수 있었다.",
                "몇 차례 일을 미루거나 재확인하고 집중을 되찾는 데 시간이 걸렸다.",
                "여러 날 시작·결정·확인 방식을 조정하거나 활동을 줄였다.",
                "대부분의 날 걱정이나 긴장으로 대화·업무·준비를 미루거나 피했다."
            )
            else -> null
        }

        if (test.route == 122) return when (question.domain) {
            "관계 불안" -> listOf(
                "상대의 반응이 달라져도 관계가 멀어질 것이라고 오래 걱정하지 않는다.",
                "가끔 신경 쓰이지만 다른 설명도 생각하며 기다릴 수 있다.",
                "상대와 상황에 따라 확인하고 싶은 마음과 기다릴 수 있는 마음이 오간다.",
                "답장·말투·거리감이 달라지면 안심할 설명이나 확인을 자주 찾는다.",
                "작은 변화도 관계가 끝날 신호처럼 느껴져 확인받기 전까지 마음을 놓기 어렵다."
            )
            "친밀감 회피" -> listOf(
                "힘든 일이나 감정을 가까운 사람과 나누고 필요할 때 도움을 요청한다.",
                "대체로 마음을 나누지만 일부 주제는 혼자 정리하는 편이다.",
                "상대와 신뢰 수준에 따라 마음을 나누거나 거리를 두는 방식이 달라진다.",
                "부탁이나 감정 표현보다 혼자 해결하거나 시간을 갖는 쪽을 자주 택한다.",
                "가까운 관계에서도 속마음과 생활을 독립적으로 유지하고 개입을 피하는 편이다."
            )
            else -> null
        }
        if (test.route == 125) return when (question.domain) {
            "에너지 고갈과 회복 지연" -> listOf(
                "역할 수행 전후의 에너지와 회복이 평소 수준을 유지한다.",
                "부담이 큰 날에만 기운이 떨어지고 쉬면 대체로 회복된다.",
                "몇 차례 회복이 늦어져 다음 활동을 시작할 때 차이를 느꼈다.",
                "피로가 누적되어 휴식 후에도 다음 일정에 영향을 받는 일이 잦다.",
                "역할을 시작하기 전부터 소진감이 강하고 회복이 잘 되지 않는다."
            )
            "심리적 거리와 참여 저하" -> listOf(
                "맡은 역할의 의미와 참여 의욕이 대체로 유지된다.",
                "일부 상황에서만 잠시 거리를 두고 싶어진다.",
                "관심과 무관심이 역할이나 상황에 따라 오간다.",
                "관여를 줄이거나 꼭 필요한 일만 하려는 일이 잦다.",
                "역할과 주변 사람들로부터 정서적으로 멀어져 참여를 유지하기 어렵다."
            )
            "집중과 사고 조절의 어려움" -> listOf(
                "집중·정리·일의 전환을 평소처럼 해낼 수 있다.",
                "복잡하거나 긴 업무에서만 잠깐 집중이 흐트러진다.",
                "몇 차례 우선순위를 정하거나 과제를 전환하는 데 시간이 더 걸렸다.",
                "여러 업무에서 집중과 판단을 유지하는 데 자주 힘이 든다.",
                "일을 정리하고 마무리하는 데 지속적으로 큰 노력이 든다."
            )
            "정서 조절의 어려움" -> listOf(
                "감정이 올라와도 평소 방식으로 조절하고 회복한다.",
                "일부 요청이나 작은 문제에서만 잠시 예민해진다.",
                "상황에 따라 감정 반응과 회복 속도에 차이가 있다.",
                "작은 자극에도 반응이 커지고 감정이 오래 남는 일이 잦다.",
                "감정을 가라앉히거나 차분하게 대응할 여유가 거의 남지 않는다."
            )
            else -> null
        }
        if (test.route == 126) return when (question.domain) {
            "잠들기와 수면 유지" -> listOf(
                "잠자리에 들면 대체로 원하는 시간 안에 잠들고 수면을 이어간다.",
                "잠들거나 다시 잠드는 데 어려움이 드물게 나타났다.",
                "일주일 중 몇 차례 뒤척이거나 잠이 끊기는 일이 있었다.",
                "잠들기·수면 유지의 어려움이 잦아 취침 흐름이 자주 깨졌다.",
                "거의 매일 잠들거나 잠을 유지하기 어려워 수면 시간이 크게 흔들렸다."
            )
            "수면 리듬과 환경" -> listOf(
                "생활 일정과 수면 환경이 대체로 안정적으로 유지된다.",
                "일정이나 주변 환경 때문에 잠자는 시간이 가끔 달라졌다.",
                "생활 일정·빛·소음 등으로 수면 리듬이 여러 차례 영향을 받았다.",
                "일정이나 환경의 방해가 잦아 원하는 시간에 잠들기 어려웠다.",
                "대부분의 주에 일정·환경 문제로 수면 시간이나 환경을 안정시키기 어려웠다."
            )
            "주관적 수면의 질과 회복감" -> listOf(
                "자고 일어나면 대체로 쉰 느낌이 들고 수면에 만족한다.",
                "가끔 개운하지 않거나 잠들기 전 걱정이 생겼다.",
                "수면 만족도와 회복감이 날마다 달라지는 편이다.",
                "개운하지 않은 날이 잦고 다음 밤의 수면도 신경 쓰였다.",
                "대부분의 날 충분히 회복되지 않았다고 느끼거나 잠들기 전부터 걱정했다."
            )
            "낮 시간 기능과 졸림" -> listOf(
                "낮 동안 깨어 있고 집중하는 데 수면으로 인한 불편이 거의 없다.",
                "긴 하루나 특정 시간대에만 졸음이나 집중 저하가 나타났다.",
                "몇 차례 졸음이나 기억·집중의 어려움이 활동에 영향을 주었다.",
                "낮 시간 졸림이 잦아 업무·학업·대화를 이어가는 데 힘이 들었다.",
                "깨어 있어야 할 때도 졸거나 잠들 뻔해 일상 활동을 유지하기 어려웠다."
            )
            else -> null
        }
        if (test.route == 130) return when (question.domain) {
            "원치 않는 기억과 재경험" -> listOf(
                "관련 기억·꿈·감각이 떠올라도 불편함이나 압도감은 거의 없다.",
                "기억이나 단서가 드물게 떠올랐지만 잠시 지나면 현재 활동으로 돌아왔다.",
                "기억이나 단서가 반복되어 감정 또는 몸의 반응을 알아차리는 일이 있었다.",
                "생생한 기억이나 강한 반응이 자주 나타나 집중과 일상 흐름을 흔들었다.",
                "기억·꿈·단서가 크게 압도해 현재 상황에 머물거나 일상을 이어가기 어려웠다."
            )
            "회피와 거리두기" -> listOf(
                "관련 생각·감정·장소를 일부러 피하거나 생활을 바꾸지 않았다.",
                "불편한 주제나 장소를 가끔 피했지만 원하는 활동은 대체로 이어갔다.",
                "기억을 떠올리지 않으려 애쓰거나 일부 대화·활동을 줄인 적이 있다.",
                "관련 감정·장소·사람을 피하느라 만남이나 일정을 자주 조정했다.",
                "불편한 기억을 피하려고 중요한 활동이나 관계까지 지속적으로 제한했다."
            )
            "감정·생각과 관계의 변화" -> listOf(
                "자신·세상·가까운 사람을 바라보는 방식에 뚜렷한 변화가 없다.",
                "가끔 경계하거나 감정적으로 멀어지는 순간이 있었지만 오래 이어지지 않았다.",
                "신뢰·자기평가·감정 표현 중 일부가 상황에 따라 달라졌다.",
                "여러 관계나 상황에서 경계·거리감·자기비난이 반복되어 불편했다.",
                "감정과 관계의 변화가 오래 이어져 가까운 사람과 일상을 유지하기 어려웠다."
            )
            "경계·각성과 일상 영향" -> listOf(
                "주변을 계속 살피거나 쉽게 놀라는 반응이 생활에 남지 않았다.",
                "특정 자극에 가끔 놀라거나 긴장했지만 금방 진정할 수 있었다.",
                "몇 차례 경계·예민함 때문에 잠이나 집중에 차이가 생겼다.",
                "주변을 살피고 놀람을 진정시키는 데 자주 에너지가 들었다.",
                "긴장과 경계가 대부분의 날 이어져 수면·업무·관계 등 생활 전반에 영향을 주었다."
            )
            else -> null
        }
        if (test.route == Theme2Routes.BPD_TEST) return when (question.domain) {
            "감정의 강도와 회복" -> listOf(
                "감정이 흔들려도 이유를 파악하고 평소 상태로 돌아오는 편이다.",
                "일부 상황에서만 감정이 커지거나 회복이 늦어졌다.",
                "상황과 관계에 따라 감정의 강도와 회복 시간이 달라진다.",
                "감정이 크게 흔들리거나 오래 남아 다음 행동에 영향을 주는 일이 잦다.",
                "작은 자극에도 감정이 크게 출렁이고 원래 상태로 돌아오기까지 오래 걸린다."
            )
            "관계의 안정감과 거리" -> listOf(
                "상대의 반응이 달라져도 관계에 대한 생각과 거리를 대체로 안정적으로 유지한다.",
                "가끔 관계를 걱정하지만 다른 설명을 생각하거나 기다릴 수 있다.",
                "가까워지고 싶은 마음과 거리를 두고 싶은 마음이 상황에 따라 달라진다.",
                "갈등이나 반응 변화 뒤 상대를 바라보는 마음이 자주 달라진다.",
                "작은 거리감이나 반응 변화에도 관계가 불안정하다고 크게 느끼는 편이다."
            )
            "자기 이미지와 정체감" -> listOf(
                "자신의 가치와 중요하게 여기는 기준을 대체로 일관되게 느낀다.",
                "특정한 실패나 평가 뒤에 잠시 자신감이 흔들린다.",
                "환경이나 관계에 따라 자신에 대한 느낌이 달라지는 때가 있다.",
                "비판이나 실패 뒤 자기평가가 크게 달라지는 일이 잦다.",
                "내가 어떤 사람인지와 무엇을 중요하게 여기는지에 대한 감각이 자주 크게 흔들린다."
            )
            "충동과 행동 조절" -> listOf(
                "감정이 강해져도 행동하기 전에 멈추고 결과를 살펴보는 편이다.",
                "일부 상황에서만 평소보다 빠르게 말하거나 행동한다.",
                "감정과 상황에 따라 즉시 행동할 때와 멈춰 생각할 때가 나뉜다.",
                "불편한 감정을 줄이려고 즉시 행동한 뒤 부담이나 후회를 느끼는 일이 잦다.",
                "소비·연락·말다툼 등에서 감정에 따라 행동하고 그 결과가 반복해서 부담으로 남는다."
            )
            else -> null
        }
        if (test.route == Theme2Routes.AUTISM_TEST) return when (question.domain) {
            "사회적 의사소통" -> listOf(
                "말의 뜻·대화 차례·표정과 목소리의 신호를 대체로 자연스럽게 파악한다.",
                "익숙하지 않은 사람이나 상황에서만 신호를 한 번 더 확인한다.",
                "상대나 대화 맥락에 따라 말의 의도와 비언어적 신호를 파악하는 데 차이가 있다.",
                "대화의 흐름과 상대의 표현을 이해하기 위해 의식적으로 단서를 살피는 일이 잦다.",
                "여러 상황에서 말의 숨은 뜻과 대화 신호를 해석하는 데 지속적인 노력이 필요하다."
            )
            "변화와 예측 가능성" -> listOf(
                "일정이나 익숙한 순서가 바뀌어도 비교적 쉽게 적응한다.",
                "갑작스러운 변화가 가끔 부담스럽지만 시간이 지나면 적응한다.",
                "변화의 크기와 준비 여부에 따라 적응하기 쉬운 정도가 달라진다.",
                "예상하지 못한 일정이나 방식의 변화가 생기면 적응에 시간이 자주 필요하다.",
                "익숙한 순서가 바뀌거나 준비되지 않은 일이 생기면 생활 흐름을 유지하기 어렵다."
            )
            "관심의 집중과 반복" -> listOf(
                "관심 주제와 활동을 상황에 맞게 바꾸고 반복 행동에 크게 의존하지 않는다.",
                "흥미로운 주제에 잠시 깊이 몰입하지만 필요하면 다른 활동으로 옮길 수 있다.",
                "관심 분야에 몰입하는 정도와 반복 방식의 필요가 주제·상황에 따라 달라진다.",
                "관심 주제의 세부 내용을 오래 파고들거나 익숙한 반복 방식에서 안정감을 얻는 일이 잦다.",
                "특정 관심에 깊이 몰입하고 반복되는 방식이나 순서를 유지하는 것이 생활에서 중요한 편이다."
            )
            "감각 경험과 환경" -> listOf(
                "소리·빛·냄새·촉감 등 주변 자극을 대체로 편안하게 받아들인다.",
                "특정 자극이 가끔 거슬리지만 일상 활동은 이어갈 수 있다.",
                "자극의 종류와 환경에 따라 편안함과 피로감의 차이가 크다.",
                "여러 자극이 겹치면 피로가 쌓여 조용한 환경에서 쉬고 싶어진다.",
                "감각 자극이 강하게 느껴져 장소·활동을 조정하거나 회복 시간을 확보해야 한다."
            )
            "생활 기능 영향" -> listOf(
                "이러한 특징 때문에 일상에 별도의 노력이나 조정이 거의 필요하지 않다.",
                "가끔 불편하지만 대체로 혼자 조정하며 일상을 이어갈 수 있다.",
                "상황에 따라 추가 노력이나 주변의 조정이 필요하다.",
                "학교·일·관계 등 여러 환경에서 지속적인 조정이나 지원이 필요하다.",
                "일상 주요 영역에서 어려움이 반복되어 꾸준한 지원이나 환경 조정이 필요하다."
            )
            "발달 시기와 생활 영향" -> listOf(
                "이러한 특징이 어린 시절부터 이어졌다고 느끼지 않는다.",
                "어린 시절 비슷한 경험이 드물게 있었지만 지속적이지 않았다.",
                "어린 시절 경험이나 여러 환경에서의 반복 여부를 분명히 판단하기 어렵다.",
                "어린 시절부터 여러 시기나 환경에서 비슷한 경험이 이어져 왔다.",
                "어린 시절부터 현재까지 다양한 환경에서 반복되어 생활에 영향을 주었다."
            )
            else -> null
        }

        return null
    }

    private fun withQualitativeResponseDetails(
        test: DraftTest,
        question: DraftQuestion,
        rule: DraftQuestionRule
    ): DraftQuestionRule {
        val details = qualitativeResponseDetails(test, question) ?: return rule
        if (rule.mode != DraftAnswerMode.SINGLE_CHOICE || details.size != rule.options.size) return rule
        return rule.copy(options = rule.options.mapIndexed { index, option ->
            option.copy(text = "${option.text} · ${details[index]}")
        })
    }

    internal fun hasExplicitItemOrFacetRule(test: DraftTest, question: DraftQuestion): Boolean =
        customRule(question.id) != null || domainSpecificRule(test, question) != null

    fun ruleFor(test: DraftTest, question: DraftQuestion): DraftQuestionRule {
        val id = question.id
        val custom = customRule(id)
        if (custom != null) return withQualitativeResponseDetails(test, question, custom)

        val itemProfile = domainSpecificRule(test, question)
        if (itemProfile != null) return withQualitativeResponseDetails(test, question, itemProfile)

        val options = test.options.mapIndexed { index, label ->
            DraftAnswerOption(label, index)
        }
        check(options.size >= 2) {
            "Missing item-specific rule for ${question.id} in ${test.title}: no usable fallback answer scale"
        }
        val metric = when (test.route) {
            118, 119, 124, 125, 126, 129 -> EvidenceMetric.FREQUENCY
            120, 121, 130 -> EvidenceMetric.IMPACT
            else -> EvidenceMetric.AGREEMENT
        }
        val meaning = when {
            test.route == 123 || id.startsWith("EMO-") -> DraftSignalMeaning.PERSONAL_RESOURCE
            test.route == 122 || test.route == Theme2Routes.BPD_TEST -> DraftSignalMeaning.PATTERN_ENDORSEMENT
            id.startsWith("EMP-") && id !in setOf("EMP-09", "EMP-10", "EMP-08") ->
                DraftSignalMeaning.PERSONAL_RESOURCE
            id.startsWith("EMP-09") || id.startsWith("EMP-10") ->
                DraftSignalMeaning.SYMPTOM_EXPERIENCE
            id.startsWith("AUT-") -> DraftSignalMeaning.PATTERN_ENDORSEMENT
            test.route == 124 && id in setOf("STR-07", "STR-09", "STR-10", "STR-11", "STR-12", "STR-19") ->
                DraftSignalMeaning.PERSONAL_RESOURCE
            else -> DraftSignalMeaning.SYMPTOM_EXPERIENCE
        }
        val polarity = when {
            id in setOf("SE-04", "SE-08", "SE-10", "SE-12", "SE-14", "SE-16",
                "EMO-08", "EMO-12", "EMP-04") -> DraftScorePolarity.REVERSE
            else -> DraftScorePolarity.FORWARD
        }
        val finalMeaning = meaning
        val finalOptions = if (finalMeaning == DraftSignalMeaning.CONTEXT_ONLY ||
            finalMeaning == DraftSignalMeaning.SAFETY_CHECK) {
            options.map { it.copy(score = null, safetyConcern = false) }
        } else options
        return withQualitativeResponseDetails(test, question, DraftQuestionRule(
            options = finalOptions,
            meaning = finalMeaning,
            polarity = if (finalMeaning == DraftSignalMeaning.CONTEXT_ONLY) DraftScorePolarity.NONE else polarity,
            metric = metric,
            interpretation = when (finalMeaning) {
                DraftSignalMeaning.SYMPTOM_EXPERIENCE -> "경험의 빈도·불편·생활 영향에 관한 자기보고"
                DraftSignalMeaning.PERSONAL_RESOURCE -> "개인이 활용하거나 경험하는 심리적 자원·기술에 관한 자기보고"
                DraftSignalMeaning.PATTERN_ENDORSEMENT -> "특정 경험·선호 패턴에 대한 동의 정도이며 좋고 나쁨의 점수가 아님"
                DraftSignalMeaning.CONTEXT_ONLY -> "개별 맥락을 설명하기 위한 정보이며 점수에 합산하지 않음"
                DraftSignalMeaning.SAFETY_CHECK -> "안전 확인 정보이며 점수에 합산하지 않음"
            }
        ))
    }

    /**
     * Explicit profile for questions without a hand-authored item override.
     * The profile is selected by the assessment's measured facet, not by a
     * catch-all route score. Item overrides above remain authoritative.
     */
    private fun interpretationFor(
        meaning: DraftSignalMeaning,
        metric: EvidenceMetric,
        domain: String? = null
    ): String {
        val metricDescription = when (metric) {
            EvidenceMetric.FREQUENCY -> "경험 빈도"
            EvidenceMetric.OCCURRENCE_COUNT -> "서로 구분되는 변화 시기의 발생 횟수"
            EvidenceMetric.OBSERVATION_COUNT -> "주변 사람이 평소와 다른 변화를 알아차렸다고 언급한 횟수"
            EvidenceMetric.AGREEMENT -> "진술과 자신의 경험이 얼마나 가까운지"
            EvidenceMetric.IMPACT -> "일상에 미친 영향"
            EvidenceMetric.DURATION -> "경험의 지속 기간"
            EvidenceMetric.EXPERIENCE_INTENSITY -> "경험의 강도"
            EvidenceMetric.QUANTITY -> if (meaning == DraftSignalMeaning.PERSONAL_RESOURCE) {
                "자원 활용량"
            } else {
                "술을 마신 날의 음주량"
            }
            EvidenceMetric.DIRECTIONAL_PREFERENCE -> "선호 방향"
            EvidenceMetric.ENDORSED_BEHAVIOR -> "행동 경험"
        }
        val higherSignal = when (metric) {
            EvidenceMetric.FREQUENCY -> "경험이 더 자주 나타나거나 해당 자원을 더 자주 활용했다"
            EvidenceMetric.OCCURRENCE_COUNT -> "서로 구분되는 변화 시기가 더 많이 있었다고 보고했다"
            EvidenceMetric.OBSERVATION_COUNT -> "주변 사람이 평소와 다른 변화를 알아차렸다고 언급한 횟수가 더 많았다"
            EvidenceMetric.AGREEMENT -> "해당 설명에 더 가깝다고 응답했다"
            EvidenceMetric.IMPACT -> "일상에 미친 부담이 더 컸다"
            EvidenceMetric.DURATION -> "경험이 더 오래 이어졌다"
            EvidenceMetric.EXPERIENCE_INTENSITY -> "경험을 더 강하게 느꼈다"
            EvidenceMetric.QUANTITY -> if (meaning == DraftSignalMeaning.PERSONAL_RESOURCE) {
                "해당 자원의 활용량이 더 많았다"
            } else {
                "술을 마신 날의 음주량이 더 많았다"
            }
            EvidenceMetric.DIRECTIONAL_PREFERENCE -> "특정 선호 방향이 더 뚜렷했다"
            EvidenceMetric.ENDORSED_BEHAVIOR -> "해당 행동 경험을 더 강하게 보고했다"
        }
        val subject = domain?.let { "${it} 영역에서 " } ?: "이 문항은 "
        return when (meaning) {
            DraftSignalMeaning.SYMPTOM_EXPERIENCE ->
                "${subject}${metricDescription}를 살펴보는 자기보고 신호입니다. 높은 값은 ${higherSignal}는 뜻이며 진단을 의미하지 않습니다."
            DraftSignalMeaning.PERSONAL_RESOURCE ->
                "${subject}${metricDescription}를 통해 활용 가능한 심리적 자원을 살펴봅니다. 높은 값은 ${higherSignal}는 방향입니다."
            DraftSignalMeaning.PATTERN_ENDORSEMENT ->
                "${subject}${metricDescription}를 통해 반복되는 경험이나 선호 패턴을 살펴봅니다. 높은 값은 ${higherSignal}는 방향이며 진단을 뜻하지 않습니다."
            DraftSignalMeaning.CONTEXT_ONLY, DraftSignalMeaning.SAFETY_CHECK ->
                "${subject}맥락 또는 안전 확인 정보이며 종합 점수에 합산하지 않습니다."
        }
    }

    private fun domainSpecificRule(test: DraftTest, question: DraftQuestion): DraftQuestionRule? {
        val domain = question.domain
        val profile = when (test.route) {
            118 -> EvidenceMetric.FREQUENCY to DraftSignalMeaning.SYMPTOM_EXPERIENCE
            119 -> EvidenceMetric.FREQUENCY to DraftSignalMeaning.SYMPTOM_EXPERIENCE
            120 -> EvidenceMetric.IMPACT to DraftSignalMeaning.SYMPTOM_EXPERIENCE
            121 -> EvidenceMetric.IMPACT to DraftSignalMeaning.SYMPTOM_EXPERIENCE
            122 -> EvidenceMetric.AGREEMENT to DraftSignalMeaning.PATTERN_ENDORSEMENT
            123 -> EvidenceMetric.AGREEMENT to DraftSignalMeaning.PERSONAL_RESOURCE
            124 -> if (question.id == "STR-07" || domain.contains("대처 자원")) {
                EvidenceMetric.FREQUENCY to DraftSignalMeaning.PERSONAL_RESOURCE
            } else EvidenceMetric.FREQUENCY to DraftSignalMeaning.SYMPTOM_EXPERIENCE
            125 -> EvidenceMetric.FREQUENCY to DraftSignalMeaning.SYMPTOM_EXPERIENCE
            126 -> EvidenceMetric.FREQUENCY to DraftSignalMeaning.SYMPTOM_EXPERIENCE
            127 -> EvidenceMetric.FREQUENCY to DraftSignalMeaning.SYMPTOM_EXPERIENCE
            128 -> if (domain.contains("식사 리듬")) {
                EvidenceMetric.FREQUENCY to DraftSignalMeaning.PATTERN_ENDORSEMENT
            } else EvidenceMetric.FREQUENCY to DraftSignalMeaning.SYMPTOM_EXPERIENCE
            129 -> EvidenceMetric.FREQUENCY to DraftSignalMeaning.SYMPTOM_EXPERIENCE
            130 -> EvidenceMetric.IMPACT to DraftSignalMeaning.SYMPTOM_EXPERIENCE
            131 -> EvidenceMetric.FREQUENCY to DraftSignalMeaning.PATTERN_ENDORSEMENT
            Theme2Routes.BPD_TEST -> EvidenceMetric.AGREEMENT to DraftSignalMeaning.PATTERN_ENDORSEMENT
            Theme2Routes.EMOTION_TEST -> EvidenceMetric.AGREEMENT to DraftSignalMeaning.PERSONAL_RESOURCE
            Theme2Routes.EMPATHY_TEST -> EvidenceMetric.AGREEMENT to when {
                question.id in setOf("EMP-17", "EMP-18") ->
                    DraftSignalMeaning.PERSONAL_RESOURCE
                question.id == "EMP-08" ->
                    DraftSignalMeaning.PATTERN_ENDORSEMENT
                domain.contains("불편감") ->
                    DraftSignalMeaning.SYMPTOM_EXPERIENCE
                else -> DraftSignalMeaning.PERSONAL_RESOURCE
            }
            Theme2Routes.AUTISM_TEST -> EvidenceMetric.AGREEMENT to DraftSignalMeaning.PATTERN_ENDORSEMENT
            else -> return null
        }
        val options = test.options.mapIndexed { index, label -> DraftAnswerOption(label, index) }
        if (options.size < 2) return null
        val polarity = when {
            question.id in setOf("SE-04", "SE-08", "SE-10", "SE-12", "SE-14", "SE-16",
                "EMO-08", "EMO-12", "EMP-04") -> DraftScorePolarity.REVERSE
            else -> DraftScorePolarity.FORWARD
        }
        val (metric, meaning) = profile
        val interpretation = interpretationFor(meaning, metric, domain)
        return DraftQuestionRule(
            options = options,
            meaning = meaning,
            polarity = polarity,
            metric = metric,
            interpretation = interpretation
        )
    }

    private fun customRule(id: String): DraftQuestionRule? {
        fun scored(
            options: List<DraftAnswerOption>,
            metric: EvidenceMetric,
            meaning: DraftSignalMeaning = DraftSignalMeaning.SYMPTOM_EXPERIENCE,
            interpretation: String? = null
        ): DraftQuestionRule {
            return DraftQuestionRule(
                options = options, meaning = meaning, metric = metric,
                interpretation = interpretation ?: interpretationFor(meaning, metric)
            )
        }
        fun context(
            options: List<String>,
            mode: DraftAnswerMode = DraftAnswerMode.SINGLE_CHOICE,
            exclusiveLast: Int = 0
        ) = DraftQuestionRule(
            options = options.map { DraftAnswerOption(it) },
            mode = mode,
            meaning = DraftSignalMeaning.CONTEXT_ONLY,
            polarity = DraftScorePolarity.NONE,
            metric = EvidenceMetric.ENDORSED_BEHAVIOR,
            interpretation = "상황을 설명하기 위한 맥락 정보이며 위험도나 성향 점수에 합산하지 않습니다.",
            exclusiveOptionIndexes = if (exclusiveLast > 0) (options.size - exclusiveLast until options.size).toSet() else emptySet()
        )

        return when (id) {
            "ALC-13" -> scored(monthlyFrequency, EvidenceMetric.FREQUENCY)
            "ALC-14", "ALC-15", "ALC-16", "ALC-17", "ALC-18", "ALC-19" ->
                scored(monthlyFrequency, EvidenceMetric.FREQUENCY)
            "ALC-11" -> scored(listOf(
                DraftAnswerOption("없었다", 0), DraftAnswerOption("한 번 있었다", 1),
                DraftAnswerOption("2~3회 있었다", 2), DraftAnswerOption("4~5회 있었다", 3),
                DraftAnswerOption("6회 이상 있었다", 4)
            ), EvidenceMetric.OCCURRENCE_COUNT,
                interpretation = "음주로 인해 약속·일·학업·돌봄·관계에 차질이나 갈등이 발생한 횟수입니다. 음주량이나 음주 빈도와는 별도 지표이며 위험도나 진단을 뜻하지 않습니다.")
            "ALC-20" -> scored(listOf(
                DraftAnswerOption("없었다", 0), DraftAnswerOption("한 번 있었다", 1),
                DraftAnswerOption("2~3회 있었다", 2), DraftAnswerOption("4~5회 있었다", 3),
                DraftAnswerOption("6회 이상 있었다", 4)
            ), EvidenceMetric.OCCURRENCE_COUNT,
                interpretation = "음주로 인해 맡은 일이나 약속을 제때 수행하지 못한 발생 횟수입니다. 음주량이나 음주 빈도와는 별도 지표이며 위험도나 진단을 뜻하지 않습니다.")
            "ATE-17", "ATE-18", "ATE-19" ->
                scored(frequency, EvidenceMetric.FREQUENCY, DraftSignalMeaning.PERSONAL_RESOURCE)
            "ATE-20" -> scored(frequency, EvidenceMetric.FREQUENCY)
            "PAN-18", "PAN-19", "PAN-20", "PAN-21", "PAN-22", "PAN-23" ->
                scored(monthlyFrequency, EvidenceMetric.FREQUENCY)
            "PAN-24" -> scored(monthlyFrequency, EvidenceMetric.FREQUENCY)
            "BIP-18", "BIP-19", "BIP-20", "BIP-21", "BIP-22", "BIP-23" ->
                scored(monthlyFrequency, EvidenceMetric.FREQUENCY, DraftSignalMeaning.PATTERN_ENDORSEMENT)
            "BIP-24" -> scored(listOf(
                DraftAnswerOption("해당 시기가 없었다", 0), DraftAnswerOption("하루 이내", 1),
                DraftAnswerOption("2~3일", 2), DraftAnswerOption("4~6일", 3),
                DraftAnswerOption("일주일 이상", 4), unsure
            ), EvidenceMetric.DURATION, DraftSignalMeaning.PATTERN_ENDORSEMENT)
            "AUT-22", "AUT-23" -> scored(listOf(
                DraftAnswerOption("별도 조정이나 추가 노력이 필요하지 않았다", 0),
                DraftAnswerOption("가끔 불편했지만 스스로 조정할 수 있었다", 1),
                DraftAnswerOption("상황에 따라 조정이나 추가 노력이 필요했다", 2),
                DraftAnswerOption("여러 환경에서 지속적인 조정이나 지원이 필요했다", 3),
                DraftAnswerOption("일상 주요 영역에서 지속적인 어려움과 지원 필요가 컸다", 4)
            ), EvidenceMetric.IMPACT, DraftSignalMeaning.SYMPTOM_EXPERIENCE)
            "OCD-13" -> scored(listOf(
                DraftAnswerOption("하루 15분 미만", 0),
                DraftAnswerOption("하루 15~30분", 1),
                DraftAnswerOption("하루 30~60분", 2),
                DraftAnswerOption("하루 1~3시간", 3),
                DraftAnswerOption("하루 3시간 이상", 4),
                unsure
            ), EvidenceMetric.DURATION,
                interpretation = "하루 중 반복 사고·행동이 차지한 시간 부담을 나타냅니다. 경험이 며칠간 이어진 기간과는 구분하며, 진단적 중증도를 뜻하지 않습니다.")
            "PAN-17" -> context(listOf(
                "시작한 뒤 몇 분 안에 가장 강해졌다",
                "10~30분 정도에 걸쳐 가장 강해졌다",
                "갑자기 치솟기보다 서서히 강해졌다",
                "기억하기 어렵다",
                "갑작스러운 불안 경험이 없었다"
            ))
            "AUT-17" -> scored(listOf(
                DraftAnswerOption("생활에 별다른 추가 노력이나 조정이 필요하지 않다", 0),
                DraftAnswerOption("가끔 불편하지만 대체로 혼자 조정할 수 있다", 1),
                DraftAnswerOption("상황에 따라 추가 노력이나 주변 조정이 필요하다", 2),
                DraftAnswerOption("여러 환경에서 지속적인 조정이나 지원이 필요하다", 3),
                DraftAnswerOption("일상 주요 영역에서 지속적인 어려움과 지원 필요가 크다", 4)
            ), EvidenceMetric.IMPACT, DraftSignalMeaning.SYMPTOM_EXPERIENCE)
            "TR-00" -> context(listOf("예", "아니오", "판단하기 어렵다"))
            "BIP-17" -> context(listOf("여러 변화가 같은 시기에 함께 나타났다", "각 변화가 서로 다른 시기에 나타났다", "기억하기 어렵다"))
            "ALC-01" -> scored(monthlyFrequency, EvidenceMetric.FREQUENCY)
            "ALC-02" -> scored(listOf(
                DraftAnswerOption("보통 1잔 이하", 0),
                DraftAnswerOption("보통 2~3잔", 1),
                DraftAnswerOption("보통 4~5잔", 2),
                DraftAnswerOption("보통 6~7잔", 3),
                DraftAnswerOption("보통 8잔 이상", 4), unsure
            ), EvidenceMetric.QUANTITY)
            "ALC-03", "ALC-05", "ALC-06", "ALC-08", "ALC-09", "ALC-10" ->
                scored(monthlyFrequency, EvidenceMetric.FREQUENCY)
            "ALC-04" -> context(listOf(
                "모임·식사 자리", "혼자 쉬는 시간", "긴장·속상함 등 감정을 줄이고 싶을 때",
                "습관적으로 마시던 시간대", "기념일·특별한 상황", "기타", "해당 없음", "판단하기 어려움"
            ), DraftAnswerMode.MULTI_SELECT, exclusiveLast = 2)
            "ALC-07" -> context(listOf(
                "줄이거나 쉬려고 시도한 적이 없다", "생각만 해보았다",
                "시도했지만 계획한 기간보다 일찍 중단했다",
                "계획한 기간 동안 줄이거나 쉬는 것을 이어갔다", "판단하기 어렵다"
            ))
            "ALC-11" -> scored(listOf(
                DraftAnswerOption("없었다", 0), DraftAnswerOption("한 번 있었다", 1),
                DraftAnswerOption("2~3회 있었다", 2), DraftAnswerOption("4~5회 있었다", 3),
                DraftAnswerOption("6회 이상 있었다", 4)
            ), EvidenceMetric.FREQUENCY)
            "ALC-12", "ATE-16", "MOOD-13" -> DraftQuestionRule(
                safetyOptions, meaning = DraftSignalMeaning.SAFETY_CHECK,
                polarity = DraftScorePolarity.NONE, metric = EvidenceMetric.IMPACT,
                interpretation = "안전 확인 항목입니다. 전체 점수나 진단 판단에 합산하지 않습니다."
            )

            "ATE-01", "ATE-02", "ATE-04", "ATE-05", "ATE-06", "ATE-07", "ATE-08",
            "ATE-09", "ATE-10", "ATE-11", "ATE-12", "ATE-13", "ATE-14", "ATE-15" ->
                scored(frequency, EvidenceMetric.FREQUENCY)
            "ATE-03" -> scored(frequency, EvidenceMetric.FREQUENCY)
            "PAN-01", "PAN-02", "PAN-03", "PAN-04", "PAN-05", "PAN-06", "PAN-07",
            "PAN-08", "PAN-09", "PAN-10", "PAN-11", "PAN-12", "PAN-13", "PAN-14", "PAN-15" ->
                scored(monthlyFrequency, EvidenceMetric.FREQUENCY)
            "PAN-16" -> context(listOf(
                "수면 부족", "과로·휴식 부족", "카페인 섭취", "음주", "복용 약물의 시작·중단·변경",
                "신체 질환이나 몸 상태 변화", "큰 스트레스", "기타", "해당 없음", "판단하기 어려움"
            ), DraftAnswerMode.MULTI_SELECT, exclusiveLast = 2)

            "BIP-01", "BIP-02", "BIP-03", "BIP-04", "BIP-05", "BIP-06",
            "BIP-07", "BIP-08", "BIP-09", "BIP-10", "BIP-11", "BIP-12" ->
                scored(listOf(
                    DraftAnswerOption("없었다", 0), DraftAnswerOption("한 차례 있었다", 1),
                    DraftAnswerOption("두 차례 있었다", 2), DraftAnswerOption("세 차례 있었다", 3),
                    DraftAnswerOption("네 차례 이상 반복되었다", 4),
                    DraftAnswerOption("반복되었으나 횟수는 기억하기 어렵다", null), unsure
                ), EvidenceMetric.OCCURRENCE_COUNT, DraftSignalMeaning.PATTERN_ENDORSEMENT)
            "BIP-13" -> scored(listOf(
                DraftAnswerOption("해당 시기가 없었다", 0), DraftAnswerOption("하루 이내", 1),
                DraftAnswerOption("2~3일", 2), DraftAnswerOption("4~6일", 3),
                DraftAnswerOption("일주일 이상", 4), unsure
            ), EvidenceMetric.DURATION, DraftSignalMeaning.PATTERN_ENDORSEMENT)
            "BIP-14" -> scored(listOf(
                DraftAnswerOption("주변에서 다르다고 말한 적이 없다", 0),
                DraftAnswerOption("한 차례 들었다", 1), DraftAnswerOption("두 차례 들었다", 2),
                DraftAnswerOption("세 차례 들었다", 3), DraftAnswerOption("네 차례 이상 반복해서 들었다", 4),
                DraftAnswerOption("기억하기 어렵다", null)
            ), EvidenceMetric.OBSERVATION_COUNT, DraftSignalMeaning.PATTERN_ENDORSEMENT)
            "BIP-15" -> scored(listOf(
                DraftAnswerOption("생활에 영향이 없었다", 0), DraftAnswerOption("약간 신경 쓰이는 정도였다", 1),
                DraftAnswerOption("일부 일정이나 관계에 영향이 있었다", 2),
                DraftAnswerOption("여러 생활 영역에 뚜렷한 영향이 있었다", 3),
                DraftAnswerOption("감당하기 어려운 큰 영향이 있었다", 4)
            ), EvidenceMetric.IMPACT, DraftSignalMeaning.PATTERN_ENDORSEMENT)
            "BIP-16" -> context(listOf("별도의 기분·에너지 저하 시기는 없었다", "그런 시기가 있었다", "잘 모르겠다"))
            "BPD-25" -> context(listOf(
                "잠시 혼자 조용히 시간을 갖기",
                "믿을 수 있는 사람과 대화하기",
                "감정을 글이나 메모로 정리하기",
                "산책·호흡·가벼운 움직임으로 긴장 낮추기",
                "상황에서 잠시 거리를 둔 뒤 대화를 이어가기",
                "현재 도움이 된다고 느끼는 방법은 없다",
                "판단하기 어렵다"
            ), DraftAnswerMode.MULTI_SELECT, exclusiveLast = 2)
            else -> null
        }
    }

    fun optionsFor(test: DraftTest, question: DraftQuestion): List<DraftAnswerOption> =
        ruleFor(test, question).options

    fun selectedIndexes(test: DraftTest, question: DraftQuestion, encodedAnswer: Int): List<Int> {
        if (encodedAnswer < 0) return emptyList()
        val rule = ruleFor(test, question)
        return when (rule.mode) {
            DraftAnswerMode.SINGLE_CHOICE -> listOf(encodedAnswer).filter { it in rule.options.indices }
            DraftAnswerMode.MULTI_SELECT -> rule.options.indices.filter { index ->
                (encodedAnswer and (1 shl index)) != 0
            }
        }
    }

    fun encodeSelection(test: DraftTest, question: DraftQuestion, selected: Set<Int>): Int {
        val rule = ruleFor(test, question)
        val valid = selected.filter { it in rule.options.indices }
        return when (rule.mode) {
            DraftAnswerMode.SINGLE_CHOICE -> valid.firstOrNull() ?: -1
            DraftAnswerMode.MULTI_SELECT -> valid.fold(0) { mask, index -> mask or (1 shl index) }.takeIf { it != 0 } ?: -1
        }
    }

    fun isAnswered(test: DraftTest, question: DraftQuestion, encodedAnswer: Int): Boolean =
        selectedIndexes(test, question, encodedAnswer).isNotEmpty()

    fun isComplete(test: DraftTest, question: DraftQuestion, encodedAnswer: Int): Boolean =
        encodedAnswer == SKIPPED_ANSWER || isAnswered(test, question, encodedAnswer)

    fun disclaimerFor(test: DraftTest): String = when (test.route) {
        118 -> "이 응답만으로 우울증을 진단할 수 없습니다. 증상이 이어지면 전문가와 상의하세요."
        119 -> "불안 경험을 정리한 결과이며, 불안장애 진단을 대신하지 않습니다."
        120 -> "강박 관련 경험을 살펴본 결과로, 강박장애 여부는 전문가 평가가 필요합니다."
        121 -> "사회적 긴장과 회피 경험을 정리한 결과이며, 진단을 대신하지 않습니다."
        122 -> "관계 경험은 상대와 관계의 맥락에 따라 달라질 수 있습니다."
        123 -> "자기평가 방식은 상황과 경험에 따라 달라질 수 있으며, 고정된 성격을 뜻하지 않습니다."
        124 -> "최근 부담에 관한 자기보고 결과로, 스트레스의 원인을 진단하지 않습니다."
        125 -> "선택한 역할에서의 경험을 반영하며, 다른 역할이나 시기에는 다를 수 있습니다."
        126 -> "수면 경험을 정리한 결과입니다. 문제가 이어지면 의료진과 상의하세요."
        127 -> "음주 경험을 돌아보는 결과입니다. 조절이 어렵거나 안전이 걱정되면 전문 지원을 받으세요."
        128 -> "식사와 신체 경험을 정리한 결과입니다. 건강 문제가 우려되면 의료 전문가와 상의하세요."
        129 -> "갑작스러운 불안 반응을 정리한 결과로, 공황장애 진단을 대신하지 않습니다."
        130 -> "외상 관련 반응을 살펴본 결과입니다. 현재 고통이 크면 전문가의 도움을 받으세요."
        131 -> "기분·에너지 변화의 자기보고 결과로, 양극성장애 진단을 대신하지 않습니다."
        Theme2Routes.BPD_TEST -> "관계와 감정 경험을 정리한 결과로, 성격장애 진단을 대신하지 않습니다."
        Theme2Routes.EMOTION_TEST -> "감정을 알아차리고 표현하는 방식에 관한 자기이해 결과입니다."
        Theme2Routes.EMPATHY_TEST -> "공감 방식은 관계와 상황에 따라 달라질 수 있습니다."
        Theme2Routes.AUTISM_TEST -> "발달 특성에 관한 자기보고 결과로, 진단은 발달력과 전문가 평가를 통해 확인해야 합니다."
        else -> "이 결과는 자기이해를 돕기 위한 설명이며, 전문적인 진단을 대신하지 않습니다."
    }

    fun analyze(test: DraftTest, answers: List<Int>, selectedContext: String? = null): DraftAssessmentResult {
        val evidence = test.questions.mapIndexedNotNull { index, question ->
            val rule = ruleFor(test, question)
            val selected = selectedIndexes(test, question, answers.getOrNull(index) ?: -1)
            if (selected.isEmpty()) return@mapIndexedNotNull null
            val selectedOptions = selected.map { rule.options[it] }
            val rawScores = selectedOptions.mapNotNull { it.score }
            val interpreted = if (rule.polarity == DraftScorePolarity.NONE || rawScores.isEmpty()) null
                else rawScores.map { if (rule.polarity == DraftScorePolarity.REVERSE) 4 - it else it }.average()
            val tags = AssessmentEvidenceTagger.forDraft(test, question)
            val selectedChoiceTags = selected.map { choiceIndex ->
                AssessmentEvidenceTagger.forDraftChoice(test, question, choiceIndex)
            }
            DraftAnswerEvidence(
                questionId = question.id, domain = question.domain, prompt = question.prompt,
                selectedTexts = selectedOptions.map { it.text }, selectedScores = rawScores.takeIf { rule.polarity != DraftScorePolarity.NONE }.orEmpty(),
                interpretedScore = interpreted, meaning = rule.meaning, metric = rule.metric,
                contextTags = tags.contextTags, questionTags = tags, choiceTags = selectedChoiceTags,
                safetyConcern = selectedOptions.any { it.safetyConcern }
            )
        }
        // The assessment authoring order is the intended reading flow; alphabetical
        // domain sorting can place consequences before context or core measurements.
        val domainOrder = mutableMapOf<Triple<String, DraftSignalMeaning, EvidenceMetric>, Int>()
        test.questions.forEachIndexed { index, question ->
            val rule = ruleFor(test, question)
            val key = Triple(question.domain, rule.meaning, rule.metric)
            if (key !in domainOrder) domainOrder[key] = index
        }
        val grouped = evidence.groupBy { Triple(it.domain, it.meaning, it.metric) }
        val domains = grouped.map { (key, items) ->
            val scored = items.mapNotNull { it.interpretedScore }
            val total = test.questions.count { q ->
                q.domain == key.first && ruleFor(test, q).meaning == key.second && ruleFor(test, q).metric == key.third
            }
            DraftDomainResult(
                domain = key.first, meaning = key.second, metric = key.third,
                meanScore = scored.takeIf { it.isNotEmpty() }?.average(),
                scoredCount = scored.size,
                answered = items.size, total = total,
                scoredCoverage = if (total == 0) 0.0 else scored.size.toDouble() / total,
                evidence = items
            )
        }.sortedBy { domainOrder[Triple(it.domain, it.meaning, it.metric)] ?: Int.MAX_VALUE }
        val safetyFlags = evidence.filter { it.safetyConcern }
        // Keep every answered safety item in the report, including a no-concern response.
        // The selected answer controls the guidance; only a positive concern sets safetyFlags.
        val safetyContext = evidence.filter { item ->
            item.meaning == DraftSignalMeaning.SAFETY_CHECK
        }
        val patterns = analyzePatterns(evidence)
        val crossDomain = analyzeCrossDomain(domains)
        val answered = test.questions.indices.count { isAnswered(test, test.questions[it], answers.getOrNull(it) ?: -1) }
        val coverage = if (test.questions.isEmpty()) 0.0 else answered.toDouble() / test.questions.size
        val context = selectedContext?.takeIf { it.isNotBlank() }
        val baseResult = DraftAssessmentResult(
            route = test.route, title = test.title, answered = answered, total = test.questions.size,
            coverage = coverage, domains = domains, safetyFlags = safetyFlags, patternFindings = patterns,
            crossDomainFindings = crossDomain, selectedContext = context, generalText = "", professionalText = "",
            disclaimer = disclaimerFor(test)
        )
        val evidenceProfile = AssessmentEvidenceProfileBuilder.fromDraft(test, baseResult)
        val storySections = AssessmentNarrativeStoryComposer.compose(
            evidenceProfile,
            AssessmentNarrativeStoryMatcher.match(evidenceProfile)
        )
        val generalStories = storySections.joinToString("\n\n") { it.generalText }.ifBlank { null }
        val professionalStories = storySections.joinToString("\n\n") { it.professionalText }.ifBlank { null }
        val generalPatterns = AssessmentNarrativeInsightComposer.compose(evidenceProfile, professional = false)
        val professionalPatterns = AssessmentNarrativeInsightComposer.compose(evidenceProfile, professional = true)
        val general = generalNarrative(test, domains, coverage, safetyContext, context, generalStories, generalPatterns)
        val professional = professionalNarrative(test, domains, coverage, safetyContext, context, professionalStories, professionalPatterns)
        // A report may synthesize answer signals, but it must never reproduce a selected option verbatim.
        val selectedAnswerTexts = evidence.asSequence()
            .flatMap { it.selectedTexts.asSequence() }
            .filter { it.length >= 16 }
            .distinct()
            .sortedByDescending { it.length }
            .toList()
        val safeGeneral = selectedAnswerTexts.fold(general) { report, answer ->
            report.replace(answer, "응답 내용")
        }
        val safeProfessional = selectedAnswerTexts.fold(professional) { report, answer ->
            report.replace(answer, "응답 내용")
        }
        return baseResult.copy(
            generalText = AssessmentNarrativeStylePolisher.polish(safeGeneral),
            professionalText = AssessmentNarrativeStylePolisher.polish(safeProfessional)
        )
    }

    private fun narrativeEvidence(domain: DraftDomainResult): List<AssessmentNarrativeEvidence> =
        domain.evidence.map { item ->
            AssessmentNarrativeEvidence(
                domain = domain.domain,
                prompt = item.prompt,
                selectedText = item.selectedTexts.joinToString(" "),
                score = item.interpretedScore,
                meaning = item.meaning.name,
                metric = item.metric,
                contextTags = item.contextTags,
                // No draft facet has an approved cross-domain comparison group yet.
                // Matching response metrics alone do not establish matching constructs.
                comparisonGroup = null,
                comparisonValue = null
            )
        }

    private fun profileStory(domains: List<DraftDomainResult>, professional: Boolean): String? =
        AssessmentNarrativeEngine.profileStory(domains.flatMap(::narrativeEvidence), professional)

    private fun domainNarratives(
        entries: List<DraftDomainResult>, professional: Boolean,
        statedMeasurementBoundaries: MutableSet<String>? = null
    ): String {
        // A single domain can contain separate meanings/metrics (for example,
        // empathy discomfort and coping resources). Introduce its lived scene once,
        // while keeping the professional measurement summary as a separate sentence.
        val sharedScenePrefix = entries.firstOrNull()?.domain?.let { domain ->
            if (professional) "${professionalStoryScene(domain)}\n" else "${storyScene(domain)} "
        }
        var sceneIncluded = false
        return entries.joinToString("\n\n") { domain ->
            val narrative = domainNarrative(domain, professional, statedMeasurementBoundaries)
            if (sharedScenePrefix != null && !sceneIncluded && narrative.startsWith(sharedScenePrefix)) {
                sceneIncluded = true
                narrative
            } else if (sharedScenePrefix != null && sceneIncluded) {
                narrative.removePrefix(sharedScenePrefix)
            } else {
                narrative
            }
        }
    }

    /**
     * Assessment-specific reading frame for the first report-design batch.
     * The existing narrative voice and domain paragraphs remain intact; this adds
     * the construct-specific lens and, in professional reports, the actual scale boundary.
     */
    private fun assessmentSpecificReadingFrame(test: DraftTest, professional: Boolean): String? =
        when (test.route) {
            118 -> if (professional) {
                "측정 구조와 해석 범위\n0~4 범주는 최근 2주 동안 각 경험이 나타난 날의 빈도 구간을 뜻합니다. 이는 감정의 강도나 임상적 진단을 직접 나타내지 않습니다."
            } else {
                "읽을 핵심\n눈을 뜨자마자 하루가 길게 느껴지는 날이 있는가 하면, 평소 좋아하던 일에 다시 마음이 움직이는 날도 있어요. 하루가 늘 같은 빛깔인 것은 아니에요. 기분과 흥미, 잠과 몸의 리듬, 생각과 관계는 서로 다른 생활의 모습을 보여 줍니다. 어느 부분의 부담이 큰지에 따라 돌봄의 출발점도 달라질 수 있어요."
            }
            119 -> if (professional) {
                "측정 구조와 해석 범위\n걱정·긴장·초조·회피는 최근 2주 동안 경험이 나타난 날의 빈도를 0~4 범주로 구분합니다. 이 범주는 반응의 원인이나 불안장애 진단을 의미하지 않습니다."
            } else {
                "읽을 핵심\n문득 떠오른 걱정 하나. 그 생각이 계속 이어지는 경우와 몸이 먼저 긴장하는 경우는 서로 다른 경험이에요. 걱정이 많다는 말만으로는 그 차이를 알기 어려워요. 기다림이 유난히 힘든지, 결정이나 시작을 미루게 되는지까지 살펴보면 불안이 일상에 남기는 모습이 한층 선명해집니다."
            }
            130 -> if (professional) {
                "측정 구조와 해석 범위\n외상 관련 반응은 최근 한 달의 불편감과 일상 영향의 정도를 0~4 순서형 범주로 구분합니다. 범주 간 간격이 같다고 가정하지 않으며, 발생 빈도와도 다른 지표입니다. 사건 맥락 정보는 점수에 합산하지 않고, 이 결과만으로 외상 사건 기준이나 PTSD 진단을 확정할 수 없습니다."
            } else {
                "읽을 핵심\n안전한 일상을 되찾는 과정에는 정해진 속도가 없습니다. 기억이 불쑥 떠오르는 경험, 그 기억과 거리를 두려는 마음, 감정과 관계의 변화, 경계와 각성은 각각 살펴야 할 반응입니다. 어느 한 모습만으로 그 사람의 전체 경험을 설명할 수는 없습니다. 지금 생활에 필요한 안정과 지원이 무엇인지에 초점을 맞춥니다."
            }
            120 -> if (professional) {
                "측정 구조와 해석 범위\n강박 관련 네 영역은 최근 한 달 동안의 불편감과 일상 영향의 정도를 0~4 순서형 범주로 나타냅니다. 반복 사고·행동이 하루를 차지하는 시간은 별도 지표로 다루며, 두 지표를 같은 의미로 합치지 않습니다. 이 결과는 강박장애 진단을 확정하지 않습니다."
            } else {
                "읽을 핵심\n문을 잠갔는지 한 번 더 확인하는 행동과 머릿속에서 원치 않는 생각이 떠나지 않는 경험은 같지 않습니다. 청결, 책임과 확인, 침투 사고, 정돈에 관한 각각의 불편감이 생활에 어느 정도 영향을 미치는지 구별해야 해요. 하루에 차지하는 시간 역시 별개의 이야기예요."
            }
            121 -> if (professional) {
                "측정 구조와 해석 범위\n사회적 상황에서 느낀 긴장·불편과 행동·참여에 미친 영향은 하나의 복합 척도에 담아 0~4 순서형 범주로 구분합니다. 두 요소를 각각의 강도로 분리하거나 범주 간 간격이 같다고 가정하지 않습니다. 이는 단순 발생 빈도나 타인의 실제 평가를 측정한 값이 아니며, 사회불안장애 진단을 확정하지 않습니다."
            } else {
                "읽을 핵심\n발표대에 서는 일과 친한 사람과 대화를 나누는 일. 둘 다 사람을 만나는 상황이지만 느끼는 긴장의 모습은 다를 수 있어요. 시선이 부담스럽다고 해서 꼭 대화까지 피하는 것은 아니죠. 다른 사람의 평가를 걱정하는 마음, 몸의 반응, 실제 참여의 어려움을 구별하면 상황마다 필요한 지원을 살피기 좋습니다."
            }
            122 -> if (professional) {
                "측정 구조와 해석 범위\n관계 불안과 친밀감 회피는 각각 별도로 산출하는 두 차원입니다. 한 차원의 점수가 다른 차원의 반대값을 뜻하지 않으며, 두 점수를 하나의 유형이나 진단으로 환산하지 않습니다. 선택한 관계 맥락은 점수와 분리해 해석합니다."
            } else {
                "읽을 핵심\n좋아하는 사람과 가까이 지내고 싶어도 혼자 마음을 정리할 시간이 필요할 수 있어요. 가까움을 잃을까 하는 걱정과 속마음을 나눌 때 느끼는 부담은 같은 마음이 아닙니다. 두 마음은 한 줄의 양 끝이 아니라 독립된 방향이에요. 그 조합은 관계를 가꾸는 방법을 생각할 단서이지 관계의 좋고 나쁨을 정하는 이름은 아니에요."
            }
            123 -> if (professional) {
                "측정 구조와 해석 범위\n자기존중감은 자기 수용, 판단에 대한 신뢰, 실수 뒤 자기 대우, 외부 비교의 영향으로 나누어 살펴봅니다. 응답은 순서형 동의 범주이며, 중간 범주는 중립 동의가 아니라 상황·맥락에 따라 달라짐을 뜻합니다. 범주 간 간격을 같다고 가정하지 않습니다. 각 영역은 서로 다른 자기평가 과정을 나타내며, 단일한 성격 특성이나 개인의 가치 전체를 판정하지 않습니다."
            } else {
                "읽을 핵심\n실수를 했을 때 스스로에게 어떤 말을 건네나요? 누군가의 평가가 마음에 남는 날에도 자기 판단을 존중할 수 있을까요? 자신에게 공정한 태도를 유지하는 힘은 여러 모습으로 드러납니다. 자기 수용과 자기 신뢰, 자기 대우와 비교는 서로 다른 성장의 단서예요."
            }
            124 -> if (professional) {
                "측정 구조와 해석 범위\n지난 한 달의 스트레스 경험을 부담의 누적, 통제감과 예측 가능성, 대처 자원, 일상 기능의 네 영역으로 구분합니다. 부담이 크다는 사실만으로 대처 능력이 낮다고 판단하지 않으며, 자원 영역은 어려움 지표와 구별해 해석합니다."
            } else {
                "읽을 핵심\n하루에 해야 할 일의 양만큼 중요한 것은 그 일을 조정할 여지입니다. 할 일이 많다는 사실과 마음을 돌볼 방법이 있다는 사실은 함께 존재할 수 있어요. 요구의 무게와 통제감, 대처 자원, 일상 기능은 구분해 읽어야 합니다. 자원이 있다는 이유로 부담을 가볍게 보지는 않아요."
            }
            125 -> if (professional) {
                "측정 구조와 해석 범위\n지난 한 달 동안 선택한 주된 역할에서 에너지 고갈, 심리적 거리, 집중·사고, 정서 조절을 구분해 살펴봅니다. 역할 맥락은 점수에 합산하지 않으며, 소진 관련 자기보고 경향만으로 직업적 소진이나 다른 임상 상태를 확정하지 않습니다."
            } else {
                "읽을 핵심\n휴식을 마쳤는데도 에너지가 돌아오지 않는 순간이 있을 수 있어요. 그렇다고 모든 관심이나 의욕까지 사라졌다고 볼 수는 없습니다. 피곤해도 맡은 역할에 마음은 남아 있을 수 있죠. 에너지의 회복, 역할과의 거리, 집중과 감정 조절을 각각 살피면 무엇이 먼저 돌봄을 필요로 하는지 이해하는 데 도움이 돼요."
            }
            126 -> if (professional) {
                "측정 구조와 해석 범위\n지난 한 달의 수면 관련 경험은 발생 빈도 범주로 정리합니다. 잠들기·수면 유지, 시간대와 환경, 주관적 회복감, 낮 시간 기능은 서로 다른 수면 측면이므로 하나의 원인이나 수면장애 진단으로 단정하지 않습니다."
            } else {
                "읽을 핵심\n잠들기 전, 한밤중, 눈을 뜬 아침. 수면의 경험은 밤 한 장면에만 머물지 않습니다. 밤의 리듬, 아침의 회복감, 낮의 컨디션은 서로 다른 단서예요. 잠드는 과정이 수월하더라도 낮 동안의 기능은 별도로 살펴야 합니다."
            }
            127 -> if (professional) {
                "측정 구조와 해석 범위\n음주 빈도와 음주량은 서로 다른 지표이며, 음주 상황과 조절 시도는 점수에 합산하지 않는 맥락 정보입니다. 최근 12개월의 안전 확인은 별도 안내로 분리합니다. 이 자료만으로 알코올 사용장애를 진단하거나 원인을 단정하지 않습니다."
            } else {
                "읽을 핵심\n한 번에 마시는 양만으로 음주 경험 전체를 이해할 수는 없습니다. 마시는 날의 수만 같다고 생활에 남는 영향도 같은 것은 아니에요. 빈도와 양, 음주 상황, 조절 시도, 다음 날 컨디션과 생활 차질은 각각 별도의 정보를 줍니다."
            }
            128 -> if (professional) {
                "측정 구조와 해석 범위\n최근 4주의 식사 관련 경험을 빈도와 생활 맥락에 따라 살펴봅니다. 식사 리듬, 감정과 식사의 관계, 외부 단서, 제한·조절 경험은 구별해 해석하며, 안전 확인 항목은 일반 점수에 합산하지 않습니다. 이 결과만으로 섭식장애를 진단하지 않습니다."
            } else {
                "읽을 핵심\n식사라는 일상에는 몸의 신호, 감정, 주변 환경이 함께 얽힙니다. 하지만 배고픔을 알아차리는 경험과 복잡한 마음이 식사에 미치는 영향은 같은 의미가 아니에요. 제한·조절 경험도 따로 이해할 필요가 있습니다. 음식이나 몸을 잘하고 못하는 기준으로 판단하려는 이야기는 아니에요."
            }
            129 -> if (professional) {
                "측정 구조와 해석 범위\n공황 관련 경험의 발생 빈도와 생활 영향은 점수화 영역에서 다루고, 촉발 요인과 최고조까지의 시간은 별도 맥락 정보로 구분합니다. 갑작스러운 불안 경험이 없거나 시간이 미확정인 경우 최고조 시간을 추정하지 않습니다. 이 결과만으로 공황장애를 진단하지 않습니다."
            } else {
                "읽을 핵심\n갑작스러운 몸의 변화가 느껴지는 순간과 그 일이 지나간 뒤의 시간은 구분해야 합니다. 다시 경험할까 걱정되는 마음, 생활 속 회피나 안전 확보, 평소 활동으로 돌아오는 과정도 각각 다른 부담을 보여 줄 수 있습니다. 발생 빈도, 최고조까지의 시간, 회복 과정은 서로 대신할 수 없는 정보예요."
            }
            131 -> if (professional) {
                "측정 구조와 해석 범위\n기분·에너지·수면 욕구, 생각·말·활동 속도, 자신감·충동적 선택, 변화의 지속·반복·기능 영향은 서로 다른 측정 차원입니다. 발생 횟수를 기억하기 어려운 경우 수치로 환산하지 않으며, 기간과 시간적 관계 맥락은 점수와 분리합니다. 이 결과만으로 양극성장애를 진단하지 않습니다."
            } else {
                "읽을 핵심\n여기서 중요한 것은 변화의 속도와 시간입니다. 잠의 필요, 기분과 에너지, 말과 활동, 자신감과 선택이 같은 시기에 움직였는지부터 구별해야 합니다. 한 번의 변화가 오래 이어지는 것과 짧은 변화가 여러 차례 생기는 것은 다릅니다. 생활에 실제로 어떤 영향이 있었는지도 별도로 살펴봅니다."
            }
            Theme2Routes.BPD_TEST -> if (professional) {
                "측정 구조와 해석 범위\n최근 3개월의 감정 회복, 관계 안정감, 자기 이미지, 충동 조절 관련 자기보고 경향을 구분해 살펴봅니다. 응답은 순서형 동의 범주이며, 중간 범주는 중립 동의가 아니라 상황·맥락에 따라 달라짐을 뜻합니다. 범주 간 간격을 같다고 가정하지 않습니다. 감정 회복 방법은 비점수화 맥락 정보로 분리하며, 점수·유형 판정이나 실제 효과 검증에 사용하지 않습니다. 각 영역은 성격 전체를 판정하는 기준이 아니며, 이 결과만으로 경계선 성격장애를 진단하지 않습니다."
            } else {
                "읽을 핵심\n감정이 높아지는 순간과 다시 평소의 리듬을 찾는 과정은 다릅니다. 감정이 출렁인 순간만으로 그 사람을 설명할 수는 없어요. 관계에서 느끼는 안정감, 자신을 바라보는 모습, 행동을 선택하는 경험도 함께 이해해야 합니다. 본인이 도움이 된다고 느끼는 회복 방법은 점수와 분리해서 살핍니다."
            }
            Theme2Routes.EMOTION_TEST -> if (professional) {
                "측정 구조와 해석 범위\n감정 알아차림, 감정에 이름 붙이기, 타인에게 표현하기, 표현 조절을 구분해 살펴봅니다. 감정을 잘 알아차리는 것과 적절한 방식으로 전달하는 것은 서로 다른 능력이며, 자기보고 경향을 정서적 역량의 고정된 등급으로 해석하지 않습니다."
            } else {
                "읽을 핵심\n마음에 이름을 붙인다고 해서 그 마음을 상대에게 전하기까지 쉬운 것은 아니에요. 반대도 가능해요. 먼저 알아차리고, 단어를 찾고, 말로 옮기고, 상황에 맞게 조율하는 과정. 서로 다른 감정 기술이 나만의 소통 방식을 만들어 갑니다."
            }
            Theme2Routes.EMPATHY_TEST -> if (professional) {
                "측정 구조와 해석 범위\n관점 수용, 정서적 공감, 공감 상황의 불편감, 공감 행동과 경계, 감정 구분·도움 범위 판단, 공감 후 정서 회복을 별도 영역으로 해석합니다. 공감 상황에서 느끼는 부담은 타인의 감정을 이해하지 못한다는 뜻이 아니며, 공감 능력을 하나의 총점으로 단순화하지 않습니다."
            } else {
                "읽을 핵심\n친구의 힘든 이야기에 귀를 기울이는 장면을 떠올려 보세요. 상대의 입장을 이해하는 것, 함께 감정을 느끼는 것, 도움을 행동으로 옮기는 것은 다른 일입니다. 이해하면서도 감정적으로 부담을 느낄 수 있어요. 그것이 공감의 부족을 뜻하지는 않죠. 어디까지 도울지 정하는 경계도 중요합니다. 공감 후 마음을 가라앉히고 회복할 시간을 확보하는 일 역시 필요해요."
            }
            Theme2Routes.AUTISM_TEST -> if (professional) {
                "측정 구조와 해석 범위\n사회적 의사소통, 변화와 예측 가능성, 관심의 집중과 반복, 감각 경험, 발달 시기 정보, 생활 기능 영향을 구분합니다. 구조화된 안내 선호·깊은 관심·반복 활동처럼 그 자체로 장애를 뜻하지 않는 특성과 실제 생활 영향은 구분합니다. 발달 맥락과 주변 관찰은 점수와 분리해 해석하며, 자기보고 결과만으로 자폐 스펙트럼 진단을 확정하지 않습니다. 발달 이력과 여러 환경의 기능 영향을 포함한 전문 평가가 필요합니다."
            } else {
                "읽을 핵심\n명확한 안내가 편안한 사람, 관심 있는 주제를 깊이 파고드는 사람, 특정 감각 환경에서 유독 부담을 느끼는 사람. 정보 처리와 소통의 방식은 모두 같지 않습니다. 구조화된 안내 선호·깊은 관심·반복 활동은 그 자체로 장애를 뜻하지 않는 특성이에요. 실제 생활에서 얼마나 불편을 느끼는지는 별개의 정보예요. 특성 자체와 실제 생활 영향은 구분하고, 발달 시기와 여러 환경의 경험까지 살피면 필요한 지원을 더 구체적으로 이해할 수 있습니다."
            }
            else -> null
        }

    private fun reportReadingFrame(test: DraftTest, professional: Boolean): String? =
        assessmentSpecificReadingFrame(test, professional)?.let { frame ->
            val heading = reportVoiceHeading(test.route, professional) ?: return@let frame
            "$heading\n${frame.substringAfter("\n")}"
        }

    internal fun reportVoiceHeading(route: Int, professional: Boolean): String? =
        if (professional) {
            when (route) {
                118 -> "2주 빈도 지표의 해석 범위"
                119 -> "걱정·긴장·회피의 빈도 구분"
                120 -> "불편감과 하루 시간량의 분리"
                121 -> "긴장과 참여 영향의 복합 척도"
                122 -> "관계 불안과 친밀감 회피의 독립 축"
                123 -> "자기평가 네 영역의 순서형 범주"
                124 -> "부담·통제감·자원·기능의 구분"
                125 -> "역할 맥락과 소진 관련 지표"
                126 -> "수면 경험과 낮 기능의 측정 범위"
                127 -> "음주 빈도·양·맥락·안전의 분리"
                128 -> "식사 경험·자원·안전의 측정 구분"
                129 -> "발생 빈도와 반응 시간 맥락의 구분"
                130 -> "불편감·생활 영향과 사건 맥락"
                131 -> "발생·관찰·지속·영향의 시간 지표"
                Theme2Routes.BPD_TEST -> "감정·관계·자기 이미지의 독립 영역"
                Theme2Routes.EMOTION_TEST -> "감정 기술의 단계별 자기보고"
                Theme2Routes.EMPATHY_TEST -> "공감·부담·경계·회복의 분리"
                Theme2Routes.AUTISM_TEST -> "중립 특성·발달 맥락·기능 영향"
                else -> null
            }
        } else {
            when (route) {
                118 -> "기분과 흥미가 남기는 생활의 흔적"
                119 -> "걱정이 생각과 몸으로 번지는 경로"
                120 -> "생각의 반복과 행동의 부담"
                121 -> "사람들 사이에서 긴장이 머무는 장면"
                122 -> "가까워지고 싶은 마음과 거리의 균형"
                123 -> "자신을 바라보는 네 가지 기준"
                124 -> "부담을 조절할 여지와 회복 자원"
                125 -> "맡은 역할 속 에너지와 거리감"
                126 -> "밤의 수면에서 낮의 컨디션까지"
                127 -> "음주를 둘러싼 빈도·양·상황"
                128 -> "식사 리듬과 감정·환경의 단서"
                129 -> "갑작스러운 반응과 일상으로의 복귀"
                130 -> "기억·회피·감정·경계의 서로 다른 반응"
                131 -> "기분과 활동 변화가 이어지는 시간"
                Theme2Routes.BPD_TEST -> "감정의 파도와 관계·행동의 선택"
                Theme2Routes.EMOTION_TEST -> "감정을 알아차리고 말로 옮기는 과정"
                Theme2Routes.EMPATHY_TEST -> "상대의 마음과 나의 경계를 함께 보기"
                Theme2Routes.AUTISM_TEST -> "개인의 특성과 발달·환경을 함께 이해하기"
                else -> null
            }
        }

    private fun reportSubtitle(test: DraftTest): String? {
        val instruction = test.instructions.trim()
        if (instruction.isBlank()) return null
        val subtitle = instruction
            .replace(Regex("(?:을|를) 떠올리며 답하기$"), "")
            .replace(Regex("에 대해 답하기$"), "")
            .replace(Regex("답하기$"), "")
            .trim()
        return subtitle.takeIf { it.length >= 8 }
    }

    private fun generalNarrative(
        test: DraftTest, domains: List<DraftDomainResult>, coverage: Double,
        safety: List<DraftAnswerEvidence>, selectedContext: String?, storyText: String? = null,
        patternText: List<String> = emptyList()
    ): String = buildString {
        append(test.title)
        reportSubtitle(test)?.let { append("\n$it") }
        append("\n\n")
        reportReadingFrame(test, professional = false)?.let { append("$it\n\n") }
        if (safety.isNotEmpty()) {
            append("건강과 안전을 위한 안내\n")
            append(safetyGuidance(safety))
            append("\n\n")
        }
        selectedContext?.let { append("생활 맥락은 점수와 종합지수에 더하지 않고, 상황을 이해하는 별도 정보로 활용합니다.\n\n") }
        val reportDomains = domains.filter {
            it.meanScore != null || it.meaning == DraftSignalMeaning.CONTEXT_ONLY
        }
        if (reportDomains.isNotEmpty()) {
            append(reportDomains.groupBy { it.domain }.entries.joinToString("\n\n") { (name, entries) ->
                "${name}에서는\n${domainNarratives(entries, professional = false)}"
            })
        } else if (domains.any { it.meaning == DraftSignalMeaning.SAFETY_CHECK }) {
            append("일부 안전 정보는 일반 영역 점수와 분리해 별도로 안내합니다.")
        } else {
            append("점수화할 근거가 충분하지 않아 영역별 특징을 설명하기 어렵습니다.")
        }

        if (patternText.isNotEmpty()) {
            append("\n\n세부 경험의 차이\n")
            append(patternText.joinToString("\n\n"))
        }
        bipolarUnquantifiedRecurrenceNarrative(domains, professional = false)?.let { append("\n\n$it") }
        bipolarTimingNarrative(domains, professional = false)?.let { append("\n\n$it") }
        bipolarLowPeriodNarrative(domains, professional = false)?.let { append("\n\n$it") }
        profileStory(domains, professional = false)?.let { append("\n\n$it") }
        storyText?.let { append("\n\n$it") }
        omittedUnscoredResponseNote(domains, professional = false)?.let { append("\n\n$it") }
        if (coverage < 0.8) append("\n\n답하지 않은 문항은 결과에 반영하지 않았습니다.")


    }

    private fun safetyGuidance(safety: List<DraftAnswerEvidence>): String {
        val questionIds = safety.map { it.questionId }.toSet()
        val guidance = buildList {
            if ("MOOD-13" in questionIds) {
                val answer = safety.firstOrNull { it.questionId == "MOOD-13" }?.selectedTexts?.firstOrNull()
                add(when (answer) {
                    "있었다" ->
                        "최근 2주 동안 죽고 싶거나 스스로를 다치게 할 생각이 있었다면, 지금은 괜찮더라도 가능한 한 빨리 의료진이나 정신건강 전문가에게 알려 함께 안전 계획을 세우세요. 그런 생각이 지금도 이어지거나 스스로 안전을 지키기 어렵다면 혼자 있지 말고 신뢰하는 사람에게 바로 알리세요. 즉각적인 위험이 있으면 112·119 또는 가까운 응급실에 도움을 요청하고, 대한민국에서는 자살예방상담전화 109를 24시간 이용할 수 있습니다."
                    "없었다" ->
                        "최근 2주 동안 해당 생각이 없었다는 점은 현재의 안전 확인 정보로만 다룹니다. 이는 이후의 안전을 보장하지 않으며, 걱정이 생기면 신뢰하는 사람이나 전문가에게 알려 주세요. 즉각적인 위험이 있으면 112·119 또는 가까운 응급실에 도움을 요청해요."
                    else ->
                        "현재 안전 여부가 불확실한 경우는 위험이 없다는 뜻이 아닙니다. 스스로를 다치게 할 생각이 이어지거나 안전을 지키기 어렵다면 혼자 있지 말고 신뢰하는 사람에게 알리세요. 즉각적인 위험이 있으면 112·119, 가까운 응급실 또는 자살예방상담전화 109(24시간)에 도움을 요청하세요."
                })
            }
            if ("ALC-12" in questionIds) {
                val answer = safety.firstOrNull { it.questionId == "ALC-12" }?.selectedTexts?.firstOrNull()
                add(when (answer) {
                    "있었다" ->
                        "음주 후에는 운전이나 기계 조작을 하지 말고 위험한 이동을 피하세요. 음주와 관련해 다치거나 안전이 위협받은 일이 있었다면 의료진 또는 중독 관련 전문기관과 상의해 안전한 대처 방법을 확인하세요."
                    "없었다" ->
                        "최근 12개월 동안 음주와 관련한 안전 우려는 일반 점수와 분리해 안전 정보로만 다룹니다. 음주 후 운전이나 기계 조작을 피하는 기본 안전 원칙은 유지해 주세요."
                    else ->
                        "음주 관련 안전 여부가 불확실한 경우는 위험이 없다는 뜻이 아닙니다. 음주 후 운전이나 기계 조작은 피하고, 사고·부상 또는 음주 조절에 관한 걱정이 있다면 의료진이나 중독 관련 전문기관과 상의하세요."
                })
            }
            if ("ATE-16" in questionIds) {
                val answer = safety.firstOrNull { it.questionId == "ATE-16" }?.selectedTexts?.firstOrNull()
                add(when (answer) {
                    "있었다" ->
                        "구토 유도·하제 사용·장시간 금식·몸을 해칠 정도의 운동이 있었다면 자신을 비난하거나 혼자 해결하려 하지 말고 의료·정신건강 전문가와 상의하세요. 몸 상태가 급격히 나빠지거나 응급 증상이 있으면 즉시 응급 진료를 받으세요."
                    "없었다" ->
                        "최근 4주 동안 몸을 해칠 수 있는 섭식 행동은 확인되지 않았으며, 이 정보는 안전 확인에만 활용합니다. 건강이 걱정되거나 관련 행동이 새로 나타나면 의료·정신건강 전문가와 상의해 주세요."
                    else ->
                        "섭식 관련 안전 여부가 불확실한 경우는 위험이 없다는 뜻이 아닙니다. 구토 유도·하제 사용·장시간 금식·과도한 운동이 있었거나 건강이 걱정된다면 의료·정신건강 전문가와 상의하세요. 응급 증상이 있으면 즉시 진료를 받으세요."
                })
            }
        }
        return guidance.ifEmpty {
            listOf("일부 안전 정보는 일반 영역 점수와 분리해 다룹니다. 현재 안전이 걱정된다면 의료·정신건강 전문가 또는 지역 지원기관에 도움을 요청해 주세요.")
        }.joinToString("\n")
    }

    private fun omittedUnscoredResponseNote(
        domains: List<DraftDomainResult>,
        professional: Boolean
    ): String? {
        // A fully unscored facet is omitted from the domain narrative, but an explicit
        // uncertainty answer must still be disclosed so it is not mistaken for a skip.
        // Partially scored facets already receive their item-level note in domainNarrative.
        val uncertainCount = domains.asSequence()
            .filter {
                it.meanScore == null &&
                    it.meaning != DraftSignalMeaning.CONTEXT_ONLY &&
                    it.meaning != DraftSignalMeaning.SAFETY_CHECK
            }
            .flatMap { it.evidence.asSequence() }
            .count { item ->
                // Every non-context, non-safety null score is an excluded response,
                // except the separately narrated bipolar recurrence-with-unknown-count item.
                item.interpretedScore == null && !isUnquantifiedBipolarRecurrence(item)
            }
        if (uncertainCount == 0) return null
        return if (professional) {
            "점수화되지 않은 ${uncertainCount}개 항목은 영역 점수에서 제외했습니다."
        } else {
            "점수화되지 않은 ${uncertainCount}개 항목은 영역 점수에서 제외했어요."
        }
    }

    private fun professionalNarrative(
        test: DraftTest, domains: List<DraftDomainResult>,
        coverage: Double, safety: List<DraftAnswerEvidence>, selectedContext: String?, storyText: String? = null,
        patternText: List<String> = emptyList()
    ): String = buildString {
        append(test.title)
        reportSubtitle(test)?.let { append("\n$it") }
        append("\n\n")
        reportReadingFrame(test, professional = true)?.let { append("$it\n\n") }
        if (safety.isNotEmpty()) {
            append("건강과 안전을 위한 안내\n")
            append(safetyGuidance(safety))
            append("\n\n")
        }
        selectedContext?.let { append("생활 맥락은 점수와 종합지수에 더하지 않고, 상황을 이해하는 별도 정보로 활용합니다.\n\n") }

        val reportDomains = domains.filter {
            it.meanScore != null || it.meaning == DraftSignalMeaning.CONTEXT_ONLY
        }
        if (reportDomains.isNotEmpty()) {
            // A shared measurement boundary belongs to the report, not to every
            // facet paragraph. Preserve each distinct boundary exactly once.
            val statedMeasurementBoundaries = mutableSetOf<String>()
            reportDomains.groupBy { it.domain }.forEach { (name, entries) ->
                append("${name}에서는\n")
                append(domainNarratives(entries, professional = true, statedMeasurementBoundaries = statedMeasurementBoundaries))
                append("\n\n")
            }
        } else {
            append("점수화할 근거가 충분하지 않아 영역별 특징을 정리하기 어렵습니다.\n\n")
        }

        if (patternText.isNotEmpty()) {
            append("영역 내 분포와 편차\n")
            append(patternText.joinToString("\n\n"))
            append("\n\n")
        }
        bipolarUnquantifiedRecurrenceNarrative(domains, professional = true)?.let { append("$it\n\n") }
        bipolarTimingNarrative(domains, professional = true)?.let { append("$it\n\n") }
        bipolarLowPeriodNarrative(domains, professional = true)?.let { append("$it\n\n") }
        profileStory(domains, professional = true)?.let { append("$it\n\n") }
        storyText?.let { append("$it\n\n") }
        omittedUnscoredResponseNote(domains, professional = true)?.let { append("$it\n\n") }
        if (coverage < 0.8) {
            append("답하지 않은 문항은 분석에 포함하지 않았습니다. 설명은 현재 확인된 응답 범위에 한정됩니다.\n\n")
        }

    }

    // The frequency option confirms recurrence but does not quantify it.
    // Preserve this qualitative evidence, without inventing a score or episode count.
    private fun isUnquantifiedBipolarRecurrence(item: DraftAnswerEvidence): Boolean =
        item.questionId.startsWith("BIP-") &&
            item.meaning == DraftSignalMeaning.PATTERN_ENDORSEMENT &&
            item.metric == EvidenceMetric.OCCURRENCE_COUNT &&
            item.interpretedScore == null &&
            item.selectedTexts.any { it.substringBefore(" · ") == "반복되었으나 횟수는 기억하기 어렵다" }

    private fun bipolarUnquantifiedRecurrenceNarrative(
        domains: List<DraftDomainResult>, professional: Boolean
    ): String? {
        val count = domains.flatMap { it.evidence }
            .filter(::isUnquantifiedBipolarRecurrence).distinctBy { it.questionId }.size
        if (count == 0) return null
        return if (professional) {
            "발생 횟수를 수치로 환산할 만큼의 정보가 없는 ${count}개 항목은 평균에서 제외했습니다. 확인 가능한 범위는 반복 여부까지이며, 정확한 횟수나 서로 다른 시기의 수는 추정하지 않습니다."
        } else {
            "발생 횟수를 수치로 환산하기 어려운 ${count}개 항목은 평균에서 제외했어요. 확인할 수 있는 범위는 반복 여부까지이며, 정확한 횟수나 서로 다른 시기의 수를 임의로 계산하지 않았어요."
        }
    }

    private fun bipolarTimingNarrative(
        domains: List<DraftDomainResult>,
        professional: Boolean
    ): String? {
        val timing = domains.asSequence()
            .flatMap { it.evidence.asSequence() }
            .firstOrNull { it.questionId == "BIP-17" }
            ?.selectedTexts?.firstOrNull()
            ?: return null

        return when {
            timing.contains("같은 시기에") -> if (professional) {
                "기분·에너지·수면·사고 변화의 시간적 관계는 하나의 점수로 묶지 않습니다. 겹친 구간이 있었다면 각 변화의 시작과 종료, 지속 기간 및 기능 영향을 함께 확인해야 하며, 맥락 응답만으로 삽화나 진단을 확정하지 않습니다."
            } else {
                "변화가 겹친 구간을 이해하려면 기분·에너지·수면·생각의 시작과 끝을 함께 살펴야 해요. 한 시기의 인상만으로 판단하기보다, 그 변화가 얼마나 이어졌고 일상에 어떤 영향을 남겼는지 확인하는 편이 정확해요."
            }
            timing.contains("서로 다른 시기") -> if (professional) {
                "변화별 시점을 하나의 흐름으로 합치면 시기마다 달랐던 양상과 기능 영향을 놓칠 수 있습니다. 각 변화의 시작·종료 시점, 지속 기간, 수면 욕구 및 생활 영향을 분리해 검토해야 합니다."
            } else {
                "변화마다 시작과 끝, 수면 욕구, 생활 영향이 달랐을 수 있어요. 여러 경험을 하나의 흐름으로 묶기보다 시기별로 나누어 살펴야 실제 변화의 맥락을 놓치지 않아요."
            }
            else -> if (professional) {
                "현재 자료만으로 변화들의 시간적 연결을 구성하기 어렵습니다. 동시 발생이나 순서를 가정하지 않고, 개별 변화의 시점·지속 기간·수면 욕구·기능 영향을 추가로 확인해야 합니다."
            } else {
                "현재 자료만으로는 변화들이 어떤 순서와 간격으로 이어졌는지 구성하기 어려워요. 함께 나타났다고 가정하지 말고, 각 변화의 시점과 지속 기간, 생활 영향을 따로 확인해야 해요."
            }
        }
    }

    private fun bipolarLowPeriodNarrative(
        domains: List<DraftDomainResult>,
        professional: Boolean
    ): String? {
        val answer = domains.asSequence()
            .flatMap { it.evidence.asSequence() }
            .firstOrNull { it.questionId == "BIP-16" }
            ?.selectedTexts?.firstOrNull()
            ?: return null

        return when {
            answer.contains("별도의 기분·에너지 저하 시기는 없었다") -> if (professional) {
                "현재 자료에서는 별도의 저하 구간을 전제로 해석할 근거가 없습니다. 확인된 기분·활동 변화의 시점과 기능 영향을 중심으로 살펴보며, 이 맥락 항목은 점수화하지 않습니다."
            } else {
                "현재 확인된 변화만으로 별도의 저하 구간까지 가정하지는 않아요. 기분과 활동의 흐름은 근거가 있는 시점과 생활 영향을 중심으로 살펴보며, 이 맥락 정보는 점수에 더하지 않았어요."
            }
            answer.contains("그런 시기가 있었다") -> if (professional) {
                "변화의 전체 폭을 이해하려면 활동이 높아진 구간뿐 아니라 평소 수준보다 낮아진 구간의 지속 기간과 기능 영향도 함께 살펴야 합니다. 이 항목은 시기 맥락이며 점수나 진단 판단에 합산하지 않습니다."
            } else {
                "기분과 활동의 변화 폭을 이해할 때는 활력이 높아진 구간만이 아니라 에너지가 낮아진 시기의 지속 기간과 생활 영향도 함께 살펴야 해요. 이 정보는 맥락으로만 활용하고 점수에는 합산하지 않았어요."
            }
            else -> if (professional) {
                "저하 구간의 존재 여부는 현재 자료에서 확정할 수 없습니다. 부재나 존재 어느 쪽으로도 추정하지 않으며, 이 맥락 항목은 점수화하지 않습니다."
            } else {
                "저하 구간의 존재 여부는 현재 자료만으로 정하기 어려워요. 있었다거나 없었다고 추정하지 않고, 이 맥락 정보는 점수에 합산하지 않았어요."
            }
        }
    }

    private fun domainFocus(domain: String): String = when {
        domain.contains("기분") || domain.contains("흥미") -> "정서적 활력과 평소 즐거움을 느끼는 경험에 관한 영역입니다."
        domain.contains("몸과 생활") || domain.contains("수면 리듬") || domain.contains("수면 유지") -> "신체 리듬과 휴식이 일상에서 어떻게 경험되는지 살펴보는 영역입니다."
        domain.contains("생각") || domain.contains("자기평가") || domain.contains("집중과 사고") -> "생각의 흐름과 자신을 평가하는 방식, 인지적 부담을 살펴보는 영역입니다."
        domain.contains("관계") || domain.contains("친밀감") || domain.contains("대화") -> "가까운 사람과 상호작용하거나 정서적 거리를 조절하는 경험을 살펴보는 영역입니다."
        domain.contains("일상 기능") || domain.contains("생활 영향") || domain.contains("회복") -> "해당 경험이 일상 활동과 회복 과정에 미치는 영향을 살펴보는 영역입니다."
        domain.contains("걱정") || domain.contains("긴장") || domain.contains("초조") -> "예상과 불확실성에 반응하는 생각·신체 긴장의 양상을 살펴보는 영역입니다."
        domain.contains("회피") || domain.contains("거리두기") -> "불편한 경험에서 거리를 두거나 참여를 줄이는 양상을 살펴보는 영역입니다."
        domain.contains("오염") || domain.contains("청결") || domain.contains("확인") || domain.contains("정돈") || domain.contains("침투") -> "반복되는 생각이나 확인·정돈 행동이 차지하는 부담을 살펴보는 영역입니다."
        domain.contains("평가") || domain.contains("시선") || domain.contains("발표") || domain.contains("주목") -> "타인의 평가나 주목이 예상되는 상황에서의 긴장과 참여 경험을 살펴보는 영역입니다."
        domain.contains("자기 수용") || domain.contains("가치감") || domain.contains("자기 신뢰") || domain.contains("유능감") || domain.contains("실수 후") || domain.contains("비교") -> "자신의 가치를 받아들이고 평가하는 방식과 자기 대우를 살펴보는 영역입니다."
        domain.contains("요구") || domain.contains("부담") || domain.contains("통제감") -> "요구의 크기와 예측 가능성, 상황을 조정할 수 있다고 느끼는 정도를 살펴보는 영역입니다."
        domain.contains("대처 자원") -> "도움 요청과 휴식, 회복에 활용할 수 있는 자원을 살펴보는 영역입니다."
        domain.contains("에너지") || domain.contains("소진") -> "에너지 소모와 휴식 후 회복되는 경험을 살펴보는 영역입니다."
        domain.contains("심리적 거리") || domain.contains("참여 저하") -> "맡은 역할에 관여하고 의미를 느끼는 정도의 변화를 살펴보는 영역입니다."
        domain.contains("음주") || domain.contains("조절 경험") -> "음주 양상과 스스로 조절하려는 경험을 살펴보는 영역입니다."
        domain.contains("식사") || domain.contains("섭식") || domain.contains("체형") -> "식사 행동과 몸의 신호, 음식·체형에 관한 생각을 살펴보는 영역입니다."
        domain.contains("공황") || domain.contains("신체감각") -> "갑작스러운 신체 감각과 그 의미를 받아들이는 경험을 살펴보는 영역입니다."
        domain.contains("기억") || domain.contains("재경험") || domain.contains("각성") -> "기억의 재경험과 경계 상태, 휴식하기 어려운 경험을 살펴보는 영역입니다."
        domain.contains("충동") || domain.contains("행동 조절") -> "행동하기 전 멈추고 결과를 고려하는 경험을 살펴보는 영역입니다."
        domain.contains("기분·에너지") || domain.contains("활동 속도") || domain.contains("지속·반복") -> "기분과 에너지 변화가 이어지는 기간 및 생활 영향에 관한 영역입니다."
        domain.contains("감정") || domain.contains("표현") -> "감정을 알아차리고 표현하거나 조절하는 과정을 살펴보는 영역입니다."
        domain.contains("공감") || domain.contains("관점") -> "타인의 관점과 감정에 반응하는 방식을 살펴보는 영역입니다."
        domain.contains("사회적 의사소통") -> "사회적 신호를 주고받고 상호작용하는 경험을 살펴보는 영역입니다."
        domain.contains("변화") || domain.contains("예측 가능성") -> "예상하지 못한 변화와 일과의 전환을 경험하는 방식을 살펴보는 영역입니다."
        domain.contains("관심") || domain.contains("반복") -> "관심을 유지하고 반복되는 방식이나 활동을 경험하는 양상을 살펴보는 영역입니다."
        domain.contains("감각") -> "감각 자극과 주변 환경에 반응하는 경험을 살펴보는 영역입니다."
        domain.contains("생활 기능 영향") -> "발달 특성이 학교·일·관계·일상 활동에 미치는 영향과 필요한 조정을 살펴보는 영역입니다."
        domain.contains("발달") -> "발달 시기와 현재 생활 맥락을 함께 확인해야 하는 영역입니다."
        else -> "이 영역은 ${domain}에 관한 응답 경향을 살펴봅니다."
    }


    private fun storyScene(domain: String): String = when {
        domain.contains("기분과 흥미") -> "마음이 가라앉거나 평소 좋아하던 일을 마주할 때는,"
        domain.contains("몸과 생활 리듬") -> "잠과 식사, 몸의 기운이 평소와 달라질 때는,"
        domain.contains("생각과 자기평가") -> "생각을 이어 가거나 스스로를 평가하는 순간에는,"
        domain.contains("관계와 일상 기능") -> "사람을 만나고 하루의 기본 일을 챙길 때는,"
        domain.contains("걱정의 확장") -> "걱정 하나가 꼬리를 물고 다른 생각으로 번질 때는,"
        domain.contains("긴장과 경계") -> "쉬고 있어도 몸이 긴장을 풀지 못하고 주변을 살필 때는,"
        domain.contains("초조와 감정") -> "기다리거나 한자리에 머물러야 하는 순간에는,"
        domain.contains("회피와 일상") -> "걱정 때문에 시작이나 결정을 뒤로 미루려 할 때는,"
        domain.contains("오염·청결") -> "물건이나 공간이 깨끗한지 마음에 걸릴 때는,"
        domain.contains("책임감·확인") -> "일을 마친 뒤에도 빠뜨린 것이 없는지 되짚을 때는,"
        domain.contains("원치 않는 생각") -> "원하지 않은 생각이 불쑥 끼어들 때는,"
        domain.contains("대칭·정돈") -> "물건의 위치나 순서가 눈에 걸려 다음 일로 넘어가기 어려울 때는,"
        domain.contains("부정적 평가") -> "다른 사람이 나를 어떻게 볼지 예상하게 될 때는,"
        domain.contains("대화와 관계") -> "대화가 이어지고 상대의 반응을 살펴야 할 때는,"
        domain.contains("발표·주목") -> "여러 사람의 시선이 한곳에 모이는 순간에는,"
        domain.contains("회피와 신체") -> "불편한 상황을 피하고 싶을 때 몸도 함께 반응하는지 살펴보면,"
        domain.contains("관계 불안") -> "가까운 사람의 답장이나 말투가 평소와 달라졌을 때는,"
        domain.contains("친밀감 회피") -> "속마음을 나누거나 도움을 청해야 하는 순간에는,"
        domain.contains("자기 수용") -> "자신의 부족한 점을 마주하고 스스로를 바라볼 때는,"
        domain.contains("자기 신뢰") -> "새로운 일을 맡거나 결정을 내려야 할 때는,"
        domain.contains("실수 후") -> "실수한 뒤 자신에게 어떤 말을 건네는지 보면,"
        domain.contains("비교와 외부 평가") -> "다른 사람의 성과나 평가를 접했을 때는,"
        domain.contains("요구와 부담") -> "여러 부탁과 해야 할 일이 한꺼번에 밀려올 때는,"
        domain.contains("통제감과 예측") -> "앞으로의 상황을 얼마나 예상하고 조정할 수 있는지 불분명할 때는,"
        domain.contains("공감 상황의 감정 구분·대처 자원") -> "상대의 감정과 내 감정을 구분하고, 필요한 도움의 범위를 판단해야 할 때는,"
        domain.contains("공감 후 정서 회복") -> "감정적으로 무거운 대화가 끝난 뒤 내 마음을 살피고 회복할 때는,"
        domain.contains("대처 자원") -> "잠깐 멈추고 도움이나 회복 방법을 찾을 수 있을 때는,"
        domain.contains("일상 기능과 긴장") -> "쌓인 부담이 수면과 일상 활동에까지 번질 때는,"
        domain.contains("에너지 고갈") -> "쉬고 난 뒤에도 기운이 돌아오지 않는 날에는,"
        domain.contains("심리적 거리") -> "맡은 일에 마음을 보태고 싶은 힘이 줄어들 때는,"
        domain.contains("집중과 사고") -> "여러 일을 정리하고 판단을 이어 가야 할 때는,"
        domain.contains("정서 조절") -> "감정이 올라온 뒤 다시 평소 리듬을 찾을 때는,"
        domain.contains("잠들기") -> "하루를 마치고 잠으로 넘어가는 순간에는,"
        domain.contains("수면 리듬") -> "잠드는 시각과 깨는 시각, 주변 환경이 달라질 때는,"
        domain.contains("주관적 수면") -> "잠에서 깬 뒤 몸과 마음이 얼마나 회복됐는지 보면,"
        domain.contains("낮 시간") -> "낮 동안 졸림이나 피로가 일의 흐름에 끼어들 때는,"
        domain.contains("음주 빈도") -> "술을 마시는 날과 양이 생활 속에서 어떻게 반복되는지 보면,"
        domain.contains("음주 동기") -> "모임이나 감정, 익숙한 시간대가 술을 찾는 계기가 될 때는,"
        domain.contains("제한·조절") -> "먹는 양이나 종류를 조절하려는 순간에는,"
        domain.contains("조절 경험") -> "마시는 양이나 횟수를 조절해 보려는 순간에는,"
        domain.contains("다음 날") -> "다음 날의 컨디션과 약속, 해야 할 일을 돌아보면,"
        domain.contains("식사 리듬") -> "배고픔과 포만감, 식사 시간이 보내는 신호를 살펴보면,"
        domain.contains("감정과 식사") -> "마음이 복잡할 때 식사가 어떤 역할을 하는지 보면,"
        domain.contains("외부·사회적") -> "주변 사람이나 장소, 음식이 눈앞에 놓인 상황에서는,"
        domain.contains("갑작스러운 신체") -> "심장 박동이나 숨, 몸의 감각이 갑자기 달라질 때는,"
        domain.contains("신체감각 해석") -> "몸에서 느낀 작은 변화가 다시 일어날까 걱정될 때는,"
        domain.contains("회피와 안전") -> "불안이 생길 만한 장소나 상황을 미리 피하고 싶을 때는,"
        domain.contains("회복과 일상") -> "강한 반응이 지나간 뒤 일상으로 돌아오는 과정에서는,"
        domain.contains("원치 않는 기억") -> "잊고 지내던 장면이나 기억이 불쑥 떠오를 때는,"
        domain.contains("회피와 거리") -> "기억을 떠올리게 하는 장소나 대화를 피하고 싶을 때는,"
        domain.contains("감정·생각과 관계") -> "경험 이후 감정과 생각, 사람을 대하는 방식이 달라졌을 때는,"
        domain.contains("경계·각성") -> "주변을 살피느라 몸과 마음이 쉬지 못할 때는,"
        domain.contains("기분·에너지·수면") -> "기분과 에너지, 잠의 필요가 평소와 다르게 움직일 때는,"
        domain.contains("생각·말·활동") -> "생각과 말, 행동의 속도가 함께 빨라지거나 느려질 때는,"
        domain.contains("자신감·충동") -> "자신감이 커진 순간의 선택과 그 뒤의 결과를 돌아보면,"
        domain.contains("변화 시기의") -> "기분과 활동의 변화가 며칠 동안 이어지는지 살펴보면,"
        domain.contains("감정의 강도") -> "감정이 크게 출렁인 뒤 다시 가라앉는 과정에서는,"
        domain.contains("관계의 안정감") -> "가까워지고 싶은 마음과 거리를 두고 싶은 마음이 교차할 때는,"
        domain.contains("자기 이미지") -> "상대와 상황에 따라 자신을 바라보는 모습이 달라질 때는,"
        domain.contains("충동과 행동") -> "감정이 올라온 순간 행동을 선택해야 할 때는,"
        domain.contains("감정 알아차림") -> "마음속에서 먼저 일어난 감정을 알아차릴 때는,"
        domain.contains("감정에 이름") -> "복잡한 기분에 알맞은 이름을 붙여 보려 할 때는,"
        domain.contains("타인에게 표현") -> "내 마음을 다른 사람에게 전해야 할 때는,"
        domain.contains("표현 조절") -> "하고 싶은 말을 상황에 맞게 다듬어야 할 때는,"
        domain.contains("관점 수용") -> "나와 다른 입장에서 상황을 다시 바라볼 때는,"
        domain.contains("정서적 공감") -> "상대의 감정이 말과 표정에 드러날 때는,"
        domain.contains("공감 상황") -> "상대의 감정이 낯설거나 부담스럽게 느껴질 때는,"
        domain.contains("공감 행동") -> "공감한 마음을 실제 도움으로 옮길 때는,"
        domain.contains("사회적 의사소통") -> "대화의 말뿐 아니라 표정과 분위기까지 읽어야 할 때는,"
        domain.contains("변화와 예측") -> "예정에 없던 변화가 일과의 흐름에 들어올 때는,"
        domain.contains("관심의 집중") -> "관심 있는 주제에 오래 머물거나 반복해서 살펴볼 때는,"
        domain.contains("감각 경험") -> "소리와 빛, 촉감 같은 주변 자극이 한꺼번에 들어올 때는,"
        domain.contains("생활 기능 영향") -> "일상 활동을 이어 가는 데 어떤 노력이나 환경 조정이 필요한지 살펴보면,"
        domain.contains("발달 시기") -> "어린 시절부터 지금까지 이어진 생활 경험을 돌아보면,"
        else -> "일상의 여러 장면을 이어서 살펴보면,"
    }

    // A facet-specific lens explains the construct, not a fabricated personal event.
    // The actual measured level and evidence limitations follow in domainNarrative.
    internal fun professionalStoryScene(domain: String): String = when (domain) {
        "기분과 흥미" -> "하루를 시작할 때의 기대감과 실제로 활동하며 느끼는 즐거움은 서로 다를 수 있습니다. 이 영역은 두 경험의 변화를 함께 담습니다."
        "몸과 생활 리듬" -> "잠과 식사, 움직임, 휴식 뒤의 기운은 몸의 리듬이 평소와 달라졌는지 이해하는 단서입니다."
        "생각과 자기평가" -> "집중과 결정에 드는 노력, 실수를 바라보는 시선, 미래에 대한 기대가 이 영역의 핵심입니다."
        "관계와 일상 기능" -> "연락을 이어 가거나 하루의 기본적인 일을 시작하는 데 드는 노력에 초점을 둡니다. 마음의 상태와 실제 생활의 부담을 연결해 읽을 수 있는 영역입니다."
        "안전 확인" -> "안전에 관한 정보는 다른 영역의 수준과 별개로 다룹니다."
        "걱정의 확장과 지속" -> "걱정이 한 가지 문제에서 다른 문제로 번지는 것과, 이미 지나간 생각에서 벗어나기 어려운 경험을 함께 다룹니다."
        "긴장과 경계" -> "일이 끝나도 몸이 쉬는 상태로 돌아가기 어려운지, 주변의 위험 가능성에 계속 신경이 쓰이는지가 이 영역의 중심입니다."
        "초조와 감정 반응" -> "결과를 기다리는 시간이나 예상 밖의 변화 앞에서 마음이 얼마나 쉽게 동요하는지에 초점을 둡니다."
        "회피와 일상 영향" -> "걱정 자체보다 그것이 결정, 확인 행동, 집중, 약속에 얼마나 자주 영향을 주는지가 중요합니다."
        "오염·청결 관련 부담" -> "깨끗한 상태를 좋아하는 것과 청결에 관한 걱정이 활동을 방해하는 것은 다릅니다. 여기서는 후자의 불편감과 생활 영향을 다룹니다."
        "책임감·확인 관련 부담" -> "책임을 다하려는 마음 그 자체보다 이미 마친 일에 대한 의심과 확인이 일상에 주는 부담을 다룹니다."
        "원치 않는 생각의 침투" -> "원치 않는 생각이 떠오르는 것과 실제로 그 생각을 원하거나 실행하려는 것은 구별해야 합니다. 이 영역은 생각으로 인한 불편감과 생활 영향에 초점을 둡니다."
        "대칭·정돈 관련 부담" -> "정돈을 선호하는지보다 원하는 배열이나 순서가 맞지 않을 때 일상에 얼마나 불편이 생기는지가 핵심입니다."
        "부정적 평가와 시선에 대한 걱정" -> "타인의 평가를 예상할 때 생기는 긴장과 그로 인한 참여의 부담을 다룹니다. 상대가 실제로 어떻게 평가했는지를 뜻하지는 않습니다."
        "대화와 관계 상황의 긴장" -> "대화를 시작하고 이어 가거나 필요한 의견을 전하는 상황에서의 불편감과 참여 부담을 함께 읽는 영역입니다."
        "발표·주목 상황의 부담" -> "대화 자체보다 시선이 한곳에 모이는 상황에서 느끼는 긴장과 행동·참여의 변화를 중심으로 합니다."
        "회피와 신체 반응" -> "만남을 피하거나 시간을 줄이는 행동, 몸에서 느끼는 긴장, 만남 뒤에 남는 부담이 모두 포함됩니다."
        "관계 불안" -> "친밀한 관계에서 상대와의 연결이 불확실하게 느껴질 때 마음이 얼마나 흔들리는지가 중심입니다. 애정의 크기를 재는 값은 아닙니다."
        "친밀감 회피" -> "가까운 사람에게 기대거나 마음을 드러내는 일과 홀로 정리할 공간을 지키는 일 사이의 선호를 다룹니다."
        "자기 수용과 기본 가치감" -> "잘한 날의 나와 기대에 못 미친 날의 나를 같은 가치가 있는 사람으로 대할 수 있는지가 이 영역의 초점입니다."
        "자기 신뢰와 유능감 인식" -> "지금 답을 알고 있는지보다 모르는 문제도 배우고 해결해 나갈 수 있다고 믿는 자기평가에 관한 영역입니다."
        "실수 후 자기 대우" -> "잘못을 돌아보는 태도와 자신을 몰아붙이는 태도는 같지 않습니다. 실수 뒤 스스로에게 어떤 대우를 하는지가 핵심입니다."
        "비교와 외부 평가의 영향" -> "주변의 평가와 성과를 받아들이면서도 자신의 가치와 기준을 따로 유지할 수 있는지에 관한 자기평가입니다."
        "요구와 부담의 누적" -> "일의 양뿐 아니라 제한된 시간과 에너지 안에서 요구가 겹칠 때 느끼는 부담이 포함됩니다."
        "통제감과 예측 가능성" -> "해야 할 일을 바꾸거나 순서를 정할 여지가 있다고 느끼는지에 초점을 둡니다. 객관적인 통제 권한을 측정한 것은 아닙니다."
        "대처 자원과 회복 여지" -> "부담이 있는 날에도 도움을 구하고 잠시 멈출 여지가 있는지에 관한 자원입니다. 부담의 크기와는 별도로 읽어야 합니다."
        "일상 기능과 긴장의 영향" -> "일과가 끝난 뒤에도 남는 긴장, 쉬는 동안의 생각, 집중과 생활 활동의 어려움이 포함되는 영역입니다."
        "에너지 고갈과 회복 지연" -> "역할을 시작하기 전의 기운과 쉬고 난 뒤 돌아오는 에너지를 함께 다룹니다. 이때 피로의 원인까지 확정할 수는 없습니다."
        "심리적 거리와 참여 저하" -> "맡은 역할에서 느끼는 의미와 관여하고 싶은 마음이 달라지는 경험을 다룹니다. 역할에 대한 실제 능력을 평가하는 지표는 아닙니다."
        "집중과 사고 조절의 어려움" -> "같은 일을 맡더라도 생각을 정리하고 판단을 이어 가는 데 드는 노력이 달라질 수 있습니다. 그 어려움에 관한 영역입니다."
        "정서 조절의 어려움" -> "역할을 수행하는 중 감정이 올라오는 순간뿐 아니라 평소 상태로 돌아오는 데 필요한 노력에도 초점을 둡니다."
        "잠들기와 수면 유지" -> "잠자리에 누운 뒤 잠이 드는 과정과 잠든 후 수면이 이어지는 과정은 구별해서 이해할 필요가 있습니다."
        "수면 리듬과 환경" -> "생활 일정 때문에 원하는 시간에 쉬기 어려운 경우와 잠드는 시각 자체가 달라지는 경우가 모두 포함됩니다."
        "주관적 수면의 질과 회복감" -> "잠을 얼마나 잤는지와 아침에 얼마나 개운한지는 서로 다른 경험입니다. 여기서는 스스로 느끼는 수면의 질을 다룹니다."
        "낮 시간 기능과 졸림" -> "밤에 느낀 수면 문제와 별개로, 깨어 있어야 할 시간의 졸림과 집중·기억·활동의 어려움을 다룹니다."
        "음주 빈도와 양상" -> "술을 마시는 날의 빈도와 한 번 마실 때의 양은 각각 다른 정보입니다. 두 값을 하나의 빈도 지표로 읽지 않습니다."
        "음주 동기와 상황" -> "모임이나 익숙한 시간대 같은 음주 상황과 감정을 달래기 위해 술을 찾는 경험은 구분해야 합니다."
        "조절 경험과 반복 패턴" -> "술을 줄이려는 계획이 있었는지와 실제로 계획을 이어 가기 어려웠는지는 별개의 정보입니다."
        "다음 날 영향과 생활 결과" -> "음주 뒤 몸의 컨디션이 달라지는 경험과 일·관계·약속에 차질이 생기는 경험을 구별합니다."
        "식사 리듬과 몸의 신호" -> "몸에서 배고픔이나 포만감을 느끼는 경험과 생활 여건 속에서 식사를 챙길 수 있는지는 다른 문제입니다."
        "감정과 식사의 관계" -> "마음의 상태가 달라질 때 먹고 싶은 마음이나 식사 방식도 달라지는 경험을 다룹니다. 변화의 방향을 한쪽으로 단정하지 않습니다."
        "외부·사회적 단서의 영향" -> "음식이 놓인 환경이나 함께 식사하는 사람처럼 몸의 배고픔과는 다른 단서에 따라 식사 경험이 달라질 수 있습니다."
        "제한·조절 경험과 생활 영향" -> "식사 규칙이 주는 불안과 먹는 과정에서 느끼는 조절의 어려움이 초점입니다. 먹은 양만으로 판단하지 않습니다."
        "갑작스러운 신체·감정 반응" -> "갑작스러운 불안과 함께 경험하는 몸의 감각을 다룹니다. 이 결과만으로 신체 증상의 원인을 판단할 수는 없습니다."
        "신체감각 해석과 재발 걱정" -> "몸의 변화 자체와 그 변화가 다시 나타나거나 큰일로 이어질까 두려워하는 경험은 구별할 필요가 있습니다."
        "회피와 안전 행동" -> "불안이 생길 가능성을 예상해 이동이나 활동을 변경하거나 도움을 받을 수 있는 조건을 찾는 경험이 포함됩니다."
        "회복과 일상 영향" -> "강한 불안이 가라앉은 뒤에도 남는 피로와 활동 계획의 변화에 초점을 둡니다."
        "외상 경험 맥락" -> "경험의 맥락은 불편감 점수에 합산되는 지표가 아닙니다."
        "원치 않는 기억과 재경험" -> "떠올리려 하지 않았는데도 기억이나 꿈이 마음에 들어오는 경험에서 생기는 불편감을 다룹니다. 기억의 구체적인 내용까지 추정하지 않습니다."
        "회피와 거리두기" -> "기억과 감정을 마주하기 어렵거나 떠올릴 만한 상황과 거리를 두는 경험의 부담을 다룹니다."
        "감정·생각과 관계의 변화" -> "경험 이후 자신과 세상을 바라보는 시선, 감정, 관계에서 느끼는 변화와 불편감을 함께 다룹니다."
        "경계·각성과 일상 영향" -> "주변에 대한 경계, 갑작스러운 자극에 대한 민감함, 마음을 진정시키거나 쉬는 데 느끼는 어려움이 포함됩니다."
        "기분·에너지·수면 욕구 변화" -> "평소와 다른 기분이나 활력, 잠의 필요가 달라진 시기를 다룹니다. 잠을 못 잔 모든 경험이 같은 의미는 아닙니다."
        "생각·말·활동 속도 변화" -> "평소보다 생각과 말, 활동이 빨라지거나 달라지는 시기에 관한 지표입니다. 변화의 원인을 확정하는 값은 아닙니다."
        "자신감·충동적 선택과 결과" -> "평소와 다른 자신감과 신중함의 변화, 그때의 선택 및 결과를 다룹니다. 자신감 자체를 문제로 보지는 않습니다."
        "변화 시기의 지속·반복·기능 영향" -> "변화가 이어진 기간, 반복된 횟수, 주변의 관찰과 생활 영향은 각각 별도의 정보입니다."
        "감정의 강도와 회복" -> "감정이 얼마나 크게 움직인다고 느끼는지와 진정되는 데 드는 노력은 함께 살펴야 할 서로 다른 경험입니다."
        "관계의 안정감과 거리" -> "가까워지고 싶은 마음과 거리를 두고 싶은 마음, 관계의 안정감이 달라지는 경험을 다룹니다."
        "자기 이미지와 정체감" -> "상황과 관계에 따라 자신을 바라보는 시선이나 중요하게 여기는 것이 얼마나 달라진다고 느끼는지가 중심입니다."
        "충동과 행동 조절" -> "감정이 커지는 경험 자체보다 그 순간에 내린 선택과 이후에 느끼는 부담에 주목하는 영역입니다."
        "감정 회복을 돕는 방법" -> "도움이 된다고 느끼는 회복 방법은 어려움의 정도를 나타내는 점수와 구별합니다."
        "감정 알아차림" -> "감정에 이름을 붙이기 전에 먼저 마음의 변화를 알아차리는 단계가 있습니다. 그 과정에 관한 자기평가입니다."
        "감정에 이름 붙이기" -> "막연히 마음이 불편하다고 느끼는 것과 서운함·걱정·실망을 구별해 이름 붙이는 것은 다릅니다."
        "타인에게 표현하기" -> "마음을 알고 있더라도 그것이 상대에게 전해지는 것은 별개의 일입니다. 이 영역은 표현에 대한 자기평가입니다."
        "표현 조절" -> "솔직하게 표현하기와 말할 시점이나 말투를 고르기는 함께 작동할 수 있는 서로 다른 기술입니다."
        "관점 수용" -> "상대에게 동의하는 것과 그 사람이 왜 그렇게 생각하는지 이해하는 것은 다릅니다."
        "정서적 공감" -> "다른 사람의 상황을 이해하는 능력과 그 감정에 마음이 움직인다고 느끼는 경험을 구별해서 볼 필요가 있습니다. 이 영역은 후자에 초점을 둡니다."
        "공감 상황의 불편감" -> "타인의 감정에 마음이 움직이는 것과 그 상황에서 압도되거나 불편함을 느끼는 것은 구별해야 합니다."
        "공감 행동과 경계" -> "마음을 헤아리는 것, 상대가 원하는 도움을 묻는 것, 내가 감당할 범위를 정하는 것은 서로 다른 행동입니다."
        "공감 상황의 감정 구분·대처 자원" -> "상대의 감정과 내 감정을 구별하면서 실질적으로 도울 수 있는 범위를 판단하는 대처 자원입니다."
        "공감 후 정서 회복" -> "대화를 마친 뒤 내 마음에 남은 감정을 알아차리고 회복할 시간을 마련하는 능력에 관한 자기평가입니다."
        "사회적 의사소통" -> "말의 내용과 숨은 의도, 대화의 차례나 분위기를 파악하는 데 필요한 노력에 초점을 둡니다."
        "변화와 예측 가능성" -> "정해진 흐름이 갑자기 달라지는 경험과 충분한 안내를 받을 때의 편안함은 환경에 따라 달라질 수 있습니다."
        "관심의 집중과 반복" -> "한 주제에 깊이 몰입하고 세부에 관심을 두는 특성을 다룹니다. 몰입 자체와 생활 기능의 어려움은 구분합니다."
        "감각 경험과 환경" -> "같은 빛이나 소리, 촉감도 사람마다 다르게 느낄 수 있습니다. 이 영역은 감각 경험과 환경에서 생기는 부담에 관한 것입니다."
        "발달 시기와 생활 영향" -> "어린 시절부터 이어졌는지와 여러 생활 맥락에서 나타났는지는 각각 다른 정보입니다."
        "생활 기능 영향" -> "특성 자체와 별개로 일상에 추가적인 노력이나 환경 조정, 지원이 필요한지를 다룹니다."
        else -> "이 영역의 측정값은 해당 주제의 범위 안에서만 해석할 수 있습니다."
    }

    internal fun storyLevel(
        score: Double,
        meaning: DraftSignalMeaning,
        metric: EvidenceMetric,
        questionIds: Set<String> = emptySet()
    ): String {
        val band = when {
            score < 0.8 -> 0
            score < 1.6 -> 1
            score < 2.4 -> 2
            score < 3.2 -> 3
            else -> 4
        }
        return when (meaning) {
            DraftSignalMeaning.PERSONAL_RESOURCE -> when (metric) {
                EvidenceMetric.AGREEMENT -> listOf(
                    "이 자원에 관한 설명은 아직 자신의 모습과 거리가 있었어요.",
                    "이 설명과 자신의 모습이 맞닿는 정도는 낮은 편이었어요.",
                    "이 자원은 중간 정도로 자신의 모습과 맞닿아 있었어요.",
                    "이 자원에 관한 설명이 여러 면에서 자신의 모습과 잘 맞았어요.",
                    "이 자원에 관한 설명이 자신의 모습과 매우 가깝게 나타났어요."
                )[band]
                EvidenceMetric.OCCURRENCE_COUNT -> listOf(
                    "이 자원을 활용한 시기는 거의 없었어요.", "이 자원을 활용한 시기는 드물었어요.",
                    "이 자원을 활용한 시기는 중간 정도였어요.", "이 자원을 활용한 시기는 여러 차례 나타났어요.",
                    "이 자원을 활용하는 일이 반복됐어요."
                )[band]
                EvidenceMetric.OBSERVATION_COUNT -> listOf(
                    "주변에서 이 자원의 활용을 알아차리는 일은 거의 없었어요.", "주변에서 이 자원의 활용을 알아차리는 일은 드물었어요.",
                    "주변에서 이 자원의 활용을 알아차리는 정도는 중간 수준이었어요.", "주변에서 이 자원의 활용을 알아차리는 일이 여러 차례 있었어요.",
                    "주변에서 이 자원의 활용을 알아차리는 일이 반복됐어요."
                )[band]
                EvidenceMetric.FREQUENCY -> listOf(
                    "필요할 때 이 방법을 꺼내 쓰기는 아직 쉽지 않았어요.",
                    "가끔 힘을 보태지만 매번 손에 잡히는 방법은 아니었어요.",
                    "이 자원을 활용한 빈도는 중간 수준으로 나타났어요.",
                    "여러 장면에서 꽤 든든한 역할을 했어요.",
                    "여러 상황에서 자연스럽게 꺼내 쓰는 든든한 도구로 나타났어요."
                )[band]
                EvidenceMetric.IMPACT -> listOf(
                    "이 자원이 일상에 보탬이 되는 순간은 아직 많지 않았어요.",
                    "필요할 때 조금씩 힘을 보태는 정도였어요.",
                    "일상에 보탬이 된 정도는 중간 수준으로 나타났어요.",
                    "여러 상황에서 꽤 든든하게 힘을 보탰어요.",
                    "일상의 여러 장면에서 확실한 버팀목이 되어 주었어요."
                )[band]
                EvidenceMetric.DURATION -> listOf(
                    "이 자원을 꾸준히 이어 가기는 쉽지 않았어요.",
                    "잠시 활용할 수는 있지만 오래 유지되지는 않았어요.",
                    "이 자원을 활용한 기간은 중간 범위였어요.",
                    "필요한 동안 비교적 꾸준히 활용했어요.",
                    "여러 상황에서 안정적으로 이어 가는 힘이 되었어요."
                )[band]
                EvidenceMetric.EXPERIENCE_INTENSITY -> listOf(
                    "이 자원이 힘을 발휘하는 순간은 많지 않았어요.",
                    "가끔 도움이 되지만 크게 체감되지는 않았어요.",
                    "도움으로 체감한 강도는 중간 수준이었어요.",
                    "필요한 순간에 꽤 든든한 힘이 되었어요.",
                    "중요한 순간마다 분명한 힘으로 발휘되었어요."
                )[band]
                EvidenceMetric.QUANTITY -> listOf(
                    "이 자원의 활용량은 적은 편이었어요.",
                    "이 자원의 활용량은 비교적 적었어요.",
                    "이 자원의 활용량은 중간 범위였어요.",
                    "이 자원의 활용량은 비교적 많았어요.",
                    "이 자원의 활용량은 많은 편이었어요."
                )[band]
                EvidenceMetric.DIRECTIONAL_PREFERENCE -> listOf(
                    "이 방식에 끌리는 마음은 크지 않았어요.",
                    "이 방식에 대한 선호는 아직 강하지 않았어요.",
                    "이 방식에 관한 선호는 중간 범위였어요.",
                    "대체로 이 방식이 편하고 자연스러웠어요.",
                    "여러 상황에서 이 방식을 선호하는 모습이 뚜렷했어요."
                )[band]
                EvidenceMetric.ENDORSED_BEHAVIOR -> listOf(
                    "이 방법을 실제 행동으로 옮기기는 쉽지 않았어요.",
                    "필요할 때 가끔 실천하는 정도였어요.",
                    "이 방법을 실천하는 정도는 중간 수준으로 나타났어요.",
                    "여러 상황에서 비교적 자연스럽게 실천했어요.",
                    "이 방법을 일상에서 꾸준히 활용했어요."
                )[band]
            }
            DraftSignalMeaning.PATTERN_ENDORSEMENT -> when (metric) {
                EvidenceMetric.DURATION -> listOf(
                    "그 장면이 오래 이어지는 일은 드물었어요.", "대체로 짧게 지나가는 장면이었어요.",
                    "이 경험은 중간 범위의 기간 동안 이어졌어요.", "여러 날 이어지는 장면으로 나타났어요.",
                    "일주일 이상 이어지는 시기도 있었어요."
                )[band]
                EvidenceMetric.OCCURRENCE_COUNT -> if (questionIds.any { it == "ALC-11" || it == "ALC-20" }) {
                    listOf(
                        "음주와 관련한 생활 차질은 거의 나타나지 않았어요.",
                        "음주와 관련한 생활 차질은 드물게 나타났어요.",
                        "음주와 관련한 생활 차질의 발생 횟수는 중간 수준이었어요.",
                        "음주와 관련한 생활 차질이 여러 차례 나타났어요.",
                        "음주와 관련한 생활 차질이 반복해서 나타났어요."
                    )[band]
                } else listOf(
                    "변화가 나타난 시기는 거의 없었어요.", "변화가 나타난 시기는 드물었어요.",
                    "변화 시기의 발생 횟수는 중간 범위였어요.", "여러 차례 변화 시기가 나타났어요.",
                    "변화 시기가 반복해서 나타났어요."
                )[band]
                EvidenceMetric.OBSERVATION_COUNT -> listOf(
                    "주변에서 평소와 다른 변화를 알아차리는 일은 없거나 드물었어요.",
                    "주변에서 변화를 알아차리는 일은 많지 않았어요.",
                    "주변에서 변화를 알아차리는 횟수는 중간 범위였어요.",
                    "주변에서 변화를 알아차리는 일이 여러 차례 있었어요.",
                    "주변에서 평소와 다른 변화를 반복해서 알아차리는 일이 있었어요."
                )[band]
                EvidenceMetric.FREQUENCY -> listOf(
                    "이 경험은 드물게 나타났어요.", "가끔 경험하는 편이에요.",
                    "이 경험의 빈도는 평균적으로 중간 수준으로 나타났어요.", "생활 속에서 비교적 자주 경험했어요.",
                    "반복적으로 경험하는 일이 많았어요."
                )[band]
                EvidenceMetric.IMPACT -> listOf(
                    "일상에 미친 영향은 크지 않은 편이에요.", "영향이 생겨도 대체로 감당 가능한 수준이었어요.",
                    "일상에 미친 영향은 중간 정도였어요.", "일부 일상 활동에 뚜렷한 부담을 주었어요.",
                    "일상 흐름에 상당한 부담으로 작용했어요."
                )[band]
                EvidenceMetric.EXPERIENCE_INTENSITY -> listOf(
                    "경험의 강도는 낮은 편이에요.", "강하게 느껴지는 순간은 많지 않았어요.",
                    "경험의 체감 강도는 중간 수준으로 나타났어요.", "비교적 강하게 경험한 순간이 있었어요.",
                    "경험 자체의 강도가 크게 느껴졌어요."
                )[band]
                EvidenceMetric.QUANTITY -> listOf(
                    "경험한 양은 적은 편이에요.", "경험한 양은 비교적 적어요.",
                    "경험한 양은 중간 범위예요.", "경험한 양은 비교적 많아요.",
                    "경험한 양은 많은 편이에요."
                )[band]
                EvidenceMetric.AGREEMENT -> listOf(
                    "이 설명과 자신이 맞닿는 정도는 낮았어요.", "이 설명에 대한 동의 정도는 낮은 편이었어요.",
                    "이 설명은 자신의 모습과 중간 정도로 맞닿아 있었어요.", "대체로 이 설명에 가까운 선택을 했어요.",
                    "이 설명에 매우 동의했어요."
                )[band]
                EvidenceMetric.DIRECTIONAL_PREFERENCE -> listOf(
                    "이런 선택 방향은 자신과 잘 맞지 않았어요.",
                    "한쪽 선호 방향이 뚜렷하게 나타나지는 않았어요.",
                    "선호 방향은 중간 범위였어요.",
                    "대체로 한 방향을 편하게 선택했어요.",
                    "여러 상황에서 선호 방향이 한결같았어요."
                )[band]
                EvidenceMetric.ENDORSED_BEHAVIOR -> listOf(
                    "이 행동은 생활 속에서 거의 반복되지 않았어요.",
                    "이 행동은 가끔 나타나는 편이었어요.",
                    "이 행동은 중간 수준으로 나타났어요.",
                    "이 행동은 생활 속에서 자주 반복되었어요.",
                    "이 행동은 여러 장면에서 꾸준히 반복되었어요."
                )[band]
            }
            DraftSignalMeaning.SYMPTOM_EXPERIENCE -> when (metric) {
                EvidenceMetric.OCCURRENCE_COUNT -> listOf(
                    "변화가 나타난 시기는 거의 없었어요.", "변화가 나타난 시기는 드물었어요.",
                    "변화 시기의 발생 횟수는 중간 범위였어요.", "여러 차례 변화 시기가 나타났어요.",
                    "변화 시기가 반복해서 나타났어요."
                )[band]
                EvidenceMetric.OBSERVATION_COUNT -> listOf(
                    "주변에서 평소와 다른 변화를 알아차리는 일은 없거나 드물었어요.",
                    "주변에서 변화를 알아차리는 일은 많지 않았어요.",
                    "주변에서 변화를 알아차리는 횟수는 중간 범위였어요.",
                    "주변에서 변화를 알아차리는 일이 여러 차례 있었어요.",
                    "주변에서 평소와 다른 변화를 반복해서 알아차리는 일이 있었어요."
                )[band]
                EvidenceMetric.FREQUENCY -> listOf(
                    "이런 경험은 거의 나타나지 않았어요.", "이런 경험은 드물게 나타났어요.",
                    "이런 경험의 빈도는 중간 정도로 나타났어요.", "이런 경험은 자주 나타났어요.",
                    "이런 경험은 매우 자주 나타났어요."
                )[band]
                EvidenceMetric.DURATION -> listOf(
                    "이 경험은 짧게 지나갔어요.", "오래 이어지는 경우는 드물었어요.",
                    "이 경험은 중간 범위의 기간 동안 이어졌어요.", "비교적 오래 이어졌어요.", "오랜 기간 이어지는 경험이 많았어요."
                )[band]
                EvidenceMetric.IMPACT -> listOf(
                    "일상에 미치는 영향은 거의 없었어요.", "일상에 미치는 영향은 크지 않았어요.",
                    "일상에 미치는 영향은 중간 수준으로 나타났어요.", "일상에 미치는 영향이 꽤 크게 나타났어요.",
                    "일상에 미치는 영향이 크게 나타났어요."
                )[band]
                EvidenceMetric.EXPERIENCE_INTENSITY -> listOf(
                    "경험 자체의 강도는 낮았어요.", "강하게 느껴지는 순간은 많지 않았어요.",
                    "경험 자체의 강도는 중간 수준이었어요.", "비교적 강하게 경험했어요.",
                    "경험의 강도가 매우 높게 느껴졌어요."
                )[band]
                EvidenceMetric.QUANTITY -> listOf(
                    "술을 마신 날의 음주량은 적은 편이었어요.",
                    "술을 마신 날의 음주량은 비교적 적었어요.",
                    "술을 마신 날의 음주량은 중간 범위였어요.",
                    "술을 마신 날의 음주량은 비교적 많았어요.",
                    "술을 마신 날의 음주량은 많은 편이었어요."
                )[band]
                EvidenceMetric.AGREEMENT -> listOf(
                    "이 설명에 동의하는 정도는 낮았어요.", "이 설명에 대한 동의 정도는 낮은 편이었어요.",
                    "이 설명은 자신의 모습과 중간 정도로 맞닿아 있었어요.", "대체로 이 설명에 동의했어요.",
                    "이 설명에 매우 동의했어요."
                )[band]
                EvidenceMetric.DIRECTIONAL_PREFERENCE -> listOf(
                    "이런 선택 방향이 자신과 맞는 순간은 많지 않았어요.",
                    "이 선택 방향에 대한 선호는 낮은 편이었어요.",
                    "선호는 중간 범위로 나타났어요.",
                    "대체로 이 선택 방향이 자신과 잘 맞았어요.",
                    "여러 상황에서 이 선택 방향이 자연스럽게 드러났어요."
                )[band]
                EvidenceMetric.ENDORSED_BEHAVIOR -> listOf(
                    "이 행동 경험은 거의 나타나지 않는 편이에요.",
                    "이 행동 경험은 드물게 나타나는 편이에요.",
                    "이 행동 경험은 중간 수준으로 나타나요.",
                    "이 행동 경험은 비교적 자주 나타나는 편이에요.",
                    "이 행동 경험은 여러 생활 장면에서 자주 나타나는 편이에요."
                )[band]
            }
            else -> listOf(
                "이런 경험은 거의 모습을 드러내지 않았어요.",
                "가끔 신경을 건드리지만 금세 다음 일로 넘어갈 수 있었어요.",
                "무난한 날도 있고 잠시 발목을 잡는 날도 있었어요.",
                "일상에서 여러 번 마주쳐 신경을 써야 하는 순간이었어요.",
                "하루의 흐름에 자주 끼어들 만큼 존재감이 컸어요."
            )[band]
        }
    }

    private fun ordinalNarrativeMedian(domain: DraftDomainResult): Double? {
        val isOrdinalReportFacet = domain.evidence.any { evidence ->
            val questionId = evidence.questionId
            questionId.startsWith("MOOD-") ||
                questionId.startsWith("ANX-") ||
                questionId.startsWith("SOC-") ||
                questionId.startsWith("SE-") ||
                questionId.startsWith("TR-") ||
                questionId.startsWith("BO-") ||
                questionId.startsWith("SL-") ||
                questionId.startsWith("PAN-") ||
                questionId.startsWith("BPD-") ||
                (questionId.startsWith("OCD-") &&
                    domain.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE &&
                    domain.metric in setOf(EvidenceMetric.IMPACT, EvidenceMetric.DURATION)) ||
                ((questionId.startsWith("ALC-") || questionId.startsWith("ATE-")) &&
                    domain.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE &&
                    domain.metric == EvidenceMetric.FREQUENCY)
        }
        if (!isOrdinalReportFacet) return null
        val sorted = domain.evidence.asSequence()
            .filter {
                it.meaning == domain.meaning &&
                    it.metric == domain.metric &&
                    it.interpretedScore != null &&
                    !it.safetyConcern &&
                    it.meaning != DraftSignalMeaning.CONTEXT_ONLY &&
                    it.meaning != DraftSignalMeaning.SAFETY_CHECK
            }
            .distinctBy { it.questionId }
            .mapNotNull { it.interpretedScore }
            .filter { it in 0.0..4.0 && it % 1.0 == 0.0 }
            .sorted()
            .toList()
        if (sorted.isEmpty()) return null
        // These report families use ordered categories; an even count takes the lower median.
        return sorted[(sorted.size - 1) / 2]
    }

    /**
     * Audience-facing discoveries from authored, directly relevant item groups.
     * General text replaces a generic frequency/agreement paragraph only when
     * the whole scored facet supports it; professional text adds the narrower
     * meaning to the existing accurate metric summary. Missing, contrary or
     * mixed evidence uses the existing measured narrative, not a causal story.
     */
    private fun audienceFacetVoice(domain: DraftDomainResult, professional: Boolean): String? {
        if (domain.scoredCount < 3 || domain.scoredCoverage < 0.75 ||
            domain.evidence.mapNotNull { it.interpretedScore }.any { it < 3.0 }
        ) return null
        fun supported(ids: Set<String>, metric: EvidenceMetric, meaning: DraftSignalMeaning): Boolean {
            if (domain.metric != metric || domain.meaning != meaning) return false
            val selected = domain.evidence.filter { it.questionId in ids }
            return selected.map { it.questionId }.toSet() == ids &&
                selected.all { it.metric == metric && it.meaning == meaning &&
                    (it.interpretedScore ?: -1.0) >= 3.0 }
        }

        return when (domain.domain) {
            "걱정의 확장과 지속" -> if (supported(setOf("ANX-02", "ANX-03", "ANX-14"),
                    EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE)) {
                if (professional)
                    "반복된 걱정, 주의 전환의 어려움, 쉬는 중 생각의 재개를 직접 다루는 세 지표가 모두 높은 빈도 범주에 속합니다. 걱정의 주제나 발생 원인은 특정되지 않으며, 각 경험이 같은 날 일어났는지도 알 수 없습니다."
                else
                    "이미 생각을 마친 일인데도 마음이 그 자리로 되돌아오는 경험이 자주 나타나요. 다른 일에 몰두하거나 쉬려 할 때까지 걱정이 다시 문을 두드리는 모습이에요. 걱정의 이유를 단정하기보다는 생각이 계속 이어지는 부담 자체에 주목할 필요가 있어요."
            } else null
            "에너지 고갈과 회복 지연" -> if (supported(setOf("BO-02", "BO-04", "BO-17"),
                    EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE)) {
                if (professional)
                    "휴식 뒤의 에너지, 평소 상태로 돌아오는 데 걸리는 체감, 다음 역할에 필요한 기운을 다루는 세 지표가 모두 높은 빈도 범주입니다. 휴식의 양·질이나 회복이 늦어진 원인을 측정한 것은 아닙니다."
                else
                    "쉬는 시간이 있어도 다음 일을 감당할 기운이 좀처럼 돌아오지 않는 경험이 반복되는 편이에요. 단순히 피곤한 순간뿐 아니라 회복의 속도까지 살펴볼 필요가 있는 모습입니다. 휴식이 부족해서라고 단정할 수는 없어요."
            } else null
            "주관적 수면의 질과 회복감" -> if (supported(setOf("SL-09", "SL-10", "SL-19"),
                    EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE)) {
                if (professional)
                    "기상 후 회복감, 전반적 수면 만족도, 충분히 잤다고 느껴도 남는 피로를 다루는 세 지표가 모두 높은 빈도 범주입니다. 주관적 수면 시간이 충분하다는 느낌과 실제 수면 길이·의학적 원인은 구별해야 합니다."
                else
                    "잠을 충분히 잤다고 느낀 날에도 몸과 마음이 개운하지 않은 경험이 자주 나타나요. 침대에 머문 시간과 아침에 느끼는 회복감은 서로 다른 이야기예요. 실제 수면 시간이나 개운하지 않은 원인은 여기에서 알 수 없어요."
            } else null
            "사회적 의사소통" -> if (supported(setOf("AUT-03", "AUT-04", "AUT-18"),
                    EvidenceMetric.AGREEMENT, DraftSignalMeaning.PATTERN_ENDORSEMENT)) {
                if (professional)
                    "비언어적 신호의 처리, 말투·표정을 의식적으로 조정하는 경험, 암묵적인 기대를 함께 이해할 때 필요한 추가 시간에 관한 세 지표에서 높은 동의 범주입니다. 소통 과정에 들이는 주관적 노력이며 실제 외부에 보이는 모습이나 위장 행동의 동기·빈도는 확인되지 않습니다."
                else
                    "말의 뜻뿐 아니라 표정과 말투, 직접 말하지 않은 기대까지 헤아리는 일에 의식적인 노력을 들이는 편이라고 느끼고 있어요. 대화에 들이는 이러한 노력과 다른 사람이 보는 모습은 구별할 필요가 있어요. 겉으로 얼마나 자연스럽게 보이는지는 알 수 없습니다."
            } else null
            "기분과 흥미" -> if (supported(setOf("MOOD-02", "MOOD-14", "MOOD-15"),
                    EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE)) {
                if (professional)
                    "즐거운 활동에서의 흥미 감소, 활동 전 기대감의 저하, 좋은 일이 있은 뒤 만족감의 지속 어려움을 다룬 세 지표가 높은 2주 빈도 범주에 속합니다. 두 주간의 자기보고이며 장기 지속 여부나 진단은 확정하지 않습니다."
                else
                    "즐거운 일을 시작하기 전의 기대감부터 경험한 뒤의 기쁨까지, 평소와 다른 변화가 여러 날 나타난 편이에요. 단순히 슬픈 기분만이 아니라 좋아하던 일에서 느끼는 만족감의 변화도 함께 돌볼 만한 단서입니다."
            } else null
            "책임감·확인 관련 부담" -> if (supported(setOf("OCD-04", "OCD-05", "OCD-16"),
                    EvidenceMetric.IMPACT, DraftSignalMeaning.SYMPTOM_EXPERIENCE)) {
                if (professional)
                    "실수에 대한 우려, 완료 후 남는 불확실감, 반복 확인에 관한 세 지표에서 높은 생활 영향 범주가 확인됩니다. 이 지표는 확인 횟수나 객관적 위험, 성격적 꼼꼼함을 직접 측정하지 않습니다."
                else
                    "한 번 확인을 마쳤는데도 마음이 안심되지 않아 다시 돌아보는 경험의 부담이 큰 편이에요. 작은 실수가 큰 문제로 이어질까 신경 쓰이는 일과 이미 마친 일을 다시 확인하는 일은 단순히 꼼꼼하다는 성격 평가와는 구별해서 이해할 필요가 있어요."
            } else null
            "부정적 평가와 시선에 대한 걱정" -> if (supported(setOf("SOC-01", "SOC-03", "SOC-13"),
                    EvidenceMetric.IMPACT, DraftSignalMeaning.SYMPTOM_EXPERIENCE)) {
                if (professional)
                    "대화 중 평가 신호에 주의를 두는 부담, 대화 후 부정적으로 평가받았을 가능성에 대한 걱정 등 세 지표의 긴장·생활 영향 범주가 높습니다. 내향성, 교류 선호, 타인의 실제 평가를 직접 확인하지는 않습니다."
                else
                    "대화하는 동안 상대의 표정을 살피고, 대화가 끝난 뒤에도 내 말이 어떻게 받아들여졌을지 되짚는 경험의 부담이 큰 편이에요. 사람들과 함께 있는 것을 좋아하는지와 타인의 평가가 부담스러운지는 별개의 문제입니다."
            } else null
            "대처 자원과 회복 여지" -> if (supported(setOf("STR-09", "STR-10", "STR-11"),
                    EvidenceMetric.FREQUENCY, DraftSignalMeaning.PERSONAL_RESOURCE)) {
                if (professional)
                    "도움 요청, 상황을 정리할 여유, 휴식이나 활동을 통한 긴장 완화에 관한 세 자원 지표의 자기보고 빈도가 높습니다. 실제 효과의 크기나 어떤 특정 방법이 가장 효과적인지는 측정하지 않았습니다."
                else
                    "부담이 커지는 순간에도 도움을 요청하고 잠시 멈춰 상황을 정리하며, 자신에게 맞는 휴식으로 긴장을 덜어보는 자원을 자주 활용할 수 있었어요. 부담 자체가 작다는 뜻은 아니며, 이미 가지고 있는 대처 자원을 기억해 둘 가치가 있습니다."
            } else null
            "조절 경험과 반복 패턴" -> if (supported(setOf("ALC-08", "ALC-09", "ALC-17"),
                    EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE)) {
                if (professional)
                    "중단 의도와 실제 행동의 차이, 음주 관련 생각의 주의 방해, 음주 전 계획을 지키기 어려운 경험에 관한 세 지표의 빈도 범주가 높습니다. 음주량·음주일 수·의존 진단이나 실제 위험도와 동일한 지표는 아닙니다."
                else
                    "술을 얼마나 자주 마시는지만으로는 설명되지 않는 경험이 있어요. 그만 마시겠다는 생각이나 미리 정한 계획을 지키기 어렵고 음주 생각이 다른 활동에 영향을 주는 경험이 반복되는 편입니다. 이런 조절 경험을 중요하게 살펴볼 필요가 있어요."
            } else null
            "감정과 식사의 관계" -> if (supported(setOf("ATE-05", "ATE-06", "ATE-08"),
                    EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE)) {
                if (professional)
                    "긴장·불안 또는 기분 저하와 관련된 식사 경험의 변화, 식사 후 정서적 부담을 다루는 세 지표의 빈도 범주가 높습니다. 먹은 양이나 체중, 신체 상태, 감정의 인과관계는 이 지표만으로 판정하지 않습니다."
                else
                    "긴장하거나 속상한 순간에 식사 경험이 평소와 달라지고, 식사 뒤 마음이 불편해지는 경험도 반복되는 편이에요. 먹는 행동을 옳고 그름으로 판단하기보다는 감정과 식사에서 겪는 부담을 함께 살피는 데 의미가 있습니다."
            } else null
            "신체감각 해석과 재발 걱정" -> if (supported(setOf("PAN-05", "PAN-07", "PAN-20"),
                    EvidenceMetric.FREQUENCY, DraftSignalMeaning.SYMPTOM_EXPERIENCE)) {
                if (professional)
                    "신체감각에 대한 걱정, 증상이 없는 때의 재발 우려, 작은 신체감각에 대한 확인을 다룬 세 지표가 높은 빈도 범주입니다. 신체 증상의 원인이나 재발 가능성을 예측하지 않으며, 현재 신체적 위험 여부도 이 점수로 판단할 수 없습니다."
                else
                    "갑작스러운 불편이 지나간 뒤에도 다시 생길까 봐 마음이 놓이지 않고 작은 몸의 변화까지 신경 쓰는 경험이 자주 나타나요. 실제 반응이 일어나는 순간과 재발을 걱정하는 시간은 구별해서 이해해야 합니다."
            } else null
            "경계·각성과 일상 영향" -> if (supported(setOf("TR-13", "TR-14", "TR-24"),
                    EvidenceMetric.IMPACT, DraftSignalMeaning.SYMPTOM_EXPERIENCE)) {
                if (professional)
                    "지속적인 경계, 예상하지 못한 자극에 대한 반응, 경계와 놀람에 따른 피로에 관한 세 지표의 생활 영향 범주가 높습니다. 특정 사건의 성격이나 인과관계는 확정하지 않으며 실제 안전 여부와 구별합니다."
                else
                    "주변에 신경을 곤두세우거나 예상하지 못한 소리와 움직임에 크게 반응하는 경험 자체의 불편이 큰 편이에요. 그런 긴장 때문에 지치는 경험도 포함됩니다. 무엇이 그 반응을 일으켰는지, 실제 위협이 있는지는 별도로 구별해야 합니다."
            } else null
            "관계의 안정감과 거리" -> if (supported(setOf("BPD-06", "BPD-17", "BPD-18"),
                    EvidenceMetric.AGREEMENT, DraftSignalMeaning.PATTERN_ENDORSEMENT)) {
                if (professional)
                    "친밀감과 거리의 변화, 갈등 후 거리 두기, 상처를 피하려는 관계 내 거리 조절에 관한 세 자기보고 동의 지표가 높은 범주입니다. 구체적 상대, 사건의 순서, 애착 유형 또는 성격장애 진단을 확정하지 않습니다."
                else
                    "가까워지고 싶은 마음이 있으면서도 갈등이나 상처를 걱정하는 순간에는 거리를 두고 싶은 마음이 커지는 경험에 비교적 강하게 동의했어요. 관계에서 친밀감과 상처받지 않으려는 마음을 함께 이해할 단서이지, 관계의 미래를 결정하는 성격 판정은 아닙니다."
            } else null
            else -> null
        }
    }

    private fun domainNarrative(
        domain: DraftDomainResult, professional: Boolean,
        statedMeasurementBoundaries: MutableSet<String>? = null
    ): String {
        if (domain.evidence.any { it.questionId == "AUT-15" || it.questionId == "AUT-16" }) {
            return autismDevelopmentalHistoryNarrative(domain, professional)
        }
        val ordinalMedian = ordinalNarrativeMedian(domain)
        val usesOrdinalMedian = ordinalMedian != null
        val mean = ordinalMedian ?: domain.meanScore ?: return when (domain.meaning) {
            DraftSignalMeaning.CONTEXT_ONLY -> contextOnlyNarrative(domain, professional)
            DraftSignalMeaning.SAFETY_CHECK -> "일반 영역 점수와 분리해 안전 확인 정보로 살펴봤습니다."
            else -> "점수화할 근거가 없어 이 영역은 설명에서 제외했습니다."
        }
        ocdDailyTimeNarrative(domain, mean, professional)?.let { return it }
        bipolarDurationNoEpisodeNarrative(domain, professional)?.let {
            val scene = if (professional) professionalStoryScene(domain.domain) else storyScene(domain.domain)
            val separator = if (professional) "\n" else " "
            return listOfNotNull(
                "$scene$separator$it",
                unscoredResponseNote(domain, professional)
            ).joinToString(" ")
        }
        if (domain.scoredCount < 3) {
            // Keep the item-level evidence limitation, but anchor it in this
            // facet's actual life scene instead of repeating one generic opener.
            val scene = if (professional) professionalStoryScene(domain.domain) else storyScene(domain.domain)
            val separator = if (professional) "\n" else " "
            return listOfNotNull(
                "$scene$separator${limitedEvidenceNarrative(domain, mean, professional, usesOrdinalMedian)}",
                unscoredResponseNote(domain, professional)
            ).joinToString(" ")
        }
        if (!professional) {
            (emotionResourceVoice(domain, mean) ?: relationalSelfAssessmentVoice(domain, mean) ?: audienceFacetVoice(domain, professional = false))?.let { voice ->
                return listOfNotNull(voice, unscoredResponseNote(domain, professional = false)).joinToString(" ")
            }
            val scene = storyScene(domain.domain)
            val story = storyLevel(
                mean, domain.meaning, domain.metric, domain.evidence.map { it.questionId }.toSet()
            )
            return listOfNotNull(
                "$scene $story",
                unscoredResponseNote(domain, professional = false)
            ).joinToString(" ")
        }
        val opening = "${professionalStoryScene(domain.domain)}\n${professionalDomainEvidenceSummary(domain, mean, usesOrdinalMedian, statedMeasurementBoundaries)}"
        val uncertaintyCount = domain.evidence.count {
            it.interpretedScore == null && !isUnquantifiedBipolarRecurrence(it)
        }
        val detail = if (uncertaintyCount > 0) {
            if (usesOrdinalMedian) {
                "점수화되지 않은 ${uncertaintyCount}개 항목은 중앙 응답 범주 산출에서 제외했습니다. 범주 간 간격을 같다고 가정하지 않으며, 확인 가능한 응답 범위 안에서만 해석합니다."
            } else {
                "점수화되지 않은 ${uncertaintyCount}개 항목은 평균에서 제외했습니다. 이 영역은 점수화된 근거가 뒷받침하는 범위 안에서 해석합니다."
            }
        } else null
        return listOfNotNull(opening, audienceFacetVoice(domain, professional = true), detail).joinToString(" ")
    }

    // These four facets measure perceived emotion skills, not independently
    // observed ability. Use authored, facet-specific voices only when coverage
    // is adequate and the scored evidence does not disagree substantially.
    private fun emotionResourceVoice(domain: DraftDomainResult, value: Double): String? {
        if (domain.meaning != DraftSignalMeaning.PERSONAL_RESOURCE ||
            domain.metric != EvidenceMetric.AGREEMENT ||
            domain.scoredCount < 3 || domain.scoredCoverage < 0.75 ||
            domain.evidence.any { !it.questionId.startsWith("EMO-") }
        ) return null
        val signals = domain.evidence.mapNotNull { it.interpretedScore }
        if (signals.size < 3 || signals.maxOrNull()!! - signals.minOrNull()!! > 1.0) return null
        val band = when {
            value < 0.8 -> 0
            value < 1.6 -> 1
            value < 2.4 -> 2
            value < 3.2 -> 3
            else -> 4
        }
        return when (domain.domain) {
            "감정 알아차림" -> listOf(
                "마음의 변화가 시작되는 순간을 알아차리는 일은 아직 스스로에게 매우 어렵게 느껴지는 편이에요.",
                "기분이 달라지는 순간을 알아차리는 데 다소 어려움을 느끼는 쪽에 가까워요.",
                "마음의 변화를 알아차리는 일에 대해서는 스스로 중간 정도로 평가하고 있어요.",
                "기분이 변하는 순간을 알아차리는 일이 자신에게 비교적 익숙하게 느껴져요.",
                "마음이 움직이기 시작하는 순간을 알아차리는 일을 자신에게 매우 익숙한 기술로 느끼고 있어요."
            )[band]
            "감정에 이름 붙이기" -> listOf(
                "복잡한 기분을 정확한 말로 옮기는 일에는 스스로 큰 어려움을 느끼는 편이에요. 마음을 느끼는 것과 그 마음에 이름을 붙이는 것은 달라요.",
                "막연한 불편함 속에서 서운함이나 걱정 같은 단어를 골라내는 기술은 아직 익숙하지 않은 쪽에 가까워요.",
                "복잡한 감정 사이에서 알맞은 단어를 찾는 일은 스스로 평가하기에 중간 수준이에요.",
                "좋다, 나쁘다라는 말 너머의 감정을 구별하고 이름 붙이는 일을 비교적 편안하게 느끼고 있어요.",
                "여러 감정이 섞인 순간에도 내 마음을 구체적인 말로 풀어내는 기술을 자신의 뚜렷한 자원으로 느끼고 있어요."
            )[band]
            "타인에게 표현하기" -> listOf(
                "마음을 이해하는 것과 누군가에게 전하는 것은 별개예요. 마음을 밖으로 전하는 일은 스스로 매우 어렵게 느끼는 편이에요.",
                "고마움이나 필요한 감정을 다른 사람에게 전하는 기술은 아직 편안하지 않은 쪽에 가까워요.",
                "내 마음을 상대에게 전달하는 기술에 대한 자기평가는 중간 정도예요.",
                "상대에게 내 마음을 전할 방법을 찾는 일이 비교적 익숙하게 느껴져요.",
                "마음에 머무는 감정을 상대가 이해할 수 있는 방식으로 전하는 일을 자신의 뚜렷한 강점으로 느끼고 있어요."
            )[band]
            "표현 조절" -> listOf(
                "솔직한 마음과 상황에 맞는 표현 사이에서 균형을 잡는 일은 스스로 매우 어렵게 느끼는 편이에요.",
                "마음을 전할 시점과 말의 강도를 조정하는 기술은 아직 스스로에게 낯선 편이에요.",
                "감정을 솔직하면서도 상황에 맞게 표현하는 기술에 대해서는 스스로 중간 수준으로 평가하고 있어요.",
                "감정을 숨기지 않으면서도 전달할 시점과 방식을 고르는 일이 비교적 익숙하게 느껴져요.",
                "내 마음과 상대의 상황을 함께 고려해 표현 방식을 고르는 기술을 자신의 뚜렷한 자원으로 느끼고 있어요."
            )[band]
            else -> null
        }
    }

    // Agreement facets describe self-perception, not observed abilities or relationship outcomes.
    // Preserve the general story fallback for incomplete or contradictory measurements.
    private fun relationalSelfAssessmentVoice(domain: DraftDomainResult, value: Double): String? {
        if (domain.metric != EvidenceMetric.AGREEMENT ||
            domain.scoredCount < 3 || domain.scoredCoverage < 0.75
        ) return null
        val scores = domain.evidence.mapNotNull { it.interpretedScore }
        if (scores.size < 3 || scores.maxOrNull()!! - scores.minOrNull()!! > 1.0) return null
        val band = when {
            value < 0.8 -> 0
            value < 1.6 -> 1
            value < 2.4 -> 2
            value < 3.2 -> 3
            else -> 4
        }
        fun matches(prefix: String, meaning: DraftSignalMeaning): Boolean =
            domain.meaning == meaning && domain.evidence.all { it.questionId.startsWith(prefix) }
        return when {
            domain.domain == "관계 불안" && matches("ATT-A", DraftSignalMeaning.PATTERN_ENDORSEMENT) -> listOf(
                "가까운 사이에서 연락이나 의견이 엇갈려도 관계 자체가 위태로워졌다고 느끼는 쪽은 아니에요.",
                "상대의 반응이 달라질 때 관계를 다시 확인하고 싶은 마음에는 대체로 크게 공감하지 않는 편이에요.",
                "관계가 멀어질까 걱정하고 상대의 마음을 확인하려는 모습은 어느 한쪽으로 선명하게 기울지 않아요.",
                "답장이 늦거나 갈등이 생길 때는, 관계가 여전히 괜찮은지 확신을 얻고 싶은 마음에 비교적 가까워요.",
                "가까운 사람과 의견이 엇갈릴 때는, 갈등 자체만큼 관계가 계속 이어질지에 대한 확신이 중요하게 느껴지는 편이에요. 상대의 마음을 확인하고 싶다는 쪽에 매우 가까워요."
            )[band]
            domain.domain == "친밀감 회피" && matches("ATT-V", DraftSignalMeaning.PATTERN_ENDORSEMENT) -> listOf(
                "속마음을 나누거나 서로에게 기대는 과정에서 정서적인 거리를 먼저 확보하고 싶다는 설명은 자신과 거리가 있어요.",
                "가까운 사람에게 기대기보다 혼자 해결하는 편을 택한다는 설명에는 다소 낮게 공감하는 편이에요.",
                "가까운 관계에서도 혼자 정리할 시간과 정서적인 거리를 얼마나 원하는지는 한쪽으로 단정하기 어려워요.",
                "마음을 나눠야 하는 순간에는, 혼자 생각하고 감정을 정리할 공간을 비교적 중요하게 여기는 편이에요.",
                "관계가 가까워지더라도 혼자 정리할 공간을 지키고 감정적으로 기대지 않으려는 모습에 매우 가깝다고 느껴요. 이 거리감은 관계에 대한 애정의 크기와는 별개예요."
            )[band]
            domain.domain == "자기 수용과 기본 가치감" && matches("SE-", DraftSignalMeaning.PERSONAL_RESOURCE) -> listOf(
                "성과나 인정과 별개로 자신에게 가치가 있다고 여기는 일은 스스로 매우 어렵게 느끼는 편이에요.",
                "마음에 들지 않는 자신의 모습까지 받아들이는 데는 아직 어려움을 느끼는 쪽에 가까워요.",
                "잘하는 점만이 아니라 부족한 점까지 받아들이는 태도가 상황에 따라 달라진다고 느끼는 편이에요.",
                "기대에 못 미친 날에도 자신의 가치를 성과와 구별해 인정하는 일은 비교적 익숙하게 느껴져요.",
                "성과를 내지 못한 날에도, 나라는 사람의 가치는 그것으로 결정되지 않는다고 느끼는 편이에요. 자신을 지지할 수 있는 든든한 바탕이에요."
            )[band]
            domain.domain == "자기 신뢰와 유능감 인식" && matches("SE-", DraftSignalMeaning.PERSONAL_RESOURCE) -> listOf(
                "낯선 일 앞에서 자신의 판단이나 배워 나갈 힘을 믿는 일은 아직 스스로 어렵게 느껴지는 편이에요.",
                "필요한 방법을 찾아 문제를 해결할 수 있다는 믿음에 대해서는 다소 낮게 평가하는 편이에요.",
                "자신의 판단을 존중하고 해결 방법을 찾아갈 수 있다는 믿음은 상황에 따라 달라지는 쪽에 가까워요.",
                "아직 답을 모르는 문제라도 필요한 것을 배우며 해결해 갈 수 있다는 자신감을 비교적 가깝게 느껴요.",
                "처음부터 정답을 알아야 한다는 뜻은 아니에요. 부족한 점이 있어도 배우고 판단해 나갈 수 있다는 믿음을 자신의 뚜렷한 자원으로 느껴요."
            )[band]
            domain.domain == "실수 후 자기 대우" && matches("SE-", DraftSignalMeaning.PERSONAL_RESOURCE) -> listOf(
                "일이 뜻대로 풀리지 않았을 때 자신을 존중하면서 다시 도전할 기회를 주는 일은 스스로 매우 어렵게 느껴지는 편이에요.",
                "실수를 돌아보면서도 자신을 지나치게 몰아붙이지 않는 일에는 아직 어려움을 느끼는 편이에요.",
                "실수한 행동을 돌아보되 자신의 가치까지 낮추지 않는 태도를 항상 같다고 느끼지는 않아요.",
                "실수 뒤에도 배울 점을 찾고 다시 시도할 기회를 주는 자기 대우가 비교적 익숙하게 느껴져요.",
                "잘못된 행동은 돌아보되, 나라는 사람을 통째로 비난하는 것과는 구별할 수 있다고 느껴요. 실수 다음의 한 걸음을 허락하는 태도가 자신에게 매우 가까워요."
            )[band]
            domain.domain == "비교와 외부 평가의 영향" && matches("SE-", DraftSignalMeaning.PERSONAL_RESOURCE) -> listOf(
                "다른 사람의 성과나 평가를 접하고도 자신의 가치를 별도로 지키는 일은 스스로 매우 어렵게 느끼는 편이에요.",
                "주변의 평가와 나만의 기준을 분리하는 일은 아직 편안하지 않은 쪽에 가까워요.",
                "다른 사람의 반응과 별개로 자신의 기준과 속도를 인정하는 태도는 맥락에 따라 다르게 느껴지는 쪽이에요.",
                "다른 사람의 성과를 보거나 조언을 듣더라도, 자신의 기준을 유지하는 데 비교적 자신감이 있어요.",
                "비판에서 고칠 점을 찾는 것과 자신의 가치를 낮게 보는 것은 다른 일이에요. 주변 평가 속에서도 나름의 기준을 지킬 수 있다고 강하게 느껴요."
            )[band]
            domain.domain == "관점 수용" && matches("EMP-", DraftSignalMeaning.PERSONAL_RESOURCE) -> listOf(
                "의견이 다른 사람의 입장에서 그 선택의 이유를 헤아리는 일은 스스로 매우 어렵게 느끼는 편이에요.",
                "내 판단과 상대가 처한 상황을 따로 생각해 보는 기술은 아직 다소 낯설게 느껴져요.",
                "서로 다른 사람의 입장에서 상황을 바라보는 일이 얼마나 편안한지는 맥락에 따라 다르다고 느껴요.",
                "동의하지 않는 의견이라도 그 사람의 상황과 이유를 헤아리는 일은 비교적 익숙하게 느껴져요.",
                "상대와 생각이 다를 때는, 동의하지 않더라도 그 선택에 이른 이유를 이해할 수 있다고 느끼는 편이에요. 상대와 나의 관점을 구별하는 일이 자신에게 익숙해요."
            )[band]
            domain.domain == "정서적 공감" && matches("EMP-", DraftSignalMeaning.PERSONAL_RESOURCE) -> listOf(
                "상대가 표현하는 기쁨이나 어려움에 정서적으로 반응하고 그 마음을 헤아리는 일은 스스로 매우 어렵게 느끼는 편이에요.",
                "다른 사람의 감정 변화를 살피고 마음을 함께 느끼는 일에는 다소 낮게 자신을 평가하는 편이에요.",
                "상대의 감정을 헤아리고 필요한 반응을 고르는 일에는 상황에 따른 차이가 있다고 느껴요.",
                "상대가 기쁘거나 힘들어하는 모습을 살피고 마음을 헤아리는 일은 비교적 익숙하게 느껴져요.",
                "기쁜 소식에는 함께 기뻐하고 힘든 이야기에는 마음을 헤아리는 정서적 반응이 자신의 모습과 매우 가깝게 느껴져요."
            )[band]
            domain.domain == "공감 행동과 경계" && matches("EMP-", DraftSignalMeaning.PERSONAL_RESOURCE) -> listOf(
                "상대가 원하는 도움을 확인하면서 자신의 시간과 에너지 한계도 지키는 일은 스스로 매우 어렵게 느껴지는 편이에요.",
                "도와주고 싶은 마음과 내가 감당할 수 있는 범위를 구별하는 일은 아직 익숙하지 않은 쪽이에요.",
                "도움이 필요한 순간에 상대의 선택과 자신의 한계를 함께 존중하는 일은 맥락에 따라 다르게 느껴져요.",
                "필요한 도움을 먼저 물어보고 감당할 수 있는 범위를 고려하는 일은 비교적 편안하게 느껴져요.",
                "마음을 이해한다고 모든 요구를 들어줄 필요는 없죠. 상대가 바라는 도움과 자신의 한계를 함께 존중하는 태도를 뚜렷한 자원으로 느껴요."
            )[band]
            domain.domain == "공감 후 정서 회복" && matches("EMP-", DraftSignalMeaning.PERSONAL_RESOURCE) -> listOf(
                "감정적으로 무거운 대화 뒤 내 마음을 알아차리고 회복할 여유를 마련하는 일은 스스로 매우 어렵게 느껴지는 편이에요.",
                "다른 사람의 어려움이 오래 마음에 남을 때 자신을 돌볼 방법을 찾는 일이 아직 다소 낯설어요.",
                "공감 뒤 자신의 감정을 알아차리고 회복 시간을 마련하는 일이 얼마나 익숙한지는 상황에 따라 다르게 느껴져요.",
                "무거운 대화가 끝난 뒤 내 마음에 남은 감정을 살피고 회복할 여유를 찾는 일이 비교적 익숙하게 느껴져요.",
                "다른 사람의 이야기를 들은 뒤 내 마음에도 관심을 돌릴 수 있다고 느껴요. 필요한 회복 시간과 자신의 진정 방법을 찾는 일이 뚜렷한 자원이에요."
            )[band]
            else -> null
        }
    }

    private fun professionalMetricLabel(domain: DraftDomainResult): String = when {
        domain.meaning == DraftSignalMeaning.PERSONAL_RESOURCE && domain.metric == EvidenceMetric.FREQUENCY -> "자원 활용 빈도"
        domain.meaning == DraftSignalMeaning.PERSONAL_RESOURCE && domain.metric == EvidenceMetric.AGREEMENT -> "자원 설명 동의"
        domain.meaning == DraftSignalMeaning.PATTERN_ENDORSEMENT && domain.metric == EvidenceMetric.FREQUENCY -> "패턴 빈도"
        domain.meaning == DraftSignalMeaning.PATTERN_ENDORSEMENT && domain.metric == EvidenceMetric.AGREEMENT -> "특성·패턴 동의"
        else -> metricLabel(domain.metric)
    }

    private fun professionalDomainEvidenceSummary(
        domain: DraftDomainResult,
        value: Double,
        usesOrdinalMedian: Boolean,
        statedMeasurementBoundaries: MutableSet<String>? = null
    ): String {
        val metric = professionalMetricLabel(domain)
        val countPhrase = "${domain.scoredCount}/${domain.total}개"
        val summaryVariant = domain.domain.hashCode() and 3
        val metricSummary = if (usesOrdinalMedian) {
            val category = value.toInt()
            when (summaryVariant) {
                0 -> "${metric}의 중앙 응답 범주는 ${category}입니다. 점수화된 항목은 ${countPhrase}입니다."
                1 -> "점수화된 $countPhrase 항목에서 중앙 응답 범주는 ${category}이며, 측정 기준은 ${metric}입니다."
                2 -> "$countPhrase 항목의 ${metric} 중앙 범주는 ${category}입니다."
                else -> "확인 가능한 $countPhrase 항목을 기준으로 할 때, ${metric}의 중앙 응답 범주는 ${category}입니다."
            }
        } else {
            val mean = String.format(Locale.US, "%.2f", value)
            when (summaryVariant) {
                0 -> "${metric}의 평균은 ${mean}입니다. 점수화된 항목은 ${countPhrase}입니다."
                1 -> "점수화된 $countPhrase 항목에서 평균은 ${mean}이며, 측정 기준은 ${metric}입니다."
                2 -> "$countPhrase 항목의 ${metric} 평균은 ${mean}입니다."
                else -> "확인 가능한 $countPhrase 항목을 기준으로 할 때, ${metric}의 평균은 ${mean}입니다."
            }
        }
        val boundary = when {
            domain.meaning == DraftSignalMeaning.PERSONAL_RESOURCE ->
                "자원 신호는 증상이나 기능 영향 지표와 별도로 해석합니다."
            domain.metric == EvidenceMetric.FREQUENCY && domain.meaning == DraftSignalMeaning.PATTERN_ENDORSEMENT ->
                "경험의 강도나 지속 기간과는 구분합니다."
            domain.metric == EvidenceMetric.FREQUENCY ->
                "강도나 지속 기간과는 다른 지표입니다."
            domain.metric == EvidenceMetric.OCCURRENCE_COUNT ->
                "본인의 경험 횟수이며, 주변 관찰 횟수와는 구분합니다."
            domain.metric == EvidenceMetric.OBSERVATION_COUNT ->
                "주변에서 관찰한 횟수이며, 본인의 경험 횟수와는 구분합니다."
            domain.metric == EvidenceMetric.AGREEMENT && domain.meaning == DraftSignalMeaning.PATTERN_ENDORSEMENT ->
                "동의 범주는 특성·패턴에 대한 자기평가 수준이며, 행동 빈도나 진단을 뜻하지 않습니다."
            domain.metric == EvidenceMetric.AGREEMENT ->
                "설명에 대한 자기보고 동의이며, 실제 행동 빈도나 진단을 뜻하지 않습니다."
            domain.metric == EvidenceMetric.IMPACT ->
                "경험이 나타난 빈도와는 별도로 해석합니다."
            domain.metric == EvidenceMetric.DURATION ->
                "발생 횟수와는 다른 지표입니다."
            domain.metric == EvidenceMetric.EXPERIENCE_INTENSITY ->
                "경험이 나타난 빈도와는 구분합니다."
            domain.metric == EvidenceMetric.QUANTITY ->
                "음주 빈도와는 별도로 해석합니다."
            domain.metric == EvidenceMetric.DIRECTIONAL_PREFERENCE ->
                "실제 행동 빈도와는 다른 정보입니다."
            domain.metric == EvidenceMetric.ENDORSED_BEHAVIOR ->
                "진단적 심각도를 나타내는 값은 아닙니다."
            else -> "이 지표는 해당 세부 주제의 근거 범위 안에서 해석합니다."
        }
        val includeBoundary = statedMeasurementBoundaries?.add(boundary) ?: true
        return if (includeBoundary) "측정 요약: $metricSummary $boundary" else "측정 요약: $metricSummary"
    }

    private fun unscoredResponseNote(
        domain: DraftDomainResult,
        professional: Boolean
    ): String? {
        val unscoredCount = domain.evidence.count {
            it.interpretedScore == null && !isUnquantifiedBipolarRecurrence(it)
        }
        if (unscoredCount <= 0) return null
        return if (professional) {
            "점수화되지 않은 ${unscoredCount}개 항목은 점수 산출에서 제외했습니다."
        } else {
            "점수화되지 않은 ${unscoredCount}개 항목은 점수에서 제외했어요."
        }
    }

    private fun ocdDailyTimeNarrative(
        domain: DraftDomainResult, mean: Double, professional: Boolean
    ): String? {
        if (domain.evidence.none { it.questionId == "OCD-13" }) return null
        val level = when {
            mean < 0.8 -> "매우 적은"
            mean < 1.6 -> "적은"
            mean < 2.4 -> "중간"
            mean < 3.2 -> "많은"
            else -> "매우 많은"
        }
        return if (professional) {
            "하루 중 반복 사고·행동이 차지하는 시간 부담은 $level 범위입니다. 이 값은 하루의 시간 사용량을 보여주며, 경험이 며칠간 이어진 기간이나 임상적 중증도를 뜻하지 않습니다. 근거가 제한적이므로 영역 전체의 반복 양상으로 일반화하지 않습니다."
        } else {
            "하루 중 반복 사고·행동이 차지하는 시간 부담은 $level 범위예요. 이는 하루의 시간 사용량을 보여주며, 이런 경험이 며칠 동안 이어졌는지나 진단적 심각도를 뜻하지는 않아요."
        }
    }

    private fun bipolarDurationNoEpisodeNarrative(
        domain: DraftDomainResult, professional: Boolean
    ): String? {
        if (domain.metric != EvidenceMetric.DURATION) return null
        val bipolarItems = domain.evidence.filter { it.questionId == "BIP-13" || it.questionId == "BIP-24" }
        val noEpisodeItems = bipolarItems.filter { item ->
            item.selectedTexts.any { it == "해당 시기가 없었다" }
        }
        if (noEpisodeItems.isEmpty()) return null

        val hasDuration = bipolarItems.any { (it.interpretedScore ?: 0.0) > 0.0 }
        val allDurationItemsConfirmNoEpisode =
            domain.total == 2 && bipolarItems.size == 2 && noEpisodeItems.size == 2
        val hasUnresolvedAnswer = bipolarItems.any {
            it.interpretedScore == null && it.selectedTexts.isNotEmpty()
        }
        val answeredCount = bipolarItems.size
        return when {
            hasDuration && professional ->
                "두 기간 지표가 서로 다른 상태를 가리키므로 단일 평균은 경험 여부와 지속 길이를 혼동시킬 수 있습니다. 각 시기의 존재 여부와 실제 지속 기간을 분리해 확인해야 합니다."
            hasDuration ->
                "두 기간 지표가 서로 다른 상태를 가리켜 하나의 평균으로 묶으면 경험 유무와 지속 길이를 혼동할 수 있어요. 각 시기의 존재 여부와 실제 이어진 기간을 나누어 살펴야 해요."
            allDurationItemsConfirmNoEpisode && professional ->
                "지속 기간의 낮은 값이 곧 짧은 기간을 뜻하지는 않습니다. 경험 구간이 확인되지 않은 경우에는 기간을 해석하지 않고, 발생 여부와 지속 길이를 구분해야 합니다."
            allDurationItemsConfirmNoEpisode ->
                "지속 기간 점수가 낮다고 해서 경험이 짧게 이어졌다는 뜻은 아니에요. 먼저 변화가 있었는지와 실제로 얼마나 이어졌는지를 구분해야 정확하게 읽을 수 있어요."
            hasUnresolvedAnswer && professional ->
                "현재 확보된 기간 정보만으로 전체 지속성을 결론 내릴 수 없습니다. 미확정 정보는 부재의 근거가 아니며, 시기별 자료를 추가 확인해야 합니다."
            hasUnresolvedAnswer ->
                "현재 확보된 기간 정보만으로 전체 흐름을 판단하기는 어려워요. 근거가 부족한 항목을 경험이 없었던 것으로 간주하지 말고, 시기별 정보를 따로 확인해야 해요."
            professional ->
                "기간을 해석할 수 있는 근거가 ${answeredCount}개 항목에 한정되어 전체 지속성을 판단하기 어렵습니다. 근거가 없는 항목을 변화가 없었다는 증거로 취급하지 않습니다."
            else ->
                "기간을 판단할 근거가 일부 항목에만 남아 전체 지속성을 판단하기 어려워요. 근거가 없는 항목을 변화가 없었던 것으로 간주하지 않아요."
        }
    }

    private fun limitedEvidenceNarrative(
        domain: DraftDomainResult,
        mean: Double,
        professional: Boolean,
        ordinal: Boolean = false
    ): String {
        // One or two responses are limited evidence. Ordinal routes use a median category, not a mean.
        val level = when {
            mean < 0.8 -> "매우 낮은"
            mean < 1.6 -> "낮은"
            mean < 2.4 -> "중간"
            mean < 3.2 -> "높은"
            else -> "매우 높은"
        }
        if (ordinal) {
            return if (professional) {
                val metric = professionalMetricLabel(domain)
                "점수화된 $metric 지표는 ${domain.scoredCount}/${domain.total}개이며, 중앙 응답 범주는 $level 범위입니다. 근거가 적어 영역 전체를 대표하지 않으며 범주 간 간격이 같다고 가정하지 않습니다."
            } else {
                "확인 가능한 응답의 중앙 범주는 $level 범위예요. 아직 근거가 적어 이 영역 전체를 대표한다고 볼 수 없고, 범주 간 간격이 같다는 뜻도 아니에요."
            }
        }
        val metric = metricLabel(domain.metric)
        val meaningNote = when (domain.meaning) {
            DraftSignalMeaning.SYMPTOM_EXPERIENCE -> if (professional) {
                "이 세부 장면의 경험만으로 영역 전체의 반복 양상을 판단하지 않습니다."
            } else {
                "이 장면의 경험만으로 영역 전체의 반복 양상이라고 볼 수는 없어요."
            }
            DraftSignalMeaning.PERSONAL_RESOURCE -> if (professional) {
                "이 자원 신호는 해당 세부 주제에 한정해 해석하며, 다른 상황에서도 일관되게 활용된다고 일반화하지 않습니다."
            } else {
                "이 장면에서 확인되는 자원 신호이며, 다른 상황에서도 늘 활용된다고 일반화할 수는 없어요."
            }
            DraftSignalMeaning.PATTERN_ENDORSEMENT -> if (domain.evidence.all { it.questionId.startsWith("BIP-") }) {
                if (professional) {
                    "이 세부 변화 신호만으로 다른 변화가 같은 시기에 나타났는지나 전체 변화 양상을 확정하지 않습니다."
                } else {
                    "이 변화의 단서만으로 다른 변화가 같은 시기에 함께 있었는지나 전체 변화 양상을 알 수는 없어요."
                }
            } else if (professional) {
                "이 장면에서 나타난 패턴을 안정된 선호나 영역 전체의 반복 특성으로 확대하지 않습니다."
            } else {
                "이 장면에서 나타난 패턴만으로 늘 같은 선호가 이어진다고 볼 수는 없어요."
            }
            else -> if (professional) {
                "근거가 제한적이므로 이 세부 주제의 범위를 넘어 일반화하지 않습니다."
            } else {
                "근거가 아직 적어 이 영역 전체의 특징으로 일반화하지 않는 편이 정확해요."
            }
        }
        return if (professional) {
            val professionalMetric = professionalMetricLabel(domain)
            "점수화된 $professionalMetric 지표는 ${domain.scoredCount}/${domain.total}개이며, 값은 $level 범위입니다. $meaningNote"
        } else {
            "이 장면의 ${metric} 값은 $level 범위예요. $meaningNote"
        }
    }

    private fun autismDevelopmentalHistoryNarrative(
        domain: DraftDomainResult,
        professional: Boolean
    ): String {
        val questionIds = domain.evidence.map { it.questionId }.toSet()
        val focus = when {
            "AUT-15" in questionIds && "AUT-16" in questionIds ->
                "발달 초기부터 이어짐과 여러 생활 장면에서의 반복"
            "AUT-15" in questionIds -> "발달 초기부터 이어짐"
            "AUT-16" in questionIds -> "여러 생활 장면에서의 반복"
            else -> "발달 맥락"
        }
        if (domain.meanScore == null) {
            return if (professional) {
                "${focus}에 관한 정보만으로는 점수화 가능한 동의 수준을 산출할 수 없습니다. 미확정 정보는 낮은 동의나 특성의 부재를 뜻하지 않습니다. 구체적인 발달 이력·주변 관찰·기능 영향을 별도로 확인해야 합니다."
            } else {
                "${focus}에 관한 정보만으로는 동의 수준을 판단할 수 있는 점수가 부족해요. 미확정 정보를 동의가 낮거나 그런 특성이 없다는 뜻으로 해석하지 않아요. 주변 관찰과 실제 생활 영향을 함께 살펴야 해요."
            }
        }
        val mean = domain.meanScore
        val level = when {
            mean < 0.8 -> "낮게"
            mean < 1.6 -> "비교적 낮게"
            mean < 2.4 -> "중간 수준으로"
            mean < 3.2 -> "비교적 높게"
            else -> "높게"
        }
        val evidenceScope = if (domain.scoredCount == 1) {
            "하나의 근거만으로"
        } else {
            "두 가지 근거만으로"
        }
        val limitation = when {
            "AUT-15" in questionIds && "AUT-16" in questionIds ->
                "발달 이력 전체나 모든 환경에서의 일관성을 확정할 수는"
            "AUT-15" in questionIds -> "발달 이력 전체를 확정할 수는"
            else -> "모든 생활 환경에서의 일관성을 확정할 수는"
        }
        val excludedNote = (domain.answered - domain.scoredCount).takeIf { it > 0 }?.let {
            if (professional) " 점수화되지 않은 ${it}개 항목은 평균에서 제외했습니다."
            else " 점수화되지 않은 ${it}개 항목은 평균에 넣지 않았어요."
        }.orEmpty()
        return if (professional) {
            "${focus}에 관한 동의 수준은 $level 나타났습니다.$excludedNote 이는 중립적 특성의 발달 맥락을 살펴보는 자기보고이며, 생활 기능의 어려움이나 진단을 뜻하지 않습니다. $evidenceScope $limitation 없으므로 구체적인 발달 이력·주변 관찰·기능 영향을 함께 검토해야 합니다."
        } else {
            "${focus}에 관한 동의는 $level 나타났어요.$excludedNote 이는 중립적 특성을 이해하는 발달 맥락의 단서이지, 생활 기능의 어려움이나 장애를 뜻하지는 않아요. $evidenceScope $limitation 없으므로 주변 관찰과 실제 생활 영향을 함께 살펴야 해요."
        }
    }
    private fun contextOnlyNarrative(domain: DraftDomainResult, professional: Boolean): String {
        if (domain.answered == 0) {
            return "이 맥락 정보는 점수에 합산하지 않으며, 상황을 이해하는 데만 활용합니다."
        }
        val activeEvidence = domain.evidence.filter { it.selectedTexts.isNotEmpty() }
        val questionIds = activeEvidence.map { it.questionId }.toSet()
        return when {
            "TR-00" in questionIds -> {
                val answer = activeEvidence.firstOrNull { it.questionId == "TR-00" }?.selectedTexts?.firstOrNull()
                when (answer) {
                    "아니오" -> if (professional) {
                        "사건 맥락은 증상 점수와 분리해 해석합니다. 이 정보만으로 외상 사건을 추정하지 않으며, 이후 반응은 별도의 근거로 검토해야 합니다."
                    } else {
                        "사건 맥락은 증상 점수와 분리해 이해합니다. 이후 반응만으로 특정 사건을 추정하지 않도록 구분합니다."
                    }
                    "판단하기 어렵다" -> if (professional) {
                        "사건 맥락은 미확정 상태로 남아 있습니다. 사건의 존재 또는 부재를 단정하지 않으며, 이후 반응과 분리해 해석합니다."
                    } else {
                        "사건 맥락 여부는 미확정으로 남겨 두었어요. 사건이 있었다거나 없었다고 추정하지 않고, 이후 반응과 나누어 살펴봐요."
                    }
                    else -> if (professional) {
                        "사건 맥락 항목은 증상 점수에 합산하지 않았습니다. 사건 특성과 이후 반응은 별도 근거로 확인해야 하며, 이 맥락 정보만으로 외상 사건 기준이나 진단을 확정하지 않습니다."
                    } else {
                        "경험의 사건 맥락은 증상 점수와 분리해 확인했어요. 어떤 경험과 연결되는지와 그 이후 나타난 반응을 함께 살펴야 하며, 이 정보만으로 외상 사건 기준이나 진단을 확정하지는 않아요."
                    }
                }
            }
            questionIds.any { it == "BIP-16" || it == "BIP-17" } -> {
                val bip16 = activeEvidence.firstOrNull { it.questionId == "BIP-16" }?.selectedTexts?.firstOrNull()
                val bip17 = activeEvidence.firstOrNull { it.questionId == "BIP-17" }?.selectedTexts?.firstOrNull()
                val notes = listOfNotNull(
                    when (bip16) {
                        "별도의 기분·에너지 저하 시기는 없었다" -> if (professional)
                            "별도의 기분·에너지 저하 시기에 관한 정보는 점수에 합산하지 않는 시간 맥락입니다. 이를 기분 변화의 부재나 진단적 근거로 확대하지 않습니다."
                        else
                            "별도의 기분·에너지 저하 시기에 관한 정보는 점수에 더하지 않는 시간 맥락이에요. 이를 기분 변화의 부재나 진단의 근거로 확대하지 않아요."
                        "그런 시기가 있었다" -> if (professional)
                            "별도의 기분·에너지 저하 시기는 점수에 합산하지 않는 시간 맥락입니다. 해당 시기의 지속 기간과 생활 영향은 별도 근거로 검토해야 합니다."
                        else
                            "별도의 기분·에너지 저하 시기는 점수에 더하지 않는 시간 맥락이에요. 해당 시기의 지속 기간과 생활 영향은 별도로 살펴봐요."
                        "잘 모르겠다" -> if (professional)
                            "별도 저하 시기 여부는 미확정 정보로 남겨 두었습니다. 이를 있었다거나 없었다고 추정하지 않습니다."
                        else
                            "별도 저하 시기 여부는 미확정으로 남겨 두었어요. 있었다거나 없었다고 추정하지 않아요."
                        else -> null
                    },
                    when (bip17) {
                        "여러 변화가 같은 시기에 함께 나타났다" -> if (professional)
                            "여러 변화가 한 시기에 함께 나타났다는 시간 관계는 점수에 합산하지 않는 맥락 정보입니다."
                        else
                            "여러 변화가 한 시기에 함께 나타났다는 시간 관계는 점수에 더하지 않는 맥락 정보예요."
                        "각 변화가 서로 다른 시기에 나타났다" -> if (professional)
                            "변화들이 서로 다른 시기로 나뉘었다는 시간 관계는 점수에 합산하지 않는 맥락 정보입니다."
                        else
                            "변화들이 서로 다른 시기로 나뉘었다는 시간 관계는 점수에 더하지 않는 맥락 정보예요."
                        "기억하기 어렵다" -> if (professional)
                            "변화 시기의 관계는 미확정 정보로 남겨 두었으며, 점수에 합산하지 않는 맥락 정보입니다. 같은 시기 또는 다른 시기였다고 추정하지 않습니다."
                        else
                            "변화 시기의 관계는 미확정으로 남겨 두었고, 점수에 더하지 않는 맥락 정보예요. 같은 시기나 다른 시기였다고 추정하지 않아요."
                        else -> null
                    }
                )
                notes.takeIf { it.isNotEmpty() }?.joinToString(" ") ?: if (professional) {
                    "기분·에너지 변화의 시간 관계는 점수에 합산하지 않은 맥락 정보입니다. 변화의 순서와 지속 기간은 별도 근거로 확인해야 합니다."
                } else {
                    "기분·에너지 변화의 시간 관계는 점수에 더하지 않은 맥락 정보예요. 변화의 순서와 이어진 시간은 별도로 살펴봐요."
                }
            }
            "PAN-16" in questionIds -> {
                val selected = activeEvidence.filter { it.questionId == "PAN-16" }.flatMap { it.selectedTexts }
                when {
                    "해당 없음" in selected -> if (professional) {
                        "특정 촉발 요인에 관한 정보는 비점수화 맥락 정보입니다. 이를 반응의 원인이 없었다는 확정이나 다른 요인의 증거로 확대하지 않습니다."
                    } else {
                        "특정 촉발 요인에 관한 정보는 점수에 더하지 않는 맥락 정보예요. 다른 원인이 있었다고 추정하지 않아요."
                    }
                    "판단하기 어려움" in selected -> if (professional) {
                        "촉발 요인은 미확정 정보로 남겨 두었습니다. 특정 상황이나 원인을 추정하지 않으며, 증상 빈도와도 별도로 해석해야 합니다."
                    } else {
                        "촉발 요인은 미확정으로 남겨 두었어요. 특정 상황이나 원인이 있었다고 추정하지 않아요."
                    }
                    else -> if (professional) {
                        "촉발 요인과 당시의 신체·생활 상태는 점수에 합산하지 않은 맥락 정보입니다. 이는 반응이 나타난 상황을 이해하는 데 활용하며, 증상 빈도와 구분해 해석해야 합니다."
                    } else {
                        "촉발 요인과 당시의 신체·생활 상태는 점수에 더하지 않은 맥락 정보예요. 반응이 나타난 상황을 이해하는 데 쓰이며, 증상이 얼마나 자주 나타났는지와는 구분해 살펴봐요."
                    }
                }
            }
            "PAN-17" in questionIds -> {
                val selectedTexts = activeEvidence
                    .filter { it.questionId == "PAN-17" }
                    .flatMap { it.selectedTexts }
                when {
                    selectedTexts.any { it == "갑작스러운 불안 경험이 없었다" } -> if (professional) {
                        "해당 기간에 갑작스러운 불안 반응이 없었던 경우는 비점수화 맥락 정보입니다. 반응이 없었다는 조건에서는 최고조까지 걸리는 시간을 산출하거나 해석하지 않으며, 반응 속도·강도 지표로 간주하지 않습니다."
                    } else {
                        "해당 기간에 갑작스러운 불안 반응이 없었던 경우는 빈도 점수와 분리해 다뤄요. 이런 경우 최고조까지 걸리는 시간은 해석하지 않으며, 반응 속도나 강도의 근거로 보지 않아요."
                    }
                    selectedTexts.any { it == "기억하기 어렵다" } -> if (professional) {
                        "최고조까지 걸리는 시간은 미확정 정보로 남겨 두었습니다. 이를 빠르거나 느린 반응으로 분류하거나 추정하지 않습니다."
                    } else {
                        "최고조까지 걸리는 시간은 미확정으로 남겨 두었어요. 이를 빠르거나 느린 반응으로 해석하지 않아요."
                    }
                    else -> if (professional) {
                        "반응이 가장 강해지기까지 걸린 시간은 빈도·생활 영향 점수와 분리한 시간 맥락입니다. 강도가 높아지는 속도와 발생 빈도는 서로 다른 정보로 해석해야 합니다."
                    } else {
                        "반응이 가장 강해지기까지 걸린 시간은 빈도 점수와 별도로 살펴봐요. 강도가 빠르게 높아지는 양상과 얼마나 자주 발생하는지는 서로 다른 정보예요."
                    }
                }
            }
            questionIds.any { it == "ALC-04" || it == "ALC-07" } -> {
                val alc04 = activeEvidence.firstOrNull { it.questionId == "ALC-04" }?.selectedTexts.orEmpty()
                val alc04Answered = activeEvidence.count { it.questionId == "ALC-04" }
                val alc07 = activeEvidence.firstOrNull { it.questionId == "ALC-07" }?.selectedTexts?.firstOrNull()
                when {
                    "ALC-04" in questionIds && "해당 없음" in alc04 -> if (professional) {
                        "특정 음주 상황에 관한 맥락 정보는 점수화하지 않습니다. 이 정보만으로 음주 여부나 빈도를 추정하지 않습니다."
                    } else {
                        "특정 음주 상황에 관한 맥락 정보는 점수에 더하지 않아요. 이 정보만으로 음주 여부나 빈도를 추정하지 않아요."
                    }
                    "ALC-04" in questionIds && "판단하기 어려움" in alc04 -> if (professional) {
                        "음주 상황은 미확정 정보로 남겨 두었습니다. 특정 동기나 상황을 추정하지 않으며, 음주량·빈도 점수와 구분합니다."
                    } else {
                        "음주 상황은 미확정으로 남겨 두었어요. 특정 동기나 상황을 추정하지 않으며, 음주량·빈도와 구분해요."
                    }
                    "ALC-07" in questionIds -> when (alc07) {
                        "줄이거나 쉬려고 시도한 적이 없다" -> if (professional) {
                            "줄이거나 쉬려는 실행 시도는 확인되지 않았습니다. 실행이 없었다는 사실만으로 조절 실패나 통제 곤란을 뜻하지 않으며, 이 항목은 비점수화 맥락 정보입니다."
                        } else {
                            "줄이거나 쉬려는 실행은 확인되지 않았어요. 실행이 없었다는 사실만으로 조절의 어려움이나 실패를 뜻하지는 않아요."
                        }
                        "생각만 해보았다" -> if (professional) {
                            "조절을 고려한 단계와 실제 실행은 구분됩니다. 실행 시도가 확인되지 않은 경우 이를 성공이나 실패로 판단하지 않습니다."
                        } else {
                            "조절을 생각해 본 단계로, 실제 실행 시도는 확인되지 않았어요. 이를 성공이나 실패로 판단하지 않아요."
                        }
                        "시도했지만 계획한 기간보다 일찍 중단했다" -> if (professional) {
                            "계획한 기간을 채우지 못한 조절 경험이 있습니다. 중단 이유나 원인은 단정할 근거가 없습니다."
                        } else {
                            "계획한 기간을 채우지 못한 조절 경험이 있었어요. 중단한 이유까지 단정하지 않아요."
                        }
                        "계획한 기간 동안 줄이거나 쉬는 것을 이어갔다" -> if (professional) {
                            "계획한 기간 동안 조절을 이어간 경험은 점수화된 음주량·빈도와 별도로 해석합니다."
                        } else {
                            "계획한 기간 동안 조절을 이어간 경험은 음주량·빈도 점수와 별도로 살펴봐요."
                        }
                        "판단하기 어렵다" -> if (professional) {
                            "조절 시도 여부와 지속 정도는 미확정 정보로 남겨 두었습니다. 성공 또는 실패로 추정하지 않습니다."
                        } else {
                            "조절 시도 여부와 이어진 정도는 미확정으로 남겨 두었어요. 성공이나 실패로 추정하지 않아요."
                        }
                        else -> if (professional) {
                            "음주 조절 시도는 점수화하지 않는 맥락 정보이며, 음주량·빈도와 별도로 확인해야 합니다."
                        } else {
                            "음주 조절 시도는 점수에 더하지 않는 맥락 정보이며, 음주량·빈도와 따로 살펴봐요."
                        }
                    }
                    else -> if (professional) {
                        "맥락 정보 ${alc04Answered}건은 점수나 종합지수에 더하지 않고, 음주 상황을 이해하는 보조 정보로 활용합니다. 음주량·빈도와는 별개입니다."
                    } else {
                        "맥락 정보 ${alc04Answered}건은 점수나 종합지수에 더하지 않고, 음주 상황을 이해하는 보조 정보로 활용해요. 음주량·빈도와는 별개예요."
                    }
                }
            }
            "BPD-25" in questionIds -> {
                val selected = activeEvidence.filter { it.questionId == "BPD-25" }.flatMap { it.selectedTexts }
                val resourceLabels = selected.mapNotNull { choice ->
                    when (choice) {
                        "잠시 혼자 조용히 시간을 갖기" -> "자기 조절을 위한 단독 시간"
                        "믿을 수 있는 사람과 대화하기" -> "신뢰하는 사람의 지지"
                        "감정을 글이나 메모로 정리하기" -> "기록을 통한 감정 정리"
                        "산책·호흡·가벼운 움직임으로 긴장 낮추기" -> "신체 긴장을 낮추는 활동"
                        "상황에서 잠시 거리를 둔 뒤 대화를 이어가기" -> "잠시 간격을 둔 뒤 소통을 재개하는 방식"
                        else -> null
                    }
                }
                when {
                    "현재 도움이 된다고 느끼는 방법은 없다" in selected -> if (professional) {
                        "현재 도움이 된다고 느끼는 회복 방법은 확인되지 않았습니다. 이는 회복 능력이 없거나 지원을 받을 수 없다는 뜻이 아니며, 이 항목은 점수·유형 판정에 합산하지 않는 맥락 정보입니다."
                    } else {
                        "현재 도움이 된다고 느끼는 회복 방법은 확인되지 않았어요. 그렇다고 회복 능력이 없거나 도움을 받을 수 없다는 뜻은 아니에요. 이 정보는 점수와 분리해 살펴봐요."
                    }
                    "판단하기 어렵다" in selected -> if (professional) {
                        "회복 방법에 관한 자기평가는 미확정 상태입니다. 방법이 없다고 추정하지 않으며, 이 항목은 점수·유형 판정에 합산하지 않는 맥락 정보입니다."
                    } else {
                        "회복 방법에 관한 자기평가는 아직 분명하지 않아요. 방법이 없다고 단정하지 않으며, 점수와 분리해 살펴봐요."
                    }
                    resourceLabels.isNotEmpty() -> {
                        val summary = resourceLabels.joinToString(" · ")
                        if (professional) {
                            "감정 회복 자원 맥락: $summary. 선택된 범주 ${resourceLabels.size}개는 비점수화 자기보고 정보이며, 점수·유형 판정에 합산하지 않습니다. 실제 효과·지속성·모든 상황에서의 유효성은 이 검사만으로 확인할 수 없습니다."
                        } else {
                            "감정이 크게 올라온 뒤 활용할 수 있다고 느끼는 회복 단서는 ${summary}예요. 이는 본인이 도움이 된다고 느끼는 방식에 대한 참고 정보이며, 실제 효과나 모든 상황에서의 유효성을 확인한 결과는 아니에요."
                        }
                    }
                    else -> if (professional) {
                        "회복에 도움이 되는 방법은 확인 가능한 응답이 부족합니다. 이 맥락 정보는 점수·유형 판정에 합산하지 않습니다."
                    } else {
                        "회복에 도움이 되는 방법은 확인 가능한 정보가 부족해요. 이 내용은 점수와 분리해 살펴봐요."
                    }
                }
            }
            else -> if (professional) {
                "이 영역의 맥락 정보 ${domain.answered}건은 점수나 종합지수에 합산하지 않습니다. 상황을 이해하기 위한 참고 정보로만 활용합니다."
            } else {
                "이 영역의 맥락 정보 ${domain.answered}건은 점수나 종합지수에 합산하지 않으며, 상황을 이해하는 데만 활용해요."
            }
        }
    }
    private fun analyzePatterns(evidence: List<DraftAnswerEvidence>): List<DraftPatternFinding> =
        evidence.filter { it.interpretedScore != null }
            .groupBy { Triple(it.questionTags.facetId, it.meaning, it.metric) }
            .map { (key, items) ->
                val scores = items.mapNotNull { it.interpretedScore }
                val range = (scores.maxOrNull() ?: 0.0) - (scores.minOrNull() ?: 0.0)
                val state = when {
                    scores.size < 3 -> DraftPatternState.INSUFFICIENT
                    range >= 2.0 -> DraftPatternState.VARIABLE
                    else -> DraftPatternState.CONSISTENT
                }
                // Match the narrative engine's opposing-response definition:
                // only clearly separated ends of the 0–4 scale count as opposing.
                val lowEvidence = items.filter { (it.interpretedScore ?: 4.0) <= 0.5 }
                val highEvidence = items.filter { (it.interpretedScore ?: -1.0) >= 3.5 }
                val opposingIds = if (lowEvidence.isNotEmpty() && highEvidence.isNotEmpty()) {
                    (lowEvidence + highEvidence).map { it.questionId }.distinct()
                } else emptyList()
                DraftPatternFinding(
                    facetId = key.first,
                    facetLabel = items.first().questionTags.facetLabel,
                    meaning = key.second,
                    metric = key.third,
                    state = state,
                    evidenceCount = scores.size,
                    scoreRange = range.takeIf { scores.size >= 2 },
                    questionIds = items.map { it.questionId },
                    opposingQuestionIds = opposingIds
                )
            }
            .sortedWith(compareBy<DraftPatternFinding>({ it.facetLabel }, { it.meaning.name }, { it.metric.name }))

    private fun analyzeCrossDomain(domains: List<DraftDomainResult>): List<DraftCrossDomainFinding> {
        // DraftDomainResult currently has no reviewed comparisonGroup metadata.
        // Do not infer comparability from meaning/metric: distinct facets can share both.
        return emptyList()
    }

    private fun friendlyScoreDescription(
        score: Double, meaning: DraftSignalMeaning, metric: EvidenceMetric
    ): String {
        val band = when {
            score < 0.8 -> 0
            score < 1.6 -> 1
            score < 2.4 -> 2
            score < 3.2 -> 3
            else -> 4
        }
        return when (meaning) {
            DraftSignalMeaning.SYMPTOM_EXPERIENCE -> when (metric) {
                EvidenceMetric.FREQUENCY -> listOf(
                    "이런 경험은 거의 나타나지 않았어요.", "이런 경험은 드물게 나타났어요.",
                    "이런 경험은 때때로 나타났어요.", "이런 경험은 자주 나타났어요.",
                    "이런 경험은 매우 자주 나타났어요."
                )[band]
                EvidenceMetric.IMPACT -> listOf(
                    "일상에 미치는 영향은 거의 없었어요.", "일상에 미치는 영향은 크지 않았어요.",
                    "일상에 미치는 영향은 상황에 따라 달랐어요.", "일상에 미치는 영향이 꽤 크게 나타났어요.",
                    "일상에 미치는 영향이 크게 나타났어요."
                )[band]
                EvidenceMetric.DURATION -> listOf(
                    "경험은 짧게 이어졌어요.", "경험이 오래 이어지는 경우는 드물었어요.",
                    "경험이 며칠 이어지는 모습이 나타났어요.", "경험이 비교적 오래 이어졌어요.",
                    "경험이 오래 이어졌어요."
                )[band]
                EvidenceMetric.QUANTITY -> listOf(
                    "술을 마신 날의 음주량은 적은 편이었어요.",
                    "술을 마신 날의 음주량은 비교적 적었어요.",
                    "술을 마신 날의 음주량은 중간 범위였어요.",
                    "술을 마신 날의 음주량은 비교적 많았어요.",
                    "술을 마신 날의 음주량은 많은 편이었어요."
                )[band]
                else -> listOf(
                    "이 내용에 대한 동의는 매우 낮았어요.", "이 내용에 대한 동의는 낮았어요.",
                    "이 내용에는 중간 정도로 동의했어요.", "이 내용에 비교적 높은 동의를 보였어요.",
                    "이 내용에 높은 동의를 보였어요."
                )[band]
            }
            DraftSignalMeaning.PERSONAL_RESOURCE -> listOf(
                "이 자원은 거의 활용되지 않았어요.", "이 자원은 드물게 활용됐어요.",
                "이 자원은 상황에 따라 활용됐어요.", "이 자원을 자주 활용했어요.",
                "이 자원을 꾸준히 활용하는 모습이 나타났어요."
            )[band]
            DraftSignalMeaning.PATTERN_ENDORSEMENT -> when (metric) {
                EvidenceMetric.FREQUENCY -> listOf(
                    "이런 양상은 거의 나타나지 않았어요.", "이런 양상은 드물게 나타났어요.",
                    "이런 양상은 간헐적으로 나타났어요.", "이런 양상은 반복해서 나타났어요.",
                    "이런 양상은 자주 나타났어요."
                )[band]
                EvidenceMetric.DURATION -> listOf(
                    "이런 경험은 거의 이어지지 않았어요.", "이런 경험은 짧게 이어졌어요.",
                    "이런 경험은 며칠 이어졌어요.", "이런 경험은 여러 날 이어졌어요.",
                    "이런 경험은 일주일 이상 이어졌어요."
                )[band]
                EvidenceMetric.IMPACT -> listOf(
                    "생활에 미치는 영향은 거의 없었어요.", "생활에 미치는 영향은 크지 않았어요.",
                    "생활에 일부 영향이 나타났어요.", "생활에 미치는 영향이 꽤 크게 나타났어요.",
                    "생활에 미치는 영향이 크게 나타났어요."
                )[band]
                EvidenceMetric.QUANTITY -> listOf(
                    "술을 마신 날의 음주량은 적은 편이었어요.", "술을 마신 날의 음주량은 비교적 적었어요.",
                    "술을 마신 날의 음주량은 중간 범위였어요.", "술을 마신 날의 음주량은 비교적 많았어요.",
                    "술을 마신 날의 음주량은 많은 편이었어요."
                )[band]
                else -> listOf(
                    "이 패턴에 대한 동의는 낮았어요.", "이 패턴에 대한 동의는 다소 낮았어요.",
                    "이 패턴은 상황에 따라 달랐어요.", "이 패턴에 비교적 높은 동의를 보였어요.",
                    "이 패턴에 높은 동의를 보였어요."
                )[band]
            }
            else -> "이 맥락 정보는 점수에 합산하지 않았어요."
        }
    }

    private fun meaningNote(meaning: DraftSignalMeaning, metric: EvidenceMetric): String = when (meaning) {
        DraftSignalMeaning.SYMPTOM_EXPERIENCE -> when (metric) {
            EvidenceMetric.QUANTITY ->
                "높은 값은 술을 마신 날의 음주량이 더 많았다고 보고했다는 뜻이며, 질환의 중증도나 진단을 뜻하지 않습니다. "
            EvidenceMetric.AGREEMENT ->
                "높은 값은 해당 경험을 설명하는 문장에 더 동의했다는 뜻이며, 질환의 중증도나 진단을 뜻하지 않습니다. "
            else ->
                "높은 값은 해당 경험을 더 자주 또는 더 크게 보고했다는 뜻이며, 질환의 중증도나 진단을 뜻하지 않습니다. "
        }
        DraftSignalMeaning.PERSONAL_RESOURCE -> when (metric) {
            EvidenceMetric.QUANTITY ->
                "높은 값은 보고한 자원 활용량이 더 많았다는 뜻이며, 개인의 우열을 의미하지 않습니다. "
            EvidenceMetric.AGREEMENT ->
                "높은 값은 해당 자원이나 기술을 활용한다는 진술에 더 동의했다는 뜻이며, 개인의 우열을 의미하지 않습니다. "
            else ->
                "높은 값은 해당 자원이나 기술을 더 자주 활용한다고 보고했다는 뜻이며, 개인의 우열을 의미하지 않습니다. "
        }
        DraftSignalMeaning.PATTERN_ENDORSEMENT -> when (metric) {
            EvidenceMetric.QUANTITY ->
                "높은 값은 술을 마신 날의 음주량이 더 많았다고 보고했다는 뜻이며, 진단을 의미하지 않습니다. "
            EvidenceMetric.AGREEMENT ->
                "높은 값은 해당 경험이나 패턴에 더 동의했다는 뜻이며, 문제나 장애의 정도를 의미하지 않습니다. "
            else ->
                "높은 값은 해당 변화의 빈도·지속 기간·생활 영향이 더 컸다고 보고했다는 뜻이며, 진단을 의미하지 않습니다. "
        }
        else -> "이 맥락 정보는 점수나 유형 판정에 사용하지 않습니다. "
    }

    private fun metricLabel(metric: EvidenceMetric): String = when (metric) {
        EvidenceMetric.FREQUENCY -> "경험 빈도"
        EvidenceMetric.OCCURRENCE_COUNT -> "발생 횟수"
        EvidenceMetric.OBSERVATION_COUNT -> "주변 관찰 횟수"
        EvidenceMetric.AGREEMENT -> "동의 정도"
        EvidenceMetric.IMPACT -> "불편·생활 영향"
        EvidenceMetric.DURATION -> "지속 기간"
        EvidenceMetric.EXPERIENCE_INTENSITY -> "경험 강도"
        EvidenceMetric.QUANTITY -> "음주량"
        EvidenceMetric.DIRECTIONAL_PREFERENCE -> "선호 방향"
        EvidenceMetric.ENDORSED_BEHAVIOR -> "행동 경험 정도"
    }

    private fun contextLabel(tag: String): String? = when (tag) {
        "interpersonal" -> "대인관계"
        "daily_function" -> "일상 기능"
        "body_or_sensory" -> "신체·감각"
        "developmental_history" -> "발달 시기"
        "situational_context" -> "상황 맥락"
        "general_experience" -> "일반 경험"
        else -> null
    }
}
