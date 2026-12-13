package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.launch

private enum class StudioTab(val label: String) {
    COUPLE("Couple"),
    TIMELINE("Timeline"),
    RESULTS_MATH("Results & Math"),
    EVENTS("Waiting & Events"),
    FINALE_EXPORT("Finale & Backup"),
    VALIDATE("Validate")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryStudioScreen(
    viewModel: GameViewModel,
    onPreviewScene: (SceneId) -> Unit,
    onBack: () -> Unit
) {
    val content by viewModel.contentConfig.collectAsState()
    val progress by viewModel.progress.collectAsState()
    var activeTab by remember { mutableStateOf(StudioTab.COUPLE) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var exportMessage by remember { mutableStateOf<String?>(null) }

    // Photo Picker launcher (Zero-permission Android Photo Picker)
    var photoTargetSetter by remember { mutableStateOf<((String) -> Unit)?>(null) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            photoTargetSetter?.invoke(uri.toString())
        }
        photoTargetSetter = null
    }

    fun launchPhotoPicker(onPicked: (String) -> Unit) {
        photoTargetSetter = onPicked
        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Memory Studio") },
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
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ScrollableTabRow(
                selectedTabIndex = activeTab.ordinal,
                containerColor = CreamPaperLight,
                edgePadding = 12.dp
            ) {
                StudioTab.entries.forEach { tab ->
                    Tab(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        text = { Text(tab.label) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeTab) {
                    StudioTab.COUPLE -> CoupleEditorTab(content, viewModel)
                    StudioTab.TIMELINE -> TimelineEditorTab(content, viewModel, onPreviewScene)
                    StudioTab.RESULTS_MATH -> ResultsAndMathEditorTab(content, viewModel)
                    StudioTab.EVENTS -> EventsEditorTab(content, viewModel, ::launchPhotoPicker)
                    StudioTab.FINALE_EXPORT -> FinaleAndExportTab(
                        content = content,
                        progress = progress,
                        viewModel = viewModel,
                        onPickFinalPhoto = {
                            launchPhotoPicker { uri ->
                                viewModel.updateContentConfig { it.copy(finale = it.finale.copy(finalPhotoUri = uri)) }
                            }
                        },
                        onExport = {
                            scope.launch {
                                val exported = viewModel.exportJson()
                                exportMessage = "JSON backup ready (${exported.length} chars) saved locally."
                            }
                        },
                        exportMessage = exportMessage
                    )
                    StudioTab.VALIDATE -> ValidationTab(viewModel.validateContent())
                }
            }
        }
    }
}

@Composable
private fun CoupleEditorTab(content: MemoryContentConfig, viewModel: GameViewModel) {
    StitchedPaperCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Story & School Identity", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = content.gameTitle,
                onValueChange = { v -> viewModel.updateContentConfig { it.copy(gameTitle = v) } },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = content.schoolName,
                onValueChange = { v -> viewModel.updateContentConfig { it.copy(schoolName = v) } },
                label = { Text("School / Tuition Name") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    AvatarCardEditor("Wife Avatar (Playable)", content.wifeAvatar) { updated ->
        viewModel.updateContentConfig { it.copy(wifeAvatar = updated) }
    }
    AvatarCardEditor("Husband Avatar (Companion)", content.husbandAvatar) { updated ->
        viewModel.updateContentConfig { it.copy(husbandAvatar = updated) }
    }
}

@Composable
private fun AvatarCardEditor(
    heading: String,
    avatar: AvatarAppearance,
    onChange: (AvatarAppearance) -> Unit
) {
    val accentChoices = listOf("#D99CAC", "#A9C69A", "#73869B", "#F2B6A0", "#BDB0DE", "#F5D18A")
    StitchedPaperCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(heading, style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = avatar.displayName,
                onValueChange = { onChange(avatar.copy(displayName = it)) },
                label = { Text("Display Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Hair Style", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HairStyle.entries.forEach { style ->
                    FilterChip(
                        selected = avatar.hairStyle == style,
                        onClick = { onChange(avatar.copy(hairStyle = style)) },
                        label = { Text(style.name.take(5)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Wear Glasses", style = MaterialTheme.typography.titleMedium)
                Switch(checked = avatar.hasGlasses, onCheckedChange = { onChange(avatar.copy(hasGlasses = it)) })
            }
            Text("Outfit Accent", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                accentChoices.forEach { hex ->
                    val parsed = Color(android.graphics.Color.parseColor(hex))
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(parsed)
                            .clickable { onChange(avatar.copy(outfitAccentHex = hex)) }
                    ) {
                        if (avatar.outfitAccentHex == hex) {
                            Icon(Icons.Default.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.align(Alignment.Center))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineEditorTab(
    content: MemoryContentConfig,
    viewModel: GameViewModel,
    onPreviewScene: (SceneId) -> Unit
) {
    StitchedPaperCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Scene Preview & Optional Slots", style = MaterialTheme.typography.titleLarge)
            Text("Jump directly to any scene in 3D or toggle optional Waiting / Party slots.", style = MaterialTheme.typography.bodyMedium)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Second-Year Result Callbacks", style = MaterialTheme.typography.titleMedium)
                Switch(
                    checked = content.secondYearCallbacksEnabled,
                    onCheckedChange = { v -> viewModel.updateContentConfig { it.copy(secondYearCallbacksEnabled = v) } }
                )
            }
        }
    }
    SceneId.entries.forEach { scene ->
        val enabled = viewModel.isSceneEnabled(scene, content)
        StitchedPaperCard {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${scene.code} • ${viewModel.sceneDisplayTitle(scene, content)}", style = MaterialTheme.typography.titleMedium)
                    Text("${scene.chapter.title} • ${if (enabled) "Enabled" else "Disabled"}", style = MaterialTheme.typography.bodyMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (scene.isOptionalSlot) {
                        Switch(
                            checked = enabled,
                            onCheckedChange = { check ->
                                viewModel.updateContentConfig { cfg ->
                                    cfg.copy(
                                        rareEncounters = cfg.rareEncounters.map { if (it.sceneId == scene) it.copy(enabled = check) else it },
                                        parties = cfg.parties.map { if (it.sceneId == scene) it.copy(enabled = check) else it }
                                    )
                                }
                            }
                        )
                    }
                    TextButton(onClick = { onPreviewScene(scene) }) { Text("Preview") }
                }
            }
        }
    }
}

@Composable
private fun ResultsAndMathEditorTab(content: MemoryContentConfig, viewModel: GameViewModel) {
    StitchedPaperCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Ninth & Tenth Class Result Cards", style = MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Symbolic Mode (Hide Specific Marks)", style = MaterialTheme.typography.titleMedium)
                Switch(
                    checked = content.ninthResult.symbolicOnly,
                    onCheckedChange = { sym ->
                        viewModel.updateContentConfig {
                            it.copy(
                                ninthResult = it.ninthResult.copy(symbolicOnly = sym),
                                tenthResult = it.tenthResult.copy(symbolicOnly = sym)
                            )
                        }
                    }
                )
            }
            OutlinedTextField(
                value = content.ninthResult.teasingLine,
                onValueChange = { line ->
                    viewModel.updateContentConfig { it.copy(ninthResult = it.ninthResult.copy(teasingLine = line)) }
                },
                label = { Text("Ninth-Class Teasing Line") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = content.tenthResult.teasingLine,
                onValueChange = { line ->
                    viewModel.updateContentConfig { it.copy(tenthResult = it.tenthResult.copy(teasingLine = line)) }
                },
                label = { Text("Tenth-Class Teasing Line") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    StitchedPaperCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Mathematics Questions (${content.mathQuestions.size})", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = {
                    val newQ = MathQuestion(
                        id = "math_${System.currentTimeMillis()}",
                        type = MathQuestionType.NUMERIC,
                        prompt = "What is 8 × 7?",
                        answer = "56",
                        hint = "Count seven eights."
                    )
                    viewModel.updateContentConfig { it.copy(mathQuestions = it.mathQuestions + newQ) }
                }) { Text("+ Add") }
            }
            content.mathQuestions.forEachIndexed { idx, q ->
                OutlinedTextField(
                    value = q.prompt,
                    onValueChange = { p ->
                        val updated = content.mathQuestions.toMutableList()
                        updated[idx] = q.copy(prompt = p)
                        viewModel.updateContentConfig { it.copy(mathQuestions = updated) }
                    },
                    label = { Text("Question ${idx + 1} (Ans: ${q.answer})") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun EventsEditorTab(
    content: MemoryContentConfig,
    viewModel: GameViewModel,
    onPickPhoto: ((String) -> Unit) -> Unit
) {
    StitchedPaperCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Confession Scene (III-01)", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ConfessionMethod.entries.forEach { method ->
                    FilterChip(
                        selected = content.confession.method == method,
                        onClick = { viewModel.updateContentConfig { it.copy(confession = it.confession.copy(method = method)) } },
                        label = { Text(method.label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            OutlinedTextField(
                value = content.confession.locationName,
                onValueChange = { loc -> viewModel.updateContentConfig { it.copy(confession = it.confession.copy(locationName = loc)) } },
                label = { Text("Confession Location") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = content.confession.confessionWords,
                onValueChange = { w -> viewModel.updateContentConfig { it.copy(confession = it.confession.copy(confessionWords = w)) } },
                label = { Text("Actual Words (Leave blank for silent symbolic)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
        }
    }

    StitchedPaperCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Her Brothers' Engagements (III-03)", style = MaterialTheme.typography.titleLarge)
            Text("Explicitly labelled as her brothers' engagements — never the couple's own.", style = MaterialTheme.typography.bodyMedium)
            content.brothersEngagements.forEachIndexed { idx, slot ->
                OutlinedTextField(
                    value = slot.eventTitle,
                    onValueChange = { t ->
                        val list = content.brothersEngagements.toMutableList()
                        list[idx] = slot.copy(eventTitle = t)
                        viewModel.updateContentConfig { it.copy(brothersEngagements = list) }
                    },
                    label = { Text("Event ${idx + 1} (${slot.relationLabel})") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(onClick = {
                    onPickPhoto { uri ->
                        val list = content.brothersEngagements.toMutableList()
                        list[idx] = slot.copy(photoUri = uri)
                        viewModel.updateContentConfig { it.copy(brothersEngagements = list) }
                    }
                }) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (slot.photoUri == null) "Attach Real Photo (Optional)" else "Photo Attached ✓")
                }
            }
        }
    }
}

@Composable
private fun FinaleAndExportTab(
    content: MemoryContentConfig,
    progress: PlayerProgressState,
    viewModel: GameViewModel,
    onPickFinalPhoto: () -> Unit,
    onExport: () -> Unit,
    exportMessage: String?
) {
    StitchedPaperCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Anniversary Finale Letter", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = content.finale.closingTitle,
                onValueChange = { t -> viewModel.updateContentConfig { it.copy(finale = it.finale.copy(closingTitle = t)) } },
                label = { Text("Closing Title") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = content.finale.weddingAnniversaryDate,
                onValueChange = { d -> viewModel.updateContentConfig { it.copy(finale = it.finale.copy(weddingAnniversaryDate = d)) } },
                label = { Text("Anniversary Date") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = content.finale.letterText,
                onValueChange = { l -> viewModel.updateContentConfig { it.copy(finale = it.finale.copy(letterText = l)) } },
                label = { Text("Anniversary Letter") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )
            OutlinedButton(onClick = onPickFinalPhoto, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Photo, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (content.finale.finalPhotoUri == null) "Attach Final Keepsake Photo" else "Final Photo Attached ✓")
            }
        }
    }

    StitchedPaperCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Publish & Backup", style = MaterialTheme.typography.titleLarge)
            Button(onClick = onExport, modifier = Modifier.fillMaxWidth()) {
                Text("Verify & Save Creator Backup")
            }
            exportMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = DustyRoseDeep) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Lock Gift Build Mode", style = MaterialTheme.typography.titleMedium)
                Switch(checked = progress.giftBuildMode, onCheckedChange = { viewModel.setGiftBuildMode(it) })
            }
        }
    }
}

@Composable
private fun ValidationTab(issues: List<ValidationIssue>) {
    if (issues.isEmpty()) {
        StitchedPaperCard {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("All Checks Passed", style = MaterialTheme.typography.titleLarge, color = SchoolSage)
                Text("Your personalized anniversary world is ready to gift.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    } else {
        issues.forEach { issue ->
            val badgeCol = if (issue.severity == ValidationIssue.Severity.ERROR) DustyRoseDeep else WarmGoldStitch
            StitchedPaperCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (issue.severity == ValidationIssue.Severity.ERROR) Icons.Default.ErrorOutline else Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = badgeCol
                    )
                    Column {
                        Text("${issue.area} (${issue.severity.name})", style = MaterialTheme.typography.titleMedium)
                        Text(issue.message, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
