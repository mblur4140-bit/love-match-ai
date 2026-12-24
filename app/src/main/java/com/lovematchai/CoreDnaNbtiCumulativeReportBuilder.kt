package com.lovematchai

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

/**
 * Builds the current CORE DNA report from the newest completed attempt at each stage.
 * Older attempts remain append-only in AssessmentSnapshotStore and are never mutated.
 */
internal object CoreDnaNbtiCumulativeReportBuilder {
    internal data class StageSession(
        val stage: Int,
        val createdAt: Long,
        val questionIds: List<String>,
        val answers: Map<String, Int>
    )

    private val stageWeights = mapOf(1 to 0.20, 2 to 0.30, 3 to 0.50)
    private val axisCodes = listOf("EI", "SN", "TF", "JP")

    fun build(
        context: Context,
        accessToken: String,
        currentStage: Int,
        currentQuestionIds: List<String>,
        currentAnswers: Map<String, Int>
    ): LoveDnaReport? {
        val archived = AssessmentSnapshotStore.load(context, accessToken)
            .filter { it.type == "CORE_DNA" && it.stage in 1..3 }
            .mapNotNull(::toStageSession)

        val current = StageSession(
            stage = currentStage,
            createdAt = Long.MAX_VALUE,
            questionIds = currentQuestionIds,
            answers = currentAnswers.filter { (id, value) ->
                id in currentQuestionIds && value in 1..5
            }
        )
        return build(archived + current)
    }

    /** Reconstructs the cumulative report exactly as it stood when an archived attempt finished. */
    fun buildHistorical(
        context: Context,
        accessToken: String,
        throughTimestamp: Long
    ): LoveDnaReport? {
        val sessions = AssessmentSnapshotStore.load(context, accessToken)
            .filter { it.type == "CORE_DNA" && it.stage in 1..3 && it.createdAt <= throughTimestamp }
            .mapNotNull(::toStageSession)
        return build(sessions)
    }

    private fun toStageSession(snapshot: AssessmentSnapshotStore.Snapshot): StageSession? {
        val idsJson = snapshot.payload.optJSONArray("questionIds") ?: JSONArray()
        val ids = (0 until idsJson.length()).mapNotNull { index ->
            idsJson.optString(index).takeIf { it.isNotBlank() }
        }
        val answerJson = snapshot.payload.optJSONObject("answers") ?: JSONObject()
        val answers = ids.mapNotNull { id ->
            val value = answerJson.optInt(id, 0)
            if (value in 1..5) id to value else null
        }.toMap()
        return if (ids.isEmpty() || answers.isEmpty()) null
        else StageSession(snapshot.stage, snapshot.createdAt, ids, answers)
    }

    /** Pure builder kept separate so stage replacement and weighting can be unit-tested. */
    internal fun build(sessions: List<StageSession>): LoveDnaReport? {
        val latestByStage = sessions
            .filter { it.stage in 1..3 && it.questionIds.isNotEmpty() }
            .groupBy { it.stage }
            .mapValues { (_, attempts) -> attempts.maxByOrNull { it.createdAt }!! }
        if (latestByStage.isEmpty()) return null

        // If a question is ever reused after the rotation pool is exhausted, the newest
        // completed attempt owns that answer. Question IDs are therefore counted once.
        val answerById = linkedMapOf<String, Int>()
        val stageByQuestionId = mutableMapOf<String, Int>()
        val questionById = AssessmentQuestionRotation.allQuestions.associateBy { it.id }
        latestByStage.values.sortedBy { it.createdAt }.forEach { session ->
            session.questionIds.forEach { id ->
                val value = session.answers[id]
                if (value != null && value in 1..5 && id in questionById) {
                    answerById[id] = value
                    stageByQuestionId[id] = session.stage
                }
            }
        }
        if (answerById.isEmpty()) return null

        val selectedQuestions = answerById.keys.mapNotNull(questionById::get)
        val base = LoveDnaEngine.buildReport(
            depth = 2,
            answers = answerById.map { (id, value) -> LoveAnswer(id, value) },
            selectedQuestions = selectedQuestions
        )
        val baseNbti = base.nbtiResult ?: return base
        val weightedAxes = baseNbti.axes.mapIndexed { index, axis ->
            val axisCode = axisCodes[index]
            val stagePercentages = latestByStage.keys.sorted().mapNotNull { stage ->
                val values = selectedQuestions.asSequence()
                    .filter { it.nbtiAxis == axisCode && stageByQuestionId[it.id] == stage }
                    .mapNotNull { question ->
                        val raw = answerById[question.id] ?: return@mapNotNull null
                        question.answerOptions.firstOrNull { it.value == raw }
                            ?.nbtiScoreValue?.coerceIn(1, 5) ?: raw.coerceIn(1, 5)
                    }.toList()
                if (values.isEmpty()) null
                else stage to (((values.average() - 1.0) * 25.0).roundToInt().coerceIn(0, 100))
            }
            val totalWeight = stagePercentages.sumOf { stageWeights[it.first] ?: 0.0 }
            val weightedPercent = if (totalWeight <= 0.0) axis.rightPercent else {
                (stagePercentages.sumOf { (stage, percent) ->
                    percent * (stageWeights[stage] ?: 0.0)
                } / totalWeight).roundToInt().coerceIn(0, 100)
            }
            axis.copy(
                rightPercent = weightedPercent,
                preference = if (weightedPercent >= 50) axis.rightCode else axis.leftCode
            )
        }
        val weightedNbti = baseNbti.copy(
            type = weightedAxes.joinToString("") { it.preference.toString() },
            axes = weightedAxes
        )
        val stageResults = latestByStage.values.sortedBy { it.stage }.mapNotNull { session ->
            val stageQuestions = session.questionIds.mapNotNull(questionById::get)
            val stageAnswers = session.answers.filterKeys { id -> stageQuestions.any { it.id == id } }
            val stageReport = LoveDnaEngine.buildReport(
                depth = session.stage - 1,
                answers = stageAnswers.map { (id, value) -> LoveAnswer(id, value) },
                selectedQuestions = stageQuestions
            )
            val stageNbti = stageReport.nbtiResult ?: return@mapNotNull null
            CoreDnaNbtiStageResult(
                stage = session.stage,
                label = when (session.stage) {
                    1 -> "기본 성향"
                    2 -> "관계 패턴"
                    else -> "심층 분석"
                },
                type = stageNbti.type,
                answeredCount = stageNbti.answeredCount,
                dimensions = stageReport.dimensions.map { result ->
                    CoreDnaNbtiStageDimensionResult(
                        dimensionId = result.dimension.id,
                        title = result.dimension.title,
                        rightPercent = result.rightPercent,
                        answeredCount = stageReport.responses.count { it.dimensionId == result.dimension.id }
                    )
                },
                axes = stageNbti.axes.map { axis ->
                    CoreDnaNbtiStageAxisResult(
                        axis = axis.axis,
                        preference = axis.preference,
                        rightPercent = axis.rightPercent
                    )
                }
            )
        }
        return base.copy(nbtiResult = weightedNbti, nbtiStageResults = stageResults)
    }
}
