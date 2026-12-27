// App page: N/A — ACTIVE 21개 검사 일반·전문 리포트 공통 서술 품질 보호
package com.lovematchai

/**
 * Removes report-process narration that adds no insight because the reader
 * already knows the report is based on a completed assessment.
 *
 * Keep measurement counts and safety boundaries; polish only the prose that
 * points back to the act of answering, reviewing, or inspecting the test.
 */
internal object AssessmentNarrativeStylePolisher {
    private val replacements = listOf(
        "이번 응답에서 드러난 단서" to "이 영역에서 두드러지는 특징",
        "이번 응답에서는" to "",
        "이번 응답에서" to "",
        "이번 검사에서" to "",
        "이번 문항에서는" to "",
        "이번 문항에서" to "",
        "이번 검사" to "",
        "이번 문항" to "",
        "이번 응답" to "",
        "응답을 살펴보면" to "",
        "질문을 살펴보면" to "",
        "답변을 살펴보면" to "",
        "응답을 바탕으로" to "",
        "답변을 바탕으로" to "",
        "질문에서 드러난" to "",
        "답변에서 드러난" to "",
        "응답에서 나타난" to "",
        "응답에서 확인된" to "",
        "검토한 결과" to "",
        "분석해 보면" to "",
        "현재 확인된 응답은" to "현재 확보된 근거는",
        "응답이 더 쌓이면" to "근거가 더 확보되면",
        "점수화 가능한 응답" to "점수화 가능한 항목",
        "점수화된 경험 빈도 응답" to "점수화된 경험 빈도 항목",
        "점수화된 자원 응답" to "점수화된 자원 항목",
        "점수화된 응답" to "점수화된 항목",
        "맥락 확인 응답" to "맥락 정보",
        "선택한 생활 맥락은" to "생활 맥락 정보는",
        "건강과 안전에 관한 응답" to "건강과 안전을 위한 안내",
        "동일한 측정 기준의 " to "같은 기준으로 산출한 ",
        "개 응답은" to "개 지표는",
        "문항 사이에서 드러난 차이" to "세부 경험의 차이",
        "문항 간 응답 구조" to "영역 내 분포와 편차",
        "응답은 낮은 쪽과 높은 쪽에 몰리고 중간 응답은 드문" to "측정값은 낮은 구간과 높은 구간에 몰리고 중간 구간은 드문",
        "응답은 여러 구간에 나뉘어 분포합니다." to "측정값은 여러 구간에 나뉘어 분포합니다.",
        "응답 범위가 좁아" to "측정값의 범위가 좁아",
        "응답 차이만으로" to "측정값의 차이만으로",
        "문항 간 " to "세부 주제 사이의 ",
        "문항별 " to "세부 주제별 ",
        "문항에 따라" to "세부 경험에 따라",
        "일부 질문에서는" to "일부 주제에서는"
    )

    fun polish(text: String): String {
        var result = text
        replacements.forEach { (source, replacement) ->
            result = result.replace(source, replacement)
        }
        return result
            .replace(Regex("[ \\t]{2,}"), " ")
            .replace(Regex(" +([,.])"), "$1")
            .replace(Regex(" +\\n"), "\\n")
            .replace(Regex("\\n{3,}"), "\\n\\n")
            .trim()
    }
}
