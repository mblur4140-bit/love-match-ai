// App page: 관리자페이지 — 검사 노출
package com.lovematchai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun AssessmentVisibilityAdminPanel(
    connection: SupabaseConnection,
    onSaved: (AssessmentVisibility) -> Unit,
    onPreview: (Int) -> Unit
) {
    var original by remember(connection.accessToken) { mutableStateOf<AssessmentVisibility?>(null) }
    var edited by remember(connection.accessToken) { mutableStateOf<AssessmentVisibility?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    suspend fun load() {
        busy = true
        try {
            val value = CloudAdminApi.assessmentVisibility(connection)
            original = value
            edited = value
            onSaved(value)
            message = "서버 설정을 불러왔습니다."
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (error: Exception) { message = error.message ?: "검사 노출 설정을 불러오지 못했습니다." }
        finally { busy = false }
    }
    suspend fun save(config: AssessmentVisibility) {
        busy = true
        try {
            val saved = CloudAdminApi.saveAssessmentVisibility(connection, config)
            original = saved
            edited = saved
            onSaved(saved)
            message = "전체 사용자에게 적용할 검사 노출 설정을 저장했습니다."
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (error: Exception) { message = error.message ?: "저장하지 못했습니다. 기존 설정이 유지됩니다." }
        finally { busy = false }
    }
    LaunchedEffect(connection.accessToken, connection.baseUrl) { load() }

    val config = edited
    val dirty = config != original
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("홈 대표 검사 · 전체 검사 노출", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
        Text("노출된 검사 중 원하는 4개를 선택하고 순서를 정하세요. 숨김 검사는 홈과 검사 탭에서 제외되며 기존 기록은 삭제되지 않습니다.", style = MaterialTheme.typography.bodySmall)
        if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall)
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (config == null) {
            Button(onClick = { scope.launch { load() } }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("설정 다시 불러오기") }
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = Theme2Design.cardSurface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("대표 검사 ${config.featured.size}/${config.requiredFeaturedCount} · 노출 ${config.visible.size}/21", fontWeight = FontWeight.Bold)
                    Text("대표 순서: 홈 왼쪽 위 → 오른쪽 위 → 왼쪽 아래 → 오른쪽 아래", style = MaterialTheme.typography.bodySmall)
                    config.featured.forEachIndexed { index, route ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("${index + 1}. ${AssessmentMenuCatalog.entry(route).featuredTitle}", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { edited = config.moveFeatured(route, -1) }, enabled = !busy && index > 0) { Text("↑") }
                            TextButton(onClick = { edited = config.moveFeatured(route, 1) }, enabled = !busy && index < config.featured.lastIndex) { Text("↓") }
                        }
                    }
                    repeat((config.requiredFeaturedCount - config.featured.size).coerceAtLeast(0)) {
                        Text("선택 필요", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    if (config.visible.size < 4) Text("공개 검사가 4개 미만이면 공개된 검사만 대표로 표시됩니다.", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { scope.launch { save(config) } }, modifier = Modifier.fillMaxWidth(),
                        enabled = !busy && dirty && config.canSave) { Text("검사 노출 설정 저장") }
                    if (!config.canSave) Text("공개 검사 수에 맞게 대표 검사를 선택하면 저장할 수 있습니다.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { edited = original; message = "저장된 상태로 되돌렸습니다." }, enabled = !busy && dirty) { Text("변경 취소") }
                    TextButton(onClick = { scope.launch { load() } }, enabled = !busy && !dirty) { Text("서버 설정 새로고침") }
                }
            }
            Theme2Routes.testCategoryRoutes.forEach { (category, routes) ->
                Text(category, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                routes.forEach { route ->
                    val entry = AssessmentMenuCatalog.entry(route)
                    val visible = route in config.visible
                    val featured = route in config.featured
                    Card(colors = CardDefaults.cardColors(containerColor = Theme2Design.cardSurface), shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(entry.title, fontWeight = FontWeight.SemiBold)
                                    Text(if (visible) "공개" else "숨김", style = MaterialTheme.typography.labelSmall)
                                }
                                Switch(checked = visible, onCheckedChange = { edited = config.setVisible(route, it) }, enabled = !busy)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = featured, onCheckedChange = { edited = config.toggleFeatured(route) },
                                    enabled = !busy && visible && (featured || config.featured.size < 4))
                                Text(if (featured) "대표 ${config.featured.indexOf(route)+1}번" else "대표 선택", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                TextButton(onClick = { onPreview(route) }, enabled = !busy && !dirty) { Text("테스트") }
                            }
                        }
                    }
                }
            }
            Button(onClick = { scope.launch { save(config) } }, modifier = Modifier.fillMaxWidth(),
                enabled = !busy && dirty && config.canSave) { Text("검사 노출 설정 저장") }
            if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall)
        }
    }
}
