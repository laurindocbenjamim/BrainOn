package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.theme.AppTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class GameUiState(
    val screen: AppScreen = AppScreen.WELCOME,
    val selectedMode: GameMode = GameMode.NUMBERS,
    val pace: MemorizePace = MemorizePace.BALANCED,
    val appTheme: AppTheme = AppTheme.SUNNY_PAPER,
    val questions: List<MemoryQuestion> = emptyList(),
    val currentRoundIndex: Int = 0,
    val phase: QuestionPhase = QuestionPhase.MEMORIZE,
    val memorizeProgress: Float = 1f,
    val memorizeRemainingSec: Float = 2.6f,
    val identifyElapsedMs: Long = 0L,
    val lockedOption: String? = null,
    val totalRunTimeMs: Long = 0L,
    val showExitDialog: Boolean = false,
    val playerNameInput: String = "",
    val playerNameError: Boolean = false,
    val resultsFilter: ResultsFilter = ResultsFilter.ALL,
    val report: GameResultReport? = null
) {
    val currentQuestion: MemoryQuestion?
        get() = questions.getOrNull(currentRoundIndex)

    val displayRoundNumber: Int
        get() = (currentRoundIndex + 1).coerceAtMost(TOTAL_QUESTIONS)
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val generator = MemoryQuestionGenerator()
    private val prefs = PreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val recordedAnswers = mutableListOf<PlayerAnswer>()
    private var memorizeJob: Job? = null
    private var identifyTimerJob: Job? = null
    private var advanceJob: Job? = null
    private var identifyStartedAtMs: Long = 0L
    private var sessionStartedAtMs: Long = 0L

    init {
        viewModelScope.launch {
            prefs.selectedPaceFlow.collect { savedPace ->
                _uiState.update { state ->
                    if (state.screen == AppScreen.WELCOME) {
                        state.copy(
                            pace = savedPace,
                            memorizeRemainingSec = savedPace.durationMs / 1000f
                        )
                    } else {
                        state.copy(pace = savedPace)
                    }
                }
            }
        }
        viewModelScope.launch {
            prefs.selectedThemeFlow.collect { savedTheme ->
                _uiState.update { state -> state.copy(appTheme = savedTheme) }
            }
        }
    }

    fun selectMode(mode: GameMode) {
        _uiState.update { it.copy(selectedMode = mode) }
    }

    fun selectTheme(theme: AppTheme) {
        _uiState.update { it.copy(appTheme = theme) }
        viewModelScope.launch {
            prefs.saveTheme(theme)
        }
    }

    fun selectPace(pace: MemorizePace) {
        _uiState.update {
            it.copy(
                pace = pace,
                memorizeRemainingSec = pace.durationMs / 1000f
            )
        }
        viewModelScope.launch {
            prefs.savePace(pace)
        }
    }

    fun startGame(mode: GameMode = _uiState.value.selectedMode) {
        cancelTimers()
        recordedAnswers.clear()
        val sessionQuestions = generator.generateSession(mode, TOTAL_QUESTIONS)
        sessionStartedAtMs = System.currentTimeMillis()

        _uiState.update {
            it.copy(
                screen = AppScreen.GAME,
                selectedMode = mode,
                questions = sessionQuestions,
                currentRoundIndex = 0,
                phase = QuestionPhase.MEMORIZE,
                memorizeProgress = 1f,
                memorizeRemainingSec = it.pace.durationMs / 1000f,
                identifyElapsedMs = 0L,
                lockedOption = null,
                totalRunTimeMs = 0L,
                showExitDialog = false,
                playerNameInput = it.playerNameInput,
                playerNameError = false,
                resultsFilter = ResultsFilter.ALL,
                report = null
            )
        }
        startMemorizeCountdown()
    }

    fun skipMemorizeEarly() {
        val current = _uiState.value
        if (current.screen != AppScreen.GAME || current.phase != QuestionPhase.MEMORIZE) return
        memorizeJob?.cancel()
        transitionToIdentify()
    }

    fun selectOption(option: String) {
        val state = _uiState.value
        if (state.screen != AppScreen.GAME || state.phase != QuestionPhase.IDENTIFY) return
        val question = state.currentQuestion ?: return

        identifyTimerJob?.cancel()
        val elapsedMs = (System.currentTimeMillis() - identifyStartedAtMs).coerceAtLeast(120L)

        // Store privately — do NOT expose correctness or score in UI state until Name Gate is completed!
        recordedAnswers.add(
            PlayerAnswer(
                roundIndex = question.roundIndex,
                targetCode = question.targetCode,
                selectedOption = option,
                responseTimeMs = elapsedMs
            )
        )

        _uiState.update {
            it.copy(
                phase = QuestionPhase.LOCKED,
                lockedOption = option,
                identifyElapsedMs = elapsedMs
            )
        }

        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(340L)
            val nextIndex = state.currentRoundIndex + 1
            if (nextIndex >= state.questions.size) {
                val totalRunTime = (System.currentTimeMillis() - sessionStartedAtMs).coerceAtLeast(1000L)
                _uiState.update {
                    it.copy(
                        screen = AppScreen.NAME_GATE,
                        lockedOption = null,
                        totalRunTimeMs = totalRunTime,
                        playerNameError = false
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        currentRoundIndex = nextIndex,
                        phase = QuestionPhase.MEMORIZE,
                        memorizeProgress = 1f,
                        memorizeRemainingSec = it.pace.durationMs / 1000f,
                        identifyElapsedMs = 0L,
                        lockedOption = null
                    )
                }
                startMemorizeCountdown()
            }
        }
    }

    fun updatePlayerName(value: String) {
        if (value.length <= 24) {
            _uiState.update {
                it.copy(
                    playerNameInput = value,
                    playerNameError = false
                )
            }
        }
    }

    fun revealResults() {
        val state = _uiState.value
        val cleanName = state.playerNameInput.trim()
        if (cleanName.isEmpty()) {
            _uiState.update { it.copy(playerNameError = true) }
            return
        }

        val report = buildReport(
            playerName = cleanName,
            mode = state.selectedMode,
            answers = recordedAnswers.toList(),
            totalRunTimeMs = state.totalRunTimeMs
        )

        _uiState.update {
            it.copy(
                screen = AppScreen.RESULTS,
                report = report,
                resultsFilter = ResultsFilter.ALL
            )
        }
    }

    fun setResultsFilter(filter: ResultsFilter) {
        _uiState.update { it.copy(resultsFilter = filter) }
    }

    fun requestExitDialog(show: Boolean) {
        _uiState.update { it.copy(showExitDialog = show) }
    }

    fun returnToWelcome() {
        cancelTimers()
        _uiState.update {
            it.copy(
                screen = AppScreen.WELCOME,
                showExitDialog = false,
                lockedOption = null,
                phase = QuestionPhase.MEMORIZE,
                playerNameError = false
            )
        }
    }

    private fun startMemorizeCountdown() {
        memorizeJob?.cancel()
        val durationMs = _uiState.value.pace.durationMs
        val startAt = System.currentTimeMillis()
        memorizeJob = viewModelScope.launch {
            while (true) {
                val elapsed = System.currentTimeMillis() - startAt
                val remaining = (durationMs - elapsed).coerceAtLeast(0L)
                val progress = remaining.toFloat() / durationMs.toFloat()
                _uiState.update {
                    it.copy(
                        memorizeProgress = progress,
                        memorizeRemainingSec = remaining / 1000f
                    )
                }
                if (remaining <= 0L) break
                delay(32L)
            }
            transitionToIdentify()
        }
    }

    private fun transitionToIdentify() {
        identifyStartedAtMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                phase = QuestionPhase.IDENTIFY,
                memorizeProgress = 0f,
                memorizeRemainingSec = 0f,
                identifyElapsedMs = 0L
            )
        }
        identifyTimerJob?.cancel()
        identifyTimerJob = viewModelScope.launch {
            while (true) {
                val elapsed = System.currentTimeMillis() - identifyStartedAtMs
                _uiState.update { it.copy(identifyElapsedMs = elapsed) }
                delay(100L)
            }
        }
    }

    private fun buildReport(
        playerName: String,
        mode: GameMode,
        answers: List<PlayerAnswer>,
        totalRunTimeMs: Long
    ): GameResultReport {
        val total = answers.size.coerceAtLeast(1)
        val correctCount = answers.count { it.isCorrect }
        val accuracyPercent = ((correctCount.toFloat() / total.toFloat()) * 100f).roundToInt()

        var bestStreak = 0
        var currentStreak = 0
        var xpEarned = 250 // completion bonus

        for (answer in answers) {
            if (answer.isCorrect) {
                currentStreak++
                if (currentStreak > bestStreak) bestStreak = currentStreak
                val lengthBonus = (answer.targetCode.length - 5).coerceAtLeast(1) * 15
                val speedBonus = ((6000L - answer.responseTimeMs).coerceAtLeast(0L) / 120L).toInt()
                xpEarned += 100 + lengthBonus + speedBonus
            } else {
                currentStreak = 0
            }
        }
        xpEarned += bestStreak * 40

        val avgMs = if (answers.isEmpty()) 0L else answers.map { it.responseTimeMs }.average().toLong()
        val lengthStats = (MIN_CODE_LENGTH..MAX_CODE_LENGTH).mapNotNull { len ->
            val subset = answers.filter { it.targetCode.length == len }
            if (subset.isEmpty()) null
            else LengthStat(
                length = len,
                correct = subset.count { it.isCorrect },
                total = subset.size
            )
        }

        return GameResultReport(
            playerName = playerName,
            mode = mode,
            totalQuestions = answers.size,
            correctCount = correctCount,
            accuracyPercent = accuracyPercent,
            xpEarned = xpEarned,
            bestStreak = bestStreak,
            averageResponseMs = avgMs,
            totalRunTimeMs = totalRunTimeMs,
            rank = RankTier.fromScore(correctCount),
            lengthStats = lengthStats,
            answers = answers
        )
    }

    private fun cancelTimers() {
        memorizeJob?.cancel()
        identifyTimerJob?.cancel()
        advanceJob?.cancel()
    }

    override fun onCleared() {
        cancelTimers()
        super.onCleared()
    }
}
