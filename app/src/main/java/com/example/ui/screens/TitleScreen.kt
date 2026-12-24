package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Forest
import com.example.ui.components.FireflyOverlay
import com.example.ui.components.GlassIconButton
import com.example.ui.theme.DreamLavender
import com.example.ui.theme.GlassNavy
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LetterCream
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.StarlightGold
import kotlin.math.roundToInt

@Composable
fun TitleScreen(
    activeForest: Forest?,
    hasUnreadLetter: Boolean,
    soundEnabled: Boolean,
    onEnterForest: () -> Unit,
    onOpenInvite: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleSound: () -> Unit,
    pendingInviteCode: String? = null,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_forest_title_bg_1798107579018)
    } else null

    val infinite = rememberInfiniteTransition(label = "title_anim")
    val floatY by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float_y",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy),
    ) {
        AsyncImage(
            model = R.drawable.img_forest_title_bg_1798107579018,
            contentDescription = stringResource(R.string.cd_forest_bg),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Atmospheric readability scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MidnightNavy.copy(alpha = 0.58f),
                            MidnightNavy.copy(alpha = 0.16f),
                            Color.Transparent,
                            MidnightNavy.copy(alpha = 0.72f),
                        ),
                    ),
                ),
        )

        FireflyOverlay(
            modifier = Modifier.fillMaxSize(),
            particleCount = 26,
            includePetals = true,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar with invite status pill & Settings/Sound controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = GlassNavy,
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier
                        .clickable { onOpenInvite() }
                        .testTag("forest_badge_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GroupAdd,
                            contentDescription = null,
                            tint = StarlightGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                activeForest != null -> "${activeForest.title} · ${activeForest.inviteCode}"
                                !pendingInviteCode.isNullOrBlank() -> "초대장 · $pendingInviteCode"
                                else -> "친구 초대 / 입장"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = LetterCream,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassIconButton(
                        icon = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        testTag = "settings_button",
                        onClick = onOpenSettings,
                    )
                    GlassIconButton(
                        icon = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = stringResource(R.string.cd_sound),
                        testTag = "sound_toggle_button",
                        onClick = onToggleSound,
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Glowing envelope line emblem
            Canvas(
                modifier = Modifier
                    .size(48.dp)
                    .offset(y = floatY.dp * 0.4f),
            ) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(StarlightGold.copy(alpha = 0.45f), Color.Transparent),
                    ),
                    radius = w * 0.65f,
                )
                drawRoundRect(
                    color = StarlightGold,
                    topLeft = Offset(w * 0.14f, h * 0.25f),
                    size = Size(w * 0.72f, h * 0.50f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 2.6.dp.toPx()),
                )
                val flap = Path().apply {
                    moveTo(w * 0.16f, h * 0.28f)
                    lineTo(w * 0.50f, h * 0.56f)
                    lineTo(w * 0.84f, h * 0.28f)
                }
                drawPath(flap, color = StarlightGold, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 46.sp,
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = StarlightGold.copy(alpha = 0.65f),
                        offset = Offset(0f, 0f),
                        blurRadius = 28f,
                    ),
                ),
                color = LetterCream,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(R.string.brand_english),
                style = MaterialTheme.typography.labelMedium,
                color = StarlightGold.copy(alpha = 0.9f),
                letterSpacing = 4.sp,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.brand_slogan),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium,
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = MidnightNavy.copy(alpha = 0.95f),
                        offset = Offset(0f, 2f),
                        blurRadius = 10f,
                    ),
                ),
                color = LetterCream,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(R.string.brand_sub_slogan),
                style = MaterialTheme.typography.bodySmall.copy(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = MidnightNavy.copy(alpha = 0.95f),
                        offset = Offset(0f, 2f),
                        blurRadius = 8f,
                    ),
                ),
                color = MoonlightBlue.copy(alpha = 0.92f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp),
            )

            Spacer(modifier = Modifier.weight(1f))

            // Wooden signpost welcome plaque
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.Bottom,
            ) {
                Surface(
                    shape = RoundedCornerShape(
                        topStart = 12.dp,
                        topEnd = 22.dp,
                        bottomEnd = 22.dp,
                        bottomStart = 12.dp,
                    ),
                    color = Color(0xD945303A),
                    border = BorderStroke(1.5.dp, Color(0xB8A88978)),
                ) {
                    Text(
                        text = "${stringResource(R.string.welcome_title)} ♥",
                        style = MaterialTheme.typography.labelLarge,
                        color = LetterCream,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }

            // Standing explorer character overlooking the cottage path
            Box(
                modifier = Modifier
                    .height(108.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                ExplorerBackSilhouette(
                    modifier = Modifier
                        .size(96.dp)
                        .offset(y = (floatY * 0.25f).roundToInt().dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (hasUnreadLetter) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xE63B2D52),
                    border = BorderStroke(1.dp, StarlightGold),
                    modifier = Modifier.padding(bottom = 10.dp),
                ) {
                    Text(
                        text = "✦ 우체통에 친구의 편지가 도착해 있어요!",
                        style = MaterialTheme.typography.labelMedium,
                        color = StarlightGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            } else if (!pendingInviteCode.isNullOrBlank() && activeForest == null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xE63B2D52),
                    border = BorderStroke(1.dp, StarlightGold),
                    modifier = Modifier.padding(bottom = 10.dp),
                ) {
                    Text(
                        text = "✦ 초대장 도착 ($pendingInviteCode) · 바로 숲속을 탐험해 보세요!",
                        style = MaterialTheme.typography.labelMedium,
                        color = StarlightGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }

            // Primary entry CTA matching reference pill
            Button(
                onClick = onEnterForest,
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlassNavy.copy(alpha = 0.90f),
                    contentColor = LetterCream,
                ),
                border = BorderStroke(1.5.dp, StarlightGold.copy(alpha = 0.8f)),
                modifier = Modifier
                    .widthIn(min = 240.dp, max = 320.dp)
                    .fillMaxWidth(0.78f)
                    .height(56.dp)
                    .shadow(16.dp, RoundedCornerShape(30.dp), ambientColor = StarlightGold, spotColor = StarlightGold)
                    .testTag("enter_forest_button"),
            ) {
                Text(
                    text = stringResource(R.string.enter_forest_cta),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = StarlightGold,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun ExplorerBackSilhouette(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val baseY = size.height * 0.94f

        // Ground shadow
        drawOval(
            color = Color(0x660B0C1A),
            topLeft = Offset(cx - size.width * 0.24f, baseY - size.height * 0.05f),
            size = Size(size.width * 0.48f, size.height * 0.10f),
        )

        // Boots
        drawRoundRect(
            color = Color(0xFF47332F),
            topLeft = Offset(cx - size.width * 0.13f, baseY - size.height * 0.12f),
            size = Size(size.width * 0.10f, size.height * 0.10f),
            cornerRadius = CornerRadius(10f, 10f),
        )
        drawRoundRect(
            color = Color(0xFF47332F),
            topLeft = Offset(cx + size.width * 0.03f, baseY - size.height * 0.12f),
            size = Size(size.width * 0.10f, size.height * 0.10f),
            cornerRadius = CornerRadius(10f, 10f),
        )

        // Cozy cream coat
        val coat = Path().apply {
            moveTo(cx - size.width * 0.16f, baseY - size.height * 0.45f)
            lineTo(cx + size.width * 0.16f, baseY - size.height * 0.45f)
            lineTo(cx + size.width * 0.24f, baseY - size.height * 0.10f)
            lineTo(cx - size.width * 0.24f, baseY - size.height * 0.10f)
            close()
        }
        drawPath(coat, color = LetterCream)
        drawPath(coat, color = DreamLavender.copy(alpha = 0.55f), style = Stroke(width = 1.5.dp.toPx()))

        // Leather crossbody satchel
        drawLine(
            color = Color(0xFF6B422E),
            start = Offset(cx - size.width * 0.13f, baseY - size.height * 0.44f),
            end = Offset(cx + size.width * 0.16f, baseY - size.height * 0.22f),
            strokeWidth = 3.dp.toPx(),
        )
        drawRoundRect(
            color = Color(0xFF7D4E35),
            topLeft = Offset(cx + size.width * 0.04f, baseY - size.height * 0.28f),
            size = Size(size.width * 0.17f, size.height * 0.14f),
            cornerRadius = CornerRadius(8f, 8f),
        )

        // Long wavy dark brown hair
        val hair = Path().apply {
            moveTo(cx, baseY - size.height * 0.85f)
            cubicTo(
                cx + size.width * 0.28f, baseY - size.height * 0.85f,
                cx + size.width * 0.28f, baseY - size.height * 0.46f,
                cx + size.width * 0.22f, baseY - size.height * 0.34f,
            )
            cubicTo(
                cx + size.width * 0.12f, baseY - size.height * 0.28f,
                cx - size.width * 0.12f, baseY - size.height * 0.28f,
                cx - size.width * 0.22f, baseY - size.height * 0.34f,
            )
            cubicTo(
                cx - size.width * 0.28f, baseY - size.height * 0.46f,
                cx - size.width * 0.28f, baseY - size.height * 0.85f,
                cx, baseY - size.height * 0.85f,
            )
            close()
        }
        drawPath(hair, color = Color(0xFF33262A))
        drawCircle(
            color = StarlightGold.copy(alpha = 0.25f),
            radius = size.width * 0.20f,
            center = Offset(cx, baseY - size.height * 0.72f),
        )
        // Cute little moon hairpin
        drawCircle(
            color = StarlightGold,
            radius = size.width * 0.032f,
            center = Offset(cx + size.width * 0.12f, baseY - size.height * 0.66f),
        )
    }
}
