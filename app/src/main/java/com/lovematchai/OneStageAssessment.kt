// App page: 홈·검사 허브 — NBTI·ADHD·사이코패스 단일검사
package com.lovematchai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class OneStageTestId(val title: String, val description: String) {
    NBTI("NBTI 성향 검사", "일상 속 선택을 통해 네 가지 성향 축을 살펴봅니다."),
    ADHD("ADHD 성향 체크", "주의·실행과 활동 조절에서 나타나는 생활 패턴을 돌아봅니다."),
    PSYCHOPATHY("사이코패스 성향 체크", "대인관계·감정·선택에서 나타나는 자기보고 경향을 살펴봅니다.")
}

internal data class OneStageChoice(val label: String, val text: String, val signal: Int)
internal data class OneStageQuestion(val id: String, val domain: String, val prompt: String, val choices: List<OneStageChoice>)
internal data class OneStageAnswerEvidence(
    val questionId: String,
    val prompt: String,
    val selectedText: String,
    val questionTags: AssessmentQuestionTags,
    val choiceTags: AssessmentChoiceTags
)
internal data class OneStageDomainResult(
    val domain: String,
    val meanSignal: Double,
    val selectedTexts: List<String>,
    val contextTags: Set<String>,
    val responseMetrics: Set<EvidenceMetric>,
    val evidence: List<OneStageAnswerEvidence>
)
internal data class OneStageProfileContrast(
    val strongerDomain: String,
    val weakerDomain: String,
    val difference: Double
)
internal data class OneStageResult(val domains: List<OneStageDomainResult>, val generalText: String, val professionalText: String)

internal object OneStageQuestionBank {
    private fun gradedChoices(vararg texts: String): List<OneStageChoice> =
        texts.mapIndexed { index, text -> OneStageChoice("ABCDE"[index].toString(), text, index) }

    val all: List<OneStageQuestion> = listOf(
        OneStageQuestion("NBTI-01", "EI", "처음 만난 사람들과 함께하는 모임에 도착했을 때, 보통 어떻게 시작하나요?", listOf(
            OneStageChoice("A", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("B", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("C", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("D", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("E", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
        )),
        OneStageQuestion("NBTI-02", "EI", "새로운 아이디어가 떠올랐을 때, 생각을 발전시키는 데 가장 도움이 되는 방식은 무엇인가요?", listOf(
            OneStageChoice("A", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("B", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("C", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("D", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("E", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
        )),
        OneStageQuestion("NBTI-03", "EI", "바쁜 하루를 보낸 뒤 저녁 시간이 생기면, 어떻게 쉬는 편인가요?", listOf(
            OneStageChoice("A", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("B", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("C", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("D", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("E", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
        )),
        OneStageQuestion("NBTI-04", "EI", "회의나 모임에서 의견을 내야 할 때, 보통 어떤 순서로 생각하나요?", listOf(
            OneStageChoice("A", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("B", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("C", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("D", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("E", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
        )),
        OneStageQuestion("NBTI-05", "EI", "주말에 친구들과 약속을 잡을 때, 어떤 방식이 더 자연스러운가요?", listOf(
            OneStageChoice("A", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("B", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("C", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("D", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("E", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
        )),
        OneStageQuestion("NBTI-06", "EI", "좋은 소식이 생겼을 때, 가장 먼저 하고 싶은 행동은 무엇인가요?", listOf(
            OneStageChoice("A", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("B", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("C", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("D", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("E", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
        )),
        OneStageQuestion("NBTI-07", "EI", "어려운 문제를 만났을 때, 해결 실마리를 찾는 데 도움이 되는 것은 무엇인가요?", listOf(
            OneStageChoice("A", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("B", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("C", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("D", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("E", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
        )),
        OneStageQuestion("NBTI-08", "EI", "여러 사람이 함께하는 활동에서 시간이 길어질수록 어떤 변화가 생기나요?", listOf(
            OneStageChoice("A", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("B", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("C", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("D", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("E", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
        )),
        OneStageQuestion("NBTI-09", "EI", "낯선 장소를 여행할 때, 현지 사람들과 어울리는 방식은 어떤가요?", listOf(
            OneStageChoice("A", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("B", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("C", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("D", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("E", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
        )),
        OneStageQuestion("NBTI-10", "EI", "친구와 의견이 달라졌을 때, 보통 언제 대화를 시작하나요?", listOf(
            OneStageChoice("A", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("B", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("C", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("D", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("E", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
        )),
        OneStageQuestion("NBTI-11", "EI", "혼자 맡은 일을 진행하다 막혔을 때, 다음 행동은 무엇인가요?", listOf(
            OneStageChoice("A", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("B", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("C", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("D", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("E", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
        )),
        OneStageQuestion("NBTI-12", "EI", "새로운 취미 모임에 참여한다면, 어떤 참여 방식이 편한가요?", listOf(
            OneStageChoice("A", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("B", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("C", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("D", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("E", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
        )),
        OneStageQuestion("NBTI-13", "EI", "하루 일정에 갑자기 빈 시간이 생기면, 그 시간을 어떻게 보내고 싶나요?", listOf(
            OneStageChoice("A", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("B", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("C", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("D", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("E", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
        )),
        OneStageQuestion("NBTI-14", "EI", "다른 사람에게 설명해야 할 내용을 준비할 때, 어떤 방법을 선호하나요?", listOf(
            OneStageChoice("A", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("B", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("C", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("D", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("E", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
        )),
        OneStageQuestion("NBTI-15", "EI", "팀으로 무언가를 만들 때, 가장 자연스럽게 맡게 되는 역할은 무엇인가요?", listOf(
            OneStageChoice("A", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("B", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("C", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("D", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("E", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
        )),
        OneStageQuestion("NBTI-16", "EI", "복잡한 생각이 머릿속에 많을 때, 생각을 정돈하는 데 무엇이 도움이 되나요?", listOf(
            OneStageChoice("A", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("B", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("C", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("D", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("E", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
        )),
        OneStageQuestion("NBTI-17", "EI", "사람들과 즐거운 시간을 보낸 다음 날, 보통 어떤 상태인가요?", listOf(
            OneStageChoice("A", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("B", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("C", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("D", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("E", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
        )),
        OneStageQuestion("NBTI-18", "EI", "누군가 갑자기 의견을 물으면, 어떻게 답을 만들어 가나요?", listOf(
            OneStageChoice("A", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("B", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("C", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("D", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("E", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
        )),
        OneStageQuestion("NBTI-19", "EI", "새로운 사람에게 나를 소개해야 한다면, 어떻게 말문을 여나요?", listOf(
            OneStageChoice("A", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
            OneStageChoice("B", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("C", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("D", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("E", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
        )),
        OneStageQuestion("NBTI-20", "EI", "하루를 마무리하며 오늘 있었던 일을 돌아볼 때, 어떤 방식이 편한가요?", listOf(
            OneStageChoice("A", "충분히 혼자 정리한 다음 참여하는 편이 편하고 긴 교류 뒤에는 회복 시간이 필요하다.", -2),
            OneStageChoice("B", "사람들과 바로 나누고 반응을 주고받으면서 생각과 의욕을 키운다.", 2),
            OneStageChoice("C", "가까운 한두 사람과 먼저 이야기한 뒤 혼자 정리한다.", 1),
            OneStageChoice("D", "상대·주제·컨디션에 따라 대화와 혼자 생각하기를 섞는다.", 0),
            OneStageChoice("E", "혼자 생각을 정리한 뒤 필요한 내용만 다른 사람과 나눈다.", -1),
        )),
        OneStageQuestion("NBTI-21", "SN", "처음 사용하는 기기의 설명서를 볼 때, 어떤 부분부터 확인하나요?", listOf(
            OneStageChoice("A", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("B", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("C", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("D", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("E", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
        )),
        OneStageQuestion("NBTI-22", "SN", "처음 배우는 주제를 이해할 때, 어떤 설명이 가장 잘 와닿나요?", listOf(
            OneStageChoice("A", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("B", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("C", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("D", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("E", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
        )),
        OneStageQuestion("NBTI-23", "SN", "오래전 기억을 떠올릴 때, 무엇이 먼저 생각나나요?", listOf(
            OneStageChoice("A", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("B", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("C", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("D", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("E", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
        )),
        OneStageQuestion("NBTI-24", "SN", "처음 만드는 요리를 따라 할 때, 어떤 방식으로 진행하나요?", listOf(
            OneStageChoice("A", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("B", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("C", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("D", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("E", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
        )),
        OneStageQuestion("NBTI-25", "SN", "흥미로운 이야기를 들었을 때, 무엇이 가장 궁금해지나요?", listOf(
            OneStageChoice("A", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("B", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("C", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("D", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("E", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
        )),
        OneStageQuestion("NBTI-26", "SN", "복잡한 문제를 해결해야 할 때, 어디서부터 살펴보나요?", listOf(
            OneStageChoice("A", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("B", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("C", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("D", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("E", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
        )),
        OneStageQuestion("NBTI-27", "SN", "앞으로 하고 싶은 일을 생각할 때, 무엇을 먼저 떠올리나요?", listOf(
            OneStageChoice("A", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("B", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("C", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("D", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("E", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
        )),
        OneStageQuestion("NBTI-28", "SN", "영화나 책을 본 뒤 다른 사람과 이야기할 때, 무엇을 주로 말하나요?", listOf(
            OneStageChoice("A", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("B", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("C", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("D", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("E", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
        )),
        OneStageQuestion("NBTI-29", "SN", "새로운 물건을 사기 전에 후기를 볼 때, 어떤 정보가 중요하나요?", listOf(
            OneStageChoice("A", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("B", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("C", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("D", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("E", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
        )),
        OneStageQuestion("NBTI-30", "SN", "업무나 과제를 시작할 때, 무엇을 먼저 파악하나요?", listOf(
            OneStageChoice("A", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("B", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("C", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("D", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("E", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
        )),
        OneStageQuestion("NBTI-31", "SN", "처음 가는 곳으로 이동할 때, 어떤 안내가 가장 편한가요?", listOf(
            OneStageChoice("A", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("B", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("C", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("D", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("E", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
        )),
        OneStageQuestion("NBTI-32", "SN", "누군가 경험담을 들려줄 때, 무엇에 더 집중하나요?", listOf(
            OneStageChoice("A", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("B", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("C", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("D", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("E", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
        )),
        OneStageQuestion("NBTI-33", "SN", "여러 숫자나 자료를 살펴볼 때, 무엇을 먼저 찾나요?", listOf(
            OneStageChoice("A", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("B", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("C", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("D", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("E", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
        )),
        OneStageQuestion("NBTI-34", "SN", "새로운 앱이나 도구를 익힐 때, 어떤 접근을 하나요?", listOf(
            OneStageChoice("A", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("B", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("C", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("D", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("E", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
        )),
        OneStageQuestion("NBTI-35", "SN", "누군가에게 선물을 고를 때, 어떤 점을 먼저 생각하나요?", listOf(
            OneStageChoice("A", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("B", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("C", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("D", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("E", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
        )),
        OneStageQuestion("NBTI-36", "SN", "다른 사람에게 어떤 개념을 설명해야 할 때, 어떻게 전달하나요?", listOf(
            OneStageChoice("A", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("B", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("C", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("D", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("E", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
        )),
        OneStageQuestion("NBTI-37", "SN", "여행지를 고를 때, 어떤 정보가 선택에 가장 크게 작용하나요?", listOf(
            OneStageChoice("A", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("B", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("C", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("D", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("E", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
        )),
        OneStageQuestion("NBTI-38", "SN", "새로운 장소에 도착했을 때, 주변을 어떻게 살펴보나요?", listOf(
            OneStageChoice("A", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("B", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("C", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("D", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("E", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
        )),
        OneStageQuestion("NBTI-39", "SN", "선택지가 여러 개일 때, 무엇을 비교해 결정하나요?", listOf(
            OneStageChoice("A", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
            OneStageChoice("B", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("C", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("D", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("E", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
        )),
        OneStageQuestion("NBTI-40", "SN", "일을 하다가 예상과 다른 결과가 나왔을 때, 어떻게 이해하나요?", listOf(
            OneStageChoice("A", "현재 보이는 사실보다 숨은 패턴·의미·앞으로의 가능성을 먼저 떠올린다.", -2),
            OneStageChoice("B", "확인 가능한 사실과 구체적인 사례부터 살피고 실제 적용 여부를 확인한다.", 2),
            OneStageChoice("C", "구체적인 정보로 기본을 잡은 뒤 관련 의미와 가능성을 넓혀 본다.", 1),
            OneStageChoice("D", "상황에 따라 세부 정보와 전체 맥락 중 필요한 쪽을 먼저 본다.", 0),
            OneStageChoice("E", "개별 사실보다 정보 사이의 관계와 반복되는 흐름을 먼저 연결한다.", -1),
        )),
        OneStageQuestion("NBTI-41", "TF", "팀원과 의견이 다를 때, 어떤 기준으로 결론을 찾나요?", listOf(
            OneStageChoice("A", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("B", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("C", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("D", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("E", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
        )),
        OneStageQuestion("NBTI-42", "TF", "친구가 실수로 약속을 지키지 못했을 때, 무엇을 먼저 확인하나요?", listOf(
            OneStageChoice("A", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("B", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("C", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("D", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("E", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
        )),
        OneStageQuestion("NBTI-43", "TF", "가까운 사람이 속상한 일을 털어놓으면, 어떤 반응을 먼저 보이나요?", listOf(
            OneStageChoice("A", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("B", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("C", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("D", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("E", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
        )),
        OneStageQuestion("NBTI-44", "TF", "한정된 시간과 자원을 여러 사람에게 나눠야 한다면, 어떻게 정하나요?", listOf(
            OneStageChoice("A", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("B", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("C", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("D", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("E", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
        )),
        OneStageQuestion("NBTI-45", "TF", "누군가 내게 개선점을 말해 주었을 때, 무엇을 먼저 살피나요?", listOf(
            OneStageChoice("A", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("B", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("C", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("D", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("E", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
        )),
        OneStageQuestion("NBTI-46", "TF", "마감이 촉박한 상황에서 팀의 우선순위를 정해야 한다면, 무엇을 보나요?", listOf(
            OneStageChoice("A", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("B", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("C", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("D", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("E", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
        )),
        OneStageQuestion("NBTI-47", "TF", "규칙을 그대로 적용하기 어려운 예외 상황이 생기면 어떻게 하나요?", listOf(
            OneStageChoice("A", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("B", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("C", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("D", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("E", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
        )),
        OneStageQuestion("NBTI-48", "TF", "함께 일할 사람을 선택해야 할 때, 어떤 점을 중요하게 보나요?", listOf(
            OneStageChoice("A", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("B", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("C", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("D", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("E", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
        )),
        OneStageQuestion("NBTI-49", "TF", "갈등이 생긴 뒤 관계를 회복하려면 무엇이 가장 필요하다고 생각하나요?", listOf(
            OneStageChoice("A", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("B", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("C", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("D", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("E", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
        )),
        OneStageQuestion("NBTI-50", "TF", "내가 누군가에게 사과해야 하는 상황이라면, 무엇을 먼저 하나요?", listOf(
            OneStageChoice("A", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("B", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("C", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("D", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("E", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
        )),
        OneStageQuestion("NBTI-51", "TF", "다른 사람이 내 결정에 서운함을 표현하면, 어떻게 대응하나요?", listOf(
            OneStageChoice("A", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("B", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("C", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("D", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("E", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
        )),
        OneStageQuestion("NBTI-52", "TF", "모두가 원하는 것을 얻기 어려운 상황에서 어떤 결정을 선호하나요?", listOf(
            OneStageChoice("A", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("B", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("C", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("D", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("E", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
        )),
        OneStageQuestion("NBTI-53", "TF", "고객이나 동료가 불만을 강하게 표현하면 무엇부터 확인하나요?", listOf(
            OneStageChoice("A", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("B", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("C", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("D", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("E", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
        )),
        OneStageQuestion("NBTI-54", "TF", "같은 실수를 한 사람과 처음 실수한 사람을 다르게 대해야 할까요?", listOf(
            OneStageChoice("A", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("B", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("C", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("D", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("E", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
        )),
        OneStageQuestion("NBTI-55", "TF", "친구가 중요한 선택을 앞두고 조언을 구하면 어떤 도움을 주나요?", listOf(
            OneStageChoice("A", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("B", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("C", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("D", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("E", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
        )),
        OneStageQuestion("NBTI-56", "TF", "팀의 목표와 한 사람의 사정이 충돌하면 무엇을 먼저 살피나요?", listOf(
            OneStageChoice("A", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("B", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("C", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("D", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("E", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
        )),
        OneStageQuestion("NBTI-57", "TF", "맡은 일을 끝내지 못한 사람이 있을 때, 어떻게 대응하나요?", listOf(
            OneStageChoice("A", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("B", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("C", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("D", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("E", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
        )),
        OneStageQuestion("NBTI-58", "TF", "성과를 평가해야 할 때 어떤 자료를 가장 중요하게 보나요?", listOf(
            OneStageChoice("A", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("B", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("C", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("D", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("E", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
        )),
        OneStageQuestion("NBTI-59", "TF", "누군가 한 약속을 지키지 못했을 때 무엇이 중요하다고 생각하나요?", listOf(
            OneStageChoice("A", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
            OneStageChoice("B", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("C", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("D", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("E", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
        )),
        OneStageQuestion("NBTI-60", "TF", "가족이나 친구와 중요한 결정을 함께 내려야 한다면 어떻게 하나요?", listOf(
            OneStageChoice("A", "각자의 감정·가치·관계 맥락을 충분히 이해해 모두가 받아들일 방법을 찾는다.", -2),
            OneStageChoice("B", "누구에게나 적용할 기준과 근거, 결과의 일관성을 먼저 따진다.", 2),
            OneStageChoice("C", "원칙과 근거를 중심에 두되 관련된 사람에게 미칠 영향도 조정한다.", 1),
            OneStageChoice("D", "결정의 성격에 따라 객관적 기준과 사람들의 상황을 비슷하게 살핀다.", 0),
            OneStageChoice("E", "사람들의 입장과 관계에 미칠 영향을 먼저 보고 기준을 조정할 여지를 찾는다.", -1),
        )),
        OneStageQuestion("NBTI-61", "JP", "중요한 제출 기한이 일주일 뒤라면, 보통 어떻게 준비하나요?", listOf(
            OneStageChoice("A", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("B", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("C", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("D", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("E", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
        )),
        OneStageQuestion("NBTI-62", "JP", "여행을 떠나기 전, 어느 정도까지 일정을 정해 두나요?", listOf(
            OneStageChoice("A", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("B", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("C", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("D", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("E", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
        )),
        OneStageQuestion("NBTI-63", "JP", "쉬는 날에 하고 싶은 일이 여러 개라면 어떻게 시간을 보내나요?", listOf(
            OneStageChoice("A", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("B", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("C", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("D", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("E", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
        )),
        OneStageQuestion("NBTI-64", "JP", "약속 장소나 시간이 갑자기 바뀌면 어떻게 대응하나요?", listOf(
            OneStageChoice("A", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("B", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("C", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("D", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("E", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
        )),
        OneStageQuestion("NBTI-65", "JP", "해야 할 일이 여러 개 쌓였을 때 무엇부터 시작하나요?", listOf(
            OneStageChoice("A", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("B", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("C", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("D", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("E", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
        )),
        OneStageQuestion("NBTI-66", "JP", "물건을 사기 전에 비교할 항목이 많다면 어떻게 결정하나요?", listOf(
            OneStageChoice("A", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("B", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("C", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("D", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("E", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
        )),
        OneStageQuestion("NBTI-67", "JP", "외출이나 중요한 만남을 앞두고 언제 준비하나요?", listOf(
            OneStageChoice("A", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("B", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("C", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("D", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("E", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
        )),
        OneStageQuestion("NBTI-68", "JP", "한 달 동안 해야 할 일이 생기면 어떻게 관리하나요?", listOf(
            OneStageChoice("A", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("B", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("C", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("D", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("E", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
        )),
        OneStageQuestion("NBTI-69", "JP", "선택지가 여러 개이고 마감은 아직 멀다면 어떻게 하나요?", listOf(
            OneStageChoice("A", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("B", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("C", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("D", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("E", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
        )),
        OneStageQuestion("NBTI-70", "JP", "새로운 프로젝트를 맡으면 첫날 무엇을 하나요?", listOf(
            OneStageChoice("A", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("B", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("C", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("D", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("E", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
        )),
        OneStageQuestion("NBTI-71", "JP", "여행 가방을 쌀 때 어떤 순서로 준비하나요?", listOf(
            OneStageChoice("A", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("B", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("C", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("D", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("E", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
        )),
        OneStageQuestion("NBTI-72", "JP", "회의나 모임에 참석하기 전에 무엇을 준비하나요?", listOf(
            OneStageChoice("A", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("B", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("C", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("D", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("E", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
        )),
        OneStageQuestion("NBTI-73", "JP", "진행 중인 일이 예상보다 늦어지면 어떻게 하나요?", listOf(
            OneStageChoice("A", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("B", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("C", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("D", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("E", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
        )),
        OneStageQuestion("NBTI-74", "JP", "오랫동안 이루고 싶은 목표가 생기면 어떻게 움직이나요?", listOf(
            OneStageChoice("A", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("B", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("C", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("D", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("E", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
        )),
        OneStageQuestion("NBTI-75", "JP", "집안일이나 반복적인 일을 처리할 때 어떤 방법이 편한가요?", listOf(
            OneStageChoice("A", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("B", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("C", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("D", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("E", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
        )),
        OneStageQuestion("NBTI-76", "JP", "이미 세운 계획에 새로운 정보가 들어오면 어떻게 하나요?", listOf(
            OneStageChoice("A", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("B", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("C", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("D", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("E", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
        )),
        OneStageQuestion("NBTI-77", "JP", "하루에 특별한 일정이 없을 때 어떻게 보내나요?", listOf(
            OneStageChoice("A", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("B", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("C", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("D", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("E", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
        )),
        OneStageQuestion("NBTI-78", "JP", "과제나 업무의 세부 방법이 정해지지 않았다면 어떻게 하나요?", listOf(
            OneStageChoice("A", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("B", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("C", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("D", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("E", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
        )),
        OneStageQuestion("NBTI-79", "JP", "병원이나 관공서처럼 시간을 맞춰야 하는 약속은 어떻게 관리하나요?", listOf(
            OneStageChoice("A", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
            OneStageChoice("B", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("C", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("D", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("E", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
        )),
        OneStageQuestion("NBTI-80", "JP", "여러 사람과 함께 행사를 준비할 때 어떤 진행 방식이 편한가요?", listOf(
            OneStageChoice("A", "가능성을 열어 두고 마지막 정보까지 살핀 뒤 자연스럽게 결정하는 편이 편하다.", -2),
            OneStageChoice("B", "목표와 순서를 먼저 정하고 정한 일정에 맞춰 끝내야 마음이 놓인다.", 2),
            OneStageChoice("C", "대략적인 계획과 마감 기준을 세운 뒤 필요한 부분만 바꾼다.", 1),
            OneStageChoice("D", "일의 성격에 따라 미리 정할 부분과 열어 둘 부분을 나눈다.", 0),
            OneStageChoice("E", "큰 방향만 잡고 세부 순서와 방법은 진행하면서 조정한다.", -1),
        )),
        OneStageQuestion("ADHD-01", "주의 유지", "책이나 자료를 읽다가 중요한 내용을 놓쳤다는 걸 뒤늦게 알아차리면 어떻게 하나요?", listOf(
            OneStageChoice("A", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("B", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("C", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("D", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("E", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
        )),
        OneStageQuestion("ADHD-02", "주의 유지", "누군가 설명을 길게 해 줄 때 내용을 따라가는 방식은 어떤가요?", listOf(
            OneStageChoice("A", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("B", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("C", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("D", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("E", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
        )),
        OneStageQuestion("ADHD-03", "주의 유지", "반복적이거나 익숙한 일을 할 때 집중을 유지하려면 무엇이 필요한가요?", listOf(
            OneStageChoice("A", "반복적인 일에서도 별도 장치 없이 정해 둔 순서대로 집중을 유지한다.", 0),
            OneStageChoice("B", "중간에 짧게 쉬거나 체크 표시를 하면 반복 작업의 흐름을 안정적으로 이어 간다.", 1),
            OneStageChoice("C", "흥미와 과제 길이에 따라 단조로운 작업의 집중 정도가 달라 방식을 조정한다.", 2),
            OneStageChoice("D", "단조로운 일이 길어지면 딴생각이나 주변 자극으로 집중 흐름이 자주 끊긴다.", 3),
            OneStageChoice("E", "반복 작업의 시작과 유지를 혼자 이어가기 어려워 외부 확인이나 마감 압박에 의존한다.", 4),
        )),
        OneStageQuestion("ADHD-04", "정리·작업기억", "외출할 때 챙겨야 할 물건이 여러 개라면 어떻게 준비하나요?", listOf(
            OneStageChoice("A", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("B", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("C", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("D", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("E", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
        )),
        OneStageQuestion("ADHD-05", "정리·작업기억", "하던 일을 잠시 멈추고 다른 일을 부탁받으면 어떻게 되나요?", listOf(
            OneStageChoice("A", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("B", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("C", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("D", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("E", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
        )),
        OneStageQuestion("ADHD-06", "정리·작업기억", "일정이나 해야 할 일을 기억해야 할 때 어떤 방법을 쓰나요?", listOf(
            OneStageChoice("A", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("B", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("C", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("D", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("E", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
        )),
        OneStageQuestion("ADHD-07", "시작·마무리", "중요하지만 재미는 적은 일을 시작해야 할 때 어떻게 하나요?", listOf(
            OneStageChoice("A", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("B", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("C", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("D", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("E", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
        )),
        OneStageQuestion("ADHD-08", "시작·마무리", "여러 단계로 된 일을 끝까지 마무리할 때 어떤 어려움이 있나요?", listOf(
            OneStageChoice("A", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("B", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("C", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("D", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("E", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
        )),
        OneStageQuestion("ADHD-09", "시작·마무리", "마감이 충분히 남은 과제를 받으면 보통 언제 시작하나요?", listOf(
            OneStageChoice("A", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("B", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("C", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("D", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("E", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
        )),
        OneStageQuestion("ADHD-10", "활동 조절", "조용히 앉아 있어야 하는 시간이 길어지면 몸이나 마음이 어떻게 반응하나요?", listOf(
            OneStageChoice("A", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("B", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("C", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("D", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("E", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
        )),
        OneStageQuestion("ADHD-11", "활동 조절", "차례를 기다리거나 천천히 진행해야 하는 상황에서 어떻게 보내나요?", listOf(
            OneStageChoice("A", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("B", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("C", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("D", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("E", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
        )),
        OneStageQuestion("ADHD-12", "활동 조절", "하루 중 가만히 쉬는 시간에도 무언가 계속 하고 싶어질 때가 있나요?", listOf(
            OneStageChoice("A", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("B", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("C", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("D", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("E", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
        )),
        OneStageQuestion("ADHD-13", "즉각 반응·충동 조절", "대화 중 떠오른 말을 상대가 끝내기 전에 하고 싶어지면 어떻게 하나요?", listOf(
            OneStageChoice("A", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("B", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("C", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("D", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("E", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
        )),
        OneStageQuestion("ADHD-14", "즉각 반응·충동 조절", "온라인이나 매장에서 마음에 드는 것을 발견하면 어떻게 결정하나요?", listOf(
            OneStageChoice("A", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("B", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("C", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("D", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("E", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
        )),
        OneStageQuestion("ADHD-15", "즉각 반응·충동 조절", "화가 나거나 답답할 때 바로 행동하기 전에 어떻게 하나요?", listOf(
            OneStageChoice("A", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("B", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("C", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("D", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("E", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
        )),
        OneStageQuestion("ADHD-16", "기다림·전환", "하던 일에 몰입했는데 갑자기 다른 일을 해야 하면 어떻게 바꾸나요?", listOf(
            OneStageChoice("A", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("B", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("C", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("D", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("E", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
        )),
        OneStageQuestion("ADHD-17", "기다림·전환", "대화나 활동에서 내 차례가 오기까지 기다릴 때 어떤가요?", listOf(
            OneStageChoice("A", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
            OneStageChoice("B", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("C", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("D", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("E", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
        )),
        OneStageQuestion("ADHD-18", "기다림·전환", "예정에 없던 요청이 들어와 하던 일을 바꿔야 할 때 어떻게 되나요?", listOf(
            OneStageChoice("A", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("B", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("C", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("D", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("E", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
        )),
        OneStageQuestion("PSY-01", "자기중심성", "여러 사람이 함께 정한 계획이 내 생각과 다르게 진행될 때 어떻게 하나요?", listOf(
            OneStageChoice("A", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("B", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("C", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("D", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("E", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
        )),
        OneStageQuestion("PSY-02", "자기중심성", "친구가 도움을 요청했지만 내 일정도 바쁜 상황이라면 어떻게 하나요?", listOf(
            OneStageChoice("A", "실행 전에 필요한 준비와 내 여건을 간단히 확인한다.", 1),
            OneStageChoice("B", "하고 싶은 마음이 커도 일정·비용·함께할 사람에게 미칠 영향 중 중요한 조건을 살핀다.", 2),
            OneStageChoice("C", "먼저 실행 방향을 정하고 세부 조건은 진행하면서 맞춘다.", 3),
            OneStageChoice("D", "결과나 주변 영향을 충분히 살피기 전에 바로 실행에 옮기는 편이다.", 4),
            OneStageChoice("E", "목표·시간·비용과 다른 사람에게 미칠 영향을 차례로 확인한 뒤 결정한다.", 0),
        )),
        OneStageQuestion("PSY-03", "자기중심성", "대화에서 상대가 중요하게 여기는 이야기를 길게 할 때 어떻게 반응하나요?", listOf(
            OneStageChoice("A", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("B", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("C", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("D", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("E", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
        )),
        OneStageQuestion("PSY-04", "자기중심성", "함께 쓰는 물건이나 공간을 사용할 때 무엇을 가장 먼저 고려하나요?", listOf(
            OneStageChoice("A", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("B", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("C", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("D", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("E", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
        )),
        OneStageQuestion("PSY-05", "자기중심성", "내 선택 때문에 다른 사람이 불편해졌다는 말을 들으면 어떻게 하나요?", listOf(
            OneStageChoice("A", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("B", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("C", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("D", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("E", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
        )),
        OneStageQuestion("PSY-06", "자기중심성", "팀의 성과를 나눌 때 내 기여와 다른 사람의 기여를 어떻게 생각하나요?", listOf(
            OneStageChoice("A", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("B", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("C", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("D", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("E", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
        )),
        OneStageQuestion("PSY-07", "자기중심성", "상대가 내 의견에 동의하지 않을 때 어떻게 대화를 이어 가나요?", listOf(
            OneStageChoice("A", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("B", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("C", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("D", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("E", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
        )),
        OneStageQuestion("PSY-08", "물질·보상 지향", "더 큰 보상을 받을 수 있지만 함께하는 사람에게 부담이 커지는 선택이라면 어떻게 하나요?", listOf(
            OneStageChoice("A", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("B", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("C", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("D", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("E", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
        )),
        OneStageQuestion("PSY-09", "물질·보상 지향", "원하는 물건을 살 수 있지만 예산을 줄여야 하는 상황이라면 어떻게 결정하나요?", listOf(
            OneStageChoice("A", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("B", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("C", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("D", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("E", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
        )),
        OneStageQuestion("PSY-10", "물질·보상 지향", "성과를 인정받을 기회가 생겼을 때 무엇을 가장 중요하게 보나요?", listOf(
            OneStageChoice("A", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("B", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("C", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("D", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("E", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
        )),
        OneStageQuestion("PSY-11", "물질·보상 지향", "친구와 함께한 활동에서 금전적 이익이 생기면 어떻게 나누나요?", listOf(
            OneStageChoice("A", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("B", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("C", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("D", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("E", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
        )),
        OneStageQuestion("PSY-12", "물질·보상 지향", "시간을 들여야 하지만 보상이 크지 않은 일을 맡게 되면 어떻게 하나요?", listOf(
            OneStageChoice("A", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("B", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("C", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("D", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("E", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
        )),
        OneStageQuestion("PSY-13", "물질·보상 지향", "남들이 가진 물건이나 지위를 보며 부럽다는 생각이 들면 어떻게 하나요?", listOf(
            OneStageChoice("A", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("B", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("C", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("D", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("E", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
        )),
        OneStageQuestion("PSY-14", "물질·보상 지향", "빠른 이익을 얻을 수 있지만 장기적으로 불편이 생길 수 있는 제안을 받으면 어떻게 하나요?", listOf(
            OneStageChoice("A", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("B", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("C", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("D", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("E", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
        )),
        OneStageQuestion("PSY-15", "냉담성", "상대가 실망하거나 속상해하는 모습을 보면 보통 어떤 반응을 하나요?", listOf(
            OneStageChoice("A", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("B", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("C", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("D", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("E", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
        )),
        OneStageQuestion("PSY-16", "냉담성", "친구가 같은 고민을 여러 번 이야기하면 어떻게 하나요?", listOf(
            OneStageChoice("A", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("B", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("C", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("D", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("E", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
        )),
        OneStageQuestion("PSY-17", "냉담성", "내 말이 상대에게 상처가 되었다는 걸 알게 되면 어떻게 하나요?", listOf(
            OneStageChoice("A", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("B", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("C", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("D", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("E", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
        )),
        OneStageQuestion("PSY-18", "냉담성", "누군가 곤란한 상황에 처한 것을 우연히 보게 되면 어떻게 하나요?", listOf(
            OneStageChoice("A", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("B", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("C", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("D", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("E", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
        )),
        OneStageQuestion("PSY-19", "냉담성", "다른 사람의 입장을 이해하기 어려운 갈등을 보면 어떻게 하나요?", listOf(
            OneStageChoice("A", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("B", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("C", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("D", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("E", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
        )),
        OneStageQuestion("PSY-20", "냉담성", "상대가 도움을 요청했지만 문제를 해결하기 어려워 보일 때 어떻게 하나요?", listOf(
            OneStageChoice("A", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("B", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("C", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("D", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("E", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
        )),
        OneStageQuestion("PSY-21", "냉담성", "누군가의 실수로 내게 불편이 생겼을 때 어떻게 대응하나요?", listOf(
            OneStageChoice("A", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("B", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("C", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("D", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("E", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
        )),
        OneStageQuestion("PSY-22", "충동성", "갑자기 떠오른 계획이 생기면 실행하기 전에 무엇을 확인하나요?", listOf(
            OneStageChoice("A", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("B", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("C", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("D", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("E", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
        )),
        OneStageQuestion("PSY-23", "충동성", "기분이 좋지 않을 때 평소와 다른 결정을 하고 싶어지면 어떻게 하나요?", listOf(
            OneStageChoice("A", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("B", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("C", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("D", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("E", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
        )),
        OneStageQuestion("PSY-24", "충동성", "시간이 촉박할 때 중요한 선택을 해야 한다면 어떻게 하나요?", listOf(
            OneStageChoice("A", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("B", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("C", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("D", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("E", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
        )),
        OneStageQuestion("PSY-25", "충동성", "온라인에서 자극적인 글이나 댓글을 보았을 때 어떻게 반응하나요?", listOf(
            OneStageChoice("A", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("B", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("C", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("D", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("E", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
        )),
        OneStageQuestion("PSY-26", "충동성", "친구들과 즉흥적으로 일정을 바꾸자는 제안이 나오면 어떻게 하나요?", listOf(
            OneStageChoice("A", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
            OneStageChoice("B", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("C", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("D", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("E", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
        )),
        OneStageQuestion("PSY-27", "충동성", "작은 손해를 감수하더라도 바로 행동하고 싶은 순간에는 어떻게 하나요?", listOf(
            OneStageChoice("A", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("B", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("C", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("D", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("E", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
        )),
        OneStageQuestion("ADHD-19", "주의 유지", "여러 사람이 말하는 회의나 수업에서 핵심 내용을 끝까지 따라갈 때 어떤 경험을 하나요?", gradedChoices("핵심을 놓치지 않고 필요한 내용을 자연스럽게 정리한다.", "메모나 짧은 확인을 활용하면 흐름을 안정적으로 따라간다.", "주제의 흥미도와 주변 환경에 따라 집중 수준이 달라진다.", "중간에 다른 자극이나 생각으로 주의가 자주 옮겨가 다시 확인해야 한다.", "설명 흐름을 반복해서 놓쳐 별도 지원이나 주변의 재안내가 필요한 경우가 많다.")),
        OneStageQuestion("ADHD-20", "주의 유지", "한 가지 일을 오래 해야 할 때 집중을 유지하는 방식은 어떤가요?", gradedChoices("시간이 길어져도 필요한 만큼 주의를 유지하고 마무리한다.", "중간 휴식이나 단계 나누기를 사용하면 대체로 이어갈 수 있다.", "흥미롭거나 마감이 가까운 일과 그렇지 않은 일의 차이가 크다.", "집중이 자주 끊겨 같은 내용을 다시 읽거나 시작 지점을 찾아야 한다.", "집중을 유지하기 어려워 과제 진행이 자주 중단되고 외부 점검에 크게 의존한다.")),
        OneStageQuestion("ADHD-21", "정리·작업기억", "여러 단계로 된 부탁이나 지시를 들었을 때 어떻게 처리하나요?", gradedChoices("순서와 세부 내용을 기억해 차례대로 처리한다.", "간단히 메모하거나 확인하면 빠뜨리지 않고 수행한다.", "단계가 많거나 중간에 방해가 있으면 일부 내용을 놓칠 때가 있다.", "중간 단계나 전달받은 세부사항을 자주 잊어 다시 물어보는 일이 있다.", "여러 단계의 일을 기억하고 이어가기 어려워 지속적인 외부 기록과 확인이 필요하다.")),
        OneStageQuestion("ADHD-22", "정리·작업기억", "외출이나 업무를 마칠 때 필요한 물건과 후속 일을 챙기는 방식은 어떤가요?", gradedChoices("필요한 물건과 후속 일을 대부분 스스로 점검한다.", "체크리스트나 정해진 위치를 활용하면 안정적으로 챙긴다.", "급하거나 일정이 바뀌면 한두 가지를 빠뜨릴 때가 있다.", "물건을 두고 오거나 해야 할 후속 일을 잊는 일이 반복된다.", "반복적인 누락으로 일정이나 약속에 차질이 생겨 타인의 확인이 자주 필요하다.")),
        OneStageQuestion("ADHD-23", "시작·마무리", "중요하지만 흥미가 적은 일을 시작해야 할 때 어떻게 하나요?", gradedChoices("필요성을 판단하면 계획한 시점에 시작할 수 있다.", "작은 첫 단계나 시작 시간을 정하면 움직이기 쉽다.", "긴급성이나 주변 조건에 따라 시작 시점의 차이가 크다.", "해야 한다는 것을 알면서도 시작을 미루는 일이 자주 생긴다.", "시작을 반복해서 미루어 마감이나 외부 압박이 있어야 착수하는 경우가 많다.")),
        OneStageQuestion("ADHD-24", "시작·마무리", "시작한 일을 끝내고 결과물을 제출하거나 정리하는 과정은 어떤가요?", gradedChoices("마무리와 제출까지 계획한 흐름으로 이어간다.", "마감 알림이나 완료 목록을 사용하면 안정적으로 끝낸다.", "세부 작업이 많거나 흥미가 떨어지면 마무리 속도가 느려진다.", "마지막 확인·정리·제출 단계가 자주 남아 완료가 늦어진다.", "마무리 단계가 반복해서 누락되어 다른 사람의 확인이나 독촉에 의존한다.")),
        OneStageQuestion("ADHD-25", "활동 조절", "조용히 앉아 있어야 하는 상황에서 몸의 움직임을 조절하는 경험은 어떤가요?", gradedChoices("필요한 시간 동안 편안하게 앉아 있을 수 있다.", "자세를 바꾸거나 짧게 움직이면 다시 집중할 수 있다.", "상황에 따라 움직이고 싶은 마음이 커지지만 조절할 수 있다.", "몸을 움직이거나 자리를 바꾸고 싶은 마음이 자주 들어 집중이 흐트러진다.", "움직임을 억제하기 어려워 회의·수업·식사 등에서 반복적으로 불편을 겪는다.")),
        OneStageQuestion("ADHD-26", "활동 조절", "해야 할 일이 여러 개 겹쳐 있을 때 활동 속도와 에너지를 조절하는 방식은 어떤가요?", gradedChoices("상황에 맞춰 속도를 조절하고 필요한 만큼 쉬어 간다.", "우선순위나 시간표를 정하면 속도를 안정적으로 유지한다.", "일의 긴급성에 따라 지나치게 서두르거나 느려지는 차이가 있다.", "한꺼번에 여러 일을 벌이거나 쉬지 않고 진행해 피로와 누락이 생긴다.", "활동 속도를 조절하기 어려워 일상 일정이나 휴식이 반복해서 무너진다.")),
        OneStageQuestion("ADHD-27", "즉각 반응·충동 조절", "대화 중 떠오른 생각을 바로 말하고 싶을 때 어떻게 하나요?", gradedChoices("상대의 말을 마친 뒤 필요한 내용을 차분히 전한다.", "핵심을 메모하거나 잠시 기다리면 차례를 지킬 수 있다.", "흥미롭거나 긴장된 대화에서는 가끔 말을 먼저 꺼낸다.", "생각을 잊을까 봐 상대의 말이 끝나기 전에 끼어드는 일이 잦다.", "상대의 말을 자주 끊거나 반응을 먼저 내보내 대화에 갈등이 생긴다.")),
        OneStageQuestion("ADHD-28", "즉각 반응·충동 조절", "구매나 메시지 전송처럼 바로 할 수 있는 선택을 앞두었을 때 어떻게 하나요?", gradedChoices("필요성과 결과를 살핀 뒤 행동을 결정한다.", "간단한 확인 기준을 두면 충동적인 선택을 줄일 수 있다.", "상황에 따라 생각보다 빠르게 결정할 때가 있다.", "충분히 비교하거나 기다리기 전에 행동해 나중에 수정하는 일이 잦다.", "즉각적인 만족이나 반응을 미루기 어려워 비용·관계·일정에 반복적인 차질이 생긴다.")),
        OneStageQuestion("ADHD-29", "기다림·전환", "하던 일을 멈추고 다른 과제로 전환해야 할 때 어떤 경험을 하나요?", gradedChoices("필요한 시점에 하던 일을 정리하고 다음 일로 넘어간다.", "마무리 메모나 전환 알림이 있으면 수월하게 바꿀 수 있다.", "몰입 정도나 과제 성격에 따라 전환에 걸리는 시간이 달라진다.", "하던 일을 멈추기 어렵거나 새 과제를 시작하는 데 자주 지연이 생긴다.", "전환이 반복해서 늦어져 일정과 마감에 큰 차질이 생긴다.")),
        OneStageQuestion("ADHD-30", "기다림·전환", "줄을 서거나 답을 기다리는 등 즉시 행동할 수 없는 상황에서 어떻게 하나요?", gradedChoices("기다리는 동안 다른 생각이나 활동을 하며 차분히 머문다.", "남은 시간이나 순서를 확인하면 기다리기 편하다.", "상황에 따라 조급함이 생기지만 대체로 기다릴 수 있다.", "기다리는 동안 다른 일을 시작하거나 순서를 앞당기고 싶은 마음이 자주 든다.", "기다림을 견디기 어려워 자리를 이탈하거나 순서를 지키지 못하는 일이 반복된다.")),
        OneStageQuestion("PSY-28", "자기중심성", "공동 작업에서 내 선택이 다른 사람에게 부담을 준다는 사실을 알게 되면 어떻게 하나요?", gradedChoices("영향을 확인하고 필요한 책임을 맡아 함께 해결한다.", "내 여건을 설명하면서 상대의 부담을 줄일 방법을 찾는다.", "상황과 관계에 따라 내 몫과 상대의 몫을 다시 조정한다.", "내 계획을 우선 유지하고 상대가 감당할 수 있는지 나중에 살핀다.", "내 목적을 위해 상대가 불편을 감수하는 것을 대수롭지 않게 여기는 편이다.")),
        OneStageQuestion("PSY-29", "자기중심성", "내가 원하는 결과와 다른 사람에게 공정한 방식이 충돌하면 무엇을 우선하나요?", gradedChoices("공정한 기준과 관련된 사람들의 입장을 함께 고려한다.", "내 목표를 조정하더라도 합의 가능한 기준을 찾는다.", "상황에 따라 목표와 공정성 사이에서 절충점을 찾는다.", "내게 유리한 결과를 우선하고 공정성은 가능한 범위에서 고려한다.", "내게 이익이 된다면 다른 사람에게 불리한 결과가 생겨도 목표를 우선하는 편이다.")),
        OneStageQuestion("PSY-30", "물질·보상 지향", "시간과 노력이 많이 드는 일을 맡을 때 보상이나 인정이 기대보다 적다면 어떻게 하나요?", gradedChoices("일의 의미와 책임을 고려해 약속한 역할을 이어간다.", "조건을 다시 협의하되 맡은 책임을 성실히 마무리한다.", "보상과 개인적 의미를 함께 따져 참여 수준을 조정한다.", "보상이 적으면 다른 사람에게 미칠 영향보다 내 이익을 먼저 고려한다.", "보상이 충분하지 않다고 느끼면 기존 약속이나 책임을 쉽게 뒤로 미루는 편이다.")),
        OneStageQuestion("PSY-31", "물질·보상 지향", "눈앞의 이익과 장기적으로 신뢰를 지키는 선택이 다를 때 어떻게 하나요?", gradedChoices("장기적인 신뢰와 약속을 고려해 선택한다.", "이익을 얻더라도 상대에게 미칠 영향을 확인하고 기준을 지킨다.", "이익과 관계의 중요도를 비교해 상황에 맞게 결정한다.", "당장의 이익을 우선하고 관계에 미칠 영향은 나중에 생각한다.", "이익을 얻을 수 있다면 신뢰나 약속이 손상될 가능성을 크게 고려하지 않는다.")),
        OneStageQuestion("PSY-32", "냉담성", "다른 사람이 실수하거나 곤란한 상황에 놓였을 때 어떤 반응이 자연스러운가요?", gradedChoices("상대가 느낄 감정과 필요한 도움을 함께 살핀다.", "감정적으로 동요하지 않더라도 상황을 이해하고 실질적으로 돕는다.", "상대와 상황에 따라 공감 표현이나 도움의 정도가 달라진다.", "상대의 어려움에 감정적으로 반응하기보다 내 일에 집중하는 편이다.", "상대의 고통이나 곤란함이 내게 영향을 주지 않는다면 거의 신경 쓰지 않는다.")),
        OneStageQuestion("PSY-33", "냉담성", "내 행동으로 누군가가 상처를 받았다는 사실을 알게 되면 어떻게 하나요?", gradedChoices("상대의 입장에서 영향을 이해하고 필요한 사과나 수정을 한다.", "의도와 별개로 상대가 받은 영향을 확인하고 조정한다.", "상황을 더 살핀 뒤 책임이 있는 부분을 인정하고 대응한다.", "내 의도가 나쁘지 않았다면 상대의 반응은 상대가 해결해야 한다고 느낀다.", "상대가 상처받았다는 사실보다 내 입장이나 불편을 우선하며 대응하는 편이다.")),
        OneStageQuestion("PSY-34", "충동성", "감정이 강해졌을 때 중요한 말을 하거나 결정을 내려야 한다면 어떻게 하나요?", gradedChoices("감정을 가라앉히고 결과를 생각한 뒤 말하거나 결정한다.", "잠시 멈추거나 주변의 의견을 확인하면 신중하게 대응할 수 있다.", "상황에 따라 바로 반응하기도 하고 시간을 두기도 한다.", "감정이 올라온 순간 생각보다 먼저 말하거나 행동하는 일이 잦다.", "감정이 강할 때 행동을 미루기 어려워 관계나 일에 반복적인 후회가 생긴다.")),
        OneStageQuestion("PSY-35", "충동성", "예상하지 못한 기회나 자극이 생겼을 때 행동을 결정하는 방식은 어떤가요?", gradedChoices("가능한 이익과 위험을 살핀 뒤 행동한다.", "중요한 조건 몇 가지를 확인한 뒤 빠르게 결정한다.", "기회와 위험의 크기에 따라 확인하는 정도가 달라진다.", "기회를 놓칠까 봐 충분히 살피기 전에 행동하는 편이다.", "즉각적인 자극에 끌려 결과를 충분히 고려하지 않은 선택을 반복한다.")),
    )

    private fun responseFocus(questionId: String): String? = when (questionId) {
        "NBTI-01" -> "처음 모임에 들어가 낯선 사람들과 첫 대화를 시작하는 순간"
        "NBTI-02" -> "떠오른 아이디어를 말로 주고받거나 혼자 다듬어 구체화하는 과정"
        "NBTI-03" -> "바쁜 하루 뒤 남은 저녁 시간에 에너지를 회복하는 방식"
        "NBTI-04" -> "회의에서 의견을 내기 전 생각을 정리하고 발언하는 순서"
        "NBTI-05" -> "주말 약속의 규모와 만남 전후에 필요한 개인 시간"
        "NBTI-06" -> "기쁜 소식을 접한 직후 누구와 어떤 방식으로 나누는지"
        "NBTI-07" -> "막힌 문제의 실마리를 대화와 개인 숙고 중 어디서 찾는지"
        "NBTI-08" -> "여럿이 함께하는 활동이 길어질 때 집중과 에너지의 변화"
        "NBTI-09" -> "여행지에서 현지 사람과 자연스럽게 교류하는 시작 방식"
        "NBTI-10" -> "의견 충돌 뒤 감정을 정리하고 대화를 시작하는 시점"
        "NBTI-11" -> "혼자 진행하던 일이 막혔을 때 도움을 구하고 생각을 정돈하는 방법"
        "NBTI-12" -> "새 취미 모임에서 낯선 사람들과 관계를 넓히는 속도"
        "NBTI-13" -> "갑자기 생긴 여유 시간을 사람과 보내거나 혼자 회복하는 선택"
        "NBTI-14" -> "다른 사람에게 설명할 내용을 준비하고 전달하는 방식"
        "NBTI-15" -> "팀 작업에서 의견을 주고받고 역할을 나누는 참여 방식"
        "NBTI-16" -> "복잡한 생각을 말로 풀거나 조용히 정리해 구조화하는 과정"
        "NBTI-17" -> "즐거운 만남 다음 날 느끼는 활력과 혼자 쉬고 싶은 정도"
        "NBTI-18" -> "예고 없이 질문을 받았을 때 생각을 말하면서 정리하는지 여부"
        "NBTI-19" -> "처음 만난 사람에게 자신을 소개하고 대화를 여는 방식"
        "NBTI-20" -> "하루의 경험을 되짚을 때 대화와 혼자만의 정리 중 편한 방식"
        "NBTI-21" -> "처음 쓰는 기기의 설명서에서 기능·절차와 전체 작동 원리를 파악하는 순서"
        "NBTI-22" -> "낯선 주제를 배울 때 구체적인 사례와 개념 사이를 오가는 이해 방식"
        "NBTI-23" -> "과거 기억을 떠올릴 때 실제 장면과 그때의 의미 중 먼저 떠오르는 내용"
        "NBTI-24" -> "처음 만드는 요리에서 계량·순서와 응용 가능성을 다루는 방식"
        "NBTI-25" -> "흥미로운 이야기를 들은 뒤 사실 확인과 숨은 의미 중 더 궁금한 부분"
        "NBTI-26" -> "복잡한 문제를 풀 때 확인된 정보와 전체 구조 중 먼저 살피는 단서"
        "NBTI-27" -> "미래 계획을 생각할 때 현실적인 단계와 아직 열려 있는 가능성"
        "NBTI-28" -> "영화나 책을 이야기할 때 구체적인 장면과 주제·상징 중 주목하는 부분"
        "NBTI-29" -> "구매 후기를 비교할 때 실제 사용 경험과 장기적인 활용 가능성"
        "NBTI-30" -> "업무나 과제의 요구사항과 그 안에 있는 큰 방향을 파악하는 순서"
        "NBTI-31" -> "처음 가는 길에서 단계별 길 안내와 공간 전체의 방향 감각 중 편한 정보"
        "NBTI-32" -> "다른 사람의 경험담에서 실제 과정과 그 경험이 주는 의미를 듣는 방식"
        "NBTI-33" -> "숫자와 자료에서 개별 수치의 정확성과 여러 자료를 잇는 흐름"
        "NBTI-34" -> "새 앱을 익힐 때 기능을 직접 따라 하거나 구조와 활용 가능성을 먼저 파악하는 방식"
        "NBTI-35" -> "선물을 고를 때 상대가 실제로 필요로 하는 것과 취향에 담긴 의미"
        "NBTI-36" -> "개념을 설명할 때 구체적인 예시와 원리·연결 관계 중 먼저 제시하는 내용"
        "NBTI-37" -> "여행지를 선택할 때 실제 이동·시설 정보와 새로운 경험의 가능성"
        "NBTI-38" -> "새 장소에서 눈에 보이는 세부와 공간 전체의 분위기·구조를 살피는 순서"
        "NBTI-39" -> "여러 선택지를 비교할 때 확인 가능한 조건과 장기적인 가능성"
        "NBTI-40" -> "예상과 다른 결과가 나왔을 때 실제 원인과 반복되는 패턴을 해석하는 방식"
        "NBTI-41" -> "팀 의견 차이를 좁힐 때 논리적 근거와 구성원에게 미칠 영향을 함께 보는 기준"
        "NBTI-42" -> "친구가 약속을 지키지 못했을 때 사실관계와 개인 사정을 확인하는 순서"
        "NBTI-43" -> "가까운 사람이 속상함을 털어놓을 때 해결책과 정서적 공감 중 먼저 건네는 반응"
        "NBTI-44" -> "한정된 자원을 배분할 때 동일한 기준과 개인별 상황을 반영하는 방식"
        "NBTI-45" -> "개선 의견을 들었을 때 내용의 타당성과 전달 과정에서의 관계 맥락"
        "NBTI-46" -> "촉박한 마감에서 팀의 우선순위를 정할 때 성과 기준과 구성원 부담"
        "NBTI-47" -> "규칙의 예외를 판단할 때 원칙의 일관성과 당사자의 구체적 사정"
        "NBTI-48" -> "함께 일할 사람을 선택할 때 역량·성과와 협력 방식·관계의 조화"
        "NBTI-49" -> "갈등 이후 관계를 회복할 때 책임 확인과 감정·신뢰 회복"
        "NBTI-50" -> "사과해야 할 때 잘못의 사실을 인정하는 일과 상대의 감정을 헤아리는 일"
        "NBTI-51" -> "내 결정에 서운함을 표현한 사람에게 이유를 설명하고 감정을 다루는 방식"
        "NBTI-52" -> "모두의 요구를 충족하기 어려울 때 원칙에 따른 배분과 개인 사정의 조정"
        "NBTI-53" -> "강한 불만을 들었을 때 문제의 사실관계와 상대가 느낀 불편을 확인하는 순서"
        "NBTI-54" -> "반복된 실수와 처음의 실수를 평가할 때 책임의 일관성과 개선 여지"
        "NBTI-55" -> "중요한 선택을 앞둔 친구에게 현실적인 대안과 마음을 정리할 여지를 제공하는 방식"
        "NBTI-56" -> "팀 목표와 한 사람의 사정이 충돌할 때 성과의 필요와 개인의 상황"
        "NBTI-57" -> "맡은 일을 끝내지 못한 사람에게 책임을 확인하고 다음 행동을 정하는 방식"
        "NBTI-58" -> "성과를 평가할 때 수치와 기준의 객관성, 과정과 협업의 기여"
        "NBTI-59" -> "약속을 지키지 못한 상황에서 책임과 이유, 관계에 미친 영향을 보는 관점"
        "NBTI-60" -> "가족·친구와 공동 결정을 내릴 때 근거를 비교하고 각자의 마음을 조율하는 과정"
        "NBTI-61" -> "일주일 뒤 제출할 과제를 미리 나누어 진행하는지 마감에 맞춰 유동적으로 움직이는지"
        "NBTI-62" -> "여행 전에 이동·숙소·시간표를 확정하는 정도와 현지에서 바꿀 여지"
        "NBTI-63" -> "쉬는 날 여러 활동을 순서대로 정하는지 기분과 상황에 따라 고르는지"
        "NBTI-64" -> "약속 변경을 받았을 때 새 일정을 다시 정리하거나 가능한 선택지를 열어두는 방식"
        "NBTI-65" -> "쌓인 일의 우선순위와 처리 순서를 정해 하나씩 끝내는지 상황별로 조정하는지"
        "NBTI-66" -> "구매 조건을 미리 정해 비교를 마무리하는지 추가 정보를 보며 결정을 열어두는지"
        "NBTI-67" -> "외출 준비를 여유 있게 끝내 두는지 출발 시점에 맞춰 필요한 일을 조정하는지"
        "NBTI-68" -> "한 달 일정과 중간 점검 시점을 미리 정하는지 진행 상황에 따라 관리 방식을 바꾸는지"
        "NBTI-69" -> "마감이 먼 선택을 일찍 확정하는지 더 살펴볼 가능성을 남겨두는지"
        "NBTI-70" -> "새 프로젝트 첫날 목표·일정·역할을 구조화하는지 탐색하며 방향을 조정하는지"
        "NBTI-71" -> "여행 짐을 목록과 순서에 따라 챙기는지 필요한 물건을 상황에 맞춰 선택하는지"
        "NBTI-72" -> "회의 전 안건과 발언을 미리 정리하는지 현장 흐름에 맞춰 대응하는지"
        "NBTI-73" -> "일정 지연이 생겼을 때 계획을 다시 세워 따라가는지 우선순위를 유연하게 바꾸는지"
        "NBTI-74" -> "장기 목표를 작은 단계와 기한으로 나누는지 기회가 생길 때마다 방향을 조정하는지"
        "NBTI-75" -> "반복 집안일을 정해진 순서와 루틴으로 처리하는지 그날의 상황에 맞게 묶어 처리하는지"
        "NBTI-76" -> "새 정보가 들어왔을 때 기존 계획을 유지하며 일부 수정하는지 전체 선택지를 다시 여는지"
        "NBTI-77" -> "일정 없는 하루를 미리 구성하는지 하고 싶은 일에 따라 즉흥적으로 보내는지"
        "NBTI-78" -> "정해지지 않은 과제 방법을 먼저 구조화하는지 여러 방식을 시도하며 정하는지"
        "NBTI-79" -> "시간 약속을 알림·일정표로 미리 고정하는지 당일 상황을 확인하며 맞추는지"
        "NBTI-80" -> "행사 준비에서 역할·일정·마감표를 먼저 정하는지 진행 상황에 따라 역할과 순서를 조정하는지"

        "ADHD-01" -> "읽던 내용에서 중요한 부분을 놓쳤을 때"
        "ADHD-02" -> "긴 설명을 듣고 핵심을 따라가야 할 때"
        "ADHD-03" -> "반복적이거나 익숙한 과제를 이어갈 때"
        "ADHD-04" -> "외출 준비에서 여러 물건을 챙길 때"
        "ADHD-05" -> "하던 일을 멈추고 다른 부탁을 받을 때"
        "ADHD-06" -> "일정과 해야 할 일을 기억해야 할 때"
        "ADHD-07" -> "흥미가 적지만 중요한 일을 시작할 때"
        "ADHD-08" -> "여러 단계의 과제를 끝까지 마무리할 때"
        "ADHD-09" -> "마감까지 시간이 남아 있는 과제를 시작할 때"
        "ADHD-10" -> "조용히 앉아 있어야 하는 시간이 길어질 때"
        "ADHD-11" -> "차례를 기다리거나 천천히 진행해야 할 때"
        "ADHD-12" -> "쉬는 시간에도 몸을 움직이고 싶을 때"
        "ADHD-13" -> "상대가 말을 끝내기 전에 의견이 떠오를 때"
        "ADHD-14" -> "원하는 물건을 즉시 결정하고 싶을 때"
        "ADHD-15" -> "화나거나 답답한 감정이 올라올 때"
        "ADHD-16" -> "몰입하던 일을 갑자기 바꾸어야 할 때"
        "ADHD-17" -> "대화나 활동에서 내 차례를 기다릴 때"
        "ADHD-18" -> "예정에 없던 요청으로 하던 일을 바꾸어야 할 때"
        "PSY-01" -> "함께 정한 계획이 내 생각과 다르게 진행될 때"
        "PSY-02" -> "내 일정도 바쁘지만 친구가 도움을 요청할 때"
        "PSY-03" -> "상대가 중요하게 여기는 이야기를 길게 할 때"
        "PSY-04" -> "함께 쓰는 물건이나 공간을 사용할 때"
        "PSY-05" -> "내 선택으로 누군가 불편해졌다는 말을 들을 때"
        "PSY-06" -> "팀 성과를 나누고 각자의 기여를 인정할 때"
        "PSY-07" -> "상대가 내 의견에 동의하지 않을 때"
        "PSY-08" -> "큰 보상이 있지만 함께하는 사람의 부담도 커질 때"
        "PSY-09" -> "원하는 물건을 사기 위해 예산을 줄여야 할 때"
        "PSY-10" -> "성과를 인정받을 기회가 생겼을 때"
        "PSY-11" -> "함께한 활동에서 금전적 이익이 생겼을 때"
        "PSY-12" -> "보상이 크지 않은 일을 맡게 되었을 때"
        "PSY-13" -> "남들이 가진 물건이나 지위를 볼 때"
        "PSY-14" -> "빠른 이익과 장기적인 불편이 함께 예상될 때"
        "PSY-15" -> "상대가 실망하거나 속상해하는 모습을 볼 때"
        "PSY-16" -> "친구가 같은 고민을 여러 번 이야기할 때"
        "PSY-17" -> "내 말이 상대에게 상처가 되었다는 걸 알게 되었을 때"
        "PSY-18" -> "누군가 곤란한 상황에 처한 것을 보았을 때"
        "PSY-19" -> "다른 사람의 입장을 이해하기 어려운 갈등을 볼 때"
        "PSY-20" -> "상대가 도움을 요청했지만 해결이 어려워 보일 때"
        "PSY-21" -> "다른 사람의 실수로 내게 불편이 생겼을 때"
        "PSY-22" -> "갑자기 떠오른 계획을 실행하려 할 때"
        "PSY-23" -> "기분이 좋지 않아 평소와 다른 결정을 하고 싶을 때"
        "PSY-24" -> "시간이 촉박한 상황에서 중요한 선택을 해야 할 때"
        "PSY-25" -> "자극적인 글이나 댓글을 접했을 때"
        "PSY-26" -> "친구들과 즉흥적으로 일정을 바꾸자는 제안을 받을 때"
        "PSY-27" -> "작은 손해를 감수하고서라도 바로 행동하고 싶을 때"
        "ADHD-19" -> "회의나 수업에서 여러 사람의 설명을 끝까지 따라가 핵심을 정리하는 순간"
        "ADHD-20" -> "한 가지 과제를 오래 이어가며 주의를 유지해야 하는 시간"
        "ADHD-21" -> "여러 단계의 부탁이나 지시를 듣고 순서대로 실행하는 과정"
        "ADHD-22" -> "외출이나 업무를 마치며 필요한 물건과 후속 일을 확인하는 순간"
        "ADHD-23" -> "중요하지만 흥미가 적은 일을 처음 시작해야 하는 시점"
        "ADHD-24" -> "시작한 일을 최종 확인하고 제출·정리해 완료하는 단계"
        "ADHD-25" -> "조용히 앉아 있어야 하는 자리에서 몸의 움직임을 조절하는 상황"
        "ADHD-26" -> "여러 일정이 겹쳤을 때 활동 속도와 휴식의 균형을 맞추는 과정"
        "ADHD-27" -> "대화 중 떠오른 의견을 상대의 말이 끝날 때까지 기다리는 순간"
        "ADHD-28" -> "구매나 메시지처럼 즉시 실행할 수 있는 선택을 앞둔 순간"
        "ADHD-29" -> "진행 중인 일을 멈추고 다른 과제로 전환해야 하는 시점"
        "ADHD-30" -> "줄을 서거나 답을 기다리며 바로 행동할 수 없는 상황"
        "PSY-28" -> "공동 작업에서 내 선택이 다른 사람에게 부담을 주었음을 알게 된 상황"
        "PSY-29" -> "개인적 이익과 공정한 기준이 충돌하는 선택의 순간"
        "PSY-30" -> "노력에 대한 보상이나 인정이 기대보다 적은 일을 맡았을 때"
        "PSY-31" -> "눈앞의 이익과 장기적인 신뢰 중 하나를 우선해야 하는 순간"
        "PSY-32" -> "다른 사람이 실수하거나 곤란한 상황에 놓인 모습을 볼 때"
        "PSY-33" -> "내 행동이 누군가에게 상처를 주었다는 사실을 알게 된 뒤"
        "PSY-34" -> "감정이 강해진 상태에서 중요한 말을 하거나 결정을 내려야 할 때"
        "PSY-35" -> "예상하지 못한 기회나 자극에 즉시 반응하고 싶어지는 순간"
        else -> null
    }

    private fun responseDetail(domain: String, signal: Int): String? = when (domain) {

        "EI" -> when (signal) {
            2 -> "대화에서 즉시 반응을 주고받으며 생각이 빠르게 확장되고, 교류 자체가 다음 행동의 활력이 된다."
            1 -> "소수와 먼저 의견을 나누면 생각이 정리되고, 이후 혼자 다듬는 시간도 자연스럽게 이어진다."
            0 -> "상대와 주제, 컨디션에 따라 대화와 혼자 정리하는 시간을 오가며 균형을 맞춘다."
            -1 -> "먼저 혼자 생각을 구성한 뒤 핵심을 골라 나누는 편이며, 대화 전 준비 시간이 도움이 된다."
            -2 -> "혼자 충분히 정리하고 조용한 시간에 에너지를 회복한 뒤 교류에 참여하는 편이 편안하다."
            else -> null
        }
        "SN" -> when (signal) {
            2 -> "확인할 수 있는 사실과 실제 사례를 먼저 모으고, 눈앞의 정보가 어떻게 적용되는지 구체적으로 살핀다."
            1 -> "구체적인 사례로 기본을 이해한 다음 그 정보가 다른 상황에 주는 의미까지 넓혀 본다."
            0 -> "세부 정보와 전체 맥락을 함께 확인하며 과제에 필요한 정보 수준을 조절한다."
            -1 -> "개별 정보들을 서로 연결해 반복되는 구조와 그 안의 의미를 찾으려 한다."
            -2 -> "당장 드러난 사실을 넘어 숨은 패턴과 새로운 가능성, 앞으로 전개될 방향을 먼저 떠올린다."
            else -> null
        }
        "TF" -> when (signal) {
            2 -> "일관되게 적용할 기준과 근거를 먼저 세우고, 결정의 논리와 결과가 서로 맞는지 확인한다."
            1 -> "근거와 원칙을 중심에 두면서도 결정이 관련된 사람에게 미칠 영향을 함께 조정한다."
            0 -> "문제의 성격에 따라 객관적 기준과 사람들의 상황을 비슷한 비중으로 검토한다."
            -1 -> "결정이 관계와 당사자에게 미칠 영향을 먼저 살피고, 기준을 적용할 여지가 있는지 조정한다."
            -2 -> "각자의 감정과 가치, 관계의 맥락을 충분히 이해하고 모두가 받아들일 수 있는 방법을 찾는다."
            else -> null
        }
        "JP" -> when (signal) {
            2 -> "목표와 순서, 마감 시점을 미리 정해 진행 상황을 확인하며 계획한 흐름대로 마무리한다."
            1 -> "큰 일정과 우선순위는 정해 두되 세부 과정에는 변경할 여지를 남겨 둔다."
            0 -> "필요한 부분은 계획으로 고정하고 나머지는 상황과 새 정보에 맞춰 조정한다."
            -1 -> "가능한 선택지를 열어 둔 채 진행하면서 더 적절한 정보가 생기면 순서와 방법을 바꾼다."
            -2 -> "미리 확정하기보다 현장 상황과 흥미에 반응해 결정하고, 변화 자체를 자연스럽게 받아들인다."
            else -> null
        }
        "주의 유지" -> when (signal) {
            0 -> "내용을 놓치지 않고 흐름을 안정적으로 이어간다."
            1 -> "밑줄·메모·짧은 휴식으로 흐름을 다시 붙잡는다."
            2 -> "흥미와 과제 방식에 따라 집중의 차이를 조정한다."
            3 -> "중간에 생각이나 주변 자극으로 흐름이 끊겨 다시 돌아오는 시간이 든다."
            4 -> "반복해서 놓친 내용을 확인하거나 외부 요약·재설명에 의존한다."
            else -> null
        }
        "정리·작업기억" -> when (signal) {
            0 -> "필요한 물건과 순서를 기억해 차례로 처리한다."
            1 -> "목록·알림·정해 둔 자리에 두는 방법으로 빠뜨림을 줄인다."
            2 -> "일이 겹치거나 중간에 끊길 때 기억과 순서가 흔들린다."
            3 -> "하던 일을 멈추면 이전 단계나 챙길 항목을 다시 확인해야 한다."
            4 -> "체크리스트나 다른 사람의 확인 없이는 여러 단계의 일을 유지하기 어렵다."
            else -> null
        }
        "시작·마무리" -> when (signal) {
            0 -> "필요한 일을 정한 시점에 시작해 끝까지 마무리한다."
            1 -> "첫 단계나 짧은 시간 목표를 정하면 시작하기 수월하다."
            2 -> "흥미·마감·보상에 따라 시작 시점과 마무리 속도가 크게 달라진다."
            3 -> "시작을 미루거나 중간 단계를 빠뜨려 다시 정리하는 일이 잦다."
            4 -> "마감 압박이나 외부 확인이 있어야 시작과 완료를 유지하기 쉽다."
            else -> null
        }
        "활동 조절" -> when (signal) {
            0 -> "앉아 있거나 쉬어야 하는 상황에서도 몸과 생각의 속도를 조절한다."
            1 -> "짧은 움직임이나 휴식이 있으면 안정적으로 머무를 수 있다."
            2 -> "상황이 길어지거나 지루해지면 움직임과 초조함이 달라진다."
            3 -> "자세를 바꾸거나 자리를 옮기고 싶은 충동이 자주 생긴다."
            4 -> "움직임을 제한해야 할 때 불편이 커져 활동 흐름을 유지하기 어렵다."
            else -> null
        }
        "즉각 반응·충동 조절" -> when (signal) {
            0 -> "말하거나 결정하기 전 잠시 멈추고 결과를 확인한다."
            1 -> "짧은 멈춤이나 기준을 정해 두면 반응을 조절할 수 있다."
            2 -> "감정·긴급성·보상에 따라 멈추는 정도가 달라진다."
            3 -> "먼저 말하거나 행동한 뒤 상황을 수습하거나 수정하는 일이 잦다."
            4 -> "즉각적인 반응을 미루기 어려워 관계나 선택에 후속 부담이 생긴다."
            else -> null
        }
        "기다림·전환" -> when (signal) {
            0 -> "차례나 일정이 바뀌어도 다음 순서를 받아들이고 이동한다."
            1 -> "예고·타이머·다음 일정 안내가 있으면 전환이 수월하다."
            2 -> "전환의 예측 가능성과 흥미도에 따라 반응이 달라진다."
            3 -> "기다림이 길어지거나 하던 일을 멈추면 다시 집중하기까지 시간이 걸린다."
            4 -> "기다림이나 갑작스러운 전환이 반복되면 다음 활동을 이어가기 어렵다."
            else -> null
        }
        "자기중심성" -> when (signal) {
            0 -> "자신의 목표와 상대의 필요를 함께 확인하고 합의점을 찾는다."
            1 -> "상대에게 기본 배려를 지키면서 자신의 책임과 여유도 고려한다."
            2 -> "관계와 상황을 살핀 뒤 자신의 입장과 상대의 요구를 조정한다."
            3 -> "자신의 목표나 편의를 먼저 정하고 필요할 때 상대의 입장을 확인한다."
            4 -> "상대에게 미칠 영향보다 자신의 목적 달성을 우선하는 선택이 잦다."
            else -> null
        }
        "물질·보상 지향" -> when (signal) {
            0 -> "즉각적인 이익보다 공정성·관계·장기 결과를 함께 고려한다."
            1 -> "보상을 고려하되 예산·책임·주변 사람의 부담을 확인한다."
            2 -> "얻는 이익과 감수할 비용을 비교해 상황에 맞게 결정한다."
            3 -> "눈앞의 보상이나 인정이 다른 조건보다 우선되는 때가 있다."
            4 -> "장기적 불편이나 타인의 부담보다 빠른 이익을 우선하는 선택이 잦다."
            else -> null
        }
        "냉담성" -> when (signal) {
            0 -> "상대의 감정 신호를 알아차리고 공감이나 도움으로 반응한다."
            1 -> "감정을 인정하고 가능한 범위에서 반응하며 필요하면 경계를 지킨다."
            2 -> "상대가 원하는 반응을 확인한 뒤 공감과 문제 해결 사이에서 조정한다."
            3 -> "감정보다 사실 확인이나 해결책에 먼저 집중해 정서적 반응이 늦어진다."
            4 -> "상대의 불편이나 감정을 뒤로 미루고 자신의 일을 우선하는 때가 많다."
            else -> null
        }
        "충동성" -> when (signal) {
            0 -> "바로 행동하기보다 결과와 대안을 확인하고 선택한다."
            1 -> "잠시 멈추고 손익이나 관계에 미칠 영향을 살핀다."
            2 -> "시간 압박·감정·주변 분위기에 따라 반응 속도가 달라진다."
            3 -> "먼저 행동한 뒤 결과를 확인하고 수정하는 일이 잦다."
            4 -> "결과를 충분히 살피기 전에 즉시 행동해 손해나 갈등이 생기는 일이 잦다."
            else -> null
        }
        else -> null
    }

    private fun contextualize(question: OneStageQuestion): OneStageQuestion {
        val focus = responseFocus(question.id) ?: return question
        return question.copy(choices = question.choices.map { choice ->
            val detail = responseDetail(question.domain, choice.signal) ?: return@map choice
            choice.copy(text = "선택 맥락 · $focus: $detail")
        })
    }

    fun questions(test: OneStageTestId): List<OneStageQuestion> = all.filter {
        when (test) {
            OneStageTestId.NBTI -> it.id.startsWith("NBTI-")
            OneStageTestId.ADHD -> it.id.startsWith("ADHD-")
            OneStageTestId.PSYCHOPATHY -> it.id.startsWith("PSY-")
        }
    }.map(::contextualize)
}

internal object OneStageScoring {
    private const val MIN_DOMAIN_EVIDENCE = 3
    private data class NbtiType(val code: String, val displayName: String?, val balancedAxes: List<String>)

    private fun nbtiType(domains: List<OneStageDomainResult>): NbtiType? {
        val axes = listOf("EI", "SN", "TF", "JP").map { key ->
            domains.firstOrNull { it.domain == key } ?: return null
        }
        if (axes.any { it.evidence.size < MIN_DOMAIN_EVIDENCE }) return null
        val balanced = axes.mapIndexedNotNull { index, axis ->
            if (kotlin.math.abs(axis.meanSignal) <= 0.25) listOf("EI", "SN", "TF", "JP")[index] else null
        }
        val letters = axes.mapIndexed { index, axis ->
            if (kotlin.math.abs(axis.meanSignal) <= 0.25) "?"
            else {
                val positive = axis.meanSignal > 0.25
                when (index) {
                    0 -> if (positive) "E" else "I"
                    1 -> if (positive) "S" else "N"
                    2 -> if (positive) "T" else "F"
                    else -> if (positive) "J" else "P"
                }
            }
        }
        val code = letters.joinToString("")
        val names = mapOf(
            "ISTJ" to "차분한 책임가", "ISFJ" to "친절한 관찰자",
            "INFJ" to "깊이 보는 조언자", "INTJ" to "전략적인 설계자",
            "ISTP" to "침착한 해결사", "ISFP" to "섬세한 감성가",
            "INFP" to "따뜻한 이상가", "INTP" to "호기심 많은 분석가",
            "ESTP" to "대담한 실행가", "ESFP" to "활기찬 표현가",
            "ENFP" to "자유로운 영감가", "ENTP" to "재치 있는 발상가",
            "ESTJ" to "체계적인 추진가", "ESFJ" to "다정한 조율자",
            "ENFJ" to "사람을 잇는 조력자", "ENTJ" to "비전을 이끄는 전략가"
        )
        return NbtiType(code, names[code], balanced)
    }

    private fun axisName(domain: String) = when (domain) {
        "EI" -> "에너지와 교류 방식"
        "SN" -> "정보를 받아들이는 방식"
        "TF" -> "판단할 때 중요하게 보는 기준"
        else -> "일정과 선택을 다루는 방식"
    }

    private fun axisDirection(domain: String, signal: Double): String {
        val (left, right) = when (domain) {
            "EI" -> "사람들과 주고받으며 생각을 키우는 방식" to "혼자 생각을 정리하며 에너지를 회복하는 방식"
            "SN" -> "확인 가능한 사실과 구체적인 경험을 먼저 살피는 방식" to "정보 사이의 관계와 앞으로의 가능성을 먼저 연결하는 방식"
            "TF" -> "일관된 기준과 논리적 근거를 먼저 검토하는 방식" to "사람에게 미치는 영향과 관계의 맥락을 함께 고려하는 방식"
            else -> "계획과 순서를 정해 차근차근 진행하는 방식" to "상황에 맞춰 선택지를 열어두고 유연하게 조정하는 방식"
        }
        return when {
            signal > 0.25 -> left
            signal < -0.25 -> right
            else -> "한쪽 선호가 뚜렷하지 않은 응답"
        }
    }

    private fun responseLevelPhrase(signal: Double): String = when {
        signal < 0.8 -> "드물게 나타났어요"
        signal < 1.6 -> "간헐적으로 나타났어요"
        signal < 2.4 -> "상황에 따라 빈도가 달라지는 모습이 나타났어요"
        signal < 3.2 -> "자주 나타났어요"
        else -> "매우 자주 나타났어요"
    }

    private fun axisPreferenceNarrative(domain: String, signal: Double): String =
        if (kotlin.math.abs(signal) <= 0.25) {
            "평균 선호가 중앙에 가까워 한 방향으로 정하기 어려워요."
        } else {
            "${axisDirection(domain, signal)}을 더 편안하게 선택하는 모습이 나타났어요."
        }

    private fun domainMeaning(test: OneStageTestId, domain: String): String = when (test) {
        OneStageTestId.ADHD -> when (domain) {
            "주의 유지" -> "해야 할 일에 주의를 붙들어 두고 다른 자극에서 다시 돌아오는 과정"
            "정리·작업기억" -> "여러 단계와 정보를 기억하며 순서를 정리하는 과정"
            "시작·마무리" -> "해야 할 일을 시작하고 마무리까지 이어가는 과정"
            "활동 조절" -> "몸과 생각의 속도를 상황에 맞게 조절하는 과정"
            "즉각 반응·충동 조절" -> "반응하기 전 잠시 멈추고 행동을 선택하는 과정"
            else -> "기다림과 순서 변경, 다른 활동으로 전환하는 과정"
        }
        OneStageTestId.PSYCHOPATHY -> when (domain) {
            "자기중심성" -> "자신의 목적을 상대의 필요보다 앞세우는 선택 경향"
            "물질·보상 지향" -> "즉각적인 보상이나 물질적 이익을 우선하는 선택 경향"
            "냉담성" -> "타인의 감정 신호에 거리를 두는 반응 경향"
            else -> "결과를 충분히 살피기 전에 행동으로 옮기는 충동적 선택 경향"
        }
        else -> domain
    }

    // A sensitivity check on the actual classification rule, not a prediction
    // of the next result. Only a complete directional axis can be checked.
    private fun nbtiRetestSensitivity(
        questions: List<OneStageQuestion>, domains: List<OneStageDomainResult>, professional: Boolean
    ): String? {
        if (nbtiType(domains) == null) return null
        val sensitive = listOf("EI", "SN", "TF", "JP").mapNotNull { axis ->
            val domain = domains.firstOrNull { it.domain == axis } ?: return@mapNotNull null
            if (kotlin.math.abs(domain.meanSignal) <= 0.25) return@mapNotNull null
            val axisQuestions = questions.filter { it.domain == axis }
            val byId = domain.evidence.associateBy { it.questionId }
            if (axisQuestions.size < MIN_DOMAIN_EVIDENCE ||
                axisQuestions.size != byId.size ||
                axisQuestions.map { it.id }.toSet() != byId.keys ||
                byId.values.any { it.choiceTags.metric != EvidenceMetric.DIRECTIONAL_PREFERENCE ||
                    it.choiceTags.rawSignal == null }
            ) return@mapNotNull null
            val sum = byId.values.sumOf { it.choiceTags.rawSignal!!.toDouble() }
            val changes = axisQuestions.count { question ->
                val old = byId.getValue(question.id).choiceTags.rawSignal!!
                question.choices.any { alternative ->
                    val newMean = (sum - old + alternative.signal) / axisQuestions.size
                    kotlin.math.abs(newMean) <= 0.25
                }
            }
            if (changes == 0) null else Triple(domain, changes, axisQuestions.size)
        }
        if (sensitive.isEmpty()) return null
        val axes = sensitive.joinToString("·") { it.first.domain }
        return if (professional) {
            val details = sensitive.joinToString("; ") { (domain, count, total) ->
                val mean = String.format(java.util.Locale.US, "%.2f", domain.meanSignal)
                "${domain.domain} 평균 $mean: ${count}/${total}개 항목에서 허용된 다른 선택 하나로 중앙 범주에 도달 가능"
            }
            "유형 표시의 경계 민감도\n$details. 중앙 범주는 −0.25~0.25로 표시 기준상 ?에 해당합니다. 이는 한 항목만 바꾼 가정 계산이며 실제 다음 검사 결과나 과거 유형이 달라진 이유를 알려주지는 않습니다."
        } else {
            "다시 검사할 때 달라질 수 있는 축\n$axes 축은 한 가지 선택만 달라져도 한쪽 글자 대신 균형에 가까운 표시로 바뀔 수 있어요. 유형의 글자가 달라지는 것과 성격이 크게 달라지는 것은 같은 이야기가 아니에요. 과거 결과가 달랐다면 당시 기록과 비교할 필요가 있어요."
        }
    }

    // Independent, directly measured patterns: the start items explicitly
    // concern initiating a task; the attention items concern sustaining it.
    // No cross-domain rank, diagnosis or motivation attribution.
    private fun adhdStartAttentionContrast(
        questions: List<OneStageQuestion>, domains: List<OneStageDomainResult>, professional: Boolean
    ): String? {
        val focusIds = questions.filter { it.domain == "주의 유지" }.map { it.id }.toSet()
        if (focusIds.size < MIN_DOMAIN_EVIDENCE) return null
        val focus = domains.firstOrNull { it.domain == "주의 유지" }?.evidence ?: return null
        if (focus.map { it.questionId }.toSet() != focusIds ||
            focus.any { it.choiceTags.metric != EvidenceMetric.ENDORSED_BEHAVIOR ||
                (it.choiceTags.rawSignal ?: 5) !in 0..1 }
        ) return null
        val startIds = setOf("ADHD-07", "ADHD-09", "ADHD-23")
        val start = domains.firstOrNull { it.domain == "시작·마무리" }?.evidence
            ?.filter { it.questionId in startIds } ?: return null
        if (start.map { it.questionId }.toSet() != startIds ||
            start.any { it.choiceTags.metric != EvidenceMetric.ENDORSED_BEHAVIOR ||
                (it.choiceTags.rawSignal ?: -1) !in 3..4 }
        ) return null
        return if (professional) {
            "착수와 주의 유지의 독립된 양상\n주의 유지 ${focus.size}/${focusIds.size}개 지표는 모두 0~1 범주, 착수에 직접 해당하는 ${start.size}개 지표는 모두 3~4 범주입니다. 서로 다른 실행 과정의 자기보고 양상이므로 총점으로 비교하거나 동기 부족 또는 ADHD 진단으로 해석하지 않습니다."
        } else {
            "집중을 이어 가는 힘과 일을 시작하는 힘\n시작한 뒤 주의를 이어 가는 경험은 비교적 수월하지만, 중요해도 흥미가 적은 일이나 여유 있게 마감해야 하는 일에 첫발을 떼는 경험은 반복해서 부담스러운 쪽이에요. 의지나 성실함의 평가가 아니라, 일의 시작과 지속을 구분해 이해할 단서입니다. 작은 첫 단계나 시작 시간을 정해 보는 방법을 선택할 수 있어요."
        }
    }

    private fun responseSignalRange(domain: OneStageDomainResult): Double? {
        val signals = domain.evidence.mapNotNull { it.choiceTags.rawSignal }
        return if (signals.size < 3) null else
            (signals.maxOrNull() ?: 0).toDouble() - (signals.minOrNull() ?: 0).toDouble()
    }

    private fun oneStageDistributionNarrative(
        test: OneStageTestId, domain: OneStageDomainResult
    ): String? {
        val signals = domain.evidence.mapNotNull { it.choiceTags.rawSignal?.toDouble() }
        if (signals.size < MIN_DOMAIN_EVIDENCE) return null
        val metric = domain.evidence.map { it.choiceTags.metric }.distinct().singleOrNull() ?: return null
        val minimum = signals.minOrNull() ?: return null
        val maximum = signals.maxOrNull() ?: return null
        val range = maximum - minimum
        if (range < 2.0) return null

        val preference = test == OneStageTestId.NBTI
        val lowerBoundary = if (preference) -1.0 else 1.0
        val upperBoundary = if (preference) 1.0 else 3.0
        val lower = signals.count { it <= lowerBoundary }
        val upper = signals.count { it >= upperBoundary }
        val middle = signals.size - lower - upper
        val total = signals.size.toDouble()
        val shape = when {
            lower > 0 && upper > 0 && (lower + upper) / total >= 0.75 && middle / total <= 0.25 -> "양끝 집중형"
            middle / total >= 0.5 -> "중간 중심형"
            lower / total >= 0.6 -> "낮은 구간 집중형"
            upper / total >= 0.6 -> "높은 구간 집중형"
            else -> "혼합형"
        }
        val broad = range >= 3.0
        val observation = if (test == OneStageTestId.PSYCHOPATHY) {
            when (shape) {
                "양끝 집중형" -> if (broad) "낮은 선택 경향과 높은 선택 경향이 뚜렷하게 나뉘며, 중간 수준은 드물어요." else "낮은 행동·선택 경향과 높은 행동·선택 경향이 함께 나타나지만, 강도 차이는 비교적 완만해요."
                "중간 중심형" -> if (broad) "중간 수준의 행동·선택 경향이 중심이지만, 일부 세부 주제에서는 크게 달라져요." else "중간 수준의 행동·선택 경향이 중심이에요."
                "낮은 구간 집중형" -> if (broad) "낮은 행동·선택 경향이 중심이지만, 일부 세부 주제에서는 높은 경향도 나타나요." else "해당 행동·선택 경향은 낮은 편이에요."
                "높은 구간 집중형" -> if (broad) "높은 행동·선택 경향이 중심이지만, 일부 세부 주제에서는 낮은 경향도 나타나요." else "해당 행동·선택 경향은 높은 편이에요."
                else -> if (broad) "세부 주제에 따라 행동·선택 경향의 강도가 크게 달라져요." else "세부 주제에 따라 행동·선택 경향의 강도가 달라져요."
            }
        } else when (metric) {
            EvidenceMetric.ENDORSED_BEHAVIOR -> when (shape) {
                "양끝 집중형" -> "실행이 수월한 때와 쉽지 않은 때가 함께 나타나며, 중간 수준은 드물어요."
                "중간 중심형" -> if (broad) "실행의 수월함은 중간 수준이 중심이지만, 일부 세부 주제에서는 어려움의 크기가 달라져요." else "실행의 수월함은 중간 수준이 중심이에요."
                "낮은 구간 집중형" -> "익숙한 행동 방식은 대체로 유지되지만, 일부 상황에서는 실행의 수월함이 달라져요."
                "높은 구간 집중형" -> "실행에 어려움을 느끼는 경향이 상대적으로 뚜렷해요."
                else -> if (broad) "세부 주제에 따라 실행의 수월함이 크게 달라져요." else "대체로 비슷한 수준이지만 일부 세부 주제에서 실행의 수월함이 달라져요."
            }
            EvidenceMetric.DIRECTIONAL_PREFERENCE -> when (shape) {
                "양끝 집중형" -> "서로 반대되는 선호가 함께 나타나며, 중간 선택은 드문 편이에요."
                "중간 중심형" -> if (broad) "중간 선택이 중심이지만, 일부 세부 주제에서는 선호 방향이 크게 달라져요." else "중간 선택이 중심을 이루고 양쪽 선호의 차이는 비교적 완만해요."
                "낮은 구간 집중형" -> "음의 방향 선호가 상대적으로 많이 나타나요."
                "높은 구간 집중형" -> "양의 방향 선호가 상대적으로 많이 나타나요."
                else -> if (broad) "양쪽 선호가 함께 나타나며 선택 강도도 넓게 펼쳐져요." else "선호 방향이 한쪽으로 모이지 않고 질문에 따라 달라져요."
            }
            else -> when (shape) {
                "양끝 집중형" -> "경험이 적은 경우와 크게 느껴지는 경우가 함께 나타나며, 중간 수준은 드물어요."
                "중간 중심형" -> if (broad) "중간 수준의 경험이 중심이지만, 일부 세부 주제에서는 경험의 정도가 크게 달라져요." else "중간 수준의 경험이 중심을 이루고 선택 폭도 비교적 좁아요."
                "낮은 구간 집중형" -> "해당 경험은 드물거나 일상에 미치는 영향이 크지 않은 편이에요."
                "높은 구간 집중형" -> "해당 경험이 자주 나타나거나 일상에 미치는 영향이 큰 편이에요."
                else -> if (broad) "세부 주제에 따라 경험의 정도가 크게 달라져요." else "전반적인 양상은 비슷하지만 일부 세부 주제에서 차이가 나타나요."
            }
        }
        val label = if (test == OneStageTestId.NBTI) axisName(domain.domain) else domain.domain
        return "$label: $observation"
    }

    private fun profileContrast(
        test: OneStageTestId, domains: List<OneStageDomainResult>
    ): OneStageProfileContrast? {
        // Only NBTI's four axes share a common directional-preference construct.
        // ADHD and psychopathy domains are distinct constructs and must not be ranked.
        if (test != OneStageTestId.NBTI) return null
        val requiredAxes = setOf("EI", "SN", "TF", "JP")
        val eligible = domains.filter { it.evidence.size >= 3 }
        // The report says "all four axes"; never compare only a partial subset.
        if (eligible.map { it.domain }.toSet() != requiredAxes) return null
        val value: (OneStageDomainResult) -> Double = { domain -> kotlin.math.abs(domain.meanSignal) }
        val ordered = eligible.sortedBy(value)
        val weaker = ordered.first()
        val stronger = ordered.last()
        val difference = value(stronger) - value(weaker)
        val threshold = 0.5
        if (difference < threshold) return null
        return OneStageProfileContrast(stronger.domain, weaker.domain, difference)
    }

    private fun profileContrastSummary(
        test: OneStageTestId, contrast: OneStageProfileContrast
    ): String = if (test == OneStageTestId.NBTI) {
        "네 축을 함께 놓으면 ${axisName(contrast.strongerDomain)}에서 한쪽 선호가 ${axisName(contrast.weakerDomain)}보다 더 뚜렷해요. 이는 성향의 우열이 아니라 선택 방향의 선명도 차이예요."
    } else {
        "${contrast.strongerDomain}과 ${contrast.weakerDomain}의 측정 특성이 서로 달랐어요. 두 영역은 다른 행동 주제를 다루므로 각각의 상황 안에서 이해하는 것이 정확해요."
    }

    /**
     * Test-specific synthesis sits above the domain narratives: it connects related
     * stages without inventing a cross-domain score or treating distinct constructs
     * as interchangeable.
     */
    private fun oneStageSpecializedSynthesis(
        test: OneStageTestId, domains: List<OneStageDomainResult>, professional: Boolean
    ): Pair<String, String>? {
        val byDomain = domains.associateBy { it.domain }
        fun supported(vararg keys: String): Boolean =
            keys.all { (byDomain[it]?.evidence?.size ?: 0) >= MIN_DOMAIN_EVIDENCE }
        fun band(signal: Double, low: String, middle: String, high: String): String = when {
            signal < 1.6 -> low
            signal < 2.4 -> middle
            else -> high
        }
        return when (test) {
            OneStageTestId.NBTI -> {
                if (!supported("EI", "SN", "TF", "JP")) return null
                fun preference(key: String, positive: String, negative: String, balanced: String): String {
                    val signal = byDomain.getValue(key).meanSignal
                    return when {
                        signal > 0.25 -> positive
                        signal < -0.25 -> negative
                        else -> balanced
                    }
                }
                val interaction = preference(
                    "EI", "사람들과 생각을 주고받으며 발전시키는 방식이 조금 더 편안한 쪽입니다.",
                    "혼자 생각을 정리하며 에너지를 회복하는 방식에 더 가까운 선호입니다.",
                    "교류와 혼자 정리 중 어느 한쪽을 더 편안해한다고 정할 수는 없습니다."
                )
                val information = preference(
                    "SN", "새로운 정보를 만날 때는 구체적인 사실과 경험을 먼저 확인하는 시선이 두드러집니다.",
                    "새로운 정보 앞에서는 정보 사이의 관계와 가능성을 먼저 연결하는 시선이 두드러집니다.",
                    "사실 중심과 가능성 중심 중 어느 쪽을 먼저 택하는지 역시 뚜렷하지 않습니다."
                )
                val judgment = preference(
                    "TF", "결정할 때는 일관된 기준과 논리적 근거를 먼저 검토하는 쪽에 가깝습니다.",
                    "판단할 때 사람에게 미치는 영향과 관계의 맥락을 먼저 고려하는 쪽에 가깝습니다.",
                    "판단에서 기준과 관계 중 어느 한쪽의 우선순위가 뚜렷하지 않습니다."
                )
                val planning = preference(
                    "JP", "실행할 일의 순서와 계획을 미리 정하는 방식을 더 편안하게 여깁니다.",
                    "실행 단계에서는 선택지를 열어두고 상황에 맞춰 조정하는 쪽을 더 선호합니다.",
                    "계획에 대한 선호는 중앙에 가까워 미리 정하기와 유연한 조정 중 하나를 택했다고 말하기 어렵습니다."
                )
                val body = if (!professional) {
                    "$interaction $information\n\n$judgment $planning"
                } else {
                    val names = mapOf("EI" to "교류", "SN" to "정보", "TF" to "판단", "JP" to "계획")
                    val opposed = mutableListOf<String>()
                    val centered = mutableListOf<String>()
                    val neutralIncluded = mutableListOf<String>()
                    val uniform = mutableListOf<String>()
                    names.forEach { (key, name) ->
                        val signs = byDomain.getValue(key).evidence.mapNotNull { it.choiceTags.rawSignal }
                        if (signs.size >= MIN_DOMAIN_EVIDENCE) {
                            when {
                                signs.all { it == 0 } -> centered.add(name)
                                signs.any { it > 0 } && signs.any { it < 0 } -> opposed.add(name)
                                signs.any { it == 0 } -> neutralIncluded.add(name)
                                else -> uniform.add(name)
                            }
                        }
                    }
                    buildString {
                        if (opposed.isNotEmpty()) append("${opposed.joinToString("·")} 축은 서로 반대되는 선호 방향이 공존합니다. 평균만으로는 그 차이가 가려질 수 있습니다. ")
                        if (centered.isNotEmpty()) append("${centered.joinToString("·")} 축은 중간 선택으로만 이루어졌습니다. 양쪽 방향이 서로 상쇄된 경우와는 다릅니다. ")
                        if (neutralIncluded.isNotEmpty()) append("${neutralIncluded.joinToString("·")} 축에는 한쪽 방향과 중간 선택이 함께 있습니다. 반대 방향까지 선택했다고 볼 수는 없습니다. ")
                        if (uniform.isNotEmpty()) append("${uniform.joinToString("·")} 축의 선택 방향은 각각 일치합니다. 어느 정도로 선호하는지는 각 축의 위치에서 확인할 수 있습니다. ")
                        append("\n\n네 축은 각각 독립적인 선호 차원입니다. 이 조합은 네 방향을 함께 이해하기 위한 설명이며, 별도의 합산 점수나 행동 예측은 아닙니다.")
                    }.trim()
                }
                (if (professional) "네 축 조합과 해석 범위" else "네 축이 만드는 나만의 조합") to body
            }
            OneStageTestId.ADHD -> {
                val keys = listOf(
                    "주의 유지", "정리·작업기억", "시작·마무리",
                    "활동 조절", "즉각 반응·충동 조절", "기다림·전환"
                )
                if (!supported(*keys.toTypedArray())) return null
                val focus = byDomain.getValue("주의 유지").meanSignal
                val memory = byDomain.getValue("정리·작업기억").meanSignal
                val start = byDomain.getValue("시작·마무리").meanSignal
                val activity = byDomain.getValue("활동 조절").meanSignal
                val pause = byDomain.getValue("즉각 반응·충동 조절").meanSignal
                val transition = byDomain.getValue("기다림·전환").meanSignal
                val focusBand = band(focus, "낮은 범위", "중간 범위", "높은 범위")
                val memoryBand = band(memory, "낮은 범위", "중간 범위", "높은 범위")
                val firstStage = when {
                    focus < 1.6 && memory < 1.6 ->
                        "주의를 유지하거나 필요한 정보를 정리하는 어려움은 모두 낮은 범위입니다."
                    focus >= 2.4 && memory >= 2.4 ->
                        "주의 유지와 정보 정리에서 모두 부담 신호가 뚜렷합니다. 여러 단계의 일을 진행할 때 두 과정에 필요한 지원을 따로 생각해 볼 수 있습니다."
                    else ->
                        "주의 유지와 정보 정리는 서로 다른 단계입니다. 주의 유지 부담은 ${focusBand}, 정보 정리 부담은 ${memoryBand}입니다. 한 가지 일에 몰입하는 것과 그 일에 필요한 여러 정보를 머릿속에 정리하는 일은 같지 않습니다."
                }
                val startStage = band(
                    start, "일의 시작과 마무리에서는 어려움이 적은 편입니다.",
                    "일의 시작과 마무리에서 느끼는 어려움은 중간 범위입니다.",
                    "해야 할 일을 아는 것만으로 시작하거나 마무리하기 쉬운 것은 아닙니다. 이 단계의 부담 신호가 뚜렷합니다."
                )
                val activityStage = band(
                    activity, "몸의 움직임을 상황에 맞추는 부담은 낮게 나타납니다.",
                    "활동량을 상황에 맞추는 어려움은 중간 범위에 있습니다.",
                    "움직임과 휴식의 리듬을 조절하는 영역은 부담 신호가 뚜렷합니다."
                )
                val pauseStage = band(
                    pause, "행동에 앞서 잠시 멈추고 결과를 살피는 데 관한 어려움은 적은 편입니다.",
                    "말이나 행동에 앞서 멈추는 과정의 부담은 중간 범위입니다.",
                    "즉각 반응을 늦추고 선택을 다시 살피는 어려움은 높은 편입니다."
                )
                val transitionStage = band(
                    transition, "하던 일을 멈추거나 다음 순서를 기다리는 어려움은 낮게 나타납니다.",
                    "기다림과 다음 활동으로의 전환에서 느끼는 어려움은 중간 범위에 있습니다.",
                    "한 가지 일을 끝냈더라도 다음 일로 옮겨 가는 과정이 별도의 부담일 수 있습니다. 기다림·전환 영역은 높은 범위입니다."
                )
                val body = buildString {
                    append("$firstStage ")
                    append("$startStage\n\n")
                    append("$activityStage $pauseStage $transitionStage ")
                    append(if (professional) {
                        "여섯 과정은 서로 다른 실행 기능을 다루므로 하나의 총점이나 우열 순위로 합산하지 않습니다."
                    } else {
                        "각 단계의 조건을 따로 살피면 어떤 환경에서 흐름이 이어지고 어디에서 추가적인 도움이 필요한지 구체적으로 찾을 수 있습니다."
                    })
                }
                (if (professional) "실행 단계별 연결과 측정 경계" else "집중에서 전환까지 이어지는 실행 흐름") to body
            }
            OneStageTestId.PSYCHOPATHY -> {
                val keys = listOf("자기중심성", "물질·보상 지향", "냉담성", "충동성")
                if (!supported(*keys.toTypedArray())) return null
                val goal = byDomain.getValue("자기중심성").meanSignal
                val reward = byDomain.getValue("물질·보상 지향").meanSignal
                val emotion = byDomain.getValue("냉담성").meanSignal
                val impulse = byDomain.getValue("충동성").meanSignal
                val goalLine = band(goal,
                    "관계에서 자신의 목적을 상대의 필요보다 앞세우는 선택 경향은 낮은 편입니다.",
                    "관계에서 자신의 목적을 상대의 필요보다 앞세우는 선택 경향은 중간 범위입니다.",
                    "이해관계가 부딪칠 때 자신의 목적을 앞세우는 선택이 뚜렷한 편입니다.")
                val emotionLine = band(emotion,
                    "타인의 감정이나 어려움에 거리를 두는 반응은 낮은 범위입니다.",
                    "타인의 감정이나 어려움에 거리를 두는 반응은 중간 범위입니다.",
                    "타인의 감정이나 어려움에 거리를 두는 반응이 비교적 뚜렷합니다.")
                val rewardLine = band(reward,
                    "관계·책임보다 보상과 이익을 앞세우는 선택은 낮은 범위입니다.",
                    "관계·책임보다 보상과 이익을 앞세우는 선택은 중간 범위입니다.",
                    "보상과 이익을 관계나 책임보다 먼저 고려하는 선택이 비교적 두드러집니다.")
                val impulseLine = band(impulse,
                    "결과를 충분히 살피기 전에 행동으로 옮기는 경향은 낮은 편입니다.",
                    "결과를 충분히 살피기 전에 행동으로 옮기는 경향은 중간 범위입니다.",
                    "행동을 먼저 시작하고 결과를 나중에 살피는 선택 경향이 뚜렷한 편입니다.")
                val body = if (!professional) {
                    "$goalLine $emotionLine 목표의 우선순위와 정서 신호를 다루는 방식은 별개의 과정입니다.\n\n$rewardLine $impulseLine"
                } else {
                    val relationship = when {
                        goal >= 2.4 && emotion < 1.6 -> "자신의 목적을 앞세우는 선택은 두드러지지만 상대의 감정에 거리를 두는 반응은 낮습니다. 자신의 이익을 중시한다는 이유만으로 타인의 감정을 외면한다고 판단할 수 없습니다."
                        goal < 1.6 && emotion >= 2.4 -> "자신의 목적을 앞세우는 선택은 낮지만 상대의 감정에 거리를 두는 반응은 두드러집니다. 이해관계에 관한 판단과 정서적 반응을 구별해야 합니다."
                        else -> "관계에서 무엇을 우선하는지와 상대의 감정에 어떤 반응을 보이는지는 별개의 정보입니다. 한 영역의 수준만으로 다른 영역을 설명할 수 없습니다."
                    }
                    val decision = when {
                        reward >= 2.4 && impulse < 1.6 -> "보상 중심 선택은 두드러지지만 충동적 선택은 낮습니다. 보상을 중요하게 여기는 것과 충분히 생각하지 않고 행동하는 것은 다릅니다."
                        reward < 1.6 && impulse >= 2.4 -> "보상 중심 선택은 낮지만 충동적 선택은 두드러집니다. 즉각적인 행동을 금전적 이익을 추구한 결과로 해석할 근거는 없습니다."
                        else -> "보상에 대한 판단과 행동 전 멈춤도 서로 다른 측정 주제입니다. 두 수준이 비슷해도 하나가 다른 하나의 원인임을 뜻하지 않습니다."
                    }
                    "$relationship\n\n$decision 네 영역을 하나의 성향 지수로 합산하거나 진단·범죄성·위험도를 예측하지 않습니다."
                }
                (if (professional) "관계·보상·정서·충동의 독립 구조" else "관계와 선택을 보는 네 가지 렌즈") to body
            }
        }
    }

    private fun oneStageStoryScene(test: OneStageTestId, domain: String): String = when (test) {
        OneStageTestId.NBTI -> when (domain) {
            "EI" -> "혼자 집중할 때와 여럿이 함께할 때의 에너지 흐름을 살펴보면,"
            "SN" -> "새로운 정보 앞에서 무엇을 먼저 살피는지 보면,"
            "TF" -> "의견이 부딪히고 결정을 내려야 하는 순간에는,"
            else -> "하루의 일정과 예상 밖의 변화를 마주할 때는,"
        }
        OneStageTestId.ADHD -> when (domain) {
            "주의 유지" -> "읽던 흐름이나 하던 일에 집중해야 하는 순간에는,"
            "정리·작업기억" -> "여러 할 일과 준비물을 한꺼번에 챙겨야 할 때는,"
            "시작·마무리" -> "첫 단추를 끼우고 마지막 매듭을 지어야 할 때는,"
            "활동 조절" -> "몸의 속도와 주변의 리듬을 맞춰야 할 때는,"
            "즉각 반응·충동 조절" -> "말이나 행동이 먼저 튀어나오려는 순간에는,"
            else -> "하던 일을 멈추고 다음 장면으로 넘어가야 할 때는,"
        }
        OneStageTestId.PSYCHOPATHY -> when (domain) {
            "자기중심성" -> "내 계획과 상대의 사정이 마주치는 순간에는,"
            "물질·보상 지향" -> "눈앞의 보상과 나중에 감당할 몫을 저울질할 때는,"
            "냉담성" -> "상대의 표정과 말투에서 마음의 변화를 알아차려야 할 때는,"
            else -> "바로 행동하고 싶은 마음과 결과를 생각하는 마음이 맞설 때는,"
        }
    }

    private fun narrativeEvidence(
        test: OneStageTestId, domain: OneStageDomainResult
    ): List<AssessmentNarrativeEvidence> = domain.evidence.map { item ->
        AssessmentNarrativeEvidence(
            domain = domain.domain,
            prompt = item.prompt,
            selectedText = item.selectedText,
            score = item.choiceTags.rawSignal?.toDouble(),
            meaning = if (test == OneStageTestId.NBTI) "PREFERENCE" else "BEHAVIOR",
            metric = item.choiceTags.metric,
            contextTags = item.questionTags.contextTags,
            // Axis/domain scores are not cross-compared here; NBTI axis contrast has
            // its own explicit, test-specific path in profileContrast.
            comparisonGroup = null,
            comparisonValue = null
        )
    }

    private fun oneStageBehaviorContext(
        test: OneStageTestId, domain: String, signal: Double
    ): String {
        val band = when {
            signal < 1.6 -> "LOW"
            signal < 2.4 -> "MIDDLE"
            else -> "HIGH"
        }
        return when (test) {
            OneStageTestId.ADHD -> when (domain) {
                "주의 유지" -> when (band) {
                    "LOW" -> "관심을 둔 일을 이어 가고 다시 집중하는 과정이 비교적 수월하게 나타납니다. 이 안정된 흐름은 여러 일을 이어 갈 때 여유를 만드는 바탕이 될 수 있습니다."
                    "MIDDLE" -> "과제의 흥미도와 주변 환경에 따라 집중의 흐름이 달라질 수 있습니다. 어떤 조건에서 몰입이 잘 이어지는지 살펴보면 자신에게 맞는 작업 리듬을 찾는 데 도움이 됩니다."
                    else -> "흥미가 낮거나 방해 자극이 많은 환경에서는 집중을 다시 붙잡는 데 에너지가 더 들 수 있습니다. 주변 자극을 줄이거나 과제를 짧게 나누는 방법을 고려할 수 있습니다."
                }
                "정리·작업기억" -> when (band) {
                    "LOW" -> "정보와 순서를 정리하는 과정이 비교적 자연스럽게 이어집니다. 여러 단계의 일을 맡을 때도 전체 흐름을 놓치지 않고 다음 행동을 정하는 데 도움이 될 수 있습니다."
                    "MIDDLE" -> "기억해야 할 단계가 많아질수록 정리 방식의 차이가 드러날 수 있습니다. 일의 복잡도에 따라 머릿속으로 처리할 부분과 외부에 적어 둘 부분을 나누어 볼 수 있습니다."
                    else -> "여러 단계를 한꺼번에 기억해야 할 때는 메모와 순서표가 외부 기억 장치가 되어 줄 수 있습니다."
                }
                "시작·마무리" -> when (band) {
                    "LOW" -> "일을 시작하고 마무리하는 흐름이 비교적 안정적으로 나타납니다. 작은 계획을 실제 결과로 이어 가는 데 이 리듬을 활용할 수 있습니다."
                    "MIDDLE" -> "일의 크기와 마감 조건에 따라 시작과 마무리의 수월함이 달라질 수 있습니다. 과제를 작은 첫 단계와 확인 가능한 마무리 기준으로 나누어 살펴보면 좋습니다."
                    else -> "첫 단계와 마무리 기준을 분명히 해 두면 시작과 끝을 이어 가는 데 도움이 될 수 있습니다."
                }
                "활동 조절" -> when (band) {
                    "LOW" -> "몸과 생각의 속도를 상황에 맞추는 과정이 비교적 원활하게 나타납니다. 활동과 휴식의 리듬을 조절하며 주변 흐름에 맞추는 데 도움이 될 수 있습니다."
                    "MIDDLE" -> "활동량과 환경의 요구에 따라 몸의 리듬을 맞추는 방식이 달라질 수 있습니다. 집중이 필요한 시간과 움직임이 필요한 시간을 구분해 보는 것이 유용합니다."
                    else -> "움직일 수 있는 틈과 오래 앉아 있어야 하는 환경은 몸의 리듬에 서로 다른 요구를 줄 수 있습니다."
                }
                "즉각 반응·충동 조절" -> when (band) {
                    "LOW" -> "반응하기 전 상황과 결과를 살피는 과정이 비교적 자연스럽게 나타납니다. 대화나 결정에서 상대와 상황을 함께 고려할 여지를 만들어 줍니다."
                    "MIDDLE" -> "시간 압박이나 감정의 크기에 따라 반응 속도가 달라질 수 있습니다. 여유가 있는 상황과 급한 상황에서 선택 과정이 어떻게 달라지는지 살펴볼 수 있습니다."
                    else -> "감정이나 시간이 급해지는 순간에는 잠깐 멈출 여유가 선택을 다시 살피는 틈이 될 수 있습니다."
                }
                else -> when (band) {
                    "LOW" -> "하던 일에서 다음 활동으로 옮겨 가는 과정이 비교적 수월하게 나타납니다. 일정이 바뀌어도 흐름을 다시 잡는 데 도움이 될 수 있습니다."
                    "MIDDLE" -> "전환해야 할 일의 성격과 준비 시간에 따라 다음 활동으로 옮겨 가는 수월함이 달라질 수 있습니다. 다음 순서를 미리 확인하는 방식이 잘 맞는지 살펴볼 수 있습니다."
                    else -> "다음 순서가 미리 보이면 하던 일을 멈추고 새 활동으로 옮겨 가는 부담을 줄이는 데 도움이 될 수 있습니다."
                }
            }
            else -> when (domain) {
                "자기중심성" -> when (band) {
                    "LOW" -> "자신의 목표뿐 아니라 상대의 입장과 필요도 함께 고려하는 경향이 있습니다. 협의가 필요한 상황에서 선택의 균형을 잡는 자원이 될 수 있습니다."
                    "MIDDLE" -> "자신의 목표와 상대의 필요를 함께 살피며, 어떤 기준으로 선택할지 정리해 볼 수 있습니다. 서로의 요구를 확인하는 과정이 판단을 구체화하는 데 도움이 됩니다."
                    else -> "의견이 맞서는 순간에는 자신의 목표와 상대의 필요를 함께 살펴보는 과정이 선택의 균형을 잡는 데 도움이 될 수 있습니다."
                }
                "물질·보상 지향" -> when (band) {
                    "LOW" -> "눈앞의 보상뿐 아니라 이후 결과도 함께 살피는 경향이 있습니다. 단기 이익과 장기 계획을 함께 조율하는 데 도움이 될 수 있습니다."
                    "MIDDLE" -> "즉각적인 보상과 이후 결과를 나란히 살펴보고, 결정 전에 어떤 기준을 확인할지 정리해 볼 수 있습니다. 기준을 미리 분명히 하면 판단을 정돈하는 데 도움이 됩니다."
                    else -> "눈앞의 보상과 이후의 결과를 함께 살피면 당장의 이익과 장기적인 책임을 균형 있게 비교할 수 있습니다."
                }
                "냉담성" -> when (band) {
                    "LOW" -> "상대의 감정 신호를 알아차리고 반응하는 과정이 비교적 자연스럽게 나타납니다. 작은 신호를 일찍 포착해 대화의 오해를 줄이는 데 보탬이 될 수 있습니다."
                    "MIDDLE" -> "상대의 감정을 알아차리는 일과 그 감정에 맞춰 반응하는 일은 서로 다른 과정입니다. 두 과정을 나누어 살펴보면 관계에서 필요한 반응을 더 정확히 파악할 수 있습니다."
                    else -> "상대의 감정을 알아차리는 일과 그 감정에 반응하는 일은 별개의 과정입니다. 잠시 확인하고 묻는 행동이 관계를 이해하는 데 도움이 될 수 있습니다."
                }
                else -> when (band) {
                    "LOW" -> "행동하기 전 결과를 살피고 속도를 조절하는 경향이 있습니다. 결정 뒤에 생길 수 있는 불필요한 마찰을 줄이는 데 도움이 될 수 있습니다."
                    "MIDDLE" -> "행동하기 전에 어떤 결과를 확인할지 한두 가지 기준을 정해 두면, 중요한 선택을 차분히 살펴보는 데 도움이 됩니다."
                    else -> "즉시 행동하고 싶은 마음이 들 때 결과를 잠시 살피는 간격이 선택을 조절하는 데 도움이 될 수 있습니다."
                }
            }
        }
    }

    private fun oneStageProfessionalEvidenceLine(
        test: OneStageTestId, domain: OneStageDomainResult, evidenceCount: Int
    ): String {
        val mean = "%.2f".format(java.util.Locale.US, domain.meanSignal)
        if (test == OneStageTestId.NBTI) {
            val balanced = kotlin.math.abs(domain.meanSignal) <= 0.25
            val signedMean = if (domain.meanSignal > 0) "+$mean" else mean
            return if (balanced) {
                when (domain.domain) {
                    "EI" -> "에너지와 교류 방식의 선호 방향은 한쪽으로 정하지 않았으며, 평균 선호 신호는 ${mean}점입니다(${evidenceCount}개 항목)."
                    "SN" -> "정보를 받아들이는 관점의 선호 방향은 한쪽으로 정하지 않았으며, ${evidenceCount}개 항목의 평균 선호 신호는 ${mean}점입니다."
                    "TF" -> "판단 기준의 선호 방향은 한쪽으로 정하지 않았으며, 평균 선호 신호는 ${mean}점입니다(${evidenceCount}개 항목)."
                    else -> "일정과 계획을 다루는 방식의 선호 방향은 한쪽으로 정하지 않았으며, 평균 선호 신호는 ${mean}점(${evidenceCount}개 항목)입니다."
                }
            } else {
                val direction = axisDirection(domain.domain, domain.meanSignal)
                when (domain.domain) {
                    "EI" -> "에너지와 교류에서 더 편안한 쪽은 ${direction}입니다. 평균 선호 신호는 ${signedMean}점입니다(${evidenceCount}개 항목, -2~+2 척도)."
                    "SN" -> "정보를 받아들이는 관점에서는 ${direction}을 더 편안하게 선택합니다. 평균 선호 신호는 ${signedMean}점이며, ${evidenceCount}개 항목을 기준으로 했습니다."
                    "TF" -> "판단 기준의 선호 방향은 ${direction}입니다. 평균 선호 신호는 ${signedMean}점이며, ${evidenceCount}개 항목의 평균입니다."
                    else -> "일정과 선택을 다루는 선호 방향은 ${direction}입니다. 평균 선호 신호는 ${signedMean}점(${evidenceCount}개 항목, -2~+2 척도)입니다."
                }
            }
        }

        return when (test) {
            OneStageTestId.ADHD -> when (domain.domain) {
                "주의 유지" -> "주의 유지 영역의 평균은 $mean/4입니다. 산출에는 점수화된 자기보고 항목 ${evidenceCount}개가 포함됐습니다."
                "정리·작업기억" -> "${evidenceCount}개 자기보고 항목에서 정리·작업기억의 평균 신호는 $mean/4로 나타났습니다."
                "시작·마무리" -> "시작·마무리 영역은 $mean/4로 산출됐습니다. 점수화된 항목은 ${evidenceCount}개입니다."
                "활동 조절" -> "활동 조절 영역의 평균은 $mean/4입니다. ${evidenceCount}개 자기보고 항목을 기준으로 산출했습니다."
                "즉각 반응·충동 조절" -> "${evidenceCount}개 항목을 기준으로 보면, 즉각 반응·충동 조절의 평균은 $mean/4입니다."
                "기다림·전환" -> "기다림·전환 영역에서 산출된 평균은 $mean/4이며, ${evidenceCount}개 자기보고 항목이 반영됐습니다."
                else -> "${domain.domain}은 평균 $mean/4로 나타났습니다(${evidenceCount}개 자기보고 항목)."
            }
            OneStageTestId.PSYCHOPATHY -> when (domain.domain) {
                "자기중심성" -> "자기중심성은 $mean/4로 나타났습니다. 산출 근거는 선택 항목 ${evidenceCount}개입니다."
                "물질·보상 지향" -> "${evidenceCount}개 선택 항목의 평균을 보면, 물질·보상 지향은 $mean/4입니다."
                "냉담성" -> "냉담성 영역의 평균 신호는 $mean/4입니다(${evidenceCount}개 점수화 선택 항목)."
                "충동성" -> "충동성은 평균 $mean/4로 산출됐으며, ${evidenceCount}개 선택 항목이 포함됐습니다."
                else -> "${domain.domain}의 선택 항목 평균은 $mean/4입니다(${evidenceCount}개 항목)."
            }
            OneStageTestId.NBTI -> error("NBTI is handled by its independent preference scale")
        }
    }

    private fun oneStageDomainNarrative(
        test: OneStageTestId, domain: OneStageDomainResult, professional: Boolean
    ): String {
        val evidenceCount = domain.evidence.size
        if (evidenceCount < MIN_DOMAIN_EVIDENCE) {
            return "이 영역은 반복되는 선택 방향을 판단하기에 근거가 충분하지 않습니다. 근거가 더 확보되면 해석 범위를 넓힐 수 있습니다."
        }
        if (test == OneStageTestId.NBTI) {
            val balanced = kotlin.math.abs(domain.meanSignal) <= 0.25
            val direction = axisDirection(domain.domain, domain.meanSignal)
            val observation = if (balanced) {
                val signals = domain.evidence.mapNotNull { it.choiceTags.rawSignal }
                when {
                    signals.isNotEmpty() && signals.all { it == 0 } ->
                        "중간 선택이 일관되게 이어져 한쪽 선호가 뚜렷하지 않습니다."
                    signals.any { it > 0 } && signals.any { it < 0 } ->
                        "서로 다른 방향의 선택이 함께 나타나 평균 선호가 중앙에 가깝습니다."
                    signals.any { it == 0 } ->
                        "중간 선택이 중심이고 일부 세부 주제에서 한쪽 선호가 나타나지만, 전체 선호는 중앙에 가깝습니다."
                    else -> "평균 선호가 중앙에 가까워 한 방향으로 정하기 어렵습니다."
                }
            } else {
                "${direction}을 더 편안하게 선택하는 모습이 나타납니다."
            }
            val context = when (domain.domain) {
                "EI" -> "사람들과 이야기를 나누는 시간과 혼자 생각을 정리하는 시간은 서로 다른 방식으로 에너지를 채워 줍니다."
                "SN" -> "구체적인 사례를 살피는 시선과 가능성을 연결하는 시선은 정보를 이해하는 서로 다른 출발점입니다."
                "TF" -> "일관된 기준을 지키는 일과 사람에게 미칠 영향을 살피는 일은 판단에서 함께 작동할 수 있습니다."
                else -> "계획을 세우는 힘과 상황에 맞춰 조정하는 힘은 하루의 흐름을 만드는 두 가지 방식입니다."
            }
                val scene = oneStageStoryScene(test, domain.domain)
            val narrative = listOf(scene, observation).joinToString(" ")
            return if (professional) {
                oneStageProfessionalEvidenceLine(test, domain, evidenceCount)
            } else narrative
        }

        val meaning = domainMeaning(test, domain.domain)
        // ADHD and psychopathy use a forward 0–4 endorsement scale.
        // NBTI's separate -2–+2 preference scale returns above this branch.
        val observation = if (test == OneStageTestId.PSYCHOPATHY) {
            when {
                domain.meanSignal < 1.6 -> "${meaning}은 뚜렷하지 않았습니다."
                domain.meanSignal < 2.4 -> "${meaning}은 중간 범위로 나타났습니다."
                else -> "${meaning}은 비교적 뚜렷하게 나타났습니다."
            }
        } else {
            when {
                domain.meanSignal < 1.6 -> "${meaning}이 부담으로 작용하는 정도는 낮은 편입니다."
                domain.meanSignal < 2.4 -> "${meaning}은 중간 범위에 있어 한쪽으로 뚜렷하게 기울지 않았습니다."
                else -> "${meaning}에서 부담 신호가 뚜렷하게 나타났습니다."
            }
        }
        val context = oneStageBehaviorContext(test, domain.domain, domain.meanSignal)
        val scene = oneStageStoryScene(test, domain.domain)
        val narrative = listOf(scene, observation).joinToString(" ")
        if (!professional) return listOf(narrative, context)
            .joinToString(" ")
        // A wide range alone does not establish a difference between particular
        // life contexts. The evidence planner separately reports measured
        // distributions and supported context contrasts; avoid repeating a
        // generic or unmeasured contextual explanation here.
        return oneStageProfessionalEvidenceLine(test, domain, evidenceCount)
    }

    fun disclaimerFor(test: OneStageTestId): String = when (test) {
        OneStageTestId.NBTI -> "선호는 환경과 경험에 따라 달라질 수 있으며, 고정된 성격이나 능력의 한계를 뜻하지 않습니다."
        OneStageTestId.ADHD -> "이 결과만으로 ADHD를 진단할 수 없습니다. 어려움이 지속되면 전문가 평가를 받아보세요."
        OneStageTestId.PSYCHOPATHY -> "특정 행동 경향만으로 사람의 가치나 성격 전체를 판단할 수 없으며, 이 결과는 임상 진단·범죄성·위험도를 예측하지 않습니다."
    }

    fun analyze(test: OneStageTestId, questions: List<OneStageQuestion>, answers: List<Int>): OneStageResult {
        val answered = questions.indices.mapNotNull { index ->
            val question = questions[index]
            val answerIndex = answers.getOrNull(index) ?: -1
            if (answerIndex !in question.choices.indices) null
            else {
                val choice = question.choices[answerIndex]
                Triple(
                    question,
                    choice,
                    AssessmentEvidenceTagger.forOneStage(test, question) to
                        AssessmentEvidenceTagger.forOneStageChoice(test, choice)
                )
            }
        }
        val domains = answered.groupBy({ it.first.domain }, { it })
            .map { (domain, items) ->
                OneStageDomainResult(
                    domain = domain,
                    meanSignal = items.map { it.second.signal.toDouble() }.average(),
                    selectedTexts = items.map { it.second.text },
                    contextTags = items.flatMap { it.third.first.contextTags }.toSet(),
                    responseMetrics = items.map { it.third.second.metric }.toSet(),
                    evidence = items.map { item ->
                        OneStageAnswerEvidence(
                            questionId = item.first.id,
                            prompt = item.first.prompt,
                            selectedText = item.second.text,
                            questionTags = item.third.first,
                            choiceTags = item.third.second
                        )
                    }
                )
            }
            .sortedBy { it.domain }

        val contrast = profileContrast(test, domains)
        val evidenceProfile = AssessmentEvidenceProfileBuilder.fromOneStage(
            test, questions, OneStageResult(domains, "", "")
        )
        val generalPatternInsights = AssessmentNarrativeInsightComposer.compose(
            evidenceProfile, professional = false
        )
        val professionalPatternInsights = AssessmentNarrativeInsightComposer.compose(evidenceProfile, professional = true)
        val general = buildString {
            val type = if (test == OneStageTestId.NBTI) nbtiType(domains) else null
            if (type != null) {
                append(if (type.displayName != null) "나의 NBTI 유형\n" else "나의 NBTI 성향 조합\n")
                if (type.displayName != null) append("${type.displayName} · ${type.code}\n")
                else {
                    append("뚜렷한 선호 축 · ${type.code}\n")
                    append("네 축 각각에서 충분한 근거가 확보될 때만 대표 유형을 제시합니다. 현재는 유형을 확정하지 않고, 근거가 충분한 축만 개별적으로 설명합니다.\n")
                }
                if (type.balancedAxes.isNotEmpty()) append("${type.balancedAxes.joinToString("·")} 축은 평균 선호가 중앙에 가까워 한쪽 글자로 정하지 않았습니다. ?는 평균이 중앙에 가까운 축입니다.\n")
                append("\n")
            } else if (test == OneStageTestId.NBTI) {
                append("네 축 각각에서 충분한 근거가 확보될 때만 대표 유형을 제시합니다. 현재는 유형을 확정하지 않고, 근거가 충분한 축만 개별적으로 설명합니다.\n\n")
            }
            append(when (test) {
                OneStageTestId.NBTI -> "혼자 생각을 정리하고 이야기하는 시간, 이야기를 나누면서 생각이 선명해지는 시간. 에너지와 교류 방식은 저마다 달라요. 정보를 보는 시선, 판단의 기준, 일정을 다루는 방식까지 네 축이 어우러져 자신만의 조합을 만듭니다.\n\n"
                OneStageTestId.ADHD -> "할 일을 시작하는 순간과 중간에 끊겼다가 다시 이어 가는 순간에는 필요한 조절이 다릅니다. 집중 하나로 설명할 수 없는 흐름이에요. 주의 유지, 정보 정리와 기억, 시작과 마무리, 활동과 즉각 반응의 조절은 각기 다른 생활 경험입니다.\n\n"
                OneStageTestId.PSYCHOPATHY -> "이해관계가 엇갈리는 순간 무엇을 우선할지, 눈앞의 보상이 있을 때 이후의 결과를 얼마나 고려할지. 관계의 목표와 보상에 관한 판단, 상대의 감정에 대한 반응, 행동 전에 멈추는 일은 서로 다른 과정입니다. 어느 한 측면도 사람 전체의 가치를 말해 주지는 않습니다.\n\n"
            })
            if (domains.isEmpty()) {
                append("응답 근거가 없어 개인별 특성이나 영역 간 차이를 해석할 수 없습니다. 충분한 응답이 확보된 뒤 결과를 확인해 주세요.\n\n")
            }
            domains.forEachIndexed { index, d ->
                val heading = if (test == OneStageTestId.NBTI) axisName(d.domain) else d.domain
                append("${heading}에서는\n")
                append(oneStageDomainNarrative(test, d, professional = false))
                append("\n\n")
            }
            oneStageSpecializedSynthesis(test, domains, professional = false)?.let { (heading, body) ->
                append("$heading\n")
                append(body)
                append("\n\n")
            }
            when (test) {
                OneStageTestId.NBTI -> nbtiRetestSensitivity(questions, domains, professional = false)
                OneStageTestId.ADHD -> adhdStartAttentionContrast(questions, domains, professional = false)
                else -> null
            }?.let { append("$it\n\n") }
            val distributionInsights = domains.mapNotNull { domain ->
                oneStageDistributionNarrative(test, domain)
            }
            val distributionByLabel = distributionInsights.associateBy { it.substringBefore(": ") }
            val generalInsights = generalPatternInsights.map { insight ->
                val label = distributionByLabel.keys.firstOrNull { insight.startsWith("$it: ") }
                val distribution = label?.let(distributionByLabel::get)
                if (distribution == null) insight
                else "$insight ${distribution.substringAfter(": ")}"
            } + distributionInsights.filter { distribution ->
                val label = distribution.substringBefore(": ")
                generalPatternInsights.none { it.startsWith("$label: ") }
            }
            if (generalInsights.isNotEmpty()) {
                append("세부 경험의 차이\n")
                append(generalInsights.joinToString("\n\n"))
                append("\n\n")
            }
            contrast?.let {
                append("영역 간 비교\n")
                append(profileContrastSummary(test, it))
                append("\n\n")
            }
            append(when (test) {
                OneStageTestId.NBTI -> "\n\n이 결과를 일과 관계에서 편안함을 느끼는 조건을 찾는 데 활용해 보세요."
                OneStageTestId.ADHD -> "\n\n어려움이 생활에 계속 영향을 준다면, 구체적인 경험을 정리해 전문가와 상의하는 것도 도움이 됩니다."
                OneStageTestId.PSYCHOPATHY -> "\n\n자신의 선택이 관계에 미치는 영향을 돌아보고, 필요할 때 행동을 조정하는 연습으로 연결해 보세요."
            })
        }

        val professional = buildString {
            if (test == OneStageTestId.NBTI) {
                val type = nbtiType(domains)
                if (type != null) {
                    if (type.displayName != null) append("대표 유형 · ${type.displayName} (${type.code})\n")
                    else {
                        append("뚜렷한 선호 축 조합 · ${type.code}\n")
                        append("네 축 각각에서 충분한 근거가 확보될 때만 대표 유형을 제시합니다. 현재는 유형을 확정하지 않고, 근거가 충분한 축만 개별적으로 설명합니다.\n")
                    }
                    if (type.balancedAxes.isNotEmpty()) append("${type.balancedAxes.joinToString("·")} 축은 평균 선호가 중앙에 가까워 한쪽 글자로 확정하지 않았습니다. ?는 평균이 중앙에 가까운 축입니다.\n")
                    append("\n")
                } else {
                    append("네 축 각각에서 충분한 근거가 확보될 때만 대표 유형을 제시합니다. 현재는 유형을 확정하지 않고, 근거가 충분한 축만 개별적으로 설명합니다.\n\n")
                }
            }
            append(when (test) {
                OneStageTestId.NBTI -> "선호가 한 방향으로 모이는 것과 서로 다른 방향이 섞여 평균이 중앙에 가까워지는 것은 구별해야 합니다. 가령 혼자 생각을 정리하는 장면과 여럿이 생각을 나누는 장면은 에너지와 교류 방식의 서로 다른 맥락입니다. 네 글자는 각 축의 방향과 선명도를 이해하기 위한 조합입니다. 선호의 강도를 능력의 높고 낮음으로 읽지 않습니다.\n\n"
                OneStageTestId.ADHD -> "예를 들어 일을 시작하는 장면에서의 어려움과 시작한 뒤 집중을 이어 가는 부담은 같은 기능을 뜻하지 않습니다. 0~4 자기보고 지표는 각 실행 영역의 경험 정도를 나타냅니다. 같은 수치라도 서로 다른 기능을 가리키므로 각 영역 안에서 분포와 근거를 해석합니다.\n\n"
                OneStageTestId.PSYCHOPATHY -> "의견이 엇갈리는 장면에서 목표를 판단하는 경험과 정서 신호에 반응하는 경험은 구별해야 합니다. 보상 선택과 충동 조절도 별개의 행동 경험입니다. 어느 한 영역의 값으로 다른 영역을 추정하지 않습니다. 각 영역의 근거와 분포는 행동 선택의 특성을 이해하는 자료이지, 도덕성이나 범죄 위험을 판정하는 값은 아닙니다.\n\n"
            })
            if (domains.isEmpty()) {
                append("응답 근거가 없어 개인별 특성이나 영역 간 차이를 분석할 수 없습니다. 충분한 응답이 확보된 뒤 결과를 확인해 주세요.\n\n")
            }
            domains.forEachIndexed { index, d ->
                append("${(if (test == OneStageTestId.NBTI) axisName(d.domain) else d.domain)}에서는\n")
                append(oneStageDomainNarrative(test, d, professional = true))
                append("\n\n")
            }
            oneStageSpecializedSynthesis(test, domains, professional = true)?.let { (heading, body) ->
                append("$heading\n")
                append(body)
                append("\n\n")
            }
            when (test) {
                OneStageTestId.NBTI -> nbtiRetestSensitivity(questions, domains, professional = true)
                OneStageTestId.ADHD -> adhdStartAttentionContrast(questions, domains, professional = true)
                else -> null
            }?.let { append("$it\n\n") }
            val professionalInsights = professionalPatternInsights
            if (professionalInsights.isNotEmpty()) {
                append("영역 내 분포와 편차\n")
                append(professionalInsights.joinToString("\n\n"))
                append("\n\n")
            }
            contrast?.let {
                append("영역 간 비교\n")
                append(profileContrastSummary(test, it))
                append("\n\n")
            }
            append(when (test) {
                OneStageTestId.NBTI -> "최근 선택에서 편안함을 느꼈던 조건과 에너지가 소모됐던 조건을 비교해 보세요."
                OneStageTestId.ADHD -> "어려움이 생활에 계속 영향을 준다면 구체적인 경험을 정리해 전문가와 상의해 보세요."
                OneStageTestId.PSYCHOPATHY -> "반복되는 관계 장면에서 자신의 선택과 상대에게 미친 결과를 함께 돌아보세요."
            })
        }
        return OneStageResult(
            domains,
            AssessmentNarrativeStylePolisher.polish(general),
            AssessmentNarrativeStylePolisher.polish(professional)
        )
    }
}

@Composable
internal fun OneStageAssessmentScreen(test: OneStageTestId, connection: SupabaseConnection,
    archive: AssessmentArchiveSession, samplePreviewOnly: Boolean = false,
    freshStartToken: Int = 0, onBack: () -> Unit) {
    val questions = remember(test) { OneStageQuestionBank.questions(test) }
    // A new token is supplied only when entering from the report-discovery menu.
    // This discards a previously saved result screen without losing state on rotation.
    var started by rememberSaveable(test, freshStartToken) { mutableStateOf(false) }
    var finished by rememberSaveable(test, freshStartToken) { mutableStateOf(false) }
    var index by rememberSaveable(test, freshStartToken) { mutableIntStateOf(0) }
    var answers by rememberSaveable(test, freshStartToken) { mutableStateOf(List(questions.size) { -1 }) }
    var sample by rememberSaveable(test, freshStartToken) { mutableStateOf(false) }
    var showProgress by rememberSaveable(test, freshStartToken) { mutableStateOf(false) }
    var attemptAuthorized by rememberSaveable(test, freshStartToken) { mutableStateOf(false) }
    LaunchedEffect(test, samplePreviewOnly) {
        if (samplePreviewOnly) {
            answers = questions.mapIndexed { i, q -> i % q.choices.size.coerceAtLeast(1) }
            attemptAuthorized = false
            sample = true
            started = true
            finished = true
            showProgress = false
        }
    }
    val route = when(test) {
        OneStageTestId.NBTI -> Theme2Routes.NBTI_TEST
        OneStageTestId.ADHD -> Theme2Routes.ADHD_TEST
        OneStageTestId.PSYCHOPATHY -> Theme2Routes.PSYCHOPATHY_TEST
    }
    val completedBefore = assessmentHasCompletedBefore(archive.records, route)
    val questionScroll = rememberScrollState()
    LaunchedEffect(test, index, started) { questionScroll.scrollTo(0) }
    val current=questions.getOrNull(index)
    val result=remember(test,answers,finished){if(finished)OneStageScoring.analyze(test,questions,answers) else null}
    val n=NeonAssessmentDesign
    val art=when(test){OneStageTestId.NBTI->"nbti";OneStageTestId.ADHD->"adhd";OneStageTestId.PSYCHOPATHY->"psych"}
    val accent=n.accent(art)
    Theme2InterceptBack(started && !finished) { if(showProgress)showProgress=false else if(index>0)index-- else started=false }
    Column(Modifier.fillMaxSize().padding(horizontal=18.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
        when {
            !started -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(9.dp)){
                AssessmentIntroShowcase(route)
                AssessmentIntroDetails(
                    "${questions.size}개 측정 항목 · ${questions.map{it.domain}.distinct().size}개 영역",
                    "정답은 없습니다. 나에게 가까운 선택을 골라 주세요.",
                    "자기이해를 위한 자체 설계 측정 도구이며 임상 진단이나 공식 표준검사를 대신하지 않습니다.",accent)

                if (archive.loading) Text("이전 검사 기록 확인 중…", color = n.muted, fontSize = 12.sp)
                AssessmentStartOrRetakeAction(connection,
                    needsRetakeGate = assessmentRetakeNeedsGate(completedBefore, attemptAuthorized),
                    preview = false, firstLabel = "검사 시작하기", enabled = !archive.loading, introStyle = true,
                    onStart = { attemptAuthorized = true; started = true; sample = false })
                if(BuildConfig.DEBUG){
                    TextButton(onClick={
                        answers=questions.mapIndexed{i,q->i % q.choices.size.coerceAtLeast(1)}
                        attemptAuthorized=false;sample=true;started=true;finished=true
                    },modifier=Modifier.fillMaxWidth()) {
                        Text("예시 응답으로 결과 미리보기",color=accent)
                    }
                }
            }
            finished && result!=null -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
                val id = rememberSaveable(test) { java.util.UUID.randomUUID().toString() }
                val createdAt = rememberSaveable(test) { System.currentTimeMillis() }
                val record = remember(id, result, sample) {
                    ArchivedAssessmentReport(
                        id = id, route = route, title = test.title, art = art, createdAt = createdAt,
                        answered = answers.count { it >= 0 }, total = questions.size,
                        preview = false, sample = sample,
                        generalHeading = if(sample) "예시 결과" else "결과 요약",
                        generalText = result.generalText, professionalHeading = "더 깊이 살펴보기",
                        professionalText = result.professionalText,
                        sections = result.domains.map { d ->
                            val signal = String.format(java.util.Locale.US, "%.2f", d.meanSignal)
                            ArchivedReportSection(
                                title = d.domain, answered = d.selectedTexts.size,
                                total = questions.count { it.domain == d.domain },
                                generalLines = emptyList(),
                                professionalLines = emptyList(),
                                commonLines = when(test) {
                                    OneStageTestId.NBTI -> listOf("자기보고 선택 방향 · $signal")
                                    OneStageTestId.ADHD -> listOf("자기보고 응답 평균 · $signal / 4")
                                    else -> emptyList()
                                },
                                signal = d.meanSignal.takeIf { test == OneStageTestId.ADHD || test == OneStageTestId.PSYCHOPATHY },
                                evidenceIds = d.evidence.map { it.questionId }.distinct()
                            )
                        },
                        answerEvidence = result.domains.flatMap { it.evidence }.map { evidence ->
                            val rawSignal = evidence.choiceTags.rawSignal
                            ArchivedAnswerEvidence(
                                questionId = evidence.questionId,
                                domain = evidence.questionTags.facetLabel,
                                prompt = evidence.prompt,
                                selectedTexts = listOf(evidence.selectedText),
                                selectedScores = listOfNotNull(rawSignal?.toDouble()),
                                interpretedScore = rawSignal?.toDouble(),
                                metric = evidence.choiceTags.metric.name,
                                meaning = if (test == OneStageTestId.NBTI) "PREFERENCE" else "SELF_REPORT",
                                timeframe = evidence.questionTags.timeframe,
                                facetId = evidence.questionTags.facetId,
                                facetLabel = evidence.questionTags.facetLabel,
                                contextTags = evidence.questionTags.contextTags.sorted(),
                                semanticTags = (evidence.questionTags.semanticTags +
                                    evidence.choiceTags.semanticTags).distinct().sorted(),
                                polarity = evidence.questionTags.polarity.name,
                                evidenceWeight = evidence.questionTags.evidenceWeight,
                                safetyConcern = false
                            )
                        },
                        disclaimer = OneStageScoring.disclaimerFor(test)
                    )
                }
                LaunchedEffect(record.id) { if (!samplePreviewOnly) archive.add(record) }
                NeonReportOverview(record.title, art, record.answered, record.total, sample, signatureSeed = assessmentReportSignatureSeed(record))
                val professional = AssessmentReportTabs(connection, record.id, preview = sample, accent = accent, testAccess = samplePreviewOnly)
                AssessmentReportContent(record, professional)
                Text(if (sample) "예시 결과는 실제 검사 기록에 포함되지 않습니다." else
                    if (archive.warning) "보관함 저장 상태를 확인해 주세요." else "내 리포트 보관함에서 다시 열람할 수 있습니다.",
                    color = n.muted, fontSize = 12.sp)
                if (samplePreviewOnly) {
                    NeonAction("테스트 메뉴로", onBack, Modifier.fillMaxWidth())
                } else {
                    AssessmentStartOrRetakeAction(connection, needsRetakeGate = true, preview = sample,
                        firstLabel = "검사 시작하기", retakeLabel = if(sample) "예시 다시 보기" else "검사 다시 하기",
                        onStart = {
                            archive.add(record)
                            val returnToIntro = sample
                            attemptAuthorized = true; sample = false; finished = false
                            started = !returnToIntro; index = 0; showProgress = false
                            answers = List(questions.size) { -1 }
                        })
                    NeonAction("검사 목록으로",onBack,Modifier.fillMaxWidth())
                }
            }
            showProgress -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                NeonProgressPage(test.title, art, answers.count { it >= 0 }, questions.size, onResume = { showProgress = false })
            }
            current!=null -> {
                NeonQuestionProgress(current.domain,index,answers.count{it>=0},questions.size,accent){showProgress=true}
                Column(Modifier.weight(1f).verticalScroll(questionScroll),verticalArrangement=Arrangement.spacedBy(12.dp)){
                    NeonQuestionPrompt(current.prompt, accent)
                    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        current.choices.forEachIndexed{ choiceIndex,choice ->
                            NeonQuestionChoice(choice.label,choice.text,answers[index]==choiceIndex,accent){
                                answers=answers.toMutableList().also{it[index]=choiceIndex}
                            }
                        }
                    }
                }
                NeonQuestionNav(index>0,answers[index]>=0,if(index==questions.lastIndex)"결과 확인하기" else "다음 질문  ›",
                    {if(index>0)index--},{if(index==questions.lastIndex){attemptAuthorized=false;finished=true} else index++})
            }
        }
    }
}
