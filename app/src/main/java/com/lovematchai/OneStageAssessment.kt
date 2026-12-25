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
            1 -> "예고·타이머·다음 단계 안내가 있으면 전환이 수월하다."
            2 -> "전환의 예측 가능성과 흥미도에 따라 반응이 달라진다."
            3 -> "하던 일을 멈추거나 기다리는 동안 다시 집중하기까지 시간이 걸린다."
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
            1 -> "잠시 멈춰 손익이나 관계에 미칠 영향을 살핀다."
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
            choice.copy(text = "${choice.text} · $focus: $detail")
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


    private fun oneStageQualitativeEvidenceSummary(
        test: OneStageTestId, domain: OneStageDomainResult, professional: Boolean
    ): String? {
        val details = domain.evidence.mapNotNull { evidence ->
            evidence.selectedText.substringAfter(" · ", missingDelimiterValue = "")
                .substringAfter(": ", missingDelimiterValue = "")
                .takeIf { it.isNotBlank() }
        }
        if (details.size < 2) return null

        val rules = when (test) {
            OneStageTestId.NBTI -> when (domain.domain) {
                "EI" -> listOf(
                    "대화로 생각을 확장하고 활력을 얻음" to listOf("대화에서 즉시", "교류 자체"),
                    "소수와 대화한 뒤 혼자 정리" to listOf("소수와 먼저", "혼자 다듬는"),
                    "대화와 혼자 정리의 균형" to listOf("상대와 주제", "균형"),
                    "혼자 구성한 뒤 핵심을 공유" to listOf("혼자 생각을 구성", "대화 전 준비"),
                    "혼자 회복한 뒤 교류" to listOf("조용한 시간", "에너지를 회복")
                )
                "SN" -> listOf(
                    "사실·사례와 실제 적용 확인" to listOf("확인할 수 있는 사실", "실제 사례"),
                    "구체적 사례에서 의미로 확장" to listOf("구체적인 사례", "의미까지"),
                    "세부 정보와 전체 맥락을 함께 확인" to listOf("세부 정보", "전체 맥락"),
                    "정보 사이의 구조와 패턴 연결" to listOf("서로 연결", "반복되는 구조"),
                    "숨은 패턴과 새로운 가능성 탐색" to listOf("숨은 패턴", "새로운 가능성")
                )
                "TF" -> listOf(
                    "일관된 기준과 논리적 근거 우선" to listOf("일관되게 적용", "논리와 결과"),
                    "원칙과 사람에게 미칠 영향 조정" to listOf("원칙을 중심", "영향을 함께"),
                    "객관적 기준과 사람의 상황을 균형 있게 검토" to listOf("비슷한 비중"),
                    "관계와 당사자 영향을 먼저 고려" to listOf("관계와 당사자", "조정"),
                    "감정·가치·관계 맥락을 깊이 고려" to listOf("감정과 가치", "관계의 맥락")
                )
                else -> listOf(
                    "목표·순서·마감을 미리 정해 진행" to listOf("목표와 순서", "마감 시점"),
                    "큰 일정은 정하고 세부 과정은 조정" to listOf("큰 일정", "변경할 여지"),
                    "계획과 상황 조정을 함께 활용" to listOf("계획으로 고정", "새 정보"),
                    "선택지를 열어두고 진행 중 조정" to listOf("선택지를 열어", "순서와 방법을 바꾼다"),
                    "현장 상황과 흥미에 따라 즉흥적으로 결정" to listOf("현장 상황", "변화 자체")
                )
            }
            OneStageTestId.ADHD -> when (domain.domain) {
                "주의 유지" -> listOf(
                    "메모·표시·짧은 휴식 활용" to listOf("밑줄", "메모", "짧은 휴식"),
                    "흥미·과제 조건에 따른 집중 변화" to listOf("흥미", "과제 방식"),
                    "흐름이 끊긴 뒤 복귀하는 부담" to listOf("흐름이 끊", "다시 돌아오는"),
                    "외부 요약·재설명 활용" to listOf("외부 요약", "재설명"),
                    "집중 흐름의 안정적 유지" to listOf("흐름을 안정적으로 이어")
                )
                "정리·작업기억" -> listOf(
                    "목록·알림·정해 둔 위치 활용" to listOf("목록", "알림", "정해 둔 자리"),
                    "여러 단계의 순서와 기억 관리" to listOf("순서", "기억"),
                    "중단 뒤 이전 단계 재확인" to listOf("멈추면", "이전 단계", "다시 확인"),
                    "외부 체크리스트·타인 확인 활용" to listOf("체크리스트", "다른 사람의 확인")
                )
                "시작·마무리" -> listOf(
                    "첫 단계·짧은 목표로 시작" to listOf("첫 단계", "짧은 시간 목표"),
                    "흥미·마감 조건에 따른 시작 변화" to listOf("흥미", "마감"),
                    "중간 단계 누락과 재정리" to listOf("중간 단계", "다시 정리"),
                    "외부 확인·마감 압박 활용" to listOf("마감 압박", "외부 확인")
                )
                "활동 조절" -> listOf(
                    "짧은 움직임·휴식 활용" to listOf("짧은 움직임", "휴식"),
                    "상황이 길어질 때의 초조" to listOf("길어지", "지루"),
                    "자세·자리 이동 욕구" to listOf("자세", "자리"),
                    "움직임 제한 상황의 부담" to listOf("움직임을 제한", "활동 흐름")
                )
                "즉각 반응·충동 조절" -> listOf(
                    "반응 전 멈춤과 결과 확인" to listOf("멈추고", "결과"),
                    "기준을 정해 반응 조절" to listOf("기준", "반응을 조절"),
                    "감정·긴급성에 따른 반응 변화" to listOf("감정", "긴급성", "보상"),
                    "선행 행동 뒤 수습·수정" to listOf("수습", "수정"),
                    "즉각 반응으로 인한 후속 부담" to listOf("즉각적인 반응", "후속 부담")
                )
                else -> listOf(
                    "예고·타이머·다음 단계 안내" to listOf("예고", "타이머", "안내"),
                    "흥미·예측 가능성에 따른 전환" to listOf("예측 가능성", "흥미도"),
                    "전환 뒤 다시 집중" to listOf("전환 후", "다시 집중"),
                    "기다림·전환에서의 부담" to listOf("기다림", "갑작스러운 전환")
                )
            }
            OneStageTestId.PSYCHOPATHY -> when (domain.domain) {
                "자기중심성" -> listOf(
                    "상호 합의와 필요를 함께 고려" to listOf("함께 확인", "합의점"),
                    "기본 배려와 책임 범위 조정" to listOf("기본 배려", "책임", "여유"),
                    "관계·상황 맥락을 살핀 뒤 조정" to listOf("관계와 상황", "조정"),
                    "자기 목표·편의를 먼저 두는 선택" to listOf("목표", "편의", "우선")
                )
                "물질·보상 지향" -> listOf(
                    "공정성과 장기 결과를 함께 고려" to listOf("공정성", "장기"),
                    "예산·책임·주변 부담 확인" to listOf("예산", "책임", "주변 사람"),
                    "이익과 비용 비교" to listOf("이익", "비용", "비교"),
                    "즉각 보상·인정에 기울어짐" to listOf("눈앞의 보상", "인정"),
                    "빠른 이익을 우선" to listOf("빠른 이익", "우선")
                )
                "냉담성" -> listOf(
                    "감정 신호를 알아차리고 공감" to listOf("감정 신호", "공감"),
                    "감정 인정과 관계 경계" to listOf("인정", "경계"),
                    "상대가 원하는 반응 확인" to listOf("원하는 반응", "확인"),
                    "사실·해결책에 먼저 집중" to listOf("사실 확인", "해결책"),
                    "상대 감정을 뒤로 미룸" to listOf("뒤로 미루", "감정")
                )
                else -> listOf(
                    "결과·대안을 먼저 확인" to listOf("결과", "대안"),
                    "멈춰 손익·관계 영향 살피기" to listOf("멈춰", "손익"),
                    "시간 압박·감정에 따른 반응" to listOf("시간 압박", "감정"),
                    "먼저 행동한 뒤 수정" to listOf("먼저 행동", "수정"),
                    "즉시 행동으로 인한 손해·갈등" to listOf("즉시 행동", "손해", "갈등")
                )
            }
            else -> emptyList()
        }
        val signals = rules.mapIndexedNotNull { index, (label, keywords) ->
            val hits = details.count { detail -> keywords.any { keyword -> detail.contains(keyword) } }
            if (hits > 0) Triple(label, hits, index) else null
        }.sortedWith(compareByDescending<Triple<String, Int, Int>> { it.second }.thenBy { it.third })
            .take(2)
            .map { it.first }
        if (signals.isEmpty()) return null
        val summary = signals.joinToString("·")
        return if (professional) {
            "문항별 선택 내용을 종합하면 $summary 관련 대응이 이 영역의 선택 패턴을 설명하는 단서로 나타납니다."
        } else {
            "응답 맥락에는 $summary 관련 모습도 함께 드러났어요."
        }
    }


    private fun oneStageStoryScene(test: OneStageTestId, domain: String): String = when (test) {
        OneStageTestId.NBTI -> when (domain) {
            "EI" -> "사람들과 에너지를 주고받는 장면을 따라가 보면,"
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
            "냉담성" -> "상대의 표정과 말투에 담긴 감정 신호를 마주할 때는,"
            else -> "바로 행동하고 싶은 마음과 결과를 생각하는 마음이 맞설 때는,"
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
            val qualitative = oneStageQualitativeEvidenceSummary(test, domain, professional)
            val scene = oneStageStoryScene(test, domain.domain)
            val narrative = listOfNotNull(scene, observation, contrastText, qualitative).joinToString(" ")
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
        val qualitative = oneStageQualitativeEvidenceSummary(test, domain, professional)
        val scene = oneStageStoryScene(test, domain.domain)
        val narrative = listOfNotNull(scene, observation, contrastText, qualitative).joinToString(" ")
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
                OneStageTestId.NBTI -> "사람마다 편안한 길은 조금씩 달라요. 네 가지 선택의 갈림길에서 이번 답변이 어느 쪽으로 발걸음을 옮겼는지 따라가 볼게요.\n\n"
                OneStageTestId.ADHD -> "하루는 집중하고, 기억하고, 시작하고, 멈추는 작은 장면들로 이어져요. 어떤 순간에 흐름이 이어지고 어디서 잠깐 끊기는지 살펴봤어요.\n\n"
                OneStageTestId.PSYCHOPATHY -> "사람 사이의 선택에는 내 기준과 상대의 사정, 감정과 보상이 함께 등장하죠. 이번 답변에서 그 순간을 어떻게 지나가는지 살펴봤어요.\n\n"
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
                OneStageTestId.NBTI -> "네 가지 선호 축에서 반복된 선택과 장면에 따라 달라진 선택을 구분해, 각 방식이 편안하게 작동하는 조건을 살펴봅니다.\n\n"
                OneStageTestId.ADHD -> "집중과 실행 조절을 생활 장면별로 나누어, 흐름이 이어지는 조건과 부담이 커지는 조건을 구체적으로 살펴봅니다.\n\n"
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
