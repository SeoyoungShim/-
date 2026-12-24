package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.Forest
import com.example.ui.theme.DreamLavender
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LetterCream
import com.example.ui.theme.MailboxRed
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.SoftLavenderMist
import com.example.ui.theme.StarlightGold
import com.example.ui.theme.TwilightPurpleDark

@Composable
fun ForestInviteDialog(
    activeForest: Forest?,
    myForests: List<Forest>,
    defaultMyName: String,
    pendingInviteCode: String?,
    isBusy: Boolean,
    shareTextBuilder: (Forest) -> String,
    onCreateForest: (title: String, myName: String, welcomeNote: String) -> Unit,
    onJoinForest: (code: String, myName: String) -> Unit,
    onSelectForest: (Forest) -> Unit,
    onCopiedMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var myName by remember(defaultMyName) { mutableStateOf(defaultMyName) }
    var forestTitle by remember { mutableStateOf("희망의 숲") }
    var welcomeNote by remember { mutableStateOf("어서 와요, 희망의 숲에! 이곳 우체국에 우리의 마음을 남겨요.") }
    var joinCode by remember(pendingInviteCode) { mutableStateOf(pendingInviteCode ?: "") }
    var showCreateMode by remember(pendingInviteCode, activeForest) {
        mutableStateOf(pendingInviteCode.isNullOrBlank() && activeForest == null)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = TwilightPurpleDark,
            border = BorderStroke(1.dp, GoldBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
            ) {
                Text(
                    text = "희망의 숲 초대 · 연결",
                    style = MaterialTheme.typography.headlineMedium,
                    color = StarlightGold,
                )
                Text(
                    text = "초대 링크나 코드로 친한 친구 한 명과 둘만의 숲을 열어요.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftLavenderMist,
                )

                // Active forest invite link sharing card
                if (activeForest != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MidnightNavy.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, GoldBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "현재 숲: ${activeForest.title}",
                                style = MaterialTheme.typography.titleMedium,
                                color = LetterCream,
                            )
                            Text(
                                text = "초대 코드: ${activeForest.inviteCode}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = StarlightGold,
                            )
                            Text(
                                text = "forestofhope://join?code=${activeForest.inviteCode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MoonlightBlue,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(shareTextBuilder(activeForest)))
                                        onCopiedMessage("초대 메시지와 링크를 복사했어요!")
                                    },
                                    border = BorderStroke(1.dp, DreamLavender),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Icon(Icons.Outlined.ContentCopy, null, tint = LetterCream, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("복사", color = LetterCream)
                                }
                                Button(
                                    onClick = {
                                        val sendIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, shareTextBuilder(activeForest))
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "희망의 숲 초대하기"))
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = StarlightGold,
                                        contentColor = MidnightNavy,
                                    ),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("share_invite_button"),
                                ) {
                                    Icon(Icons.Outlined.Share, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("링크 공유")
                                }
                            }
                        }
                    }
                }

                // Switch between user's existing forests
                if (myForests.size > 1) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("내 숲 목록", style = MaterialTheme.typography.labelLarge, color = StarlightGold)
                    Spacer(modifier = Modifier.height(6.dp))
                    myForests.forEach { f ->
                        val isActive = f.inviteCode == activeForest?.inviteCode
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isActive) MidnightNavy else MidnightNavy.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, if (isActive) StarlightGold else DreamLavender.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable {
                                    onSelectForest(f)
                                    onDismiss()
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(f.title, color = LetterCream, style = MaterialTheme.typography.bodyMedium)
                                Text(f.inviteCode, color = StarlightGold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = DreamLavender.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(12.dp))

                // Mode toggle
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showCreateMode = false },
                        border = BorderStroke(1.dp, if (!showCreateMode) StarlightGold else DreamLavender.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text(
                            "코드로 입장",
                            color = if (!showCreateMode) StarlightGold else SoftLavenderMist,
                        )
                    }
                    OutlinedButton(
                        onClick = { showCreateMode = true },
                        border = BorderStroke(1.dp, if (showCreateMode) StarlightGold else DreamLavender.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text(
                            "새 숲 만들기",
                            color = if (showCreateMode) StarlightGold else SoftLavenderMist,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val tfColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StarlightGold,
                    unfocusedBorderColor = DreamLavender.copy(alpha = 0.45f),
                    focusedLabelColor = StarlightGold,
                    unfocusedLabelColor = SoftLavenderMist,
                    focusedTextColor = LetterCream,
                    unfocusedTextColor = LetterCream,
                )

                OutlinedTextField(
                    value = myName,
                    onValueChange = { if (it.length <= 40) myName = it },
                    label = { Text("내 닉네임 (편지 서명)") },
                    singleLine = true,
                    colors = tfColors,
                    modifier = Modifier.fillMaxWidth().testTag("invite_my_name_input"),
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (showCreateMode) {
                    OutlinedTextField(
                        value = forestTitle,
                        onValueChange = { if (it.length <= 60) forestTitle = it },
                        label = { Text("숲 이름") },
                        singleLine = true,
                        colors = tfColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = welcomeNote,
                        onValueChange = { if (it.length <= 500) welcomeNote = it },
                        label = { Text("친구에게 남길 첫 인사 (선택)") },
                        minLines = 2,
                        maxLines = 4,
                        colors = tfColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { onCreateForest(forestTitle, myName, welcomeNote) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = StarlightGold, contentColor = MidnightNavy),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("create_forest_confirm_button"),
                    ) {
                        Text("희망의 숲 열기", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                    }
                } else {
                    OutlinedTextField(
                        value = joinCode,
                        onValueChange = { joinCode = it },
                        label = { Text("초대 코드 또는 초대 링크") },
                        placeholder = { Text("예: HOPE7K3M", color = SoftLavenderMist.copy(alpha = 0.5f)) },
                        singleLine = true,
                        colors = tfColors,
                        modifier = Modifier.fillMaxWidth().testTag("invite_code_input"),
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { onJoinForest(joinCode, myName) },
                        enabled = !isBusy && joinCode.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = StarlightGold, contentColor = MidnightNavy),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("join_forest_confirm_button"),
                    ) {
                        Text("초대받은 숲으로 입장", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End).height(48.dp),
                ) {
                    Text(stringResource(R.string.action_close), color = SoftLavenderMist)
                }
            }
        }
    }
}

@Composable
fun ForestSettingsDialog(
    activeForest: Forest?,
    defaultMyName: String,
    soundEnabled: Boolean,
    isBusy: Boolean,
    onToggleSound: () -> Unit,
    onSaveNames: (title: String, myName: String) -> Unit,
    onOpenInvite: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit,
) {
    var myName by remember(defaultMyName) { mutableStateOf(defaultMyName) }
    var title by remember(activeForest?.title) { mutableStateOf(activeForest?.title ?: "희망의 숲") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = TwilightPurpleDark,
            border = BorderStroke(1.dp, GoldBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = "희망의 숲 설정",
                    style = MaterialTheme.typography.headlineMedium,
                    color = StarlightGold,
                )
                Spacer(modifier = Modifier.height(14.dp))

                val tfColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StarlightGold,
                    unfocusedBorderColor = DreamLavender.copy(alpha = 0.45f),
                    focusedLabelColor = StarlightGold,
                    unfocusedLabelColor = SoftLavenderMist,
                    focusedTextColor = LetterCream,
                    unfocusedTextColor = LetterCream,
                )

                OutlinedTextField(
                    value = myName,
                    onValueChange = { if (it.length <= 40) myName = it },
                    label = { Text("내 닉네임") },
                    singleLine = true,
                    colors = tfColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (activeForest != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 60) title = it },
                        label = { Text("숲 이름") },
                        singleLine = true,
                        colors = tfColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("잔잔한 숲속 오르골", style = MaterialTheme.typography.bodyMedium, color = LetterCream)
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = { onToggleSound() },
                        colors = SwitchDefaults.colors(checkedThumbColor = MidnightNavy, checkedTrackColor = StarlightGold),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenInvite()
                    },
                    border = BorderStroke(1.dp, DreamLavender),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("친구 초대 링크 · 숲 변경", color = LetterCream)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onSignOut,
                        modifier = Modifier.height(48.dp).testTag("sign_out_button"),
                    ) {
                        Text(stringResource(R.string.action_sign_out), color = MailboxRed)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                            Text(stringResource(R.string.action_close), color = SoftLavenderMist)
                        }
                        Button(
                            onClick = { onSaveNames(title, myName) },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = StarlightGold, contentColor = MidnightNavy),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("저장")
                        }
                    }
                }
            }
        }
    }
}
