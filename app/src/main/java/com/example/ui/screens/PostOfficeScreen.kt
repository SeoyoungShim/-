package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Forest
import com.example.data.Letter
import com.example.ui.components.FireflyOverlay
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlowingEnvelopeBadge
import com.example.ui.theme.DreamLavender
import com.example.ui.theme.GlassNavy
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LanternAmber
import com.example.ui.theme.LetterCream
import com.example.ui.theme.MailboxRed
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.SoftLavenderMist
import com.example.ui.theme.StarlightGold
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun PostOfficeScreen(
    currentUserId: String,
    activeForest: Forest?,
    letters: List<Letter>,
    onBackToForest: () -> Unit,
    onOpenLetter: (Letter) -> Unit,
    onOpenWriteSheet: () -> Unit,
    onOpenInviteDialog: () -> Unit,
) {
    BackHandler { onBackToForest() }

    val unreadLetters = letters.filter { it.isUnreadFor(currentUserId) }
    val nextUnread = unreadLetters.firstOrNull()
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_post_office_bg_1798107579671)
    } else null
    val dateFormat = SimpleDateFormat("M월 d일 a h:mm", Locale.KOREAN)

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
                            MidnightNavy.copy(alpha = 0.65f),
                            MidnightNavy.copy(alpha = 0.42f),
                            MidnightNavy.copy(alpha = 0.88f),
                        ),
                    ),
                ),
        )

        FireflyOverlay(modifier = Modifier.fillMaxSize(), particleCount = 18)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                GlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back_to_forest),
                    testTag = "post_office_back_button",
                    onClick = onBackToForest,
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GlassNavy,
                    border = BorderStroke(1.dp, GoldBorder),
                ) {
                    Text(
                        text = activeForest?.title ?: "희망의 숲 우체국",
                        style = MaterialTheme.typography.titleMedium,
                        color = StarlightGold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    )
                }

                GlassIconButton(
                    icon = Icons.Outlined.GroupAdd,
                    contentDescription = stringResource(R.string.action_invite_friend),
                    testTag = "post_office_invite_button",
                    onClick = onOpenInviteDialog,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Hero glowing envelope when friend's letter arrived!
            if (nextUnread != null) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = GlassNavy.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, StarlightGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenLetter(nextUnread) }
                        .testTag("unread_envelope_hero"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        GlowingEnvelopeBadge(
                            size = 112.dp,
                            stampStyle = nextUnread.parsedStamp,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF3E2D52),
                            border = BorderStroke(1.dp, StarlightGold.copy(alpha = 0.6f)),
                        ) {
                            Text(
                                text = stringResource(R.string.letter_arrived_badge),
                                style = MaterialTheme.typography.labelLarge,
                                color = StarlightGold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${nextUnread.senderName}님의 따뜻한 마음이 도착했어요.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LetterCream,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            } else if (activeForest != null && !activeForest.hasPartner()) {
                // Waiting for invited friend card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = GlassNavy.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "아직 친구가 도착하지 않았어요",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarlightGold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "초대 코드 ${activeForest.inviteCode}를 친구에게 공유하면\n둘만의 편지 우체국이 완성돼요.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftLavenderMist,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onOpenInviteDialog,
                            border = BorderStroke(1.dp, StarlightGold),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(Icons.Outlined.GroupAdd, null, tint = StarlightGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_invite_friend),
                                color = StarlightGold,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            } else if (activeForest != null && !activeForest.welcomeNote.isNullOrBlank() && letters.isEmpty()) {
                // Creator left a welcome note right on the forest doc
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = GlassNavy.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onOpenLetter(
                                Letter(
                                    id = "welcome_${activeForest.inviteCode}",
                                    forestId = activeForest.inviteCode,
                                    senderUid = activeForest.ownerUid,
                                    senderName = activeForest.ownerName,
                                    recipientName = activeForest.myDisplayNameFor(currentUserId),
                                    body = activeForest.welcomeNote ?: "",
                                    stampStyle = "FLOWER",
                                    paperTone = "CREAM",
                                    doodleStyle = "FLOWER",
                                    memberUids = activeForest.memberUids,
                                    readByUids = activeForest.memberUids,
                                    createdAt = activeForest.createdAt,
                                    updatedAt = activeForest.updatedAt,
                                ),
                            )
                        },
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        GlowingEnvelopeBadge(size = 86.dp)
                        Text(
                            text = "${activeForest.ownerName}님이 남긴 환영 편지가 있어요!",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarlightGold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "눌러서 열어볼까?",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightBlue,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Primary action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        if (activeForest == null) onOpenInviteDialog() else onOpenWriteSheet()
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StarlightGold,
                        contentColor = MidnightNavy,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("write_letter_button"),
                ) {
                    Icon(Icons.Outlined.Create, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (activeForest == null) "숲 먼저 열기" else stringResource(R.string.action_write_letter),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                }

                OutlinedButton(
                    onClick = onBackToForest,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, DreamLavender.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = GlassNavy,
                        contentColor = LetterCream,
                    ),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("return_forest_button"),
                ) {
                    Text(text = "숲 탐험", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Letter Archive Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "우체통에 쌓인 마음 (${letters.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = LetterCream,
                )
                if (unreadLetters.isNotEmpty()) {
                    Text(
                        text = "새 편지 ${unreadLetters.size}통",
                        style = MaterialTheme.typography.labelMedium,
                        color = StarlightGold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (letters.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = GlassNavy.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, DreamLavender.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 32.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "✦",
                            style = MaterialTheme.typography.headlineMedium,
                            color = StarlightGold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.mailbox_empty_prompt),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftLavenderMist,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(letters, key = { it.id.ifBlank { "${it.senderUid}_${it.body.hashCode()}" } }) { letter ->
                        val isUnread = letter.isUnreadFor(currentUserId)
                        val isMine = letter.senderUid == currentUserId
                        val dateText = letter.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "방금 전"

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isUnread) Color(0xE633274A) else GlassNavy.copy(alpha = 0.88f),
                            border = BorderStroke(
                                width = if (isUnread) 1.5.dp else 1.dp,
                                color = if (isUnread) StarlightGold else DreamLavender.copy(alpha = 0.35f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenLetter(letter) }
                                .testTag("letter_item_${letter.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (isUnread) Icons.Outlined.MarkEmailUnread else Icons.Outlined.MarkEmailRead,
                                    contentDescription = null,
                                    tint = if (isUnread) StarlightGold else if (isMine) MoonlightBlue else DreamLavender,
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = if (isMine) "보낸 편지 · ${letter.recipientName}에게" else "${letter.senderName}님의 편지",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = LetterCream,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (isUnread) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MailboxRed,
                                            ) {
                                                Text(
                                                    text = "NEW",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = LetterCream,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = if (isUnread) "봉인을 열어 마음을 확인해 보세요." else letter.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftLavenderMist,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "$dateText · ${letter.parsedStamp.label} 봉인",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LanternAmber.copy(alpha = 0.85f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
