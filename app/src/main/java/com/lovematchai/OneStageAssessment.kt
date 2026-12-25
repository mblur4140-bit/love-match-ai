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
            OneStageChoice("A", "흥미나 긴급성에 따라 집중 차이가 커서 과제 조건을 조정한다.", 2),
            OneStageChoice("B", "주변 자극이나 다른 생각으로 흐름이 자주 끊겨 다시 돌아오는 시간이 든다.", 3),
            OneStageChoice("C", "시작·유지·복귀가 반복해서 어려워 외부 확인이나 마감 압박에 의존하는 경우가 많다.", 4),
            OneStageChoice("D", "별도 장치 없이도 주의를 유지하고 흐름을 이어 간다.", 0),
            OneStageChoice("E", "메모·알림·짧은 휴식 같은 간단한 장치를 쓰면 안정적으로 이어 간다.", 1),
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
            OneStageChoice("A", "기본적인 배려를 지키면서 내 책임과 여유가 가능한 범위에서 대응한다.", 1),
            OneStageChoice("B", "상대와 관계의 맥락을 더 살핀 뒤 상황에 맞춰 반응을 정한다.", 2),
            OneStageChoice("C", "내 목표나 편의를 먼저 정한 뒤 필요할 때 상대의 입장을 고려한다.", 3),
            OneStageChoice("D", "상대에게 미칠 영향보다 내 목적 달성이 우선되어 상대의 불편을 뒤로 미루는 경우가 많다.", 4),
            OneStageChoice("E", "내 목적과 상대의 입장을 함께 확인하고 서로 납득할 방법을 찾는다.", 0),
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
    )
    fun questions(test: OneStageTestId): List<OneStageQuestion> = all.filter {
        when (test) {
            OneStageTestId.NBTI -> it.id.startsWith("NBTI-")
            OneStageTestId.ADHD -> it.id.startsWith("ADHD-")
            OneStageTestId.PSYCHOPATHY -> it.id.startsWith("PSY-")
        }
    }
}

internal object OneStageScoring {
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
            else -> "두 방식을 상황에 맞게 함께 활용하는 방식"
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
            "두 방식을 비슷하게 활용하며, 상황에 따라 선택이 달라지는 모습이에요."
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
            "자기중심성" -> "의견이 다를 때 자신의 관점과 상대의 필요를 함께 고려하는 방식"
            "물질·보상 지향" -> "즉각적인 이익과 장기적인 결과를 비교하는 방식"
            "냉담성" -> "다른 사람의 감정 신호를 알아차리고 반응하는 방식"
            else -> "빠르게 행동하기 전에 결과를 살피고 선택을 조절하는 방식"
        }
        else -> domain
    }

    private fun responseSignalRange(domain: OneStageDomainResult): Double? {
        val signals = domain.evidence.mapNotNull { it.choiceTags.rawSignal }
        return if (signals.size < 3) null else
            (signals.maxOrNull() ?: 0).toDouble() - (signals.minOrNull() ?: 0).toDouble()
    }

    private fun profileContrast(
        test: OneStageTestId, domains: List<OneStageDomainResult>
    ): OneStageProfileContrast? {
        val eligible = domains.filter { it.evidence.size >= 3 }
        if (eligible.size < 2) return null
        val value: (OneStageDomainResult) -> Double = { domain ->
            if (test == OneStageTestId.NBTI) kotlin.math.abs(domain.meanSignal) else domain.meanSignal
        }
        val ordered = eligible.sortedBy(value)
        val weaker = ordered.first()
        val stronger = ordered.last()
        val difference = value(stronger) - value(weaker)
        val threshold = if (test == OneStageTestId.NBTI) 0.5 else 0.75
        if (difference < threshold) return null
        return OneStageProfileContrast(stronger.domain, weaker.domain, difference)
    }

    private fun profileContrastNarrative(
        test: OneStageTestId, domain: OneStageDomainResult, contrast: OneStageProfileContrast?
    ): String? {
        contrast ?: return null
        if (domain.domain != contrast.strongerDomain && domain.domain != contrast.weakerDomain) return null
        return if (test == OneStageTestId.NBTI) {
            val stronger = axisName(contrast.strongerDomain)
            val weaker = axisName(contrast.weakerDomain)
            if (domain.domain == contrast.strongerDomain) {
                "네 가지 축을 함께 비교하면 ${stronger}에서 ${weaker}보다 선호 방향이 더 뚜렷하게 나타났어요."
            } else {
                "${weaker}에서는 ${stronger}보다 한쪽 선호가 덜 뚜렷해 두 방식을 함께 활용하는 모습이에요."
            }
        } else if (domain.domain == contrast.strongerDomain) {
            "전체 영역을 함께 비교하면 ${contrast.strongerDomain}의 응답 신호가 ${contrast.weakerDomain}보다 높게 모였어요."
        } else {
            "${contrast.weakerDomain}의 응답 신호는 ${contrast.strongerDomain}보다 낮게 나타났어요. 이 차이는 두 영역의 경험을 구분해 살펴볼 단서가 됩니다."
        }
    }

    private fun oneStageDomainNarrative(
        test: OneStageTestId, domain: OneStageDomainResult, index: Int, professional: Boolean,
        contrast: OneStageProfileContrast?
    ): String {
        val variable = (responseSignalRange(domain) ?: 0.0) >= 2.0
        if (test == OneStageTestId.NBTI) {
            val balanced = kotlin.math.abs(domain.meanSignal) <= 0.25
            val direction = axisDirection(domain.domain, domain.meanSignal)
            val observation = if (balanced && variable) {
                when (index % 3) {
                    0 -> "${axisName(domain.domain)}에서는 두 방향을 비슷하게 선택하지만, 질문에 따라 선호 방향이 달라졌어요."
                    1 -> "한쪽으로 고정되기보다 ${axisName(domain.domain)}에서 상황별 선택 차이가 나타났어요."
                    else -> "응답을 나누어 보면 ${axisName(domain.domain)}은 장면에 따라 두 방식을 오가요."
                }
            } else if (balanced) {
                when (index % 3) {
                    0 -> "두 방식을 비슷하게 활용하며, 상황에 따라 선택이 달라지는 모습이에요."
                    1 -> "한쪽으로 고정되기보다 주제와 환경에 맞춰 두 방식을 오가는 편이에요."
                    else -> "이번 응답에서는 두 선택 방식이 비슷한 비중으로 확인됐어요."
                }
            } else if (variable) {
                when (index % 3) {
                    0 -> "${direction}을 더 편안하게 선택하지만, 질문에 따라 다른 방식도 선택했어요."
                    1 -> "주된 선호는 ${direction}이지만, 일부 장면에서는 다른 방식도 선택했어요."
                    else -> "여러 응답을 함께 보면 ${direction}이 두드러지면서도 상황별 조정이 나타났어요."
                }
            } else {
                when (index % 3) {
                    0 -> axisPreferenceNarrative(domain.domain, domain.meanSignal)
                    1 -> "${direction}이 더 자연스럽게 선택됐어요."
                    else -> "이번 응답에서 ${direction}이 상대적으로 분명하게 드러났어요."
                }
            }
            val context = when (domain.domain) {
                "EI" -> "대화 전후의 에너지 변화와 혼자 정리할 때의 효율을 비교해 보세요."
                "SN" -> "구체적인 사실과 앞으로의 가능성 중 어떤 정보가 판단에 더 큰 도움을 주는지 살펴보세요."
                "TF" -> "원칙을 적용한 결과와 사람에게 미친 영향을 함께 고려했을 때 판단이 어떻게 달라지는지 확인해 보세요."
                else -> "계획을 세웠을 때와 상황에 맞춰 조정했을 때 어느 쪽에서 부담이 줄어드는지 비교해 보세요."
            }
            val contrastText = profileContrastNarrative(test, domain, contrast)
            val narrative = listOfNotNull(observation, contrastText).joinToString(" ")
            return if (professional) "$narrative $context" else narrative
        }

        val meaning = domainMeaning(test, domain.domain)
        val frequency = responseLevelPhrase(domain.meanSignal)
        val observation = if (variable) {
            when (index % 4) {
                0 -> "${meaning}과 관련한 경험은 전체적으로 $frequency. 질문에 따라 응답 차이가 있어요."
                1 -> "같은 ${meaning}도 상황에 따라 달라졌어요. 질문에 따라 응답 차이가 있어요. 전체 응답에서는 $frequency."
                2 -> "문항을 나누어 보면 ${meaning}은 $frequency. 질문에 따라 응답 차이가 있어요."
                else -> "여러 장면을 종합하면 ${meaning}은 $frequency. 질문에 따라 응답 차이가 있어요."
            }
        } else when (index % 4) {
            0 -> "평소 ${meaning}과 관련한 경험은 $frequency."
            1 -> "일상 장면에서 ${meaning}을 다루는 방식은 $frequency."
            2 -> "여러 질문을 함께 보면 ${meaning}과 관련한 경험은 $frequency."
            else -> "이번 응답에서는 ${meaning}과 관련해 $frequency."
        }
        val context = when (test) {
            OneStageTestId.ADHD -> when (domain.domain) {
                "주의 유지" -> "주의가 흐트러지는 순간과 다시 집중하는 데 도움이 되는 조건을 구분해 보세요."
                "정리·작업기억" -> "여러 단계의 정보를 메모나 시각적 순서로 밖에 두었을 때 부담이 줄어드는지 확인해 보세요."
                "시작·마무리" -> "시작을 늦추는 요소와 마무리를 돕는 단서를 따로 살펴보면 실행 전략을 정하기 쉽습니다."
                "활동 조절" -> "움직임이 필요한 순간과 집중을 유지해야 하는 환경 사이의 균형을 살펴보세요."
                "즉각 반응·충동 조절" -> "반응하기 전 잠시 멈출 수 있는 여유와 상황 단서를 마련했을 때 차이를 확인해 보세요."
                else -> "활동을 전환할 때 예고와 순서 안내가 얼마나 도움이 되는지 살펴보세요."
            }
            else -> when (domain.domain) {
                "자기중심성" -> "의견이 부딪힐 때 자신의 기준과 상대의 필요를 함께 고려하면 대화의 결과가 어떻게 달라지는지 돌아보세요."
                "물질·보상 지향" -> "즉각적인 보상과 이후의 결과를 함께 비교하는 순간 어떤 기준이 작동하는지 살펴보세요."
                "냉담성" -> "상대의 감정 신호를 알아차린 뒤 실제 행동으로 옮기는 과정에 주목해 보세요."
                else -> "빠르게 반응한 뒤 생긴 결과를 되짚으면 다음 선택에서 조절할 지점을 찾을 수 있습니다."
            }
        }
        val contrastText = profileContrastNarrative(test, domain, contrast)
        val narrative = listOfNotNull(observation, contrastText).joinToString(" ")
        if (!professional) return "$narrative $context"
        val deeperContext = when (test) {
            OneStageTestId.ADHD -> "과제 구조, 주변 자극, 시작 시점 중 한 요소씩 조정해 변화가 생기는지 확인하면 실제로 효과적인 지원을 구분할 수 있습니다."
            else -> "한 번의 반응만으로 사람 전체를 규정하기보다 비슷한 선택이 반복되는 관계와 상황, 상대에게 미친 결과를 함께 비교하는 것이 중요합니다."
        }
        return if (index % 2 == 0) "$narrative $context $deeperContext"
            else "$context $narrative $deeperContext"
    }

    private fun domainsWithResponseVariation(domains: List<OneStageDomainResult>): List<String> =
        domains.mapNotNull { domain ->
            val hasComparableVariation = domain.evidence
                .filter { it.choiceTags.rawSignal != null }
                .groupBy { it.choiceTags.metric }
                .values.any { items ->
                    val signals = items.mapNotNull { it.choiceTags.rawSignal }
                    signals.size >= 3 && (signals.maxOrNull()!! - signals.minOrNull()!!) >= 2
                }
            if (hasComparableVariation) domain.domain else null
        }

    private fun standoutDomain(test: OneStageTestId, domains: List<OneStageDomainResult>): OneStageDomainResult? {
        val eligible = domains.filter { it.evidence.size >= 3 }
        if (eligible.size < 2) return null
        return if (test == OneStageTestId.NBTI) {
            val ordered = eligible.sortedByDescending { kotlin.math.abs(it.meanSignal) }
            val first = ordered.first()
            val second = ordered.getOrNull(1) ?: return null
            if (kotlin.math.abs(first.meanSignal) >= 0.75 &&
                kotlin.math.abs(first.meanSignal) - kotlin.math.abs(second.meanSignal) >= 0.35
            ) first else null
        } else {
            val ordered = eligible.sortedByDescending { it.meanSignal }
            val first = ordered.first()
            val second = ordered.getOrNull(1) ?: return null
            if (first.meanSignal >= 2.75 && first.meanSignal - second.meanSignal >= 0.75) first else null
        }
    }

    private fun standoutHeading(test: OneStageTestId): String = when (test) {
        OneStageTestId.NBTI -> "당신을 잘 보여주는 특징"
        OneStageTestId.ADHD -> "일상에서 눈여겨볼 부분"
        OneStageTestId.PSYCHOPATHY -> "관계와 선택에서 주목할 성향"
    }

    fun disclaimerFor(test: OneStageTestId): String = when (test) {
        OneStageTestId.NBTI -> "응답에서 나타난 선호를 정리한 결과이며, 실제 선택은 환경과 경험에 따라 달라질 수 있습니다."
        OneStageTestId.ADHD -> "이 결과만으로 ADHD를 진단할 수 없습니다. 어려움이 지속되면 전문가 평가를 받아보세요."
        OneStageTestId.PSYCHOPATHY -> "특정 행동 경험을 살펴본 결과로, 사람의 가치나 성격 전체를 판단하지 않습니다."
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

        val standout = standoutDomain(test, domains)
        val contrast = profileContrast(test, domains)
        val general = buildString {
            append(when (test) {
                OneStageTestId.NBTI -> "네 가지 선호 축을 통해 어떤 방식이 편안하게 느껴지는지 살펴봤어요.\n\n"
                OneStageTestId.ADHD -> "집중과 실행, 행동 조절에서 일상에 나타나는 모습을 정리했어요.\n\n"
                OneStageTestId.PSYCHOPATHY -> "관계와 정서, 선택 과정에서 나타나는 모습을 살펴봤어요.\n\n"
            })
            domains.forEachIndexed { index, d ->
                val heading = if (test == OneStageTestId.NBTI) axisName(d.domain) else d.domain
                append("${heading}에서는\n")
                append(oneStageDomainNarrative(test, d, index, professional = false, contrast = contrast))
                append("\n\n")
            }
            standout?.let { d ->
                append("${standoutHeading(test)}\n")
                append(when (test) {
                    OneStageTestId.NBTI -> "네 축 가운데 ${axisName(d.domain)}이 가장 분명한 선택 기준으로 나타났어요. 이 기준이 편안함을 주는 환경과 다른 방식을 요구하는 환경을 구분해 보면 자신에게 맞는 조건을 더 구체적으로 찾을 수 있습니다."
                    OneStageTestId.ADHD -> "이 영역은 다른 영역보다 응답이 두드러졌어요. 의지의 문제로만 보기보다 과제의 크기, 주변 자극, 시작 시점 중 어떤 조건에서 어려움이 커지는지 구분해 살펴보는 것이 도움이 됩니다."
                    OneStageTestId.PSYCHOPATHY -> "이 영역의 응답이 다른 영역보다 두드러졌어요. 특정 상황에서만 나타나는 반응인지 여러 관계에서 반복되는 선택인지 구분하면 실제 행동을 더 정확히 이해할 수 있습니다."
                })
            }
            append(when (test) {
                OneStageTestId.NBTI -> "\n\n이 결과를 일과 관계에서 편안함을 느끼는 조건을 찾는 데 활용해 보세요."
                OneStageTestId.ADHD -> "\n\n어려움이 생활에 계속 영향을 준다면, 구체적인 경험을 정리해 전문가와 상의하는 것도 도움이 됩니다."
                OneStageTestId.PSYCHOPATHY -> "\n\n자신의 선택이 관계에 미치는 영향을 돌아보고, 필요할 때 행동을 조정하는 연습으로 연결해 보세요."
            })
        }

        val professional = buildString {
            append(when (test) {
                OneStageTestId.NBTI -> "네 가지 선호 축을 각각 살펴보고, 어떤 환경에서 각 방식이 편안하게 작동하는지 정리했습니다.\n\n"
                OneStageTestId.ADHD -> "집중과 실행 조절에 관한 생활 경험을 영역별로 살펴보고, 일상에서 활용할 수 있는 지원 방법을 함께 정리했습니다.\n\n"
                OneStageTestId.PSYCHOPATHY -> "관계와 정서·행동 선택에 관한 네 가지 주제를 나누어 살펴봅니다. 각 영역은 특정 행동 경험을 설명하며 사람의 가치나 도덕성을 평가하지 않습니다.\n\n"
            })
            domains.forEachIndexed { index, d ->
                append("${(if (test == OneStageTestId.NBTI) axisName(d.domain) else d.domain)}에서는\n")
                append(oneStageDomainNarrative(test, d, index, professional = true, contrast = contrast))
                append("\n\n")
            }
            standout?.let { d ->
                append("${standoutHeading(test)}\n")
                append(when (test) {
                    OneStageTestId.NBTI -> "네 축 가운데 ${axisName(d.domain)}이 가장 뚜렷한 선택 기준입니다. 이 기준이 도움이 되는 환경과 다른 방식을 요구하는 환경을 나누어 살펴보면, 상황에 맞게 선택지를 넓힐 수 있습니다.\n\n"
                    OneStageTestId.ADHD -> "이 영역의 응답이 다른 영역보다 두드러집니다. 어려움이 커지는 조건을 과제 구조·주변 자극·시작 시점으로 나누어 확인하면 실제로 적용할 지원 방법을 찾기 쉽습니다.\n\n"
                    OneStageTestId.PSYCHOPATHY -> "이 영역의 응답이 다른 영역보다 두드러집니다. 반응이 나타나는 관계와 상황을 구체적으로 구분하고, 상대에게 미치는 결과까지 함께 살펴보는 것이 중요합니다.\n\n"
                })
            }
            val variableDomains = domainsWithResponseVariation(domains)
            if (variableDomains.isNotEmpty()) {
                append("상황에 따라 달라지는 부분\n")
                append("${variableDomains.joinToString("·")} 영역에서는 상황에 따라 응답이 달라졌습니다. 같은 주제라도 상대, 환경, 피로도와 맡은 역할에 따라 반응이 달라지는 지점을 보여줍니다.\n\n")
            }
            append(when (test) {
                OneStageTestId.NBTI -> "최근 선택에서 편안함을 느꼈던 조건과 에너지가 소모됐던 조건을 비교해 보세요."
                OneStageTestId.ADHD -> "어려움이 생활에 계속 영향을 준다면 구체적인 경험을 정리해 전문가와 상의해 보세요."
                OneStageTestId.PSYCHOPATHY -> "반복되는 관계 장면에서 자신의 선택과 상대에게 미친 결과를 함께 돌아보세요."
            })
        }
        return OneStageResult(domains, general, professional)
    }
}

@Composable
internal fun OneStageAssessmentScreen(test: OneStageTestId, connection: SupabaseConnection,
    archive: AssessmentArchiveSession, onBack: () -> Unit) {
    val questions = remember(test) { OneStageQuestionBank.questions(test) }
    var started by rememberSaveable(test) { mutableStateOf(false) }
    var finished by rememberSaveable(test) { mutableStateOf(false) }
    var index by rememberSaveable(test) { mutableIntStateOf(0) }
    var answers by rememberSaveable(test) { mutableStateOf(List(questions.size) { -1 }) }
    var sample by rememberSaveable(test) { mutableStateOf(false) }
    var showProgress by rememberSaveable(test) { mutableStateOf(false) }
    var attemptAuthorized by rememberSaveable(test) { mutableStateOf(false) }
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
                    "${questions.size}개 문항 · ${questions.map{it.domain}.distinct().size}개 영역",
                    "정답은 없습니다. 나에게 가까운 선택을 골라 주세요.",
                    "자기이해용 자체 문항이며 임상 진단이나 공식 표준검사를 대신하지 않습니다.",accent)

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
                                    OneStageTestId.ADHD -> listOf("자기보고 응답 신호 평균 · $signal / 4")
                                    else -> emptyList()
                                },
                                signal = d.meanSignal.takeIf { test == OneStageTestId.ADHD }
                            )
                        },
                        disclaimer = OneStageScoring.disclaimerFor(test)
                    )
                }
                LaunchedEffect(record.id) { archive.add(record) }
                NeonReportOverview(record.title, art, record.answered, record.total, sample)
                val professional = AssessmentReportTabs(connection, record.id, preview = sample, accent = accent)
                AssessmentReportContent(record, professional)
                Text(if (sample) "예시 결과는 실제 검사 기록에 포함되지 않습니다." else
                    if (archive.warning) "보관함 저장 상태를 확인해 주세요." else "내 리포트 보관함에서 다시 열람할 수 있습니다.",
                    color = n.muted, fontSize = 12.sp)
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
