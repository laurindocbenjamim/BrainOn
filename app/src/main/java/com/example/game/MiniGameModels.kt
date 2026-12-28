package com.example.game

import androidx.annotation.StringRes
import com.example.R

const val MINI_TOTAL_ROUNDS = 10
const val MINI_POINTS_PER_CORRECT = 10
const val MINI_STREAK_TO_LEVEL_UP = 3
const val MINI_MIN_LEVEL = 1
const val MINI_MAX_LEVEL = 3

const val SEQ_MEMORY_DURATION_MS = 8000L
const val GRID_REVEAL_DURATION_MS = 3000L
const val GRID_SIZE = 4
const val REVERSE_DIGIT_DURATION_MS = 1000L
const val FLASH_INTRO_DURATION_MS = 1400L
const val FLASH_ANSWER_DURATION_MS = 10000L
const val FLASH_MAX_SPEED_BONUS = 10

enum class MiniGameMode(
    @param:StringRes val titleRes: Int,
    @param:StringRes val subtitleRes: Int,
    @param:StringRes val metaRes: Int,
    val samplePreview: String
) {
    NUMBER_SEQUENCE(
        titleRes = R.string.game_sequence_title,
        subtitleRes = R.string.game_sequence_subtitle,
        metaRes = R.string.game_sequence_meta,
        samplePreview = "1,2,3,5,?"
    ),
    GRID_RECALL(
        titleRes = R.string.game_grid_title,
        subtitleRes = R.string.game_grid_subtitle,
        metaRes = R.string.game_grid_meta,
        samplePreview = "4×4"
    ),
    REVERSE_DIGITS(
        titleRes = R.string.game_reverse_title,
        subtitleRes = R.string.game_reverse_subtitle,
        metaRes = R.string.game_reverse_meta,
        samplePreview = "742→247"
    ),
    ODD_ONE_OUT(
        titleRes = R.string.game_odd_title,
        subtitleRes = R.string.game_odd_subtitle,
        metaRes = R.string.game_odd_meta,
        samplePreview = "4,9,15,16"
    ),
    SYMBOL_MATH(
        titleRes = R.string.game_symbol_title,
        subtitleRes = R.string.game_symbol_subtitle,
        metaRes = R.string.game_symbol_meta,
        samplePreview = "●+▲=8"
    ),
    FLASH_MATH(
        titleRes = R.string.game_flash_title,
        subtitleRes = R.string.game_flash_subtitle,
        metaRes = R.string.game_flash_meta,
        samplePreview = "2⁵=32"
    )
}

enum class FlashOp(
    val symbol: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val hintRes: Int
) {
    SUM("+", R.string.flash_op_sum, R.string.flash_op_sum_hint),
    MULTIPLICATION("×", R.string.flash_op_mul, R.string.flash_op_mul_hint),
    DIVISION("÷", R.string.flash_op_div, R.string.flash_op_div_hint),
    POWER("aᵇ", R.string.flash_op_pow, R.string.flash_op_pow_hint)
}

enum class FlashMathPhase {
    OP_INTRO,
    FLASHING,
    ANSWERING
}

enum class SequencePattern {
    FIBONACCI,
    GROWING_DIFF
}

enum class OddRule(val label: String) {
    EVEN("Even numbers"),
    MULTIPLE_OF_3("Multiples of 3"),
    PERFECT_SQUARE("Perfect squares")
}

enum class MathSymbol(val glyph: String) {
    CIRCLE("●"),
    TRIANGLE("▲"),
    SQUARE("■")
}

sealed interface MiniQuestion {
    val roundNumber: Int
    val level: Int
    val explanation: String
}

data class SequenceQuestion(
    override val roundNumber: Int,
    override val level: Int,
    val pattern: SequencePattern,
    val firstNine: List<Int>,
    val missingValue: Int,
    val options: List<Int>,
    val memoryMode: Boolean,
    override val explanation: String
) : MiniQuestion

data class GridQuestion(
    override val roundNumber: Int,
    override val level: Int,
    val targetCells: Set<Int>,
    val targetCount: Int,
    override val explanation: String
) : MiniQuestion

data class ReverseDigitsQuestion(
    override val roundNumber: Int,
    override val level: Int,
    val digits: List<Int>,
    val expectedReverse: String,
    override val explanation: String
) : MiniQuestion

data class OddOneOutQuestion(
    override val roundNumber: Int,
    override val level: Int,
    val numbers: List<Int>,
    val oddValue: Int,
    val rule: OddRule,
    override val explanation: String
) : MiniQuestion

data class EquationTerm(
    val symbol: MathSymbol,
    val sign: String = "+"
)

data class VisualEquation(
    val leftSymbols: List<EquationTerm>,
    val result: Int
)

data class SymbolMathQuestion(
    override val roundNumber: Int,
    override val level: Int,
    val equations: List<VisualEquation>,
    val targetSymbol: MathSymbol,
    val answerValue: Int,
    val options: List<Int>,
    override val explanation: String
) : MiniQuestion

data class FlashMathQuestion(
    override val roundNumber: Int,
    override val level: Int,
    val operation: FlashOp,
    val numbers: List<Int>,
    val flashDurationMs: Long,
    val answerValue: Int,
    val options: List<Int>,
    override val explanation: String
) : MiniQuestion

data class RoundFeedback(
    val isCorrect: Boolean,
    val pointsAwarded: Int,
    val ruleExplanation: String,
    val leveledUpTo: Int? = null,
    val speedBonus: Int = 0,
    val timedOut: Boolean = false,
    val correctAnswerText: String = "",
    val userAnswerText: String = ""
)

data class MiniGameSummary(
    val mode: MiniGameMode,
    val score: Int,
    val maxScore: Int,
    val correctCount: Int,
    val totalRounds: Int,
    val highestLevelReached: Int,
    val bestStreak: Int
)
