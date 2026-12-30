// App page: 실제 21개 검사 결과 및 리포트 보관함(11)
package com.lovematchai

internal data class ActiveReportItem(
    val title: String,
    val paragraphs: List<String>,
    val references: List<TrialQuestionReference> = emptyList(),
    val evidenceLabels: List<String> = emptyList()
)

/** Only response-verified new narratives. Never read historical prose or sample goals. */
internal object ActiveAssessmentReports {
    const val unavailable = "현재 질문은행과 일치하는 원래 응답 전체가 확인되지 않습니다. 검사 기록은 보존되며, 다시 검사하면 새 리포트를 확인할 수 있습니다."
    const val safetyNotice = "안전과 관련된 응답을 먼저 살펴봐 주세요. 지금 스스로 안전을 지키기 어렵다면 혼자 있지 말고 믿을 만한 사람에게 바로 알리고 즉시 응급 도움을 요청하세요."
    val routes: Set<Int> get() = CuriosityReportCatalog.areas.map { it.route }.toSet()

    fun heading(record: ArchivedAssessmentReport, professional: Boolean) =
        record.title + if (record.sample || record.preview) {
            if (professional) " 예시 전문 분석" else " 예시 일반 리포트"
        } else if (professional) " 실제 전문 분석" else " 일반 리포트"

    fun requiresSafetyNotice(record: ArchivedAssessmentReport): Boolean =
        record.answerEvidence.any { it.safetyConcern } ||
            (record.route == 118 && MoodCuriosityProfessionalReport.generate(record)?.safety?.let {
                it != MoodCuriosityProfessionalReport.Safety.NO
            } == true)

    fun items(record: ArchivedAssessmentReport, professional: Boolean): List<ActiveReportItem>? {
        val area = CuriosityReportCatalog.area(record.route) ?: return null
        fun item(id: String?, paragraphs: List<String>, references: List<TrialQuestionReference> = emptyList(),
                 evidenceLabels: List<String> = emptyList()) = ActiveReportItem(
            id?.let { CuriosityReportCatalog.question(it)?.title } ?: "전문가 소견 (자동 생성 종합 해석)",
            paragraphs, references, evidenceLabels)
        val full = when (record.route) {
            114 -> NbtiCuriosityProfessionalReport.generate(record)?.map { item(it.questionId, it.paragraphs, it.references) }
            115 -> AdhdCuriosityProfessionalReport.generate(record)?.map { item(it.questionId, it.paragraphs, it.references) }
            116 -> PsychopathyCuriosityProfessionalReport.generate(record)?.map { item(it.questionId, it.paragraphs, it.references) }
            118 -> MoodCuriosityProfessionalReport.generate(record)?.items?.map { item(it.questionId, it.paragraphs, it.references) }
            in DraftTrialNarratives.routes -> DraftTrialNarratives.generate(record)?.map {
                item(it.id.takeUnless { id -> id == "SUMMARY" }, it.paragraphs, it.references, it.evidenceLabels)
            }
            else -> null
        } ?: return null
        if (full.size != area.questions.size + 1 ||
            full.take(area.questions.size).map { it.title } != area.questions.map { it.title } ||
            full.any { it.paragraphs.isEmpty() || it.paragraphs.any(String::isBlank) }) return null
        if (professional) return full
        // Independent general editions are available only for fully verified topic evidence.
        // Other routes/topics retain the direct first answer. Never expose paid synthesis or charts.
        val general = DraftGeneralNarratives.generate(record)
        return full.take(area.questions.size).mapIndexed { index, section ->
            val independent = general[area.questions[index].id]
            section.copy(paragraphs = independent?.let { listOf(it) } ?: section.paragraphs.take(1),
                references = emptyList(), evidenceLabels = emptyList())
        }
    }

    // Explicit debug/admin sample records remain labelled examples. Verify every synthetic choice
    // against the current bank, without treating the result as an actual saved assessment.
    fun displayItems(record: ArchivedAssessmentReport, professional: Boolean): List<ActiveReportItem>? =
        if (record.sample) items(record.copy(sample = false, preview = false), professional)
        else items(record, professional)

    fun plainText(record: ArchivedAssessmentReport, professional: Boolean): String = buildList {
        add(heading(record, professional))
        if (requiresSafetyNotice(record)) add(safetyNotice)
        val sections = displayItems(record, professional)
        if (sections == null) add(unavailable) else {
            record.selectedContext?.let { add("선택한 관계·역할: $it") }
            sections.forEach { section ->
                add(section.title)
                addAll(section.paragraphs)
            }
        }
        if (record.disclaimer.isNotBlank()) { add("알아둘 점"); add(record.disclaimer) }
    }.joinToString("\n\n")
}
