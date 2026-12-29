// App page: 테스트검사 (137)
package com.lovematchai

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Display-only evidence calculated by the same verified generator as the question narrative. */
internal data class TrialReferenceValue(
    val label: String,
    val value: Int,
    val maximum: Int = 100,
    val evidenceCount: Int? = null,
    val unit: String = "%",
    val opposite: String? = null,
    val categoryLabel: String? = null,
    val sourceQuestionId: String? = null
) {
    init {
        require(maximum > 0 && value in 0..maximum)
        require(evidenceCount == null || evidenceCount > 0)
        require(opposite == null || maximum == 100)
        require(categoryLabel == null || (maximum == 4 && opposite == null))
    }
    val fraction: Float get() = value.toFloat() / maximum
    val display: String get() = when {
        categoryLabel != null -> "$label · $categoryLabel"
        opposite != null -> "$label $value% · $opposite ${100 - value}%"
        unit == "%" -> "$label $value%"
        unit == "개" -> "$label $value/${maximum}개"
        else -> "$label $value/$maximum 점"
    }
}

internal data class TrialQuestionReference(
    val title: String,
    val explanation: String,
    val values: List<TrialReferenceValue>
) {
    init { require(values.isNotEmpty()) }
}

internal fun trialLifeReference(values: List<TrialReferenceValue>): List<TrialQuestionReference> =
    if (values.isEmpty()) emptyList() else listOf(TrialQuestionReference(
        "추가 생활 응답",
        "최근 생활 장면의 0–3 선택값을 최대점 대비로 표시합니다. 각각 별개 지표이며 완료된 항목만 표시합니다.",
        values
    ))

@Composable
internal fun TrialQuestionReferences(references: List<TrialQuestionReference>) {
    if (references.isEmpty()) return
    val n = NeonAssessmentDesign
    NeonPanel(accent = n.violet) {
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text("응답으로 확인한 근거", color = n.ink, fontSize = 14.sp,
                fontWeight = FontWeight.Bold)
            references.forEach { reference ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(reference.title, color = n.cyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    reference.values.forEach { value ->
                        Text(value.display, color = n.ink, fontSize = 13.sp, lineHeight = 19.sp,
                            fontWeight = FontWeight.Medium)
                        if (value.categoryLabel != null) {
                            NeonOrdinalCategoryMeter(value.value, n.cyan)
                        } else if (value.opposite != null) {
                            // Positive endpoint on the left; central preference stays exactly central.
                            Canvas(Modifier.fillMaxWidth().height(16.dp)) {
                                val inset = 5.dp.toPx()
                                val left = inset
                                val right = (size.width - inset).coerceAtLeast(left)
                                val mid = (left + right) / 2
                                val y = size.height / 2
                                drawLine(n.cyan.copy(alpha = .6f), Offset(left, y), Offset(mid, y),
                                    4.dp.toPx(), StrokeCap.Round)
                                drawLine(n.violet.copy(alpha = .6f), Offset(mid, y), Offset(right, y),
                                    4.dp.toPx(), StrokeCap.Round)
                                drawLine(n.ink.copy(alpha = .7f), Offset(mid, y - 5.dp.toPx()),
                                    Offset(mid, y + 5.dp.toPx()), 1.dp.toPx())
                                drawCircle(n.ink, 4.dp.toPx(), Offset(left + (right - left) * (1f - value.fraction), y))
                            }
                        } else {
                            NeonVectorMeter(value.fraction, n.cyan, cells = if (value.unit == "개") value.maximum else 20)
                        }
                        value.evidenceCount?.let {
                            Text("근거 문항 ${it}개", color = n.muted, fontSize = 11.sp)
                        }
                    }
                    Text(reference.explanation, color = n.muted, fontSize = 11.sp, lineHeight = 17.sp)
                }
            }
        }
    }
}
