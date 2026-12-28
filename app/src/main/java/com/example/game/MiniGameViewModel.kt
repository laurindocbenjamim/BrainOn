package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MiniGameUiState(
    val mode: MiniGameMode = MiniGameMode.NUMBER_SEQUENCE,
    val roundNumber: Int = 1,
    val level: Int = MINI_MIN_LEVEL,
    val highestLevelReached: Int = MINI_MIN_LEVEL,
    val score: Int = 0,
    val correctCount: Int = 0,
    val levelStreak: Int = 0,
    val overallStreak: Int = 0,
    val bestStreak: Int = 0,
    val question: MiniQuestion? = null,
    val feedback: RoundFeedback? = null,
    val summary: MiniGameSummary? = null,
    val showExitDialog: Boolean = false,

    // Number Sequence memory mode state (Level 2+)
    val seqCountdownProgress: Float = 1f,
    val seqRemainingSec: Float = 0f,
    val isSeqHidden: Boolean = false,
    val showSeqOptions: Boolean = true,

    // Grid Recall state
    val isGridRevealing: Boolean = false,
    val gridRevealProgress: Float = 1f,
    val gridRemainingSec: Float = 0f,
    val selectedGridCells: Set<Int> = emptySet(),

    // Reverse Digits state
    val isReverseShowing: Boolean = false,
    val activeDigitIndex: Int = -1,
    val activeDigitVisible: Boolean = false,
    val reverseInput: String = "",

    // Single-choice highlight state (Sequence, Odd One Out, Symbol Math, Flash Math)
    val selectedIntAnswer: Int? = null,

    // Flash Math state
    val flashPhase: FlashMathPhase = FlashMathPhase.OP_INTRO,
    val flashNumberIndex: Int = -1,
    val flashNumberVisible: Boolean = false,
    val flashAnswerProgress: Float = 1f,
    val flashAnswerRemainingSec: Float = FLASH_ANSWER_DURATION_MS / 1000f
)

class MiniGameViewModel : ViewModel() {
    private val generator = MiniGameGenerators()

    private val _uiState = MutableStateFlow(MiniGameUiState())
    val uiState: StateFlow<MiniGameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun startSession(mode: MiniGameMode) {
        timerJob?.cancel()
        val firstQuestion = generator.generateQuestion(
            mode = mode,
            roundNumber = 1,
            level = MINI_MIN_LEVEL
        )
        _uiState.value = MiniGameUiState(
            mode = mode,
            roundNumber = 1,
            level = MINI_MIN_LEVEL,
            highestLevelReached = MINI_MIN_LEVEL,
            score = 0,
            correctCount = 0,
            levelStreak = 0,
            overallStreak = 0,
            bestStreak = 0,
            question = firstQuestion
        )
        preparePhaseForQuestion(firstQuestion)
    }

    private fun preparePhaseForQuestion(question: MiniQuestion) {
        timerJob?.cancel()
        when (question) {
            is SequenceQuestion -> {
                if (question.memoryMode) {
                    _uiState.update {
                        it.copy(
                            isSeqHidden = false,
                            showSeqOptions = false,
                            seqCountdownProgress = 1f,
                            seqRemainingSec = SEQ_MEMORY_DURATION_MS / 1000f,
                            selectedIntAnswer = null,
                            feedback = null
                        )
                    }
                    startSequenceMemoryTimer()
                } else {
                    _uiState.update {
                        it.copy(
                            isSeqHidden = false,
                            showSeqOptions = true,
                            seqCountdownProgress = 0f,
                            seqRemainingSec = 0f,
                            selectedIntAnswer = null,
                            feedback = null
                        )
                    }
                }
            }

            is GridQuestion -> {
                _uiState.update {
                    it.copy(
                        isGridRevealing = true,
                        gridRevealProgress = 1f,
                        gridRemainingSec = GRID_REVEAL_DURATION_MS / 1000f,
                        selectedGridCells = emptySet(),
                        feedback = null
                    )
                }
                startGridRevealTimer()
            }

            is ReverseDigitsQuestion -> {
                _uiState.update {
                    it.copy(
                        isReverseShowing = true,
                        activeDigitIndex = -1,
                        activeDigitVisible = false,
                        reverseInput = "",
                        feedback = null
                    )
                }
                startReverseDigitPlayback(question.digits)
            }

            is OddOneOutQuestion, is SymbolMathQuestion -> {
                _uiState.update {
                    it.copy(
                        selectedIntAnswer = null,
                        feedback = null
                    )
                }
            }

            is FlashMathQuestion -> {
                _uiState.update {
                    it.copy(
                        flashPhase = FlashMathPhase.OP_INTRO,
                        flashNumberIndex = -1,
                        flashNumberVisible = false,
                        flashAnswerProgress = 1f,
                        flashAnswerRemainingSec = FLASH_ANSWER_DURATION_MS / 1000f,
                        selectedIntAnswer = null,
                        feedback = null
                    )
                }
                startFlashMathSequence(question)
            }
        }
    }

    private fun startFlashMathSequence(question: FlashMathQuestion) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            // Phase 1: Announce operation before numbers appear
            delay(FLASH_INTRO_DURATION_MS)

            // Phase 2: Flash numbers one at a time in the center of the screen
            _uiState.update {
                it.copy(
                    flashPhase = FlashMathPhase.FLASHING,
                    flashNumberIndex = -1,
                    flashNumberVisible = false
                )
            }
            val gapMs = 130L.coerceAtMost(question.flashDurationMs / 4L)
            val holdMs = (question.flashDurationMs - gapMs).coerceAtLeast(300L)

            for (i in question.numbers.indices) {
                _uiState.update {
                    it.copy(
                        flashNumberIndex = i,
                        flashNumberVisible = true
                    )
                }
                delay(holdMs)
                _uiState.update { it.copy(flashNumberVisible = false) }
                delay(gapMs)
            }

            // Phase 3: Hide numbers, show 4 options, and give 10 seconds to answer
            _uiState.update {
                it.copy(
                    flashPhase = FlashMathPhase.ANSWERING,
                    flashNumberIndex = -1,
                    flashNumberVisible = false,
                    flashAnswerProgress = 1f,
                    flashAnswerRemainingSec = FLASH_ANSWER_DURATION_MS / 1000f
                )
            }

            val answerStartAt = System.currentTimeMillis()
            while (true) {
                val elapsed = System.currentTimeMillis() - answerStartAt
                val remaining = (FLASH_ANSWER_DURATION_MS - elapsed).coerceAtLeast(0L)
                _uiState.update {
                    it.copy(
                        flashAnswerProgress = remaining.toFloat() / FLASH_ANSWER_DURATION_MS.toFloat(),
                        flashAnswerRemainingSec = remaining / 1000f
                    )
                }
                if (remaining <= 0L) break
                delay(40L)
            }

            // Time expired without an answer
            recordAnswer(
                isCorrect = false,
                explanation = question.explanation,
                correctText = question.answerValue.toString(),
                userText = "Timed out",
                speedBonus = 0,
                timedOut = true
            )
        }
    }

    private fun startSequenceMemoryTimer() {
        timerJob?.cancel()
        val startAt = System.currentTimeMillis()
        timerJob = viewModelScope.launch {
            while (true) {
                val elapsed = System.currentTimeMillis() - startAt
                val remaining = (SEQ_MEMORY_DURATION_MS - elapsed).coerceAtLeast(0L)
                _uiState.update {
                    it.copy(
                        seqCountdownProgress = remaining.toFloat() / SEQ_MEMORY_DURATION_MS.toFloat(),
                        seqRemainingSec = remaining / 1000f
                    )
                }
                if (remaining <= 0L) break
                delay(40L)
            }
            _uiState.update {
                it.copy(
                    isSeqHidden = true,
                    showSeqOptions = true,
                    seqCountdownProgress = 0f,
                    seqRemainingSec = 0f
                )
            }
        }
    }

    fun hideSequenceNow() {
        val state = _uiState.value
        if (state.question !is SequenceQuestion || state.showSeqOptions || state.feedback != null) return
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                isSeqHidden = true,
                showSeqOptions = true,
                seqCountdownProgress = 0f,
                seqRemainingSec = 0f
            )
        }
    }

    private fun startGridRevealTimer() {
        timerJob?.cancel()
        val startAt = System.currentTimeMillis()
        timerJob = viewModelScope.launch {
            while (true) {
                val elapsed = System.currentTimeMillis() - startAt
                val remaining = (GRID_REVEAL_DURATION_MS - elapsed).coerceAtLeast(0L)
                _uiState.update {
                    it.copy(
                        gridRevealProgress = remaining.toFloat() / GRID_REVEAL_DURATION_MS.toFloat(),
                        gridRemainingSec = remaining / 1000f
                    )
                }
                if (remaining <= 0L) break
                delay(40L)
            }
            _uiState.update {
                it.copy(
                    isGridRevealing = false,
                    gridRevealProgress = 0f,
                    gridRemainingSec = 0f
                )
            }
        }
    }

    private fun startReverseDigitPlayback(digits: List<Int>) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            // Brief settle pause before first digit flashes
            delay(280L)
            for (i in digits.indices) {
                _uiState.update {
                    it.copy(
                        isReverseShowing = true,
                        activeDigitIndex = i,
                        activeDigitVisible = true
                    )
                }
                delay(REVERSE_DIGIT_DURATION_MS - 140L)
                _uiState.update { it.copy(activeDigitVisible = false) }
                delay(140L)
            }
            _uiState.update {
                it.copy(
                    isReverseShowing = false,
                    activeDigitIndex = -1,
                    activeDigitVisible = false
                )
            }
        }
    }

    // -------------------------------------------------------------------------
    // User Input Handlers
    // -------------------------------------------------------------------------
    fun submitSequenceAnswer(choice: Int) {
        val state = _uiState.value
        val q = state.question as? SequenceQuestion ?: return
        if (state.feedback != null || !state.showSeqOptions) return

        val isCorrect = choice == q.missingValue
        _uiState.update {
            it.copy(
                selectedIntAnswer = choice,
                isSeqHidden = false // reveal sequence + answer after responding
            )
        }
        recordAnswer(
            isCorrect = isCorrect,
            explanation = q.explanation,
            correctText = q.missingValue.toString(),
            userText = choice.toString()
        )
    }

    fun toggleGridCell(index: Int) {
        val state = _uiState.value
        val q = state.question as? GridQuestion ?: return
        if (state.isGridRevealing || state.feedback != null) return

        _uiState.update { current ->
            val next = current.selectedGridCells.toMutableSet()
            if (index in next) {
                next.remove(index)
            } else if (next.size < q.targetCount) {
                next.add(index)
            }
            current.copy(selectedGridCells = next)
        }
    }

    fun clearGridSelection() {
        val state = _uiState.value
        if (state.isGridRevealing || state.feedback != null) return
        _uiState.update { it.copy(selectedGridCells = emptySet()) }
    }

    fun submitGridAnswer() {
        val state = _uiState.value
        val q = state.question as? GridQuestion ?: return
        if (state.isGridRevealing || state.feedback != null) return
        if (state.selectedGridCells.size != q.targetCount) return

        val matches = state.selectedGridCells.intersect(q.targetCells).size
        val isCorrect = matches == q.targetCount
        val detail = if (isCorrect) {
            "Matched all ${q.targetCount} highlighted cells on the 4×4 grid!"
        } else {
            "Matched $matches of ${q.targetCount} cells. Missed cells are outlined in amber, wrong taps in coral."
        }
        recordAnswer(
            isCorrect = isCorrect,
            explanation = detail,
            correctText = "${q.targetCount} tiles",
            userText = "$matches matched"
        )
    }

    fun appendReverseDigit(digit: Int) {
        val state = _uiState.value
        val q = state.question as? ReverseDigitsQuestion ?: return
        if (state.isReverseShowing || state.feedback != null) return
        if (state.reverseInput.length >= q.digits.size) return

        _uiState.update { it.copy(reverseInput = it.reverseInput + digit.toString()) }
    }

    fun backspaceReverseDigit() {
        val state = _uiState.value
        if (state.isReverseShowing || state.feedback != null) return
        _uiState.update { it.copy(reverseInput = it.reverseInput.dropLast(1)) }
    }

    fun clearReverseInput() {
        val state = _uiState.value
        if (state.isReverseShowing || state.feedback != null) return
        _uiState.update { it.copy(reverseInput = "") }
    }

    fun submitReverseAnswer() {
        val state = _uiState.value
        val q = state.question as? ReverseDigitsQuestion ?: return
        if (state.isReverseShowing || state.feedback != null) return
        if (state.reverseInput.length != q.digits.size) return

        val isCorrect = state.reverseInput == q.expectedReverse
        recordAnswer(
            isCorrect = isCorrect,
            explanation = q.explanation,
            correctText = q.expectedReverse,
            userText = state.reverseInput
        )
    }

    fun submitOddOneOut(choice: Int) {
        val state = _uiState.value
        val q = state.question as? OddOneOutQuestion ?: return
        if (state.feedback != null) return

        _uiState.update { it.copy(selectedIntAnswer = choice) }
        recordAnswer(
            isCorrect = choice == q.oddValue,
            explanation = q.explanation,
            correctText = q.oddValue.toString(),
            userText = choice.toString()
        )
    }

    fun submitSymbolMath(choice: Int) {
        val state = _uiState.value
        val q = state.question as? SymbolMathQuestion ?: return
        if (state.feedback != null) return

        _uiState.update { it.copy(selectedIntAnswer = choice) }
        recordAnswer(
            isCorrect = choice == q.answerValue,
            explanation = q.explanation,
            correctText = "${q.targetSymbol.glyph} = ${q.answerValue}",
            userText = "${q.targetSymbol.glyph} = $choice"
        )
    }

    fun submitFlashMath(choice: Int) {
        val state = _uiState.value
        val q = state.question as? FlashMathQuestion ?: return
        if (state.feedback != null || state.flashPhase != FlashMathPhase.ANSWERING) return

        val isCorrect = choice == q.answerValue
        val remainingFraction = state.flashAnswerProgress.coerceIn(0f, 1f)
        val bonus = if (isCorrect) {
            kotlin.math.ceil(remainingFraction * FLASH_MAX_SPEED_BONUS).toInt()
                .coerceIn(0, FLASH_MAX_SPEED_BONUS)
        } else 0

        _uiState.update { it.copy(selectedIntAnswer = choice) }
        recordAnswer(
            isCorrect = isCorrect,
            explanation = q.explanation,
            correctText = q.answerValue.toString(),
            userText = choice.toString(),
            speedBonus = bonus,
            timedOut = false
        )
    }

    private fun recordAnswer(
        isCorrect: Boolean,
        explanation: String,
        correctText: String,
        userText: String,
        speedBonus: Int = 0,
        timedOut: Boolean = false
    ) {
        timerJob?.cancel()
        _uiState.update { state ->
            val pointsAwarded = if (isCorrect) MINI_POINTS_PER_CORRECT + speedBonus else 0
            val newScore = state.score + pointsAwarded
            val newCorrectCount = state.correctCount + if (isCorrect) 1 else 0
            val newOverallStreak = if (isCorrect) state.overallStreak + 1 else 0
            val newBestStreak = maxOf(state.bestStreak, newOverallStreak)

            var newLevel = state.level
            var newLevelStreak = if (isCorrect) state.levelStreak + 1 else 0
            var leveledUpTo: Int? = null

            if (newLevelStreak >= MINI_STREAK_TO_LEVEL_UP && newLevel < MINI_MAX_LEVEL) {
                newLevel += 1
                newLevelStreak = 0
                leveledUpTo = newLevel
            } else if (newLevel == MINI_MAX_LEVEL) {
                newLevelStreak = newLevelStreak.coerceAtMost(MINI_STREAK_TO_LEVEL_UP)
            }

            val feedback = RoundFeedback(
                isCorrect = isCorrect,
                pointsAwarded = pointsAwarded,
                ruleExplanation = explanation,
                leveledUpTo = leveledUpTo,
                speedBonus = speedBonus,
                timedOut = timedOut,
                correctAnswerText = correctText,
                userAnswerText = userText
            )

            state.copy(
                score = newScore,
                correctCount = newCorrectCount,
                level = newLevel,
                highestLevelReached = maxOf(state.highestLevelReached, newLevel),
                levelStreak = newLevelStreak,
                overallStreak = newOverallStreak,
                bestStreak = newBestStreak,
                feedback = feedback
            )
        }
    }

    fun nextRoundOrFinish() {
        val state = _uiState.value
        if (state.feedback == null) return

        if (state.roundNumber >= MINI_TOTAL_ROUNDS) {
            val perRoundMax = if (state.mode == MiniGameMode.FLASH_MATH) {
                MINI_POINTS_PER_CORRECT + FLASH_MAX_SPEED_BONUS
            } else {
                MINI_POINTS_PER_CORRECT
            }
            val summary = MiniGameSummary(
                mode = state.mode,
                score = state.score,
                maxScore = MINI_TOTAL_ROUNDS * perRoundMax,
                correctCount = state.correctCount,
                totalRounds = MINI_TOTAL_ROUNDS,
                highestLevelReached = state.highestLevelReached,
                bestStreak = state.bestStreak
            )
            _uiState.update { it.copy(summary = summary) }
        } else {
            val nextRound = state.roundNumber + 1
            val nextQuestion = generator.generateQuestion(
                mode = state.mode,
                roundNumber = nextRound,
                level = state.level
            )
            _uiState.update {
                it.copy(
                    roundNumber = nextRound,
                    question = nextQuestion,
                    feedback = null
                )
            }
            preparePhaseForQuestion(nextQuestion)
        }
    }

    fun requestExitDialog(show: Boolean) {
        _uiState.update { it.copy(showExitDialog = show) }
    }

    fun resetTimers() {
        timerJob?.cancel()
        _uiState.update { it.copy(showExitDialog = false) }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
