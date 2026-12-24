package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.example.ui.components.FireflyOverlay
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlowingEnvelopeBadge
import com.example.ui.theme.DreamLavender
import com.example.ui.theme.GlassNavy
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LetterCream
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.SoftLavenderMist
import com.example.ui.theme.StarlightGold

/**
 * Shown at the Wooden Post Office when a visitor entered directly via an invite link
 * without signing in yet. Keeps Title & full 2D Forest Exploration completely open,
 * while safely connecting Google Sign-In only when syncing real cloud letters.
 */
@Composable
fun GuestPostOfficeScreen(
    pendingInviteCode: String?,
    onInviteCodeChange: (String) -> Unit,
    onBackToForest: () -> Unit,
    onSignedIn: () -> Unit,
) {
    BackHandler { onBackToForest() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var codeInput by remember(pendingInviteCode) { mutableStateOf(pendingInviteCode ?: "") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_post_office_bg_1798107579671)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy),
    ) {
        AsyncImage(
            model = R.drawable.img_post_office_bg_1798107579671,
            contentDescription = stringResource(R.string.cd_post_office_bg),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MidnightNavy.copy(alpha = 0.60f),
                            MidnightNavy.copy(alpha = 0.38f),
                            MidnightNavy.copy(alpha = 0.88f),
                        ),
                    ),
                ),
        )

        FireflyOverlay(modifier = Modifier.fillMaxSize(), particleCount = 20)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                GlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back_to_forest),
                    testTag = "guest_post_office_back_button",
                    onClick = onBackToForest,
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GlassNavy,
                    border = BorderStroke(1.dp, GoldBorder),
                ) {
                    Text(
                        text = "희망의 숲 우체국",
                        style = MaterialTheme.typography.titleMedium,
                        color = StarlightGold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    )
                }

                Spacer(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = GlassNavy.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, StarlightGold.copy(alpha = 0.78f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    GlowingEnvelopeBadge(size = 96.dp)

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (!codeInput.isBlank()) {
                            "초대 코드 ${codeInput.trim().uppercase()} 우체국이 기다려요!"
                        } else {
                            "숲속 우체국에 도착했어요!"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightGold,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "숲속 탐험은 로그인 없이 언제든 자유롭게 즐길 수 있어요.\n친구의 실제 편지를 안전하게 열고 답장을 보관하려면\nGoogle 계정으로 한 번만 우체통을 연결해 주세요.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftLavenderMist,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = {
                            codeInput = it
                            onInviteCodeChange(it)
                        },
                        label = { Text("초대 코드 또는 링크 (선택)") },
                        placeholder = { Text("예: HOPE7K3M", color = SoftLavenderMist.copy(alpha = 0.5f)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StarlightGold,
                            unfocusedBorderColor = DreamLavender.copy(alpha = 0.45f),
                            focusedLabelColor = StarlightGold,
                            unfocusedLabelColor = SoftLavenderMist,
                            focusedTextColor = LetterCream,
                            unfocusedTextColor = LetterCream,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guest_invite_code_input"),
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onSignedIn()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                },
                            )
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StarlightGold,
                            contentColor = MidnightNavy,
                            disabledContainerColor = StarlightGold.copy(alpha = 0.5f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("guest_connect_google_button"),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MidnightNavy,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.MailOutline,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Google 계정으로 우체통 열기",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFFB4AB),
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onBackToForest,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, DreamLavender.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("guest_back_to_forest_button"),
                    ) {
                        Text(
                            text = "로그인 없이 계속 숲 탐험하기",
                            color = MoonlightBlue,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}
