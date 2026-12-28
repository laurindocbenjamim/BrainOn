package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppTheme(val displayName: String) {
    SUNNY_PAPER("Sunny Paper"),
    FRESH_MINT("Fresh Mint"),
    BOLD_POP("Bold Pop")
}

data class BrainOnPalette(
    val background: Color,
    val card: Color,
    val cardBorder: Color,
    val controlBorder: Color,
    val cellBg: Color,
    val accent: Color,
    val badgeBg: Color,
    val badgeText: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val onAccent: Color,
    val correct: Color,
    val correctBg: Color,
    val wrong: Color,
    val wrongBg: Color
)

// Sampled directly from the user's attached theme preview,
// with high-contrast gray/black control borders and visible cell backgrounds.
val SunnyPaperPalette = BrainOnPalette(
    background = Color(0xFFFFF8EE),
    card = Color(0xFFFFFFFF),
    cardBorder = Color(0xFF4A433D),
    controlBorder = Color(0xFF332D28),
    cellBg = Color(0xFFF0E2D0),
    accent = Color(0xFFB84A27),
    badgeBg = Color(0xFFEAD7C0),
    badgeText = Color(0xFF1F1A16),
    textPrimary = Color(0xFF1F1A16),
    textSecondary = Color(0xFF4F4740),
    onAccent = Color(0xFFFFFFFF),
    correct = Color(0xFF216625),
    correctBg = Color(0xFFD6EED8),
    wrong = Color(0xFFA81D1D),
    wrongBg = Color(0xFFFADAD9)
)

val FreshMintPalette = BrainOnPalette(
    background = Color(0xFFF1F8F5),
    card = Color(0xFFFFFFFF),
    cardBorder = Color(0xFF2F4A42),
    controlBorder = Color(0xFF1F3630),
    cellBg = Color(0xFFCDE5DC),
    accent = Color(0xFF0F6E56),
    badgeBg = Color(0xFFC3DFD4),
    badgeText = Color(0xFF102A23),
    textPrimary = Color(0xFF102A23),
    textSecondary = Color(0xFF35524A),
    onAccent = Color(0xFFFFFFFF),
    correct = Color(0xFF216625),
    correctBg = Color(0xFFD6EED8),
    wrong = Color(0xFFA81D1D),
    wrongBg = Color(0xFFFADAD9)
)

val BoldPopPalette = BrainOnPalette(
    background = Color(0xFFF6F4FF),
    card = Color(0xFFFFFFFF),
    cardBorder = Color(0xFF3A3256),
    controlBorder = Color(0xFF221C3A),
    cellBg = Color(0xFFE6E0FA),
    accent = Color(0xFF5A3FD6),
    badgeBg = Color(0xFFFFDC52),
    badgeText = Color(0xFF1B1533),
    textPrimary = Color(0xFF1B1533),
    textSecondary = Color(0xFF463F62),
    onAccent = Color(0xFFFFFFFF),
    correct = Color(0xFF216625),
    correctBg = Color(0xFFD6EED8),
    wrong = Color(0xFFA81D1D),
    wrongBg = Color(0xFFFADAD9)
)

fun AppTheme.palette(): BrainOnPalette = when (this) {
    AppTheme.SUNNY_PAPER -> SunnyPaperPalette
    AppTheme.FRESH_MINT -> FreshMintPalette
    AppTheme.BOLD_POP -> BoldPopPalette
}

// Default static tokens (Sunny Paper) kept for non-Composable fallbacks
val ObsidianBg = SunnyPaperPalette.background
val DeepNavy = SunnyPaperPalette.badgeBg
val SlateSurface = SunnyPaperPalette.card
val SlateSurfaceElevated = SunnyPaperPalette.card
val SlateBorder = SunnyPaperPalette.cardBorder
val SlateBorderSubtle = SunnyPaperPalette.cardBorder

val ElectricCyan = SunnyPaperPalette.accent
val ElectricCyanDeep = Color(0xFF963A1D)
val ElectricCyanContainer = SunnyPaperPalette.badgeBg

val AmberGold = SunnyPaperPalette.accent
val AmberGoldDeep = Color(0xFF963A1D)
val AmberGoldContainer = SunnyPaperPalette.badgeBg
val NeuralViolet = SunnyPaperPalette.accent

val MintSuccess = SunnyPaperPalette.correct
val MintSuccessContainer = SunnyPaperPalette.correctBg
val CoralMissed = SunnyPaperPalette.wrong
val CoralMissedContainer = SunnyPaperPalette.wrongBg

val InkPrimary = SunnyPaperPalette.textPrimary
val InkSecondary = SunnyPaperPalette.textSecondary
val InkMuted = SunnyPaperPalette.textSecondary
val InkOnAccent = Color(0xFFFFFFFF)
