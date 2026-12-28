package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.AppScreen
import com.example.game.GameMode
import com.example.game.GameViewModel
import com.example.game.MiniGameViewModel
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.MiniGamePlayScreen
import com.example.ui.screens.MiniGameSummaryScreen
import com.example.ui.screens.NameGateScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SelectedGame
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.CipherRecallTheme

private enum class RootDestination {
    WELCOME,
    CLASSIC_GAME,
    CLASSIC_NAME_GATE,
    CLASSIC_RESULTS,
    MINI_GAME,
    MINI_SUMMARY
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val classicViewModel: GameViewModel = viewModel()
            val classicState by classicViewModel.uiState.collectAsStateWithLifecycle()
            CipherRecallTheme(appTheme = classicState.appTheme) {
                BrainOnApp(classicViewModel = classicViewModel)
            }
        }
    }
}

@Composable
fun BrainOnApp(
    classicViewModel: GameViewModel = viewModel(),
    miniViewModel: MiniGameViewModel = viewModel()
) {
    val classicState by classicViewModel.uiState.collectAsStateWithLifecycle()
    val miniState by miniViewModel.uiState.collectAsStateWithLifecycle()

    var selectedGame by remember { mutableStateOf<SelectedGame>(SelectedGame.Classic(GameMode.NUMBERS)) }
    var activeFlowIsMini by remember { mutableStateOf(false) }

    val destination = when {
        activeFlowIsMini && miniState.summary != null -> RootDestination.MINI_SUMMARY
        activeFlowIsMini -> RootDestination.MINI_GAME
        classicState.screen == AppScreen.GAME -> RootDestination.CLASSIC_GAME
        classicState.screen == AppScreen.NAME_GATE -> RootDestination.CLASSIC_NAME_GATE
        classicState.screen == AppScreen.RESULTS -> RootDestination.CLASSIC_RESULTS
        else -> RootDestination.WELCOME
    }

    AnimatedContent(
        targetState = destination,
        transitionSpec = {
            (fadeIn(tween(300)) + scaleIn(initialScale = 0.97f)) togetherWith fadeOut(tween(200))
        },
        label = "app_screen_transition"
    ) { screen ->
        when (screen) {
            RootDestination.WELCOME -> {
                WelcomeScreen(
                    selectedGame = selectedGame,
                    selectedPace = classicState.pace,
                    selectedTheme = classicState.appTheme,
                    onSelectTheme = classicViewModel::selectTheme,
                    onSelectGame = { choice ->
                        selectedGame = choice
                        if (choice is SelectedGame.Classic) {
                            classicViewModel.selectMode(choice.mode)
                        }
                    },
                    onSelectPace = classicViewModel::selectPace,
                    onStartGame = {
                        when (val choice = selectedGame) {
                            is SelectedGame.Classic -> {
                                activeFlowIsMini = false
                                classicViewModel.startGame(choice.mode)
                            }
                            is SelectedGame.Mini -> {
                                activeFlowIsMini = true
                                miniViewModel.startSession(choice.mode)
                            }
                        }
                    }
                )
            }

            RootDestination.CLASSIC_GAME -> {
                GamePlayScreen(
                    state = classicState,
                    onSkipMemorize = classicViewModel::skipMemorizeEarly,
                    onSelectOption = classicViewModel::selectOption,
                    onRequestExit = classicViewModel::requestExitDialog,
                    onConfirmExit = {
                        activeFlowIsMini = false
                        classicViewModel.returnToWelcome()
                    }
                )
            }

            RootDestination.CLASSIC_NAME_GATE -> {
                NameGateScreen(
                    mode = classicState.selectedMode,
                    totalRunTimeMs = classicState.totalRunTimeMs,
                    nameInput = classicState.playerNameInput,
                    showNameError = classicState.playerNameError,
                    showExitDialog = classicState.showExitDialog,
                    onNameChange = classicViewModel::updatePlayerName,
                    onRevealClick = classicViewModel::revealResults,
                    onRequestExit = classicViewModel::requestExitDialog,
                    onConfirmExit = {
                        activeFlowIsMini = false
                        classicViewModel.returnToWelcome()
                    }
                )
            }

            RootDestination.CLASSIC_RESULTS -> {
                val report = classicState.report
                if (report != null) {
                    ResultsScreen(
                        report = report,
                        filter = classicState.resultsFilter,
                        onFilterChange = classicViewModel::setResultsFilter,
                        onPlayAgain = {
                            activeFlowIsMini = false
                            classicViewModel.startGame(report.mode)
                        },
                        onSwitchGame = {
                            activeFlowIsMini = false
                            classicViewModel.returnToWelcome()
                        }
                    )
                }
            }

            RootDestination.MINI_GAME -> {
                MiniGamePlayScreen(
                    state = miniState,
                    onHideSequenceNow = miniViewModel::hideSequenceNow,
                    onSelectSequenceOption = miniViewModel::submitSequenceAnswer,
                    onToggleGridCell = miniViewModel::toggleGridCell,
                    onClearGridSelection = miniViewModel::clearGridSelection,
                    onSubmitGridAnswer = miniViewModel::submitGridAnswer,
                    onReverseDigitPress = miniViewModel::appendReverseDigit,
                    onReverseBackspace = miniViewModel::backspaceReverseDigit,
                    onReverseClear = miniViewModel::clearReverseInput,
                    onSubmitReverseAnswer = miniViewModel::submitReverseAnswer,
                    onSelectOddOneOut = miniViewModel::submitOddOneOut,
                    onSelectSymbolMath = miniViewModel::submitSymbolMath,
                    onSelectFlashMath = miniViewModel::submitFlashMath,
                    onNextRound = miniViewModel::nextRoundOrFinish,
                    onRequestExit = miniViewModel::requestExitDialog,
                    onConfirmExit = {
                        miniViewModel.resetTimers()
                        activeFlowIsMini = false
                        classicViewModel.returnToWelcome()
                    }
                )
            }

            RootDestination.MINI_SUMMARY -> {
                val summary = miniState.summary
                if (summary != null) {
                    MiniGameSummaryScreen(
                        summary = summary,
                        onPlayAgain = {
                            miniViewModel.startSession(summary.mode)
                        },
                        onSwitchGame = {
                            miniViewModel.resetTimers()
                            activeFlowIsMini = false
                            classicViewModel.returnToWelcome()
                        }
                    )
                }
            }
        }
    }
}
