package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.data.DoodleStyle
import com.example.data.Letter
import com.example.data.PaperTone
import com.example.ui.components.FireflyOverlay
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlowingEnvelopeBadge
import com.example.ui.theme.DreamLavender
import com.example.ui.theme.FlowerPink
import com.example.ui.theme.GlassNavy
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkSoft
import com.example.ui.theme.LetterCream
import com.example.ui.theme.LetterCreamWarm
import com.example.ui.theme.LetterHandwritingStyle
import com.example.ui.theme.LetterLavender
import com.example.ui.theme.LetterMoonlight
import com.example.ui.theme.LetterSignatureStyle
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.StarlightGold
import com.example.ui.theme.StarlightGoldDeep
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LetterRevealScreen(
    letter: Letter,
    onEnvelopeOpened: () -> Unit,
    onCloseToClosing: () -> Unit,
) {
    BackHandler { onCloseToClosing() }

    var isUnfolded by remember(letter.id) { mutableStateOf(false) }
    val paperScale by animateFloatAsState(
        targetValue = if (isUnfolded) 1f else 0.85f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "paper_scale",
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_closing_forest_bg_1798107578965)
    } else null

    val paperBg = when (letter.parsedPaper) {
        PaperTone.CREAM -> LetterCream
        PaperTone.LAVENDER -> LetterLavender
        PaperTone.MOONLIGHT -> LetterMoonlight
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy),
    ) {
        AsyncImage(
            model = R.drawable.img_closing_forest_bg_1798107578965,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MidnightNavy.copy(alpha = 0.62f)),
        )

        FireflyOverlay(
            modifier = Modifier.fillMaxSize(),
            particleCount = 30,
            includePetals = true,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                GlassIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_close),
                    testTag = "letter_close_top_button",
                    onClick = onCloseToClosing,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            AnimatedContent(
                targetState = isUnfolded,
                transitionSpec = {
                    (fadeIn(tween(420)) + scaleIn(tween(420), initialScale = 0.84f)) togetherWith fadeOut(tween(260))
                },
                label = "letter_unfold",
            ) { unfolded ->
                if (!unfolded) {
                    // Sealed Vintage Envelope Stage
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable {
                                isUnfolded = true
                                onEnvelopeOpened()
                            }
                            .padding(16.dp)
                            .testTag("tap_open_envelope"),
                    ) {
                        GlowingEnvelopeBadge(
                            size = 210.dp,
                            stampStyle = letter.parsedStamp,
                            withSwirl = true,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = GlassNavy.copy(alpha = 0.9f),
                            border = BorderStroke(1.2.dp, StarlightGold),
                        ) {
                            Text(
                                text = "밀랍 봉인을 눌러 편지를 열어보세요 ✦",
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightGold,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "보낸 친구: ${letter.senderName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LetterCream.copy(alpha = 0.9f),
                        )
                    }
                } else {
                    // Unfolded Storybook Cream Parchment Letter!
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = paperBg,
                        border = BorderStroke(1.5.dp, StarlightGoldDeep.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth()
                            .scale(paperScale)
                            .rotate(-1.2f)
                            .shadow(24.dp, RoundedCornerShape(18.dp), ambientColor = StarlightGold, spotColor = StarlightGold),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            // Subtle corner flowers & starlight decorations
                            LetterCornerDecor(
                                doodleStyle = letter.parsedDoodle,
                                modifier = Modifier.matchParentSize(),
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 28.dp, vertical = 30.dp),
                            ) {
                                Text(
                                    text = "${letter.recipientName}에게",
                                    style = LetterSignatureStyle,
                                    color = InkBrown,
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = letter.body,
                                    style = LetterHandwritingStyle,
                                    color = InkBrown,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                Spacer(modifier = Modifier.height(28.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(StarlightGoldDeep.copy(alpha = 0.35f)),
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "희망의 숲 · ${letter.parsedStamp.label} 봉인",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSoft,
                                    )
                                    Text(
                                        text = "- 너의 친구, ${letter.senderName} - ♥",
                                        style = LetterSignatureStyle,
                                        color = InkBrown,
                                        textAlign = TextAlign.End,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (isUnfolded) {
                Button(
                    onClick = onCloseToClosing,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LetterCreamWarm,
                        contentColor = InkBrown,
                    ),
                    border = BorderStroke(1.2.dp, StarlightGoldDeep),
                    modifier = Modifier
                        .widthIn(min = 180.dp)
                        .height(52.dp)
                        .testTag("close_letter_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun LetterCornerDecor(
    doodleStyle: DoodleStyle,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        // Subtle top-left blossoms
        val bl = listOf(Offset(28f, 34f), Offset(52f, 22f), Offset(22f, 62f))
        bl.forEachIndexed { idx, p ->
            drawCircle(
                color = if (idx % 2 == 0) FlowerPink.copy(alpha = 0.72f) else DreamLavender.copy(alpha = 0.75f),
                radius = if (idx == 0) 11f else 8f,
                center = p,
            )
            drawCircle(StarlightGold, 3.2f, p)
        }
        // Subtle bottom-left lavender sprigs
        for (i in 0 until 5) {
            val fx = 28f + i * 10f
            val fy = size.height - 22f - (i % 2) * 14f
            drawCircle(DreamLavender.copy(alpha = 0.55f), 7f, Offset(fx, fy))
            drawCircle(StarlightGold.copy(alpha = 0.75f), 2.5f, Offset(fx, fy))
        }
        // Golden tiny sparkles around edges
        listOf(
            Offset(size.width - 36f, 28f),
            Offset(size.width - 76f, 52f),
            Offset(36f, size.height - 72f),
        ).forEach { sp ->
            drawCircle(StarlightGold.copy(alpha = 0.7f), 4f, sp)
        }

        // Cute storybook doodle in upper right corner
        val dc = Offset(size.width - 54f, 68f)
        when (doodleStyle) {
            DoodleStyle.CAT -> {
                val stroke = Stroke(width = 2.6f, cap = StrokeCap.Round)
                drawCircle(InkSoft.copy(alpha = 0.55f), 19f, dc, style = stroke)
                // Ears
                drawPath(
                    Path().apply {
                        moveTo(dc.x - 16f, dc.y - 10f)
                        lineTo(dc.x - 19f, dc.y - 26f)
                        lineTo(dc.x - 5f, dc.y - 17f)
                    },
                    color = InkSoft.copy(alpha = 0.55f),
                    style = stroke,
                )
                drawPath(
                    Path().apply {
                        moveTo(dc.x + 16f, dc.y - 10f)
                        lineTo(dc.x + 19f, dc.y - 26f)
                        lineTo(dc.x + 5f, dc.y - 17f)
                    },
                    color = InkSoft.copy(alpha = 0.55f),
                    style = stroke,
                )
                // Happy eyes & smile
                drawCircle(InkSoft.copy(alpha = 0.65f), 2.2f, Offset(dc.x - 7f, dc.y - 2f))
                drawCircle(InkSoft.copy(alpha = 0.65f), 2.2f, Offset(dc.x + 7f, dc.y - 2f))
                drawArc(
                    color = InkSoft.copy(alpha = 0.65f),
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(dc.x - 6f, dc.y + 1f),
                    size = Size(12f, 8f),
                    style = Stroke(width = 2.2f, cap = StrokeCap.Round),
                )
            }
            DoodleStyle.STAR -> {
                val star = Path()
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) 20f else 9f
                    val a = -PI / 2.0 + i * PI / 5.0
                    val sx = dc.x + (cos(a) * r).toFloat()
                    val sy = dc.y + (sin(a) * r).toFloat()
                    if (i == 0) star.moveTo(sx, sy) else star.lineTo(sx, sy)
                }
                star.close()
                drawPath(star, color = StarlightGoldDeep.copy(alpha = 0.45f))
                drawPath(star, color = InkSoft.copy(alpha = 0.55f), style = Stroke(width = 2.2f))
            }
            DoodleStyle.FLOWER -> {
                for (i in 0 until 5) {
                    val a = i * (2 * PI / 5.0)
                    val px = dc.x + (cos(a) * 12f).toFloat()
                    val py = dc.y + (sin(a) * 12f).toFloat()
                    drawCircle(FlowerPink.copy(alpha = 0.65f), 8f, Offset(px, py))
                }
                drawCircle(StarlightGold, 6f, dc)
            }
            DoodleStyle.NONE -> Unit
        }
    }
}
