package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioDirector
import com.example.data.MemoryRepository
import com.example.engine3d.WorldSimulation
import com.example.engine3d.WorldUiBridgeState
import com.example.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MemoryRepository(application.applicationContext)
    val audioDirector = AudioDirector()
    val worldSimulation = WorldSimulation()

    val contentConfig: StateFlow<MemoryContentConfig> = repository.contentFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, MemoryContentConfig())

    val progress: StateFlow<PlayerProgressState> = repository.progressFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlayerProgressState())

    private val _bridgeState = MutableStateFlow(WorldUiBridgeState())
    val bridgeState: StateFlow<WorldUiBridgeState> = _bridgeState.asStateFlow()

    private val _activeActivityScene = MutableStateFlow<SceneId?>(null)
    val activeActivityScene: StateFlow<SceneId?> = _activeActivityScene.asStateFlow()

    private val _isPauseOverlayOpen = MutableStateFlow(false)
    val isPauseOverlayOpen: StateFlow<Boolean> = _isPauseOverlayOpen.asStateFlow()

    private val _subtitleBanner = MutableStateFlow<String?>(null)
    val subtitleBanner: StateFlow<String?> = _subtitleBanner.asStateFlow()

    init {
        worldSimulation.setCallbacks(
            onBridgeUpdate = { state -> _bridgeState.value = state },
            onStep = { audioDirector.playFootstep() }
        )
        audioDirector.startMusicLoop()

        viewModelScope.launch {
            combine(progress, contentConfig) { prog, cfg -> prog to cfg }
                .collectLatest { (prog, cfg) ->
                    audioDirector.updateSettings(prog.audio)
                    audioDirector.setChapter(prog.currentSceneId.chapter)
                    worldSimulation.reducedMotion = prog.accessibility.reducedMotion
                    worldSimulation.cameraSensitivity = prog.accessibility.cameraSensitivity
                    worldSimulation.showFlowerTrailHint = prog.accessibility.navigationFlowerTrail
                    worldSimulation.configureForScene(
                        scene = prog.currentSceneId,
                        content = cfg,
                        unlockedHeart = prog.unlockedFingerHeart
                    )
                }
        }
    }

    fun startNewStory() {
        viewModelScope.launch {
            repository.resetProgressToNewGame(preserveSettings = true)
            _activeActivityScene.value = null
            _isPauseOverlayOpen.value = false
            showEphemeralSubtitle("Move gently toward the glowing flower.")
        }
    }

    fun jumpToScene(sceneId: SceneId) {
        viewModelScope.launch {
            val current = progress.value
            val updated = current.copy(
                hasStartedStory = true,
                currentSceneId = sceneId
            )
            repository.saveProgress(updated)
            _activeActivityScene.value = null
            _isPauseOverlayOpen.value = false
            showEphemeralSubtitle(sceneDisplayTitle(sceneId))
        }
    }

    fun openActiveSceneInteraction() {
        val currentScene = progress.value.currentSceneId
        audioDirector.playSoftPop()
        _activeActivityScene.value = currentScene
    }

    fun closeActiveSceneInteraction() {
        _activeActivityScene.value = null
    }

    fun setPaused(paused: Boolean) {
        _isPauseOverlayOpen.value = paused
        worldSimulation.isPaused = paused
        audioDirector.setPaused(paused)
    }

    fun triggerPrologueUnfold() {
        worldSimulation.prologueUnfolded = true
        audioDirector.playBloomSwell()
    }

    fun triggerConfessionBloom() {
        worldSimulation.confessionWaveActive = true
        worldSimulation.confessionBloomWaveRadius = 1f
        audioDirector.playBloomSwell()
    }

    fun unlockFingerHeart() {
        audioDirector.playFingerHeartMotif()
        viewModelScope.launch {
            val cur = progress.value
            if (!cur.unlockedFingerHeart) {
                repository.saveProgress(cur.copy(unlockedFingerHeart = true))
            }
        }
    }

    fun completeCurrentScene(skipped: Boolean = false) {
        _activeActivityScene.value = null
        viewModelScope.launch {
            val cur = progress.value
            val cfg = contentConfig.value
            val currentScene = cur.currentSceneId
            val nextScene = findNextEnabledScene(currentScene, cfg)

            val updatedCompleted = if (!skipped) cur.completedSceneIds + currentScene else cur.completedSceneIds
            val updatedSkipped = if (skipped) cur.skippedSceneIds + currentScene else cur.skippedSceneIds
            val finaleDone = cur.finaleCompleted || currentScene == SceneId.END_FINALE

            val nextState = cur.copy(
                hasStartedStory = true,
                currentSceneId = nextScene ?: currentScene,
                completedSceneIds = updatedCompleted,
                skippedSceneIds = updatedSkipped,
                finaleCompleted = finaleDone
            )
            repository.saveProgress(nextState)
            if (nextScene != null) {
                showEphemeralSubtitle("${nextScene.chapter.title}: ${sceneDisplayTitle(nextScene)}")
            } else {
                showEphemeralSubtitle("Journey complete — Chapter Select & Keepsake Album unlocked.")
            }
        }
    }

    fun saveKeepsakePhoto(photo: KeepsakePhoto) {
        audioDirector.playShutterClick()
        viewModelScope.launch {
            val cur = progress.value
            repository.saveProgress(cur.copy(keepsakeAlbum = cur.keepsakeAlbum + photo))
        }
    }

    fun deleteKeepsakePhoto(id: String) {
        viewModelScope.launch {
            val cur = progress.value
            repository.saveProgress(cur.copy(keepsakeAlbum = cur.keepsakeAlbum.filterNot { it.id == id }))
        }
    }

    fun updateContentConfig(transform: (MemoryContentConfig) -> MemoryContentConfig) {
        viewModelScope.launch {
            val updated = transform(contentConfig.value)
            repository.saveContent(updated)
        }
    }

    fun updateAccessibility(transform: (AccessibilitySettings) -> AccessibilitySettings) {
        viewModelScope.launch {
            val cur = progress.value
            repository.saveProgress(cur.copy(accessibility = transform(cur.accessibility)))
        }
    }

    fun updateAudio(transform: (AudioSettings) -> AudioSettings) {
        viewModelScope.launch {
            val cur = progress.value
            repository.saveProgress(cur.copy(audio = transform(cur.audio)))
        }
    }

    fun setGiftBuildMode(enabled: Boolean) {
        viewModelScope.launch {
            val cur = progress.value
            repository.saveProgress(cur.copy(giftBuildMode = enabled))
        }
    }

    fun validateContent(): List<ValidationIssue> = repository.validateContent(contentConfig.value)

    suspend fun exportJson(): String = repository.exportContentJson()

    suspend fun importJson(raw: String): Result<MemoryContentConfig> = repository.importContentJson(raw)

    fun isSceneEnabled(sceneId: SceneId, cfg: MemoryContentConfig = contentConfig.value): Boolean {
        return when (sceneId) {
            SceneId.II_03A_RARE_MEETING_1,
            SceneId.II_03B_RARE_MEETING_2,
            SceneId.II_03C_RARE_MEETING_3,
            SceneId.II_03D_RARE_MEETING_4 ->
                cfg.rareEncounters.find { it.sceneId == sceneId }?.enabled ?: true
            SceneId.III_05A_PARTY_1,
            SceneId.III_05B_PARTY_2,
            SceneId.III_05C_PARTY_3 ->
                cfg.parties.find { it.sceneId == sceneId }?.enabled ?: true
            else -> cfg.sceneOverrides.find { it.sceneId == sceneId }?.enabled ?: true
        }
    }

    fun sceneDisplayTitle(sceneId: SceneId, cfg: MemoryContentConfig = contentConfig.value): String {
        val custom = cfg.sceneOverrides.find { it.sceneId == sceneId }?.customTitle
        if (!custom.isNullOrBlank()) return custom
        cfg.rareEncounters.find { it.sceneId == sceneId }?.let { if (it.title.isNotBlank()) return it.title }
        cfg.parties.find { it.sceneId == sceneId }?.let { if (it.title.isNotBlank()) return it.title }
        return sceneId.defaultTitle
    }

    private fun findNextEnabledScene(current: SceneId, cfg: MemoryContentConfig): SceneId? {
        val ordered = SceneId.entries
        val idx = ordered.indexOf(current)
        if (idx < 0 || idx == ordered.lastIndex) return null
        for (i in (idx + 1) until ordered.size) {
            val candidate = ordered[i]
            if (isSceneEnabled(candidate, cfg)) return candidate
        }
        return null
    }

    fun showEphemeralSubtitle(msg: String) {
        _subtitleBanner.value = msg
    }

    fun clearSubtitle() {
        _subtitleBanner.value = null
    }

    override fun onCleared() {
        super.onCleared()
        audioDirector.release()
    }
}
