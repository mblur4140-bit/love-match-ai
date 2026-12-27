// App page: 검사 허브·21개 검사 결과·내 리포트
package com.lovematchai

internal data class ProfessionalReportExpertSource(
    val title: String,
    val publisher: String,
    val url: String,
    val scopeNote: String
)

/**
 * Curated public references for the expert explanations.
 * These references explain general concepts and support cautious guidance;
 * they do not validate LOVE MATCH AI items, scores, norms, or diagnoses.
 */
internal object ProfessionalReportExpertSources {
    val all: Map<Int, List<ProfessionalReportExpertSource>> = mapOf(
        114 to listOf(source("Myers–Briggs Type Indicator", "APA Dictionary of Psychology",
            "https://dictionary.apa.org/myers-briggs-type-indicator",
            "유형 지표의 개념과 연구 심리학에서의 신뢰성 한계를 설명합니다. 이 앱의 NBTI 점수나 유형 판정을 검증하지 않습니다.")),
        115 to listOf(source("Attention-Deficit/Hyperactivity Disorder", "National Institute of Mental Health",
            "https://www.nimh.nih.gov/health/publications/attention-deficit-hyperactivity-disorder-what-you-need-to-know",
            "주의력·과잉행동·충동성 및 여러 환경의 기능 영향을 설명합니다. 이 자체검사로 ADHD를 진단할 수 있다는 뜻은 아닙니다.")),
        116 to listOf(source("Psychopathy", "APA Dictionary of Psychology",
            "https://dictionary.apa.org/psychopathy",
            "용어의 역사적 사용을 확인하는 사전 항목입니다. 이 앱의 네 자기보고 영역을 반사회성 인격장애나 범죄 위험으로 환산할 근거가 아닙니다.")),
        118 to listOf(source("Depression", "National Institute of Mental Health",
            "https://www.nimh.nih.gov/health/topics/depression",
            "기분·생각·일상 기능에 미치는 영향을 설명합니다. 최근 자기보고 점수만으로 우울장애를 진단하지 않습니다.")),
        119 to listOf(source("Get help with anxiety, fear or panic", "NHS",
            "https://www.nhs.uk/mental-health/feelings-symptoms-behaviours/feelings-and-symptoms/anxiety-fear-panic/",
            "불안의 생각·신체·행동 양상과 도움을 구할 기준을 설명합니다. 응답만으로 원인을 특정하지 않습니다.")),
        120 to listOf(source("Obsessive-Compulsive Disorder", "National Institute of Mental Health",
            "https://www.nimh.nih.gov/health/publications/obsessive-compulsive-disorder-when-unwanted-thoughts-or-repetitive-behaviors-take-over",
            "침투 사고·반복 행동과 시간 소모·고통·기능 영향을 설명합니다. 정돈이나 꼼꼼함만으로 강박장애를 뜻하지 않습니다.")),
        121 to listOf(source("Social anxiety (social phobia)", "NHS",
            "https://www.nhs.uk/mental-health/conditions/social-anxiety/",
            "평가받는 상황의 두려움과 회피·일상 영향을 설명합니다. 사회적 불안과 내향성은 같은 개념이 아닙니다.")),
        122 to listOf(source("Attachment style", "APA Dictionary of Psychology",
            "https://dictionary.apa.org/attachment-style",
            "친밀한 관계에서의 애착 개념을 설명합니다. 성인 애착 경향만으로 특정 관계의 결과나 상대의 유형을 예측하지 않습니다.")),
        123 to listOf(source("Raising low self-esteem", "NHS",
            "https://www.nhs.uk/mental-health/self-help/tips-and-support/raise-low-self-esteem/",
            "자기평가·자기비판과 일상에서 시도할 수 있는 자기지지 방법을 소개합니다. 효과를 보장하는 처방은 아닙니다.")),
        124 to listOf(source("Stress", "NHS Every Mind Matters",
            "https://www.nhs.uk/every-mind-matters/mental-health-issues/stress/",
            "스트레스가 정서·신체·행동에 미치는 영향과 개인별 차이를 설명합니다. 신체 증상의 의학적 원인을 판별하지 않습니다.")),
        125 to listOf(source("Burn-out an occupational phenomenon", "World Health Organization",
            "https://www.who.int/standards/classifications/frequently-asked-questions/burn-out-an-occupational-phenomenon",
            "번아웃을 관리되지 않은 만성 직장 스트레스와 관련된 직업 맥락의 현상으로 정의합니다. 모든 생활 피로를 번아웃으로 부르지 않습니다.")),
        126 to listOf(source("About Sleep", "Centers for Disease Control and Prevention",
            "https://www.cdc.gov/sleep/about/index.html",
            "수면 시간뿐 아니라 수면의 질·연령별 필요·생활 습관을 설명합니다. 이 검사는 수면 단계나 수면장애를 진단하지 않습니다.")),
        127 to listOf(source("Understanding Alcohol Drinking Patterns", "National Institute on Alcohol Abuse and Alcoholism",
            "https://www.niaaa.nih.gov/alcohols-effects-health/alcohol-drinking-patterns",
            "음주 빈도·양상·양과 위해를 구분합니다. 앱의 자체 점수는 알코올 사용장애 진단이나 안전한 음주량을 제시하지 않습니다.")),
        128 to listOf(source("Eating Disorders: What You Need to Know", "National Institute of Mental Health",
            "https://www.nimh.nih.gov/health/publications/eating-disorders",
            "섭식 문제의 다양한 양상과 복합 요인을 설명합니다. 체중·외모나 섭식장애 진단을 추정하지 않습니다.")),
        129 to listOf(source("Panic Disorder: What You Need to Know", "National Institute of Mental Health",
            "https://www.nimh.nih.gov/health/publications/panic-disorder-when-fear-overwhelms",
            "공황 발작과 반복 걱정·회피의 구분을 설명합니다. 유사한 신체 반응의 의학적 원인은 별도 평가가 필요합니다.")),
        130 to listOf(source("Post-Traumatic Stress Disorder", "National Institute of Mental Health",
            "https://www.nimh.nih.gov/health/publications/post-traumatic-stress-disorder-ptsd",
            "재경험·회피·인지/기분·각성 반응과 기능 영향을 설명합니다. 사건의 세부 내용이나 진단을 이 검사로 추정하지 않습니다.")),
        131 to listOf(source("Bipolar Disorder", "National Institute of Mental Health",
            "https://www.nimh.nih.gov/health/publications/bipolar-disorder",
            "기분·에너지·수면·활동 변화의 기간과 경과를 종합 평가해야 함을 설명합니다. 한 시점의 점수로 양극성 장애를 판별하지 않습니다.")),
        132 to listOf(source("Borderline Personality Disorder", "National Institute of Mental Health",
            "https://www.nimh.nih.gov/health/publications/borderline-personality-disorder",
            "감정 조절·자기 이미지·관계·충동 등 다양한 양상과 전문 평가 필요성을 설명합니다. 자기보고 결과를 진단이나 낙인으로 사용하지 않습니다.")),
        133 to listOf(source("Emotion regulation", "APA Dictionary of Psychology",
            "https://dictionary.apa.org/emotion-regulation",
            "감정 조절의 의식적·자동적 과정을 설명합니다. 감정 알아차림·명명·표현 능력 전체를 하나의 단일 능력으로 검증하는 자료는 아닙니다.")),
        134 to listOf(source("Empathy", "APA Dictionary of Psychology",
            "https://dictionary.apa.org/empathy",
            "관점 이해와 타인의 감정을 경험하는 공감 개념을 설명하며 도움 행동과 동일시하지 않습니다."),
            source("The Self and Empathy", "American Psychological Association",
                "https://www.apa.org/pubs/journals/releases/emo-emo0000943.pdf",
                "인지적 공감과 정서적 공감의 구분을 다룬 연구입니다. 이 앱의 문항 점수나 개인의 실제 도움 행동을 검증하지 않습니다.")),
        135 to listOf(source("Autism Spectrum Disorder", "National Institute of Mental Health",
            "https://www.nimh.nih.gov/health/publications/autism-spectrum-disorder",
            "사회적 의사소통·감각·반복 행동·관심과 성인 발달력 평가의 필요성을 설명합니다. 자기보고 특성만으로 자폐를 진단하지 않습니다."))
    )

    fun forRoute(route: Int): List<ProfessionalReportExpertSource> = all[route].orEmpty()

    private fun source(title: String, publisher: String, url: String, scopeNote: String) =
        ProfessionalReportExpertSource(title, publisher, url, scopeNote)
}
