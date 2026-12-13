package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TitleScreen(
    content: MemoryContentConfig,
    progress: PlayerProgressState,
    onContinue: () -> Unit,
    onNewGame: () -> Unit,
    onOpenChapters: () -> Unit,
    onOpenAlbum: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMemoryStudio: () -> Unit
) {
    var showResetWarning by remember { mutableStateOf(false) }

    val heroDrawable = when (progress.currentSceneId.chapter) {
        ChapterId.PROLOGUE -> R.drawable.img_prologue_flower
        ChapterId.SCHOOL -> R.drawable.img_school_diorama
        ChapterId.WAITING -> R.drawable.img_waiting_diorama
        ChapterId.REUNION, ChapterId.FINALE -> R.drawable.img_reunion_diorama
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(heroDrawable),
            contentDescription = "Handcrafted diorama background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.28f),
                            Color.Black.copy(alpha = 0.55f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            StitchedPaperCard(
                modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
                containerColor = CreamPaperLight.copy(alpha = 0.95f)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = content.gameTitle,
                        style = MaterialTheme.typography.displayLarge,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = content.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = DustyRoseDeep,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "An interactive 3D memory world crafted for ${content.wifeAvatar.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(6.dp))

                    Button(
                        onClick = onContinue,
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("title_continue_btn")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (progress.hasStartedStory) "Continue (${progress.currentSceneId.code})" else "Begin Memory Journey")
                    }

                    if (progress.hasStartedStory) {
                        OutlinedButton(
                            onClick = { showResetWarning = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("title_new_game_btn")
                        ) {
                            Text("Start From Prologue")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onOpenChapters,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("title_chapters_btn")
                        ) {
                            Icon(Icons.Default.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Chapters")
                        }
                        FilledTonalButton(
                            onClick = onOpenAlbum,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("title_album_btn")
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Album")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("title_settings_btn")
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Accessibility")
                        }
                        if (!progress.giftBuildMode) {
                            TextButton(
                                onClick = onOpenMemoryStudio,
                                modifier = Modifier.weight(1f).height(48.dp).testTag("title_studio_btn")
                            ) {
                                Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Memory Studio")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetWarning) {
        AlertDialog(
            onDismissRequest = { showResetWarning = false },
            title = { Text("Start New Journey?") },
            text = { Text("This returns your story checkpoint to the First Flower prologue. Your Keepsake Album and Memory Studio personalization will remain safe.") },
            confirmButton = {
                Button(onClick = {
                    showResetWarning = false
                    onNewGame()
                }) { Text("Start Fresh") }
            },
            dismissButton = {
                TextButton(onClick = { showResetWarning = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterSelectScreen(
    content: MemoryContentConfig,
    progress: PlayerProgressState,
    isSceneEnabled: (SceneId) -> Boolean,
    sceneTitle: (SceneId) -> String,
    onSelectScene: (SceneId) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chapters & Memories") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CreamPaper)
            )
        },
        containerColor = CreamPaper
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            ChapterId.entries.forEach { chapter ->
                item {
                    val accent = when (chapter) {
                        ChapterId.PROLOGUE -> WarmGoldStitch
                        ChapterId.SCHOOL -> SchoolSage
                        ChapterId.WAITING -> WaitingSlate
                        ChapterId.REUNION -> ReunionPeach
                        ChapterId.FINALE -> ReunionGolden
                    }
                    Surface(
                        color = accent.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(chapter.title, style = MaterialTheme.typography.titleLarge)
                                Text(chapter.subtitle, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (chapter == ChapterId.WAITING) {
                                AssistChip(onClick = {}, label = { Text("Observer Mode") })
                            }
                        }
                    }
                }
                val scenes = SceneId.entries.filter { it.chapter == chapter && isSceneEnabled(it) }
                items(scenes, key = { it.name }) { scene ->
                    val completed = scene in progress.completedSceneIds
                    val skipped = scene in progress.skippedSceneIds
                    val isCurrent = scene == progress.currentSceneId
                    StitchedPaperCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectScene(scene) }
                            .testTag("chapter_scene_${scene.code}"),
                        containerColor = if (isCurrent) CreamPaperWarm else CreamPaperLight
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${scene.code} • ${sceneTitle(scene)}", style = MaterialTheme.typography.titleMedium)
                                Text(scene.defaultLocation, style = MaterialTheme.typography.bodyMedium)
                            }
                            when {
                                completed -> Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = SchoolSage)
                                skipped -> Icon(Icons.Default.FastForward, contentDescription = "Skipped", tint = WaitingSlate)
                                isCurrent -> Icon(Icons.Default.PlayCircle, contentDescription = "Current", tint = DustyRoseDeep)
                                else -> Icon(Icons.Default.ChevronRight, contentDescription = "Play", tint = MutedPlumInk)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeepsakeAlbumScreen(
    photos: List<KeepsakePhoto>,
    onDeletePhoto: (String) -> Unit,
    onBack: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Keepsake Album") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CreamPaper)
            )
        },
        containerColor = CreamPaper
    ) { padding ->
        if (photos.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                StitchedPaperCard {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(48.dp), tint = DustyRoseDeep)
                        Text("No Keepsakes Yet", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Snapshots captured at the Floral Photo Booth in Chapter III will appear here like Polaroid keepsakes.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(170.dp),
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(photos, key = { it.id }) { photo ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        shadowElevation = 4.dp
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            ) {
                                if (photo.linkedRealPhotoUri != null) {
                                    AsyncImage(
                                        model = photo.linkedRealPhotoUri,
                                        contentDescription = photo.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(R.drawable.img_reunion_diorama),
                                        contentDescription = photo.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Text(photo.poseLabel, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                            Text(formatter.format(Date(photo.timestampMillis)), style = MaterialTheme.typography.bodyMedium)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                IconButton(onClick = { onDeletePhoto(photo.id) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete keepsake")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    progress: PlayerProgressState,
    onUpdateAccessibility: ((AccessibilitySettings) -> AccessibilitySettings) -> Unit,
    onUpdateAudio: ((AudioSettings) -> AudioSettings) -> Unit,
    onToggleGiftMode: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val acc = progress.accessibility
    val aud = progress.audio

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Accessibility & Audio") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CreamPaper)
            )
        },
        containerColor = CreamPaper
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StitchedPaperCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Controls Reference", style = MaterialTheme.typography.titleLarge)
                    Text("• Left Stitched Pad: Move gently across the 3D felt world", style = MaterialTheme.typography.bodyMedium)
                    Text("• Right Area Drag: Orbit camera around you", style = MaterialTheme.typography.bodyMedium)
                    Text("• Interact Pill: Activate glowing memory spots or mini-games", style = MaterialTheme.typography.bodyMedium)
                    Text("• Skip: Available in every mini-game and cutscene without losing story progress", style = MaterialTheme.typography.bodyMedium)
                }
            }

            StitchedPaperCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Comfort & Assistance", style = MaterialTheme.typography.titleLarge)
                    SettingSwitch("Reduced Motion", "Soften wind & camera transitions", acc.reducedMotion) { v ->
                        onUpdateAccessibility { it.copy(reducedMotion = v) }
                    }
                    SettingSwitch("Flower Navigation Trail", "Show gentle trail guidance", acc.navigationFlowerTrail) { v ->
                        onUpdateAccessibility { it.copy(navigationFlowerTrail = v) }
                    }
                    SettingSwitch("Gesture Assist", "Generous timing & pose alignment aid", acc.gestureAssist) { v ->
                        onUpdateAccessibility { it.copy(gestureAssist = v) }
                    }
                    SettingSwitch("Subtitles & Audio Captions", "Show scene mood captions", acc.subtitlesEnabled) { v ->
                        onUpdateAccessibility { it.copy(subtitlesEnabled = v) }
                    }
                    SettingSwitch("High Contrast Prompts", "Stronger contrast on HUD pills", acc.highContrastPrompts) { v ->
                        onUpdateAccessibility { it.copy(highContrastPrompts = v) }
                    }
                    Text("Text Size: ${(acc.textScale * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
                    Slider(
                        value = acc.textScale,
                        onValueChange = { s -> onUpdateAccessibility { it.copy(textScale = s) } },
                        valueRange = 0.85f..1.35f
                    )
                    Text("Camera Sensitivity: ${String.format(Locale.US, "%.1fx", acc.cameraSensitivity)}", style = MaterialTheme.typography.titleMedium)
                    Slider(
                        value = acc.cameraSensitivity,
                        onValueChange = { s -> onUpdateAccessibility { it.copy(cameraSensitivity = s) } },
                        valueRange = 0.5f..2.0f
                    )
                }
            }

            StitchedPaperCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sound & Music", style = MaterialTheme.typography.titleLarge)
                    SettingSwitch("Mute All Audio", "Silence music box & SFX", aud.muted) { v ->
                        onUpdateAudio { it.copy(muted = v) }
                    }
                    Text("Master Volume", style = MaterialTheme.typography.bodyMedium)
                    Slider(value = aud.masterVolume, onValueChange = { v -> onUpdateAudio { it.copy(masterVolume = v) } })
                    Text("Music Box & Piano", style = MaterialTheme.typography.bodyMedium)
                    Slider(value = aud.musicVolume, onValueChange = { v -> onUpdateAudio { it.copy(musicVolume = v) } })
                    Text("SFX & Felt Pops", style = MaterialTheme.typography.bodyMedium)
                    Slider(value = aud.sfxVolume, onValueChange = { v -> onUpdateAudio { it.copy(sfxVolume = v) } })
                }
            }

            StitchedPaperCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Presentation Mode", style = MaterialTheme.typography.titleLarge)
                    SettingSwitch(
                        "Gift Build Mode",
                        "Hide Memory Studio button on Title Screen when presenting as an anniversary gift",
                        progress.giftBuildMode,
                        onToggleGiftMode
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
