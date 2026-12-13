package com.example.ui.activities

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.random.Random

private enum class RedHandsPhase {
    CHOOSE_ROLE,
    READY,
    WAIT_OR_FEINT,
    STRIKE_WINDOW,
    REACTION,
    FINISHED
}

@Composable
fun RedHandsActivity(
    config: RedHandsConfig,
    husbandName: String,
    wifeName: String,
    onPopSfx: () -> Unit,
    onComplete: (skipped: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var totalRounds by remember { mutableIntStateOf(config.defaultRounds.coerceIn(1, 10)) }
    var assistedMode by remember { mutableStateOf(config.assistedMode) }
    var currentRound by remember { mutableIntStateOf(1) }
    var playerIsAttacker by remember { mutableStateOf(true) }
    var phase by remember { mutableStateOf(RedHandsPhase.CHOOSE_ROLE) }
    var reactionLine by remember { mutableStateOf("Place hands softly over the cloth mat.") }
    var playerHits by remember { mutableIntStateOf(0) }
    var evades by remember { mutableIntStateOf(0) }
    var handSlapProgress by remember { mutableFloatStateOf(0f) }
    var handsWithdrawn by remember { mutableStateOf(false) }
    var feintFlash by remember { mutableStateOf(false) }
    var windowStartMs by remember { mutableLongStateOf(0L) }
    var inputLocked by remember { mutableStateOf(false) }

    val animatedSlap by animateFloatAsState(
        targetValue = handSlapProgress,
        animationSpec = tween(durationMillis = 160),
        label = "red_hands_slap"
    )

    // Monotonic timer for defender/AI window
    LaunchedEffect(phase, currentRound, playerIsAttacker) {
        if (phase == RedHandsPhase.WAIT_OR_FEINT) {
            inputLocked = false
            handsWithdrawn = false
            handSlapProgress = 0f
            val delayMs = Random.nextLong(650L, 1450L)
            delay(delayMs)
            val willFeint = !assistedMode && Random.nextFloat() < config.feintProbability
            if (willFeint && !playerIsAttacker) {
                feintFlash = true
                reactionLine = "$husbandName feinted with a grin!"
                delay(420L)
                feintFlash = false
                delay(450L)
            }
            if (!playerIsAttacker) {
                windowStartMs = SystemClock.elapsedRealtime()
                phase = RedHandsPhase.STRIKE_WINDOW
                val windowMs = if (assistedMode) 1400L else 720L
                delay(windowMs)
                if (phase == RedHandsPhase.STRIKE_WINDOW && !handsWithdrawn) {
                    handSlapProgress = 1f
                    onPopSfx()
                    reactionLine = "$husbandName tapped softly! \"${config.teasingLine}\""
                    phase = RedHandsPhase.REACTION
                }
            }
        }
    }

    fun triggerActionTap() {
        if (inputLocked) return
        if (playerIsAttacker && phase == RedHandsPhase.READY) {
            inputLocked = true
            handSlapProgress = 1f
            onPopSfx()
            val aiDodges = Random.nextFloat() < (if (assistedMode) 0.25f else 0.45f)
            if (aiDodges) {
                handsWithdrawn = true
                evades++
                reactionLine = "$husbandName pulled away just in time and laughed!"
            } else {
                playerHits++
                reactionLine = "Soft tap! $husbandName gives a playful surprised look."
            }
            phase = RedHandsPhase.REACTION
        } else if (!playerIsAttacker && (phase == RedHandsPhase.WAIT_OR_FEINT || phase == RedHandsPhase.STRIKE_WINDOW)) {
            inputLocked = true
            handsWithdrawn = true
            if (phase == RedHandsPhase.STRIKE_WINDOW) {
                evades++
                onPopSfx()
                reactionLine = "Nice pull-away! $husbandName missed with a smile."
            } else {
                reactionLine = "Pulled back early — $husbandName chuckles!"
            }
            phase = RedHandsPhase.REACTION
        }
    }

    fun advanceRoundOrSwap() {
        handSlapProgress = 0f
        handsWithdrawn = false
        inputLocked = false
        if (currentRound >= totalRounds) {
            phase = RedHandsPhase.FINISHED
        } else {
            currentRound++
            playerIsAttacker = !playerIsAttacker
            phase = if (playerIsAttacker) RedHandsPhase.READY else RedHandsPhase.WAIT_OR_FEINT
            reactionLine = if (playerIsAttacker) "Your turn to tap softly!" else "Watch $husbandName's hands closely..."
        }
    }

    ActivityModalShell(
        title = "Red Hands",
        subtitle = "Round $currentRound of $totalRounds • ${if (playerIsAttacker) "$wifeName attacks" else "$wifeName defends"}",
        onSkip = { onComplete(true) },
        onClose = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Warm cloth mat with two pairs of felt hands
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(DustyRoseAccent.copy(alpha = 0.22f))
                    .border(2.dp, StitchedThread.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                    .clickable(enabled = phase == RedHandsPhase.READY || phase == RedHandsPhase.WAIT_OR_FEINT || phase == RedHandsPhase.STRIKE_WINDOW) {
                        triggerActionTap()
                    }
                    .testTag("red_hands_mat"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Stitched fabric mat
                    drawRoundRect(
                        color = CreamPaper,
                        topLeft = Offset(20f, 18f),
                        size = Size(w - 40f, h - 36f),
                        cornerRadius = CornerRadius(28f, 28f)
                    )
                    val topOffset = if (!playerIsAttacker) animatedSlap * 52f else (if (handsWithdrawn) -46f else 0f)
                    val botOffset = if (playerIsAttacker) -animatedSlap * 52f else (if (handsWithdrawn) 46f else 0f)

                    // Top hands (Husband)
                    drawRoundRect(
                        color = Color(0xFFE8BA9E),
                        topLeft = Offset(w * 0.34f, h * 0.16f + topOffset),
                        size = Size(w * 0.12f, h * 0.24f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    drawRoundRect(
                        color = Color(0xFFE8BA9E),
                        topLeft = Offset(w * 0.54f, h * 0.16f + topOffset),
                        size = Size(w * 0.12f, h * 0.24f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    // Bottom hands (Wife)
                    drawRoundRect(
                        color = Color(0xFFF3CBB2),
                        topLeft = Offset(w * 0.34f, h * 0.58f + botOffset),
                        size = Size(w * 0.12f, h * 0.24f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    drawRoundRect(
                        color = Color(0xFFF3CBB2),
                        topLeft = Offset(w * 0.54f, h * 0.58f + botOffset),
                        size = Size(w * 0.12f, h * 0.24f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )

                    if (feintFlash) {
                        drawCircle(
                            color = WarmGoldStitch.copy(alpha = 0.35f),
                            radius = 52f,
                            center = Offset(w * 0.5f, h * 0.35f)
                        )
                    }
                }
                if (phase == RedHandsPhase.STRIKE_WINDOW) {
                    Surface(
                        color = DustyRoseDeep,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            "TAP TO PULL AWAY!",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Text(
                text = reactionLine,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = DarkPlumInk
            )

            // Quick settings row (rounds & assisted mode)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = assistedMode,
                        onCheckedChange = { assistedMode = it }
                    )
                    Text("Assisted Window", style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    "Session: $playerHits taps • $evades evades",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            when (phase) {
                RedHandsPhase.CHOOSE_ROLE -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = {
                                playerIsAttacker = true
                                phase = RedHandsPhase.READY
                                reactionLine = "Tap the cloth mat to try a playful slap!"
                            },
                            modifier = Modifier.weight(1f).testTag("red_hands_attack_role")
                        ) { Text("Start as Attacker") }
                        OutlinedButton(
                            onClick = {
                                playerIsAttacker = false
                                phase = RedHandsPhase.WAIT_OR_FEINT
                                reactionLine = "Wait for $husbandName's movement, then tap to pull away!"
                            },
                            modifier = Modifier.weight(1f).testTag("red_hands_defend_role")
                        ) { Text("Start as Defender") }
                    }
                }
                RedHandsPhase.READY, RedHandsPhase.WAIT_OR_FEINT, RedHandsPhase.STRIKE_WINDOW -> {
                    Button(
                        onClick = { triggerActionTap() },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("red_hands_action_btn")
                    ) {
                        Text(if (playerIsAttacker) "Tap Hands!" else "Pull Hands Away!")
                    }
                }
                RedHandsPhase.REACTION -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                playerIsAttacker = !playerIsAttacker
                                handSlapProgress = 0f
                                handsWithdrawn = false
                                inputLocked = false
                                phase = if (playerIsAttacker) RedHandsPhase.READY else RedHandsPhase.WAIT_OR_FEINT
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Swap Role") }
                        Button(
                            onClick = { advanceRoundOrSwap() },
                            modifier = Modifier.weight(1f).testTag("red_hands_next_round")
                        ) { Text(if (currentRound < totalRounds) "Next Exchange" else "Finish Game") }
                    }
                }
                RedHandsPhase.FINISHED -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                currentRound = 1
                                playerHits = 0
                                evades = 0
                                phase = RedHandsPhase.CHOOSE_ROLE
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Replay") }
                        Button(
                            onClick = { onComplete(false) },
                            modifier = Modifier.weight(1f).testTag("red_hands_continue")
                        ) { Text("Return to Path") }
                    }
                }
            }
        }
    }
}

@Composable
fun ShadowArtActivity(
    enabledPoses: List<ShadowPose>,
    husbandName: String,
    isWaitingRememberedMode: Boolean,
    onUnlockHeart: () -> Unit,
    onComplete: (skipped: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val poses = enabledPoses.ifEmpty { ShadowPose.entries }
    var selectedPose by remember { mutableStateOf(if (isWaitingRememberedMode) ShadowPose.KOREAN_HEART else poses.first()) }
    var thumbAlignment by remember { mutableFloatStateOf(if (isWaitingRememberedMode) 1f else 0.25f) }
    var indexAlignment by remember { mutableFloatStateOf(if (isWaitingRememberedMode) 1f else 0.20f) }
    var heartUnlocked by remember { mutableStateOf(isWaitingRememberedMode) }

    LaunchedEffect(selectedPose, thumbAlignment, indexAlignment) {
        if (selectedPose == ShadowPose.KOREAN_HEART && thumbAlignment >= 0.85f && indexAlignment >= 0.85f && !heartUnlocked) {
            heartUnlocked = true
            onUnlockHeart()
        }
    }

    ActivityModalShell(
        title = if (isWaitingRememberedMode) "The Remembered Heart" else "Shadow Art & Finger Heart",
        subtitle = if (isWaitingRememberedMode) "Dim lamp against the familiar wall" else "Warm angled lamp & textured felt wall",
        onSkip = { onComplete(true) },
        onClose = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Warm Spotlight & Shadow Wall Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (isWaitingRememberedMode) Color(0xFF475463) else Color(0xFFF0DFC2))
                    .border(2.dp, StitchedThread, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    // Warm lamp spotlight cone
                    drawCircle(
                        color = (if (isWaitingRememberedMode) WaitingAmber else SchoolWarmSun).copy(
                            alpha = if (heartUnlocked) 0.55f else 0.35f
                        ),
                        radius = size.minDimension * 0.45f,
                        center = Offset(cx, cy)
                    )

                    val shadowColor = if (isWaitingRememberedMode) Color(0xFF222B35).copy(alpha = 0.78f) else Color(0xFF4B3540).copy(alpha = 0.82f)
                    when (selectedPose) {
                        ShadowPose.RABBIT -> {
                            drawOval(shadowColor, topLeft = Offset(cx - 42f, cy - 10f), size = Size(84f, 70f))
                            rotate(-14f, pivot = Offset(cx - 18f, cy - 10f)) {
                                drawOval(shadowColor, topLeft = Offset(cx - 28f, cy - 88f), size = Size(24f, 80f))
                            }
                            rotate(16f, pivot = Offset(cx + 18f, cy - 10f)) {
                                drawOval(shadowColor, topLeft = Offset(cx + 4f, cy - 84f), size = Size(24f, 76f))
                            }
                        }
                        ShadowPose.BIRD -> {
                            drawOval(shadowColor, topLeft = Offset(cx - 32f, cy - 10f), size = Size(64f, 44f))
                            val wingL = Path().apply {
                                moveTo(cx - 20f, cy)
                                quadraticTo(cx - 105f, cy - 68f, cx - 80f, cy + 16f)
                                close()
                            }
                            val wingR = Path().apply {
                                moveTo(cx + 20f, cy)
                                quadraticTo(cx + 105f, cy - 68f, cx + 80f, cy + 16f)
                                close()
                            }
                            drawPath(wingL, shadowColor)
                            drawPath(wingR, shadowColor)
                        }
                        ShadowPose.BUTTERFLY -> {
                            drawRoundRect(shadowColor, topLeft = Offset(cx - 8f, cy - 40f), size = Size(16f, 80f), cornerRadius = CornerRadius(8f, 8f))
                            drawCircle(shadowColor, radius = 44f, center = Offset(cx - 46f, cy - 18f))
                            drawCircle(shadowColor, radius = 44f, center = Offset(cx + 46f, cy - 18f))
                            drawCircle(shadowColor, radius = 32f, center = Offset(cx - 38f, cy + 28f))
                            drawCircle(shadowColor, radius = 32f, center = Offset(cx + 38f, cy + 28f))
                        }
                        ShadowPose.DOG -> {
                            drawOval(shadowColor, topLeft = Offset(cx - 48f, cy - 28f), size = Size(96f, 64f))
                            drawOval(shadowColor, topLeft = Offset(cx + 22f, cy - 8f), size = Size(44f, 28f))
                            drawOval(shadowColor, topLeft = Offset(cx - 56f, cy - 20f), size = Size(24f, 64f))
                        }
                        ShadowPose.KOREAN_HEART -> {
                            // Hand palm silhouette
                            drawRoundRect(shadowColor, topLeft = Offset(cx - 26f, cy + 10f), size = Size(54f, 68f), cornerRadius = CornerRadius(20f, 20f))
                            // Crossed thumb and index forming finger heart
                            val gap = (1f - thumbAlignment) * 32f
                            val tilt = (1f - indexAlignment) * 26f
                            rotate(-28f - tilt, pivot = Offset(cx - 8f, cy + 12f)) {
                                drawRoundRect(shadowColor, topLeft = Offset(cx - 14f - gap * 0.4f, cy - 42f), size = Size(18f, 58f), cornerRadius = CornerRadius(9f, 9f))
                            }
                            rotate(28f + tilt, pivot = Offset(cx + 8f, cy + 12f)) {
                                drawRoundRect(shadowColor, topLeft = Offset(cx - 4f + gap * 0.4f, cy - 42f), size = Size(18f, 58f), cornerRadius = CornerRadius(9f, 9f))
                            }
                            if (heartUnlocked) {
                                val heart = Path().apply {
                                    moveTo(cx, cy - 44f)
                                    cubicTo(cx - 28f, cy - 72f, cx - 44f, cy - 30f, cx, cy - 12f)
                                    cubicTo(cx + 44f, cy - 30f, cx + 28f, cy - 72f, cx, cy - 44f)
                                    close()
                                }
                                drawPath(heart, DustyRoseDeep)
                            }
                        }
                    }
                }
            }

            if (!isWaitingRememberedMode) {
                Text("Choose a hand shadow pose:", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    poses.forEach { pose ->
                        FilterChip(
                            selected = selectedPose == pose,
                            onClick = { selectedPose = pose },
                            label = { Text(pose.label, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (selectedPose == ShadowPose.KOREAN_HEART) {
                    Text(
                        if (heartUnlocked) "$husbandName smiles at his hand — the heart silhouette shines!"
                        else "Help $husbandName cross his thumb and index finger into a finger heart:",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text("Thumb Cross Alignment", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = thumbAlignment,
                        onValueChange = { thumbAlignment = it },
                        valueRange = 0f..1f,
                        modifier = Modifier.testTag("finger_heart_thumb_slider")
                    )
                    Text("Index Tilt Alignment", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = indexAlignment,
                        onValueChange = { indexAlignment = it },
                        valueRange = 0f..1f,
                        modifier = Modifier.testTag("finger_heart_index_slider")
                    )
                    if (!heartUnlocked) {
                        OutlinedButton(
                            onClick = {
                                thumbAlignment = 1f
                                indexAlignment = 1f
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Gesture Assist: Align Finger Heart") }
                    }
                } else {
                    Text(
                        "Try selecting Finger Heart to teach him the recurring gesture.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                Text(
                    "$husbandName forms the tiny finger heart alone against the dim wall; faint silhouettes of your younger hands appear beside his for a moment.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Button(
                onClick = {
                    if (heartUnlocked) onUnlockHeart()
                    onComplete(false)
                },
                enabled = isWaitingRememberedMode || heartUnlocked,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("shadow_art_continue")
            ) {
                Text(if (isWaitingRememberedMode) "Continue" else if (heartUnlocked) "Keep Heart Motif & Continue" else "Teach Finger Heart to Continue")
            }
        }
    }
}

@Composable
fun MathTuitionActivity(
    questions: List<MathQuestion>,
    husbandName: String,
    onComplete: (skipped: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val safeQuestions = questions.ifEmpty { MemoryContentConfig().mathQuestions }
    var index by remember { mutableIntStateOf(0) }
    var typedAnswer by remember { mutableStateOf("") }
    var attempts by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var showDoodle by remember { mutableStateOf(false) }

    val q = safeQuestions[index]

    fun submitAnswer(candidate: String) {
        val cleaned = candidate.trim()
        if (cleaned.equals(q.answer.trim(), ignoreCase = true)) {
            feedback = "$husbandName points at your notebook and smiles! Step complete."
            attempts = 0
            typedAnswer = ""
            if (index < safeQuestions.lastIndex) {
                index++
            } else {
                onComplete(false)
            }
        } else {
            attempts++
            feedback = if (attempts >= 2) {
                "Hint: ${q.hint} (Answer: ${q.answer} — no grades here!)"
            } else {
                "Almost! Gentle hint: ${q.hint}"
            }
        }
    }

    ActivityModalShell(
        title = "The Mathematics Desk",
        subtitle = "Notebook Exercise ${index + 1} of ${safeQuestions.size} • Time together matters more than marks",
        onSkip = { onComplete(true) },
        onClose = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StitchedPaperCard(containerColor = CreamPaperWarm) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(q.prompt, style = MaterialTheme.typography.titleLarge)
                    if (q.noteDoodle.isNotBlank()) {
                        TextButton(onClick = { showDoodle = !showDoodle }) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (showDoodle) "Hide Margin Doodle" else "Peek at Notebook Margin Doodle")
                        }
                        AnimatedVisibility(visible = showDoodle) {
                            Text(
                                "Margin sketch: ${q.noteDoodle}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DustyRoseDeep
                            )
                        }
                    }
                }
            }

            if (q.type == MathQuestionType.MULTIPLE_CHOICE && q.choices.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    q.choices.forEach { choice ->
                        OutlinedButton(
                            onClick = { submitAnswer(choice) },
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) {
                            Text(choice, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = typedAnswer,
                    onValueChange = { typedAnswer = it },
                    label = { Text("Enter your answer") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("math_numeric_input")
                )
                Button(
                    onClick = { submitAnswer(typedAnswer) },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("math_submit_btn")
                ) { Text("Check Together") }
            }

            feedback?.let {
                Text(it, style = MaterialTheme.typography.bodyLarge, color = DustyRoseDeep)
            }
            if (attempts >= 2) {
                TextButton(onClick = {
                    if (index < safeQuestions.lastIndex) {
                        index++
                        attempts = 0
                        feedback = null
                    } else {
                        onComplete(false)
                    }
                }) {
                    Text("Skip This Exercise")
                }
            }
        }
    }
}

@Composable
fun ActivityModalShell(
    title: String,
    subtitle: String,
    onSkip: (() -> Unit)? = null,
    onClose: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.48f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        StitchedPaperCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.headlineMedium)
                        Text(subtitle, style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onSkip != null) {
                            TextButton(onClick = onSkip, modifier = Modifier.testTag("activity_skip_btn")) {
                                Text("Skip")
                            }
                        }
                        IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                }
                HorizontalDivider(color = StitchedThread.copy(alpha = 0.35f))
                content()
            }
        }
    }
}
