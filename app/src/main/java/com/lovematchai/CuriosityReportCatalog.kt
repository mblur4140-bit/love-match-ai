/*
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
App page: 테스트검사 (137)
*/
package com.lovematchai

internal data class CuriosityReportQuestion(val id: String, val title: String)
internal data class CuriosityReportSampleMetric(val label: String, val percent: Int)
internal data class CuriosityReportSampleGoal(
    val questionId: String,
    val metrics: List<CuriosityReportSampleMetric>,
    val body: String,
    val exampleType: String? = null
)

internal data class CuriosityReportArea(
    val route: Int,
    val title: String,
    val subtitle: String,
    val questions: List<CuriosityReportQuestion>
)

/** Shared reference guidance only: never enforce length or replace approved sample text. */
internal object CuriosityReportSamplePolicy {
    val generalGuide = 150..250
    fun professionalGuide(index: Int): IntRange = when (index) {
        0 -> 500..800
        6 -> 300..500
        else -> 300..600
    }
    fun bodyLength(body: String): Int = body.count { it != '\n' && it != '\r' }
    fun guideLabel(range: IntRange) = "권장 ${range.first}~${range.last}자"
    const val advisoryNotice = "권장 분량은 참고 기준입니다. 근거와 내용에 따라 늘리거나 줄일 수 있으며 기존 샘플 원문을 글자 수에 맞춰 축소하지 않습니다."
    fun sampleLabel(body: String, range: IntRange) =
        "참고 샘플 ${bodyLength(body)}자 · ${guideLabel(range)}"
    fun actualLabel(length: Int, sampleLength: Int?, range: IntRange) =
        "실제 ${length}자" + (sampleLength?.let { " · 참고 샘플 ${it}자" } ?: "") + " · ${guideLabel(range)}"
}

/** The 22nd menu is a report navigator, not a scored assessment. */
internal object CuriosityReportCatalog {
    val areas = listOf(
        CuriosityReportArea(114, "NBTI", "나는 어떤 사람일까?", listOf(
            CuriosityReportQuestion("NBTI-01", "나는 어떤 성격을 가진 사람일까?"),
            CuriosityReportQuestion("NBTI-02", "나는 왜 검사할 때마다 성격 유형이 다르게 나올까?"),
            CuriosityReportQuestion("NBTI-03", "다른 사람들은 나를 어떤 사람이라고 생각할까?"),
            CuriosityReportQuestion("NBTI-04", "나는 혼자 있을 때와 사람들 앞에서 다른 사람일까?"),
            CuriosityReportQuestion("NBTI-05", "나는 생각이 많은 사람일까, 행동이 먼저인 사람일까?"),
            CuriosityReportQuestion("NBTI-06", "내가 미처 몰랐던 내 성격은 무엇일까?")
        )),
        CuriosityReportArea(115, "ADHD", "나도 혹시 ADHD일까?", listOf(
            CuriosityReportQuestion("ADHD-01", "나도 혹시 ADHD일까?"),
            CuriosityReportQuestion("ADHD-02", "나는 왜 해야 할 일을 자꾸 미룰까?"),
            CuriosityReportQuestion("ADHD-03", "나는 왜 좋아하는 일은 몇 시간씩 하면서 다른 일은 못 할까?"),
            CuriosityReportQuestion("ADHD-04", "나는 왜 물건을 자주 잃어버리고 깜빡할까?"),
            CuriosityReportQuestion("ADHD-05", "나는 왜 한 가지 일에 집중하기가 이렇게 어려울까?"),
            CuriosityReportQuestion("ADHD-06", "나는 게으른 걸까, 집중하는 방식이 남들과 다른 걸까?")
        )),
        CuriosityReportArea(116, "사이코패스 성향", "나도 혹시 사이코패스일까?", listOf(
            CuriosityReportQuestion("PSY-01", "나는 혹시 사이코패스일까?"),
            CuriosityReportQuestion("PSY-02", "나는 다른 사람의 아픔을 보면 마음이 아플까?"),
            CuriosityReportQuestion("PSY-03", "나는 잘못을 저지르고도 죄책감을 느끼지 않을 때가 있을까?"),
            CuriosityReportQuestion("PSY-04", "나는 내 이익을 위해 다른 사람을 이용할 수 있을까?"),
            CuriosityReportQuestion("PSY-05", "나는 거짓말을 해도 마음이 편한 사람일까?"),
            CuriosityReportQuestion("PSY-06", "나는 남의 감정을 잘 이해하는 사람일까?")
        )),
        CuriosityReportArea(118, "우울감·기분 변화", "나도 우울증일까?", listOf(
            CuriosityReportQuestion("MOOD-01", "나는 우울증일까, 그냥 지친 걸까?"),
            CuriosityReportQuestion("MOOD-02", "나는 왜 아무것도 하기 싫을까?"),
            CuriosityReportQuestion("MOOD-03", "나는 왜 요즘 사는 게 재미없을까?"),
            CuriosityReportQuestion("MOOD-04", "나는 괜찮은 척하지만 사실은 힘든 걸까?"),
            CuriosityReportQuestion("MOOD-05", "나는 왜 예전처럼 웃고 즐겁지 않을까?"),
            CuriosityReportQuestion("MOOD-06", "나는 외로운 걸까, 우울한 걸까?")
        )),
        CuriosityReportArea(119, "불안·걱정 반응", "나는 왜 이렇게 걱정이 많을까?", listOf(
            CuriosityReportQuestion("ANX-01", "나는 불안장애일까?"),
            CuriosityReportQuestion("ANX-02", "나는 왜 별일도 아닌데 최악의 상황부터 생각할까?"),
            CuriosityReportQuestion("ANX-03", "나는 다른 사람의 말과 표정에 너무 신경 쓰는 걸까?"),
            CuriosityReportQuestion("ANX-04", "나는 아직 일어나지도 않은 일 때문에 걱정할까?"),
            CuriosityReportQuestion("ANX-05", "나는 걱정 때문에 하고 싶은 일도 포기할까?"),
            CuriosityReportQuestion("ANX-06", "나는 왜 모든 일이 내 뜻대로 되어야 안심이 될까?")
        )),
        CuriosityReportArea(120, "강박적 사고·행동", "나도 혹시 강박증일까?", listOf(
            CuriosityReportQuestion("OCD-01", "나는 강박증일까?"),
            CuriosityReportQuestion("OCD-02", "나는 왜 문을 잠갔는지 몇 번씩 확인할까?"),
            CuriosityReportQuestion("OCD-03", "나는 왜 하지 않아도 될 생각을 계속할까?"),
            CuriosityReportQuestion("OCD-04", "나는 계획이 조금만 틀어져도 불편할까?"),
            CuriosityReportQuestion("OCD-05", "나는 왜 모든 일을 완벽하게 해야 마음이 놓일까?"),
            CuriosityReportQuestion("OCD-06", "나는 불안하면 같은 행동을 반복하게 될까?")
        )),
        CuriosityReportArea(121, "사회적 상황 긴장·회피", "나는 사람들 앞에서 왜 이럴까?", listOf(
            CuriosityReportQuestion("SOC-01", "나는 사회공포증일까?"),
            CuriosityReportQuestion("SOC-02", "나는 왜 사람들 앞에만 서면 긴장할까?"),
            CuriosityReportQuestion("SOC-03", "나는 왜 낯선 사람과 대화하는 게 어려울까?"),
            CuriosityReportQuestion("SOC-04", "나는 집에 돌아온 뒤 내가 했던 말을 후회할까?"),
            CuriosityReportQuestion("SOC-05", "나는 사람들과 어울리고 싶으면서도 피하고 싶을까?"),
            CuriosityReportQuestion("SOC-06", "나는 다른 사람들이 나를 이상하게 볼까 봐 걱정할까?")
        )),
        CuriosityReportArea(122, "애착 패턴", "나는 사랑할 때 왜 이럴까?", listOf(
            CuriosityReportQuestion("ATT-01", "나는 사랑하면 집착하는 사람일까?"),
            CuriosityReportQuestion("ATT-02", "나는 왜 상대방이 답장을 늦게 하면 불안할까?"),
            CuriosityReportQuestion("ATT-03", "나는 왜 사랑하는 사람에게도 속마음을 잘 말하지 못할까?"),
            CuriosityReportQuestion("ATT-04", "나는 사랑받는 게 좋은데 막상 가까워지면 부담스러울까?"),
            CuriosityReportQuestion("ATT-05", "나는 상대방이 나를 얼마나 사랑하는지 자꾸 확인하고 싶을까?"),
            CuriosityReportQuestion("ATT-06", "나는 사랑 때문에 나 자신을 잃어버리는 사람일까?")
        )),
        CuriosityReportArea(123, "자존감·자기존중감", "나는 자존감이 낮은 걸까?", listOf(
            CuriosityReportQuestion("SELF-01", "나는 자존감이 낮은 사람일까?"),
            CuriosityReportQuestion("SELF-02", "나는 왜 남의 말 한마디에 하루 종일 기분이 나쁠까?"),
            CuriosityReportQuestion("SELF-03", "나는 왜 다른 사람에게 인정받고 싶을까?"),
            CuriosityReportQuestion("SELF-04", "나는 내 외모와 능력에 얼마나 만족하고 있을까?"),
            CuriosityReportQuestion("SELF-05", "나는 실수하면 왜 나 자신을 심하게 탓할까?"),
            CuriosityReportQuestion("SELF-06", "나는 남들과 비교하지 않고 나답게 살 수 있을까?")
        )),
        CuriosityReportArea(124, "스트레스·부담감", "나는 스트레스를 잘 견디는 사람일까?", listOf(
            CuriosityReportQuestion("STR-01", "나는 스트레스에 약한 사람일까?"),
            CuriosityReportQuestion("STR-02", "나는 스트레스를 받으면 어떻게 변할까?"),
            CuriosityReportQuestion("STR-03", "나는 힘들어도 괜찮은 척하는 사람일까?"),
            CuriosityReportQuestion("STR-04", "나는 스트레스가 쌓여도 잘 모르는 편일까?"),
            CuriosityReportQuestion("STR-05", "나는 화를 참는 사람일까, 한 번에 터뜨리는 사람일까?"),
            CuriosityReportQuestion("STR-06", "나는 힘든 일이 생겨도 쉽게 털어내는 사람일까?")
        )),
        CuriosityReportArea(125, "번아웃·소진 패턴", "나도 혹시 번아웃일까?", listOf(
            CuriosityReportQuestion("BO-01", "나도 혹시 번아웃일까?"),
            CuriosityReportQuestion("BO-02", "나는 왜 예전처럼 의욕이 생기지 않을까?"),
            CuriosityReportQuestion("BO-03", "나는 쉬어도 왜 계속 피곤할까?"),
            CuriosityReportQuestion("BO-04", "나는 왜 좋아했던 일도 하기 싫어졌을까?"),
            CuriosityReportQuestion("BO-05", "나는 남들을 위해 나 자신을 너무 몰아붙이고 있을까?"),
            CuriosityReportQuestion("BO-06", "나는 지금 무엇 때문에 이렇게 지쳐 있는 걸까?")
        )),
        CuriosityReportArea(126, "수면 패턴·수면의 질", "나는 왜 자도 피곤할까?", listOf(
            CuriosityReportQuestion("SLEEP-01", "나는 수면장애가 있는 걸까?"),
            CuriosityReportQuestion("SLEEP-02", "나는 왜 잠을 충분히 자도 피곤할까?"),
            CuriosityReportQuestion("SLEEP-03", "나는 왜 잠자리에 누우면 온갖 생각이 날까?"),
            CuriosityReportQuestion("SLEEP-04", "나는 왜 밤만 되면 잠이 달아날까?"),
            CuriosityReportQuestion("SLEEP-05", "나는 잠을 자면서도 제대로 쉬지 못하는 걸까?"),
            CuriosityReportQuestion("SLEEP-06", "내 잠버릇이 내 기분까지 망치고 있는 걸까?")
        )),
        CuriosityReportArea(127, "음주 습관·생활 영향", "나는 알콜중독자일까?", listOf(
            CuriosityReportQuestion("ALC-01", "나는 알콜중독자일까?"),
            CuriosityReportQuestion("ALC-02", "나는 왜 술을 마시면 적당히 멈추지 못할까?"),
            CuriosityReportQuestion("ALC-03", "나는 힘들거나 외로우면 술부터 찾을까?"),
            CuriosityReportQuestion("ALC-04", "나는 술을 마시지 않으면 허전할까?"),
            CuriosityReportQuestion("ALC-05", "나는 술만 마시면 평소와 다른 사람이 될까?"),
            CuriosityReportQuestion("ALC-06", "나는 술 때문에 내 생활이 망가지고 있는 걸까?")
        )),
        CuriosityReportArea(128, "식습관·섭식 패턴", "나는 왜 자꾸 먹고 싶을까?", listOf(
            CuriosityReportQuestion("EAT-01", "나는 왜 배가 고프지 않아도 먹을까?"),
            CuriosityReportQuestion("EAT-02", "나는 폭식하는 습관이 있는 걸까?"),
            CuriosityReportQuestion("EAT-03", "나는 배가 불러도 음식을 멈추지 못할까?"),
            CuriosityReportQuestion("EAT-04", "나는 살이 찌는 게 두려워서 음식을 지나치게 조절할까?"),
            CuriosityReportQuestion("EAT-05", "나는 스트레스를 받으면 먹는 것으로 풀까?"),
            CuriosityReportQuestion("EAT-06", "나는 음식을 먹는 걸까, 음식으로 마음을 달래는 걸까?")
        )),
        CuriosityReportArea(129, "공황 반응", "나도 혹시 공황장애일까?", listOf(
            CuriosityReportQuestion("PAN-01", "나도 혹시 공황장애일까?"),
            CuriosityReportQuestion("PAN-02", "나는 왜 갑자기 죽을 것처럼 무서울까?"),
            CuriosityReportQuestion("PAN-03", "나는 심장이 빨리 뛰면 큰일이 날 것처럼 느낄까?"),
            CuriosityReportQuestion("PAN-04", "나는 공황이 다시 올까 봐 외출이 두려울까?"),
            CuriosityReportQuestion("PAN-05", "나는 사람이 많은 곳에 가면 숨이 막힐까?"),
            CuriosityReportQuestion("PAN-06", "나는 몸에 조금만 이상이 생겨도 큰 병일까 봐 걱정할까?")
        )),
        CuriosityReportArea(130, "외상 후 스트레스 반응", "나는 아직 과거에 갇혀 있을까?", listOf(
            CuriosityReportQuestion("TRAUMA-01", "나는 아직 과거의 상처에서 벗어나지 못한 걸까?"),
            CuriosityReportQuestion("TRAUMA-02", "나는 왜 오래전 일을 아직도 잊지 못할까?"),
            CuriosityReportQuestion("TRAUMA-03", "나는 과거의 힘든 일이 자꾸 떠오를까?"),
            CuriosityReportQuestion("TRAUMA-04", "나는 사람을 믿는 게 예전보다 어려워졌을까?"),
            CuriosityReportQuestion("TRAUMA-05", "나는 과거에 겪었던 일과 비슷한 상황을 피할까?"),
            CuriosityReportQuestion("TRAUMA-06", "나는 이제 괜찮아진 걸까, 아직도 힘든 걸까?")
        )),
        CuriosityReportArea(131, "양극성 기분 변화", "나는 조울증일까?", listOf(
            CuriosityReportQuestion("BIP-01", "나는 조울증일까?"),
            CuriosityReportQuestion("BIP-02", "나는 왜 기분이 좋았다가 갑자기 바닥까지 떨어질까?"),
            CuriosityReportQuestion("BIP-03", "나는 기분이 좋을 때 지나치게 자신감이 넘칠까?"),
            CuriosityReportQuestion("BIP-04", "나는 기분에 따라 잠자는 시간도 달라질까?"),
            CuriosityReportQuestion("BIP-05", "나는 기분이 좋으면 충동적으로 돈을 쓰거나 일을 벌일까?"),
            CuriosityReportQuestion("BIP-06", "내 기분 변화 때문에 주변 사람들도 힘들어할까?")
        )),
        CuriosityReportArea(132, "경계선 성격 특성", "나는 왜 인간관계가 이렇게 힘들까?", listOf(
            CuriosityReportQuestion("BPD-01", "나는 왜 사람을 좋아하다가도 갑자기 싫어질까?"),
            CuriosityReportQuestion("BPD-02", "나는 왜 상대방의 작은 말에도 크게 상처받을까?"),
            CuriosityReportQuestion("BPD-03", "나는 사랑하는 사람이 떠날까 봐 지나치게 불안할까?"),
            CuriosityReportQuestion("BPD-04", "나는 화가 나면 감정을 주체하기 어려울까?"),
            CuriosityReportQuestion("BPD-05", "나는 내가 어떤 사람인지 헷갈릴 때가 많을까?"),
            CuriosityReportQuestion("BPD-06", "나는 감정 때문에 관계를 망치고 후회하는 일이 많을까?")
        )),
        CuriosityReportArea(133, "감정 표현", "나는 왜 내 마음을 숨길까?", listOf(
            CuriosityReportQuestion("EMO-01", "나는 내 감정을 잘 표현하지 못하는 사람일까?"),
            CuriosityReportQuestion("EMO-02", "나는 왜 속상해도 아무렇지 않은 척할까?"),
            CuriosityReportQuestion("EMO-03", "나는 내가 지금 어떤 기분인지 잘 알고 있을까?"),
            CuriosityReportQuestion("EMO-04", "나는 왜 화가 나도 제대로 말하지 못할까?"),
            CuriosityReportQuestion("EMO-05", "나는 약한 모습을 다른 사람에게 보이기 싫을까?"),
            CuriosityReportQuestion("EMO-06", "나는 말로 표현하지 않아도 상대방이 내 마음을 알아주길 바랄까?")
        )),
        CuriosityReportArea(134, "공감 능력", "나는 공감 능력이 좋은 사람일까?", listOf(
            CuriosityReportQuestion("EMP-01", "나는 공감 능력이 부족한 사람일까?"),
            CuriosityReportQuestion("EMP-02", "나는 다른 사람의 기분을 잘 알아차리는 편일까?"),
            CuriosityReportQuestion("EMP-03", "나는 주변 사람이 기분 나쁘면 나까지 기분이 나빠질까?"),
            CuriosityReportQuestion("EMP-04", "나는 상대방의 입장에서 생각할 수 있을까?"),
            CuriosityReportQuestion("EMP-05", "나는 남의 고민을 듣고 나면 내 일처럼 마음이 무거울까?"),
            CuriosityReportQuestion("EMP-06", "나는 상대방이 말하지 않아도 속마음을 알아차릴까?")
        )),
        CuriosityReportArea(135, "자폐 스펙트럼 특성", "나는 남들과 조금 다른 걸까?", listOf(
            CuriosityReportQuestion("AUT-01", "나는 자폐 스펙트럼일까?"),
            CuriosityReportQuestion("AUT-02", "나는 왜 사람들과 대화하는 게 어색하고 어려울까?"),
            CuriosityReportQuestion("AUT-03", "나는 사람들이 돌려서 말하면 무슨 뜻인지 잘 모를까?"),
            CuriosityReportQuestion("AUT-04", "나는 갑작스러운 변화가 생기면 유난히 힘들까?"),
            CuriosityReportQuestion("AUT-05", "나는 좋아하는 것에 빠지면 다른 일은 신경 쓰이지 않을까?"),
            CuriosityReportQuestion("AUT-06", "나는 소리나 빛 같은 자극에 남들보다 예민할까?")
        ))
    )

    /** Illustrative copy targets only; percentages are fictional and never used as assessment results. */
    val nbtiSampleGoals = listOf(
        CuriosityReportSampleGoal("NBTI-01", listOf(
            CuriosityReportSampleMetric("내향 성향", 78),
            CuriosityReportSampleMetric("직관 성향", 72)
        ), "당신은 정해진 답보다 자신만의 해석을 좋아합니다. 남들은 지나치는 장면에서도 의미를 찾고, 관심 없는 일에는 배터리 1%처럼 조용하지만 꽂힌 일에는 시간 가는 줄 모릅니다. 머릿속에서는 늘 남다른 상상이 이어지고, 가끔은 생각만으로도 하루가 꽉 찰 수 있죠.", exampleType = "INFP"),
        CuriosityReportSampleGoal("NBTI-02", listOf(
            CuriosityReportSampleMetric("내향 성향", 58),
            CuriosityReportSampleMetric("외향 성향", 42)
        ), "당신은 혼자 있을 때 편안하지만 마음 맞는 사람 앞에서는 활발해집니다. 기분 좋은 날엔 먼저 약속을 잡다가도 지친 날엔 연락 하나가 숙제처럼 느껴질 수 있죠. 유형이 바뀌는 건 성격보다 컨디션, 최근 경험, 답할 때 떠올린 상황의 차이 때문일 수 있습니다."),
        CuriosityReportSampleGoal("NBTI-03", listOf(
            CuriosityReportSampleMetric("자기표현 성향", 68),
            CuriosityReportSampleMetric("내면 사고 성향", 81)
        ), "당신은 속으로 생각이 많아도 겉으로는 담담해 보일 수 있습니다. 주변은 무던하다고 여기지만 가까운 사람은 엉뚱한 상상과 깊은 고민을 발견하죠. 말수가 적다고 생각까지 조용한 건 아닙니다. 당신이 아는 나와 남들이 보는 나 사이에는 재미있는 간격이 있을 수 있습니다."),
        CuriosityReportSampleGoal("NBTI-04", listOf(
            CuriosityReportSampleMetric("혼자 있을 때 편안함", 76),
            CuriosityReportSampleMetric("친밀한 관계의 표현력", 83)
        ), "혼자 있을 때는 조용하지만 마음이 통하는 사람 앞에서는 이야기가 술술 나옵니다. 낯선 자리에서는 한발 물러서다가도 편한 사람들 사이에서는 유머 담당이 되기도 하죠. 사람에 따라 다른 가면을 쓰는 게 아니라, 안전하다고 느끼는 정도에 따라 표현이 달라지는 겁니다."),
        CuriosityReportSampleGoal("NBTI-05", listOf(
            CuriosityReportSampleMetric("사전 숙고 성향", 79),
            CuriosityReportSampleMetric("즉흥 실행 성향", 46)
        ), "당신은 시작 전에 머릿속으로 성공과 실패를 미리 시뮬레이션합니다. 변수까지 점검하다 보면 출발이 늦어질 수 있지만, 납득한 순간엔 빠르게 움직이죠. 생각이 많아 망설이는 때도 있지만, 그만큼 준비가 탄탄해지고 실제 행동의 실수를 줄이는 힘도 생길 수 있습니다."),
        CuriosityReportSampleGoal("NBTI-06", listOf(
            CuriosityReportSampleMetric("자기주도 성향", 82),
            CuriosityReportSampleMetric("감정 민감성", 67)
        ), "당신은 독립적인 사람처럼 보여도 주변의 말과 분위기에 섬세하게 반응할 수 있습니다. 다만 감정을 바로 드러내기보다 혼자 정리하느라 남들은 눈치채지 못하죠. 강한 자기주도성 뒤에 숨은 예민한 감각이, 사람과 상황을 세밀하게 읽는 능력으로 이어질 수도 있습니다.")
    )

    val questions: List<CuriosityReportQuestion> get() = areas.flatMap { it.questions }
    fun area(route: Int): CuriosityReportArea? = areas.firstOrNull { it.route == route }
    fun question(id: String): CuriosityReportQuestion? = questions.firstOrNull { it.id == id }
}
