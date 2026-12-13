package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

private val Context.memoryDataStore by preferencesDataStore(name = "through_my_eyes_store")

class MemoryRepository(private val context: Context) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val CONTENT_JSON = stringPreferencesKey("content_config_json")
        val CONTENT_BACKUP_JSON = stringPreferencesKey("content_config_backup_json")
        val PROGRESS_JSON = stringPreferencesKey("player_progress_json")
        val PROGRESS_BACKUP_JSON = stringPreferencesKey("player_progress_backup_json")
    }

    val contentFlow: Flow<MemoryContentConfig> = context.memoryDataStore.data.map { prefs ->
        decodeOrFallback(
            raw = prefs[Keys.CONTENT_JSON],
            backup = prefs[Keys.CONTENT_BACKUP_JSON],
            fallback = MemoryContentConfig()
        )
    }

    val progressFlow: Flow<PlayerProgressState> = context.memoryDataStore.data.map { prefs ->
        decodeOrFallback(
            raw = prefs[Keys.PROGRESS_JSON],
            backup = prefs[Keys.PROGRESS_BACKUP_JSON],
            fallback = PlayerProgressState()
        )
    }

    private inline fun <reified T> decodeOrFallback(raw: String?, backup: String?, fallback: T): T {
        if (!raw.isNullOrBlank()) {
            runCatching { return json.decodeFromString<T>(raw) }
        }
        if (!backup.isNullOrBlank()) {
            runCatching { return json.decodeFromString<T>(backup) }
        }
        return fallback
    }

    suspend fun saveContent(config: MemoryContentConfig) {
        val encoded = json.encodeToString(config)
        context.memoryDataStore.edit { prefs ->
            prefs[Keys.CONTENT_JSON]?.let { prev ->
                if (prev.isNotBlank()) prefs[Keys.CONTENT_BACKUP_JSON] = prev
            }
            prefs[Keys.CONTENT_JSON] = encoded
        }
        writeAtomicFile("content_config.json", encoded)
    }

    suspend fun saveProgress(progress: PlayerProgressState) {
        val encoded = json.encodeToString(progress)
        context.memoryDataStore.edit { prefs ->
            prefs[Keys.PROGRESS_JSON]?.let { prev ->
                if (prev.isNotBlank()) prefs[Keys.PROGRESS_BACKUP_JSON] = prev
            }
            prefs[Keys.PROGRESS_JSON] = encoded
        }
        writeAtomicFile("player_progress.json", encoded)
    }

    suspend fun exportContentJson(): String {
        val current = contentFlow.first()
        return json.encodeToString(current)
    }

    suspend fun importContentJson(rawJson: String): Result<MemoryContentConfig> = runCatching {
        val parsed = json.decodeFromString<MemoryContentConfig>(rawJson)
        saveContent(parsed)
        parsed
    }

    suspend fun resetProgressToNewGame(preserveSettings: Boolean = true) {
        val current = progressFlow.first()
        val fresh = if (preserveSettings) {
            PlayerProgressState(
                hasStartedStory = true,
                currentSceneId = SceneId.INTRO_FIRST_FLOWER,
                keepsakeAlbum = current.keepsakeAlbum,
                giftBuildMode = current.giftBuildMode,
                accessibility = current.accessibility,
                audio = current.audio
            )
        } else {
            PlayerProgressState(hasStartedStory = true)
        }
        saveProgress(fresh)
    }

    fun validateContent(config: MemoryContentConfig): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()

        if (config.wifeAvatar.displayName.isBlank() || config.wifeAvatar.displayName == "Wife") {
            issues += ValidationIssue(
                ValidationIssue.Severity.WARNING,
                "Couple Profiles",
                "Wife's display name is still using the default placeholder ('Wife')."
            )
        }
        if (config.husbandAvatar.displayName.isBlank() || config.husbandAvatar.displayName == "Husband") {
            issues += ValidationIssue(
                ValidationIssue.Severity.WARNING,
                "Couple Profiles",
                "Husband's display name is still using the default placeholder ('Husband')."
            )
        }
        if (config.mathQuestions.isEmpty()) {
            issues += ValidationIssue(
                ValidationIssue.Severity.ERROR,
                "Mathematics Tuition",
                "Add at least one mathematics question or enable symbolic mode."
            )
        }
        val duplicateMathIds = config.mathQuestions.groupBy { it.id }.filter { it.value.size > 1 }.keys
        if (duplicateMathIds.isNotEmpty()) {
            issues += ValidationIssue(
                ValidationIssue.Severity.ERROR,
                "Mathematics Tuition",
                "Duplicate question IDs detected: ${duplicateMathIds.joinToString()}"
            )
        }
        val enabledEncounters = config.rareEncounters.count { it.enabled }
        if (enabledEncounters !in 3..4) {
            issues += ValidationIssue(
                ValidationIssue.Severity.WARNING,
                "Waiting Chapter",
                "GDD recommends 3–4 enabled rare encounter slots (currently $enabledEncounters)."
            )
        }
        val enabledParties = config.parties.count { it.enabled }
        if (enabledParties !in 2..3) {
            issues += ValidationIssue(
                ValidationIssue.Severity.WARNING,
                "Celebrations",
                "GDD recommends 2–3 enabled party slots (currently $enabledParties)."
            )
        }
        if (config.brothersEngagements.any { it.enabled && !it.relationLabel.contains("Brother", ignoreCase = true) }) {
            issues += ValidationIssue(
                ValidationIssue.Severity.ERROR,
                "Engagements",
                "Engagement events must clearly stay labelled as her brothers' engagements."
            )
        }
        if (config.confession.confessionWords.isBlank()) {
            issues += ValidationIssue(
                ValidationIssue.Severity.WARNING,
                "Confession",
                "Confession words are blank; scene will play in silent symbolic mode."
            )
        }
        if (config.finale.letterText.isBlank()) {
            issues += ValidationIssue(
                ValidationIssue.Severity.WARNING,
                "Anniversary Finale",
                "Anniversary letter is empty."
            )
        }
        val missingMediaCount = config.rareEncounters.count { it.enabled && it.photoUri == null } +
            config.brothersEngagements.count { it.enabled && it.photoUri == null } +
            config.parties.count { it.enabled && it.photoUri == null }
        if (missingMediaCount > 0) {
            issues += ValidationIssue(
                ValidationIssue.Severity.WARNING,
                "Media Library",
                "$missingMediaCount enabled event(s) have no real photo attached (virtual Polaroid mode will be used)."
            )
        }
        return issues
    }

    private fun writeAtomicFile(fileName: String, content: String) {
        runCatching {
            val dir = context.filesDir
            val tmp = File(dir, "$fileName.tmp")
            val target = File(dir, fileName)
            tmp.writeText(content)
            if (target.exists()) target.delete()
            tmp.renameTo(target)
        }
    }
}
