package com.lovematchai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject


private enum class RomanceArtworkKind { STORY, FRIEND, COUPLE }

/** Romance story illustrations are original Compose vector drawings, independent of shared Theme2Art assets. */
@Composable
private fun RomanceStoryArtwork(kind: RomanceArtworkKind, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val unit = minOf(w, h)
        val center = Offset(w * .5f, h * .5f)
        val plum = Color(0xFF79589E)
        val deep = Color(0xFF59416F)
        val rose = Color(0xFFD98EAF)
        val blush = Color(0xFFF6E7F1)
        val gold = Color(0xFFD0AD70)
        drawCircle(Brush.radialGradient(listOf(Color.White, blush, Color(0xFFE8D9F0)), center, unit * .72f), unit * .48f, center)
        drawCircle(gold.copy(alpha = .78f), unit * .455f, center, style = Stroke(unit * .012f))
        when (kind) {
            RomanceArtworkKind.STORY -> {
                val left = Path().apply {
                    moveTo(w*.18f,h*.35f); cubicTo(w*.30f,h*.29f,w*.43f,h*.34f,w*.49f,h*.43f)
                    lineTo(w*.49f,h*.76f); cubicTo(w*.38f,h*.68f,w*.27f,h*.66f,w*.18f,h*.72f); close()
                }
                val right = Path().apply {
                    moveTo(w*.51f,h*.43f); cubicTo(w*.61f,h*.34f,w*.74f,h*.29f,w*.82f,h*.35f)
                    lineTo(w*.82f,h*.72f); cubicTo(w*.72f,h*.66f,w*.61f,h*.68f,w*.51f,h*.76f); close()
                }
                drawPath(left, Color(0xFFE9D8EF)); drawPath(right, Color(0xFFF4DCE8))
                drawPath(left, plum, style=Stroke(unit*.018f)); drawPath(right, plum, style=Stroke(unit*.018f))
                drawLine(gold, Offset(w*.5f,h*.42f), Offset(w*.5f,h*.77f), unit*.018f)
                for (i in 0..2) {
                    val y=h*(.46f+i*.075f)
                    drawLine(rose, Offset(w*.25f,y), Offset(w*.42f,y), unit*.012f)
                    drawLine(rose, Offset(w*.58f,y), Offset(w*.75f,y), unit*.012f)
                }
                drawCircle(gold, unit*.035f, Offset(w*.73f,h*.20f))
                drawCircle(rose.copy(alpha=.8f), unit*.018f, Offset(w*.25f,h*.19f))
            }
            RomanceArtworkKind.FRIEND -> {
                drawCircle(rose, unit*.105f, Offset(w*.34f,h*.34f))
                drawCircle(plum, unit*.105f, Offset(w*.66f,h*.34f))
                val a=Path().apply { moveTo(w*.13f,h*.77f); cubicTo(w*.13f,h*.53f,w*.24f,h*.48f,w*.36f,h*.49f); cubicTo(w*.48f,h*.50f,w*.49f,h*.62f,w*.49f,h*.77f); close() }
                val b=Path().apply { moveTo(w*.51f,h*.77f); cubicTo(w*.51f,h*.62f,w*.52f,h*.50f,w*.64f,h*.49f); cubicTo(w*.76f,h*.48f,w*.87f,h*.53f,w*.87f,h*.77f); close() }
                drawPath(a, Color(0xFFDDB4D0)); drawPath(b, Color(0xFFC8B5E0))
                drawPath(a, deep, style=Stroke(unit*.018f)); drawPath(b, deep, style=Stroke(unit*.018f))
                val link=Path().apply { moveTo(w*.39f,h*.58f); cubicTo(w*.45f,h*.52f,w*.55f,h*.52f,w*.61f,h*.58f) }
                drawPath(link, gold, style=Stroke(unit*.025f))
                drawCircle(Color.White, unit*.025f, Offset(w*.5f,h*.55f))
            }
            RomanceArtworkKind.COUPLE -> {
                drawCircle(rose, unit*.11f, Offset(w*.37f,h*.34f))
                drawCircle(plum, unit*.11f, Offset(w*.63f,h*.34f))
                val a=Path().apply { moveTo(w*.16f,h*.78f); cubicTo(w*.16f,h*.53f,w*.25f,h*.49f,w*.38f,h*.49f); cubicTo(w*.47f,h*.49f,w*.49f,h*.61f,w*.5f,h*.78f); close() }
                val b=Path().apply { moveTo(w*.5f,h*.78f); cubicTo(w*.51f,h*.61f,w*.53f,h*.49f,w*.62f,h*.49f); cubicTo(w*.75f,h*.49f,w*.84f,h*.53f,w*.84f,h*.78f); close() }
                drawPath(a, Color(0xFFE7B9D1)); drawPath(b, Color(0xFFCAB8E4))
                drawPath(a, deep, style=Stroke(unit*.018f)); drawPath(b, deep, style=Stroke(unit*.018f))
                val heart=Path().apply {
                    moveTo(w*.5f,h*.43f); cubicTo(w*.43f,h*.35f,w*.34f,h*.39f,w*.37f,h*.47f)
                    cubicTo(w*.39f,h*.53f,w*.47f,h*.58f,w*.5f,h*.61f)
                    cubicTo(w*.56f,h*.56f,w*.64f,h*.50f,w*.64f,h*.45f)
                    cubicTo(w*.64f,h*.37f,w*.55f,h*.35f,w*.5f,h*.43f); close()
                }
                drawPath(heart, rose); drawPath(heart, deep, style=Stroke(unit*.012f))
                drawCircle(gold, unit*.022f, Offset(w*.78f,h*.23f))
            }
        }
    }
}

private fun romanceTraitKey(label: String): String? {
    val name = label.lowercase().replace(" ", "")
    return when {
        listOf("정서표현", "감정표현", "표현성", "expression", "감정개방").any { it in name } -> "expression"
        listOf("공감", "소통", "경청", "communication", "empathy", "정서이해").any { it in name } -> "empathy"
        listOf("자율", "독립", "독립성", "independence", "개인공간").any { it in name } -> "independence"
        listOf("즐거움", "유머", "장난", "놀이", "여가", "playfulness", "play").any { it in name } -> "playfulness"
        listOf("미래", "계획", "계획성", "의사결정", "planning", "decision").any { it in name } -> "planning"
        listOf("갈등", "민감", "갈등민감", "conflict", "갈등대처").any { it in name } -> "conflictSensitivity"
        listOf("배려", "따뜻", "온정", "care", "warmth", "친밀").any { it in name } -> "warmth"
        else -> null
    }
}

private fun sharedRomanceSeed(shares: List<NetworkShare>): RomanceCharacterSeed {
    require(shares.isNotEmpty())
    val collected = linkedMapOf<String, MutableList<Pair<Int, RomanceEvidence>>>()
    shares.forEach { share ->
        val dimensions = share.summary.optJSONArray("dimensions") ?: return@forEach
        for (index in 0 until dimensions.length()) {
            val item = dimensions.optJSONObject(index) ?: continue
            val title = item.optString("dimension")
            val percent = item.optInt("percent", 50).coerceIn(0, 100)
            val facets = item.optJSONArray("facets")
            val evidence = if (facets == null) RomanceEvidence.SHARED_RESULT else {
                val direct = (0 until facets.length()).any { i ->
                    facets.optJSONObject(i)?.optBoolean("estimated", true) == false
                }
                if (direct) RomanceEvidence.SHARED_RESULT else RomanceEvidence.ESTIMATED_RESULT
            }
            romanceTraitKey(title)?.let { key -> collected.getOrPut(key) { mutableListOf() }.add(percent to evidence) }
            if (facets != null) {
                for (facetIndex in 0 until facets.length()) {
                    val facet = facets.optJSONObject(facetIndex) ?: continue
                    val facetName = facet.optString("facet", facet.optString("name", facet.optString("title")))
                    val key = romanceTraitKey(facetName) ?: romanceTraitKey(title) ?: continue
                    val value = facet.optInt("percent", facet.optInt("value", percent)).coerceIn(0, 100)
                    val facetEvidence = if (facet.has("estimated") && !facet.optBoolean("estimated")) {
                        RomanceEvidence.SHARED_RESULT
                    } else evidence
                    collected.getOrPut(key) { mutableListOf() }.add(value to facetEvidence)
                }
            }
        }
    }
    val traits = collected.mapValues { (_, values) ->
        val direct = values.filter { it.second == RomanceEvidence.SHARED_RESULT }
        val source = if (direct.isNotEmpty()) direct else values
        (source.map { it.first }.average().toInt().coerceIn(0, 100)) to
            if (direct.isNotEmpty()) RomanceEvidence.SHARED_RESULT else RomanceEvidence.ESTIMATED_RESULT
    }.toMutableMap()
    if ("empathy" in traits && "warmth" !in traits) traits["warmth"] = traits.getValue("empathy")
    val first = shares.first()
    return RomanceCharacterSeed(
        sourceMemberId = first.ownerId.ifBlank { first.connectionId },
        displayName = first.nickname.ifBlank { "친구 캐릭터" },
        sharedTraits = traits
    )
}


private fun romanceStorageKey(sourceMemberId: String) =
    stringPreferencesKey("romance_story_" + java.security.MessageDigest.getInstance("SHA-256")
        .digest(sourceMemberId.toByteArray(Charsets.UTF_8))
        .take(12).joinToString("") { "%02x".format(it) })

private suspend fun saveRomanceStory(context: android.content.Context, sourceMemberId: String, state: RomanceStoryState) {
    val memories = JSONArray()
    state.memories.takeLast(100).forEach { memory ->
        memories.put(JSONObject().put("id", memory.id).put("tag", memory.tag)
            .put("summary", memory.summary).put("createdAt", memory.createdAt))
    }
    val json = JSONObject()
        .put("version", RomanceStoryEngine.ENGINE_VERSION)
        .put("affection", state.affection).put("trust", state.trust).put("comfort", state.comfort)
        .put("mood", state.mood.name).put("stage", state.stage.name)
        .put("turnCount", state.turnCount)
        .put("lastAction", state.lastAction?.name ?: JSONObject.NULL)
        .put("memories", memories)
    context.profileDataStore.edit { it[romanceStorageKey(sourceMemberId)] = json.toString() }
}

private suspend fun loadRomanceStory(context: android.content.Context, sourceMemberId: String): RomanceStoryState {
    val raw = context.profileDataStore.data.first()[romanceStorageKey(sourceMemberId)] ?: return RomanceStoryState()
    return runCatching {
        val json = JSONObject(raw)
        val memoriesJson = json.optJSONArray("memories") ?: JSONArray()
        val memories = (0 until memoriesJson.length()).mapNotNull { index ->
            memoriesJson.optJSONObject(index)?.let { item ->
                RomanceMemory(item.optString("id"), item.optString("tag"),
                    item.optString("summary"), item.optLong("createdAt"))
            }
        }.takeLast(100)
        RomanceStoryState(
            affection = json.optInt("affection").coerceIn(0, 100),
            trust = json.optInt("trust").coerceIn(0, 100),
            comfort = json.optInt("comfort").coerceIn(0, 100),
            mood = runCatching { RomanceMood.valueOf(json.optString("mood")) }.getOrDefault(RomanceMood.CALM),
            stage = runCatching { RomanceStage.valueOf(json.optString("stage")) }.getOrDefault(RomanceStage.FIRST_MEETING),
            turnCount = json.optInt("turnCount").coerceAtLeast(0),
            memories = memories,
            lastAction = runCatching { RomancePlayerAction.valueOf(json.optString("lastAction")) }.getOrNull()
        )
    }.getOrDefault(RomanceStoryState())
}

private data class RomanceActionOption(val action: RomancePlayerAction, val label: String, val description: String)

@Composable
internal fun RomanceStoryScreen(
    connection: SupabaseConnection,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val theme2 = Theme2Design.active
    val romanceInk = if (theme2) Theme2Design.palette.ink else Color(0xFF493244)
    val romanceMuted = if (theme2) Theme2Design.palette.muted else Color(0xFF796675)
    val romanceCard = if (theme2) Color(0xFFFFFCFF) else Color(0xEAFBF4F8)
    val romanceOutline = if (theme2) Theme2Design.palette.outline else Color(0xFFFFD7E6)
    var sharedResults by remember { mutableStateOf<List<NetworkShare>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf("") }
    var character by remember { mutableStateOf<RomanceCharacterProfile?>(null) }
    var story by remember { mutableStateOf(RomanceStoryState()) }
    var latestReply by remember { mutableStateOf("먼저 친구가 직접 공유하고 수락한 검사결과를 선택해 주세요.") }
    var evidenceNote by remember { mutableStateOf("") }
    var showEnding by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(connection.accessToken) {
        loading = true
        loadError = ""
        try {
            sharedResults = RelationshipNetworkApi.shares(connection)
                .filter { it.status.equals("accepted", ignoreCase = true) && !it.iAmOwner }
                .filter { it.context == "core" || it.context == "romantic" }
                .distinctBy { it.id }
        } catch (error: Exception) {
            loadError = error.message?.take(180) ?: "공유된 검사결과를 불러오지 못했어요."
        } finally {
            loading = false
        }
    }

    val actions = listOf(
        RomanceActionOption(RomancePlayerAction.LISTEN, "이야기를 들어준다", "상대의 이야기를 차분히 듣기"),
        RomanceActionOption(RomancePlayerAction.EMPATHIZE, "마음을 공감한다", "감정을 이해하고 따뜻하게 반응하기"),
        RomanceActionOption(RomancePlayerAction.TEASE, "장난스럽게 대화한다", "상대의 유머 성향을 살펴보기"),
        RomanceActionOption(RomancePlayerAction.DIRECT, "솔직하게 말한다", "내 생각과 마음을 분명하게 전하기"),
        RomanceActionOption(RomancePlayerAction.GIVE_SPACE, "생각할 시간을 준다", "상대의 자율성과 경계를 존중하기"),
        RomanceActionOption(RomancePlayerAction.APOLOGIZE, "사과하고 풀어간다", "서운함이나 갈등을 회복하기"),
        RomanceActionOption(RomancePlayerAction.INVITE, "데이트를 제안한다", "함께할 약속을 만들기"),
        RomanceActionOption(RomancePlayerAction.REMEMBER_PROMISE, "지난 약속을 기억한다", "함께 만든 기억을 다시 꺼내기")
    )

    Box(
        modifier.fillMaxSize().background(
            Brush.verticalGradient(
                if (theme2) listOf(Theme2Design.palette.background, Theme2Design.palette.surfaceSoft, Theme2Design.palette.background)
                else listOf(Color(0xFF172A3A), Color(0xFF45344E), Color(0xFF263B43))
            )
        )
    ) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onBack) { Text("‹ 로맨스 가든", color = if (theme2) Theme2Design.palette.primary else Color(0xFFFFE5C2)) }
                    Spacer(Modifier.weight(1f))
                    Text(if (theme2) "대화 시나리오" else "OFFLINE ROMANCE ENGINE",
                        color = if (theme2) Theme2Design.palette.secondaryInk else Color(0xFFFFD9A8),
                        fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (theme2) Color(0xFFFFFCFF) else Color(0xE84B304F)),
                    border = BorderStroke(1.dp, if (theme2) Color(0xFFE8D5F1) else Color(0xFFFFD4E6)),
                    shape = RoundedCornerShape(23.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        RomanceStoryArtwork(RomanceArtworkKind.STORY, Modifier.size(92.dp))
                        Text("연인 시나리오", color = if (theme2) romanceInk else Color(0xFFFFF0F6), fontSize = 23.sp, fontWeight = FontWeight.Black)
                        Text("친구가 공유한 검사 특성으로 가상 주인공을 만들고, 상황별 대화 선택으로 둘만의 이야기를 이어가요.", color = if (theme2) romanceMuted else Color(0xFFFFDCEB), fontSize = 11.sp, lineHeight = 17.sp)
                        Text("친구가 공유한 검사 특성을 바탕으로 구성되는 이야기",
                        color = if (theme2) Theme2Design.palette.secondaryInk else Color(0xFFFFE5B5),
                        fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (character == null) {
                item {
                    Text("① 주인공이 될 친구 선택", color = if (theme2) Theme2Design.palette.ink else Color(0xFFFFF0D2), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    Text("친구가 검사결과를 직접 공유하고 수락한 경우에만 목록에 표시돼요.", color = if (theme2) Theme2Design.palette.muted else Color(0xFFD5E0E8), fontSize = 11.sp)
                }
                if (loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                if (loadError.isNotBlank()) item {
                    Text(loadError, color = Color(0xFFFFB8BE), fontSize = 11.sp)
                    OutlinedButton(onClick = {
                        scope.launch {
                            loading = true
                            loadError = ""
                            try {
                                sharedResults = RelationshipNetworkApi.shares(connection)
                                    .filter { it.status.equals("accepted", true) && !it.iAmOwner }
                                    .filter { it.context == "core" || it.context == "romantic" }
                                    .distinctBy { it.ownerId to it.context }
                            } catch (error: Exception) {
                                loadError = error.message?.take(180) ?: "다시 불러오지 못했어요."
                            } finally { loading = false }
                        }
                    }) { Text("다시 불러오기") }
                }
                if (!loading && loadError.isBlank() && sharedResults.isEmpty()) item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (theme2) Color(0xFFFDF9FF) else Color(0xEAFBF4F8)),
                        border = if (theme2) BorderStroke(1.dp, Theme2Design.palette.outline) else null,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("아직 사용할 수 있는 공유 결과가 없어요.",
                                color = if (theme2) romanceInk else Color(0xFF493244), fontWeight = FontWeight.Bold)
                            Text("인연 탐색에서 친구 연결을 완료한 뒤, 친구가 관계망에서 CORE DNA 또는 LOVE DNA 결과를 직접 공유하고 수락해야 해요. 친구의 비공개 검사결과를 임의로 가져오지는 않아요.",
                                color = if (theme2) romanceMuted else Color(0xFF796675), fontSize = 11.sp, lineHeight = 17.sp)
                        }
                    }
                }
                items(sharedResults.groupBy { it.ownerId.ifBlank { it.connectionId } }.values.toList(), key = { group -> group.first().ownerId.ifBlank { group.first().connectionId } }) { shares ->
                    val share = shares.first()
                    val kinds = shares.map { if (it.context == "romantic") "LOVE DNA" else "CORE DNA" }.distinct().joinToString(" + ")
                    Card(
                        Modifier.fillMaxWidth().clickable {
                            scope.launch {
                                val seed = sharedRomanceSeed(shares)
                                val created = RomanceStoryEngine.createCharacter(seed)
                                val restored = loadRomanceStory(context, created.sourceMemberId)
                                character = created
                                story = restored
                                latestReply = if (restored.turnCount > 0)
                                    "${share.nickname}과 이어서 이야기를 시작해요. 지난 선택과 약속을 기억하고 있어요."
                                else "${share.nickname}의 동의된 검사 공유 이력 ${shares.size}개를 종합해 가상 주인공을 만들었어요. 어떤 대화부터 시작할까요?"
                                evidenceNote = created.profileNotice
                            }
                        },
                        colors = CardDefaults.cardColors(containerColor = if (theme2) Color(0xFFFFFCFF) else Color(0xEAFBF4F8)),
                        border = BorderStroke(1.dp, if (theme2) Theme2Design.palette.outline else Color(0xFFFFD7E6)),
                        shape = RoundedCornerShape(19.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            RomanceStoryArtwork(RomanceArtworkKind.FRIEND, Modifier.size(52.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(share.nickname, color = if (theme2) romanceInk else Color(0xFF493244), fontWeight = FontWeight.ExtraBold)
                                Text("$kinds · ${shares.size}개 공유 검사이력 반영", color = if (theme2) romanceMuted else Color(0xFF796675), fontSize = 10.sp)
                            }
                            Text("주인공 만들기  ›", color = if (theme2) Theme2Design.palette.primary else Color(0xFF9C6287), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = if (theme2) Color(0xFFF4EDF8) else Color(0xE84B304F)), shape = RoundedCornerShape(22.dp), border = BorderStroke(1.dp, if (theme2) Theme2Design.palette.outline else Color.Transparent)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RomanceStoryArtwork(RomanceArtworkKind.COUPLE, Modifier.size(52.dp))
                                Spacer(Modifier.width(9.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(character!!.displayName, color = if (theme2) romanceInk else Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("가상 주인공 · ${story.stage.name}", color = if (theme2) romanceMuted else Color(0xFFFFDCEB), fontSize = 10.sp)
                                }
                                TextButton(onClick = { character = null; story = RomanceStoryState(); latestReply = "다른 친구의 공유 결과를 선택해 주세요." }) {
                                    Text("캐릭터 변경", color = if (theme2) Theme2Design.palette.primary else Color(0xFFFFDCEB), fontSize = 10.sp)
                                }
                            }
                            Text("호감도 ${story.affection}/100", color = if (theme2) romanceInk else Color(0xFFFFE5B5), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            LinearProgressIndicator({ story.affection / 100f }, Modifier.fillMaxWidth(), color = Color(0xFFD68BAE), trackColor = if (theme2) Color(0xFFECE2F0) else Color(0xFF68566B))
                            Text("신뢰 ${story.trust}/100   ·   편안함 ${story.comfort}/100   ·   ${story.turnCount}회 대화", color = if (theme2) romanceMuted else Color(0xFFFFE5B5), fontSize = 10.sp)
                            Text("현재 감정: ${story.mood.name}", color = if (theme2) romanceMuted else Color(0xFFFFDCEB), fontSize = 10.sp)
                            val evidenceTraits = character!!.traits.values
                            val groundedCount = evidenceTraits.count { it.evidence == RomanceEvidence.SHARED_RESULT || it.evidence == RomanceEvidence.ESTIMATED_RESULT }
                            Text("검사 반영 성향 $groundedCount/${evidenceTraits.size}", color = if (theme2) Theme2Design.palette.secondaryInk else Color(0xFFFFE5B5), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            evidenceTraits.forEach { trait ->
                                val traitLabel = when (trait.key) {
                                    "warmth" -> "따뜻함·배려"
                                    "expression" -> "감정 표현"
                                    "empathy" -> "공감·소통"
                                    "independence" -> "자율·독립성"
                                    "playfulness" -> "유머·장난"
                                    "planning" -> "계획·결정"
                                    "conflictSensitivity" -> "갈등 민감도"
                                    else -> trait.key
                                }
                                val sourceLabel = when (trait.evidence) {
                                    RomanceEvidence.SHARED_RESULT -> "공유 검사"
                                    RomanceEvidence.ESTIMATED_RESULT -> "검사 기반 추정"
                                    RomanceEvidence.CREATIVE_DEFAULT -> "기본 설정값"
                                }
                                Text("$traitLabel  ${trait.value}/100 · $sourceLabel", color = if (theme2) romanceMuted else Color(0xFFFFDCEB), fontSize = 9.sp)
                            }
                        }
                    }
                }
                item {
                    val episode = RomanceStoryEngine.episode(story)
                    Card(colors = CardDefaults.cardColors(containerColor = if (theme2) Color(0xFFFFFCFF) else Color(0xE8F4E5D7)), shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, if (theme2) Theme2Design.palette.outline else Color.Transparent)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("이야기 장면 · ${episode.title}", color = if (theme2) Theme2Design.palette.secondaryInk else Color(0xFF754E55), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(episode.scene, color = if (theme2) romanceInk else Color(0xFF493244), fontSize = 13.sp, lineHeight = 19.sp)
                            Text(episode.prompt, color = if (theme2) Theme2Design.palette.primary else Color(0xFF8D6475), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = if (theme2) Color(0xFFF8F2FA) else Color(0xFFFDF7FA)), shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, if (theme2) Theme2Design.palette.outline else Color.Transparent)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(character!!.displayName, color = if (theme2) romanceMuted else Color(0xFF493244), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(latestReply, color = if (theme2) romanceInk else Color(0xFF493244), fontSize = 15.sp, lineHeight = 23.sp)
                            if (evidenceNote.isNotBlank()) Text(evidenceNote, color = if (theme2) romanceMuted else Color(0xFF927C8D), fontSize = 9.sp, lineHeight = 13.sp)
                        }
                    }
                }
                item { Text("③ 상황에 맞는 대화 선택", color = if (theme2) Theme2Design.palette.ink else Color(0xFFFFF0D2), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold) }
                items(actions) { option ->
                    Surface(
                        Modifier.fillMaxWidth().clickable(enabled = !showEnding) {
                            val turn = RomanceStoryEngine.respond(character!!, story, option.action)
                            story = turn.state
                            scope.launch { runCatching { saveRomanceStory(context, character!!.sourceMemberId, turn.state) } }
                            latestReply = turn.reply
                            evidenceNote = turn.explanation
                        },
                        color = if (theme2 && story.lastAction == option.action) Color(0xFFF1E8F7) else romanceCard,
                        shape = RoundedCornerShape(if (theme2) 19.dp else 17.dp),
                        border = BorderStroke(
                            if (theme2 && story.lastAction == option.action) 1.6.dp else 1.dp,
                            if (theme2 && story.lastAction == option.action) Color(0xFFB99BCF) else romanceOutline
                        )
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            if (theme2) {
                                Surface(
                                    modifier = Modifier.size(34.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (story.lastAction == option.action) Color(0xFFDCC9EA) else Color(0xFFF2EAF5)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "${(actions.indexOf(option) + 1).toString().padStart(2, '0')}",
                                            color = Color(0xFF806391),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${option.label}", color = romanceInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(option.description, color = romanceMuted, fontSize = 11.sp, lineHeight = 16.sp)
                            }
                            if (theme2) {
                                Text(
                                    if (story.lastAction == option.action) "선택됨" else "›",
                                    color = Color(0xFF9274A9),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { showEnding = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = story.turnCount >= 3
                    ) { Text("현재 관계의 결말 확인하기") }
                    if (showEnding) {
                        Text(RomanceStoryEngine.ending(story), color = if (theme2) Theme2Design.palette.primary else Color(0xFFFFE5B5), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        TextButton(onClick = { showEnding = false; character = null; story = RomanceStoryState() }) {
                            Text("다른 이야기 시작하기", color = if (theme2) Theme2Design.palette.primary else Color(0xFFFFDCEB))
                        }
                    }
                    Text("진행도와 대화 기억은 이 기기에 자동 저장됩니다. 같은 친구를 다시 선택하면 이전 이야기에서 이어집니다.", color = if (theme2) romanceMuted else Color(0xFFD5E0E8), fontSize = 10.sp, lineHeight = 15.sp)
                }
            }
        }
    }
}
