// App page: 검사 허브·21개 검사 결과·내 리포트
package com.lovematchai

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

internal data class PublicReportQuestionSpec(
    val question: String,
    val applicationFocus: String,
    val expertNote: String
)

internal enum class ProfessionalMeasureKind { SCALE, ORDINAL, SPECTRUM }

internal data class ProfessionalReportMeasure(
    val title: String,
    val value: String,
    val detail: String,
    val fraction: Float? = null,
    val kind: ProfessionalMeasureKind = ProfessionalMeasureKind.SCALE,
    val leftLabel: String? = null,
    val rightLabel: String? = null,
    val ordinal: Int? = null,
    val preferenceAxis: ReportPreferenceAxis? = null,
    val evidenceIds: List<String> = emptyList(),
    val comparisonKey: String? = null,
    val numericValue: Double? = null
)

/** Returns independent vector groups only when at least three measures share an exact scale key. */
internal fun professionalQuestionVectorGroups(
    measures: List<ProfessionalReportMeasure>
): List<List<ProfessionalReportMeasure>> =
    measures.filter {
        it.kind == ProfessionalMeasureKind.SCALE &&
            it.comparisonKey != null && it.numericValue?.isFinite() == true && it.numericValue in 0.0..4.0
    }.groupBy { it.comparisonKey }.values
        .filter { it.size >= 3 }
        .sortedBy { it.first().comparisonKey.orEmpty() }


internal data class ProfessionalReportInsight(
    val questionNumber: Int,
    val question: String,
    val personalAnswer: String,
    val comparison: String,
    val expertNote: String,
    val measures: List<ProfessionalReportMeasure>,
    val evidenceIds: List<String>,
    val evidenceNote: String
)

/** The 63 public expectations are report questions, not new questionnaire items. */
internal object ProfessionalReportQuestionCatalog {
    private fun q(question: String, focus: String, expert: String) =
        PublicReportQuestionSpec(question, focus, expert)

    val byRoute: Map<Int, List<PublicReportQuestionSpec>> = mapOf(
        114 to listOf(
            q("내 성향에서 가장 선명하게 드러나는 축은 무엇이고, 네 축이 함께 만들어 내는 나만의 조합은 무엇인가?",
                "네 축을 한 글자 유형으로만 축약하지 말고 각 선호가 함께 작동하는 장면을 살펴보세요.",
                "네 축은 서로 다른 선호 차원을 나타냅니다. 한 축의 방향이 다른 축의 강도나 능력을 뜻하지 않으며, 유형은 고정된 정체성보다 현재 응답의 요약으로 읽는 편이 적절합니다."),
            q("상황에 따라 달라지는 선택과 일관되게 나타나는 선호는 어떻게 구분되는가?",
                "축 안에서 한쪽 방향이 얼마나 분명한지와 실제 상황에 따라 선택이 달라지는지를 구분해 보세요.",
                "축별 평균 방향만으로 문항 간 일관성이나 상황별 변화를 확정할 수 없습니다. 항목별 분포가 보존되지 않았다면 안정성·변동성에 관한 결론은 보류해야 합니다."),
            q("이 선호 조합은 대화, 의사결정, 협업, 계획 방식에서 어떤 장점과 조정 지점을 만들 수 있는가?",
                "선호를 강점으로 활용할 환경과 다른 방식의 사람과 협력할 때 조정할 지점을 찾아보세요.",
                "선호는 행동의 가능성을 설명할 뿐 실제 역량이나 관계 성과를 예측하지 않습니다. 환경과 과제 요구에 따라 같은 선호가 장점 또는 조정 과제가 될 수 있습니다.")
        ),
        115 to listOf(
            q("주의력 자체보다, 집중이 잘 이어지는 조건과 끊기는 조건은 어떻게 다른가?",
                "주의 유지와 흥미·긴급성·환경 단서를 구분해 집중 조건을 조정해 보세요.",
                "주의 유지의 어려움은 동기 부족이나 게으름과 동일하지 않습니다. 자기보고는 특정 시기의 경험을 요약하며 진단이나 원인 판별을 대신하지 않습니다."),
            q("일을 시작하고 기억하고 마무리하는 과정에서 가장 큰 병목은 어디에 나타나는가?",
                "시작·작업기억·정리·전환·마무리 영역을 분리해 실제 부담이 큰 단계를 확인하세요.",
                "실행 기능은 여러 하위 과정으로 나뉩니다. 서로 다른 과정을 하나의 총점으로 합치기보다 각 단계의 응답 근거와 생활 영향을 따로 읽어야 합니다."),
            q("일상에서 의지로 버티기보다 어떤 외부 구조·도구·작업 환경이 도움이 될 수 있는가?",
                "확인된 실행 부담에 맞춰 시각적 단서, 작은 시작 단위, 외부 알림 등 환경 조정을 검토하세요.",
                "전략은 개인의 실제 생활 조건에 맞게 시험하고 조정해야 합니다. 특정 도구가 효과를 보장한다고 단정할 수 없으며 지속적인 어려움은 전문 평가와 상의할 수 있습니다.")
        ),
        116 to listOf(
            q("대인관계에서 자기 목표·보상 추구·타인 배려·행동 조절 중 어떤 경향이 상대적으로 두드러지는가?",
                "네 영역을 하나의 위험 점수로 합치지 말고 각각의 응답 강도를 따로 살펴보세요.",
                "자기중심성, 보상 지향, 냉담성, 충동성은 서로 다른 구성개념입니다. 자체 척도 비율은 문항 범위 안의 위치일 뿐 진단·위험도·일반 인구 백분위가 아닙니다."),
            q("자기 이익을 추구하는 방식과 타인의 감정을 고려하는 방식은 어떤 조합으로 나타나는가?",
                "목표 추구와 정서적 고려를 별개의 영역으로 보고 각 결과가 함께 나타나는 방식을 확인하세요.",
                "한 영역의 높은 응답만으로 공감 능력 전체나 타인을 대하는 실제 행동을 단정할 수 없습니다. 반대 방향의 응답과 구체적인 맥락을 함께 고려해야 합니다."),
            q("갈등·유혹·즉각적 보상 상황에서 선택을 점검하려면 어떤 기준이 유용한가?",
                "즉각적 보상과 장기 목표, 상대에게 미치는 영향, 행동 전 멈춤 기준을 함께 점검하세요.",
                "이 검사는 자기보고 경향을 탐색하는 도구입니다. 범죄성·위험성·타인 위해 가능성이나 미래 행동을 예측하지 않으며 임상적 평가를 대신하지 않습니다.")
        ),
        118 to listOf(
            q("기분 저하와 흥미 감소, 몸의 리듬, 생각, 관계 기능 중 지금 가장 무겁게 나타나는 영역은 무엇인가?",
                "최근 2주 경험을 영역별로 나누어 현재 생활에서 부담이 큰 부분부터 살펴보세요.",
                "기분·흥미, 신체 리듬, 생각, 기능은 서로 관련될 수 있지만 한 영역만으로 원인이나 우울장애를 확정할 수 없습니다. 안전 확인은 일반 점수와 별도로 우선 다뤄야 합니다."),
            q("마음의 변화와 수면·식사·에너지·집중·일상 기능은 어떤 동반 양상을 보이는가?",
                "정서 경험과 생활 리듬·기능의 동반 여부를 살피되 원인과 결과를 구분하세요.",
                "동시에 보고된 경험은 동반 양상이지 인과관계의 증거가 아닙니다. 기간, 강도, 기능 손상과 다른 건강 요인은 별도 평가가 필요합니다."),
            q("현재 부담을 줄이기 위해 일상에서 가장 먼저 살펴볼 회복 지점은 무엇인가?",
                "생활 기능과 회복을 방해하는 조건을 구체적으로 정리하고 작은 조정부터 선택하세요.",
                "일상적 자기관리 제안은 전문 치료를 대체하지 않습니다. 안전 우려가 있거나 일상 유지가 어렵다면 신속하게 전문적인 도움을 받아야 합니다.")
        ),
        119 to listOf(
            q("걱정이 커질 때 내 패턴은 생각의 반복, 몸의 경계, 초조, 회피 중 어디에서 가장 두드러지는가?",
                "걱정의 내용뿐 아니라 몸의 긴장과 회피·일상 영향도 별도로 확인하세요.",
                "불안은 생각·신체 반응·행동으로 다양하게 나타납니다. 한 가지 반응을 불안의 원인이나 진단으로 단정하지 말고 최근 2주 자기보고 범위에서 해석해야 합니다."),
            q("불확실한 상황을 만났을 때 걱정과 긴장, 확인·미루기·회피는 어떤 조합으로 나타나는가?",
                "동일한 빈도 척도 안에서 영역별 차이를 살펴보고 순차적 원인으로 연결하지 마세요.",
                "걱정, 긴장, 확인, 미루기는 함께 나타날 수 있지만 순서나 인과가 정해져 있지는 않습니다. 각 행동이 실제로 어떤 상황에서 나타나는지 확인하는 것이 중요합니다."),
            q("걱정을 줄이려는 행동이 오히려 시간·집중·관계에 부담을 주는 지점은 어디인가?",
                "확인이나 회피가 도움이 되는 순간과 생활을 좁히는 순간을 구분해 보세요.",
                "확인 행동이 모두 병리적인 것은 아닙니다. 반복성, 통제 가능성, 소요 시간, 기능 영향이 함께 확인될 때 부담의 의미를 더 정확히 판단할 수 있습니다.")
        ),
        120 to listOf(
            q("오염·책임감/확인·침투 사고·대칭/정돈 중 어떤 주제가 가장 큰 생활 부담으로 연결되는가?",
                "네 주제의 동일 영향 척도와 하루 시간 지표를 분리해 살펴보세요.",
                "반복 사고·행동의 주제와 생활 부담은 구분해서 봐야 합니다. 꼼꼼함이나 정돈 선호만으로 강박장애를 뜻하지 않으며 임상적 감별은 별도 평가 영역입니다."),
            q("겉으로 비슷한 반복 행동이라도 그 배경 주제와 부담은 어떻게 다른가?",
                "행동의 겉모습보다 주제별 불편과 실제 생활 영향을 따로 비교하세요.",
                "비슷한 행동이 서로 다른 생각·불편과 연결될 수 있습니다. 주제별 응답은 설명의 단서이지 특정 원인이나 진단을 확정하는 증거는 아닙니다."),
            q("반복 생각이나 행동이 하루 시간과 실제 활동에 미치는 영향은 어느 정도이며, 무엇을 우선 조정할 수 있는가?",
                "하루 시간 범주와 주제별 영향 점수를 별도 축으로 읽고 생활 차질을 확인하세요.",
                "시간 범주와 주제별 영향은 서로 다른 측정값입니다. 두 값을 합산하거나 상관·인과로 해석하지 말고, 일상 기능 저하가 크면 전문 평가를 고려해야 합니다.")
        ),
        121 to listOf(
            q("나는 평가받는 상황, 대화, 발표, 신체 반응 중 어떤 사회적 장면에서 가장 큰 부담을 느끼는가?",
                "평가·대화·발표·신체 반응을 구분해 부담이 큰 장면을 확인하세요.",
                "사회적 긴장과 내향성은 같은 개념이 아닙니다. 혼자 있는 시간을 선호하는지 또는 그 시간으로 회복하는지는 이 측정만으로 판정할 수 없습니다."),
            q("긴장이 실제 참여·표현·회피에 연결되는 방식은 상황마다 어떻게 달라지는가?",
                "같은 영향 척도 안에서 장면별 부담을 비교하되 신체 반응과 회피를 합치지 마세요.",
                "불편감과 회피는 구분되는 경험입니다. 응답만으로 특정 상황이 회피를 일으킨다고 단정하지 않고, 실제 참여와 기능 영향의 범위를 함께 살펴야 합니다."),
            q("관계를 유지하면서 부담을 줄이려면 어떤 상황부터 작은 참여 경험을 회복하는 것이 적절한가?",
                "현재 부담이 확인된 장면 중 스스로 선택할 수 있는 작은 참여부터 검토하세요.",
                "작은 참여 경험은 선택 가능한 자기조정 아이디어이지 치료 처방이 아닙니다. 속도와 범위는 본인의 안전감과 상황에 맞춰야 합니다.")
        ),
        122 to listOf(
            q("관계에서 가까워지고 싶어 하는 마음과 거리를 두고 싶은 마음은 각각 어느 정도로 나타나는가?",
                "관계 불안과 친밀감 회피를 두 개의 독립 축으로 따로 살펴보세요.",
                "애착 불안과 회피는 서로 다른 차원이며 하나의 합성 점수나 단일 유형으로 환원하지 않는 편이 정확합니다."),
            q("관계 불안과 친밀감 회피가 함께 높거나 서로 다를 때, 관계에서 어떤 긴장과 균형이 생기는가?",
                "두 축의 조합을 나란히 읽되 실제 관계 사건이나 상대의 반응을 추정하지 마세요.",
                "두 축의 조합은 관계에서 느끼는 경향을 탐색하는 틀입니다. 특정 관계의 성공·실패나 상대방의 애착 유형을 예측하지 않습니다."),
            q("연락·갈등·친밀감이 높아지는 순간에 나에게 필요한 소통 방식과 경계는 무엇인가?",
                "선택한 관계 맥락이 있을 때만 해당 상황을 연결하고, 필요한 거리와 소통을 구체화하세요.",
                "관계 맥락은 선택된 범위에서만 해석해야 합니다. 안정적인 관계 방식은 고정된 유형이 아니라 경험과 소통에 따라 조정될 수 있습니다.")
        ),
        123 to listOf(
            q("나를 존중하는 힘은 자기 수용, 자기 신뢰, 실수 후 자기 대우, 외부 평가 대응 중 어디에서 가장 잘 드러나는가?",
                "네 자원 영역을 분리해 자신을 지지하는 방식이 어디에서 확인되는지 살펴보세요.",
                "자존감은 한 가지 감정이나 단일 점수로 설명되지 않습니다. 자기 수용·신뢰·실수 후 자기 대우·외부 평가 대응은 서로 다른 자원입니다."),
            q("자신을 긍정적으로 보는 영역과 외부 비교·실수에 흔들리는 영역 사이에는 어떤 차이가 있는가?",
                "동일한 동의 범주 안에서 영역별 차이와 반대 신호를 함께 살펴보세요.",
                "한 영역의 긍정 응답이 모든 상황에서 안정된 자기평가를 뜻하지는 않습니다. 세부 근거가 적거나 상충하면 특별한 발견을 억제해야 합니다."),
            q("실패하거나 평가받는 순간에도 자기 신뢰를 지키기 위해 활용할 수 있는 개인의 자원은 무엇인가?",
                "반복적으로 확인된 자기 수용과 회복 자원을 실제 상황에서 사용할 수 있는 형태로 바꿔 보세요.",
                "자원은 결과를 보장하는 성격 특성이 아니라 활용 가능한 출발점입니다. 효과는 실제 상황에서 관찰하고 조정해야 합니다.")
        ),
        124 to listOf(
            q("현재 부담은 요구의 누적, 통제감 부족, 회복 자원, 일상 기능 중 어디에서 가장 뚜렷한가?",
                "요구와 통제감, 회복 자원, 기능 영향을 서로 다른 영역으로 살펴보세요.",
                "스트레스 반응은 요구 자체뿐 아니라 통제 가능성, 자원, 환경에 따라 달라집니다. 자기보고만으로 신체 증상의 의학적 원인을 설명할 수는 없습니다."),
            q("부담이 큰데도 버티게 하는 자원은 무엇이며, 부담 신호와 어떤 대비를 이루는가?",
                "부담 지표와 회복 자원을 별도 축으로 비교하고 서로 상쇄되는 점수로 합산하지 마세요.",
                "회복 자원이 높다고 부담이 사라지는 것은 아니며, 두 신호의 공존은 인과관계를 뜻하지 않습니다. 실제로 사용할 수 있는 자원인지 맥락을 확인해야 합니다."),
            q("내가 바꿀 수 있는 조건과 당장 조정하기 어려운 조건을 나누면 무엇부터 손댈 수 있는가?",
                "통제감과 예측 가능성, 현재 사용할 수 있는 대처 자원을 기준으로 작은 조정 지점을 찾아보세요.",
                "통제감 응답이 외부 환경의 객관적 통제 가능성을 입증하지는 않습니다. 개인이 조정할 수 있는 부분과 구조적 지원이 필요한 부분을 구분해야 합니다.")
        ),
        125 to listOf(
            q("소진은 에너지, 일에 대한 거리감, 집중, 감정 조절 중 어디에서 가장 크게 나타나는가?",
                "네 영역을 같은 빈도 척도 안에서 분리해 현재 소진 경험의 모양을 확인하세요.",
                "소진 경험은 에너지·거리감·집중·감정 조절 등으로 다르게 나타날 수 있습니다. 피로만으로 번아웃이나 다른 건강 상태를 확정할 수 없습니다."),
            q("회복 지연과 참여 저하, 집중 어려움은 어떤 조합으로 나타나며 서로 같은 강도로 움직이는가?",
                "같은 빈도 척도 안의 차이를 확인하되 동시 발생을 원인 관계로 해석하지 마세요.",
                "휴식 후 회복감과 참여·집중은 구분되는 측정 영역입니다. 자료는 현재 보고된 조합을 보여줄 뿐 회복이 늦어지는 원인을 특정하지 않습니다."),
            q("현재 역할을 지속하면서 부담을 줄이기 위해 회복·업무 경계·과제 구조 중 무엇을 먼저 조정할 수 있는가?",
                "선택된 역할 맥락과 실제 기능 부담을 연결해 조정 가능한 경계부터 검토하세요.",
                "역할 맥락을 선택하지 않았다면 직장이나 직무를 가정해서는 안 됩니다. 업무 조정은 개인 노력만이 아니라 환경과 조직의 조건도 함께 고려해야 합니다.")
        ),
        126 to listOf(
            q("수면 문제는 잠들기·유지, 리듬·환경, 회복감, 낮 시간 기능 중 어디에서 두드러지는가?",
                "수면 과정과 환경, 주관적 회복감, 낮 기능을 각각 살펴보세요.",
                "수면의 질은 수면 시간 하나로 대체할 수 없습니다. 잠들기·유지·리듬·회복감·낮 기능은 서로 다른 측면이며 의학적 원인은 이 검사로 판별되지 않습니다."),
            q("잠들기·수면 유지의 어려움과 실제 회복감·낮 기능은 어떤 차이를 보이는가?",
                "수면 시간 정보와 주관적 회복감·낮 기능을 다른 지표로 나란히 읽으세요.",
                "수면 시간과 회복감의 차이는 중요한 관찰 지점이지만, 자기보고만으로 수면 단계나 수면 장애를 진단할 수 없습니다."),
            q("수면을 방해하는 조건과 회복을 돕는 조건 중 일상에서 먼저 조정할 수 있는 것은 무엇인가?",
                "응답에서 확인된 리듬·환경 요인과 회복감에 맞춰 작은 생활 조건을 점검하세요.",
                "수면 위생 조정은 일반적인 자기관리 정보입니다. 지속적이거나 심한 수면 문제, 호흡·통증 등 동반 증상이 있으면 의료 전문가의 평가가 필요할 수 있습니다.")
        ),
        127 to listOf(
            q("음주는 얼마나 자주·얼마나 많이, 어떤 상황과 동기에서 나타나는가?",
                "빈도·수량·동기·조절·다음 날 영향을 서로 다른 지표로 구분하세요.",
                "음주 빈도와 1회 음주량은 다른 측정값입니다. 둘을 합산해 위험 등급을 만들지 말고 자기보고 범위와 안전 문항을 따로 해석해야 합니다."),
            q("음주 빈도·동기·조절 경험 중 어떤 영역이 상대적으로 두드러지며, 생활 차질 발생 횟수는 별도로 어떠한가?",
                "동일 빈도 척도끼리만 비교하고 생활 차질 횟수는 별도 지표로 유지하세요.",
                "빈도와 발생 횟수, 수량은 단위가 다르므로 하나의 평균이나 백분율로 합치면 안 됩니다. 임상적 의존 여부는 별도 평가가 필요합니다."),
            q("음주 다음 날의 회복과 약속·업무·관계 영향에서 가장 먼저 살펴볼 변화는 무엇인가?",
                "다음 날 영향과 실제 생활 결과, 별도 안전 신호를 우선 확인하세요.",
                "음주로 인한 기능 영향과 안전 신호는 성향 점수보다 우선할 수 있습니다. 이 결과는 음주장애 진단이나 안전한 음주량을 제시하지 않습니다.")
        ),
        128 to listOf(
            q("식사 리듬과 몸의 신호, 감정, 외부 단서, 제한·조절 경험 중 어떤 패턴이 두드러지는가?",
                "식사 리듬·신체 신호·감정·환경 단서를 구분해 살펴보세요.",
                "섭식 경험은 신체 신호, 감정, 환경, 제한 행동 등 여러 측면으로 구성됩니다. 체중이나 외모, 섭식장애 진단을 이 결과에서 추정하지 않습니다."),
            q("감정이나 주변 환경이 식사 선택과 연결되는 양상은 어떤 차이를 보이는가?",
                "동일한 빈도 척도의 감정·외부 단서 영역만 비교하고 몸의 신호 자원은 별도로 보세요.",
                "함께 보고된 감정과 식사 선택은 인과를 입증하지 않습니다. 몸의 신호를 읽는 자원과 안전 관련 응답은 다른 영역과 합산하지 않아야 합니다."),
            q("식사에서 몸의 신호를 존중하고 일상 균형을 회복하는 데 활용할 수 있는 자원은 무엇인가?",
                "몸의 신호와 생활 리듬에서 확인된 자원을 비판 없이 관찰하고 일상 균형에 연결해 보세요.",
                "식사 조정은 개인의 건강 상태와 환경에 맞아야 합니다. 체중 감량이나 제한을 목표로 유도하지 않으며, 안전 우려가 있으면 전문가의 도움을 우선해야 합니다.")
        ),
        129 to listOf(
            q("갑작스러운 신체·감정 반응, 재발 걱정, 회피, 회복 중 어떤 부분이 가장 큰 부담인가?",
                "신체·감정 반응과 재발 걱정, 회피, 회복을 별도 영역으로 확인하세요.",
                "공황과 유사한 신체 반응은 여러 원인에서 나타날 수 있습니다. 이 자기보고만으로 의학적 원인이나 공황장애를 판별할 수 없습니다."),
            q("신체감각을 해석하는 방식과 다시 일어날까 걱정하는 마음은 일상 참여와 어떻게 함께 나타나는가?",
                "감각 해석·재발 걱정·회피·기능 영향을 각각 읽고 촉발 원인을 추정하지 마세요.",
                "신체감각 해석과 재발 걱정은 구분되는 경험입니다. 동반 응답만으로 원인이나 사건의 순서를 정할 수 없으며 context-only 정보는 증상 점수에 합산하지 않습니다."),
            q("갑작스러운 반응이 지나간 뒤 피로·경계·일정 변화와 일상 부담은 어떻게 남는가?",
                "반응 이후 남는 피로·경계·일정 조정과 일상 영향을 구분해 보세요.",
                "회복에 걸리는 시간과 남는 기능 부담은 개인마다 다를 수 있습니다. 반복되거나 새로운 신체 증상이 있으면 의료적 평가가 필요한지 확인해야 합니다.")
        ),
        130 to listOf(
            q("재경험, 회피, 감정·관계 변화, 경계·각성 중 현재 생활에 가장 크게 연결되는 영역은 무엇인가?",
                "네 반응 영역을 구분하고 경험 맥락 gate와 안전 안내를 먼저 확인하세요.",
                "외상 관련 반응은 개인마다 다르게 나타납니다. 자기보고 결과는 외상 후 스트레스 장애 진단이나 사건의 원인을 확정하지 않으며, 사건의 구체 내용을 추측하지 않습니다."),
            q("경험 맥락이 확인된 범위 안에서, 기억·회피·경계 반응은 어떤 서로 다른 부담을 보이는가?",
                "맥락 정보와 현재 반응 점수를 분리하고 확인된 영역의 차이만 설명하세요.",
                "맥락 전용 응답은 증상 점수가 아닙니다. 경험의 세부 내용이나 사건의 원인을 캐묻거나 추정하지 않고, 현재 기능 영향과 안전을 중심으로 읽어야 합니다."),
            q("현재 일상에서 안전감과 회복 여지를 높이기 위해 어떤 부담을 우선 돌볼 필요가 있는가?",
                "현재 기능에 영향을 주는 부담과 안전감을 해치는 조건부터 선택적으로 살펴보세요.",
                "안전과 안정감이 우선입니다. 자기관리 아이디어는 전문적인 외상 치료를 대체하지 않으며, 위기나 심한 기능 저하가 있다면 전문 지원을 연결해야 합니다.")
        ),
        131 to listOf(
            q("기분·에너지·수면 욕구, 생각·말·활동, 자신감·충동 중 어떤 변화 묶음이 함께 나타나는가?",
                "네 영역의 경험과 주변 관찰, 지속 기간, 생활 영향을 별도 지표로 확인하세요.",
                "기분 변화만으로 양극성 장애를 판별할 수 없습니다. 변화의 기간·수면 욕구·기능 영향·주변 관찰을 함께 평가하는 전문적인 감별이 필요합니다."),
            q("변화가 같은 시기에 묶여 나타나는지, 서로 다른 시기에 나타나는지와 지속·반복 양상은 어떠한가?",
                "시기 맥락, 반복 횟수, 관찰, 지속 기간을 서로 다른 단위로 유지하세요.",
                "시기 정보와 반복 여부는 정확한 기간이나 횟수와 다릅니다. 기억하기 어려운 값을 임의로 채우지 말고 변화별 시작·종료와 기능 영향을 별도로 기록해야 합니다."),
            q("변화가 생활에 미치는 영향을 이해할 때 어떤 기록·관찰 정보가 추가로 필요하며, 언제 전문 평가를 고려해야 하는가?",
                "시점·지속 기간·수면 욕구·기능 영향의 빈칸을 기록하고 전문 평가가 필요한 상황을 확인하세요.",
                "자기보고는 진단을 확정하지 않습니다. 변화가 뚜렷하거나 수면·판단·기능에 큰 영향을 주면 정신건강 전문가의 평가를 고려해야 합니다.")
        ),
        132 to listOf(
            q("감정 회복, 관계 안정감, 자기 이미지, 충동 조절 중 어떤 경험이 상대적으로 두드러지는가?",
                "네 영역의 자기기술 응답을 분리해 현재 두드러지는 경험을 확인하세요.",
                "경계선 성격 특성의 자기보고는 진단이 아닙니다. 감정·관계·자기 이미지·충동 조절은 별개 영역이며 낙인이나 인격 평가로 사용해서는 안 됩니다."),
            q("네 영역 안에서 반응은 얼마나 일정하며, 어떤 영역의 세부 장면에서 차이가 두드러지는가?",
                "같은 영역의 반복 근거와 세부 facet 차이를 확인하고 서로 다른 영역의 동시 발생을 추정하지 마세요.",
                "중앙 범주와 반복 응답은 응답 패턴의 요약입니다. 영역 간 상관이나 원인을 말하려면 별도 설계와 자료가 필요합니다."),
            q("감정이 크게 올라온 뒤 마음을 가라앉히거나 관계를 이어가는 데 도움이 된다고 느끼는 방법은 무엇인가?",
                "비점수화 회복 맥락에서 본인이 도움이 된다고 선택한 방법을 참고 정보로 활용하세요.",
                "선택한 방법은 본인이 도움이 된다고 느끼는 방식이지 실제 효과나 지속성을 입증하는 자료가 아닙니다. 점수·진단·유형 판정에 합산하지 않아야 합니다.")
        ),
        133 to listOf(
            q("내 감정을 알아차리고 이름 붙이는 능력과, 타인에게 실제로 전달하는 능력 사이에 어떤 차이가 있는가?",
                "알아차림·명명·표현·조절을 단계별로 살펴보고 같은 기술로 뭉치지 마세요.",
                "감정을 알아차리는 것, 정확한 단어를 찾는 것, 타인에게 전달하는 것은 서로 다른 기술입니다. 한 단계의 강점이 다른 단계를 자동으로 보장하지 않습니다."),
            q("감정을 잘 이해하지만 표현을 미루는지, 표현은 하지만 세밀하게 구분하기 어려운지 어떤 패턴인가?",
                "반복 근거가 있는 기술 단계 사이의 간격을 확인하고 소수 응답만으로 격차를 단정하지 마세요.",
                "기술 간 차이는 상황과 관계의 안전감에 따라 달라질 수 있습니다. 실제 표현을 미루는 이유나 상대의 반응은 이 측정만으로 알 수 없습니다."),
            q("갈등이나 중요한 대화에서 감정을 더 정확하고 안전하게 전달하려면 어떤 기술을 활용할 수 있는가?",
                "감정 명명과 직접 표현, 표현 조절 중 현재 연습할 기술을 하나씩 선택하세요.",
                "감정 표현 기술은 상대의 반응을 통제하는 방법이 아닙니다. 자신의 상태와 요청을 명확히 전달하되 상대의 경계와 대화 안전도 존중해야 합니다.")
        ),
        134 to listOf(
            q("상대의 관점을 이해하는 것, 감정을 함께 느끼는 것, 실제로 돕는 행동은 어떻게 조합되어 있는가?",
                "관점 수용·정서적 공감·행동을 구분해 각 영역의 조합을 살펴보세요.",
                "인지적 공감, 정서적 공감, 도움 행동은 서로 관련될 수 있지만 동일한 능력은 아닙니다. 하나의 총점으로 환원하지 않는 편이 유용합니다."),
            q("타인의 감정에 공감하면서도 정서적으로 압도되지 않고 경계를 지키는 힘은 어떻게 나타나는가?",
                "불편감·행동 경계·감정 구분·회복 자원을 각기 다른 facet으로 살펴보세요.",
                "공감이 높다는 것이 감정적 소진을 의미하지는 않으며, 불편감과 경계는 별도 자원입니다. 영역별 근거가 충분할 때만 공존 패턴을 설명해야 합니다."),
            q("공감 이후 내 감정을 회복하고 상대에게 필요한 도움을 제공하려면 어떤 방식이 적절한가?",
                "행동·경계·회복 자원에서 확인된 신호를 연결하되 실제 효과를 단정하지 마세요.",
                "도움 행동과 자기 회복은 함께 고려할 수 있지만 한쪽이 다른 쪽의 원인이라고 볼 수 없습니다. 개인이 선택한 회복 방식과 실제 효과는 구분해야 합니다.")
        ),
        135 to listOf(
            q("사회적 의사소통, 변화 예측, 깊은 관심, 감각 경험 중 나에게 두드러지는 특성 조합은 무엇인가?",
                "네 특성 영역을 결함 목록이 아닌 서로 다른 정보 처리·환경 경험으로 나누어 보세요.",
                "자폐 스펙트럼 관련 특성은 사람마다 조합과 지원 필요가 다릅니다. 자기보고 특성만으로 진단을 확정하거나 능력의 우열을 정할 수 없습니다."),
            q("이 특성은 어린 시절부터 여러 환경에서 이어졌는지, 현재 생활 기능에는 어떤 영향이 있는가?",
                "발달 맥락과 현재 기능 영향을 별도 항목으로 확인하고 한쪽을 다른 쪽의 증거로 대체하지 마세요.",
                "발달 시기 정보와 현재 기능 영향은 다른 자료입니다. 진단 평가에는 발달력, 여러 환경의 정보, 기능과 맥락을 종합적으로 확인해야 합니다."),
            q("나에게 잘 맞는 소통 방식·예측 가능한 환경·감각 조절 조건은 무엇인가?",
                "응답에서 확인된 소통·예측·관심·감각 영역을 바탕으로 환경 조정 가능성을 살펴보세요.",
                "환경 조정은 개인의 필요와 선호에 맞춰야 하며 하나의 방식이 모두에게 맞지는 않습니다. 특성을 없애기보다 접근성과 편안함을 높이는 방향이 적절합니다.")
        )
    )

    private fun ids(prefix: String, vararg ranges: IntRange): Set<String> =
        ranges.flatMap { range -> range.map { prefix + it.toString().padStart(2, '0') } }.toSet()

    /** Exact source-question links transcribed from REPORT_21_PUBLIC_QUESTIONS.md. */
    val evidenceIdsByRoute: Map<Int, List<Set<String>>> = mapOf(
        114 to listOf(ids("NBTI-", 1..80), ids("NBTI-", 1..80), ids("NBTI-", 1..80)),
        115 to listOf(
            ids("ADHD-", 1..3, 19..20),
            ids("ADHD-", 4..9, 16..18, 21..24, 29..30),
            ids("ADHD-", 1..30)
        ),
        116 to listOf(
            ids("PSY-", 1..35),
            ids("PSY-", 1..21, 28..33),
            ids("PSY-", 8..27, 30..35)
        ),
        118 to listOf(
            ids("MOOD-", 1..12, 14..19),
            ids("MOOD-", 1..12, 14..19),
            ids("MOOD-", 1..12, 14..19)
        ),
        119 to listOf(
            ids("ANX-", 1..19),
            ids("ANX-", 1..19),
            ids("ANX-", 10..12, 19..19)
        ),
        120 to listOf(
            ids("OCD-", 1..12, 14..20),
            ids("OCD-", 1..12, 14..20),
            ids("OCD-", 1..13, 14..20)
        ),
        121 to listOf(
            ids("SOC-", 1..20),
            ids("SOC-", 1..20),
            ids("SOC-", 1..20)
        ),
        122 to listOf(
            ids("ATT-A", 1..12) + ids("ATT-V", 1..12),
            ids("ATT-A", 1..12) + ids("ATT-V", 1..12),
            ids("ATT-A", 1..12) + ids("ATT-V", 1..12)
        ),
        123 to listOf(
            ids("SE-", 1..20),
            ids("SE-", 1..20),
            ids("SE-", 5..8, 18..18)
        ),
        124 to listOf(
            ids("STR-", 1..20),
            ids("STR-", 1..12, 17..19),
            ids("STR-", 5..12, 18..19)
        ),
        125 to listOf(
            ids("BO-", 1..20),
            ids("BO-", 2..12, 17..19),
            ids("BO-", 1..20)
        ),
        126 to listOf(
            ids("SL-", 1..20),
            ids("SL-", 1..4, 9..16, 19..20),
            ids("SL-", 1..20)
        ),
        127 to listOf(
            setOf("ALC-04") + ids("ALC-", 1..3, 5..5, 13..16),
            setOf("ALC-07") + ids("ALC-", 1..1, 3..3, 5..9, 11..11, 13..18, 20..20),
            ids("ALC-", 10..11, 19..20)
        ),
        128 to listOf(
            ids("ATE-", 1..4, 17..17),
            ids("ATE-", 5..12, 18..19),
            ids("ATE-", 17..19)
        ),
        129 to listOf(
            ids("PAN-", 1..4, 17..19),
            ids("PAN-", 5..12, 20..23),
            ids("PAN-", 13..15, 24..24)
        ),
        130 to listOf(
            ids("TR-", 1..16, 18..24),
            setOf("TR-00") + ids("TR-", 1..8, 13..14, 24..24),
            ids("TR-", 13..16, 24..24)
        ),
        131 to listOf(
            ids("BIP-", 1..12, 18..23),
            ids("BIP-", 1..24),
            ids("BIP-", 13..17, 24..24)
        ),
        132 to listOf(
            ids("BPD-", 1..24),
            ids("BPD-", 1..24),
            setOf("BPD-25")
        ),
        133 to listOf(
            ids("EMO-", 1..20),
            ids("EMO-", 1..20),
            ids("EMO-", 1..20)
        ),
        134 to listOf(
            ids("EMP-", 1..8, 11..16, 19..20),
            ids("EMP-", 9..12, 17..23),
            ids("EMP-", 11..12, 19..23)
        ),
        135 to listOf(
            ids("AUT-", 1..14, 18..21),
            ids("AUT-", 15..17, 22..23),
            ids("AUT-", 1..23)
        )
    )

    fun evidenceIds(route: Int, questionIndex: Int): Set<String> =
        evidenceIdsByRoute[route]?.getOrNull(questionIndex).orEmpty()

    init {
        require(byRoute.size == 21)
        require(byRoute.values.sumOf { it.size } == 63)
        require(byRoute.values.all { it.size == 3 })
        require(byRoute.values.flatten().map { it.question }.distinct().size == 63)
        require(evidenceIdsByRoute.keys == byRoute.keys)
        require(evidenceIdsByRoute.values.all { it.size == 3 && it.all { ids -> ids.isNotEmpty() } })
    }
}

internal object ProfessionalReportInsightBuilder {
    fun build(record: ArchivedAssessmentReport): List<ProfessionalReportInsight> {
        if (record.preview || record.sample) return emptyList()
        val specs = ProfessionalReportQuestionCatalog.byRoute[record.route] ?: return emptyList()
        return specs.mapIndexed { index, spec ->
            val allMeasures = measures(record)
            val expectedIds = ProfessionalReportQuestionCatalog.evidenceIds(record.route, index)
            val hasItemEvidence = record.answerEvidence.isNotEmpty()
            val hasStoredIds = hasItemEvidence || record.sections.any { it.evidenceIds.isNotEmpty() }
            val answeredItems = if (hasItemEvidence) record.answerEvidence.filter { it.questionId in expectedIds } else emptyList()
            val scoredItems = answeredItems.filter {
                it.interpretedScore != null && !it.safetyConcern &&
                    it.meaning !in setOf(DraftSignalMeaning.CONTEXT_ONLY.name, DraftSignalMeaning.SAFETY_CHECK.name)
            }
            val contextCount = answeredItems.count { it.meaning == DraftSignalMeaning.CONTEXT_ONLY.name }
            val safetyCount = answeredItems.count { it.meaning == DraftSignalMeaning.SAFETY_CHECK.name || it.safetyConcern }
            val relevantMeasures = when {
                hasItemEvidence && record.route != 114 ->
                    questionScopedMeasures(record, expectedIds)
                hasItemEvidence ->
                    allMeasures.filter { measure -> measure.evidenceIds.any { it in expectedIds } }
                hasStoredIds && expectedIds.isNotEmpty() ->
                    allMeasures.filter { measure -> measure.evidenceIds.any { it in expectedIds } }
                else -> allMeasures
            }
            val comparisonMeasures = if (index == 1) comparisonMeasures(record, relevantMeasures, expectedIds) else relevantMeasures
            val actualIds = if (hasItemEvidence) answeredItems.map { it.questionId }.toSet()
                else record.sections.flatMap { it.evidenceIds }.toSet()
            val evidenceIds = if (hasStoredIds && expectedIds.isNotEmpty()) {
                expectedIds.intersect(actualIds).sorted()
            } else {
                (if (index == 1) comparisonMeasures else relevantMeasures).flatMap { it.evidenceIds }.distinct().sorted()
            }
            val evidenceNote = when {
                !hasStoredIds ->
                    "이전 보관 기록에는 문항 ID가 저장되지 않아 질문별 근거 coverage를 재구성할 수 없습니다."
                expectedIds.isEmpty() ->
                    "이 질문에 연결할 직접 문항 ID가 아직 지정되지 않았습니다."
                hasItemEvidence ->
                    "질문 관련 응답 ${evidenceIds.size}/${expectedIds.size}개 · 점수화 근거 ${scoredItems.size}개 · 맥락 ${contextCount}개(점수 제외) · 안전 확인 ${safetyCount}개(별도)"
                evidenceIds.isEmpty() ->
                    "연결 대상 문항 중 응답 근거를 확인하지 못했습니다. 미응답 또는 기록 이전 버전일 수 있습니다."
                else -> {
                    val coverage = (evidenceIds.size * 100.0 / expectedIds.size).roundToInt()
                    "질문 관련 근거 문항 ${evidenceIds.size}/${expectedIds.size}개 · coverage $coverage% · ${evidenceIds.take(6).joinToString(", ")}${if (evidenceIds.size > 6) " 외 ${evidenceIds.size - 6}개" else ""}"
                }
            }
            val insufficientEvidence = hasStoredIds && expectedIds.isNotEmpty() &&
                (if (hasItemEvidence) scoredItems.size < 3 || relevantMeasures.isEmpty() else evidenceIds.size < 3)
            val answer = when {
                index == 2 && record.route == 120 && answeredItems.any { it.questionId == "OCD-13" } ->
                    ocdDailyTimeAnswer(answeredItems, spec.applicationFocus)
                index == 2 && record.route == 128 && answeredItems.any { it.questionId in expectedIds && it.interpretedScore != null } ->
                    eatingResourceAnswer(answeredItems, spec.applicationFocus)
                index == 2 && record.route == 132 && answeredItems.any { it.questionId == "BPD-25" && it.meaning == DraftSignalMeaning.CONTEXT_ONLY.name } ->
                    recoveryMethodAnswer(answeredItems, spec.applicationFocus)
                insufficientEvidence && hasItemEvidence ->
                    limitedEvidenceAnswer(scoredItems, contextCount, safetyCount, relevantMeasures.isEmpty())
                insufficientEvidence ->
                    "이 질문에 직접 연결된 점수화 근거가 ${evidenceIds.size}개로 충분하지 않아 개인 패턴이나 생활상 의미를 단정하지 않습니다. 아래 전문 해설은 일반적인 측정·해석 기준으로만 읽어 주세요."
                else -> when (index) {
                    0 -> personalProfile(record, relevantMeasures, scoredItems, answeredItems)
                    1 -> personalQuestionSummary(record, relevantMeasures, scoredItems, answeredItems)
                    else -> personalApplication(record, spec.applicationFocus, relevantMeasures, scoredItems, answeredItems)
                }
            }
            ProfessionalReportInsight(
                questionNumber = index + 1,
                question = spec.question,
                personalAnswer = if (record.route == 122 && !insufficientEvidence) {
                    listOfNotNull(attachmentPersonalInsight(index, scoredItems), answer).joinToString("\n\n")
                } else listOfNotNull(
                    questionPersonalInsight(record.route, index, scoredItems, answeredItems,
                        expectedIds, insufficientEvidence),
                    answer
                ).joinToString("\n\n"),
                comparison = if (index == 1) {
                    if (insufficientEvidence && hasItemEvidence) {
                        limitedEvidenceComparison(scoredItems.size, contextCount, safetyCount)
                    } else {
                        personalContrast(record, relevantMeasures, expectedIds)
                    }
                } else "",
                expertNote = spec.expertNote,
                measures = when (index) {
                    0 -> relevantMeasures
                    1 -> comparisonMeasures
                    else -> relevantMeasures
                },
                evidenceIds = evidenceIds,
                evidenceNote = evidenceNote
            )
        }
    }

    private fun measures(record: ArchivedAssessmentReport): List<ProfessionalReportMeasure> {
        val axes = reportPreferenceAxes(record)
        if (axes.isNotEmpty()) return axes.map { axis ->
            ProfessionalReportMeasure(
                title = axis.title,
                value = axis.direction,
                detail = "축 방향 평균 ${String.format(Locale.US, "%+.2f", axis.mean)} · 양극 선호 스펙트럼",
                fraction = axis.position,
                kind = ProfessionalMeasureKind.SPECTRUM,
                leftLabel = axis.left,
                rightLabel = axis.right,
                preferenceAxis = axis,
                evidenceIds = record.sections.firstOrNull { it.title == axis.key }?.evidenceIds.orEmpty()
            )
        }
        val oneStage = reportResponseSignals(record)
        if (oneStage.isNotEmpty()) return oneStage.map { signal ->
            val percent = (signal.mean / 4.0 * 100.0).roundToInt()
            ProfessionalReportMeasure(
                title = signal.title,
                value = "${String.format(Locale.US, "%.2f", signal.mean)} / 4 · $percent%",
                detail = "자체 척도 범위 대비 · 점수화 항목 ${signal.answered}개 · 인구 백분위 아님",
                fraction = (signal.mean / 4.0).toFloat(),
                evidenceIds = record.sections.firstOrNull { it.title == signal.title }?.evidenceIds.orEmpty()
            )
        }
        return record.sections.mapNotNull { section ->
            val metric = section.commonLines.firstOrNull()?.substringBefore(" · ") ?: "자체 척도"
            val meaning = section.commonLines.firstOrNull()?.substringAfter(" · ", "") ?: ""
            val title = section.title.substringBefore(" · ")
            val signal = reportSectionSignal(record, section)
            if (signal != null) {
                val percent = (signal / 4.0 * 100.0).roundToInt()
                ProfessionalReportMeasure(
                    title = title,
                    value = "${String.format(Locale.US, "%.2f", signal)} / 4 · $percent%",
                    detail = "$metric · $meaning · 자체 척도 범위 대비, 인구 백분위 아님",
                    fraction = (signal / 4.0).toFloat(),
                    evidenceIds = section.evidenceIds
                )
            } else {
                val ordinal = reportOrdinalSectionSignal(record, section) ?: return@mapNotNull null
                ProfessionalReportMeasure(
                    title = title,
                    value = "중앙 범주 $ordinal / 4",
                    detail = "$metric · $meaning · 순서형 범주이며 범주 간 간격은 동일하지 않음",
                    kind = ProfessionalMeasureKind.ORDINAL,
                    ordinal = ordinal,
                    evidenceIds = section.evidenceIds
                )
            }
        }
    }

    private fun attachmentPersonalInsight(index: Int, items: List<ArchivedAnswerEvidence>): String? {
        fun axis(prefix: String): Double? {
            val values = items.filter { it.questionId.startsWith(prefix) }
                .mapNotNull { it.interpretedScore }
            if (values.size < 9 || values.any { it !in 0.0..4.0 }) return null
            return values.average()
        }
        val anxiety = axis("ATT-A") ?: return null
        val avoidance = axis("ATT-V") ?: return null
        // Descriptive response bands only; not population norms or clinical cutoffs.
        val a = if (anxiety >= 3.0) 1 else if (anxiety <= 1.0) -1 else 0
        val v = if (avoidance >= 3.0) 1 else if (avoidance <= 1.0) -1 else 0
        val pattern = when {
            a == 1 && v == 1 -> listOf("관계의 불확실성에 대한 걱정과 친밀감에 대한 부담이 함께 나타납니다.", "안심을 얻고 싶은 마음과 거리를 확보하고 싶은 마음이 공존할 가능성을 살펴볼 만합니다.", "연락에 대한 기대와 혼자 정리할 시간을 각각 말로 합의해 보는 방법을 고려할 수 있습니다.")
            a == 1 && v == -1 -> listOf("친밀감 회피 응답은 낮지만 관계 불안 응답은 높은 편입니다.", "가까움 자체보다 관계의 불확실성이 부담이 되는지 살펴볼 만합니다.", "연락이 늦어질 때의 기대와 확인 방법을 구체적으로 합의해 볼 수 있습니다.")
            a == -1 && v == 1 -> listOf("관계 불안 응답은 낮지만 친밀감 회피 응답은 높은 편입니다.", "관계에 대한 걱정과 별개로 가까움이 부담스러운 상황이 있는지 살펴볼 만합니다.", "개인 공간이 필요한 때와 다시 대화할 시점을 함께 표현해 볼 수 있습니다.")
            a == -1 && v == -1 -> listOf("관계 불안과 친밀감 회피 모두 낮은 응답 강도를 보입니다.", "두 부담 신호가 모두 적게 보고되었지만 모든 관계의 안정성을 보장하지는 않습니다.", "현재 편안하게 느끼는 소통 방식과 개인 경계를 구체적으로 확인해 볼 수 있습니다.")
            else -> listOf("두 축 중 적어도 하나는 자체 응답 범위의 중간에 있습니다.", "뚜렷한 양극 조합으로 단정하기보다 상황에 따른 차이를 살펴보는 편이 적절합니다.", "연락·갈등·친밀감 중 실제로 부담이 되는 상황을 구분해 필요한 소통 방식을 찾아볼 수 있습니다.")
        }
        return pattern[index] + "\n" +
            "나의 관계 불안 ${formatMeasure(anxiety)}/4, 친밀감 회피 ${formatMeasure(avoidance)}/4. " +
            "자체 응답 강도에 따른 해석이며 인구 규준이나 애착 유형 판정은 아닙니다."
    }

    // Each question has its own interpretation for repeated high, low and mixed evidence.
    // These are descriptive response bands, never clinical cutoffs or population norms.
    private data class QuestionVoice(val high: String, val low: String, val mixed: String)

    private val questionVoices = mapOf(
        115 to listOf(
            QuestionVoice("주의가 자주 끊기는 조건과 과제 자체에 대한 흥미를 구분해서 살펴볼 필요가 있습니다.",
                "주의 유지의 어려움이 두드러지지 않는 조건은 현재 집중을 지탱하는 단서가 될 수 있습니다.",
                "집중이 유지되는 때와 끊기는 때의 과제·환경을 나누어 관찰해 보세요."),
            QuestionVoice("부담이 반복되는 실행 단계에서 과제가 멈추는 이유를 찾아보세요. 시작과 마무리는 별개의 과정입니다.",
                "이 단계에서 부담이 적다면 실제로 잘 작동하는 작업 순서를 발견해 볼 수 있습니다.",
                "실행 단계별로 어려운 때와 쉬운 때를 따로 찾는 것이 병목을 이해하는 출발점입니다."),
            QuestionVoice("부담이 반복되는 단계에 한해 과제를 작은 단위로 나누거나 외부 단서를 시험해 볼 수 있습니다.",
                "이미 부담이 적은 단계의 루틴을 유지하고 필요한 곳에만 도구를 추가해 보세요.",
                "모든 단계에 같은 도구를 적용하기보다 부담이 나타나는 단계에만 맞춰 조정해 보세요.")
        ),
        116 to listOf(
            QuestionVoice("반복되는 행동 주제가 무엇인지 구분하는 것이 자기 목표와 타인 고려를 함께 이해하는 출발점입니다.",
                "낮게 나타난 행동 주제를 다른 긍정적 능력이 높다는 뜻으로 바꾸어 읽지는 않습니다.",
                "서로 다른 방향의 행동 단서가 공존할 수 있습니다. 실제 선택에서 무엇을 우선하는지 살펴보세요."),
            QuestionVoice("반복적으로 높게 나타난 목표·보상 또는 냉담성 단서는 실제 상대에게 미치는 영향을 점검할 질문이 될 수 있습니다.",
                "관련 행동 경험이 적게 나타났더라도 공감 능력 전체를 판단할 수는 없습니다.",
                "목표를 이루는 방식과 상대의 감정을 고려하는 방식은 별도로 관찰할 가치가 있습니다."),
            QuestionVoice("즉각적 선택이 반복되는 상황에서는 결과를 한 번 더 검토하고 상대의 동의를 확인하는 기준을 마련해 볼 수 있습니다.",
                "평소 작동하는 선택 기준을 유지하되 새로운 갈등 상황에서도 작동하는지 살펴보세요.",
                "상황마다 보상의 매력과 행동 조절이 달라질 수 있으니 실제 갈등 장면별로 선택 기준을 점검해 보세요.")
        ),
        118 to listOf(
            QuestionVoice("반복적으로 보고된 기분·생활 부담은 지금 돌볼 부분을 구체화하는 단서입니다. 지속되거나 생활이 힘들면 전문 도움을 고려하세요.",
                "이 영역에서 부담이 적게 나타났다고 다른 영역의 어려움이나 안전 우려까지 없다고 판단할 수는 없습니다.",
                "마음의 변화와 생활 기능의 부담이 균일하지 않을 수 있습니다. 각 영역을 별도로 읽어야 합니다."),
            QuestionVoice("여러 영역에 높은 응답이 함께 있더라도 어떤 영역이 다른 영역을 일으켰다고 해석할 수 없습니다.",
                "낮은 응답 영역은 현재 덜 부담스럽게 경험하는 부분일 수 있습니다. 다른 증상이나 기간까지 설명하지는 않습니다.",
                "기분과 몸의 리듬, 생각, 기능의 차이를 살펴보되 발생 순서는 별도로 확인해야 합니다."),
            QuestionVoice("부담이 반복된 영역의 일상 기능을 우선 살피고 혼자 해결하기 어렵다면 전문가와 상의하는 편이 좋습니다.",
                "부담이 적은 영역에서 유지하고 싶은 일상 활동을 확인해 볼 수 있습니다.",
                "기능에 실제로 영향을 주는 영역과 유지 가능한 일상을 구분해 회복 계획을 생각해 보세요.")
        ),
        119 to listOf(
            QuestionVoice("걱정의 반복, 신체 긴장, 생활 차질 가운데 반복되는 영역부터 살펴볼 가치가 있습니다.",
                "현재 낮은 응답은 이 기간에 해당 경험이 적었다는 단서이지 앞으로의 불안 여부를 예측하지 않습니다.",
                "걱정과 몸의 긴장, 행동이 같은 강도로 나타나는 것은 아닙니다."),
            QuestionVoice("확인·미루기·긴장이 반복되는 영역에서 실제 불확실성에 반응하는 방식을 관찰해 볼 수 있습니다.",
                "불확실한 상황에서 부담을 덜 느끼는 조건이 무엇인지는 별도 생활 관찰이 필요합니다.",
                "걱정이 있어도 행동은 다를 수 있고 그 반대도 가능합니다. 어떤 일이 먼저였는지는 판단하지 않습니다."),
            QuestionVoice("반복적인 확인이나 회피로 일상이 제한되는지 살펴보고 부담이 크다면 전문 도움을 고려하세요.",
                "현재 이 질문의 생활 부담이 적다면 일상을 유지하는 조건을 확인해 보세요.",
                "시간과 집중에 실제 차질이 있는 상황과 도움이 되는 행동을 나누어 살펴보세요.")
        ),
        120 to listOf(
            QuestionVoice("반복 사고·행동의 주제마다 생활 영향이 다를 수 있습니다. 높게 반복된 주제의 불편을 우선 살펴볼 수 있습니다.",
                "생활 영향이 낮은 주제가 있다고 해서 모든 반복 사고가 부담 없다고 볼 수는 없습니다.",
                "정돈·확인·다른 주제의 생활 영향을 하나의 강박 정도로 합치지 않습니다."),
            QuestionVoice("겉으로 비슷한 행동이라도 반복적으로 높은 영향 범주가 나타난 주제의 불편을 따로 살펴보세요.",
                "영향 응답이 낮은 주제는 현재 덜 부담스러울 수 있지만 행동의 배경 생각을 입증하지는 않습니다.",
                "주제별 불편의 차이가 있다면 꼼꼼함과 생활 차질을 구분하여 이해하는 데 도움이 됩니다."),
            QuestionVoice("생활 영향이 반복되는 경우에는 하루 시간과 활동 차질을 분리해 정리하고 전문 평가를 고려할 수 있습니다.",
                "낮은 생활 영향과 하루 시간은 별개입니다. 시간 기록을 함께 보아야 합니다.",
                "소요 시간과 주제별 부담이 서로 다를 수 있으므로 실제 일상 기능을 기준으로 확인하세요.")
        ),
        121 to listOf(
            QuestionVoice("부담이 반복되는 사회적 장면에 주목하세요. 그것이 교류를 원하지 않는 성향이라는 뜻은 아닙니다.",
                "낮은 부담을 보이는 장면은 현재 비교적 편안하게 참여할 수 있는 환경의 단서입니다.",
                "상황마다 긴장이 다르게 나타날 수 있습니다. 내향성과 평가 부담을 구분해 읽으세요."),
            QuestionVoice("긴장이 반복되는 장면에서 참여·표현에 실제 어려움이 있었는지 별도로 살펴보세요.",
                "긴장 응답이 낮다고 참여 능력이나 상대 평가까지 확인된 것은 아닙니다.",
                "불편해도 참여할 수 있는 장면과 참여가 어려운 장면을 구분해 보세요."),
            QuestionVoice("부담이 큰 장면은 억지로 견디기보다 안전한 범위의 참여와 필요한 지원을 검토해 보세요.",
                "이미 편안한 교류 조건을 유지하면서 필요할 때만 작은 변화를 시도해 보세요.",
                "부담이 다른 장면에 동일한 참여 목표를 적용할 필요는 없습니다.")
        ),
        123 to listOf(
            QuestionVoice("높게 반복된 자기지지 자원은 자신을 존중하는 방식의 구체적인 출발점입니다.",
                "자기지지 응답이 적은 영역은 결함이 아니라 자신에게 필요한 지원을 찾을 단서입니다.",
                "자신을 믿는 힘과 실수 이후의 자기 대우가 다르게 나타날 수 있습니다."),
            QuestionVoice("긍정적 자원이 반복되는 영역을 자신의 가치 전체에 대한 결론으로 확대하지 않습니다.",
                "자기평가가 흔들리기 쉬운 조건이 무엇인지는 실제 경험을 살펴보아야 합니다.",
                "자신을 지지하는 방식과 외부 평가에 반응하는 방식은 서로 다를 수 있습니다."),
            QuestionVoice("반복적으로 확인되는 자기 신뢰를 작은 실패 이후에도 활용할 수 있는 구체적인 행동으로 옮겨 보세요.",
                "자신에게 지나치게 엄격해지는 순간에 어떤 말과 지원이 필요한지 살펴보세요.",
                "이미 가진 자기지지 자원과 도움이 필요한 장면을 구분해 활용해 보세요.")
        ),
        124 to listOf(
            QuestionVoice("높은 범주의 부담과 회복 자원이 있다면 별개로 읽어야 합니다. 자원이 부담을 없애지는 않습니다.",
                "낮은 부담과 낮은 회복 자원은 서로 같은 뜻이 아닙니다. 각 측정 영역을 따로 확인하세요.",
                "부담과 통제감, 회복 여지가 같은 방향으로 움직인다고 가정하지 않습니다."),
            QuestionVoice("부담 신호와 회복 자원이 함께 높을 경우에도 서로 상쇄하지 않습니다. 각각의 의미를 확인하세요.",
                "낮은 회복 자원은 지원 필요를 살펴볼 단서이며 낮은 부담과 같은 의미가 아닙니다.",
                "부담과 자원의 조합을 살펴보되 무엇이 무엇을 일으켰는지는 결론 내리지 않습니다."),
            QuestionVoice("대처 자원의 높은 응답은 활용할 방법을 찾는 단서이며 부담이 높을 때는 지원받을 조건도 검토하세요.",
                "자원이 낮은 경우 혼자 해결하라는 의미가 아닙니다. 접근할 수 있는 지원을 확인해 보세요.",
                "당장 조절할 수 있는 요구와 주변 도움이 필요한 조건을 나누어 보세요.")
        ),
        125 to listOf(
            QuestionVoice("높게 반복된 소진 경험은 피로와 참여, 집중, 감정 조절을 구분해 돌볼 단서입니다.",
                "부담이 적은 영역은 현재 유지되는 생활 기능의 단서이며 다른 건강 문제를 배제하지 않습니다.",
                "피로와 거리감, 집중 부담은 서로 다른 속도로 변할 수 있습니다."),
            QuestionVoice("회복 지연과 참여 저하가 함께 보고되더라도 원인이나 시간 순서를 정할 수 없습니다.",
                "어떤 영역이 낮다면 그 영역에서 작동하는 회복 조건이 있는지 관찰해 볼 수 있습니다.",
                "회복감과 참여·집중의 차이는 쉬는 시간만으로 설명하지 말고 각각 살펴보세요."),
            QuestionVoice("반복되는 부담에 맞춰 과제 구조와 휴식 경계, 주변 지원을 검토해 보세요.",
                "현재 유지되는 회복 조건을 확인하고 필요하지 않은 변화까지 강요하지 마세요.",
                "회복과 역할 부담에 도움이 될 조정은 실제 환경별로 달라질 수 있습니다.")
        ),
        126 to listOf(
            QuestionVoice("수면 과정과 낮 기능 중 반복적으로 어려움이 나타나는 영역을 구분할 필요가 있습니다.",
                "낮은 수면 관련 부담은 현재 경험의 일부이며 객관적 수면 상태를 보장하지 않습니다.",
                "잠드는 경험, 회복감과 낮 기능은 같은 수면 지표가 아닙니다."),
            QuestionVoice("잠들기·유지의 어려움과 회복 저하가 함께 있어도 수면 단계나 원인을 추정할 수 없습니다.",
                "낮은 응답 영역과 달리 다른 영역에 어려움이 남아 있는지 살펴보세요.",
                "수면 리듬과 낮 시간 기능을 따로 기록하면 어떤 차이가 있는지 살펴볼 수 있습니다."),
            QuestionVoice("반복되는 수면 부담이 생활에 영향을 준다면 의료 전문가와 상의하고 환경 조건을 점검할 수 있습니다.",
                "이미 편안하게 느끼는 수면 환경을 보존하면서 필요한 조건만 조정해 보세요.",
                "잠드는 조건과 회복을 돕는 조건이 다를 수 있으므로 한 번에 하나씩 관찰하세요.")
        ),
        127 to listOf(
            QuestionVoice("반복적으로 높게 나타난 빈도·동기 신호는 실제 상황과 별개로 읽습니다. 안전한 음주량을 의미하지 않습니다.",
                "낮은 응답만으로 음주가 안전하다거나 의존이 없다고 판단하지 않습니다.",
                "빈도와 동기, 양은 서로 다른 단위이며 낮고 높은 신호를 하나로 합치지 않습니다."),
            QuestionVoice("높게 반복되는 음주 관련 경험은 생활 차질 기록과 별개로 살펴볼 필요가 있습니다.",
                "빈도나 동기 응답이 낮더라도 생활 차질이나 안전 확인을 대신하지 않습니다.",
                "빈도와 조절 경험이 다르게 나타나는지 보되 발생 횟수는 별도 기록으로 읽습니다."),
            QuestionVoice("다음 날 영향이나 차질이 나타난 항목은 실제 일상 안전과 기능을 확인할 단서입니다.",
                "현재 보고된 차질이 적더라도 안전한 음주라는 결론을 만들지 않습니다.",
                "다음 날 몸 상태와 생활 차질은 서로 다른 경험이므로 개별적으로 확인하세요.")
        ),
        128 to listOf(
            QuestionVoice("반복적으로 나타나는 식사 관련 경험은 몸의 신호 및 환경과 관련된 실제 상황을 살펴볼 단서입니다.",
                "낮은 응답만으로 건강 상태나 식사 균형을 확정하지 않습니다.",
                "몸의 신호와 생활 리듬에서 서로 다른 경험이 나타날 수 있습니다."),
            QuestionVoice("감정이나 주변 단서의 높은 응답은 선택 상황을 이해할 단서일 뿐 인과관계는 아닙니다.",
                "이 영역의 빈도가 적다고 다른 식사 관련 부담이 없다고 판단하지 않습니다.",
                "감정과 주변 환경의 영향은 각각 확인하며 몸의 신호를 존중하는 경험과 섞지 않습니다."),
            QuestionVoice("자주 활용되는 자원이 있다면 몸의 신호를 존중하는 일상의 출발점으로 삼아 보세요.",
                "자원 응답이 낮다면 비판보다 필요한 돌봄과 전문가 지원을 고려하세요.",
                "자원마다 활용되는 조건이 다를 수 있습니다. 몸의 신호·감정·환경을 각각 존중하는 방향으로 살펴보세요.")
        ),
        129 to listOf(
            QuestionVoice("반복된 신체·정서 반응은 현재 부담의 단서입니다. 새로운 신체 증상의 원인을 이 결과로 판단하지 않습니다.",
                "보고된 반응 강도가 낮아도 의학적 원인 여부를 배제하지 않습니다.",
                "갑작스러운 반응과 재발 걱정, 일상 차질을 하나의 경험으로 묶지 않습니다."),
            QuestionVoice("감각 해석과 재발 걱정, 회피의 높은 응답이 함께 있더라도 촉발 원인은 확인되지 않습니다.",
                "낮은 응답 영역은 현재 덜 나타난 경험으로만 읽습니다.",
                "몸의 느낌과 그 뒤의 걱정, 참여에 미치는 영향은 별도로 확인해 보세요."),
            QuestionVoice("반복되는 회복 부담과 일정 차질을 정리하고 생활 유지가 어렵다면 전문가의 도움을 고려하세요.",
                "회복 부담이 적게 나타난 조건도 신체 증상에 대한 의료 평가를 대신하지 않습니다.",
                "반응이 지나간 뒤의 피로와 일정 변화는 다른 도움을 필요로 할 수 있습니다.")
        ),
        130 to listOf(
            QuestionVoice("현재 반복되는 반응을 안전과 생활 기능의 관점에서 살피되 경험의 사건 내용은 추정하지 않습니다.",
                "낮은 반응 기록을 외상 경험이 없거나 지원이 필요 없다는 결론으로 읽지 않습니다.",
                "기억·회피·경계 반응은 서로 다르게 나타날 수 있으며 사건의 내용을 설명하지 않습니다."),
            QuestionVoice("현재 반복되는 반응의 부담을 살펴보되 선택한 맥락 밖의 경험을 가정하지 않습니다.",
                "반응이 낮게 나타난 영역이 다른 영역의 부담을 지워 주지는 않습니다.",
                "현재 반응의 차이와 경험 맥락을 분리한 채 살펴보세요."),
            QuestionVoice("기능이나 안전감에 영향을 주는 부담부터 살피고 필요하다면 전문가 지원을 연결하세요.",
                "현재 안전감을 지탱하는 조건을 확인해 볼 수 있으나 이 결과로 사건이나 안전 상태를 판단하지 않습니다.",
                "회복에 도움이 될 조건은 현재 부담과 상황에 따라 다릅니다. 안전이 우선입니다.")
        ),
        131 to listOf(
            QuestionVoice("높게 반복된 기분·활동 변화가 있더라도 지속 기간과 기능 자료 없이 같은 시기의 변화라고 판단하지 않습니다.",
                "낮은 응답이 진단을 배제하지는 않습니다. 관찰된 기간과 생활 영향을 별도로 확인해야 합니다.",
                "기분·활동·수면 욕구가 서로 다른 방향일 수 있습니다. 시기 관계는 별도 정보입니다."),
            QuestionVoice("변화가 반복된 영역을 확인하되 시점·기간·주변 관찰은 각각의 기록을 봅니다.",
                "반복 신호가 낮더라도 정확한 시기와 기간은 응답 강도만으로 알 수 없습니다.",
                "같은 시기에 함께 나타났는지 여부와 각 변화의 반복 경험을 분리해 읽습니다."),
            QuestionVoice("생활 영향과 지속 기간에 우려가 있다면 기록을 정리하고 정신건강 전문가의 평가를 고려하세요.",
                "낮은 응답은 현재 확인된 범주에 한하며 진단 가능성을 판단하지 않습니다.",
                "기간·수면 욕구·생활 변화의 빈칸을 기록하고 확인되지 않은 시점은 추정하지 마세요.")
        ),
        132 to listOf(
            QuestionVoice("반복되는 정서·관계 경험은 지금 필요한 이해와 지원의 단서이지 인격 평가가 아닙니다.",
                "낮은 응답 영역을 다른 관계 능력이나 진단 여부에 대한 결론으로 확대하지 않습니다.",
                "감정 회복과 관계 안정감, 자기 이미지, 행동 조절은 서로 다를 수 있습니다."),
            QuestionVoice("높은 반복 신호가 있는 세부 장면의 의미를 살펴보되 실제 사건이나 인과를 추정하지 않습니다.",
                "낮게 나타난 장면은 그 범위의 응답을 보여줄 뿐 모든 상황을 설명하지 않습니다.",
                "한 영역 안에서도 반대 또는 중간 응답이 있어 단일 특성으로 부르기 어려울 수 있습니다."),
            QuestionVoice("현재 도움이 된다고 느낀 방법을 자신의 안전과 상황에 맞추어 선택하세요.",
                "도움이 되는 방법을 아직 발견하지 못했다면 전문가나 신뢰할 수 있는 사람의 지원을 고려할 수 있습니다.",
                "방법별로 도움이 된다고 느끼는 상황이 다를 수 있습니다. 실제 효과는 별도로 관찰해야 합니다.")
        ),
        133 to listOf(
            QuestionVoice("반복되는 기술 자원은 실제 대화에서 활용할 출발점입니다. 알아차림과 표현을 같은 능력으로 보지는 않습니다.",
                "낮은 기술 응답은 감정이 부족하다는 뜻이 아니라 도움이 필요한 단계를 살필 단서입니다.",
                "감정을 알아차리는 일과 전달하는 일에서 서로 다른 편안함을 느낄 수 있습니다."),
            QuestionVoice("높게 반복된 기술이 다른 기술까지 보장하지 않으므로 명명과 표현을 별도로 읽으세요.",
                "어느 단계의 낮은 응답만으로 표현을 미루는 이유나 실제 상대 반응을 알 수 없습니다.",
                "기술 간 차이가 뚜렷하다면 감정 이해와 직접 표현을 구분해 연습할 단서를 찾을 수 있습니다."),
            QuestionVoice("반복적으로 확인된 기술을 이용하여 자신의 감정과 요청을 구체적으로 말하는 방식을 시도해 볼 수 있습니다.",
                "말로 옮기기 어려운 단계라면 안전한 상황에서 감정 단어를 먼저 찾는 것부터 시작할 수 있습니다.",
                "잘 되는 단계에서 도움을 받아 어려운 단계를 연습하되 상대의 경계를 존중하세요.")
        ),
        134 to listOf(
            QuestionVoice("반복되는 공감 자원은 관점 이해·감정 공유·도움 행동 중 어느 측면인지 구분해 활용하세요.",
                "낮은 응답이 타인을 배려하지 않는 사람이라는 뜻은 아닙니다.",
                "상대를 이해하는 것과 함께 느끼는 것, 실제 도움을 주는 방식은 독립적으로 읽습니다."),
            QuestionVoice("높은 공감 자원과 불편감은 같은 의미가 아닙니다. 경계와 회복 자원도 따로 확인하세요.",
                "불편감이 낮거나 경계 자원이 낮은 것은 서로 반대되는 평가가 아닙니다. 각 의미를 봅니다.",
                "감정 공유와 경계 유지가 서로 다르게 나타나는 상황을 살펴볼 수 있습니다."),
            QuestionVoice("확인된 도움 행동과 회복 자원을 활용할 때 필요한 도움을 묻고 자신의 한계도 표현해 보세요.",
                "도움이나 회복 자원 응답이 낮다면 모든 부담을 혼자 감당하지 않아도 됩니다.",
                "상대에게 필요한 도움과 자신에게 필요한 휴식은 별도로 결정해 보세요.")
        ),
        135 to listOf(
            QuestionVoice("높게 반복된 특성은 정보 처리나 환경 경험의 차이를 살펴볼 단서이며 능력 순위가 아닙니다.",
                "낮은 특성 응답만으로 발달 특성이나 지원 필요를 배제하지 않습니다.",
                "소통·예측·관심·감각의 조합은 사람마다 다르며 결함 목록으로 바꾸어 읽지 않습니다."),
            QuestionVoice("발달 맥락과 현재 기능 영향이 함께 나타나더라도 하나가 다른 하나를 증명하지 않습니다.",
                "낮은 현재 기능 영향과 발달 맥락은 별도의 자기보고이며 진단 여부를 말하지 않습니다.",
                "어린 시절과 여러 환경의 기록, 현재 생활 기능은 각각 구분해 읽어야 합니다."),
            QuestionVoice("반복적으로 확인된 환경 경험에 맞춰 명확한 안내, 예측 가능성 또는 감각 부담 조정을 검토해 보세요.",
                "현재 편안한 환경의 조건을 유지하고 불필요한 변화는 강요하지 마세요.",
                "소통·계획·감각 조건 중 실제 불편을 느끼는 부분에 맞춰 개별적으로 조정하세요.")
        )
    )

    private enum class EvidenceBand { HIGH, LOW, MIDDLE, MIXED }

    private data class RepeatedEvidence(
        val title: String, val high: Int, val low: Int, val middle: Int, val band: EvidenceBand
    )

    private fun questionPersonalInsight(
        route: Int,
        index: Int,
        scoredItems: List<ArchivedAnswerEvidence>,
        answeredItems: List<ArchivedAnswerEvidence>,
        expectedIds: Set<String>,
        insufficientEvidence: Boolean
    ): String? {
        if (route == 122 || answeredItems.isEmpty()) return null
        // Only unique, valid direct items; ambiguous or contradictory copies cannot
        // create extra evidence. No context/safety item is ever scored here.
        val direct = scoredItems.filter { it.questionId in expectedIds }
            .groupBy { it.questionId }.values.mapNotNull { copies ->
                copies.singleOrNull()?.takeIf { item ->
                    val score = item.interpretedScore ?: return@takeIf false
                    score.isFinite() && score in (if (route == 114) -2.0..2.0 else 0.0..4.0)
                }
            }
        if (route == 114) return if (insufficientEvidence) null
            else preferencePersonalInsight(index, direct, expectedIds)
        val voice = questionVoices[route]?.getOrNull(index) ?: return null

        // These report questions explicitly ask about separate single-item measurements
        // or a non-scored context. Do not turn them into a repeated facet or an average.
        if (route == 132 && index == 2) {
            val context = answeredItems.singleOrNull {
                it.questionId == "BPD-25" && it.meaning == DraftSignalMeaning.CONTEXT_ONLY.name
            } ?: return null
            val choices = context.selectedTexts.filter(String::isNotBlank).distinct()
            return when {
                choices.isEmpty() -> null
                choices.any { it.contains("판단하기 어렵") } -> voice.mixed
                choices.any { it.contains("방법은 없다") } -> voice.low
                else -> voice.high
            }
        }
        val independentIds = when (route to index) {
            127 to 2 -> setOf("ALC-10", "ALC-11", "ALC-19", "ALC-20")
            128 to 2 -> setOf("ATE-17", "ATE-18", "ATE-19")
            135 to 1 -> setOf("AUT-15", "AUT-16")
            131 to 2 -> setOf("BIP-13", "BIP-14", "BIP-15", "BIP-24")
            else -> emptySet()
        }
        val independent = direct.filter { it.questionId in independentIds }
        val repeated = direct.filter { it.questionId !in independentIds }
            .groupBy { listOf(it.domain, it.facetId, it.metric.orEmpty(), it.meaning.orEmpty(), it.timeframe) }
            .values.mapNotNull { group ->
                if (group.size < 3) return@mapNotNull null
                val high = group.count { it.interpretedScore!! >= 3.0 }
                val low = group.count { it.interpretedScore!! <= 1.0 }
                val middle = group.size - high - low
                val band = when {
                    high == group.size -> EvidenceBand.HIGH
                    low == group.size -> EvidenceBand.LOW
                    middle == group.size -> EvidenceBand.MIDDLE
                    else -> EvidenceBand.MIXED
                }
                val first = group.first()
                val label = first.facetLabel.ifBlank { first.domain }
                RepeatedEvidence(label, high, low, middle, band)
            }
        if (repeated.isEmpty() && independent.isEmpty()) {
            // Enough direct items overall, but too few per like-kind facet to
            // claim a repeated pattern. Give only the observed separate categories.
            if (direct.size < 3) return null
            val observed = direct.groupBy {
                listOf(it.domain, it.facetId, it.metric.orEmpty(), it.meaning.orEmpty(), it.timeframe)
            }.values.joinToString(" · ") { group ->
                val first = group.first()
                val label = first.facetLabel.ifBlank { first.domain }
                "$label: ${group.joinToString("/") { formatMeasure(it.interpretedScore!!) }}"
            }
            return "개별 범주: $observed. 같은 기준의 반복 근거가 부족하여 이 질문의 개인적 패턴은 판단하지 않습니다."
        }
        // Legacy and sparse records have no new broad interpretation. Existing
        // direct-item context answers remain available independently.
        if (insufficientEvidence && independent.isEmpty()) return null
        val repeatedText = repeated.joinToString(" · ") { evidence ->
            val label = when (evidence.band) {
                EvidenceBand.HIGH -> "높은 범주 반복"
                EvidenceBand.LOW -> "낮은 범주 반복"
                EvidenceBand.MIDDLE -> "중간 범주 반복"
                EvidenceBand.MIXED -> "여러 범주 포함"
            }
            "${evidence.title}($label: 높음 ${evidence.high}, 중간 ${evidence.middle}, 낮음 ${evidence.low})"
        }
        // Single items retain their own units: only name the recorded item and its
        // category, without comparing or aggregating the numeric values.
        val independentText = independent.joinToString(" · ") { item ->
            val label = when (item.questionId) {
                "ALC-10" -> "다음 날 피로·집중"
                "ALC-11" -> "약속·업무·관계 차질"
                "ALC-19" -> "다음 날 회복"
                "ALC-20" -> "맡은 일·약속 차질"
                "ATE-17" -> "몸의 신호 인식"
                "ATE-18" -> "음식 외 감정 대처"
                "ATE-19" -> "몸의 신호 존중"
                "AUT-15" -> "어린 시절 특성"
                "AUT-16" -> "여러 환경의 특성"
                "BIP-13" -> "지속 기간"
                "BIP-14" -> "주변 관찰 횟수"
                "BIP-15" -> "생활 영향"
                "BIP-24" -> "주변 관찰 기간"
                else -> item.facetLabel.ifBlank { item.domain }
            }
            "$label(기록 범주 ${formatMeasure(item.interpretedScore!!)})"
        }
        // Distinct ordinal units never vote on a shared band; their existing exact
        // category explanations are retained. Only repeated like-kind groups do.
        val interpretation = when {
            repeated.isEmpty() || independent.isNotEmpty() -> voice.mixed
            repeated.all { it.band == EvidenceBand.HIGH } -> voice.high
            repeated.all { it.band == EvidenceBand.LOW } -> voice.low
            repeated.all { it.band == EvidenceBand.MIDDLE } ->
                "${repeated.map { it.title }.distinct().joinToString("·")}의 반복 근거는 중간 범주에 모여 있습니다. 이 반복 근거 안에서 높고 낮은 신호가 서로 상쇄된 경우는 아니며, 평균만으로 상황에 따른 차이를 추정하지 않습니다."
            else -> voice.mixed
        }
        val partial = if (direct.size < expectedIds.size)
            " 모든 연결 문항의 점수화 자료가 확인된 것은 아닙니다." else ""
        return listOfNotNull(
            interpretation,
            repeatedText.takeIf { it.isNotBlank() }?.let { "확인된 반복 신호: $it." },
            independentText.takeIf { it.isNotBlank() }?.let { "개별 범주: $it. 서로 합산하지 않습니다." }
        ).joinToString("\n") + partial
    }

    private fun preferencePersonalInsight(
        index: Int,
        items: List<ArchivedAnswerEvidence>,
        expectedIds: Set<String>
    ): String? {
        val axes = items.filter { it.meaning == "PREFERENCE" }
            .groupBy { it.domain }.toSortedMap().filterValues { it.size >= 3 }
        val centered = mutableListOf<String>()
        val opposed = mutableListOf<String>()
        val oneWithNeutral = mutableListOf<String>()
        val repeated = mutableListOf<String>()
        val summaries = axes.map { (axis, values) ->
            val positive = values.count { it.interpretedScore!! > 0.0 }
            val negative = values.count { it.interpretedScore!! < 0.0 }
            val neutral = values.size - positive - negative
            val direction = when {
                neutral == values.size -> {
                    centered.add(axis)
                    "중간 선택만"
                }
                positive > 0 && negative > 0 -> {
                    opposed.add(axis)
                    "양방향 선택 포함"
                }
                neutral > 0 -> {
                    oneWithNeutral.add(axis)
                    "한 방향과 중간 선택"
                }
                else -> {
                    repeated.add(axis)
                    if (positive > 0) "한쪽(+) 방향 반복" else "반대(-) 방향 반복"
                }
            }
            "$axis: $direction($positive / $neutral / $negative)"
        }
        if (summaries.isEmpty()) return null
        val distribution = listOfNotNull(
            centered.takeIf { it.isNotEmpty() }?.let { "${it.joinToString("·")} 축은 중간 선택으로만 이루어졌습니다." },
            opposed.takeIf { it.isNotEmpty() }?.let { "${it.joinToString("·")} 축에는 서로 반대되는 방향이 함께 나타납니다." },
            oneWithNeutral.takeIf { it.isNotEmpty() }?.let { "${it.joinToString("·")} 축에는 한쪽 방향과 중간 선택이 있습니다." },
            repeated.takeIf { it.isNotEmpty() }?.let { "${it.joinToString("·")} 축의 선택 방향은 각각 일치합니다." }
        ).joinToString(" ")
        val interpretation = when (index) {
            0 -> "중간 선택과 서로 반대인 선택은 같은 평균 위치를 만들 수 있지만 서로 다른 분포입니다."
            1 -> "서로 다른 선호가 같은 축에 나타난 경우에도 실제 상황이 선택을 바꿨는지까지는 알 수 없습니다."
            else -> if (centered.isNotEmpty() || opposed.isNotEmpty() || oneWithNeutral.isNotEmpty())
                "한 방향으로 고정하기 어려운 축은 실제로 편안한 대화·계획 조건을 따로 관찰해 보세요."
            else "반복된 선택 방향이 잘 작동하는 대화·계획 조건을 찾아보되 상대에게 같은 선호를 요구하지 마세요."
        }
        val coverage = if (items.size < expectedIds.size) " 확인된 문항 범위에 한정합니다." else ""
        return "$distribution $interpretation\n축별 선택 방향(+ / 중간 / -): ${summaries.joinToString(" · ")}.$coverage"
    }

    private fun personalProfile(
        record: ArchivedAssessmentReport,
        measures: List<ProfessionalReportMeasure>,
        scoredItems: List<ArchivedAnswerEvidence>,
        answeredItems: List<ArchivedAnswerEvidence>
    ): String {
        if (measures.isEmpty()) return "현재 저장된 결과에서 이 질문에 답할 수 있는 측정값을 확인하지 못했습니다. 근거가 없는 개인 특성은 추정하지 않습니다."
        val base = when (record.route) {
            114 -> "네 선호 축은 서로 다른 방향과 강도로 조합됩니다. 각 축의 위치는 아래 양극 스펙트럼에서 확인할 수 있으며, 한 축만으로 전체 성향을 설명하지 않습니다."
            115, 116 -> "각 영역은 서로 다른 실행 과정 또는 대인 행동 주제를 나타냅니다. 아래 수치와 척도 범위 대비 비율은 영역별로 읽으며, 하나의 종합 점수로 합치지 않습니다."
            else -> "아래 결과는 같은 측정 의미와 척도 안에서 해석할 수 있는 영역별 응답 요약입니다. 서로 다른 기준은 분리해 읽고, 확인되지 않은 생활 경험까지 추정하지 않습니다."
        }
        val distribution = responseDistributionSummary(scoredItems)
        val contextDetail = selectedContextDetail(record.route, 0, answeredItems)
        return listOfNotNull(
            base,
            distribution?.let { "이번 기록의 응답 분포에서는 $it" },
            contextDetail
        ).joinToString(" ")
    }

    private fun personalQuestionSummary(
        record: ArchivedAssessmentReport,
        measures: List<ProfessionalReportMeasure>,
        scoredItems: List<ArchivedAnswerEvidence>,
        answeredItems: List<ArchivedAnswerEvidence>
    ): String {
        val introduction = when (record.route) {
            114 -> "네 선호 축은 서로 다른 차원이므로 각 축의 위치와 응답 분포를 따로 읽습니다."
            115, 116 -> "각 실행·대인 행동 영역은 별도 측정값으로 확인하며 하나의 종합 점수로 환산하지 않습니다."
            122 -> "관계 불안과 친밀감 회피는 서로 독립된 두 축으로 확인합니다."
            else -> "질문에 연결된 측정 영역별 결과를 해당 척도와 기간 안에서 나누어 읽습니다."
        }
        val readings = measures.joinToString(" · ") { "${it.title}: ${it.value}" }
        val distribution = responseDistributionSummary(scoredItems)
        val context = selectedContextDetail(record.route, 1, answeredItems)
        return listOfNotNull(
            introduction,
            readings.takeIf { it.isNotBlank() }?.let { "이번 질문의 영역별 결과는 $it 입니다." },
            distribution?.let { "응답 분포는 $it" },
            context
        ).joinToString(" ")
    }

    private fun personalContrast(
        record: ArchivedAssessmentReport,
        measures: List<ProfessionalReportMeasure>,
        expectedIds: Set<String>
    ): String {
        if (record.route == 114) {
            if (record.answerEvidence.isEmpty()) {
                return "네 축은 서로 다른 선호 차원이므로 축 사이의 높낮이를 순위처럼 비교하지 않습니다. 이전 보관 기록에는 문항별 선택 분포가 없어 같은 축 안의 응답 분포를 재구성할 수 없습니다."
            }
            val distributions = record.answerEvidence.filter {
                it.questionId in expectedIds && it.interpretedScore != null
            }.groupBy { it.domain }.toSortedMap().mapNotNull { (axis, items) ->
                val values = items.mapNotNull { it.interpretedScore }
                if (values.size < 3) return@mapNotNull null
                val positive = values.count { it > 0.0 }
                val neutral = values.count { it == 0.0 }
                val negative = values.count { it < 0.0 }
                "$axis: 한쪽 방향 ${positive}개 · 중간 선택 ${neutral}개 · 반대 방향 ${negative}개"
            }
            return if (distributions.isEmpty()) {
                "질문에 연결된 축별 응답 분포가 충분하지 않습니다. 축 사이의 높낮이를 순위처럼 비교하거나 상황별 원인을 추정하지 않습니다."
            } else {
                distributions.joinToString(" / ") +
                    ". 이는 문항별 선택 방향의 분포이며, 어떤 상황이 선택을 바꾸었는지 또는 실제 성향이 시간에 따라 변했는지를 입증하지는 않습니다."
            }
        }
        if (record.route == 122) {
            val readings = measures.joinToString(" · ") { "${it.title}: ${it.value}" }
            val result = readings.takeIf { it.isNotBlank() }
                ?.let { "이번 질문에 연결된 두 축의 응답은 $it 입니다. " }.orEmpty()
            return "${result}관계 불안과 친밀감 회피는 독립된 두 축으로 나란히 확인합니다. 한 축을 다른 축에서 빼거나 합산하지 않으며, 두 결과만으로 실제 관계에서의 사건이나 상대 반응을 추정하지 않습니다."
        }
        if (record.route == 115 || record.route == 116) {
            val readings = measures.joinToString(" · ") { "${it.title}: ${it.value}" }
            val result = readings.takeIf { it.isNotBlank() }
                ?.let { "이번 질문에 연결된 영역별 응답은 $it 입니다. " }.orEmpty()
            return "${result}각 영역은 같은 0–4 자체 응답 척도로 나란히 볼 수 있지만 서로 다른 행동 주제와 실행 과정을 측정합니다. 상대적인 응답 위치만 확인하고, 가장 큰 문제·능력 순위·하나의 종합 점수로 환산하지 않습니다."
        }
        if (record.answerEvidence.isNotEmpty()) {
            val temporalContext = if (record.route == 131)
                selectedContextDetail(record.route, 1, record.answerEvidence) else null
            // Stress Q2 shows recovery resources beside burden measures, but never ranks them in the burden comparison.
            val comparisonCandidates = if (record.route == 124) {
                measures.filter {
                    it.comparisonKey?.contains(DraftSignalMeaning.SYMPTOM_EXPERIENCE.name) == true
                }
            } else measures
            val comparable = comparisonCandidates.filter { it.comparisonKey != null && it.numericValue != null }
                .groupBy { it.comparisonKey }.filterValues { it.size >= 2 }
            val comparison = if (comparable.isEmpty()) {
                "질문에 직접 연결된 응답 중 동일한 metric·meaning·기간을 공유하는 영역이 두 곳 이상 확인되지 않았습니다. 다른 척도를 섞어 비교하지 않습니다."
            } else {
                comparable.entries.joinToString(" · ") { (key, group) ->
                    val high = group.maxByOrNull { it.numericValue!! }!!
                    val low = group.minByOrNull { it.numericValue!! }!!
                    val gap = high.numericValue!! - low.numericValue!!
                    if (gap < 0.000001) {
                        val tiedTitles = group.map { it.title }.distinct()
                        "같은 '$key' 기준에서 ${tiedTitles.joinToString(" · ")}은 모두 같은 값입니다"
                    } else {
                        "같은 '$key' 기준에서 ${high.title} ${formatMeasure(high.numericValue!!)}, ${low.title} ${formatMeasure(low.numericValue!!)} (차이 ${formatMeasure(gap)})"
                    }
                } + ". 각 비교는 질문에 지정된 문항의 직접 응답만 사용합니다."
            }
            val occurrenceMeasures = if (record.route == 127) measures.filter {
                it.evidenceIds.any { id -> id in setOf("ALC-11", "ALC-20") }
            } else emptyList()
            val occurrenceSummary = occurrenceMeasures.takeIf { it.isNotEmpty() }?.joinToString(" · ") {
                "${it.title}: ${it.value}"
            }?.let {
                "생활 차질 발생 횟수는 ${it}로 각각 따로 확인합니다. 두 항목은 서로 합산하거나 음주 빈도·수량과 같은 지표로 취급하지 않습니다."
            }
            val bipolarMeasures = if (record.route == 131) measures.filter {
                it.evidenceIds.any { id -> id in setOf("BIP-13", "BIP-14", "BIP-15", "BIP-24") }
            } else emptyList()
            val bipolarSummary = bipolarMeasures.takeIf { it.isNotEmpty() }?.joinToString(" · ") {
                "${it.title}: ${it.value}"
            }?.let {
                "지속 기간·주변 관찰·생활 영향은 서로 다른 단위이므로 각각 별도로 확인합니다: $it. 이 값들을 하나의 점수나 순위로 합치지 않습니다."
            }
            val autismContext = if (record.route == 135) measures.filter {
                it.evidenceIds.any { id -> id in setOf("AUT-15", "AUT-16") }
            } else emptyList()
            val autismSummary = autismContext.takeIf { it.isNotEmpty() }?.joinToString(" · ") {
                "${it.title}: ${it.value}"
            }?.let {
                "발달 시기와 여러 환경에서의 반복 여부는 별도 자기보고로 확인합니다: $it. 회상 응답만으로 발달 이력이나 진단을 확정하지 않습니다."
            }
            return listOfNotNull(temporalContext, comparison, occurrenceSummary, bipolarSummary, autismSummary).joinToString(" ")
        }
        val hasStoredIds = record.sections.any { it.evidenceIds.isNotEmpty() }
        val grouped = record.sections.mapNotNull { section ->
            if (section.answered < 3) return@mapNotNull null
            if (hasStoredIds && expectedIds.isNotEmpty() && section.evidenceIds.none { it in expectedIds }) return@mapNotNull null
            val descriptor = section.commonLines.firstOrNull()?.split(" · ", limit = 2)
                ?.takeIf { it.size == 2 } ?: return@mapNotNull null
            val continuous = reportSectionSignal(record, section)
            val ordinal = reportOrdinalSectionSignal(record, section)
            when {
                continuous != null -> Triple(descriptor.joinToString(" · "), section.title.substringBefore(" · "), continuous)
                ordinal != null -> Triple(descriptor.joinToString(" · "), section.title.substringBefore(" · "), ordinal.toDouble())
                else -> null
            }
        }.groupBy { it.first }
        val comparableGroups = grouped.values.filter { it.size >= 2 }
        if (comparableGroups.isNotEmpty()) {
            return comparableGroups.joinToString(" · ") { group ->
                val high = group.maxByOrNull { it.third }!!
                val low = group.minByOrNull { it.third }!!
                val gap = high.third - low.third
                val metric = group.first().first
                if (gap < 0.000001) {
                    "같은 '$metric' 기준의 비교 영역은 동일한 값입니다."
                } else {
                    "같은 '$metric' 기준에서 ${high.second} ${formatMeasure(high.third)}, ${low.second} ${formatMeasure(low.third)} (차이 ${formatMeasure(gap)})"
                }
            } + ". 각 비교는 해당 metric·meaning 안에서만 해석하며 다른 척도 간 순위를 만들지 않습니다."
        }
        if (record.route == 115 || record.route == 116) {
            return "각 영역은 0–4 자체 응답 척도로 표시되지만 서로 다른 행동 주제를 측정합니다. 나란히 살펴볼 수는 있어도 하나의 총점·위험도·능력 순위로 환산하지 않습니다."
        }
        return if (measures.size >= 2)
            "현재 저장된 결과에는 여러 영역이 있지만, 같은 metric과 해석 의미를 공유하는 비교 집단을 확인하지 못했습니다. 서로 다른 척도를 섞은 차트나 순위는 만들지 않았습니다."
        else
            "현재 저장된 근거만으로는 같은 척도 안의 본인 비교를 구성하기 어렵습니다. 비교가 불가능한 부분을 임의의 수치로 채우지 않습니다."
    }

    private fun questionScopedMeasures(
        record: ArchivedAssessmentReport,
        expectedIds: Set<String>
    ): List<ProfessionalReportMeasure> {
        val direct = record.answerEvidence.filter {
            it.questionId in expectedIds && it.interpretedScore != null && !it.safetyConcern &&
                it.meaning !in setOf(DraftSignalMeaning.CONTEXT_ONLY.name, DraftSignalMeaning.SAFETY_CHECK.name)
        }
        if (direct.isEmpty()) return emptyList()
        val grouped = direct.groupBy { listOf(it.domain, it.facetId, it.metric.orEmpty(), it.meaning.orEmpty(), it.timeframe) }
        val ordinalRoutes = setOf(118, 119, 120, 121, 123, 125, 126, 127, 128, 129, 130, Theme2Routes.BPD_TEST)
        val aggregated = grouped.values.mapNotNull { items ->
            val scores = items.mapNotNull { it.interpretedScore }
            if (scores.size < 3) return@mapNotNull null
            val first = items.first()
            val metric = first.metric.orEmpty()
            val meaning = first.meaning.orEmpty()
            val comparisonKey = "$metric · $meaning · ${first.timeframe}"
            val evidenceIds = items.map { it.questionId }.distinct().sorted()
            val title = first.facetLabel.ifBlank { first.domain }
            if (record.route in ordinalRoutes && scores.all { it in 0.0..4.0 && it % 1.0 == 0.0 }) {
                val ordered = scores.sorted()
                val median = ordered[(ordered.size - 1) / 2].toInt()
                ProfessionalReportMeasure(
                    title = title,
                    value = "중앙 범주 $median / 4",
                    detail = "$metric · $meaning · 순서형 범주, 범주 간 간격은 동일하지 않음 · 직접 응답 ${scores.size}개",
                    kind = ProfessionalMeasureKind.ORDINAL,
                    ordinal = median,
                    evidenceIds = evidenceIds,
                    comparisonKey = comparisonKey,
                    numericValue = median.toDouble()
                )
            } else {
                val mean = scores.average()
                val percent = (mean / 4.0 * 100.0).roundToInt()
                ProfessionalReportMeasure(
                    title = title,
                    value = "${String.format(Locale.US, "%.2f", mean)} / 4 · $percent%",
                    detail = "$metric · $meaning · 자체 척도 범위 대비, 인구 백분위 아님 · 직접 응답 ${scores.size}개",
                    fraction = (mean / 4.0).toFloat(),
                    evidenceIds = evidenceIds,
                    comparisonKey = comparisonKey,
                    numericValue = mean
                )
            }
        }
        val separateAlcoholCounts = if (record.route == 127 &&
            expectedIds.containsAll(setOf("ALC-11", "ALC-20"))
        ) {
            direct.filter { it.questionId in setOf("ALC-11", "ALC-20") }.mapNotNull { item ->
                val score = item.interpretedScore ?: return@mapNotNull null
                val title = when (item.questionId) {
                    "ALC-11" -> "생활 차질: 약속·업무·관계"
                    "ALC-20" -> "생활 차질: 맡은 일·약속 수행"
                    else -> return@mapNotNull null
                }
                val selected = item.selectedTexts.firstOrNull()?.takeIf(String::isNotBlank)
                ProfessionalReportMeasure(
                    title = title,
                    value = selected?.let { "응답 범주: $it" } ?: "응답 범주 ${score.toInt()} / 4",
                    detail = "OCCURRENCE_COUNT · ${item.meaning} · ${item.timeframe} · 개별 발생 항목이며 음주 빈도·양과 합산하지 않음",
                    kind = ProfessionalMeasureKind.ORDINAL,
                    ordinal = score.toInt(),
                    evidenceIds = listOf(item.questionId),
                    comparisonKey = null,
                    numericValue = null
                )
            }
        } else emptyList()
        val separateAlcoholNextDayItems = if (record.route == 127 &&
            expectedIds.containsAll(setOf("ALC-10", "ALC-19"))
        ) {
            val labels = mapOf(
                "ALC-10" to "다음 날 피로·몸 상태·집중 영향",
                "ALC-19" to "다음 날 회복에 더 시간이 필요했던 경험"
            )
            direct.filter { it.questionId in labels.keys && it.questionId in expectedIds }.mapNotNull { item ->
                val score = item.interpretedScore ?: return@mapNotNull null
                val title = labels[item.questionId] ?: return@mapNotNull null
                val selected = item.selectedTexts.firstOrNull()?.takeIf(String::isNotBlank)
                ProfessionalReportMeasure(
                    title = title,
                    value = selected?.let { "응답 범주: $it" } ?: "응답 범주 ${score.toInt()} / 4",
                    detail = "${item.metric} · ${item.meaning} · ${item.timeframe} · 단일 문항의 다음 날 경험 빈도이며 다른 생활 영향 지표와 합산하지 않음",
                    kind = ProfessionalMeasureKind.ORDINAL,
                    ordinal = score.toInt(),
                    evidenceIds = listOf(item.questionId),
                    comparisonKey = null,
                    numericValue = null
                )
            }
        } else emptyList()
        val separateBipolarItems = if (record.route == 131) {
            val labels = mapOf(
                "BIP-13" to "가장 긴 변화 지속 기간",
                "BIP-14" to "주변에서 알아차린 횟수",
                "BIP-15" to "생활 영향 범주",
                "BIP-24" to "주변에서 알아차린 상태의 지속 기간"
            )
            direct.filter { it.questionId in labels.keys && it.questionId in expectedIds }.mapNotNull { item ->
                val score = item.interpretedScore ?: return@mapNotNull null
                val title = labels[item.questionId] ?: return@mapNotNull null
                val selected = item.selectedTexts.firstOrNull()?.takeIf(String::isNotBlank)
                ProfessionalReportMeasure(
                    title = title,
                    value = selected?.let { "응답 범주: $it" } ?: "응답 범주 ${score.toInt()} / 4",
                    detail = "${item.metric} · ${item.meaning} · ${item.timeframe} · 단일 문항의 별도 지표이며 평균·순위로 합치지 않음",
                    kind = ProfessionalMeasureKind.ORDINAL,
                    ordinal = score.toInt(),
                    evidenceIds = listOf(item.questionId),
                    comparisonKey = null,
                    numericValue = null
                )
            }
        } else emptyList()
        val separateOcdDailyTimeItem = if (record.route == 120 && expectedIds.contains("OCD-13")) {
            record.answerEvidence.firstOrNull {
                it.questionId == "OCD-13" && !it.safetyConcern &&
                    it.meaning !in setOf(DraftSignalMeaning.CONTEXT_ONLY.name, DraftSignalMeaning.SAFETY_CHECK.name)
            }?.let { item ->
                val score = item.interpretedScore
                val selected = item.selectedTexts.firstOrNull()?.takeIf(String::isNotBlank)
                listOf(
                    ProfessionalReportMeasure(
                        title = "하루 중 반복 사고·행동에 쓰인 시간",
                        value = selected?.let { "응답 범주: $it" }
                            ?: score?.let { "응답 범주 ${it.toInt()} / 4" }
                            ?: "응답 범주 확인 불가",
                        detail = "DURATION · ${item.meaning} · ${item.timeframe} · 하루 시간 부담이며 생활 영향 점수나 임상적 중증도와 별개",
                        kind = ProfessionalMeasureKind.ORDINAL,
                        ordinal = score?.toInt(),
                        evidenceIds = listOf(item.questionId),
                        comparisonKey = null,
                        numericValue = null
                    )
                )
            } ?: emptyList()
        } else emptyList()
        val separateAutismContext = if (record.route == 135) {
            val labels = mapOf(
                "AUT-15" to "어린 시절부터 이어진 특성",
                "AUT-16" to "여러 생활 환경에서 반복된 특성"
            )
            direct.filter { it.questionId in labels.keys && it.questionId in expectedIds }.mapNotNull { item ->
                val score = item.interpretedScore ?: return@mapNotNull null
                val title = labels[item.questionId] ?: return@mapNotNull null
                val selected = item.selectedTexts.firstOrNull()?.takeIf(String::isNotBlank)
                ProfessionalReportMeasure(
                    title = title,
                    value = selected?.let { "응답 범주: $it" } ?: "응답 범주 ${score.toInt()} / 4",
                    detail = "AGREEMENT · PATTERN_ENDORSEMENT · ${item.timeframe} · 단일 발달 맥락 응답이며 진단 근거로 단독 사용하지 않음",
                    kind = ProfessionalMeasureKind.ORDINAL,
                    ordinal = score.toInt(),
                    evidenceIds = listOf(item.questionId),
                    comparisonKey = null,
                    numericValue = null
                )
            }
        } else emptyList()
        return aggregated + separateAlcoholCounts + separateAlcoholNextDayItems + separateBipolarItems + separateOcdDailyTimeItem + separateAutismContext
    }

    private fun comparisonMeasures(
        record: ArchivedAssessmentReport,
        measures: List<ProfessionalReportMeasure>,
        expectedIds: Set<String>
    ): List<ProfessionalReportMeasure> {
        if (record.route in setOf(114, 115, 116, 122, 124, 135)) return measures
        if (record.answerEvidence.isNotEmpty()) {
            val comparableKeys = measures.filter { it.comparisonKey != null && it.numericValue != null }
                .groupBy { it.comparisonKey }.filterValues { it.size >= 2 }.keys
            val separateOccurrenceIds = when (record.route) {
                127 -> setOf("ALC-11", "ALC-20")
                131 -> setOf("BIP-13", "BIP-14", "BIP-15", "BIP-24")
                135 -> setOf("AUT-15", "AUT-16")
                else -> emptySet()
            }
            return measures.filter {
                it.comparisonKey in comparableKeys || it.evidenceIds.any { id -> id in separateOccurrenceIds }
            }
        }
        val hasStoredIds = record.sections.any { it.evidenceIds.isNotEmpty() }
        val grouped = record.sections.mapNotNull { section ->
            if (section.answered < 3) return@mapNotNull null
            if (hasStoredIds && expectedIds.isNotEmpty() && section.evidenceIds.none { it in expectedIds }) return@mapNotNull null
            val descriptor = section.commonLines.firstOrNull()?.split(" · ", limit = 2)
                ?.takeIf { it.size == 2 } ?: return@mapNotNull null
            val value = reportSectionSignal(record, section)
                ?: reportOrdinalSectionSignal(record, section)?.toDouble()
                ?: return@mapNotNull null
            Triple(descriptor.joinToString(" · "), section.title.substringBefore(" · "), value)
        }.groupBy { it.first }
        val labels = grouped.values.filter { it.size >= 2 }.flatten().map { it.second }.toSet()
        if (labels.isNotEmpty()) return measures.filter { it.title in labels }
        return if (record.route in setOf(114, 115, 116, 122)) measures else emptyList()
    }

    private fun eatingResourceAnswer(
        answeredItems: List<ArchivedAnswerEvidence>,
        focus: String
    ): String {
        val labels = mapOf(
            "ATE-17" to "배고픔·포만감 신호 알아차림",
            "ATE-18" to "음식 외 방법으로 감정 다루기",
            "ATE-19" to "주변 권유와 무관하게 몸의 신호에 맞춰 먹기"
        )
        val rows = labels.mapNotNull { (id, label) ->
            val item = answeredItems.firstOrNull { it.questionId == id } ?: return@mapNotNull null
            val choice = item.selectedTexts.filter(String::isNotBlank).distinct().joinToString("·")
            if (choice.isBlank()) null else "$label: $choice"
        }
        val detail = if (rows.isEmpty()) {
            "자원 관련 응답은 기록되어 있지만 선택 범주를 확인할 수 없어 구체적인 응답 내용은 해석하지 않습니다."
        } else {
            "이번 기록에서 확인되는 자원 단서는 ${rows.joinToString(" / ")}입니다."
        }
        return "$detail 세 항목은 서로 다른 자원 측면을 각각 한 문항으로 확인하므로 평균·순위·하나의 자원 점수로 합치지 않습니다. $focus 실제 생활에서 도움이 되는 정도는 개인의 경험과 환경에 따라 달라질 수 있습니다."
    }

    private fun ocdDailyTimeAnswer(
        answeredItems: List<ArchivedAnswerEvidence>,
        focus: String
    ): String {
        val item = answeredItems.firstOrNull { it.questionId == "OCD-13" }
            ?: return focus
        val selected = item.selectedTexts.firstOrNull()?.takeIf(String::isNotBlank)
        val detail = when {
            selected == null -> "하루 중 반복 사고·행동이 차지한 시간 범주는 현재 기록에서 확인할 수 없습니다."
            selected.contains("모르") || selected.contains("판단하기 어렵") ->
                "하루 중 반복 사고·행동이 차지한 시간은 판단하기 어렵다고 선택했습니다."
            else -> "하루 중 반복 사고·행동이 차지한 시간은 '$selected' 범주로 기록되어 있습니다."
        }
        return "$detail 이 항목은 하루 시간 부담을 나타내며, 생활 영향 점수와 합산하거나 진단적 중증도로 해석하지 않습니다. $focus"
    }

    private fun recoveryMethodAnswer(
        answeredItems: List<ArchivedAnswerEvidence>,
        focus: String
    ): String {
        val item = answeredItems.firstOrNull { it.questionId == "BPD-25" } ?: return focus
        val choices = item.selectedTexts.map(String::trim).filter(String::isNotBlank).distinct()
        val detail = when {
            "판단하기 어렵다" in choices ->
                "현재 어떤 방법이 도움이 되는지 판단하기 어렵다고 선택했습니다."
            "현재 도움이 된다고 느끼는 방법은 없다" in choices ->
                "현재 도움이 된다고 느끼는 방법은 없다고 선택했습니다."
            choices.isNotEmpty() ->
                "도움이 된다고 느끼는 방법으로 ${choices.joinToString("·")}을 선택했습니다."
            else ->
                "회복 방법에 관한 선택 내용은 이전 기록에 보존되지 않아 구체적으로 확인할 수 없습니다."
        }
        return "$detail 이는 현재 도움이 된다고 느끼는 방식에 관한 자기보고이며, 실제 효과나 모든 상황에서의 유용성을 입증하지는 않습니다. $focus"
    }

    private fun selectedContextDetail(
        route: Int,
        questionIndex: Int,
        items: List<ArchivedAnswerEvidence>
    ): String? {
        val id = when (route to questionIndex) {
            127 to 0 -> "ALC-04"
            127 to 1 -> "ALC-07"
            131 to 1 -> "BIP-17"
            131 to 2 -> "BIP-16"
            else -> return null
        }
        val item = items.firstOrNull {
            it.questionId == id && it.meaning == DraftSignalMeaning.CONTEXT_ONLY.name
        } ?: return null
        val choices = item.selectedTexts.map(String::trim).filter(String::isNotBlank).distinct()
        if (choices.isEmpty()) return null
        return when (id) {
            "ALC-04" -> when {
                "판단하기 어려움" in choices ->
                    "음주가 주로 나타나는 상황은 판단하기 어렵다고 선택했습니다."
                choices == listOf("해당 없음") ->
                    "특정한 음주 상황을 고르지 않았습니다."
                else -> {
                    val selected = choices.filterNot { it == "해당 없음" || it == "판단하기 어려움" }
                    if (selected.isEmpty()) null
                    else "함께 선택한 음주 상황은 ${selected.joinToString("·")}입니다. 이는 상황에 관한 자기보고이며 음주의 원인을 확정하지 않습니다."
                }
            }
            "ALC-07" -> "음주를 줄이거나 쉬려는 시도에 관해 '${choices.joinToString("·")}'을 선택했습니다. 이는 시도와 지속 여부에 대한 자기보고이며 조절 능력이나 진단을 단정하지 않습니다."
            "BIP-17" -> when {
                choices.any { it.contains("같은 시기에 함께") } ->
                    "기분·에너지 변화가 같은 시기에 함께 나타났다고 선택했습니다. 이는 시기 관계에 관한 회상이며 각 변화의 시작·종료 시점을 확정하지 않습니다."
                choices.any { it.contains("서로 다른 시기") } ->
                    "각 변화가 서로 다른 시기에 나타났다고 선택했습니다. 이는 시기 관계에 관한 회상이며 각 변화의 시작·종료 시점을 확정하지 않습니다."
                choices.any { it.contains("기억하기 어렵다") } ->
                    "변화가 나타난 시기의 관계는 기억하기 어렵다고 선택했습니다. 확인되지 않은 동시 발생이나 기간을 추정하지 않습니다."
                else -> null
            }
            "BIP-16" -> when {
                choices.any { it.contains("별도의 기분·에너지 저하 시기는 없었다") } ->
                    "상승 변화와는 별도로 기분·에너지가 낮아진 시기는 없었다고 선택했습니다. 이는 해당 맥락에 관한 자기보고이며 다른 변화의 원인이나 순서를 뜻하지 않습니다."
                choices.any { it.contains("그런 시기가 있었다") } ->
                    "상승 변화와는 별도로 기분·에너지가 낮아진 시기가 있었다고 선택했습니다. 두 변화의 순서·원인·진단을 이 선택만으로 추정하지 않습니다."
                choices.any { it.contains("잘 모르겠다") } ->
                    "별도의 기분·에너지 저하 시기가 있었는지는 잘 모르겠다고 선택했습니다. 불확실한 내용을 사실로 채우지 않습니다."
                else -> null
            }
            else -> null
        }
    }

    private fun personalApplication(
        record: ArchivedAssessmentReport,
        focus: String,
        measures: List<ProfessionalReportMeasure>,
        scoredItems: List<ArchivedAnswerEvidence>,
        answeredItems: List<ArchivedAnswerEvidence>
    ): String {
        val evidence = when (record.route) {
            114 -> measures.joinToString(" · ") { "${it.title}: ${it.value}" }
                .ifBlank { "네 선호 축" } +
                " — 서로 다른 축은 순위로 합치지 않고 각각의 선호로 살펴봅니다."
            122 -> measures.joinToString(" · ") { "${it.title}: ${it.value}" }
                .ifBlank { "관계 불안과 친밀감 회피" } +
                " — 두 축은 독립적으로 읽고 하나의 유형이나 점수로 합치지 않습니다."
            127 -> measures.joinToString(" · ") { "${it.title}: ${it.value}" }
                .ifBlank { "다음 날 회복과 생활 영향에 관한 개별 응답을 확인하지 못했습니다." } +
                " — 다음 날 경험 빈도와 생활 차질 발생 횟수는 서로 다른 단위이므로 합산하지 않습니다."
            else -> responseDistributionSummary(scoredItems)
                ?: measures.map { it.title }.distinct().joinToString(" · ")
                    .ifBlank { "현재 확인 가능한 응답 근거" }
        }
        val context = responseContextSummary(scoredItems)
        val selectedContext = if (record.route == 122 && !record.selectedContext.isNullOrBlank()) {
            "살펴볼 관계 맥락은 '${record.selectedContext}'로 선택되어 있습니다. 이는 검토할 상황 범위이며 실제 관계 상태나 상대의 반응을 확인한 자료는 아닙니다."
        } else selectedContextDetail(record.route, 2, answeredItems)
        val caveat = if (record.route in setOf(118, 119, 120, 121, 129, 130, 131, 132, 135))
            " 증상·발달 특성 관련 자기보고이므로 진단이나 치료 처방으로 해석하지 않습니다."
        else
            " 이는 결과를 생활에 적용하기 위한 일반적 점검 방향이며 효과를 보장하지 않습니다."
        return listOfNotNull(evidence, context, selectedContext, focus + caveat).joinToString(" ")
    }

    private fun limitedEvidenceAnswer(
        scoredItems: List<ArchivedAnswerEvidence>,
        contextCount: Int,
        safetyCount: Int,
        measuresUnavailable: Boolean
    ): String {
        val facets = scoredItems.map { it.facetLabel }.filter { it.isNotBlank() }.distinct()
        val scoreNote = when {
            scoredItems.isEmpty() -> "직접 점수화된 응답은 확인되지 않았으며, 이 질문의 점수화 근거가 0개로 충분하지 않습니다."
            scoredItems.size < 3 -> "직접 점수화된 응답은 ${scoredItems.size}개이며, 이 질문의 점수화 근거가 ${scoredItems.size}개로 충분하지 않습니다${facets.takeIf { it.isNotEmpty() }?.let { " (${it.joinToString("·")} 영역에 한정)" }.orEmpty()}."
            measuresUnavailable -> "점수화 응답은 ${scoredItems.size}개 확인되지만 서로 다른 측정 기준이나 세부 영역에 나뉘어 동일 기준의 반복 근거를 만들지 못했습니다."
            else -> "질문에 연결된 응답의 측정 조건을 한데 비교할 수 없습니다."
        }
        val contextNote = if (contextCount > 0) " 맥락 기록 ${contextCount}개는 점수에 합산하지 않고 함께 기록된 조건으로만 다룹니다." else ""
        val safetyNote = if (safetyCount > 0) " 안전 확인 ${safetyCount}개는 별도 안내 기준으로 처리하며 성향 점수에 섞지 않습니다." else ""
        return "$scoreNote 반복 패턴이나 원인으로 확대 해석하지 않고, 현재 확인된 단서의 범위에서만 읽어야 합니다.$contextNote$safetyNote"
    }

    private fun limitedEvidenceComparison(
        scoredCount: Int,
        contextCount: Int,
        safetyCount: Int
    ): String {
        val context = if (contextCount > 0) " 맥락 기록 ${contextCount}개는 비교에서 제외했습니다." else ""
        val safety = if (safetyCount > 0) " 안전 확인 ${safetyCount}개도 별도 처리했습니다." else ""
        return "질문에 연결된 점수화 응답은 ${scoredCount}개로, 동일한 metric·meaning·기간의 반복 비교를 만들기에 충분하지 않습니다. 다른 기준을 섞어 영역 순위를 만들지 않습니다.$context$safety"
    }

    private fun responseDistributionSummary(items: List<ArchivedAnswerEvidence>): String? {
        val eligible = items.filter {
            it.interpretedScore != null && !it.safetyConcern &&
                it.meaning !in setOf(
                    DraftSignalMeaning.CONTEXT_ONLY.name,
                    DraftSignalMeaning.SAFETY_CHECK.name,
                    "PREFERENCE"
                )
        }
        val groups = eligible.groupBy {
            listOf(it.facetId, it.metric.orEmpty(), it.meaning.orEmpty(), it.timeframe)
        }
        val summaries = groups.values.mapNotNull { group ->
            if (group.size < 3) return@mapNotNull null
            val high = group.count { responseBand(it) == "high" }
            val middle = group.count { responseBand(it) == "middle" }
            val low = group.count { responseBand(it) == "low" }
            val label = group.first().facetLabel.ifBlank { group.first().domain }
            val storedChoices = group.count { it.selectedTexts.any(String::isNotBlank) }
            "$label: 높은 응답 범주 ${high}개 · 중간 응답 범주 ${middle}개 · 낮은 응답 범주 ${low}개 (점수화 응답 ${group.size}개" +
                if (storedChoices == group.size) ", 선택 내용 보존 확인)" else ")"
        }
        return summaries.takeIf { it.isNotEmpty() }?.joinToString(" / ")
    }

    private fun responseBand(item: ArchivedAnswerEvidence): String? = when {
        "response.high_endorsement" in item.semanticTags -> "high"
        "response.middle_endorsement" in item.semanticTags -> "middle"
        "response.low_endorsement" in item.semanticTags -> "low"
        item.interpretedScore == null -> null
        item.interpretedScore >= 3.0 -> "high"
        item.interpretedScore <= 1.0 -> "low"
        else -> "middle"
    }

    private fun responseContextSummary(items: List<ArchivedAnswerEvidence>): String? {
        val tags = items.flatMap { it.contextTags }.toSet()
        val labels = listOf(
            "interpersonal" to "대인관계",
            "daily_function" to "일상 기능",
            "body_or_sensory" to "몸·감각",
            "situational_context" to "상황 맥락",
            "developmental_history" to "발달 이력"
        ).filter { it.first in tags }.map { it.second }
        return labels.takeIf { it.isNotEmpty() }?.let {
            "연결된 문항 범위에는 ${it.joinToString("·")} 장면이 포함됩니다. 이는 구체적인 사건이나 원인을 확인했다는 뜻은 아닙니다"
        }
    }

    private fun formatMeasure(value: Double): String =
        String.format(Locale.US, "%.2f", value)

}

@Composable
internal fun NeonReportProfessionalQuestions(record: ArchivedAssessmentReport, accent: Color) {
    val n = NeonAssessmentDesign
    val insights = ProfessionalReportInsightBuilder.build(record)
    if (insights.isEmpty()) return
    NeonPanel(accent = accent) {
        Text("궁금했던 3가지, 내 결과로 답하기", color = n.ink, fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text("검사별 대중 기대 질문을 실제 응답 근거와 연결했습니다. 현재 동일 도구·버전·채점법에 적용할 검증된 일반 인구 규준이 등록되지 않아 인구 평균·백분위는 표시하지 않습니다. 0–4 비율은 자체 척도 범위 대비이며 인구 백분위가 아닙니다.",
            color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
    }
    insights.forEach { insight ->
        val vectorGroups = professionalQuestionVectorGroups(insight.measures)
        Column(
            Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF17314D), Color(0xFF0C1C34))), RoundedCornerShape(22.dp))
                .border(1.dp, accent.copy(alpha = .42f), RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp),
                verticalAlignment = Alignment.Top) {
                Box(Modifier.size(38.dp).background(accent.copy(alpha = .14f), RoundedCornerShape(12.dp))
                    .border(1.dp, accent.copy(alpha = .55f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                    Text("0${insight.questionNumber}", color = accent, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text(insight.question, color = n.ink, fontSize = 17.sp, lineHeight = 25.sp,
                    fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            }
            Column(
                Modifier.fillMaxWidth()
                    .background(n.background.copy(alpha = .54f), RoundedCornerShape(16.dp))
                    .border(1.dp, accent.copy(alpha = .20f), RoundedCornerShape(16.dp)).padding(13.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("나의 검사 데이터로 읽는 심리적 특징", color = n.cyan, fontSize = 13.sp,
                    lineHeight = 19.sp, fontWeight = FontWeight.Bold)
                Text(insight.personalAnswer, color = n.ink, fontSize = 15.sp, lineHeight = 25.sp)
                HorizontalDivider(color = n.outline.copy(alpha = .5f))
                Text(insight.evidenceNote, color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
            if (insight.measures.isNotEmpty()) {
                vectorGroups.forEachIndexed { groupIndex, group -> NeonQuestionVectorGraph(group, accent, groupIndex + 1) }
                insight.measures.forEachIndexed { index, measure ->
                    if (index > 0) HorizontalDivider(color = n.outline.copy(alpha = .55f))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val vectorPosition = vectorGroups.mapIndexedNotNull { groupIndex, group ->
                            val axisIndex = group.indexOf(measure)
                            if (axisIndex >= 0) "${groupIndex + 1}.${axisIndex + 1}" else null
                        }.firstOrNull()
                        val measureTitle = vectorPosition?.let { "$it · ${measure.title}" } ?: measure.title
                        BoxWithConstraints(Modifier.fillMaxWidth()) {
                            val stacked = reportUsesStackedLayout(maxWidth.value, androidx.compose.ui.platform.LocalDensity.current.fontScale)
                            if (stacked) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(measureTitle, color = n.ink, fontSize = 14.sp,
                                        lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
                                    Text(measure.value, color = accent, fontSize = 16.sp, lineHeight = 22.sp,
                                        fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(measureTitle, color = n.ink, fontSize = 14.sp, lineHeight = 20.sp,
                                        fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    Text(measure.value, color = accent, fontSize = 15.sp, lineHeight = 21.sp,
                                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.End)
                                }
                            }
                        }
                        if (vectorGroups.none { measure in it }) {
                            when (measure.kind) {
                                ProfessionalMeasureKind.SCALE -> measure.fraction?.let { NeonVectorMeter(it, accent, cells = 14) }
                                ProfessionalMeasureKind.ORDINAL -> measure.ordinal?.let { NeonOrdinalCategoryMeter(it, accent) }
                                ProfessionalMeasureKind.SPECTRUM -> measure.preferenceAxis?.let { PreferenceSpectrum(it) }
                            }
                        }
                        Text(measure.detail, color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }
            if (insight.comparison.isNotBlank()) {
                HorizontalDivider(color = n.outline.copy(alpha = .55f))
                Text("본인 내부 비교", color = n.cyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(insight.comparison, color = n.ink, fontSize = 14.sp, lineHeight = 23.sp)
            }
            Column(
                Modifier.fillMaxWidth().background(n.violet.copy(alpha = .07f), RoundedCornerShape(14.dp))
                    .border(1.dp, n.violet.copy(alpha = .20f), RoundedCornerShape(14.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("연구·전문 자료에 기반한 해설", color = n.violet, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(insight.expertNote, color = n.muted, fontSize = 13.sp, lineHeight = 21.sp)
            }
        }
    }
    val uriHandler = LocalUriHandler.current
    val sources = ProfessionalReportExpertSources.forRoute(record.route)
    if (sources.isNotEmpty()) {
        Column(
            Modifier.fillMaxWidth()
                .background(Color(0xFF101F39), RoundedCornerShape(16.dp))
                .border(1.dp, n.violet.copy(alpha = .28f), RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("전문 해설 참고 자료", color = n.violet, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("아래 자료는 각 주제의 일반적인 심리·건강 정보를 설명합니다. 이 앱의 자체 검사 타당도나 개인의 진단을 입증하는 자료는 아닙니다.",
                color = n.muted, fontSize = 10.sp, lineHeight = 15.sp)
            sources.forEach { source ->
                Column(
                    Modifier.fillMaxWidth().clickable { uriHandler.openUri(source.url) },
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("${source.publisher} · ${source.title}", color = n.cyan, fontSize = 11.sp, lineHeight = 16.sp,
                        fontWeight = FontWeight.SemiBold)
                    Text(source.scopeNote, color = n.muted, fontSize = 10.sp, lineHeight = 14.sp)
                }
            }
        }
    }
}
