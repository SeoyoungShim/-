package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ExplorerDialogueBubble
import com.example.ui.components.GlassIconButton
import com.example.ui.components.InteractiveJoystickPad
import com.example.ui.theme.DreamLavender
import com.example.ui.theme.FlowerPink
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenLight
import com.example.ui.theme.ForestShadow
import com.example.ui.theme.GlassNavy
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LanternAmber
import com.example.ui.theme.LetterCream
import com.example.ui.theme.MailboxRed
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.PondBlue
import com.example.ui.theme.StarlightGold
import com.example.ui.theme.TwilightPurple
import com.example.ui.theme.TwilightPurpleDark
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val WORLD_W = 1480f
private const val WORLD_H = 1040f

private data class ForestLandmark(
    val id: String,
    val title: String,
    val x: Float,
    val y: Float,
    val radius: Float,
    val dialogue: String,
    val isMailbox: Boolean = false,
    val isSecret: Boolean = false,
)

private val FOREST_LANDMARKS = listOf(
    ForestLandmark(
        id = "signpost",
        title = "이정표",
        x = 690f,
        y = 755f,
        radius = 85f,
        dialogue = "빛나는 발자국을 따라 다리를 건너면 우체국이 나와요!",
    ),
    ForestLandmark(
        id = "lavender_patch",
        title = "빛나는 라벤더 꽃밭",
        x = 390f,
        y = 665f,
        radius = 96f,
        dialogue = "은은한 라벤더 향기가 나요. 오늘 하루도 정말 수고 많았어요.",
        isSecret = true,
    ),
    ForestLandmark(
        id = "starlight_mushroom",
        title = "별빛 버섯",
        x = 1060f,
        y = 690f,
        radius = 88f,
        dialogue = "반짝이는 버섯을 발견했어요! 작은 행운이 찾아올 거예요.",
        isSecret = true,
    ),
    ForestLandmark(
        id = "bridge",
        title = "달빛 나무다리",
        x = 760f,
        y = 545f,
        radius = 105f,
        dialogue = "달빛이 연못에 별처럼 흔들려요. 우체국이 아주 가까워요!",
    ),
    ForestLandmark(
        id = "wish_tree",
        title = "추억의 소원나무",
        x = 340f,
        y = 355f,
        radius = 115f,
        dialogue = "나뭇가지마다 친구와의 소중한 추억이 별빛처럼 걸려 있어요.",
        isSecret = true,
    ),
    ForestLandmark(
        id = "firefly_grove",
        title = "숨겨진 반딧불이 동산",
        x = 1185f,
        y = 385f,
        radius = 100f,
        dialogue = "와…! 비밀의 반딧불이 동산을 찾았어요! 소원을 빌어볼까요?",
        isSecret = true,
    ),
    ForestLandmark(
        id = "mailbox",
        title = "편지 우체통",
        x = 875f,
        y = 310f,
        radius = 135f,
        dialogue = "우체국 앞에 도착했어요! 빨간 우체통이 따뜻하게 빛나네요.",
        isMailbox = true,
    ),
)

private data class FootstepDot(val x: Float, val y: Float, val alpha: Float)

@Composable
fun ForestWorldScreen(
    forestTitle: String,
    hasUnreadLetter: Boolean,
    discoveredIds: Set<String>,
    onDiscoverObject: (String) -> Unit,
    onOpenPostOffice: () -> Unit,
    onOpenMenu: () -> Unit,
    onBackToTitle: () -> Unit,
    onSparkleSound: () -> Unit,
) {
    BackHandler { onBackToTitle() }

    val focusRequester = remember { FocusRequester() }
    var playerX by remember { mutableFloatStateOf(720f) }
    var playerY by remember { mutableFloatStateOf(835f) }
    var facingX by remember { mutableFloatStateOf(0f) }
    var facingY by remember { mutableFloatStateOf(-1f) }
    var walkTime by remember { mutableFloatStateOf(0f) }
    var worldTime by remember { mutableFloatStateOf(0f) }
    var isMoving by remember { mutableStateOf(false) }

    // Input states (joystick + keyboard WASD / Arrows)
    var joyDx by remember { mutableFloatStateOf(0f) }
    var joyDy by remember { mutableFloatStateOf(0f) }
    var isRunning by remember { mutableStateOf(false) }
    var keysHeld by remember { mutableStateOf(setOf<Key>()) }

    var dialogueText by remember { mutableStateOf("어? 저기…! 희망의 숲 우체국이 보여요!") }
    var nearbyLandmark by remember { mutableStateOf<ForestLandmark?>(null) }
    var footstepTrail by remember { mutableStateOf(listOf<FootstepDot>()) }
    var lastFootstepDist by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }

    // Real-time 60fps exploration loop
    LaunchedEffect(Unit) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now
            worldTime += dt

            var dx = joyDx
            var dy = joyDy
            if (Key.W in keysHeld || Key.DirectionUp in keysHeld) dy -= 1f
            if (Key.S in keysHeld || Key.DirectionDown in keysHeld) dy += 1f
            if (Key.A in keysHeld || Key.DirectionLeft in keysHeld) dx -= 1f
            if (Key.D in keysHeld || Key.DirectionRight in keysHeld) dx += 1f

            val mag = hypot(dx, dy)
            val moving = mag > 0.12f
            isMoving = moving

            if (moving) {
                val nx = dx / mag.coerceAtLeast(1f)
                val ny = dy / mag.coerceAtLeast(1f)
                val sprint = isRunning || (Key.ShiftLeft in keysHeld) || (Key.ShiftRight in keysHeld)
                val speed = if (sprint) 295f else 195f
                val targetX = (playerX + nx * speed * dt).coerceIn(135f, WORLD_W - 135f)
                val targetY = (playerY + ny * speed * dt).coerceIn(255f, WORLD_H - 95f)

                // Pond collision except across the arched wooden bridge (x in 695..835)
                val inPondY = targetY in 495f..600f
                val onBridge = targetX in 690f..840f
                val blockedByPond = inPondY && !onBridge && (targetX in 430f..1060f)

                val prevX = playerX
                val prevY = playerY
                if (!blockedByPond) {
                    playerX = targetX
                    playerY = targetY
                } else {
                    // Allow sliding horizontally along pond bank
                    playerX = targetX
                }

                facingX = nx
                facingY = ny
                walkTime += dt * if (sprint) 13f else 9f

                val stepMoved = hypot(playerX - prevX, playerY - prevY)
                lastFootstepDist += stepMoved
                if (lastFootstepDist >= 34f) {
                    lastFootstepDist = 0f
                    val nextTrail = (footstepTrail + FootstepDot(playerX, playerY + 18f, 0.9f))
                        .takeLast(14)
                    footstepTrail = nextTrail
                }
            }

            // Fade player's sparkly footstep trail
            if (footstepTrail.isNotEmpty()) {
                footstepTrail = footstepTrail.mapNotNull {
                    val na = it.alpha - dt * 0.42f
                    if (na > 0.05f) it.copy(alpha = na) else null
                }
            }

            // Proximity check for landmarks
            var closest: ForestLandmark? = null
            var closestDist = Float.MAX_VALUE
            for (lm in FOREST_LANDMARKS) {
                val dist = hypot(playerX - lm.x, playerY - lm.y)
                if (dist <= lm.radius && dist < closestDist) {
                    closest = lm
                    closestDist = dist
                }
            }
            if (closest != null && closest.id != nearbyLandmark?.id) {
                dialogueText = if (closest.isMailbox && hasUnreadLetter) {
                    "누군가 너에게 마음을 보냈어. 편지를 열어볼까?"
                } else {
                    closest.dialogue
                }
                if (closest.isSecret && closest.id !in discoveredIds) {
                    onDiscoverObject(closest.id)
                    onSparkleSound()
                }
            }
            nearbyLandmark = closest
        }
    }

    val secretTotal = FOREST_LANDMARKS.count { it.isSecret }
    val secretFound = discoveredIds.count { id -> FOREST_LANDMARKS.any { it.id == id && it.isSecret } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                val isDown = event.type == KeyEventType.KeyDown
                val isUp = event.type == KeyEventType.KeyUp
                when (event.key) {
                    Key.W, Key.A, Key.S, Key.D,
                    Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight,
                    Key.ShiftLeft, Key.ShiftRight,
                    -> {
                        if (isDown) keysHeld = keysHeld + event.key
                        if (isUp) keysHeld = keysHeld - event.key
                        true
                    }
                    Key.E, Key.Enter, Key.Spacebar -> {
                        if (isDown) {
                            val lm = nearbyLandmark
                            if (lm?.isMailbox == true) {
                                onOpenPostOffice()
                                true
                            } else if (lm != null) {
                                dialogueText = lm.dialogue
                                onSparkleSound()
                                true
                            } else false
                        } else false
                    }
                    else -> false
                }
            },
    ) {
        // 2D Interactive Forest Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val viewW = size.width
            val viewH = size.height

            val camX = (playerX - viewW / 2f).coerceIn(0f, (WORLD_W - viewW).coerceAtLeast(0f))
            val camY = (playerY - viewH / 2f).coerceIn(0f, (WORLD_H - viewH).coerceAtLeast(0f))

            // Sky backdrop
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(MidnightNavy, TwilightPurpleDark, ForestShadow),
                ),
            )

            translate(left = -camX, top = -camY) {
                drawForestWorld(
                    worldTime = worldTime,
                    walkTime = walkTime,
                    isMoving = isMoving,
                    playerX = playerX,
                    playerY = playerY,
                    facingX = facingX,
                    facingY = facingY,
                    hasUnreadLetter = hasUnreadLetter,
                    discoveredIds = discoveredIds,
                    footstepTrail = footstepTrail,
                )
            }
        }

        // Top HUD overlay
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                ExplorerDialogueBubble(
                    text = dialogueText,
                    modifier = Modifier.weight(1f, fill = false),
                )

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GlassNavy,
                        border = BorderStroke(1.dp, GoldBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = forestTitle,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = StarlightGold,
                            )
                            Text(
                                text = "비밀 $secretFound/$secretTotal",
                                style = MaterialTheme.typography.labelSmall,
                                color = MoonlightBlue,
                            )
                        }
                    }

                    GlassIconButton(
                        icon = Icons.Rounded.Pause,
                        contentDescription = stringResource(R.string.cd_pause),
                        testTag = "pause_menu_button",
                        onClick = onOpenMenu,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Contextual interaction prompt near Mailbox or Forest Secrets
            AnimatedVisibility(
                visible = nearbyLandmark != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 14.dp),
            ) {
                nearbyLandmark?.let { lm ->
                    if (lm.isMailbox) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = GlassNavy.copy(alpha = 0.94f),
                            border = BorderStroke(1.5.dp, StarlightGold),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.MailOutline,
                                        contentDescription = null,
                                        tint = StarlightGold,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (hasUnreadLetter) {
                                            stringResource(R.string.mailbox_prompt)
                                        } else {
                                            "우체국에 도착했어요!"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LetterCream,
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = onOpenPostOffice,
                                    shape = RoundedCornerShape(22.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = StarlightGold,
                                        contentColor = MidnightNavy,
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("open_mailbox_button"),
                                ) {
                                    Text(
                                        text = if (hasUnreadLetter) {
                                            stringResource(R.string.mailbox_open_cta)
                                        } else {
                                            "우체통 살펴보기"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = GlassNavy,
                            border = BorderStroke(1.dp, DreamLavender.copy(alpha = 0.6f)),
                            modifier = Modifier.clickable {
                                dialogueText = lm.dialogue
                                onSparkleSound()
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = StarlightGold,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = lm.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LetterCream,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Game Controls: Mobile Joystick (Left) + Run Button (Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                InteractiveJoystickPad(
                    knobOffsetProvider = { Offset(joyDx, joyDy) },
                    onDirectionChange = { dx, dy ->
                        joyDx = dx
                        joyDy = dy
                    },
                )

                // Quick mailbox shortcut hint chip when far away so mobile users know goal exists
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (hasUnreadLetter && nearbyLandmark?.isMailbox != true) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = GlassNavy,
                            border = BorderStroke(1.dp, StarlightGold.copy(alpha = 0.7f)),
                        ) {
                            Text(
                                text = "✦ 발자국을 따라 우체국으로",
                                style = MaterialTheme.typography.labelSmall,
                                color = StarlightGold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }

                    // Run hold button matching reference icon
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(if (isRunning) StarlightGold.copy(alpha = 0.3f) else GlassNavy.copy(alpha = 0.72f))
                            .border(
                                width = 1.5.dp,
                                color = if (isRunning) StarlightGold else LetterCream.copy(alpha = 0.65f),
                                shape = CircleShape,
                            )
                            .pointerInput(Unit) {
                                while (true) {
                                    awaitPointerEventScope {
                                        awaitFirstDown(requireUnconsumed = false)
                                        isRunning = true
                                        waitForUpOrCancellation()
                                        isRunning = false
                                    }
                                }
                            }
                            .testTag("run_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                            contentDescription = stringResource(R.string.cd_run),
                            tint = if (isRunning) StarlightGold else LetterCream,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawForestWorld(
    worldTime: Float,
    walkTime: Float,
    isMoving: Boolean,
    playerX: Float,
    playerY: Float,
    facingX: Float,
    facingY: Float,
    hasUnreadLetter: Boolean,
    discoveredIds: Set<String>,
    footstepTrail: List<FootstepDot>,
) {
    // 1. Night sky & twinkling stars upper band
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(MidnightNavy, TwilightPurple, Color(0xFF1F3834), ForestShadow),
            startY = 0f,
            endY = WORLD_H,
        ),
        size = Size(WORLD_W, WORLD_H),
    )

    // Full Moon in starry upper sky
    val moonCenter = Offset(WORLD_W * 0.76f, 105f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(MoonlightBlue.copy(alpha = 0.38f), Color.Transparent),
            center = moonCenter,
            radius = 155f,
        ),
        radius = 155f,
        center = moonCenter,
    )
    drawCircle(color = MoonlightBlue, radius = 46f, center = moonCenter)
    drawCircle(color = LetterCream, radius = 40f, center = moonCenter)

    // Distant castle silhouette
    val castleColor = Color(0xFF28264A)
    drawRect(castleColor, Offset(460f, 130f), Size(70f, 95f))
    drawPath(Path().apply { moveTo(455f, 132f); lineTo(495f, 75f); lineTo(535f, 132f); close() }, castleColor)
    drawRect(castleColor, Offset(525f, 152f), Size(44f, 75f))
    drawPath(Path().apply { moveTo(520f, 154f); lineTo(547f, 106f); lineTo(574f, 154f); close() }, castleColor)
    drawRect(castleColor, Offset(425f, 158f), Size(38f, 70f))
    drawPath(Path().apply { moveTo(420f, 160f); lineTo(444f, 114f); lineTo(468f, 160f); close() }, castleColor)

    // Twinkling stars
    for (i in 0 until 48) {
        val sx = ((i * 197 + 43) % WORLD_W.toInt()).toFloat()
        val sy = ((i * 71 + 19) % 210).toFloat()
        val twinkle = 0.35f + 0.65f * ((sin(worldTime * (1.5f + (i % 4) * 0.5f) + i) + 1f) / 2f)
        drawCircle(
            color = if (i % 3 == 0) StarlightGold.copy(alpha = twinkle) else MoonlightBlue.copy(alpha = twinkle),
            radius = if (i % 5 == 0) 3.4f else 2f,
            center = Offset(sx, sy),
        )
    }

    // 2. Soft meadow rolling ground
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF203835), ForestGreen, Color(0xFF193228)),
            startY = 230f,
            endY = WORLD_H,
        ),
        topLeft = Offset(0f, 230f),
        size = Size(WORLD_W, WORLD_H - 230f),
    )

    // 3. Winding moonlit stone path from meadow to Post Office
    val pathShape = Path().apply {
        moveTo(645f, WORLD_H)
        cubicTo(655f, 845f, 700f, 675f, 710f, 540f)
        cubicTo(715f, 445f, 765f, 385f, 785f, 285f)
        lineTo(905f, 285f)
        cubicTo(885f, 395f, 825f, 460f, 820f, 540f)
        cubicTo(815f, 695f, 775f, 860f, 795f, WORLD_H)
        close()
    }
    drawPath(pathShape, color = Color(0xFF3E3B56))

    // Stepping stones along path
    val stonePositions = listOf(
        Offset(715f, 955f), Offset(722f, 895f), Offset(726f, 835f), Offset(736f, 775f),
        Offset(748f, 715f), Offset(755f, 650f), Offset(765f, 470f), Offset(785f, 415f),
        Offset(805f, 360f), Offset(825f, 315f),
    )
    stonePositions.forEachIndexed { idx, pos ->
        drawOval(
            color = if (idx % 2 == 0) Color(0xFF6B6588) else Color(0xFF5D577A),
            topLeft = Offset(pos.x - 32f, pos.y - 16f),
            size = Size(64f, 32f),
        )
    }

    // 4. Shimmering Pond + Lotus Flowers + Wooden Arched Bridge
    drawOval(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF1E375C), PondBlue, Color(0xFF284870), Color(0xFF1E375C)),
            startX = 410f,
            endX = 1080f,
        ),
        topLeft = Offset(410f, 495f),
        size = Size(670f, 108f),
    )
    // Moonlight ripple lines
    for (r in 0 until 6) {
        val rx = 470f + r * 95f + sin(worldTime * 1.4f + r) * 14f
        val ry = 532f + (r % 2) * 24f
        drawLine(
            color = MoonlightBlue.copy(alpha = 0.35f),
            start = Offset(rx - 22f, ry),
            end = Offset(rx + 22f, ry),
            strokeWidth = 3f,
            cap = StrokeCap.Round,
        )
    }
    // Cute pond lotuses
    listOf(Offset(535f, 540f), Offset(620f, 565f), Offset(935f, 548f), Offset(1005f, 526f)).forEach { lp ->
        drawOval(Color(0xFF3A7355), Offset(lp.x - 16f, lp.y - 8f), Size(32f, 16f))
        drawCircle(FlowerPink, 7f, Offset(lp.x, lp.y - 3f))
        drawCircle(StarlightGold, 2.5f, Offset(lp.x, lp.y - 3f))
    }

    // Arched Wooden Bridge
    drawRoundRect(
        color = Color(0xFF5D3E32),
        topLeft = Offset(695f, 488f),
        size = Size(140f, 122f),
        cornerRadius = CornerRadius(14f, 14f),
    )
    for (plank in 0 until 9) {
        val py = 496f + plank * 13f
        drawLine(Color(0xFF3D2720), Offset(698f, py), Offset(832f, py), strokeWidth = 2.2f)
    }
    // Bridge railings + posts
    drawRect(Color(0xFF7D5747), Offset(691f, 482f), Size(10f, 134f))
    drawRect(Color(0xFF7D5747), Offset(829f, 482f), Size(10f, 134f))
    drawCircle(StarlightGold.copy(alpha = 0.8f), 6f, Offset(696f, 484f))
    drawCircle(StarlightGold.copy(alpha = 0.8f), 6f, Offset(834f, 484f))

    // 5. Glowing guiding footsteps leading toward the Wooden Post Office!
    val guideSteps = listOf(
        Offset(718f, 795f), Offset(742f, 742f), Offset(730f, 685f), Offset(758f, 628f),
        Offset(762f, 558f), Offset(785f, 462f), Offset(812f, 405f), Offset(842f, 355f),
    )
    guideSteps.forEachIndexed { i, p ->
        val pulse = 0.25f + 0.75f * ((sin(worldTime * 3.0f - i * 0.7f) + 1f) / 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(StarlightGold.copy(alpha = 0.55f * pulse), Color.Transparent),
                center = p,
                radius = 28f,
            ),
            radius = 28f,
            center = p,
        )
        drawOval(
            color = StarlightGold.copy(alpha = 0.85f * pulse),
            topLeft = Offset(p.x - 6f, p.y - 9f),
            size = Size(12f, 18f),
        )
    }

    // 6. Player dynamic sparkle trail
    for (dot in footstepTrail) {
        drawCircle(
            color = StarlightGold.copy(alpha = dot.alpha * 0.65f),
            radius = 7f,
            center = Offset(dot.x, dot.y),
        )
    }

    // 7. Decorative Forest Trees around borders & clearings
    val trees = listOf(
        Offset(180f, 310f), Offset(165f, 520f), Offset(185f, 760f), Offset(260f, 900f),
        Offset(1290f, 290f), Offset(1320f, 540f), Offset(1295f, 790f), Offset(1190f, 910f),
        Offset(535f, 285f), Offset(1080f, 275f), Offset(430f, 845f), Offset(980f, 840f),
    )
    trees.forEach { t -> drawStylizedTree(t, worldTime) }

    // 8. Interactive Landmarks
    drawWishTree(Offset(340f, 355f), worldTime, "wish_tree" in discoveredIds)
    drawLavenderPatch(Offset(390f, 665f), worldTime, "lavender_patch" in discoveredIds)
    drawStarlightMushroom(Offset(1060f, 690f), worldTime, "starlight_mushroom" in discoveredIds)
    drawFireflyGrove(Offset(1185f, 385f), worldTime, "firefly_grove" in discoveredIds)
    drawWoodenSignpost(Offset(690f, 755f))

    // 9. Wooden Post Office Cottage + Vintage Red Mailbox
    drawPostOfficeCottage(Offset(790f, 250f), worldTime)
    drawVintageMailbox(Offset(888f, 305f), worldTime, hasUnreadLetter)

    // 10. Animated Explorer Character
    drawExplorerCharacter(
        x = playerX,
        y = playerY,
        facingX = facingX,
        facingY = facingY,
        walkTime = walkTime,
        isMoving = isMoving,
        worldTime = worldTime,
    )

    // 11. Floating ambient fireflies across the forest
    for (i in 0 until 24) {
        val fx = ((i * 173 + 90) % WORLD_W.toInt()).toFloat() + sin(worldTime * 0.9f + i) * 32f
        val fy = ((i * 127 + 160) % WORLD_H.toInt()).toFloat() + cos(worldTime * 0.7f + i) * 26f
        val a = 0.25f + 0.75f * ((sin(worldTime * 2.2f + i * 1.3f) + 1f) / 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(StarlightGold.copy(alpha = 0.65f * a), Color.Transparent),
                center = Offset(fx, fy),
                radius = 16f,
            ),
            radius = 16f,
            center = Offset(fx, fy),
        )
        drawCircle(LetterCream.copy(alpha = a), 3f, Offset(fx, fy))
    }
}

private fun DrawScope.drawStylizedTree(pos: Offset, time: Float) {
    // Ground shadow
    drawOval(Color(0x4D0A1412), Offset(pos.x - 42f, pos.y + 18f), Size(84f, 24f))
    // Trunk
    drawRoundRect(Color(0xFF47332A), Offset(pos.x - 10f, pos.y - 24f), Size(20f, 52f), CornerRadius(6f, 6f))
    // Layered canopy
    val sway = sin(time * 1.2f + pos.x * 0.01f) * 3f
    drawCircle(ForestShadow, 50f, Offset(pos.x + sway, pos.y - 42f))
    drawCircle(ForestGreen, 44f, Offset(pos.x - 18f + sway, pos.y - 54f))
    drawCircle(ForestGreenLight, 38f, Offset(pos.x + 18f + sway, pos.y - 58f))
    drawCircle(DreamLavender.copy(alpha = 0.22f), 26f, Offset(pos.x + sway, pos.y - 74f))
}

private fun DrawScope.drawWishTree(pos: Offset, time: Float, discovered: Boolean) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(StarlightGold.copy(alpha = if (discovered) 0.25f else 0.42f), Color.Transparent),
            center = Offset(pos.x, pos.y - 40f),
            radius = 135f,
        ),
        radius = 135f,
        center = Offset(pos.x, pos.y - 40f),
    )
    drawOval(Color(0x550A1412), Offset(pos.x - 58f, pos.y + 20f), Size(116f, 32f))
    drawRoundRect(Color(0xFF543C32), Offset(pos.x - 18f, pos.y - 36f), Size(36f, 70f), CornerRadius(10f, 10f))
    drawCircle(ForestGreen, 68f, Offset(pos.x, pos.y - 68f))
    drawCircle(ForestGreenLight, 50f, Offset(pos.x - 28f, pos.y - 82f))
    drawCircle(DreamLavender.copy(alpha = 0.45f), 42f, Offset(pos.x + 28f, pos.y - 86f))
    // Hanging warm wish lanterns
    listOf(Offset(-44f, -34f), Offset(42f, -44f), Offset(4f, -18f)).forEachIndexed { idx, o ->
        val ly = pos.y + o.y + sin(time * 2f + idx) * 3f
        val lx = pos.x + o.x
        drawLine(Color(0xFF7D655A), Offset(lx, pos.y - 65f), Offset(lx, ly), 1.8f)
        drawCircle(LanternAmber.copy(alpha = 0.42f), 18f, Offset(lx, ly))
        drawRoundRect(StarlightGold, Offset(lx - 5f, ly - 7f), Size(10f, 14f), CornerRadius(4f, 4f))
    }
}

private fun DrawScope.drawLavenderPatch(pos: Offset, time: Float, discovered: Boolean) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(DreamLavender.copy(alpha = if (discovered) 0.25f else 0.45f), Color.Transparent),
            center = pos,
            radius = 90f,
        ),
        radius = 90f,
        center = pos,
    )
    for (i in 0 until 12) {
        val fx = pos.x + cos(i * 1.1f) * (18f + (i % 3) * 18f)
        val fy = pos.y + sin(i * 1.3f) * (12f + (i % 2) * 16f)
        val sway = sin(time * 2.2f + i) * 3f
        drawLine(ForestGreenLight, Offset(fx, fy + 16f), Offset(fx + sway, fy - 4f), 2.5f)
        drawCircle(if (i % 2 == 0) DreamLavender else FlowerPink, 7.5f, Offset(fx + sway, fy - 6f))
        drawCircle(StarlightGold.copy(alpha = 0.8f), 2.4f, Offset(fx + sway, fy - 6f))
    }
}

private fun DrawScope.drawStarlightMushroom(pos: Offset, time: Float, discovered: Boolean) {
    val pulse = 0.7f + 0.3f * sin(time * 2.8f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(StarlightGold.copy(alpha = 0.4f * pulse * (if (discovered) 0.7f else 1f)), Color.Transparent),
            center = pos,
            radius = 78f,
        ),
        radius = 78f,
        center = pos,
    )
    drawRoundRect(LetterCream, Offset(pos.x - 9f, pos.y - 4f), Size(18f, 34f), CornerRadius(6f, 6f))
    drawArc(
        color = FlowerPink,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(pos.x - 32f, pos.y - 28f),
        size = Size(64f, 48f),
    )
    drawCircle(LetterCream, 4.5f, Offset(pos.x - 14f, pos.y - 12f))
    drawCircle(LetterCream, 5f, Offset(pos.x + 8f, pos.y - 18f))
    drawCircle(StarlightGold, 3.5f, Offset(pos.x + 18f, pos.y - 8f))
    // Smaller buddy mushroom
    drawRoundRect(LetterCream, Offset(pos.x + 24f, pos.y + 8f), Size(10f, 18f), CornerRadius(4f, 4f))
    drawArc(
        color = DreamLavender,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(pos.x + 12f, pos.y - 4f),
        size = Size(34f, 24f),
    )
}

private fun DrawScope.drawFireflyGrove(pos: Offset, time: Float, discovered: Boolean) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(StarlightGold.copy(alpha = if (discovered) 0.25f else 0.48f), Color.Transparent),
            center = pos,
            radius = 95f,
        ),
        radius = 95f,
        center = pos,
    )
    // Stone ring
    for (i in 0 until 8) {
        val sx = pos.x + cos(i * PI / 4.0).toFloat() * 44f
        val sy = pos.y + sin(i * PI / 4.0).toFloat() * 24f
        drawOval(Color(0xFF756D91), Offset(sx - 8f, sy - 5f), Size(16f, 10f))
    }
    // Orbiting fireflies
    for (i in 0 until 6) {
        val a = time * 1.4f + i * (PI / 3.0).toFloat()
        val fx = pos.x + cos(a) * 32f
        val fy = pos.y - 14f + sin(a * 1.5f) * 20f
        drawCircle(StarlightGold, 4.5f, Offset(fx, fy))
    }
}

private fun DrawScope.drawWoodenSignpost(pos: Offset) {
    drawRoundRect(Color(0xFF5A3D31), Offset(pos.x - 5f, pos.y - 26f), Size(10f, 46f), CornerRadius(3f, 3f))
    val board = Path().apply {
        moveTo(pos.x - 28f, pos.y - 34f)
        lineTo(pos.x + 24f, pos.y - 34f)
        lineTo(pos.x + 36f, pos.y - 21f)
        lineTo(pos.x + 24f, pos.y - 8f)
        lineTo(pos.x - 28f, pos.y - 8f)
        close()
    }
    drawPath(board, color = Color(0xFF7C5544))
    drawPath(board, color = StarlightGold.copy(alpha = 0.7f), style = Stroke(width = 1.6f))
}

private fun DrawScope.drawPostOfficeCottage(pos: Offset, time: Float) {
    val glow = 0.85f + 0.15f * sin(time * 2.1f)

    // Warm golden ambient aura around the cottage
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(LanternAmber.copy(alpha = 0.42f * glow), Color.Transparent),
            center = Offset(pos.x, pos.y + 10f),
            radius = 220f,
        ),
        radius = 220f,
        center = Offset(pos.x, pos.y + 10f),
    )

    // Cottage main body
    drawRoundRect(
        color = Color(0xFF6B4C3E),
        topLeft = Offset(pos.x - 108f, pos.y - 54f),
        size = Size(216f, 118f),
        cornerRadius = CornerRadius(12f, 12f),
    )
    // Cozy moss roof
    val roof = Path().apply {
        moveTo(pos.x - 134f, pos.y - 44f)
        lineTo(pos.x, pos.y - 144f)
        lineTo(pos.x + 134f, pos.y - 44f)
        close()
    }
    drawPath(roof, color = Color(0xFF473640))
    drawPath(roof, color = ForestGreenLight, style = Stroke(width = 12f, cap = StrokeCap.Round))

    // Glowing round attic window
    drawCircle(LanternAmber, 22f, Offset(pos.x, pos.y - 86f))
    drawCircle(StarlightGold, 16f, Offset(pos.x, pos.y - 86f))
    drawLine(Color(0xFF5A3D31), Offset(pos.x, pos.y - 102f), Offset(pos.x, pos.y - 70f), 3f)
    drawLine(Color(0xFF5A3D31), Offset(pos.x - 16f, pos.y - 86f), Offset(pos.x + 16f, pos.y - 86f), 3f)

    // Warm arched door
    drawRoundRect(
        color = Color(0xFF4F342A),
        topLeft = Offset(pos.x - 26f, pos.y - 4f),
        size = Size(52f, 68f),
        cornerRadius = CornerRadius(24f, 24f),
    )
    // Glowing envelope sign above door
    drawRoundRect(StarlightGold, Offset(pos.x - 20f, pos.y - 34f), Size(40f, 26f), CornerRadius(5f, 5f))
    drawPath(
        Path().apply {
            moveTo(pos.x - 18f, pos.y - 32f)
            lineTo(pos.x, pos.y - 18f)
            lineTo(pos.x + 18f, pos.y - 32f)
        },
        color = Color(0xFF6B4C3E),
        style = Stroke(width = 2.5f),
    )

    // Side glowing windows
    listOf(-68f, 68f).forEach { ox ->
        drawRoundRect(LanternAmber, Offset(pos.x + ox - 18f, pos.y - 18f), Size(36f, 40f), CornerRadius(8f, 8f))
        drawRoundRect(StarlightGold, Offset(pos.x + ox - 13f, pos.y - 13f), Size(26f, 30f), CornerRadius(6f, 6f))
    }

    // Hanging orange porch lanterns
    listOf(-42f, 42f).forEach { ox ->
        drawCircle(LanternAmber.copy(alpha = 0.45f * glow), 24f, Offset(pos.x + ox, pos.y + 8f))
        drawRoundRect(StarlightGold, Offset(pos.x + ox - 6f, pos.y + 1f), Size(12f, 15f), CornerRadius(4f, 4f))
    }

    // Decorative lavender blossoms along roof edge
    listOf(-90f, -55f, 50f, 88f).forEach { ox ->
        drawCircle(DreamLavender, 8f, Offset(pos.x + ox, pos.y - 44f + abs(ox) * 0.1f))
        drawCircle(FlowerPink, 6f, Offset(pos.x + ox + 8f, pos.y - 38f + abs(ox) * 0.1f))
    }
}

private fun DrawScope.drawVintageMailbox(pos: Offset, time: Float, hasUnread: Boolean) {
    // Post
    drawRect(Color(0xFF473129), Offset(pos.x - 5f, pos.y - 4f), Size(10f, 40f))
    // Vintage Red Mailbox Body
    drawRoundRect(
        color = MailboxRed,
        topLeft = Offset(pos.x - 20f, pos.y - 44f),
        size = Size(40f, 44f),
        cornerRadius = CornerRadius(14f, 14f),
    )
    drawRoundRect(
        color = Color(0xFF8C2A2A),
        topLeft = Offset(pos.x - 14f, pos.y - 32f),
        size = Size(28f, 6f),
        cornerRadius = CornerRadius(3f, 3f),
    )
    // Tiny envelope emblem
    drawRoundRect(LetterCream, Offset(pos.x - 11f, pos.y - 21f), Size(22f, 14f), CornerRadius(3f, 3f))

    // Glowing floating envelope icon when friend sent an unread letter!
    if (hasUnread) {
        val bob = sin(time * 3.4f) * 8f
        val envCenter = Offset(pos.x, pos.y - 78f + bob)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(StarlightGold.copy(alpha = 0.72f), Color.Transparent),
                center = envCenter,
                radius = 36f,
            ),
            radius = 36f,
            center = envCenter,
        )
        drawRoundRect(
            color = LetterCream,
            topLeft = Offset(envCenter.x - 18f, envCenter.y - 12f),
            size = Size(36f, 24f),
            cornerRadius = CornerRadius(5f, 5f),
        )
        drawPath(
            Path().apply {
                moveTo(envCenter.x - 16f, envCenter.y - 10f)
                lineTo(envCenter.x, envCenter.y + 3f)
                lineTo(envCenter.x + 16f, envCenter.y - 10f)
            },
            color = Color(0xFFC94A4A),
            style = Stroke(width = 2.4f),
        )
        drawCircle(Color(0xFFC94A4A), 4f, Offset(envCenter.x, envCenter.y + 2f))
    }
}

private fun DrawScope.drawExplorerCharacter(
    x: Float,
    y: Float,
    facingX: Float,
    facingY: Float,
    walkTime: Float,
    isMoving: Boolean,
    worldTime: Float,
) {
    val bob = if (isMoving) abs(sin(walkTime)) * -6f else sin(worldTime * 2.5f) * -1.8f
    val legSwing = if (isMoving) sin(walkTime) * 6f else 0f
    val cx = x
    val cy = y + bob

    // Soft shadow under boots
    drawOval(Color(0x66090B17), Offset(x - 20f, y + 18f), Size(40f, 14f))

    // Boots
    drawRoundRect(Color(0xFF4A342F), Offset(cx - 12f, cy + 8f + legSwing * 0.4f), Size(10f, 14f), CornerRadius(5f, 5f))
    drawRoundRect(Color(0xFF4A342F), Offset(cx + 2f, cy + 8f - legSwing * 0.4f), Size(10f, 14f), CornerRadius(5f, 5f))

    // Cream coat
    val coat = Path().apply {
        moveTo(cx - 15f, cy - 18f)
        lineTo(cx + 15f, cy - 18f)
        lineTo(cx + 21f, cy + 12f)
        lineTo(cx - 21f, cy + 12f)
        close()
    }
    drawPath(coat, color = LetterCream)
    drawPath(coat, color = Color(0xFFD6C2AA), style = Stroke(width = 2f))

    // Crossbody brown satchel
    drawLine(Color(0xFF6B422E), Offset(cx - 13f, cy - 16f), Offset(cx + 13f, cy + 3f), 3.2f)
    drawRoundRect(Color(0xFF825036), Offset(cx + 5f, cy - 2f), Size(15f, 12f), CornerRadius(4f, 4f))

    // Head / wavy dark brown hair
    val lookingBack = facingY < -0.25f
    drawCircle(Color(0xFF33262A), 23f, Offset(cx, cy - 36f))
    // Flowing hair sides
    drawOval(Color(0xFF33262A), Offset(cx - 26f, cy - 38f), Size(16f, 34f))
    drawOval(Color(0xFF33262A), Offset(cx + 10f, cy - 38f), Size(16f, 34f))

    if (!lookingBack) {
        val eyeShift = facingX * 4f
        drawCircle(Color(0xFFFDE8DA), 16f, Offset(cx + eyeShift * 0.5f, cy - 34f))
        // Bangs
        drawArc(
            color = Color(0xFF33262A),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - 20f, cy - 54f),
            size = Size(40f, 30f),
        )
        // Sparkling eyes & rosy cheeks
        drawCircle(Color(0xFF3A2422), 3f, Offset(cx - 6f + eyeShift, cy - 33f))
        drawCircle(Color(0xFF3A2422), 3f, Offset(cx + 6f + eyeShift, cy - 33f))
        drawCircle(FlowerPink.copy(alpha = 0.65f), 3.8f, Offset(cx - 10f + eyeShift, cy - 28f))
        drawCircle(FlowerPink.copy(alpha = 0.65f), 3.8f, Offset(cx + 10f + eyeShift, cy - 28f))
    }

    // Little golden crescent hairpin
    drawCircle(StarlightGold, 3.6f, Offset(cx + 13f, cy - 46f))
}
