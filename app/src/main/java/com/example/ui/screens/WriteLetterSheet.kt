package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DoodleStyle
import com.example.data.PaperTone
import com.example.data.StampStyle
import com.example.ui.theme.DreamLavender
import com.example.ui.theme.InkBrown
import com.example.ui.theme.LetterCream
import com.example.ui.theme.LetterHandwritingStyle
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SoftLavenderMist
import com.example.ui.theme.StarlightGold
import com.example.ui.theme.TwilightPurpleDark

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WriteLetterSheet(
    defaultRecipient: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSend: (
        recipientName: String,
        body: String,
        stampStyle: StampStyle,
        paperTone: PaperTone,
        doodleStyle: DoodleStyle,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var recipient by remember(defaultRecipient) { mutableStateOf(defaultRecipient) }
    var body by remember { mutableStateOf("") }
    var stampStyle by remember { mutableStateOf(StampStyle.STAR) }
    var paperTone by remember { mutableStateOf(PaperTone.CREAM) }
    var doodleStyle by remember { mutableStateOf(DoodleStyle.CAT) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TwilightPurpleDark,
        contentColor = LetterCream,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 10.dp),
        ) {
            Text(
                text = "마음을 담은 편지 쓰기",
                style = MaterialTheme.typography.headlineMedium,
                color = StarlightGold,
            )
            Text(
                text = "친구에게 전하고 싶은 위로와 희망을 적어 보세요.",
                style = MaterialTheme.typography.bodySmall,
                color = SoftLavenderMist,
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = recipient,
                onValueChange = { if (it.length <= 40) recipient = it },
                label = { Text("받는 친구 이름") },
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
                    .testTag("recipient_name_input"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = body,
                onValueChange = { if (it.length <= 2000) body = it },
                label = { Text("따뜻한 편지 내용 (${body.length}/2000)") },
                textStyle = LetterHandwritingStyle.copy(color = InkBrown),
                minLines = 5,
                maxLines = 9,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = LetterCream,
                    unfocusedContainerColor = LetterCream,
                    focusedBorderColor = StarlightGold,
                    unfocusedBorderColor = DreamLavender.copy(alpha = 0.45f),
                    focusedLabelColor = StarlightGold,
                    unfocusedLabelColor = InkBrown.copy(alpha = 0.7f),
                    focusedTextColor = InkBrown,
                    unfocusedTextColor = InkBrown,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("letter_body_input"),
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text("밀랍 봉인", style = MaterialTheme.typography.labelLarge, color = StarlightGold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 6.dp),
            ) {
                StampStyle.entries.forEach { style ->
                    FilterChip(
                        selected = stampStyle == style,
                        onClick = { stampStyle = style },
                        label = { Text(style.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StarlightGold,
                            selectedLabelColor = MidnightNavy,
                            labelColor = LetterCream,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text("편지지 색감", style = MaterialTheme.typography.labelLarge, color = StarlightGold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 6.dp),
            ) {
                PaperTone.entries.forEach { tone ->
                    FilterChip(
                        selected = paperTone == tone,
                        onClick = { paperTone = tone },
                        label = { Text(tone.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StarlightGold,
                            selectedLabelColor = MidnightNavy,
                            labelColor = LetterCream,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text("작은 그림 장식", style = MaterialTheme.typography.labelLarge, color = StarlightGold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 6.dp),
            ) {
                DoodleStyle.entries.forEach { doodle ->
                    FilterChip(
                        selected = doodleStyle == doodle,
                        onClick = { doodleStyle = doodle },
                        label = { Text(doodle.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StarlightGold,
                            selectedLabelColor = MidnightNavy,
                            labelColor = LetterCream,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.height(48.dp),
                ) {
                    Text(stringResource(R.string.action_close), color = SoftLavenderMist)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSend(recipient, body, stampStyle, paperTone, doodleStyle)
                    },
                    enabled = !isBusy && body.trim().isNotEmpty(),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StarlightGold,
                        contentColor = MidnightNavy,
                    ),
                    border = BorderStroke(1.dp, StarlightGold),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("send_letter_button"),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = MidnightNavy,
                            strokeWidth = 2.dp,
                            modifier = Modifier.height(20.dp).width(20.dp),
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.action_send_letter),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
