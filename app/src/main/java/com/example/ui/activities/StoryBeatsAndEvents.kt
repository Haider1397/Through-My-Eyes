package com.example.ui.activities

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun ResultCardActivity(
    resultConfig: ResultCardConfig,
    isTenthDeparture: Boolean,
    husbandName: String,
    wifeName: String,
    onComplete: (skipped: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var inspectedCards by remember { mutableStateOf(false) }
    var playfulGrabbed by remember { mutableStateOf(false) }
    var chaseRunning by remember { mutableStateOf(false) }
    var chaseSecondsLeft by remember { mutableIntStateOf(15) }

    LaunchedEffect(chaseRunning) {
        if (chaseRunning) {
            while (chaseSecondsLeft > 0) {
                delay(1000)
                chaseSecondsLeft--
            }
            playfulGrabbed = true
            chaseRunning = false
        }
    }

    ActivityModalShell(
        title = "${resultConfig.yearLabel} Result Board",
        subtitle = if (isTenthDeparture) "The familiar joke returns before paths diverge" else "Noticeboard • Two folded paper cards",
        onSkip = { onComplete(true) },
        onClose = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Husband's Result Card
                StitchedPaperCard(
                    modifier = Modifier.weight(1f),
                    containerColor = CreamPaperWarm
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(husbandName, style = MaterialTheme.typography.titleMedium, color = DustyRoseDeep)
                        if (resultConfig.symbolicOnly) {
                            Text(resultConfig.husbandSummary, style = MaterialTheme.typography.bodyMedium)
                        } else {
                            resultConfig.rows.forEach { row ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(row.subject, style = MaterialTheme.typography.bodyMedium)
                                    Text(row.husbandMarks, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
                // Wife's Result Card
                StitchedPaperCard(
                    modifier = Modifier.weight(1f),
                    containerColor = CreamPaperWarm
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(wifeName, style = MaterialTheme.typography.titleMedium)
                        if (resultConfig.symbolicOnly) {
                            Text(resultConfig.wifeSummary, style = MaterialTheme.typography.bodyMedium)
                        } else {
                            resultConfig.rows.forEach { row ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(row.subject, style = MaterialTheme.typography.bodyMedium)
                                    Text(row.wifeMarks, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            Text(
                "$husbandName looks between both cards and grins proudly: \"${resultConfig.teasingLine}\"",
                style = MaterialTheme.typography.bodyLarge
            )

            if (!isTenthDeparture && !playfulGrabbed) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { inspectedCards = true; playfulGrabbed = true },
                        modifier = Modifier.weight(1f)
                    ) { Text("Take Duplicate Copy") }
                    Button(
                        onClick = { chaseRunning = true },
                        enabled = !chaseRunning,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (chaseRunning) "Catching him (${chaseSecondsLeft}s)..." else "Playful Chase!")
                    }
                }
                if (chaseRunning) {
                    Button(
                        onClick = {
                            playfulGrabbed = true
                            chaseRunning = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Tag $husbandName & Grab Card!") }
                }
            }

            if (playfulGrabbed) {
                Text(
                    "He dodged once, then let you take the card — both laughing!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DustyRoseDeep
                )
            }

            if (isTenthDeparture) {
                Text(
                    "As afternoon light fades, desks empty and bags are packed. At the fork in the path, your routes quietly separate for a time.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = { onComplete(false) },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("result_card_continue")
            ) {
                Text(if (isTenthDeparture) "Walk to the Fork & Enter Chapter II" else "Keep Result Memory & Continue")
            }
        }
    }
}

@Composable
fun WaitingCalendarActivity(
    husbandName: String,
    onComplete: (skipped: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val seasons = listOf(
        "Month 1–3 • Quiet Rain on the Window" to "A single closed chenille bud rests by the sill.",
        "Month 4–6 • Crisp Autumn Wind" to "The clock ticks steadily; he glances at the school notebook.",
        "Month 7–10 • Mist Across the Hills" to "Same window frame, quieter afternoons.",
        "Month 11–14 • First Year Complete" to "A faint memory echo of shared laughter by the bench.",
        "Month 15–19 • Passing Seasons" to "Rain clears into cool silver daylight.",
        "Month 20–24 • Approaching Encounter" to "A soft amber warmth glows outside — a rare meeting draws near."
    )
    var stepIndex by remember { mutableIntStateOf(0) }
    var notebookEchoOpen by remember { mutableStateOf(false) }

    ActivityModalShell(
        title = "Time Passes",
        subtitle = "Two years told through seasons, never forced waiting",
        onSkip = { onComplete(true) },
        onClose = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.img_waiting_diorama),
                    contentDescription = "Waiting window and mist diorama",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(WaitingSlate.copy(alpha = 0.25f))
                        .padding(14.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Surface(color = WaitingMist.copy(alpha = 0.92f), shape = RoundedCornerShape(12.dp)) {
                        Text(
                            seasons[stepIndex].first,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Text(seasons[stepIndex].second, style = MaterialTheme.typography.bodyLarge)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { notebookEchoOpen = !notebookEchoOpen },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Notebook Echo")
                }
                Button(
                    onClick = {
                        if (stepIndex < seasons.lastIndex) stepIndex++
                        else onComplete(false)
                    },
                    modifier = Modifier.weight(1f).testTag("turn_calendar_page_btn")
                ) {
                    Text(if (stepIndex < seasons.lastIndex) "Turn Calendar Page" else "Continue to Meetings")
                }
            }

            AnimatedVisibility(visible = notebookEchoOpen) {
                StitchedPaperCard(containerColor = CreamPaperWarm) {
                    Text(
                        "Brief warm echo: two desks side by side in afternoon sunlight, a pencil sketch in the margin.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ConfessionActivity(
    confession: ConfessionConfig,
    husbandName: String,
    onTriggerBloom: () -> Unit,
    onComplete: (skipped: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var revealed by remember { mutableStateOf(false) }

    ActivityModalShell(
        title = "Everything Changes",
        subtitle = "${confession.method.label} • ${confession.locationName}",
        onSkip = {
            onTriggerBloom()
            onComplete(true)
        },
        onClose = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(if (revealed) R.drawable.img_reunion_diorama else R.drawable.img_waiting_diorama),
                    contentDescription = "Emotional transformation diorama",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (!revealed) {
                Text(
                    "$husbandName pauses and steadies his breath beside the ${confession.locationName}.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Button(
                    onClick = {
                        revealed = true
                        onTriggerBloom()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("reveal_confession_btn")
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Activate Confession Moment")
                }
            } else {
                StitchedPaperCard(containerColor = CreamPaperWarm) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (confession.confessionWords.isBlank()) "(Silent symbolic moment — he finally expresses his feelings)"
                            else "\"${confession.confessionWords}\"",
                            style = MaterialTheme.typography.titleLarge.copy(fontStyle = FontStyle.Italic)
                        )
                        Text(
                            "A single flower opens, and a wave of peach, blossom, and gold sweeps across the entire 3D world.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Button(
                    onClick = { onComplete(false) },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("confession_continue_btn")
                ) { Text("Walk Through the Renewed World") }
            }
        }
    }
}

@Composable
fun PhotoBoothActivity(
    wifeAvatar: AvatarAppearance,
    husbandAvatar: AvatarAppearance,
    linkedRealPhotoUri: String?,
    onCapture: (KeepsakePhoto) -> Unit,
    onComplete: (skipped: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val poses = listOf("Korean Finger Heart", "Side-by-Side Smile", "Holding Chenille Bouquet")
    var selectedPose by remember { mutableStateOf(poses.first()) }
    var captured by remember { mutableStateOf(false) }
    var showRealDissolve by remember { mutableStateOf(false) }
    val realAlpha by animateFloatAsState(
        targetValue = if (showRealDissolve && linkedRealPhotoUri != null) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "real_photo_dissolve"
    )

    ActivityModalShell(
        title = "A Photograph of Us",
        subtitle = "Floral Photo Backdrop • Local Keepsake Album",
        onSkip = { onComplete(true) },
        onClose = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Polaroid Frame
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_reunion_diorama),
                            contentDescription = "Floral photo booth backdrop",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Mini stylized felt portrait overlay
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalArrangement = Arrangement.spacedBy(22.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniDollBadge(husbandAvatar.displayName, Color(0xFFF5D18A))
                            Icon(Icons.Default.Favorite, contentDescription = null, tint = DustyRoseDeep, modifier = Modifier.size(28.dp))
                            MiniDollBadge(wifeAvatar.displayName, Color(0xFFF2B6A0))
                        }
                        if (linkedRealPhotoUri != null && realAlpha > 0.01f) {
                            AsyncImage(
                                model = linkedRealPhotoUri,
                                contentDescription = "Linked real photograph",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().alpha(realAlpha)
                            )
                        }
                    }
                    Text(
                        "${husbandAvatar.displayName} & ${wifeAvatar.displayName} • $selectedPose",
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (!captured) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    poses.forEach { pose ->
                        FilterChip(
                            selected = selectedPose == pose,
                            onClick = { selectedPose = pose },
                            label = { Text(pose, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Button(
                    onClick = {
                        captured = true
                        onCapture(
                            KeepsakePhoto(
                                id = "photo_${System.currentTimeMillis()}",
                                title = "Memory Photograph",
                                sceneCode = "III-04",
                                poseLabel = selectedPose,
                                timestampMillis = System.currentTimeMillis(),
                                linkedRealPhotoUri = linkedRealPhotoUri
                            )
                        )
                        if (linkedRealPhotoUri != null) showRealDissolve = true
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("capture_photo_btn")
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Capture Keepsake Polaroid")
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (linkedRealPhotoUri != null) {
                        OutlinedButton(
                            onClick = { showRealDissolve = !showRealDissolve },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (showRealDissolve) "View Virtual" else "Dissolve to Real Photo") }
                    } else {
                        OutlinedButton(
                            onClick = { captured = false },
                            modifier = Modifier.weight(1f)
                        ) { Text("Retake Pose") }
                    }
                    Button(
                        onClick = { onComplete(false) },
                        modifier = Modifier.weight(1f).testTag("photo_continue_btn")
                    ) { Text("Save to Album & Continue") }
                }
            }
        }
    }
}

@Composable
private fun MiniDollBadge(name: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(color)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(name.take(1).uppercase(), style = MaterialTheme.typography.titleLarge, color = DarkPlumInk)
        }
        Spacer(Modifier.height(4.dp))
        Surface(color = Color.White.copy(alpha = 0.85f), shape = RoundedCornerShape(8.dp)) {
            Text(name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
        }
    }
}

@Composable
fun NarrativeSceneActivity(
    sceneId: SceneId,
    content: MemoryContentConfig,
    onPrologueUnfold: () -> Unit,
    onComplete: (skipped: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var stepDone by remember { mutableStateOf(false) }

    val (title, subtitle, body, actionLabel) = when (sceneId) {
        SceneId.INTRO_FIRST_FLOWER -> Quad(
            "The First Flower",
            "Prologue • Memory Space",
            "A single cream chenille flower glows softly in the dark velvet space. Touch its stem to unroll the felt hills and stitched path of his memory.",
            if (stepDone) "Walk Into School Days" else "Touch the Chenille Flower"
        )
        SceneId.I_01_SCHOOL_WALK, SceneId.I_06_SECOND_YEAR -> Quad(
            if (sceneId == SceneId.I_06_SECOND_YEAR) "Another Year of Little Things" else "School Walk",
            "${content.schoolName} • Warm Afternoon",
            "You sit together on the wooden bench while butterflies drift past. Tiny chenille flowers bloom wherever your footsteps walk side by side.",
            "Continue Along the Path"
        )
        SceneId.I_07_TUITION_PARTY -> Quad(
            "The Tuition Party",
            "${content.schoolName} • Decorated Classroom",
            "Desks are pushed aside for handmade paper bunting, pastel balloons, and snacks. Everything ordinary feels bright together.",
            "Save Party Memory"
        )
        SceneId.II_01_EMPTY_PATH -> Quad(
            "The Empty Path",
            "Memory Observer Mode",
            "You touch the cool wooden bench. For a few warm seconds, a translucent echo shows both of you sitting together in school sunlight—then mist returns.",
            "Continue"
        )
        SceneId.II_03A_RARE_MEETING_1,
        SceneId.II_03B_RARE_MEETING_2,
        SceneId.II_03C_RARE_MEETING_3,
        SceneId.II_03D_RARE_MEETING_4 -> {
            val slot = content.rareEncounters.find { it.sceneId == sceneId }
            Quad(
                slot?.title ?: sceneId.defaultTitle,
                "${slot?.venueName ?: "Encounter"} ${if (!slot?.dateLabel.isNullOrBlank()) "• ${slot?.dateLabel}" else ""}",
                "For a brief moment you step out of observer mist. Isolated amber warmth lights the ground around you both before paths part again.\n${slot?.optionalWords?.takeIf { it.isNotBlank() } ?: ""}",
                "End Brief Encounter"
            )
        }
        SceneId.II_05_HOPE_RETURNING -> Quad(
            "A Little Hope",
            "Clearing Skies",
            "The slate clouds thin. A single chenille bud opens at the edge of the path, glowing softly toward what comes next.",
            "Follow the Opening Blossoms"
        )
        SceneId.III_02_HAPPY_ANTICIPATION -> Quad(
            "Waiting, But Happily",
            "Sunlit Preparation Room",
            "The same clock ticks—this time in golden sunlight. Help ${content.husbandAvatar.displayName} pick an outfit and straighten his collar with eager anticipation.",
            "Head to the Celebration"
        )
        SceneId.III_03_BROTHERS_ENGAGEMENTS -> {
            val eng = content.brothersEngagements.firstOrNull { it.enabled }
            Quad(
                eng?.eventTitle ?: "Her Brothers' Engagements",
                "IMPORTANT: ${eng?.relationLabel ?: "Her Brother's Engagement"} • ${eng?.venueName ?: "Family Stage"}",
                "Amid peach drapery, floral arches, and guests, ${content.husbandAvatar.displayName} spots you across the room and the light gently warms around you.\n\n${eng?.note ?: ""}",
                "Continue to Photographs"
            )
        }
        SceneId.III_05A_PARTY_1, SceneId.III_05B_PARTY_2, SceneId.III_05C_PARTY_3 -> {
            val party = content.parties.find { it.sceneId == sceneId }
            Quad(
                party?.title ?: sceneId.defaultTitle,
                party?.venueName ?: "Celebration Venue",
                party?.activityNote?.ifBlank { "Walking together amid warm lanterns and easy laughter." } ?: "Walking together amid warm lanterns.",
                "Continue"
            )
        }
        SceneId.III_06_YEAR_OF_MOMENTS -> Quad(
            "The Year of Little Moments",
            "Renewed Memory World",
            "The empty bench is shared again, the clock means anticipation, and the old result card is an affectionate keepsake. A glowing flower trail climbs Memory Hill.",
            "Ascend Memory Hill"
        )
        SceneId.END_FINALE -> Quad(
            content.finale.closingTitle,
            content.finale.weddingAnniversaryDate,
            content.finale.letterText,
            "Complete & Unlock Free Replay"
        )
        else -> Quad(sceneId.defaultTitle, sceneId.defaultLocation, sceneId.defaultPrompt, "Continue")
    }

    ActivityModalShell(
        title = title,
        subtitle = subtitle,
        onSkip = { onComplete(true) },
        onClose = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (sceneId == SceneId.INTRO_FIRST_FLOWER || sceneId == SceneId.END_FINALE) {
                Image(
                    painter = painterResource(
                        if (sceneId == SceneId.INTRO_FIRST_FLOWER) R.drawable.img_prologue_flower
                        else R.drawable.img_reunion_diorama
                    ),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(18.dp))
                )
            }
            if (sceneId == SceneId.III_03_BROTHERS_ENGAGEMENTS) {
                Surface(
                    color = ReunionPeach.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Event Label: Her Brothers' Engagements (Family Celebrations)",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            StitchedPaperCard(containerColor = CreamPaperWarm) {
                Text(
                    body,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Button(
                onClick = {
                    if (sceneId == SceneId.INTRO_FIRST_FLOWER && !stepDone) {
                        stepDone = true
                        onPrologueUnfold()
                    } else {
                        onComplete(false)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("narrative_action_btn")
            ) {
                Text(actionLabel)
            }
        }
    }
}

private data class Quad(val a: String, val b: String, val c: String, val d: String)
