package com.example.game

import androidx.annotation.StringRes
import com.example.R

const val TOTAL_QUESTIONS = 25
const val OPTIONS_COUNT = 7
const val MIN_CODE_LENGTH = 6
const val MAX_CODE_LENGTH = 9

enum class GameMode {
    NUMBERS,
    ALPHANUMERIC
}

enum class MemorizePace(
    val durationMs: Long,
    @param:StringRes val labelRes: Int
) {
    FAST(durationMs = 1800L, labelRes = R.string.pace_fast),
    BALANCED(durationMs = 2600L, labelRes = R.string.pace_balanced),
    RELAXED(durationMs = 3600L, labelRes = R.string.pace_relaxed)
}

enum class AppScreen {
    WELCOME,
    GAME,
    NAME_GATE,
    RESULTS
}

enum class QuestionPhase {
    MEMORIZE,
    IDENTIFY,
    LOCKED
}

enum class ResultsFilter {
    ALL,
    CORRECT,
    MISSED
}

enum class RankTier(@param:StringRes val titleRes: Int, val minScore: Int) {
    GRANDMASTER(R.string.rank_grandmaster, 23),
    CIPHER_ACE(R.string.rank_ace, 19),
    SHARP_MIND(R.string.rank_sharp, 14),
    RISING_RECALL(R.string.rank_rising, 9),
    WARM_UP(R.string.rank_warmup, 0);

    companion object {
        fun fromScore(score: Int): RankTier =
            entries.firstOrNull { score >= it.minScore } ?: WARM_UP
    }
}

data class MemoryQuestion(
    val roundIndex: Int,
    val targetCode: String,
    val options: List<String>,
    val length: Int = targetCode.length
)

data class PlayerAnswer(
    val roundIndex: Int,
    val targetCode: String,
    val selectedOption: String,
    val responseTimeMs: Long,
    val isCorrect: Boolean = selectedOption == targetCode
)

data class LengthStat(
    val length: Int,
    val correct: Int,
    val total: Int
) {
    val accuracy: Float get() = if (total == 0) 0f else correct.toFloat() / total.toFloat()
}

data class GameResultReport(
    val playerName: String,
    val mode: GameMode,
    val totalQuestions: Int,
    val correctCount: Int,
    val accuracyPercent: Int,
    val xpEarned: Int,
    val bestStreak: Int,
    val averageResponseMs: Long,
    val totalRunTimeMs: Long,
    val rank: RankTier,
    val lengthStats: List<LengthStat>,
    val answers: List<PlayerAnswer>
)
