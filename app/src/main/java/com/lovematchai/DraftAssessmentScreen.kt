// App page: 검사 허브·추가 검사 문항 검토·자기이해 리포트
package com.lovematchai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal fun ordinalDraftDomainMedian(domain: DraftDomainResult): Int? {
    val sorted = domain.evidence.asSequence()
        .filter {
            it.meaning == domain.meaning &&
                it.metric == domain.metric &&
                it.interpretedScore != null &&
                !it.safetyConcern &&
                it.meaning != DraftSignalMeaning.CONTEXT_ONLY &&
                it.meaning != DraftSignalMeaning.SAFETY_CHECK
        }
        .distinctBy { it.questionId }
        .mapNotNull { it.interpretedScore }
        .filter { it in 0.0..4.0 && it % 1.0 == 0.0 }
        .sorted()
        .toList()
    if (sorted.size < 3) return null
    return sorted[(sorted.size - 1) / 2].toInt()
}

internal fun normalizeDraftAnswerList(answers: List<Int>, requiredSize: Int): List<Int> {
    require(requiredSize >= 0)
    return if (answers.size >= requiredSize) answers
    else answers + List(requiredSize - answers.size) { -1 }
}

private val ordinalDraftReportRoutes = setOf(118, 119, 120, 121, 123, 125, 126, 127, 128, 129, 130, Theme2Routes.BPD_TEST)

internal fun archivedDraftReportSection(route: Int, domain: DraftDomainResult): ArchivedReportSection {
    val ordinal = route in ordinalDraftReportRoutes
    val metricName = draftMetricDisplayLabel(domain)
    val meaningName = when (domain.meaning) {
        DraftSignalMeaning.SYMPTOM_EXPERIENCE -> "증상 경험·생활 영향"
        DraftSignalMeaning.PERSONAL_RESOURCE -> "심리적 자원·기술"
        DraftSignalMeaning.PATTERN_ENDORSEMENT ->
            if (domain.metric == EvidenceMetric.AGREEMENT) "경험 패턴 동의" else "변화 양상"
        DraftSignalMeaning.CONTEXT_ONLY -> "비점수화 맥락 정보"
        DraftSignalMeaning.SAFETY_CHECK -> "별도 안전 확인"
    }
    val generalLines = buildList {
        when (domain.meaning) {
            DraftSignalMeaning.CONTEXT_ONLY ->
                add("비점수화 맥락 정보 ${domain.answered}건은 점수·유형 판정에 합산하지 않습니다.")
            DraftSignalMeaning.SAFETY_CHECK ->
                add("안전 확인 정보는 점수화 영역과 분리해 다룹니다.")
            else -> {
                if (!ordinal) {
                    domain.meanScore?.let {
                        add("점수화 가능한 응답 ${domain.scoredCount}개 · 평균 ${String.format(java.util.Locale.US, "%.2f", it)}/4")
                    }
                } else {
                    add("응답 범주는 등간격 점수로 환산하지 않고 순서형으로 해석합니다.")
                }
            }
        }
        add("응답 문항 · ${domain.answered}/${domain.total}")
    }
    val professionalDescription = when {
        domain.meaning == DraftSignalMeaning.CONTEXT_ONLY ->
            "비점수화 맥락 정보 ${domain.answered}건을 별도로 기록했으며, 점수·유형 판정에 합산하지 않습니다."
        domain.meaning == DraftSignalMeaning.SAFETY_CHECK ->
            "별도 안전 확인 정보 ${domain.answered}건을 점수화 영역과 분리했습니다."
        route in setOf(120, 121, 130) ->
            "응답 ${domain.scoredCount}개를 동일한 5단계 복합 영향 범주로 정리했습니다."
        route == 123 ->
            "응답 ${domain.scoredCount}개를 동일한 5단계 자기존중 자원 동의 범주로 정리했습니다."
        route in setOf(118, 119, 125, 126, 127, 128, 129) ->
            "응답 ${domain.scoredCount}개를 동일한 5단계 순서형 경험 빈도 범주로 정리했습니다."
        route == Theme2Routes.BPD_TEST ->
            "응답 ${domain.scoredCount}개를 동일한 5단계 동의 범주로 정리했습니다."
        else -> "응답 ${domain.scoredCount}개를 ${metricName} 기준으로 종합했습니다."
    }
    return ArchivedReportSection(
        title = "${domain.domain} · ${metricName}",
        answered = domain.answered,
        total = domain.total,
        generalLines = generalLines,
        professionalLines = listOf(professionalDescription, "해석 범위 · ${meaningName}"),
        commonLines = listOf("${metricName} · ${meaningName}"),
        signal = domain.meanScore.takeUnless {
            ordinal || domain.meaning in setOf(DraftSignalMeaning.CONTEXT_ONLY, DraftSignalMeaning.SAFETY_CHECK)
        },
        ordinalSignal = if (ordinal && domain.meaning !in setOf(
                DraftSignalMeaning.CONTEXT_ONLY, DraftSignalMeaning.SAFETY_CHECK
            )
        ) ordinalDraftDomainMedian(domain) else null,
        evidenceIds = domain.evidence.map { it.questionId }.distinct()
    )
}

/** Public self-understanding assessments; synthetic sample reports remain admin/debug-only. */
@Composable
internal fun DraftAssessmentScreen(test:DraftTest?,isAdmin:Boolean,connection:SupabaseConnection,
    archive: AssessmentArchiveSession,samplePreviewOnly:Boolean=false,onBack:()->Unit) {
    val n=NeonAssessmentDesign
    val canTakeTest = test?.let { DraftAssessmentBank.isPubliclyAvailable(it.route) } == true
    val canPreviewSample = DraftAssessmentBank.canPreviewSample(isAdmin, BuildConfig.DEBUG)
    val title=test?.title ?: "검사 준비 중"
    val art=test?.let{assessmentArt(it.route)} ?: "nbti"
    val accent=n.accent(art)
    val skipLabel="해당 없음 / 판단하기 어려움 / 답하지 않음"
    var index by rememberSaveable(test?.route) { mutableIntStateOf(-1) }
    var context by rememberSaveable(test?.route) { mutableStateOf("") }
    var answers by rememberSaveable(test?.route) { mutableStateOf(List(test?.questions?.size ?: 0){-1}) }
    var finished by rememberSaveable(test?.route) { mutableStateOf(false) }
    var sample by rememberSaveable(test?.route) { mutableStateOf(false) }
    var showProgress by rememberSaveable(test?.route) { mutableStateOf(false) }
    var reportId by rememberSaveable(test?.route) { mutableStateOf(java.util.UUID.randomUUID().toString()) }
    var reportCreatedAt by rememberSaveable(test?.route) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(test?.route, samplePreviewOnly) {
        if (samplePreviewOnly && test != null) {
            answers = test.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT)
                    DraftAssessmentEngine.encodeSelection(test, question, setOf(0, 1))
                else 0
            }
            reportId = java.util.UUID.randomUUID().toString()
            reportCreatedAt = System.currentTimeMillis()
            sample = true
            finished = true
            index = -1
            showProgress = false
        }
    }
    LaunchedEffect(test?.route, test?.questions?.size, archive.loading) {
        val expectedCount = test?.questions?.size ?: 0
        if (test != null && !archive.loading && answers.size < expectedCount) {
            val wasFinished = finished
            val wasSample = sample
            val archivedSnapshotExists = archive.records.any { it.id == reportId }
            answers = normalizeDraftAnswerList(answers, expectedCount)
            if (wasFinished) {
                // Keep an archived report as an immutable snapshot. A completed old
                // session becomes a new attempt with a fresh record ID.
                if (archivedSnapshotExists || wasSample) answers = List(expectedCount) { -1 }
                finished = false
                index = -1
                showProgress = false
                sample = false
                reportId = java.util.UUID.randomUUID().toString()
                reportCreatedAt = System.currentTimeMillis()
            }
        }
    }
    val currentQuestion = test?.questions?.getOrNull(index)
    val currentRule = if (test != null && currentQuestion != null)
        DraftAssessmentEngine.ruleFor(test, currentQuestion) else null
    val options = currentRule?.options?.map { it.text }.orEmpty()
    val pageScroll = rememberScrollState()
    val questionScroll = rememberScrollState()
    LaunchedEffect(test?.route, index, finished) {
        pageScroll.scrollTo(0)
        questionScroll.scrollTo(0)
    }
    LaunchedEffect(showProgress) {
        if (showProgress) pageScroll.scrollTo(0)
    }
    fun reset(){
        index=-1;context="";answers=List(test?.questions?.size ?: 0){-1};finished=false;sample=false;showProgress=false
    }
    Theme2InterceptBack(index>=0 && !finished) { if(showProgress)showProgress=false else if(index>0)index-- else reset() }
    val questionPhase=test!=null && canTakeTest && index>=0 && !finished && !showProgress
    Column(Modifier.fillMaxSize().then(if(questionPhase)Modifier else Modifier.verticalScroll(pageScroll)).padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)){
        if(test==null || !canTakeTest || index<0 && !finished){
            if(test != null) AssessmentIntroShowcase(test.route) else NeonAssessmentIntro(title, "", art)
            AssessmentIntroDetails(
                if(test==null || !canTakeTest) "검사 준비 중" else "${test.questions.size}개 문항",
                if(test==null) "현재 질문은행에 문항이 없습니다." else test.instructions,
                if(test==null) "" else "자체 제작 자기이해 문항입니다. 표준화된 임상검사가 아니며 진단이나 위험도 판정에 사용할 수 없습니다.",
                accent)

            if(test!=null && canTakeTest){
                Text("각 문항에 안내된 기간과 상황을 떠올리며 답해 주세요. 답하기 어려운 문항은 건너뛸 수 있습니다.",color=n.muted,fontSize=12.sp,lineHeight=17.sp)
                if(test.contextOptions.isNotEmpty()){
                    Text("살펴볼 상황을 선택해 주세요. 실제 개인 경험을 제공할 필요는 없습니다.",color=n.muted,fontSize=13.sp)
                    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        (listOf("가상의 상황") + test.contextOptions).forEachIndexed { optionIndex, option ->
                            NeonQuestionChoice((optionIndex + 1).toString(), option, context == option, accent) { context = option }
                        }
                    }
                }
                val completedBefore = assessmentHasCompletedBefore(archive.records, test.route)
                AssessmentStartOrRetakeAction(connection,
                    needsRetakeGate = assessmentRetakeNeedsGate(completedBefore, false),
                    preview = false, firstLabel = "검사 시작하기", retakeLabel = "검사 다시 하기", introStyle = true,
                    enabled = !archive.loading && (test.contextOptions.isEmpty() || context.isNotEmpty()),
                    onStart = { index = 0; sample = false })
                if(canPreviewSample) OutlinedButton(onClick={
                    answers=test.questions.map { question ->
                        val rule = DraftAssessmentEngine.ruleFor(test, question)
                        if (rule.mode == DraftAnswerMode.MULTI_SELECT)
                            DraftAssessmentEngine.encodeSelection(test, question, setOf(0, 1))
                        else 0
                    }
                    reportId = java.util.UUID.randomUUID().toString()
                    reportCreatedAt = System.currentTimeMillis()
                    sample=true;finished=true
                },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.outlinedButtonColors(contentColor=n.cyan)){
                    Text("예시 응답으로 결과 미리보기")
                }
            }
            TextButton(onClick=onBack,modifier=Modifier.fillMaxWidth()){Text("검사 목록으로",color=n.cyan)}
        } else if(test!=null && finished){
            val id = reportId
            val createdAt = reportCreatedAt
            val result = remember(test, answers, context, sample) {
                DraftAssessmentEngine.analyze(test, answers, context)
            }
            val record = remember(id, result, sample) {
                ArchivedAssessmentReport(
                    id = id, route = test.route, title = title, art = art, createdAt = createdAt,
                    answered = result.answered, total = result.total,
                    preview = sample, sample = sample,
                    generalHeading = if (sample) "예시 결과" else "결과 요약",
                    generalText = "", // New reports are generated from verified answerEvidence.
                    professionalHeading = "심층 해석",
                    professionalText = "",
                    sections = result.domains.map { domain ->
                        archivedDraftReportSection(test.route, domain)
                    },
                    selectedContext = result.selectedContext,
                    answerEvidence = result.domains.flatMap { it.evidence }.map { evidence ->
                        ArchivedAnswerEvidence(
                            questionId = evidence.questionId,
                            domain = evidence.domain,
                            prompt = evidence.prompt,
                            selectedTexts = evidence.selectedTexts,
                            selectedScores = evidence.selectedScores.map { it.toDouble() },
                            interpretedScore = evidence.interpretedScore,
                            metric = evidence.metric.name,
                            meaning = evidence.meaning.name,
                            timeframe = evidence.questionTags.timeframe,
                            facetId = evidence.questionTags.facetId,
                            facetLabel = evidence.questionTags.facetLabel,
                            contextTags = evidence.contextTags.sorted(),
                            semanticTags = (evidence.questionTags.semanticTags +
                                evidence.choiceTags.flatMap { it.semanticTags }).distinct().sorted(),
                            polarity = evidence.questionTags.polarity.name,
                            evidenceWeight = evidence.questionTags.evidenceWeight,
                            safetyConcern = evidence.safetyConcern
                        )
                    },
                    disclaimer = result.disclaimer
                )
            }
            LaunchedEffect(record.id) { if (!samplePreviewOnly && (record.answered > 0 || sample)) archive.add(record) }
            NeonReportOverview(title, art, record.answered, record.total, sample, previewOnly = sample, signatureSeed = assessmentReportSignatureSeed(record))
            val detail = AssessmentReportTabs(connection, record.id, preview = sample, accent = accent, testAccess = samplePreviewOnly)
            AssessmentReportContent(record, detail)
            Text(
                if (sample) "예시 결과는 실제 검사 기록에 포함되지 않습니다."
                else if (record.answered == 0) "응답한 문항이 없어 보관함에 저장되지 않습니다."
                else if (archive.warning) "보관함 저장 상태를 확인해 주세요."
                else "응답 결과는 내 리포트 보관함에서 다시 확인할 수 있습니다.",
                color = n.muted, fontSize = 12.sp
            )
            if (samplePreviewOnly) {
                NeonAction("테스트 메뉴로", onBack, Modifier.fillMaxWidth())
            } else {
                AssessmentStartOrRetakeAction(connection, needsRetakeGate = !sample && record.answered > 0, preview = sample,
                    firstLabel = "검사 시작하기", retakeLabel = if(sample) "예시 다시 보기" else "검사 다시 하기",
                    onStart = {
                        if (record.answered > 0 || sample) archive.add(record)
                        val returnToIntro = sample
                        reportId = java.util.UUID.randomUUID().toString()
                        reportCreatedAt = System.currentTimeMillis()
                        sample = false; finished = false
                        index = if (returnToIntro) -1 else 0
                        context = if (returnToIntro) "" else context
                        showProgress = false
                        answers = List(test.questions.size) { -1 }
                    })
                NeonAction("검사 목록으로",onBack,Modifier.fillMaxWidth())
            }
        } else if(test!=null && showProgress){
            NeonProgressPage(title, art, answers.count { it >= 0 }, test.questions.size,
                onResume = { showProgress = false }, includesSkipped = true)
        } else if(test!=null && currentQuestion != null){
            val q = currentQuestion
            val rule = currentRule!!
            NeonQuestionProgress(q.domain,index,answers.count{it >= 0},test.questions.size,accent){showProgress=true}
            Column(Modifier.weight(1f).verticalScroll(questionScroll),verticalArrangement=Arrangement.spacedBy(12.dp)){
                NeonQuestionPrompt(q.prompt, accent)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    Text("해당하는 항목을 모두 선택해 주세요.", color=n.muted, fontSize=12.sp)
                    val selected = DraftAssessmentEngine.selectedIndexes(test, q, answers[index]).toSet()
                    options.forEachIndexed { choiceIndex, option ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = choiceIndex in selected,
                                onCheckedChange = { checked ->
                                    val next = selected.toMutableSet()
                                    if (checked) {
                                        if (choiceIndex in rule.exclusiveOptionIndexes) next.clear()
                                        else next.removeAll(rule.exclusiveOptionIndexes)
                                        next.add(choiceIndex)
                                    } else next.remove(choiceIndex)
                                    answers = answers.toMutableList().also {
                                        it[index] = DraftAssessmentEngine.encodeSelection(test, q, next)
                                    }
                                }
                            )
                            Text(option, color=n.ink, fontSize=14.sp, lineHeight=20.sp)
                        }
                    }
                    TextButton(onClick = {
                        answers = answers.toMutableList().also { it[index] = DraftAssessmentEngine.SKIPPED_ANSWER }
                    }) { Text(skipLabel, color=n.muted) }
                } else {
                    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        (options + skipLabel).forEachIndexed { choiceIndex, option ->
                            val skipped = choiceIndex == options.size
                            val selected = if (skipped) answers[index] == DraftAssessmentEngine.SKIPPED_ANSWER
                                else answers[index] == choiceIndex
                            NeonQuestionChoice(if (skipped) "–" else ('A'+choiceIndex).toString(), option, selected, accent) {
                                answers = answers.toMutableList().also {
                                    it[index] = if (skipped) DraftAssessmentEngine.SKIPPED_ANSWER else choiceIndex
                                }
                            }
                        }
                    }
                }
            }
            NeonQuestionNav(
                index > 0,
                DraftAssessmentEngine.isComplete(test, q, answers[index]),
                if(index==test.questions.lastIndex) "리포트 확인하기" else "다음 질문",
                { if(index>0) index-- },
                { if(index==test.questions.lastIndex){finished=true} else index++ }
            )
            TextButton(onClick={reset()}){Text("검사 중단",color=n.muted)}

        }
    }
}
