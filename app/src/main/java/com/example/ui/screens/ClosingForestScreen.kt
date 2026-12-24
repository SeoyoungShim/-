package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.FireflyOverlay
import com.example.ui.components.GlowingEnvelopeBadge
import com.example.ui.theme.GlassNavy
import com.example.ui.theme.LetterCream
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.StarlightGold

@Composable
fun ClosingForestScreen(
    onReturnToForest: () -> Unit,
) {
    BackHandler { onReturnToForest() }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_closing_forest_bg_1798107578965)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy),
    ) {
        AsyncImage(
            model = R.drawable.img_closing_forest_bg_1798107578965,
            contentDescription = stringResource(R.string.cd_closing_bg),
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
                            MidnightNavy.copy(alpha = 0.45f),
                            MidnightNavy.copy(alpha = 0.25f),
                            MidnightNavy.copy(alpha = 0.72f),
                        ),
                    ),
                ),
        )

        FireflyOverlay(
            modifier = Modifier.fillMaxSize(),
            particleCount = 28,
            includePetals = true,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            GlowingEnvelopeBadge(size = 104.dp, withSwirl = true)

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "${stringResource(R.string.closing_line_primary)} ♥",
                style = MaterialTheme.typography.headlineLarge,
                color = LetterCream,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.closing_line_secondary),
                style = MaterialTheme.typography.titleLarge,
                color = MoonlightBlue,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(38.dp))

            Button(
                onClick = onReturnToForest,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlassNavy.copy(alpha = 0.90f),
                    contentColor = LetterCream,
                ),
                border = BorderStroke(1.5.dp, StarlightGold.copy(alpha = 0.85f)),
                modifier = Modifier
                    .widthIn(min = 190.dp)
                    .height(54.dp)
                    .testTag("closing_confirm_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_confirm),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}
