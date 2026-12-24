package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.StampStyle
import com.example.ui.theme.DreamLavender
import com.example.ui.theme.FlowerPink
import com.example.ui.theme.GlassNavy
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LetterCream
import com.example.ui.theme.LetterCreamWarm
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.StarlightGold
import com.example.ui.theme.StarlightGoldDeep
import com.example.ui.theme.WaxCrimson
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private data class FireflySeed(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float,
    val isPetal: Boolean = false,
)

@Composable
fun FireflyOverlay(
    modifier: Modifier = Modifier,
    particleCount: Int = 22,
    includePetals: Boolean = false,
) {
    val seeds = remember(particleCount, includePetals) {
        List(particleCount) { i ->
            val h1 = ((i * 73 + 17) % 97) / 97f
            val h2 = ((i * 41 + 29) % 89) / 89f
            val h3 = ((i * 19 + 7) % 13) / 13f
            FireflySeed(
                x = h1,
                y = h2,
                radius = 2.2f + h3 * 3.8f,
                speed = 0.6f + (i % 5) * 0.22f,
                phase = i * 1.37f,
                isPetal = includePetals && i % 4 == 0,
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "fireflies")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "firefly_phase",
    )

    Canvas(modifier = modifier) {
        for (s in seeds) {
            val driftX = sin(time * s.speed + s.phase) * 26f
            val driftY = cos(time * s.speed * 0.8f + s.phase) * 22f
            val cx = (s.x * size.width + driftX).coerceIn(0f, size.width)
            val cy = (s.y * size.height + driftY).coerceIn(0f, size.height)
            val pulse = 0.35f + 0.65f * ((sin(time * (1.8f + s.speed) + s.phase) + 1f) / 2f)

            if (s.isPetal) {
                rotate(degrees = (time * 35f + s.phase * 40f), pivot = Offset(cx, cy)) {
                    drawOval(
                        color = FlowerPink.copy(alpha = 0.35f + pulse * 0.4f),
                        topLeft = Offset(cx - s.radius * 1.6f, cy - s.radius * 0.8f),
                        size = Size(s.radius * 3.2f, s.radius * 1.6f),
                    )
                }
            } else {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            StarlightGold.copy(alpha = 0.72f * pulse),
                            StarlightGold.copy(alpha = 0.16f * pulse),
                            Color.Transparent,
                        ),
                        center = Offset(cx, cy),
                        radius = s.radius * 4.5f,
                    ),
                    radius = s.radius * 4.5f,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = LetterCream.copy(alpha = 0.9f * pulse),
                    radius = s.radius * 0.85f,
                    center = Offset(cx, cy),
                )
            }
        }
    }
}

@Composable
fun GlowingEnvelopeBadge(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    stampStyle: StampStyle = StampStyle.STAR,
    withSwirl: Boolean = true,
) {
    val transition = rememberInfiniteTransition(label = "envelope_glow")
    val bob by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "envelope_bob",
    )
    val glow by transition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "envelope_pulse",
    )

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "빛나는 편지 봉투" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f + bob)

            // Warm outer aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        StarlightGold.copy(alpha = 0.55f * glow),
                        DreamLavender.copy(alpha = 0.16f * glow),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = w * 0.55f,
                ),
                radius = w * 0.55f,
                center = center,
            )

            if (withSwirl) {
                rotate(degrees = -12f, pivot = center) {
                    drawOval(
                        color = StarlightGold.copy(alpha = 0.6f * glow),
                        topLeft = Offset(center.x - w * 0.45f, center.y - h * 0.22f),
                        size = Size(w * 0.90f, h * 0.44f),
                        style = Stroke(width = w * 0.025f, cap = StrokeCap.Round),
                    )
                }
            }

            // Envelope body
            val envW = w * 0.62f
            val envH = envW * 0.68f
            val envLeft = center.x - envW / 2f
            val envTop = center.y - envH / 2f

            rotate(degrees = -4f, pivot = center) {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(LetterCream, LetterCreamWarm),
                        start = Offset(envLeft, envTop),
                        end = Offset(envLeft + envW, envTop + envH),
                    ),
                    topLeft = Offset(envLeft, envTop),
                    size = Size(envW, envH),
                    cornerRadius = CornerRadius(envW * 0.09f, envW * 0.09f),
                )
                drawRoundRect(
                    color = StarlightGoldDeep.copy(alpha = 0.65f),
                    topLeft = Offset(envLeft, envTop),
                    size = Size(envW, envH),
                    cornerRadius = CornerRadius(envW * 0.09f, envW * 0.09f),
                    style = Stroke(width = w * 0.02f),
                )

                // Flap lines
                val flapPath = Path().apply {
                    moveTo(envLeft + envW * 0.04f, envTop + envH * 0.06f)
                    lineTo(center.x, envTop + envH * 0.56f)
                    lineTo(envLeft + envW * 0.96f, envTop + envH * 0.06f)
                }
                drawPath(
                    path = flapPath,
                    color = StarlightGoldDeep.copy(alpha = 0.7f),
                    style = Stroke(width = w * 0.022f, cap = StrokeCap.Round),
                )

                // Wax seal
                val sealCenter = Offset(center.x, envTop + envH * 0.56f)
                val sealRadius = envW * 0.145f
                drawCircle(
                    color = Color(0xFF7D2222),
                    radius = sealRadius * 1.12f,
                    center = sealCenter,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFD95858), WaxCrimson),
                        center = Offset(sealCenter.x - sealRadius * 0.25f, sealCenter.y - sealRadius * 0.25f),
                        radius = sealRadius * 1.2f,
                    ),
                    radius = sealRadius,
                    center = sealCenter,
                )

                val emblemColor = StarlightGold
                when (stampStyle) {
                    StampStyle.STAR -> {
                        val star = Path()
                        for (i in 0 until 10) {
                            val r = if (i % 2 == 0) sealRadius * 0.58f else sealRadius * 0.26f
                            val angle = -PI / 2.0 + i * PI / 5.0
                            val sx = sealCenter.x + (cos(angle) * r).toFloat()
                            val sy = sealCenter.y + (sin(angle) * r).toFloat()
                            if (i == 0) star.moveTo(sx, sy) else star.lineTo(sx, sy)
                        }
                        star.close()
                        drawPath(star, color = emblemColor)
                    }
                    StampStyle.HEART -> {
                        drawCircle(emblemColor, sealRadius * 0.26f, Offset(sealCenter.x - sealRadius * 0.2f, sealCenter.y - sealRadius * 0.12f))
                        drawCircle(emblemColor, sealRadius * 0.26f, Offset(sealCenter.x + sealRadius * 0.2f, sealCenter.y - sealRadius * 0.12f))
                        val hp = Path().apply {
                            moveTo(sealCenter.x - sealRadius * 0.43f, sealCenter.y - sealRadius * 0.02f)
                            lineTo(sealCenter.x, sealCenter.y + sealRadius * 0.46f)
                            lineTo(sealCenter.x + sealRadius * 0.43f, sealCenter.y - sealRadius * 0.02f)
                            close()
                        }
                        drawPath(hp, color = emblemColor)
                    }
                    StampStyle.MOON -> {
                        drawCircle(emblemColor, sealRadius * 0.45f, sealCenter)
                        drawCircle(WaxCrimson, sealRadius * 0.36f, Offset(sealCenter.x + sealRadius * 0.18f, sealCenter.y - sealRadius * 0.1f))
                    }
                    StampStyle.FLOWER -> {
                        for (i in 0 until 5) {
                            val angle = i * (2 * PI / 5.0)
                            val px = sealCenter.x + (cos(angle) * sealRadius * 0.30f).toFloat()
                            val py = sealCenter.y + (sin(angle) * sealRadius * 0.30f).toFloat()
                            drawCircle(emblemColor, sealRadius * 0.20f, Offset(px, py))
                        }
                        drawCircle(LetterCream, sealRadius * 0.16f, sealCenter)
                    }
                }
            }
        }
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LetterCream,
) {
    Surface(
        shape = CircleShape,
        color = GlassNavy,
        border = BorderStroke(1.dp, DreamLavender.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .testTag(testTag),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
fun ExplorerDialogueBubble(
    text: String,
    modifier: Modifier = Modifier,
    speakerName: String? = null,
    visible: Boolean = true,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_explorer_avatar_1798107579108)
    } else null

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240)),
        exit = fadeOut(tween(200)),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.widthIn(max = 310.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MidnightNavy)
                    .border(2.dp, StarlightGold.copy(alpha = 0.85f), CircleShape),
            ) {
                AsyncImage(
                    model = R.drawable.img_explorer_avatar_1798107579108,
                    contentDescription = stringResource(R.string.cd_avatar),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomEnd = 18.dp,
                    bottomStart = 6.dp,
                ),
                color = GlassNavy,
                border = BorderStroke(1.dp, GoldBorder),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    if (!speakerName.isNullOrBlank()) {
                        Text(
                            text = speakerName,
                            style = MaterialTheme.typography.labelSmall,
                            color = StarlightGold,
                        )
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LetterCream,
                    )
                }
            }
        }
    }
}

@Composable
fun VirtualJoystick(
    onDirectionChange: (dx: Float, dy: Float) -> Unit,
    modifier: Modifier = Modifier,
    outerSize: Dp = 120.dp,
    knobSize: Dp = 44.dp,
) {
    val density = LocalDensity.current
    val maxRadiusPx = with(density) { ((outerSize - knobSize) / 2f).toPx() }
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(outerSize)
            .clip(CircleShape)
            .background(GlassNavy.copy(alpha = 0.62f))
            .border(1.5.dp, LetterCream.copy(alpha = 0.5f), CircleShape)
            .pointerInput(maxRadiusPx) {
                detectDragGestures(
                    onDragStart = { start ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = start - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxRadiusPx && dist > 0f) {
                            delta * (maxRadiusPx / dist)
                        } else delta
                        knobOffset = clamped
                        onDirectionChange(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = change.position - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxRadiusPx && dist > 0f) {
                            delta * (maxRadiusPx / dist)
                        } else delta
                        knobOffset = clamped
                        onDirectionChange(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx)
                    },
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onDirectionChange(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onDirectionChange(0f, 0f)
                    },
                )
            }
            .testTag("virtual_joystick")
            .semantics { contentDescription = "캐릭터 이동 조이스틱" },
        contentAlignment = Alignment.Center,
    ) {
        // Directional chevron hints matching reference
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val d = size.width * 0.34f
            val arm = size.width * 0.055f
            val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            val tint = LetterCream.copy(alpha = 0.72f)
            // Up
            drawPath(
                Path().apply {
                    moveTo(c.x - arm, c.y - d + arm)
                    lineTo(c.x, c.y - d)
                    lineTo(c.x + arm, c.y - d + arm)
                },
                color = tint,
                style = stroke,
            )
            // Down
            drawPath(
                Path().apply {
                    moveTo(c.x - arm, c.y + d - arm)
                    lineTo(c.x, c.y + d)
                    lineTo(c.x + arm, c.y + d - arm)
                },
                color = tint,
                style = stroke,
            )
            // Left
            drawPath(
                Path().apply {
                    moveTo(c.x - d + arm, c.y - arm)
                    lineTo(c.x - d, c.y)
                    lineTo(c.x - d + arm, c.y + arm)
                },
                color = tint,
                style = stroke,
            )
            // Right
            drawPath(
                Path().apply {
                    moveTo(c.x + d - arm, c.y - arm)
                    lineTo(c.x + d, c.y)
                    lineTo(c.x + d - arm, c.y + arm)
                },
                color = tint,
                style = stroke,
            )
        }

        // Thumb knob
        Box(
            modifier = Modifier
                .size(knobSize)
                .align(Alignment.Center)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                StarlightGold.copy(alpha = 0.45f),
                                Color.Transparent,
                            ),
                        ),
                        radius = size.minDimension * 0.65f,
                    )
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        color = StarlightGold.copy(alpha = 0.25f),
                        shape = CircleShape,
                    )
                    .border(1.5.dp, StarlightGold.copy(alpha = 0.8f), CircleShape),
            )
        }
    }
    // Render moving indicator overlaid accurately
    if (knobOffset != Offset.Zero) {
        Box(modifier = Modifier) // keeps layout stable; see ForestWorldScreen for live offset knob
    }
}

@Composable
fun InteractiveJoystickPad(
    knobOffsetProvider: () -> Offset,
    onDirectionChange: (dx: Float, dy: Float) -> Unit,
    modifier: Modifier = Modifier,
    outerSize: Dp = 122.dp,
    knobSize: Dp = 46.dp,
) {
    val density = LocalDensity.current
    val maxRadiusPx = with(density) { ((outerSize - knobSize) / 2f).toPx() }
    val knobOff = knobOffsetProvider()

    Box(
        modifier = modifier
            .size(outerSize)
            .clip(CircleShape)
            .background(GlassNavy.copy(alpha = 0.66f))
            .border(1.5.dp, LetterCream.copy(alpha = 0.52f), CircleShape)
            .pointerInput(maxRadiusPx) {
                detectDragGestures(
                    onDragStart = { start ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = start - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxRadiusPx && dist > 0f) {
                            delta * (maxRadiusPx / dist)
                        } else delta
                        onDirectionChange(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = change.position - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxRadiusPx && dist > 0f) {
                            delta * (maxRadiusPx / dist)
                        } else delta
                        onDirectionChange(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx)
                    },
                    onDragEnd = { onDirectionChange(0f, 0f) },
                    onDragCancel = { onDirectionChange(0f, 0f) },
                )
            }
            .testTag("virtual_joystick")
            .semantics { contentDescription = "캐릭터 이동 조이스틱" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val d = size.width * 0.35f
            val arm = size.width * 0.055f
            val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            val tint = LetterCream.copy(alpha = 0.72f)
            drawPath(Path().apply { moveTo(c.x - arm, c.y - d + arm); lineTo(c.x, c.y - d); lineTo(c.x + arm, c.y - d + arm) }, tint, style = stroke)
            drawPath(Path().apply { moveTo(c.x - arm, c.y + d - arm); lineTo(c.x, c.y + d); lineTo(c.x + arm, c.y + d - arm) }, tint, style = stroke)
            drawPath(Path().apply { moveTo(c.x - d + arm, c.y - arm); lineTo(c.x - d, c.y); lineTo(c.x - d + arm, c.y + arm) }, tint, style = stroke)
            drawPath(Path().apply { moveTo(c.x + d - arm, c.y - arm); lineTo(c.x + d, c.y); lineTo(c.x + d - arm, c.y + arm) }, tint, style = stroke)
        }

        Box(
            modifier = Modifier
                .size(knobSize)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            StarlightGold.copy(alpha = 0.52f),
                            DreamLavender.copy(alpha = 0.28f),
                        ),
                    ),
                )
                .border(1.5.dp, StarlightGold.copy(alpha = 0.85f), CircleShape)
                .let { base ->
                    base.padding(0.dp)
                },
            contentAlignment = Alignment.Center,
        ) {
            // Subtle inner dot
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(StarlightGold.copy(alpha = 0.75f), CircleShape),
            )
        }

        // Offset visual thumb when dragging
        if (knobOff != Offset.Zero) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(
                    size.width / 2f + knobOff.x * maxRadiusPx,
                    size.height / 2f + knobOff.y * maxRadiusPx,
                )
                drawCircle(
                    color = StarlightGold.copy(alpha = 0.35f),
                    radius = knobSize.toPx() * 0.45f,
                    center = center,
                )
            }
        }
    }
}
