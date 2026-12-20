package com.lovematchai

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CloudReferralCard(connection: SupabaseConnection) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var code by remember { mutableStateOf<String?>(null) }
    var invited by remember { mutableIntStateOf(0) }
    var qualified by remember { mutableIntStateOf(0) }
    var rewarded by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf(appText("나만의 초대 코드를 준비하고 있어요.")) }

    LaunchedEffect(connection.accessToken) {
        loading = true
        try {
            val summary = CloudProfileApi.getMyReferralSummary(connection)
            code = summary.optString("referral_code").takeIf { it.matches(Regex("[A-Z0-9]{8,16}")) }
                ?: CloudProfileApi.getMyReferralCode(connection)
            invited = summary.optInt("invited_count", 0)
            qualified = summary.optInt("qualified_count", 0)
            rewarded = summary.optInt("rewarded_count", 0)
            message = appText("초대 링크를 공유하면 가입 시 초대 코드가 자동으로 전달됩니다.")
        } catch (error: Exception) {
            message = appText(error.message ?: "초대 정보를 불러오지 못했습니다.")
        } finally { loading = false }
    }

    Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = LoveUi.Lavender), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(appText("친구와 마음의 발견을 나눠보세요 💌"), fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold)
            Text(appText("친구가 이메일 인증 후 첫 성향검사를 마치면 추천인 100P, 친구 30P가 지급됩니다."), color = Ink.copy(alpha = .76f), style = MaterialTheme.typography.bodySmall)
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            code?.let { inviteCode ->
                Surface(color = LoveUi.RoseSoft, shape = MaterialTheme.shapes.medium) {\n                    Text(appText("나의 초대 코드") + "  $inviteCode", modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp), color = LoveUi.RoseDark, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)\n                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("초대 가입" to invited, "검사 완료" to qualified, "보상 완료" to rewarded).forEach { (label, value) ->
                        Surface(color = LoveUi.Surface, shape = MaterialTheme.shapes.medium, modifier = Modifier.weight(1f)) {
                            Column(Modifier.padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(value.toString(), color = Ink, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold)
                                Text(appText(label), color = Ink.copy(alpha = .68f), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        val inviteUrl = ReferralInstallTracker.playStoreInviteUrl(inviteCode)
                        val messageText = appText("🌷 나와 함께 LOVE MATCH AI에서 관계 성향을 발견해 봐요.") + "\n\n" + appText("나의 초대 코드:") + " $inviteCode\n$inviteUrl\n\n" + appText("성향은 나를 가두는 이름이 아니라, 서로를 이해하는 대화의 시작이에요.")
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "LOVE MATCH AI 초대")
                            putExtra(Intent.EXTRA_TEXT, messageText)
                        }
                        context.startActivity(Intent.createChooser(send, "친구 초대하기"))
                    },
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp)
                ) { Text(appText("내 초대 링크 공유하기")) }
            }
            Text(appText(message), color = Ink.copy(alpha = .76f), style = MaterialTheme.typography.bodySmall)
            Text(appText("보상은 이메일 인증 후 첫 검사 완료 신호가 전달되면 서버에서 1회만 적립됩니다."), color = Ink.copy(alpha = .62f), style = MaterialTheme.typography.labelSmall)
        }
    }
}
