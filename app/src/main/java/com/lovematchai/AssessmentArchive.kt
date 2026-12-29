// App page: 내 리포트 보관함(11), 21개 검사 결과
package com.lovematchai

import android.content.Context
import android.content.ClipboardManager
import android.content.ClipData
import android.widget.Toast
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal data class ArchivedReportSection(
    val title: String, val answered: Int, val total: Int,
    val generalLines: List<String> = emptyList(),
    val professionalLines: List<String> = emptyList(),
    val commonLines: List<String> = emptyList(),
    val signal: Double? = null,
    val ordinalSignal: Int? = null,
    val evidenceIds: List<String> = emptyList()
)

internal data class ArchivedAnswerEvidence(
    val questionId: String,
    val domain: String,
    val prompt: String,
    val selectedTexts: List<String>,
    val selectedScores: List<Double>,
    val interpretedScore: Double?,
    val metric: String?,
    val meaning: String?,
    val timeframe: String,
    val facetId: String,
    val facetLabel: String,
    val contextTags: List<String>,
    val semanticTags: List<String>,
    val polarity: String,
    val evidenceWeight: Double,
    val safetyConcern: Boolean
)

internal data class ArchivedAssessmentReport(
    val id: String, val route: Int, val title: String, val art: String, val createdAt: Long,
    val answered: Int, val total: Int, val preview: Boolean, val sample: Boolean,
    val generalHeading: String, val generalText: String,
    val professionalHeading: String, val professionalText: String,
    val sections: List<ArchivedReportSection>, val disclaimer: String,
    // Retained for compatibility with existing encrypted records; never authorizes report viewing.
    val unlocked: Boolean = false,
    // Optional in version 1 so historical encrypted snapshots remain readable.
    val answerEvidence: List<ArchivedAnswerEvidence> = emptyList(),
    // Optional context selection; older encrypted snapshots decode as null.
    val selectedContext: String? = null
)

/** Stable visual seed derived only from measured report structure, not record ID or time. */
internal fun assessmentReportSignatureSeed(record: ArchivedAssessmentReport): Int =
    buildString {
        append(record.route).append('|').append(record.answered).append('/').append(record.total)
        record.sections.forEach { section ->
            append('|').append(section.title).append(':').append(section.answered).append('/').append(section.total)
            append(':').append(section.signal?.let { String.format(java.util.Locale.US, "%.3f", it) } ?: "—")
            append(':').append(section.ordinalSignal ?: "—")
            append(':').append(section.commonLines.joinToString("|"))
        }
    }.hashCode()

internal enum class ArchiveReportKind(val label: String) { GENERAL("일반 리포트"), PROFESSIONAL("전문 리포트") }
internal data class AssessmentArchiveCard(val report: ArchivedAssessmentReport, val kind: ArchiveReportKind) {
    val key: String get() = "${report.id}:${kind.name}"
}
internal fun assessmentArchiveCards(records: List<ArchivedAssessmentReport>): List<AssessmentArchiveCard> =
    records.sortedByDescending { it.createdAt }.flatMap { record ->
        ArchiveReportKind.values().map { AssessmentArchiveCard(record, it) }
    }
internal fun assessmentArchiveCanPersist(report: ArchivedAssessmentReport): Boolean =
    !report.preview && !report.sample && report.route in Theme2Routes.assessmentRoutes &&
        report.total > 0 && (if (report.route in Theme2Routes.draftRoutes)
            report.answered in 1..report.total else report.answered == report.total)

private fun jsonStrings(values: List<String>) = JSONArray().apply { values.forEach { put(it) } }
private fun JSONArray.strings(): List<String> = (0 until length()).map { getString(it) }
internal fun ArchivedAssessmentReport.toJson(): JSONObject = JSONObject()
    .put("version", 1).put("id", id).put("route", route).put("title", title).put("art", art)
    .put("createdAt", createdAt).put("answered", answered).put("total", total)
    .put("preview", preview).put("sample", sample)
    .put("generalHeading", generalHeading).put("generalText", generalText)
    .put("professionalHeading", professionalHeading).put("professionalText", professionalText)
    .put("disclaimer", disclaimer).put("unlocked", unlocked)
    .put("selectedContext", selectedContext ?: JSONObject.NULL)
    .put("sections", JSONArray().apply {
        sections.forEach { s -> put(JSONObject().put("title", s.title).put("answered", s.answered)
            .put("total", s.total).put("generalLines", jsonStrings(s.generalLines))
            .put("professionalLines", jsonStrings(s.professionalLines)).put("commonLines", jsonStrings(s.commonLines))
            .put("signal", s.signal ?: JSONObject.NULL)
            .put("ordinalSignal", s.ordinalSignal ?: JSONObject.NULL)
            .put("evidenceIds", jsonStrings(s.evidenceIds))) }
    })
    .put("answerEvidence", JSONArray().apply {
        answerEvidence.forEach { e ->
            put(JSONObject().put("questionId", e.questionId).put("domain", e.domain)
                .put("prompt", e.prompt).put("selectedTexts", jsonStrings(e.selectedTexts))
                .put("selectedScores", JSONArray().apply { e.selectedScores.forEach { put(it) } })
                .put("interpretedScore", e.interpretedScore ?: JSONObject.NULL)
                .put("metric", e.metric ?: JSONObject.NULL).put("meaning", e.meaning ?: JSONObject.NULL)
                .put("timeframe", e.timeframe).put("facetId", e.facetId).put("facetLabel", e.facetLabel)
                .put("contextTags", jsonStrings(e.contextTags)).put("semanticTags", jsonStrings(e.semanticTags))
                .put("polarity", e.polarity).put("evidenceWeight", e.evidenceWeight)
                .put("safetyConcern", e.safetyConcern))
        }
    })
internal fun JSONObject.toArchivedReport(): ArchivedAssessmentReport {
    require(getInt("version") == 1)
    val rows = getJSONArray("sections")
    val evidenceRows = if (has("answerEvidence")) getJSONArray("answerEvidence") else JSONArray()
    return ArchivedAssessmentReport(
        getString("id"), getInt("route"), getString("title"), getString("art"), getLong("createdAt"),
        getInt("answered"), getInt("total"), getBoolean("preview"), getBoolean("sample"),
        getString("generalHeading"), getString("generalText"), getString("professionalHeading"), getString("professionalText"),
        (0 until rows.length()).map { i ->
            val s = rows.getJSONObject(i)
            ArchivedReportSection(s.getString("title"), s.getInt("answered"), s.getInt("total"),
                s.getJSONArray("generalLines").strings(), s.getJSONArray("professionalLines").strings(),
                s.getJSONArray("commonLines").strings(), if (s.isNull("signal")) null else s.getDouble("signal"),
                if (!s.has("ordinalSignal") || s.isNull("ordinalSignal")) null else s.getInt("ordinalSignal"),
                if (s.has("evidenceIds")) s.getJSONArray("evidenceIds").strings() else emptyList())
        }, getString("disclaimer"), getBoolean("unlocked"),
        (0 until evidenceRows.length()).map { i ->
            val e = evidenceRows.getJSONObject(i)
            ArchivedAnswerEvidence(
                questionId = e.getString("questionId"),
                domain = e.getString("domain"),
                prompt = e.getString("prompt"),
                selectedTexts = e.getJSONArray("selectedTexts").strings(),
                selectedScores = if (e.has("selectedScores")) (0 until e.getJSONArray("selectedScores").length())
                    .map { e.getJSONArray("selectedScores").getDouble(it) } else emptyList(),
                interpretedScore = if (!e.has("interpretedScore") || e.isNull("interpretedScore")) null else e.getDouble("interpretedScore"),
                metric = if (!e.has("metric") || e.isNull("metric")) null else e.getString("metric"),
                meaning = if (!e.has("meaning") || e.isNull("meaning")) null else e.getString("meaning"),
                timeframe = e.optString("timeframe", ""),
                facetId = e.optString("facetId", ""),
                facetLabel = e.optString("facetLabel", ""),
                contextTags = if (e.has("contextTags")) e.getJSONArray("contextTags").strings() else emptyList(),
                semanticTags = if (e.has("semanticTags")) e.getJSONArray("semanticTags").strings() else emptyList(),
                polarity = e.optString("polarity", "UNASSESSED"),
                evidenceWeight = e.optDouble("evidenceWeight", 1.0),
                safetyConcern = e.optBoolean("safetyConcern", false)
            )
        },
        if (!has("selectedContext") || isNull("selectedContext")) null else getString("selectedContext")
    )
}

/** Use the stable authenticated subject, never email or the raw token, and isolate backend projects. */
internal fun assessmentArchiveOwner(connection: SupabaseConnection): String? = runCatching {
    val jwt = connection.accessToken.split(".").getOrNull(1) ?: error("No account subject")
    val sub = JSONObject(String(Base64.decode(jwt, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP), Charsets.UTF_8))
        .getString("sub").also { require(it.isNotBlank()) }
    MessageDigest.getInstance("SHA-256").digest((connection.baseUrl.trimEnd('/') + "|" + sub).toByteArray())
        .joinToString("") { "%02x".format(it) }
}.getOrNull()

/** App-private, no-backup files; AES-GCM encryption key is kept in Android Keystore. */
internal object AssessmentArchiveStorage {
    private val idPattern = Regex("[0-9a-fA-F-]{36}")
    private val deletedOwners = mutableSetOf<String>()
    private fun folder(context: Context, owner: String) = File(context.noBackupFilesDir, "assessment_archive_v1/$owner")
    private fun alias(owner: String) = "nbti_assessment_archive_v1_$owner"
    private fun secret(owner: String, create: Boolean): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(alias(owner), null) as? SecretKey)?.let { return it }
        check(create) { "Archive key unavailable" }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(alias(owner), KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
            generateKey()
        }
    }

    private fun read(owner: String, file: File): ArchivedAssessmentReport {
        val id = file.name.removeSuffix(".report")
        require(idPattern.matches(id))
        val wrapper = JSONObject(String(AtomicFile(file).readFully(), Charsets.UTF_8))
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secret(owner, false), GCMParameterSpec(128, Base64.decode(wrapper.getString("iv"), Base64.NO_WRAP)))
        cipher.updateAAD("$owner:$id".toByteArray(Charsets.UTF_8))
        val record = JSONObject(String(cipher.doFinal(Base64.decode(wrapper.getString("data"), Base64.NO_WRAP)), Charsets.UTF_8)).toArchivedReport()
        require(record.id == id && assessmentArchiveCanPersist(record))
        return record
    }

    data class Loaded(val records: List<ArchivedAssessmentReport>, val failed: Boolean)

    @Synchronized fun load(context: Context, owner: String): Loaded {
        val files = folder(context, owner).listFiles { f -> f.isFile && f.name.endsWith(".report") }.orEmpty()
        var failed = false
        val records = files.mapNotNull { file ->
            runCatching { read(owner, file) }.onFailure { failed = true }.getOrNull()
        }
        return Loaded(records, failed)
    }

    @Synchronized fun save(context: Context, owner: String, report: ArchivedAssessmentReport) {
        require(assessmentArchiveCanPersist(report) && idPattern.matches(report.id))
        check(owner !in deletedOwners)
        val dir = folder(context, owner)
        check(dir.isDirectory || dir.mkdirs())
        val target = File(dir, "${report.id}.report")
        val atomic = AtomicFile(target)
        // Preserve the historical field for old records, without using it as viewing permission.
        val old = if (target.exists()) read(owner, target) else null
        val record = report.copy(unlocked = report.unlocked || old?.unlocked == true)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secret(owner, true))
        cipher.updateAAD("$owner:${record.id}".toByteArray(Charsets.UTF_8))
        val wrapper = JSONObject().put("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .put("data", Base64.encodeToString(cipher.doFinal(record.toJson().toString().toByteArray(Charsets.UTF_8)), Base64.NO_WRAP))
        val stream = atomic.startWrite()
        try {
            stream.write(wrapper.toString().toByteArray(Charsets.UTF_8))
            atomic.finishWrite(stream)
        } catch (error: Exception) {
            atomic.failWrite(stream)
            throw error
        }
    }

    @Synchronized fun deleteAccount(context: Context, owner: String) {
        deletedOwners.add(owner)
        val dir = folder(context, owner)
        check(!dir.exists() || dir.deleteRecursively())
        KeyStore.getInstance("AndroidKeyStore").apply {
            load(null)
            if (containsAlias(alias(owner))) deleteEntry(alias(owner))
        }
    }
}

/** One authenticated UI session. Draft/sample reports are memory-only and are never written to disk. */
internal class AssessmentArchiveSession(
    private val context: Context, private val owner: String?, private val scope: CoroutineScope
) {
    var records by mutableStateOf<List<ArchivedAssessmentReport>>(emptyList())
        private set
    var loading by mutableStateOf(true)
        private set
    var warning by mutableStateOf(false)
        private set

    suspend fun load() {
        try {
            if (owner == null) { warning = true; return }
            val stored = withContext(Dispatchers.IO) { AssessmentArchiveStorage.load(context, owner) }
            val current = records.associateBy { it.id }
            records = (stored.records.map { r -> current[r.id]?.let { it.copy(unlocked = it.unlocked || r.unlocked) } ?: r } +
                records.filter { r -> stored.records.none { it.id == r.id } })
                .sortedByDescending { it.createdAt }
            warning = warning || stored.failed
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) { warning = true } finally { loading = false }
    }

    private fun persist(record: ArchivedAssessmentReport) {
        if (!assessmentArchiveCanPersist(record)) return
        val key = owner ?: run { warning = true; return }
        scope.launch {
            val ok = withContext(NonCancellable + Dispatchers.IO) {
                runCatching { AssessmentArchiveStorage.save(context, key, record) }.isSuccess
            }
            if (!ok) warning = true
        }
    }

    fun add(record: ArchivedAssessmentReport) {
        if (records.any { it.id == record.id }) return
        records = (listOf(record) + records).sortedByDescending { it.createdAt }
        persist(record)
    }

}

internal fun isRawAssessmentEvidenceLine(line: String): Boolean {
    val label = line.substringBefore(" · ").trim()
    return line.startsWith("질문 태그:") ||
        line.startsWith("선택 응답:") ||
        line.startsWith("근거 태그:") ||
        line.startsWith("응답 태그:") ||
        line.startsWith("해석 구분:") ||
        line.startsWith("문항 근거:") ||
        line.startsWith("기준 기간 ") ||
        label.matches(Regex("[A-Z][A-Z0-9_-]{2,}"))
}

@Composable
private fun NeonReportSectionFrame(
    accent: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    val n = NeonAssessmentDesign
    val shape = RoundedCornerShape(19.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF142A47), Color(0xFF0B1B33))))
            .border(1.dp, accent.copy(alpha = .26f), shape)
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
        content = content
    )
}

/** Only an actual short heading gets heading typography. Preserve every character of body text. */
internal fun reportNarrativeParts(paragraph: String): Pair<String?, String> {
    val newline = paragraph.indexOf('\n')
    if (newline <= 0) return null to paragraph
    val first = paragraph.substring(0, newline)
    val body = paragraph.substring(newline + 1)
    val isHeading = first.length <= 42 && first.isNotBlank() && body.isNotBlank() &&
        first.none { it in ".!?。！？:" } && !first.endsWith("니다") && !first.endsWith("요")
    return if (isHeading) first to body else null to paragraph
}

@Composable
private fun NeonReportNarrativeCard(index: Int, paragraph: String, accent: Color) {
    val n = NeonAssessmentDesign
    val lead = index == 0
    val shape = RoundedCornerShape(22.dp)
    val (heading, body) = reportNarrativeParts(paragraph)
    Row(
        Modifier.fillMaxWidth().clip(shape)
            .background(
                if (lead) Brush.linearGradient(listOf(Color(0xFF1C3553), Color(0xFF102543), Color(0xFF181F41)))
                else Brush.verticalGradient(listOf(Color(0xFF122640), Color(0xFF0D1E37)))
            )
            .border(1.dp, if (lead) accent.copy(alpha = .58f) else n.outline.copy(alpha = .72f), shape)
            .padding(if (lead) 18.dp else 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(Modifier.padding(top = 3.dp).width(4.dp).height(if (lead) 42.dp else 24.dp)
            .background(Brush.verticalGradient(listOf(accent, if (lead) n.violet else accent.copy(alpha = .12f))),
                RoundedCornerShape(4.dp)))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (heading != null) {
                Text(heading, color = if (lead) accent else n.ink, fontSize = if (lead) 20.sp else 17.sp,
                    lineHeight = if (lead) 28.sp else 24.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text(body, color = n.ink, fontSize = 15.sp, lineHeight = 26.sp,
                fontWeight = FontWeight.Normal)
        }
    }
}

internal fun reportDisplayParagraphs(route: Int, title: String, narrative: String): List<String> {
    val paragraphs = narrative.split("\n\n").filter { it.isNotBlank() }
    if (route !in 118..135) return paragraphs
    val leadingHeader = paragraphs.firstOrNull() ?: return paragraphs
    return if (leadingHeader.startsWith("$title\n")) paragraphs.drop(1) else paragraphs
}

/**
 * Builds only the readable report copy. Vector graphs, meters, icons and decorative UI
 * are intentionally excluded; all visible narrative and section text stays in order.
 */
internal fun assessmentReportPlainText(record: ArchivedAssessmentReport, professional: Boolean): String {
    val heading = if (professional) record.professionalHeading else record.generalHeading
    val narrative = if (professional) record.professionalText else record.generalText
    val parts = mutableListOf<String>()
    parts += record.title
    if (heading.isNotBlank()) parts += heading
    val psychopathyItems = if (professional && record.route == 116) {
        PsychopathyCuriosityProfessionalReport.generate(record)
    } else null
    if (psychopathyItems != null) {
        parts += "사이코패스 성향 실제 전문 분석"
        psychopathyItems.forEach { item ->
            parts += item.questionId?.let { CuriosityReportCatalog.question(it)?.title }
                ?: "전문가 소견 (자동 생성 종합 해석)"
            parts += item.paragraphs
        }
    } else {
        parts += reportDisplayParagraphs(record.route, record.title, narrative)
    }

    parts += if (professional) "전문 영역별 해석" else "영역별 해석"
    record.sections.forEach { section ->
        parts += section.title
        parts += section.commonLines.filter(String::isNotBlank)
        val lines = if (professional) {
            section.professionalLines.filterNot(::isRawAssessmentEvidenceLine)
        } else section.generalLines
        parts += lines.filter(String::isNotBlank)
    }

    if (professional && record.route != 116) {
        val insights = ProfessionalReportInsightBuilder.build(record)
        if (insights.isNotEmpty()) parts += "궁금했던 3가지, 내 결과로 답하기"
        insights.forEach { insight ->
            parts += "질문 ${insight.questionNumber}. ${insight.question}"
            parts += "나의 검사 데이터로 읽는 심리적 특징"
            parts += insight.personalAnswer
            if (insight.evidenceNote.isNotBlank()) parts += insight.evidenceNote
            insight.measures.forEach { measure ->
                parts += "${measure.title}: ${measure.value}"
                parts += measure.detail
            }
            if (insight.comparison.isNotBlank()) {
                parts += "본인 내부 비교"
                parts += insight.comparison
            }
            parts += "연구·전문 자료에 기반한 해설"
            parts += insight.expertNote
        }
        val sources = ProfessionalReportExpertSources.forRoute(record.route)
        if (sources.isNotEmpty()) {
            parts += "전문 해설 참고 자료"
            sources.forEach { source ->
                parts += "${source.publisher} · ${source.title}"
                parts += source.scopeNote
            }
        }
    }

    if (record.disclaimer.isNotBlank()) {
        parts += "알아둘 점"
        parts += record.disclaimer
    }
    return parts.map(String::trim).filter(String::isNotBlank).joinToString("\n\n")
}

@Composable
internal fun AssessmentReportContent(
    record: ArchivedAssessmentReport,
    professional: Boolean,
    curiosityQuestions: List<String> = emptyList(),
    showTrialQuestionReferences: Boolean = false
) {
    val n = NeonAssessmentDesign
    val context = LocalContext.current
    val accent = n.accent(record.art)
    NeonPanel(accent = accent) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            NeonVectorMedallion(if(professional) "report_pro" else "book",Modifier.size(43.dp),accent)
            Text(if (professional) record.professionalHeading else record.generalHeading,
                color = n.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,modifier=Modifier.weight(1f))
        }
    }
    OutlinedButton(
        onClick = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText(
                if (professional) "전문 리포트 본문" else "일반 리포트 본문",
                assessmentReportPlainText(record, professional)
            ))
            Toast.makeText(context, "보고서 글자를 복사했습니다.", Toast.LENGTH_SHORT).show()
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("본문 글자 복사")
    }
    val narrative = if(professional) record.professionalText else record.generalText
    val psychopathyArea = if (professional && record.route == 116) CuriosityReportCatalog.area(116) else null
    if (psychopathyArea != null) {
        PsychopathyActualProfessionalReport(record, psychopathyArea, showTrialQuestionReferences)
    } else {
        reportDisplayParagraphs(record.route, record.title, narrative).forEachIndexed { index, paragraph ->
            NeonReportNarrativeCard(index, paragraph, accent)
        }
    }
    if (curiosityQuestions.isNotEmpty()) {
        NeonReportSectionFrame(accent) {
            Text("하나의 리포트에서 함께 살펴보는 질문", color = n.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            curiosityQuestions.forEachIndexed { index, question ->
                Text("${index + 1}. ${question}", color = n.muted, fontSize = 13.sp, lineHeight = 20.sp)
            }
        }
    }
    NeonReportDataVisual(record, professional)
    if (professional) NeonReportProfessionalQuestions(record, accent)
    Text(if (record.preview) (if (professional) "응답 근거 · 질문별 선택" else "영역별 응답 요약") else "영역별 응답",
        color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    record.sections.forEach { section ->
        NeonReportSectionFrame(accent) {
            NeonResponseMeter(section.title, section.answered, section.total, accent)
            section.commonLines.forEach { Text(it, color = n.muted, fontSize = 12.sp, lineHeight = 18.sp) }
            val ordinalSignal = reportOrdinalSectionSignal(record, section)
            if (reportShouldShowOrdinalMeterInSection(record, section)) {
                ordinalSignal?.let { NeonOrdinalCategoryMeter(it, accent) }
            } else if (reportShouldShowSectionSignalMeter(record, section, professional)) {
                reportSectionSignal(record, section)?.let {
                    NeonVectorMeter((it/4.0).toFloat(),accent,cells=16)
                }
            }
            val reportLines = if (professional) {
                section.professionalLines.filterNot(::isRawAssessmentEvidenceLine)
            } else section.generalLines
            reportLines.forEach { line ->
                if (record.preview && professional) HorizontalDivider(color = n.outline)
                Text(line, color = if (record.preview && professional) n.ink else n.muted, fontSize = 14.sp, lineHeight = 22.sp)
            }
        }
    }
    NeonPanel {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            NeonSymbol("notice",Modifier.size(24.dp),tint=n.muted)
            Text("알아둘 점",color=n.ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
        }
        if (record.disclaimer.isNotBlank()) {
            Text(record.disclaimer, color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
internal fun AssessmentArchiveScreen(
    session: AssessmentArchiveSession,
    connection: SupabaseConnection,
    isAdmin: Boolean,
    assessmentVisibility: AssessmentVisibility,
    onTests: () -> Unit,
    canRetake: (Int) -> Boolean,
    onRetake: (Int) -> Unit,
    onCompare: () -> Unit,
    legacyContent: @Composable () -> Unit
) {
    if (!Theme2Design.active) { legacyContent(); return }
    val n = NeonAssessmentDesign
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedKind by rememberSaveable { mutableStateOf(ArchiveReportKind.GENERAL.name) }
    var legacy by rememberSaveable { mutableStateOf(false) }
    var showDashboard by rememberSaveable { mutableStateOf(true) }
    var query by rememberSaveable { mutableStateOf("") }
    var filterIndex by rememberSaveable { mutableIntStateOf(0) }
    val filter=ArchiveKindFilter.values().getOrElse(filterIndex){ArchiveKindFilter.ALL}
    val gridState = rememberLazyGridState()
    val canPreviewSample = DraftAssessmentBank.canPreviewSample(isAdmin, BuildConfig.DEBUG)
    val visible = session.records.filter { (!it.preview && !it.sample) || canPreviewSample }
    val chosen = visible.firstOrNull { it.id == selectedId }
    fun backToGrid() { selectedId = null; legacy = false }
    Theme2InterceptBack(legacy || selectedId != null) { backToGrid() }
    if (legacy) { legacyContent(); return }
    if (selectedId != null && chosen == null && session.loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = n.cyan) }
        return
    }
    if (chosen != null) {
        val professionalCard = selectedKind == ArchiveReportKind.PROFESSIONAL.name
        key(chosen.id, selectedKind) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(archiveDate(chosen.createdAt),color=n.muted,fontSize=12.sp)
                NeonReportOverview(chosen.title, chosen.art, chosen.answered, chosen.total, chosen.sample, chosen.preview,
                    reportKind=if(professionalCard) "전문 리포트" else "일반 리포트",
                    signatureSeed = assessmentReportSignatureSeed(chosen))
                val access = if (professionalCard) AssessmentReportTabs(connection, chosen.id,
                    preview = chosen.preview || chosen.sample, accent = n.accent(chosen.art),
                    initialProfessional = true, showTabs = false) else true
                if (access) AssessmentReportContent(chosen, professionalCard)
                if (session.warning) Text("일부 기록을 기기에 저장하거나 불러오지 못했습니다.", color = n.muted, fontSize = 12.sp)
                if (canRetake(chosen.route)) {
                    OutlinedButton(onClick = { onRetake(chosen.route) }, modifier = Modifier.fillMaxWidth()) {
                        Text("검사 다시 하기")
                    }
                }
                NeonAction("리포트 보관함으로", { backToGrid() }, Modifier.fillMaxWidth())
            }
        }
        return
    }
    LaunchedEffect(selectedId) { if (selectedId != null && chosen == null) selectedId = null }
    val cards = remember(visible,query,filter){filteredArchiveCards(visible,query,filter)}
    val compareGroups=remember(visible){assessmentComparisonGroups(visible,BuildConfig.DEBUG)}
    val progress = remember(assessmentVisibility, session.records) {
        assessmentArchiveProgress(assessmentVisibility, session.records, includeTestCompletions = BuildConfig.DEBUG)
    }
    val largeText = LocalDensity.current.fontScale > 1.2f
    LazyVerticalGrid(columns = if(largeText) GridCells.Fixed(1) else GridCells.Adaptive(minSize = 154.dp), state = gridState,
        modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(11.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                    Text("나의 검사 진척도",color=n.ink,fontSize=17.sp,fontWeight=FontWeight.ExtraBold,modifier=Modifier.weight(1f))
                    TextButton(onClick={showDashboard=!showDashboard}) {
                        Text(if(showDashboard) "접기 ⌃" else "펼치기 ⌄",color=n.cyan,fontSize=12.sp)
                    }
                }
                if(showDashboard) AssessmentArchiveDashboard(progress, loading = session.loading)
                else NeonPanel(accent=n.cyan) {
                    Text(if(session.loading) "검사 기록 확인 중" else if(progress.total==0) "공개 검사 없음"
                        else "${progress.completed} / ${progress.total}개 완료",color=n.ink,fontSize=15.sp,fontWeight=FontWeight.Bold)
                    if(!session.loading && progress.total>0) NeonVectorMeter(progress.fraction,n.cyan,cells=progress.total)
                    if(!session.loading && progress.testCompleted>0) Text("테스트 완료 ${progress.testCompleted}개 포함",color=n.muted,fontSize=11.sp)
                }
                if(!session.loading && compareGroups.isNotEmpty()) NeonMenuRow("검사 기록 비교",
                    "동일 검사의 두 번 이상 응답 비교","report_pro","열기 ›",onCompare)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("내 리포트", color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("검사 기록 ${visible.size}건", color = n.muted, fontSize = 12.sp)
                }
                NeonCatalogSearch(query,{query=it},"리포트 검사명 검색")
                NeonReportTabs(ArchiveKindFilter.values().map{it.label},filterIndex,{filterIndex=it})
                if(!session.loading) Text("리포트 ${cards.size}개",color=n.muted,fontSize=12.sp)
                if (session.warning) Text("일부 기록을 기기에 저장하거나 불러오지 못했습니다. 진척도는 불러온 기록을 기준으로 표시합니다.",
                    color = n.muted, fontSize = 12.sp)
            }
        }
        items(cards, key = { it.key }) { card ->
            val r = card.report
            val professional = card.kind == ArchiveReportKind.PROFESSIONAL
            val accent = if(professional) n.violet else n.cyan
            val shape=n.cardShape
            Column(Modifier.fillMaxWidth().heightIn(min=146.dp).clip(shape)
                .background(Brush.verticalGradient(listOf(accent.copy(alpha=.16f),n.surface,n.background)))
                .border(1.dp,Brush.verticalGradient(listOf(accent.copy(alpha=.78f),n.outline)),shape)
                .clickable(role=Role.Button,onClick={ selectedKind=card.kind.name; selectedId=r.id })
                .padding(12.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                    NeonVectorMedallion(r.art,Modifier.size(35.dp))
                    Text(card.kind.label,color=accent,fontSize=12.sp,lineHeight=16.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
                    NeonSymbol(if(professional) "report_pro" else "book",Modifier.size(19.dp),tint=accent)
                }
                Text(r.title,color=n.ink,fontSize=15.sp,lineHeight=22.sp,fontWeight=FontWeight.Bold)
                Text(archiveDate(r.createdAt),color=n.muted,fontSize=11.sp)
                HorizontalDivider(color=accent.copy(alpha=.22f))
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                    if(professional && AppFeatureFlags.reportAdsEnabled) NeonSymbol("lock",Modifier.size(15.dp),tint=accent)
                    Text(if(professional) { if(AppFeatureFlags.reportAdsEnabled) "매번 광고 후 열기" else "열람 조건 확인" } else "무료 열람",
                        color=accent,fontSize=11.sp,lineHeight=15.sp,modifier=Modifier.weight(1f))
                    Text("›",color=accent,fontSize=14.sp)
                }
                if(r.preview || r.sample) Text("테스트 · 세션 내 기록",color=n.muted,fontSize=10.sp)
            }
        }
        if (!session.loading && cards.isEmpty()) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                NeonPanel {
                    Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(7.dp)) {
                        NeonVectorMedallion("book",Modifier.size(76.dp))
                        Text(if(visible.isEmpty()) "아직 보관된 검사 리포트가 없습니다." else "조건에 맞는 리포트가 없습니다.",
                            color=n.ink,fontSize=14.sp,textAlign=TextAlign.Center)
                    }
                    if(visible.isEmpty()) NeonAction("검사 둘러보기",onTests,Modifier.fillMaxWidth())
                    else NeonAction("필터 초기화",{query="";filterIndex=0},Modifier.fillMaxWidth())
                }
            }
        }
        if(query.isBlank() && filter==ArchiveKindFilter.ALL) item {
            Card(onClick = { legacy = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
                shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = n.surface),
                border = BorderStroke(1.dp, n.outline)) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    NeonSymbol("book", Modifier.size(30.dp))
                    Text("기존 검사 기록", color = n.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("이전 CORE DNA·관계별 기록", color = n.muted, fontSize = 11.sp)
                }
            }
        }
    }
}

private fun archiveDate(time: Long): String = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault()).format(Date(time))
