// App page: 테스트검사 (137)
package com.lovematchai

/** Saved answers only; no interpretation, scoring changes, or report text shared between tests. */
internal class DraftTrialEvidence private constructor(
    private val rows: Map<String, ArchivedAnswerEvidence>,
    val context: String?,
    private val test: DraftTest
) {
    fun high(vararg ids: String) = ids.isNotEmpty() && ids.all { (rows[it]?.interpretedScore ?: -1.0) >= 3.0 }
    fun low(vararg ids: String) = ids.isNotEmpty() && ids.all { rows[it]?.interpretedScore?.let { score -> score <= 1.0 } == true }
    fun known(vararg ids: String) = ids.all { rows[it]?.interpretedScore != null }
    fun selected(id: String, optionText: String) = rows[id]?.selectedTexts?.contains(optionText) == true
    fun safetyConcern(id: String) = rows[id]?.safetyConcern == true
    fun labels(ids: List<String>) = ids.flatMap { id ->
        rows[id]?.selectedTexts.orEmpty().map { "$id: " + it.substringBefore(" · ") }
    }
    fun item(id: String, ids: List<String>, body: String, observation: String, gaps: List<String> = emptyList(),
             contextIds: List<String> = emptyList(), firstAnswerScope: String = ""): DraftTrialSection {
        val bodyParagraphs = if (known(*ids.toTypedArray())) body.split("\n\n")
            else listOf("이 주제의 일부 응답이 판단하기 어렵거나 점수로 구분되지 않아 단정하지 않습니다.")
        // A direct diagnosis question or urgent safety message must remain visible even in the
        // general edition, which displays only the verified first answer for these routes.
        val paragraphs = if (firstAnswerScope.isBlank()) bodyParagraphs
            else listOf(bodyParagraphs.first() + " " + firstAnswerScope) + bodyParagraphs.drop(1)
        return DraftTrialSection(id, (ids + contextIds).distinct(), paragraphs + observation,
            labels((ids + contextIds).distinct()), gaps, DraftQuestionCharts.build(test, id, ids, rows))
    }
    companion object {
        fun read(report: ArchivedAssessmentReport): DraftTrialEvidence? {
            val test = DraftAssessmentBank.tests.firstOrNull { it.route == report.route } ?: return null
            if (report.sample || report.preview || report.total != test.questions.size ||
                report.answered != test.questions.size || report.answerEvidence.size != test.questions.size) return null
            val rows = report.answerEvidence.associateBy { it.questionId }
            if (rows.size != test.questions.size) return null
            for (q in test.questions) {
                val e = rows[q.id] ?: return null
                val rule = DraftAssessmentEngine.ruleFor(test, q)
                if (e.prompt != q.prompt || e.domain != q.domain ||
                    e.metric != rule.metric.name || e.meaning != rule.meaning.name ||
                    e.selectedTexts.isEmpty() || e.selectedTexts.distinct().size != e.selectedTexts.size) return null
                val options = e.selectedTexts.map { value -> rule.options.singleOrNull { it.text == value } ?: return null }
                if (rule.mode == DraftAnswerMode.SINGLE_CHOICE && options.size != 1) return null
                val indexes = options.map { rule.options.indexOf(it) }
                if (indexes.size > 1 && indexes.any { it in rule.exclusiveOptionIndexes }) return null
                val raw = options.mapNotNull { it.score }
                val scores = if (rule.polarity == DraftScorePolarity.NONE) emptyList() else raw.map { it.toDouble() }
                val expected = if (scores.isEmpty()) null else scores.map {
                    if (rule.polarity == DraftScorePolarity.REVERSE) 4.0 - it else it
                }.average()
                if (e.selectedScores != scores || e.interpretedScore != expected ||
                    e.safetyConcern != options.any { it.safetyConcern }) return null
            }
            if (test.contextOptions.isNotEmpty() && report.selectedContext != null &&
                report.selectedContext !in test.contextOptions && report.selectedContext != "가상의 상황") return null
            return DraftTrialEvidence(rows, report.selectedContext, test)
        }
    }
}

internal data class DraftTrialSection(
    val id: String,
    val evidenceIds: List<String>,
    val paragraphs: List<String>,
    val evidenceLabels: List<String>,
    // Proposed direct measurements: not administered, scored or used to infer answers.
    val proposedDirectQuestions: List<String>,
    val references: List<TrialQuestionReference> = emptyList()
)
