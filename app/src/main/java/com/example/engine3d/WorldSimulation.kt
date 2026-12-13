package com.example.engine3d

import com.example.model.*
import com.example.ui.theme.EmotionalPalettePreset
import com.example.ui.theme.EmotionalVisualTheme
import com.example.ui.theme.paletteForPreset
import kotlin.math.*

enum class CompanionBehavior {
    WAITING_BY_GATE,
    WAVE_AND_JOIN,
    WALK_ALONGSIDE,
    SIT_BENCH,
    PLAYFUL_CHASE,
    SOLITARY_IGNORE,
    ENCOUNTER_SPOT,
    REUNION_APPROACH,
    FINALE_SEATED_HEART
}

data class WorldFlower(
    val x: Float,
    val z: Float,
    val colorRgb: FloatArray,
    val scale: Float,
    val initialBloom: Float
)

data class HotspotInfo(
    val id: String,
    val label: String,
    val x: Float,
    val z: Float,
    val radius: Float = 2.4f
)

data class WorldUiBridgeState(
    val activeHotspotLabel: String? = null,
    val isNearHotspot: Boolean = false,
    val playerX: Float = 0f,
    val playerZ: Float = 8f,
    val flowersBloomedCount: Int = 0
)

class WorldSimulation {

    @Volatile var currentScene: SceneId = SceneId.INTRO_FIRST_FLOWER
    @Volatile var visualTheme: EmotionalVisualTheme = paletteForPreset(EmotionalPalettePreset.PROLOGUE)
    @Volatile var wifeAppearance: AvatarAppearance = MemoryContentConfig().wifeAvatar
    @Volatile var husbandAppearance: AvatarAppearance = MemoryContentConfig().husbandAvatar
    @Volatile var reducedMotion: Boolean = false
    @Volatile var cameraSensitivity: Float = 1.0f
    @Volatile var showFlowerTrailHint: Boolean = true
    @Volatile var isPaused: Boolean = false

    // Player state (W)
    var playerX = 0f
    var playerZ = 7.5f
    var playerYaw = 0f
    var playerWalkPhase = 0f
    var playerSpeed = 0f
    var isObserverMode = false

    // Companion state (H)
    var companionX = 0.9f
    var companionZ = -1.5f
    var companionYaw = 0f
    var companionWalkPhase = 0f
    var companionSpeed = 0f
    var companionBehavior = CompanionBehavior.WAVE_AND_JOIN
    var companionWaving = false
    var companionSeated = false
    var companionFingerHeart = false

    // Camera state (elevated third-person follow: dist 4.5, height 2.7 per GDD)
    var camYaw = 0f
    var camPitch = 0.42f
    var camFocusX = 0f
    var camFocusZ = 7.5f

    // Input joystick (-1..1)
    @Volatile var joyX = 0f
    @Volatile var joyY = 0f

    // Dynamic world state
    @Volatile var confessionBloomWaveRadius = 0f
    @Volatile var confessionWaveActive = false
    @Volatile var prologueUnfolded = false
    @Volatile var echoActive = false
    @Volatile var timePassesRainBoost = 0f

    var activeHotspot: HotspotInfo = HotspotInfo("first_flower", "Touch the First Flower", 0f, 3.2f)

    // Dynamic trail flowers spawned when W & H walk together
    val trailFlowers = mutableListOf<WorldFlower>()
    private var lastTrailSpawnX = 0f
    private var lastTrailSpawnZ = 0f

    private var onHotspotChanged: ((WorldUiBridgeState) -> Unit)? = null
    private var footstepTimer = 0f
    private var onFootstep: (() -> Unit)? = null

    fun setCallbacks(
        onBridgeUpdate: (WorldUiBridgeState) -> Unit,
        onStep: () -> Unit
    ) {
        onHotspotChanged = onBridgeUpdate
        onFootstep = onStep
    }

    fun configureForScene(
        scene: SceneId,
        content: MemoryContentConfig,
        unlockedHeart: Boolean
    ) {
        currentScene = scene
        visualTheme = paletteForPreset(scene.defaultPreset)
        wifeAppearance = content.wifeAvatar
        husbandAppearance = content.husbandAvatar
        confessionWaveActive = scene.chapter == ChapterId.REUNION || scene.chapter == ChapterId.FINALE
        confessionBloomWaveRadius = if (confessionWaveActive) 60f else 0f
        prologueUnfolded = scene != SceneId.INTRO_FIRST_FLOWER
        echoActive = false
        timePassesRainBoost = 0f

        isObserverMode = scene.chapter == ChapterId.WAITING &&
            scene != SceneId.II_03A_RARE_MEETING_1 &&
            scene != SceneId.II_03B_RARE_MEETING_2 &&
            scene != SceneId.II_03C_RARE_MEETING_3 &&
            scene != SceneId.II_03D_RARE_MEETING_4

        when (scene) {
            SceneId.INTRO_FIRST_FLOWER -> {
                playerX = 0f; playerZ = 7.2f; playerYaw = 0f
                companionX = 1.2f; companionZ = -12f; companionBehavior = CompanionBehavior.WAITING_BY_GATE
                activeHotspot = HotspotInfo("first_flower", "Touch the Chenille Flower", 0f, 3.2f, 2.5f)
            }
            SceneId.I_01_SCHOOL_WALK, SceneId.I_06_SECOND_YEAR -> {
                playerX = 0f; playerZ = 8.5f; playerYaw = 0f
                companionX = 1.1f; companionZ = 3.0f; companionBehavior = CompanionBehavior.WAVE_AND_JOIN
                activeHotspot = HotspotInfo("bench", "Rest on the Felt Bench", -2.3f, -0.5f, 2.5f)
            }
            SceneId.I_02_RED_HANDS -> {
                playerX = -0.3f; playerZ = 3.8f
                companionX = 1.1f; companionZ = 2.0f; companionBehavior = CompanionBehavior.WALK_ALONGSIDE
                activeHotspot = HotspotInfo("red_hands", "Play Red Hands at Cloth Mat", 2.4f, 1.5f, 2.5f)
            }
            SceneId.I_03_SHADOW_ART -> {
                playerX = -0.5f; playerZ = 0.5f
                companionX = 1.2f; companionZ = -2.2f; companionBehavior = CompanionBehavior.WALK_ALONGSIDE
                activeHotspot = HotspotInfo("shadow_wall", "Approach the Shadow Wall", 3.5f, -3.5f, 2.6f)
            }
            SceneId.I_04_MATH_TUITION -> {
                playerX = 0.4f; playerZ = -2.8f
                companionX = 1.6f; companionZ = -4.5f; companionBehavior = CompanionBehavior.WALK_ALONGSIDE
                activeHotspot = HotspotInfo("tuition_door", "Sit at Mathematics Desks", 0.0f, -7.2f, 2.7f)
            }
            SceneId.I_05_NINTH_RESULT -> {
                playerX = -1.0f; playerZ = -1.5f
                companionX = -2.6f; companionZ = -5.5f; companionBehavior = CompanionBehavior.PLAYFUL_CHASE
                activeHotspot = HotspotInfo("noticeboard", "Inspect Ninth-Class Result Board", -3.4f, -6.5f, 2.6f)
            }
            SceneId.I_07_TUITION_PARTY -> {
                playerX = 0.2f; playerZ = -3.0f
                companionX = 1.4f; companionZ = -5.5f; companionBehavior = CompanionBehavior.WAVE_AND_JOIN
                activeHotspot = HotspotInfo("party_room", "Join the Tuition Party", 0.0f, -7.2f, 2.8f)
            }
            SceneId.I_08_TENTH_DEPARTURE -> {
                playerX = -1.2f; playerZ = -2.5f
                companionX = 0.5f; companionZ = -4.8f; companionBehavior = CompanionBehavior.WALK_ALONGSIDE
                activeHotspot = HotspotInfo("tenth_fork", "Inspect Tenth Results & Fork", -3.4f, -6.5f, 2.7f)
            }
            SceneId.II_01_EMPTY_PATH -> {
                playerX = 0f; playerZ = 8.0f
                companionX = -2.2f; companionZ = -0.5f; companionBehavior = CompanionBehavior.SOLITARY_IGNORE
                activeHotspot = HotspotInfo("bench_echo", "Touch the Bench (Memory Echo)", -2.3f, -0.5f, 2.6f)
            }
            SceneId.II_02_TIME_PASSES -> {
                playerX = 0.5f; playerZ = 3.5f
                companionX = 0f; companionZ = -5.0f; companionBehavior = CompanionBehavior.SOLITARY_IGNORE
                activeHotspot = HotspotInfo("waiting_window", "Turn Calendar Pages", 0f, -6.8f, 2.8f)
            }
            SceneId.II_03A_RARE_MEETING_1,
            SceneId.II_03B_RARE_MEETING_2,
            SceneId.II_03C_RARE_MEETING_3,
            SceneId.II_03D_RARE_MEETING_4 -> {
                playerX = 0f; playerZ = 6.5f
                companionX = 0.5f; companionZ = -0.5f; companionBehavior = CompanionBehavior.ENCOUNTER_SPOT
                activeHotspot = HotspotInfo("rare_meeting", "Approach Briefly", 0.5f, -0.5f, 2.6f)
            }
            SceneId.II_04_REMEMBERED_HEART -> {
                playerX = 0.5f; playerZ = 0.8f
                companionX = 3.2f; companionZ = -3.4f; companionBehavior = CompanionBehavior.SOLITARY_IGNORE
                companionFingerHeart = true
                activeHotspot = HotspotInfo("remembered_heart", "Watch Shadow Wall Echo", 3.5f, -3.5f, 2.6f)
            }
            SceneId.II_05_HOPE_RETURNING -> {
                playerX = 0f; playerZ = 7.0f
                companionX = 0.8f; companionZ = -4.5f; companionBehavior = CompanionBehavior.SOLITARY_IGNORE
                activeHotspot = HotspotInfo("hope_flower", "Follow the Opening Blossoms", 0.2f, -3.0f, 2.7f)
            }
            SceneId.III_01_CONFESSION -> {
                playerX = 0f; playerZ = 5.5f
                companionX = 0.3f; companionZ = -0.2f; companionBehavior = CompanionBehavior.REUNION_APPROACH
                activeHotspot = HotspotInfo("confession_prop", "Listen to His Words", 0.3f, -0.2f, 2.6f)
            }
            SceneId.III_02_HAPPY_ANTICIPATION -> {
                playerX = 0f; playerZ = 2.0f
                companionX = 0.6f; companionZ = -3.5f; companionBehavior = CompanionBehavior.WAVE_AND_JOIN
                activeHotspot = HotspotInfo("prep_mirror", "Help Him Get Ready", 0.6f, -3.5f, 2.7f)
            }
            SceneId.III_03_BROTHERS_ENGAGEMENTS -> {
                playerX = 0f; playerZ = 7.5f
                companionX = -0.5f; companionZ = -3.5f; companionBehavior = CompanionBehavior.REUNION_APPROACH
                activeHotspot = HotspotInfo("engagement_stage", "Meet Amid the Floral Stage", -0.5f, -3.5f, 2.8f)
            }
            SceneId.III_04_PHOTOGRAPHS_TOGETHER -> {
                playerX = 0.5f; playerZ = 3.2f
                companionX = 2.6f; companionZ = -1.2f; companionBehavior = CompanionBehavior.WALK_ALONGSIDE
                activeHotspot = HotspotInfo("photo_booth", "Step Into the Floral Photo Spot", 2.8f, -1.5f, 2.7f)
            }
            SceneId.III_05A_PARTY_1,
            SceneId.III_05B_PARTY_2,
            SceneId.III_05C_PARTY_3 -> {
                playerX = -0.5f; playerZ = 5.5f
                companionX = 1.0f; companionZ = -1.5f; companionBehavior = CompanionBehavior.REUNION_APPROACH
                activeHotspot = HotspotInfo("party_lanterns", "Share a Moment Under Lanterns", 1.0f, -1.5f, 2.7f)
            }
            SceneId.III_06_YEAR_OF_MOMENTS -> {
                playerX = 0f; playerZ = 7.0f
                companionX = 1.2f; companionZ = 2.5f; companionBehavior = CompanionBehavior.WALK_ALONGSIDE
                activeHotspot = HotspotInfo("revisit_moments", "Revisit Keepsake Objects", -2.3f, -0.5f, 2.7f)
            }
            SceneId.END_FINALE -> {
                playerX = 0f; playerZ = 6.5f
                companionX = 0.8f; companionZ = -6.0f; companionBehavior = CompanionBehavior.FINALE_SEATED_HEART
                companionFingerHeart = unlockedHeart || true
                activeHotspot = HotspotInfo("memory_hill_tree", "Sit Beneath the Flowering Tree", 0.4f, -6.0f, 3.0f)
            }
        }
        companionSeated = companionBehavior == CompanionBehavior.FINALE_SEATED_HEART
        companionWaving = false
        camFocusX = playerX
        camFocusZ = playerZ
        lastTrailSpawnX = playerX
        lastTrailSpawnZ = playerZ
        trailFlowers.clear()
        emitBridgeState()
    }

    fun recenterCamera() {
        camYaw = 0f
        camPitch = 0.42f
    }

    fun orbitCamera(dx: Float, dy: Float) {
        val sens = 0.0055f * cameraSensitivity
        camYaw += dx * sens
        camPitch = (camPitch + dy * sens).coerceIn(0.22f, 0.85f)
    }

    fun step(dt: Float) {
        if (isPaused) return
        val clampedDt = dt.coerceIn(0f, 0.05f)

        // 1. Update player movement (camera-relative)
        val inputMag = sqrt(joyX * joyX + joyY * joyY).coerceAtMost(1f)
        if (inputMag > 0.08f) {
            val moveSpeed = 3.2f
            val forwardX = -sin(camYaw)
            val forwardZ = -cos(camYaw)
            val rightX = cos(camYaw)
            val rightZ = -sin(camYaw)

            val moveX = (rightX * joyX + forwardX * (-joyY)) * moveSpeed * clampedDt
            val moveZ = (rightZ * joyX + forwardZ * (-joyY)) * moveSpeed * clampedDt

            playerX = (playerX + moveX).coerceIn(-11.5f, 11.5f)
            playerZ = (playerZ + moveZ).coerceIn(-11.5f, 11.5f)
            playerYaw = atan2(moveX, moveZ)
            playerSpeed = moveSpeed * inputMag
            playerWalkPhase += clampedDt * 8.5f * inputMag

            footstepTimer += clampedDt
            if (footstepTimer > 0.42f) {
                footstepTimer = 0f
                onFootstep?.invoke()
            }
        } else {
            playerSpeed *= 0.82f
        }

        // 2. Companion AI state machine
        updateCompanion(clampedDt)

        // 3. Bloom flower trail when W & H walk together in warm chapters
        val distToCompanion = hypot(playerX - companionX, playerZ - companionZ)
        if (!isObserverMode && currentScene != SceneId.INTRO_FIRST_FLOWER && distToCompanion < 3.4f) {
            val movedSinceSpawn = hypot(playerX - lastTrailSpawnX, playerZ - lastTrailSpawnZ)
            if (movedSinceSpawn > 1.35f && trailFlowers.size < 45) {
                lastTrailSpawnX = playerX
                lastTrailSpawnZ = playerZ
                val colors = listOf(
                    floatArrayOf(0.85f, 0.61f, 0.67f), // dusty pink
                    floatArrayOf(0.96f, 0.88f, 0.63f), // warm cream/gold
                    floatArrayOf(0.74f, 0.69f, 0.87f)  // soft lavender
                )
                trailFlowers.add(
                    WorldFlower(
                        x = playerX + (sin(trailFlowers.size * 2.1f) * 0.65f),
                        z = playerZ + (cos(trailFlowers.size * 1.7f) * 0.55f),
                        colorRgb = colors[trailFlowers.size % colors.size],
                        scale = 0.85f + (trailFlowers.size % 3) * 0.12f,
                        initialBloom = 1f
                    )
                )
            }
        }

        // 4. Confession bloom wave animation
        if (confessionWaveActive && confessionBloomWaveRadius < 60f) {
            confessionBloomWaveRadius += clampedDt * (if (reducedMotion) 45f else 8.5f)
        }

        // 5. Smooth elevated follow camera
        val lerpRate = if (reducedMotion) 1f else (1f - exp(-7f * clampedDt))
        camFocusX += (playerX - camFocusX) * lerpRate
        camFocusZ += (playerZ - camFocusZ) * lerpRate

        emitBridgeState()
    }

    private fun updateCompanion(dt: Float) {
        val dx = playerX - companionX
        val dz = playerZ - companionZ
        val dist = hypot(dx, dz)

        when (companionBehavior) {
            CompanionBehavior.WAITING_BY_GATE -> {
                companionSpeed = 0f
                companionWaving = false
            }
            CompanionBehavior.WAVE_AND_JOIN -> {
                if (dist < 4.5f) {
                    companionBehavior = CompanionBehavior.WALK_ALONGSIDE
                    companionWaving = false
                } else {
                    companionWaving = dist < 8.5f
                    companionYaw = atan2(dx, dz)
                    companionSpeed = 0f
                }
            }
            CompanionBehavior.WALK_ALONGSIDE -> {
                // Lateral offset next to W
                val targetX = playerX + cos(playerYaw) * 1.45f - sin(playerYaw) * 0.4f
                val targetZ = playerZ - sin(playerYaw) * 1.45f - cos(playerYaw) * 0.4f
                val tdx = targetX - companionX
                val tdz = targetZ - companionZ
                val tDist = hypot(tdx, tdz)
                if (tDist > 0.35f) {
                    val spd = if (tDist > 4.0f) 3.4f else 2.6f
                    companionX += (tdx / tDist) * spd * dt
                    companionZ += (tdz / tDist) * spd * dt
                    companionYaw = atan2(tdx, tdz)
                    companionSpeed = spd
                    companionWalkPhase += dt * 7.8f
                } else {
                    companionSpeed = 0f
                    companionYaw = playerYaw
                }
            }
            CompanionBehavior.PLAYFUL_CHASE -> {
                if (dist < 2.8f) {
                    // Dodge playfully around courtyard
                    val angle = atan2(-dz, -dx) + 0.5f
                    companionX = (companionX + cos(angle) * 2.5f * dt).coerceIn(-6.5f, 4.5f)
                    companionZ = (companionZ + sin(angle) * 2.5f * dt).coerceIn(-7.5f, 3.5f)
                    companionYaw = angle
                    companionSpeed = 2.5f
                    companionWalkPhase += dt * 8.0f
                } else {
                    companionSpeed = 0f
                    companionYaw = atan2(dx, dz)
                }
            }
            CompanionBehavior.SOLITARY_IGNORE -> {
                // In Chapter II Waiting, H does not turn to acknowledge observer W
                companionSpeed = 0f
                companionWaving = false
            }
            CompanionBehavior.ENCOUNTER_SPOT, CompanionBehavior.REUNION_APPROACH -> {
                companionYaw = atan2(dx, dz)
                companionWaving = dist in 2.2f..7.5f
                if (dist in 1.9f..5.5f) {
                    val spd = 1.6f
                    companionX += (dx / dist) * spd * dt
                    companionZ += (dz / dist) * spd * dt
                    companionSpeed = spd
                    companionWalkPhase += dt * 6.0f
                } else {
                    companionSpeed = 0f
                }
            }
            CompanionBehavior.SIT_BENCH, CompanionBehavior.FINALE_SEATED_HEART -> {
                companionSeated = true
                companionSpeed = 0f
                companionYaw = 0f
            }
        }
    }

    private fun emitBridgeState() {
        val d = hypot(playerX - activeHotspot.x, playerZ - activeHotspot.z)
        onHotspotChanged?.invoke(
            WorldUiBridgeState(
                activeHotspotLabel = activeHotspot.label,
                isNearHotspot = d <= activeHotspot.radius,
                playerX = playerX,
                playerZ = playerZ,
                flowersBloomedCount = trailFlowers.size
            )
        )
    }
}
