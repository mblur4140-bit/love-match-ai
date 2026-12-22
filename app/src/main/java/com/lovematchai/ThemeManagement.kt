package com.lovematchai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.json.JSONObject

private data class ThemeAdminItem(
    val id: String, val name: String, val description: String, val tokens: JSONObject,
    val status: String, val builtIn: Boolean, val fallback: Boolean, val active: Boolean, val assetCount: Int
)

@Composable
internal fun ThemeManagementScreen(
    connection: SupabaseConnection, activeThemeId: String,
    onThemeApplied: (String) -> Unit, onMessage: (String) -> Unit,
    busy: Boolean, onBusyChange: (Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()
    var themes by remember { mutableStateOf<List<ThemeAdminItem>>(emptyList()) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var displayName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var tokenJson by remember { mutableStateOf("{\n  \"palette\": {},\n  \"presentation\": {}\n}") }
    var publish by remember { mutableStateOf(true) }
    var selectedId by remember { mutableStateOf(activeThemeId) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    suspend fun loadThemes() {
        val rows = CloudAdminApi.themes(connection)
        themes = (0 until rows.length()).mapNotNull { index ->
            val row = rows.optJSONObject(index) ?: return@mapNotNull null
            ThemeAdminItem(row.optString("id"), row.optString("display_name"), row.optString("description"),
                row.optJSONObject("design_tokens") ?: JSONObject(), row.optString("lifecycle_status"),
                row.optBoolean("is_builtin"), row.optBoolean("is_fallback"), row.optBoolean("is_active"),
                row.optInt("asset_count"))
        }
        if (selectedId.isBlank() || themes.none { it.id == selectedId }) selectedId = activeThemeId
    }

    LaunchedEffect(connection.accessToken) {
        onBusyChange(true)
        try { loadThemes(); onMessage("서버 테마 목록을 불러왔습니다.") }
        catch (e: Exception) { onMessage(e.message ?: "테마 목록을 불러오지 못했습니다.") }
        finally { onBusyChange(false) }
    }

    val selected = themes.firstOrNull { it.id == selectedId }
    val canPublish = editingId?.let { id -> themes.any { it.id == id && it.builtIn } } ?: false
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("THEME STUDIO · 테마 관리", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
        Text("테마는 서버 카탈로그에서 관리합니다. 디자인 토큰과 자산을 독립적으로 관리하고, 게시된 테마만 전체 회원에게 적용할 수 있습니다.",
            color = LoveUi.Muted, style = MaterialTheme.typography.bodySmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                editingId = null; displayName = ""; description = ""
                tokenJson = "{\n  \"palette\": {},\n  \"presentation\": {}\n}"; publish = false
            }, enabled = !busy, modifier = Modifier.weight(1f)) { Text("새 테마 만들기") }
            OutlinedButton(onClick = {
                scope.launch {
                    onBusyChange(true)
                    try { loadThemes(); onMessage("테마 목록을 새로고침했습니다.") }
                    catch (e: Exception) { onMessage(e.message ?: "새로고침 실패") }
                    finally { onBusyChange(false) }
                }
            }, enabled = !busy, modifier = Modifier.weight(1f)) { Text("목록 새로고침") }
        }
        themes.forEach { theme ->
            val isSelected = selectedId == theme.id
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
                border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else LoveUi.Outline),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(theme.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(theme.id, style = MaterialTheme.typography.labelSmall, color = LoveUi.Muted)
                        }
                        if (theme.active) Text("전체 적용 중", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        else Text(if (theme.status == "published") "게시됨" else if (theme.status == "deleting") "삭제 대기" else "초안",
                            color = LoveUi.Muted, style = MaterialTheme.typography.labelSmall)
                    }
                    Text(theme.description, color = LoveUi.Muted, style = MaterialTheme.typography.bodySmall)
                    Text("자산 ${theme.assetCount}개 · ${if (theme.builtIn) "기본 제공" else "사용자 생성"}${if (theme.fallback) " · 기본 복구 테마" else ""}",
                        color = LoveUi.Muted, style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = {
                            selectedId = theme.id; editingId = theme.id; displayName = theme.name
                            description = theme.description; tokenJson = theme.tokens.toString(2)
                            publish = theme.status == "published"
                        }) { Text("편집") }
                        TextButton(onClick = { selectedId = theme.id }) { Text("선택") }
                    }
                }
            }
        }
        Divider(color = LoveUi.Outline)
        Text(if (editingId == null) "새 테마 정보" else "테마 편집", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = displayName, onValueChange = { displayName = it.take(60) },
            modifier = Modifier.fillMaxWidth(), label = { Text("테마 이름") }, singleLine = true)
        OutlinedTextField(value = description, onValueChange = { description = it.take(500) },
            modifier = Modifier.fillMaxWidth(), label = { Text("설명") }, minLines = 2)
        OutlinedTextField(value = tokenJson, onValueChange = { tokenJson = it },
            modifier = Modifier.fillMaxWidth(), label = { Text("디자인 토큰 JSON") }, minLines = 8,
            supportingText = { Text("palette와 presentation을 포함하는 JSON 객체입니다. 색상·형태·모션·레이아웃 토큰을 이 설정으로 관리합니다.") })
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("저장과 동시에 게시", fontWeight = FontWeight.SemiBold)
                Text(if (canPublish) "OFF이면 초안으로 저장되어 전체 적용 목록에서 제외됩니다." else "새 테마는 디자인 렌더러 연결 전까지 초안으로만 저장됩니다.", color = LoveUi.Muted, style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = publish && canPublish, onCheckedChange = { publish = it }, enabled = !busy && canPublish)
        }
        Button(onClick = {
            scope.launch {
                onBusyChange(true)
                try {
                    val savedId = CloudAdminApi.saveTheme(connection, editingId, displayName.trim(), description.trim(), JSONObject(tokenJson), publish && canPublish)
                    editingId = savedId; selectedId = savedId; loadThemes()
                    onMessage("테마 설정을 서버에 저장했습니다.")
                } catch (e: Exception) { onMessage(e.message ?: "테마 저장 실패: JSON과 입력값을 확인해 주세요.") }
                finally { onBusyChange(false) }
            }
        }, modifier = Modifier.fillMaxWidth(), enabled = !busy && displayName.isNotBlank() && tokenJson.isNotBlank()) {
            Text(if (busy) "저장 중..." else "테마 저장")
        }
        if (selected != null) {
            Button(onClick = {
                scope.launch {
                    onBusyChange(true)
                    try {
                        val saved = CloudAdminApi.updateWorldTheme(connection, selected.id)
                        val active = CloudAdminApi.activeTheme(connection)
                        WorldThemeState.update(saved, active.optJSONObject("design_tokens"), active.optJSONObject("assets"))
                        selectedId = saved; onThemeApplied(saved); loadThemes()
                        onMessage("선택한 테마를 모든 회원에게 적용했습니다.")
                    } catch (e: Exception) { onMessage(e.message ?: "테마 적용 실패") }
                    finally { onBusyChange(false) }
                }
            }, modifier = Modifier.fillMaxWidth(), enabled = !busy && selected.status == "published" && !selected.active) {
                Text("선택한 테마 전체 적용")
            }
            OutlinedButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.fillMaxWidth(),
                enabled = !busy && !selected.active && !selected.fallback && selected.status != "deleting") {
                Text("선택한 테마 삭제", color = MaterialTheme.colorScheme.error)
            }
            Text("삭제 시 서버 테마 정보와 theme-assets 저장소의 해당 테마 폴더 이미지가 함께 삭제됩니다. 현재 활성 테마와 기본 복구 테마는 삭제할 수 없습니다.",
                color = LoveUi.Muted, style = MaterialTheme.typography.bodySmall)
        }
    }

    if (showDeleteConfirm && selected != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("테마를 서버에서 삭제할까요?") },
            text = { Text("\"${selected.name}\" 테마 설정과 연결된 서버 이미지 자산이 삭제됩니다. 삭제가 완료되면 복구할 수 없습니다.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    scope.launch {
                        onBusyChange(true)
                        try {
                            val result = CloudAdminApi.deleteTheme(connection, selected.id)
                            editingId = null; displayName = ""; description = ""
                            tokenJson = "{\n  \"palette\": {},\n  \"presentation\": {}\n}"
                            loadThemes()
                            onMessage("테마 삭제 완료 · 서버 이미지 ${result.optInt("deleted_storage_objects")}개 삭제")
                        } catch (e: Exception) {
                            onMessage(e.message ?: "테마 삭제 실패. 삭제 대기 상태는 재시도할 수 있습니다.")
                            runCatching { loadThemes() }
                        } finally { onBusyChange(false) }
                    }
                }) { Text("삭제", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("취소") } }
        )
    }
}
