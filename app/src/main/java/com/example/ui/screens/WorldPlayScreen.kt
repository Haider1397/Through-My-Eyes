package com.example.ui.screens

import android.opengl.GLSurfaceView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.engine3d.WorldRenderer
import com.example.model.*
import com.example.ui.activities.*
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlin.math.hypot

@Composable
fun WorldPlayScreen(
    viewModel: GameViewModel,
    onExitToTitle: () -> Unit,
    onOpenChapters: () -> Unit,
    onOpenAlbum: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val content by viewModel.contentConfig.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val bridge by viewModel.bridgeState.collectAsState()
    val activeActivity by viewModel.activeActivityScene.collectAsState()
    val isPaused by viewModel.isPauseOverlayOpen.collectAsState()
    val subtitle by viewModel.subtitleBanner.collectAsState()

    val currentScene = progress.currentSceneId
    val visualTheme = remember(currentScene) { paletteForPreset(currentScene.defaultPreset) }

    // Auto-clear ephemeral subtitle after 4 seconds
    LaunchedEffect(subtitle) {
        if (subtitle != null) {
            delay(4200)
            viewModel.clearSubtitle()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Live 3D OpenGL ES 3.0 Handcrafted Felt Diorama Viewport
        AndroidView(
            factory = { ctx ->
                GLSurfaceView(ctx).apply {
                    setEGLContextClientVersion(3)
                    setRenderer(WorldRenderer(viewModel.worldSimulation))
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        viewModel.worldSimulation.orbitCamera(-dragAmount.x, dragAmount.y)
                    }
                }
        )

        // 2. Minimalist HUD respecting Safe Drawing Insets
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top HUD Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = visualTheme.hudSurfaceColor.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 4.dp
                ) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Text(
                            "${currentScene.code} • ${viewModel.sceneDisplayTitle(currentScene)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = visualTheme.hudInkColor
                        )
                        if (currentScene.chapter == ChapterId.WAITING && viewModel.worldSimulation.isObserverMode) {
                            Text(
                                "Memory Observer • He cannot see you here",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WaitingSlate
                            )
                        } else if (bridge.flowersBloomedCount > 0) {
                            Text(
                                "${bridge.flowersBloomedCount} chenille blooms along your footsteps",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DustyRoseDeep
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledTonalIconButton(
                        onClick = { viewModel.worldSimulation.recenterCamera() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.CenterFocusStrong, contentDescription = "Recenter Camera")
                    }
                    FilledTonalIconButton(
                        onClick = { viewModel.updateAudio { it.copy(muted = !it.muted) } },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            if (progress.audio.muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Toggle Sound"
                        )
                    }
                    FilledTonalIconButton(
                        onClick = { viewModel.setPaused(true) },
                        modifier = Modifier.size(48.dp).testTag("hud_pause_btn")
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = "Pause and Journal")
                    }
                }
            }

            // Ephemeral Subtitle Banner
            AnimatedVisibility(
                visible = progress.accessibility.subtitlesEnabled && subtitle != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.62f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = subtitle.orEmpty(),
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            // Bottom Controls: Left Virtual Joystick + Right Contextual Interact Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                FeltVirtualJoystick(
                    onVectorChanged = { jx, jy ->
                        viewModel.worldSimulation.joyX = jx
                        viewModel.worldSimulation.joyY = jy
                    }
                )

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!bridge.isNearHotspot && progress.accessibility.navigationFlowerTrail) {
                        Surface(
                            color = visualTheme.hudSurfaceColor.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                "Walk toward the golden ring",
                                style = MaterialTheme.typography.bodyMedium,
                                color = visualTheme.hudInkColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.openActiveSceneInteraction() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (bridge.isNearHotspot || progress.accessibility.highContrastPrompts) {
                                DustyRoseDeep
                            } else {
                                DustyRoseDeep.copy(alpha = 0.85f)
                            }
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("world_interact_btn")
                    ) {
                        Icon(
                            if (bridge.isNearHotspot) Icons.Default.AutoAwesome else Icons.Default.TouchApp,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(bridge.activeHotspotLabel ?: "Interact")
                    }
                }
            }
        }

        // 3. Active Mini-Game / Story Activity Overlay
        activeActivity?.let { scene ->
            when (scene.activityType) {
                ActivityType.RED_HANDS -> RedHandsActivity(
                    config = content.redHands,
                    husbandName = content.husbandAvatar.displayName,
                    wifeName = content.wifeAvatar.displayName,
                    onPopSfx = { viewModel.audioDirector.playSoftPop() },
                    onComplete = { skipped -> viewModel.completeCurrentScene(skipped) },
                    onDismiss = { viewModel.closeActiveSceneInteraction() }
                )
                ActivityType.SHADOW_ART -> ShadowArtActivity(
                    enabledPoses = content.enabledShadowPoses,
                    husbandName = content.husbandAvatar.displayName,
                    isWaitingRememberedMode = false,
                    onUnlockHeart = { viewModel.unlockFingerHeart() },
                    onComplete = { skipped -> viewModel.completeCurrentScene(skipped) },
                    onDismiss = { viewModel.closeActiveSceneInteraction() }
                )
                ActivityType.REMEMBERED_HEART -> ShadowArtActivity(
                    enabledPoses = listOf(ShadowPose.KOREAN_HEART),
                    husbandName = content.husbandAvatar.displayName,
                    isWaitingRememberedMode = true,
                    onUnlockHeart = { viewModel.unlockFingerHeart() },
                    onComplete = { skipped -> viewModel.completeCurrentScene(skipped) },
                    onDismiss = { viewModel.closeActiveSceneInteraction() }
                )
                ActivityType.MATH_TUITION -> MathTuitionActivity(
                    questions = content.mathQuestions,
                    husbandName = content.husbandAvatar.displayName,
                    onComplete = { skipped -> viewModel.completeCurrentScene(skipped) },
                    onDismiss = { viewModel.closeActiveSceneInteraction() }
                )
                ActivityType.RESULT_CARD_NINTH -> ResultCardActivity(
                    resultConfig = content.ninthResult,
                    isTenthDeparture = false,
                    husbandName = content.husbandAvatar.displayName,
                    wifeName = content.wifeAvatar.displayName,
                    onComplete = { skipped -> viewModel.completeCurrentScene(skipped) },
                    onDismiss = { viewModel.closeActiveSceneInteraction() }
                )
                ActivityType.RESULT_CARD_TENTH -> ResultCardActivity(
                    resultConfig = content.tenthResult,
                    isTenthDeparture = true,
                    husbandName = content.husbandAvatar.displayName,
                    wifeName = content.wifeAvatar.displayName,
                    onComplete = { skipped -> viewModel.completeCurrentScene(skipped) },
                    onDismiss = { viewModel.closeActiveSceneInteraction() }
                )
                ActivityType.WAITING_CALENDAR -> WaitingCalendarActivity(
                    husbandName = content.husbandAvatar.displayName,
                    onComplete = { skipped -> viewModel.completeCurrentScene(skipped) },
                    onDismiss = { viewModel.closeActiveSceneInteraction() }
                )
                ActivityType.CONFESSION_MOMENT -> ConfessionActivity(
                    confession = content.confession,
                    husbandName = content.husbandAvatar.displayName,
                    onTriggerBloom = { viewModel.triggerConfessionBloom() },
                    onComplete = { skipped -> viewModel.completeCurrentScene(skipped) },
                    onDismiss = { viewModel.closeActiveSceneInteraction() }
                )
                ActivityType.PHOTO_BOOTH -> PhotoBoothActivity(
                    wifeAvatar = content.wifeAvatar,
                    husbandAvatar = content.husbandAvatar,
                    linkedRealPhotoUri = content.brothersEngagements.firstOrNull { it.photoUri != null }?.photoUri
                        ?: content.parties.firstOrNull { it.photoUri != null }?.photoUri,
                    onCapture = { photo -> viewModel.saveKeepsakePhoto(photo) },
                    onComplete = { skipped -> viewModel.completeCurrentScene(skipped) },
                    onDismiss = { viewModel.closeActiveSceneInteraction() }
                )
                else -> NarrativeSceneActivity(
                    sceneId = scene,
                    content = content,
                    onPrologueUnfold = { viewModel.triggerPrologueUnfold() },
                    onComplete = { skipped -> viewModel.completeCurrentScene(skipped) },
                    onDismiss = { viewModel.closeActiveSceneInteraction() }
                )
            }
        }

        // 4. Pause & Memory Journal Overlay
        if (isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                StitchedPaperCard(modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp)) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Pause & Journal", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "${currentScene.chapter.title}: ${viewModel.sceneDisplayTitle(currentScene)}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = { viewModel.setPaused(false) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Resume Journey") }
                        OutlinedButton(
                            onClick = { viewModel.completeCurrentScene(skipped = true); viewModel.setPaused(false) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Skip to Next Memory") }
                        OutlinedButton(
                            onClick = { viewModel.setPaused(false); onOpenChapters() },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Chapter Select") }
                        OutlinedButton(
                            onClick = { viewModel.setPaused(false); onOpenAlbum() },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Keepsake Album (${progress.keepsakeAlbum.size})") }
                        OutlinedButton(
                            onClick = { viewModel.setPaused(false); onOpenSettings() },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Accessibility & Audio") }
                        TextButton(
                            onClick = { viewModel.setPaused(false); onExitToTitle() },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Return to Title Screen") }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeltVirtualJoystick(
    onVectorChanged: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadiusPx = 95f

    Box(
        modifier = Modifier
            .size(124.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onVectorChanged(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onVectorChanged(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val next = knobOffset + dragAmount
                        val dist = hypot(next.x, next.y)
                        knobOffset = if (dist > maxRadiusPx) {
                            Offset(next.x / dist * maxRadiusPx, next.y / dist * maxRadiusPx)
                        } else {
                            next
                        }
                        onVectorChanged(
                            (knobOffset.x / maxRadiusPx).coerceIn(-1f, 1f),
                            (knobOffset.y / maxRadiusPx).coerceIn(-1f, 1f)
                        )
                    }
                )
            }
            .testTag("virtual_joystick"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseR = size.minDimension * 0.44f
            drawCircle(
                color = CreamPaperLight.copy(alpha = 0.52f),
                radius = baseR,
                center = center
            )
            drawCircle(
                color = StitchedThread.copy(alpha = 0.85f),
                radius = baseR - 6f,
                center = center,
                style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f))
            )
            drawCircle(
                color = DustyRoseDeep.copy(alpha = 0.88f),
                radius = 24.dp.toPx(),
                center = center + knobOffset
            )
        }
    }
}
