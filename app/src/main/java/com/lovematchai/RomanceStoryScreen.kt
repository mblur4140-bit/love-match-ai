package com.lovematchai

import androidx.compose.foundation.BorderStroke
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

private fun sharedRomanceSeed(share: NetworkShare): RomanceCharacterSeed {
    val summary = share.summary
    val dimensions = summary.optJSONArray("dimensions")
    val traits = linkedMapOf<String, Pair<Int, RomanceEvidence>>()
    if (dimensions != null) {
        for (index in 0 until dimensions.length()) {
            val item = dimensions.optJSONObject(index) ?: continue
            val title = item.optString("dimension").lowercase()
            val percent = item.optInt("percent", 50).coerceIn(0, 100)
            val facets = item.optJSONArray("facets")
            val evidence = if (facets == null) RomanceEvidence.SHARED_RESULT else {
                val direct = (0 until facets.length()).any { i ->
                    facets.optJSONObject(i)?.optBoolean("estimated", true) == false
                }
                if (direct) RomanceEvidence.SHARED_RESULT else RomanceEvidence.ESTIMATED_RESULT
            }
            val key = when {
                "정서" in title || "emotion" in title -> "expression"
                "소통" in title || "communication" in title -> "empathy"
                "자율" in title || "independence" in title -> "independence"
                "즐거움" in title || "play" in title || "여가" in title -> "playfulness"
                "미래" in title || "의사결정" in title || "decision" in title -> "planning"
                "갈등" in title || "conflict" in title -> "conflictSensitivity"
                "배려" in title || "care" in title -> "warmth"
                else -> null
            }
            if (key != null) traits[key] = percent to evidence
        }
    }
    // These are game-oriented interpretations, not clinical personality labels.
    if ("empathy" in traits && "warmth" !in traits) traits["warmth"] = traits.getValue("empathy")
    return RomanceCharacterSeed(
        sourceMemberId = share.ownerId.ifBlank { share.connectionId },
        displayName = share.nickname.ifBlank { "친구 캐릭터" },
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
    var sharedResults by remember { mutableStateOf<List<NetworkShare>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf("") }
    var character by remember { mutableStateOf<RomanceCharacterProfile?>(null) }
    var story by remember { mutableStateOf(RomanceStoryState()) }
    var latestReply by remember { mutableStateOf("먼저 친구가 직접 공유하고 수락한 검사결과를 선택해 주세요.") }
    var evidenceNote by remember { mutableStateOf("") }
    var messageDraft by rememberSaveable { mutableStateOf("") }
    var showEnding by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(connection.accessToken) {
        loading = true
        loadError = ""
        try {
            sharedResults = RelationshipNetworkApi.shares(connection)
                .filter { it.status.equals("accepted", ignoreCase = true) && !it.iAmOwner }
                .filter { it.context == "core" || it.context == "romantic" }
                .distinctBy { it.ownerId to it.context }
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
            Brush.verticalGradient(listOf(Color(0xFF172A3A), Color(0xFF45344E), Color(0xFF263B43)))
        )
    ) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onBack) { Text("‹ 로맨스 가든", color = Color(0xFFFFE5C2)) }
                    Spacer(Modifier.weight(1f))
                    Text("OFFLINE ROMANCE ENGINE", color = Color(0xFFFFD9A8), fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xE84B304F)),
                    border = BorderStroke(1.dp, Color(0xFFFFD4E6)),
                    shape = RoundedCornerShape(23.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text("🌹", fontSize = 38.sp)
                        Text("연인 시나리오", color = Color(0xFFFFF0F6), fontSize = 23.sp, fontWeight = FontWeight.Black)
                        Text("친구가 공유한 검사 특성으로 가상 주인공을 만들고, 선택에 따라 둘만의 이야기를 이어가요.", color = Color(0xFFFFDCEB), fontSize = 11.sp, lineHeight = 17.sp)
                        Text("외부 AI API 미사용 · 앱 내부 규칙형 엔진", color = Color(0xFFFFE5B5), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (character == null) {
                item {
                    Text("① 주인공이 될 친구 선택", color = Color(0xFFFFF0D2), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    Text("친구가 검사결과를 직접 공유하고 수락한 경우에만 목록에 표시돼요.", color = Color(0xFFD5E0E8), fontSize = 11.sp)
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
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xEAFBF4F8)), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("아직 사용할 수 있는 공유 결과가 없어요.", color = Color(0xFF493244), fontWeight = FontWeight.Bold)
                            Text("인연 탐색에서 친구 연결을 완료한 뒤, 친구가 관계망에서 CORE DNA 또는 LOVE DNA 결과를 직접 공유하고 수락해야 해요. 친구의 비공개 검사결과를 임의로 가져오지는 않아요.", color = Color(0xFF796675), fontSize = 11.sp, lineHeight = 17.sp)
                        }
                    }
                }
                items(sharedResults, key = { it.id }) { share ->
                    val kind = if (share.context == "romantic") "LOVE DNA" else "CORE DNA"
                    Card(
                        Modifier.fillMaxWidth().clickable {
                            scope.launch {
                                val seed = sharedRomanceSeed(share)
                                val created = RomanceStoryEngine.createCharacter(seed)
                                val restored = loadRomanceStory(context, created.sourceMemberId)
                                character = created
                                story = restored
                                latestReply = if (restored.turnCount > 0)
                                    "${share.nickname}과 이어서 이야기를 시작해요. 지난 선택과 약속을 기억하고 있어요."
                                else "${share.nickname}의 공유된 검사 특성을 참고해 가상 주인공을 만들었어요. 어떤 대화부터 시작할까요?"
                                evidenceNote = created.profileNotice
                            }
                        },
                        colors = CardDefaults.cardColors(containerColor = Color(0xEAFBF4F8)),
                        border = BorderStroke(1.dp, Color(0xFFFFD7E6)),
                        shape = RoundedCornerShape(17.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("🌷", fontSize = 28.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(share.nickname, color = Color(0xFF493244), fontWeight = FontWeight.ExtraBold)
                                Text("$kind · 공유 수락 완료", color = Color(0xFF796675), fontSize = 10.sp)
                            }
                            Text("주인공 만들기  ›", color = Color(0xFF9C6287), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xE84B304F)), shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🌸", fontSize = 28.sp)
                                Spacer(Modifier.width(9.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(character!!.displayName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("가상 주인공 · ${story.stage.name}", color = Color(0xFFFFDCEB), fontSize = 10.sp)
                                }
                                TextButton(onClick = { character = null; story = RomanceStoryState(); latestReply = "다른 친구의 공유 결과를 선택해 주세요." }) {
                                    Text("캐릭터 변경", color = Color(0xFFFFDCEB), fontSize = 10.sp)
                                }
                            }
                            Text("호감도 ${story.affection}/100", color = Color(0xFFFFE5B5), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            LinearProgressIndicator({ story.affection / 100f }, Modifier.fillMaxWidth(), color = Color(0xFFFF91AD), trackColor = Color(0xFF68566B))
                            Text("신뢰 ${story.trust}/100   ·   편안함 ${story.comfort}/100   ·   ${story.turnCount}회 대화", color = Color(0xFFFFE5B5), fontSize = 10.sp)
                            Text("현재 감정: ${story.mood.name}", color = Color(0xFFFFDCEB), fontSize = 10.sp)
                        }
                    }
                }
                item {
                    val episode = RomanceStoryEngine.episode(story)
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xE8F4E5D7)), shape = RoundedCornerShape(17.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("EPISODE · ${episode.title}", color = Color(0xFF754E55), fontSize = 10.sp, fontWeight = FontWeight.Black)
                            Text(episode.scene, color = Color(0xFF493244), fontSize = 13.sp, lineHeight = 19.sp)
                            Text(episode.prompt, color = Color(0xFF8D6475), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF7FA)), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(character!!.displayName, color = Color(0xFF493244), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(latestReply, color = Color(0xFF493244), fontSize = 15.sp, lineHeight = 23.sp)
                            if (evidenceNote.isNotBlank()) Text(evidenceNote, color = Color(0xFF927C8D), fontSize = 9.sp, lineHeight = 13.sp)
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = messageDraft,
                        onValueChange = { messageDraft = it.take(240) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("하고 싶은 말을 직접 입력해 보세요.") },
                        label = { Text("나의 대화") },
                        minLines = 2,
                        maxLines = 4,
                        enabled = !showEnding
                    )
                    Button(
                        onClick = {
                            val message = messageDraft.trim()
                            if (message.isNotEmpty()) {
                                val turn = RomanceStoryEngine.respondToText(character!!, story, message)
                                story = turn.state
                                scope.launch { runCatching { saveRomanceStory(context, character!!.sourceMemberId, turn.state) } }
                                latestReply = turn.reply
                                evidenceNote = turn.explanation + " · 입력 문장을 규칙으로 분류해 반응했어요."
                                messageDraft = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = messageDraft.isNotBlank() && !showEnding
                    ) { Text("대화 보내기") }
                }
                item { Text("③ 빠른 선택 대화", color = Color(0xFFFFF0D2), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold) }
                items(actions) { option ->
                    Surface(
                        Modifier.fillMaxWidth().clickable(enabled = !showEnding) {
                            val turn = RomanceStoryEngine.respond(character!!, story, option.action)
                            story = turn.state
                            scope.launch { runCatching { saveRomanceStory(context, character!!.sourceMemberId, turn.state) } }
                            latestReply = turn.reply
                            evidenceNote = turn.explanation
                        },
                        color = Color(0xEAFBF4F8),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFD7E6))
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(option.label, color = Color(0xFF493244), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(option.description, color = Color(0xFF796675), fontSize = 10.sp)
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
                        Text(RomanceStoryEngine.ending(story), color = Color(0xFFFFE5B5), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        TextButton(onClick = { showEnding = false; character = null; story = RomanceStoryState() }) {
                            Text("다른 이야기 시작하기", color = Color(0xFFFFDCEB))
                        }
                    }
                    Text("진행도와 대화 기억은 이 기기에 자동 저장됩니다. 같은 친구를 다시 선택하면 이전 이야기에서 이어집니다.", color = Color(0xFFD5E0E8), fontSize = 10.sp, lineHeight = 15.sp)
                }
            }
        }
    }
}
