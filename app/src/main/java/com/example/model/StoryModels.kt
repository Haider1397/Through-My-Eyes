package com.example.model

import com.example.ui.theme.EmotionalPalettePreset
import kotlinx.serialization.Serializable

@Serializable
enum class ChapterId(val title: String, val subtitle: String) {
    PROLOGUE("Prologue", "The First Flower"),
    SCHOOL("Chapter I", "School & Tuition Days"),
    WAITING("Chapter II", "Two Years of Waiting"),
    REUNION("Chapter III", "Together Again"),
    FINALE("Finale", "The World As I Remember It")
}

@Serializable
enum class ActivityType {
    FIRST_FLOWER,
    SCHOOL_WALK,
    RED_HANDS,
    SHADOW_ART,
    MATH_TUITION,
    RESULT_CARD_NINTH,
    SECOND_YEAR_WALK,
    TUITION_PARTY,
    RESULT_CARD_TENTH,
    OBSERVER_BENCH_ECHO,
    WAITING_CALENDAR,
    RARE_ENCOUNTER,
    REMEMBERED_HEART,
    HOPE_TRAIL,
    CONFESSION_MOMENT,
    HAPPY_PREPARATION,
    BROTHERS_ENGAGEMENT,
    PHOTO_BOOTH,
    CELEBRATION_PARTY,
    YEAR_OF_MOMENTS,
    FINALE_MEMORY_HILL
}

@Serializable
enum class SceneId(
    val code: String,
    val chapter: ChapterId,
    val defaultTitle: String,
    val defaultLocation: String,
    val defaultPreset: EmotionalPalettePreset,
    val activityType: ActivityType,
    val defaultPrompt: String,
    val isOptionalSlot: Boolean = false
) {
    INTRO_FIRST_FLOWER(
        code = "00",
        chapter = ChapterId.PROLOGUE,
        defaultTitle = "The First Flower",
        defaultLocation = "Memory Space",
        defaultPreset = EmotionalPalettePreset.PROLOGUE,
        activityType = ActivityType.FIRST_FLOWER,
        defaultPrompt = "Approach the glowing chenille flower"
    ),
    I_01_SCHOOL_WALK(
        code = "I-01",
        chapter = ChapterId.SCHOOL,
        defaultTitle = "School Walk",
        defaultLocation = "Tuition Path",
        defaultPreset = EmotionalPalettePreset.SCHOOL_WARM,
        activityType = ActivityType.SCHOOL_WALK,
        defaultPrompt = "Walk beside him & rest on the bench"
    ),
    I_02_RED_HANDS(
        code = "I-02",
        chapter = ChapterId.SCHOOL,
        defaultTitle = "Red Hands",
        defaultLocation = "Shaded Activity Mat",
        defaultPreset = EmotionalPalettePreset.SCHOOL_WARM,
        activityType = ActivityType.RED_HANDS,
        defaultPrompt = "Play Red Hands over the cloth mat"
    ),
    I_03_SHADOW_ART(
        code = "I-03",
        chapter = ChapterId.SCHOOL,
        defaultTitle = "A Heart Made by Hand",
        defaultLocation = "Shadow Wall",
        defaultPreset = EmotionalPalettePreset.SCHOOL_WARM,
        activityType = ActivityType.SHADOW_ART,
        defaultPrompt = "Teach him the Korean finger heart"
    ),
    I_04_MATH_TUITION(
        code = "I-04",
        chapter = ChapterId.SCHOOL,
        defaultTitle = "The Mathematics Desk",
        defaultLocation = "Tuition Classroom",
        defaultPreset = EmotionalPalettePreset.SCHOOL_WARM,
        activityType = ActivityType.MATH_TUITION,
        defaultPrompt = "Sit at the desk and solve together"
    ),
    I_05_NINTH_RESULT(
        code = "I-05",
        chapter = ChapterId.SCHOOL,
        defaultTitle = "Ninth-Class Results",
        defaultLocation = "Noticeboard Courtyard",
        defaultPreset = EmotionalPalettePreset.SCHOOL_WARM,
        activityType = ActivityType.RESULT_CARD_NINTH,
        defaultPrompt = "Inspect the two folded result cards"
    ),
    I_06_SECOND_YEAR(
        code = "I-06",
        chapter = ChapterId.SCHOOL,
        defaultTitle = "Another Year of Little Things",
        defaultLocation = "Familiar Path",
        defaultPreset = EmotionalPalettePreset.SCHOOL_WARM,
        activityType = ActivityType.SECOND_YEAR_WALK,
        defaultPrompt = "Revisit familiar routines in the second year"
    ),
    I_07_TUITION_PARTY(
        code = "I-07",
        chapter = ChapterId.SCHOOL,
        defaultTitle = "The Tuition Party",
        defaultLocation = "Decorated Classroom",
        defaultPreset = EmotionalPalettePreset.SCHOOL_PARTY,
        activityType = ActivityType.TUITION_PARTY,
        defaultPrompt = "Celebrate with bunting, balloons & snacks"
    ),
    I_08_TENTH_DEPARTURE(
        code = "I-08",
        chapter = ChapterId.SCHOOL,
        defaultTitle = "Tenth-Class Results & Goodbye",
        defaultLocation = "Noticeboard & Forked Path",
        defaultPreset = EmotionalPalettePreset.DEPARTURE,
        activityType = ActivityType.RESULT_CARD_TENTH,
        defaultPrompt = "Inspect tenth results and walk to the fork"
    ),
    II_01_EMPTY_PATH(
        code = "II-01",
        chapter = ChapterId.WAITING,
        defaultTitle = "The Empty Path",
        defaultLocation = "Quiet Tuition Path",
        defaultPreset = EmotionalPalettePreset.WAITING_COOL,
        activityType = ActivityType.OBSERVER_BENCH_ECHO,
        defaultPrompt = "Touch the bench to view a warm memory echo"
    ),
    II_02_TIME_PASSES(
        code = "II-02",
        chapter = ChapterId.WAITING,
        defaultTitle = "Time Passes",
        defaultLocation = "Waiting Room",
        defaultPreset = EmotionalPalettePreset.WAITING_COOL,
        activityType = ActivityType.WAITING_CALENDAR,
        defaultPrompt = "Turn the calendar pages across two years"
    ),
    II_03A_RARE_MEETING_1(
        code = "II-03A",
        chapter = ChapterId.WAITING,
        defaultTitle = "First Rare Meeting",
        defaultLocation = "Encounter Spot 1",
        defaultPreset = EmotionalPalettePreset.WAITING_ENCOUNTER,
        activityType = ActivityType.RARE_ENCOUNTER,
        defaultPrompt = "Step out of observer mode for a brief greeting",
        isOptionalSlot = true
    ),
    II_03B_RARE_MEETING_2(
        code = "II-03B",
        chapter = ChapterId.WAITING,
        defaultTitle = "Second Rare Meeting",
        defaultLocation = "Encounter Spot 2",
        defaultPreset = EmotionalPalettePreset.WAITING_ENCOUNTER,
        activityType = ActivityType.RARE_ENCOUNTER,
        defaultPrompt = "Share a fleeting moment before paths part",
        isOptionalSlot = true
    ),
    II_03C_RARE_MEETING_3(
        code = "II-03C",
        chapter = ChapterId.WAITING,
        defaultTitle = "Third Rare Meeting",
        defaultLocation = "Encounter Spot 3",
        defaultPreset = EmotionalPalettePreset.WAITING_ENCOUNTER,
        activityType = ActivityType.RARE_ENCOUNTER,
        defaultPrompt = "Meet briefly in soft amber warmth",
        isOptionalSlot = true
    ),
    II_03D_RARE_MEETING_4(
        code = "II-03D",
        chapter = ChapterId.WAITING,
        defaultTitle = "Fourth Rare Meeting",
        defaultLocation = "Encounter Spot 4",
        defaultPreset = EmotionalPalettePreset.WAITING_ENCOUNTER,
        activityType = ActivityType.RARE_ENCOUNTER,
        defaultPrompt = "Optional fourth encounter slot",
        isOptionalSlot = true
    ),
    II_04_REMEMBERED_HEART(
        code = "II-04",
        chapter = ChapterId.WAITING,
        defaultTitle = "The Remembered Heart",
        defaultLocation = "Dim Shadow Wall",
        defaultPreset = EmotionalPalettePreset.WAITING_COOL,
        activityType = ActivityType.REMEMBERED_HEART,
        defaultPrompt = "Activate the shadow wall echo"
    ),
    II_05_HOPE_RETURNING(
        code = "II-05",
        chapter = ChapterId.WAITING,
        defaultTitle = "A Little Hope",
        defaultLocation = "Clearing Path",
        defaultPreset = EmotionalPalettePreset.HOPE,
        activityType = ActivityType.HOPE_TRAIL,
        defaultPrompt = "Follow the opening chenille blossoms"
    ),
    III_01_CONFESSION(
        code = "III-01",
        chapter = ChapterId.REUNION,
        defaultTitle = "Everything Changes",
        defaultLocation = "Configured Confession Place",
        defaultPreset = EmotionalPalettePreset.CONFESSION_BLOOM,
        activityType = ActivityType.CONFESSION_MOMENT,
        defaultPrompt = "Activate the moment he expresses his feelings"
    ),
    III_02_HAPPY_ANTICIPATION(
        code = "III-02",
        chapter = ChapterId.REUNION,
        defaultTitle = "Waiting, But Happily",
        defaultLocation = "Sunlit Preparation Room",
        defaultPreset = EmotionalPalettePreset.CELEBRATION_WARM,
        activityType = ActivityType.HAPPY_PREPARATION,
        defaultPrompt = "Help him get ready while watching the clock"
    ),
    III_03_BROTHERS_ENGAGEMENTS(
        code = "III-03",
        chapter = ChapterId.REUNION,
        defaultTitle = "Her Brothers' Engagements",
        defaultLocation = "Family Celebration Stage",
        defaultPreset = EmotionalPalettePreset.CELEBRATION_WARM,
        activityType = ActivityType.BROTHERS_ENGAGEMENT,
        defaultPrompt = "Find each other across the decorated venue"
    ),
    III_04_PHOTOGRAPHS_TOGETHER(
        code = "III-04",
        chapter = ChapterId.REUNION,
        defaultTitle = "A Photograph of Us",
        defaultLocation = "Floral Photo Spot",
        defaultPreset = EmotionalPalettePreset.CELEBRATION_WARM,
        activityType = ActivityType.PHOTO_BOOTH,
        defaultPrompt = "Pose together and capture a keepsake photo"
    ),
    III_05A_PARTY_1(
        code = "III-05A",
        chapter = ChapterId.REUNION,
        defaultTitle = "First Celebration Party",
        defaultLocation = "Lantern Courtyard",
        defaultPreset = EmotionalPalettePreset.CELEBRATION_WARM,
        activityType = ActivityType.CELEBRATION_PARTY,
        defaultPrompt = "Explore and share a quiet moment",
        isOptionalSlot = true
    ),
    III_05B_PARTY_2(
        code = "III-05B",
        chapter = ChapterId.REUNION,
        defaultTitle = "Second Celebration Party",
        defaultLocation = "Blossom Pavilion",
        defaultPreset = EmotionalPalettePreset.CELEBRATION_WARM,
        activityType = ActivityType.CELEBRATION_PARTY,
        defaultPrompt = "Celebrate together among the lanterns",
        isOptionalSlot = true
    ),
    III_05C_PARTY_3(
        code = "III-05C",
        chapter = ChapterId.REUNION,
        defaultTitle = "Third Celebration Party",
        defaultLocation = "Evening Garden",
        defaultPreset = EmotionalPalettePreset.CELEBRATION_WARM,
        activityType = ActivityType.CELEBRATION_PARTY,
        defaultPrompt = "Optional third celebration slot",
        isOptionalSlot = true
    ),
    III_06_YEAR_OF_MOMENTS(
        code = "III-06",
        chapter = ChapterId.REUNION,
        defaultTitle = "The Year of Little Moments",
        defaultLocation = "Renewed Memory World",
        defaultPreset = EmotionalPalettePreset.CELEBRATION_WARM,
        activityType = ActivityType.YEAR_OF_MOMENTS,
        defaultPrompt = "Revisit old objects with new warmth"
    ),
    END_FINALE(
        code = "END",
        chapter = ChapterId.FINALE,
        defaultTitle = "The World As I Remember It",
        defaultLocation = "Memory Hill",
        defaultPreset = EmotionalPalettePreset.FINALE,
        activityType = ActivityType.FINALE_MEMORY_HILL,
        defaultPrompt = "Ascend Memory Hill and open the anniversary letter"
    )
}

@Serializable
enum class HairStyle {
    LONG_FLOWING,
    BRAIDED_HALF,
    SHORT_PARTED,
    WAVY_SIDE
}

@Serializable
enum class OutfitStyle {
    SCHOOL_UNIFORM_WARM,
    CASUAL_PASTEL_KNIT,
    FESTIVE_SHALWAR_PEACH,
    FESTIVE_SHERWANI_GOLD,
    ANNIVERSARY_CREAM
}

@Serializable
data class AvatarAppearance(
    val displayName: String,
    val nickname: String,
    val skinColorHex: String,
    val hairStyle: HairStyle,
    val hairColorHex: String,
    val schoolOutfit: OutfitStyle,
    val reunionOutfit: OutfitStyle,
    val outfitAccentHex: String,
    val hasGlasses: Boolean = false
)

@Serializable
data class SceneOverrideConfig(
    val sceneId: SceneId,
    val enabled: Boolean = true,
    val customTitle: String = "",
    val customLocation: String = "",
    val dateLabel: String = "",
    val briefDialogue: String = "",
    val orderIndex: Int = sceneId.ordinal
)

@Serializable
enum class MathQuestionType {
    MULTIPLE_CHOICE,
    NUMERIC
}

@Serializable
data class MathQuestion(
    val id: String,
    val type: MathQuestionType,
    val prompt: String,
    val answer: String,
    val choices: List<String> = emptyList(),
    val hint: String,
    val noteDoodle: String = ""
)

@Serializable
data class ResultSubjectRow(
    val subject: String,
    val husbandMarks: String,
    val wifeMarks: String
)

@Serializable
data class ResultCardConfig(
    val yearLabel: String,
    val symbolicOnly: Boolean = false,
    val husbandSummary: String,
    val wifeSummary: String,
    val rows: List<ResultSubjectRow>,
    val teasingLine: String
)

@Serializable
data class RedHandsConfig(
    val defaultRounds: Int = 5,
    val assistedMode: Boolean = false,
    val feintProbability: Float = 0.15f,
    val teasingLine: String = "Almost caught you!"
)

@Serializable
enum class ShadowPose(val id: String, val label: String) {
    RABBIT("rabbit", "Rabbit"),
    BIRD("bird", "Bird"),
    BUTTERFLY("butterfly", "Butterfly"),
    DOG("dog", "Puppy"),
    KOREAN_HEART("korean_heart", "Finger Heart")
}

@Serializable
data class RareEncounterConfig(
    val sceneId: SceneId,
    val enabled: Boolean = true,
    val title: String,
    val venueName: String,
    val dateLabel: String = "",
    val interactionMode: String = "Brief Wave & Warm Light",
    val optionalWords: String = "",
    val photoUri: String? = null
)

@Serializable
enum class ConfessionMethod(val label: String) {
    IN_PERSON("In Person"),
    MESSAGE("Written Message / Phone")
}

@Serializable
data class ConfessionConfig(
    val method: ConfessionMethod = ConfessionMethod.IN_PERSON,
    val locationName: String = "Familiar Quiet Path",
    val confessionWords: String = "I never stopped remembering the way you smiled beside the tuition gate.",
    val dateLabel: String = ""
)

@Serializable
data class EngagementEventSlot(
    val id: String,
    val enabled: Boolean = true,
    val eventTitle: String,
    val relationLabel: String = "Her Brother's Engagement",
    val venueName: String,
    val dateLabel: String = "",
    val note: String = "",
    val photoUri: String? = null
)

@Serializable
data class PartyEventSlot(
    val sceneId: SceneId,
    val enabled: Boolean = true,
    val title: String,
    val venueName: String,
    val dateLabel: String = "",
    val activityNote: String = "",
    val photoUri: String? = null
)

@Serializable
data class FinaleConfig(
    val weddingAnniversaryDate: String = "First Anniversary",
    val closingTitle: String = "Happy First Anniversary",
    val letterText: String = "Every ordinary bench, every math notebook, every quiet month of waiting, and every crowded room where my eyes found yours first — this world was always how it felt to see it all with you.\n\nYou remember our moments. This is how I remember them.",
    val finalPhotoUri: String? = null
)

@Serializable
data class MemoryContentConfig(
    val schemaVersion: Int = 1,
    val gameTitle: String = "Through My Eyes",
    val subtitle: String = "The way I remember us.",
    val schoolName: String = "Our Tuition",
    val wifeAvatar: AvatarAppearance = AvatarAppearance(
        displayName = "Wife",
        nickname = "You",
        skinColorHex = "#F3CBB2",
        hairStyle = HairStyle.LONG_FLOWING,
        hairColorHex = "#2E1E24",
        schoolOutfit = OutfitStyle.SCHOOL_UNIFORM_WARM,
        reunionOutfit = OutfitStyle.FESTIVE_SHALWAR_PEACH,
        outfitAccentHex = "#D99CAC",
        hasGlasses = false
    ),
    val husbandAvatar: AvatarAppearance = AvatarAppearance(
        displayName = "Husband",
        nickname = "Me",
        skinColorHex = "#E8BA9E",
        hairStyle = HairStyle.SHORT_PARTED,
        hairColorHex = "#24191E",
        schoolOutfit = OutfitStyle.CASUAL_PASTEL_KNIT,
        reunionOutfit = OutfitStyle.FESTIVE_SHERWANI_GOLD,
        outfitAccentHex = "#73869B",
        hasGlasses = false
    ),
    val redHands: RedHandsConfig = RedHandsConfig(),
    val enabledShadowPoses: List<ShadowPose> = listOf(
        ShadowPose.RABBIT,
        ShadowPose.BIRD,
        ShadowPose.BUTTERFLY,
        ShadowPose.DOG,
        ShadowPose.KOREAN_HEART
    ),
    val mathQuestions: List<MathQuestion> = listOf(
        MathQuestion(
            id = "math_1",
            type = MathQuestionType.MULTIPLE_CHOICE,
            prompt = "Solve for x:  2x + 6 = 14",
            answer = "4",
            choices = listOf("3", "4", "5", "6"),
            hint = "Subtract 6 from 14 first, then divide by 2.",
            noteDoodle = "Tiny margin sketch of a chenille flower"
        ),
        MathQuestion(
            id = "math_2",
            type = MathQuestionType.NUMERIC,
            prompt = "If a triangle has angles 50° and 60°, what is the third angle?",
            answer = "70",
            hint = "All three angles inside a triangle add up to 180°.",
            noteDoodle = "Two smiley faces drawn in pencil"
        ),
        MathQuestion(
            id = "math_3",
            type = MathQuestionType.MULTIPLE_CHOICE,
            prompt = "What is 15% of 200?",
            answer = "30",
            choices = listOf("20", "25", "30", "35"),
            hint = "10% of 200 is 20, and 5% is half of that.",
            noteDoodle = "Small arrow pointing toward the other desk"
        )
    ),
    val ninthResult: ResultCardConfig = ResultCardConfig(
        yearLabel = "Ninth Class",
        symbolicOnly = false,
        husbandSummary = "Higher Marks (Creator Editable)",
        wifeSummary = "Shared Effort (Creator Editable)",
        rows = listOf(
            ResultSubjectRow("Mathematics", "94 / 100", "86 / 100"),
            ResultSubjectRow("Science", "91 / 100", "88 / 100"),
            ResultSubjectRow("English", "89 / 100", "87 / 100")
        ),
        teasingLine = "Look who topped the board — only by a tiny margin!"
    ),
    val tenthResult: ResultCardConfig = ResultCardConfig(
        yearLabel = "Tenth Class",
        symbolicOnly = false,
        husbandSummary = "Higher Marks (Creator Editable)",
        wifeSummary = "Shared Effort (Creator Editable)",
        rows = listOf(
            ResultSubjectRow("Mathematics", "96 / 100", "89 / 100"),
            ResultSubjectRow("Physics", "92 / 100", "88 / 100"),
            ResultSubjectRow("Chemistry", "90 / 100", "87 / 100")
        ),
        teasingLine = "Same grin as ninth class — some jokes never change."
    ),
    val secondYearCallbacksEnabled: Boolean = true,
    val rareEncounters: List<RareEncounterConfig> = listOf(
        RareEncounterConfig(
            sceneId = SceneId.II_03A_RARE_MEETING_1,
            enabled = true,
            title = "First Rare Encounter",
            venueName = "Quiet Courtyard Crossing",
            dateLabel = "Year 1 (Optional Date)",
            interactionMode = "Brief Wave & Warm Light",
            optionalWords = ""
        ),
        RareEncounterConfig(
            sceneId = SceneId.II_03B_RARE_MEETING_2,
            enabled = true,
            title = "Second Rare Encounter",
            venueName = "Evening Market Walkway",
            dateLabel = "Year 1 (Optional Date)",
            interactionMode = "Brief Conversation",
            optionalWords = ""
        ),
        RareEncounterConfig(
            sceneId = SceneId.II_03C_RARE_MEETING_3,
            enabled = true,
            title = "Third Rare Encounter",
            venueName = "Familiar Corner",
            dateLabel = "Year 2 (Optional Date)",
            interactionMode = "Shared Smile Across Distance",
            optionalWords = ""
        ),
        RareEncounterConfig(
            sceneId = SceneId.II_03D_RARE_MEETING_4,
            enabled = false,
            title = "Fourth Rare Encounter",
            venueName = "Optional Venue",
            dateLabel = "",
            interactionMode = "Brief Greeting",
            optionalWords = ""
        )
    ),
    val confession: ConfessionConfig = ConfessionConfig(),
    val brothersEngagements: List<EngagementEventSlot> = listOf(
        EngagementEventSlot(
            id = "eng_1",
            enabled = true,
            eventTitle = "Elder Brother's Engagement",
            relationLabel = "Her Brother's Engagement",
            venueName = "Pink Drapery & Floral Stage",
            dateLabel = "",
            note = "Even in a room full of guests, his eyes found her first."
        ),
        EngagementEventSlot(
            id = "eng_2",
            enabled = true,
            eventTitle = "Second Brother's Engagement",
            relationLabel = "Her Brother's Engagement",
            venueName = "Golden Lantern Hall",
            dateLabel = "",
            note = "Another family celebration where walking together felt effortless."
        )
    ),
    val parties: List<PartyEventSlot> = listOf(
        PartyEventSlot(
            sceneId = SceneId.III_05A_PARTY_1,
            enabled = true,
            title = "First Celebration Gathering",
            venueName = "Lantern Courtyard",
            dateLabel = "",
            activityNote = "Finding a quiet corner amid laughter and warm lights."
        ),
        PartyEventSlot(
            sceneId = SceneId.III_05B_PARTY_2,
            enabled = true,
            title = "Second Celebration Gathering",
            venueName = "Blossom Pavilion",
            dateLabel = "",
            activityNote = "Sharing dessert and taking a keepsake photo."
        ),
        PartyEventSlot(
            sceneId = SceneId.III_05C_PARTY_3,
            enabled = false,
            title = "Third Celebration Gathering",
            venueName = "Evening Garden",
            dateLabel = "",
            activityNote = "Optional third celebration slot."
        )
    ),
    val sceneOverrides: List<SceneOverrideConfig> = SceneId.entries.map {
        SceneOverrideConfig(sceneId = it, enabled = !it.isOptionalSlot || it == SceneId.II_03A_RARE_MEETING_1 || it == SceneId.II_03B_RARE_MEETING_2 || it == SceneId.II_03C_RARE_MEETING_3 || it == SceneId.III_05A_PARTY_1 || it == SceneId.III_05B_PARTY_2)
    },
    val finale: FinaleConfig = FinaleConfig()
)

@Serializable
data class KeepsakePhoto(
    val id: String,
    val title: String,
    val sceneCode: String,
    val poseLabel: String,
    val timestampMillis: Long,
    val linkedRealPhotoUri: String? = null,
    val paletteTag: String = "Reunion"
)

@Serializable
data class AccessibilitySettings(
    val reducedMotion: Boolean = false,
    val textScale: Float = 1.0f,
    val cameraSensitivity: Float = 1.0f,
    val highContrastPrompts: Boolean = false,
    val dialogueEnabled: Boolean = true,
    val subtitlesEnabled: Boolean = true,
    val gestureAssist: Boolean = true,
    val navigationFlowerTrail: Boolean = true
)

@Serializable
data class AudioSettings(
    val muted: Boolean = false,
    val masterVolume: Float = 0.8f,
    val musicVolume: Float = 0.75f,
    val ambienceVolume: Float = 0.65f,
    val sfxVolume: Float = 0.85f
)

@Serializable
data class PlayerProgressState(
    val saveVersion: Int = 1,
    val hasStartedStory: Boolean = false,
    val currentSceneId: SceneId = SceneId.INTRO_FIRST_FLOWER,
    val completedSceneIds: Set<SceneId> = emptySet(),
    val skippedSceneIds: Set<SceneId> = emptySet(),
    val unlockedFingerHeart: Boolean = false,
    val discoveredMemories: Set<String> = emptySet(),
    val keepsakeAlbum: List<KeepsakePhoto> = emptyList(),
    val finaleCompleted: Boolean = false,
    val giftBuildMode: Boolean = false,
    val accessibility: AccessibilitySettings = AccessibilitySettings(),
    val audio: AudioSettings = AudioSettings()
)

data class ValidationIssue(
    val severity: Severity,
    val area: String,
    val message: String
) {
    enum class Severity { WARNING, ERROR }
}
