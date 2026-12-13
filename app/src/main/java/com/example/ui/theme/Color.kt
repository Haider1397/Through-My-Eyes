package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Paper & Ink UX System (GDD Section 41)
val CreamPaper = Color(0xFFF4E6C9)
val CreamPaperLight = Color(0xFFFAF3E6)
val CreamPaperWarm = Color(0xFFFDF8EE)
val DarkPlumInk = Color(0xFF3A2431)
val MutedPlumInk = Color(0xFF6B4C5E)
val DustyRoseAccent = Color(0xFFD99CAC)
val DustyRoseDeep = Color(0xFFB56E82)
val WarmGoldStitch = Color(0xFFD9A96B)
val StitchedThread = Color(0xFFC4A88E)

// Prologue Palette
val VelvetDark = Color(0xFF1A161E)
val VelvetSoft = Color(0xFF28222E)

// Chapter I — School Palette (README Style Lock)
val SchoolSage = Color(0xFFA9C69A)
val SchoolCream = Color(0xFFF4E6C9)
val SchoolDustyPink = Color(0xFFD99CAC)
val SchoolWarmSun = Color(0xFFFFE1A1)

// Chapter II — Waiting Palette (README Style Lock)
val WaitingSlate = Color(0xFF73869B)
val WaitingMutedSage = Color(0xFF87958A)
val WaitingMist = Color(0xFFD4DCE4)
val WaitingAmber = Color(0xFFD9A96B)

// Chapter III & Finale — Reunion Palette (README Style Lock)
val ReunionPeach = Color(0xFFF2B6A0)
val ReunionBlossom = Color(0xFFE9A5BC)
val ReunionGolden = Color(0xFFF5D18A)
val ReunionLavender = Color(0xFFBDB0DE)

enum class EmotionalPalettePreset {
    PROLOGUE,
    SCHOOL_WARM,
    SCHOOL_PARTY,
    DEPARTURE,
    WAITING_COOL,
    WAITING_ENCOUNTER,
    HOPE,
    CONFESSION_BLOOM,
    CELEBRATION_WARM,
    FINALE
}

data class EmotionalVisualTheme(
    val preset: EmotionalPalettePreset,
    val label: String,
    val skyTop: FloatArray,
    val skyBottom: FloatArray,
    val groundFelt: FloatArray,
    val pathFelt: FloatArray,
    val treeCanopy: FloatArray,
    val sunColor: FloatArray,
    val ambientStrength: Float,
    val bloomRatio: Float,
    val rainIntensity: Float,
    val fogDensity: Float,
    val accentColor: Color,
    val hudSurfaceColor: Color,
    val hudInkColor: Color
)

fun paletteForPreset(preset: EmotionalPalettePreset): EmotionalVisualTheme = when (preset) {
    EmotionalPalettePreset.PROLOGUE -> EmotionalVisualTheme(
        preset = preset,
        label = "The First Flower",
        skyTop = floatArrayOf(0.08f, 0.06f, 0.11f),
        skyBottom = floatArrayOf(0.14f, 0.11f, 0.17f),
        groundFelt = floatArrayOf(0.11f, 0.09f, 0.14f),
        pathFelt = floatArrayOf(0.22f, 0.27f, 0.21f),
        treeCanopy = floatArrayOf(0.25f, 0.33f, 0.24f),
        sunColor = floatArrayOf(1.0f, 0.88f, 0.63f),
        ambientStrength = 0.35f,
        bloomRatio = 0.15f,
        rainIntensity = 0.0f,
        fogDensity = 0.045f,
        accentColor = ReunionGolden,
        hudSurfaceColor = VelvetSoft,
        hudInkColor = CreamPaperLight
    )
    EmotionalPalettePreset.SCHOOL_WARM, EmotionalPalettePreset.SCHOOL_PARTY -> EmotionalVisualTheme(
        preset = preset,
        label = "School Sunlight",
        skyTop = floatArrayOf(0.95f, 0.90f, 0.80f),
        skyBottom = floatArrayOf(1.0f, 0.92f, 0.76f),
        groundFelt = floatArrayOf(0.66f, 0.78f, 0.60f), // #A9C69A
        pathFelt = floatArrayOf(0.96f, 0.90f, 0.79f),   // #F4E6C9
        treeCanopy = floatArrayOf(0.49f, 0.64f, 0.45f),
        sunColor = floatArrayOf(1.0f, 0.88f, 0.63f),    // #FFE1A1
        ambientStrength = 0.72f,
        bloomRatio = if (preset == EmotionalPalettePreset.SCHOOL_PARTY) 0.85f else 0.65f,
        rainIntensity = 0.0f,
        fogDensity = 0.012f,
        accentColor = SchoolDustyPink,
        hudSurfaceColor = CreamPaperLight,
        hudInkColor = DarkPlumInk
    )
    EmotionalPalettePreset.DEPARTURE -> EmotionalVisualTheme(
        preset = preset,
        label = "Late Afternoon",
        skyTop = floatArrayOf(0.68f, 0.71f, 0.77f),
        skyBottom = floatArrayOf(0.89f, 0.82f, 0.72f),
        groundFelt = floatArrayOf(0.55f, 0.64f, 0.54f),
        pathFelt = floatArrayOf(0.84f, 0.80f, 0.74f),
        treeCanopy = floatArrayOf(0.42f, 0.52f, 0.43f),
        sunColor = floatArrayOf(0.92f, 0.78f, 0.58f),
        ambientStrength = 0.58f,
        bloomRatio = 0.28f,
        rainIntensity = 0.0f,
        fogDensity = 0.020f,
        accentColor = WaitingAmber,
        hudSurfaceColor = CreamPaper,
        hudInkColor = DarkPlumInk
    )
    EmotionalPalettePreset.WAITING_COOL -> EmotionalVisualTheme(
        preset = preset,
        label = "Quiet Distance",
        skyTop = floatArrayOf(0.45f, 0.53f, 0.61f),    // #73869B
        skyBottom = floatArrayOf(0.83f, 0.86f, 0.89f), // #D4DCE4
        groundFelt = floatArrayOf(0.53f, 0.58f, 0.54f),// #87958A
        pathFelt = floatArrayOf(0.75f, 0.78f, 0.81f),
        treeCanopy = floatArrayOf(0.41f, 0.48f, 0.45f),
        sunColor = floatArrayOf(0.85f, 0.66f, 0.42f),  // isolated amber #D9A96B
        ambientStrength = 0.46f,
        bloomRatio = 0.08f,
        rainIntensity = 0.65f,
        fogDensity = 0.028f,
        accentColor = WaitingSlate,
        hudSurfaceColor = WaitingMist,
        hudInkColor = Color(0xFF23303D)
    )
    EmotionalPalettePreset.WAITING_ENCOUNTER -> EmotionalVisualTheme(
        preset = preset,
        label = "Brief Warmth",
        skyTop = floatArrayOf(0.54f, 0.60f, 0.67f),
        skyBottom = floatArrayOf(0.88f, 0.83f, 0.76f),
        groundFelt = floatArrayOf(0.57f, 0.64f, 0.56f),
        pathFelt = floatArrayOf(0.84f, 0.81f, 0.76f),
        treeCanopy = floatArrayOf(0.45f, 0.54f, 0.46f),
        sunColor = floatArrayOf(0.95f, 0.76f, 0.48f),
        ambientStrength = 0.58f,
        bloomRatio = 0.35f,
        rainIntensity = 0.15f,
        fogDensity = 0.018f,
        accentColor = WaitingAmber,
        hudSurfaceColor = CreamPaperLight,
        hudInkColor = DarkPlumInk
    )
    EmotionalPalettePreset.HOPE -> EmotionalVisualTheme(
        preset = preset,
        label = "A Little Hope",
        skyTop = floatArrayOf(0.68f, 0.72f, 0.80f),
        skyBottom = floatArrayOf(0.96f, 0.84f, 0.75f),
        groundFelt = floatArrayOf(0.60f, 0.71f, 0.57f),
        pathFelt = floatArrayOf(0.92f, 0.86f, 0.77f),
        treeCanopy = floatArrayOf(0.48f, 0.60f, 0.45f),
        sunColor = floatArrayOf(0.98f, 0.84f, 0.58f),
        ambientStrength = 0.64f,
        bloomRatio = 0.45f,
        rainIntensity = 0.0f,
        fogDensity = 0.015f,
        accentColor = ReunionPeach,
        hudSurfaceColor = CreamPaperLight,
        hudInkColor = DarkPlumInk
    )
    EmotionalPalettePreset.CONFESSION_BLOOM,
    EmotionalPalettePreset.CELEBRATION_WARM,
    EmotionalPalettePreset.FINALE -> EmotionalVisualTheme(
        preset = preset,
        label = if (preset == EmotionalPalettePreset.FINALE) "Memory Hill" else "In Full Bloom",
        skyTop = floatArrayOf(0.74f, 0.69f, 0.87f),    // #BDB0DE lavender twilight/dawn
        skyBottom = floatArrayOf(0.95f, 0.71f, 0.63f), // #F2B6A0 peach
        groundFelt = floatArrayOf(0.66f, 0.79f, 0.58f),
        pathFelt = floatArrayOf(0.97f, 0.90f, 0.76f),
        treeCanopy = floatArrayOf(0.55f, 0.70f, 0.46f),
        sunColor = floatArrayOf(0.96f, 0.82f, 0.54f),  // #F5D18A golden
        ambientStrength = 0.80f,
        bloomRatio = 1.0f,
        rainIntensity = 0.0f,
        fogDensity = 0.008f,
        accentColor = ReunionBlossom,
        hudSurfaceColor = CreamPaperWarm,
        hudInkColor = DarkPlumInk
    )
}
