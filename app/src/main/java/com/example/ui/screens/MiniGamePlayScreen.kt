package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.FlashMathQuestion
import com.example.game.GridQuestion
import com.example.game.MINI_MAX_LEVEL
import com.example.game.MINI_STREAK_TO_LEVEL_UP
import com.example.game.MINI_TOTAL_ROUNDS
import com.example.game.MiniGameUiState
import com.example.game.OddOneOutQuestion
import com.example.game.ReverseDigitsQuestion
import com.example.game.RoundFeedback
import com.example.game.SequenceQuestion
import com.example.game.SymbolMathQuestion
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.accentColor
import com.example.ui.components.accentContainerColor
import com.example.ui.components.verticalScrollbar
import com.example.ui.theme.BrainOnColors
import com.example.ui.theme.NunitoFontFamily

@Composable
fun MiniGamePlayScreen(
    state: MiniGameUiState,
    onHideSequenceNow: () -> Unit,
    onSelectSequenceOption: (Int) -> Unit,
    onToggleGridCell: (Int) -> Unit,
    onClearGridSelection: () -> Unit,
    onSubmitGridAnswer: () -> Unit,
    onReverseDigitPress: (Int) -> Unit,
    onReverseBackspace: () -> Unit,
    onReverseClear: () -> Unit,
    onSubmitReverseAnswer: () -> Unit,
    onSelectOddOneOut: (Int) -> Unit,
    onSelectSymbolMath: (Int) -> Unit,
    onSelectFlashMath: (Int) -> Unit,
    onNextRound: () -> Unit,
    onRequestExit: (Boolean) -> Unit,
    onConfirmExit: () -> Unit
) {
    val colors = BrainOnColors
    val haptic = LocalHapticFeedback.current
    val accent = state.mode.accentColor()
    val accentContainer = state.mode.accentContainerColor()
    val scrollState = rememberScrollState()

    BackHandler { onRequestExit(true) }

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp)
            ) {
                // Top HUD Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = { onRequestExit(true) },
                        shape = CircleShape,
                        color = colors.card,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.5.dp, colors.controlBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("mini_quit_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close),
                                tint = colors.textPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Surface(
                        color = colors.card,
                        shape = RoundedCornerShape(50),
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.5.dp, colors.controlBorder)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.round_counter_format,
                                state.roundNumber,
                                MINI_TOTAL_ROUNDS
                            ),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }

                    Surface(
                        color = colors.cellBg,
                        shape = RoundedCornerShape(50),
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.5.dp, colors.controlBorder)
                    ) {
                        Text(
                            text = stringResource(R.string.score_pts_format, state.score),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Progress bar across 10 rounds
                val progressFraction by animateFloatAsState(
                    targetValue = state.roundNumber.toFloat() / MINI_TOTAL_ROUNDS.toFloat(),
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
                    label = "mini_round_progress"
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accentContainer)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction.coerceIn(0.08f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(accent)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Level + 3-in-a-row streak pips row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(state.mode.titleRes),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary
                        )
                        Surface(
                            color = colors.cellBg,
                            shape = RoundedCornerShape(8.dp),
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.5.dp, colors.controlBorder)
                        ) {
                            Text(
                                text = stringResource(R.string.level_badge_format, state.level),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (state.level >= MINI_MAX_LEVEL) {
                            Text(
                                text = stringResource(R.string.max_level_label),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = accent
                            )
                        } else {
                            repeat(MINI_STREAK_TO_LEVEL_UP) { idx ->
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .background(
                                            color = if (idx < state.levelStreak) colors.correct else colors.cardBorder,
                                            shape = CircleShape
                                        )
                                )
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = stringResource(R.string.streak_to_level_format, state.levelStreak),
                                fontFamily = NunitoFontFamily,
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Scrollable Game Stage + Feedback Rule Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScrollbar(state = scrollState, thumbColor = accent)
                        .verticalScroll(scrollState)
                        .padding(end = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val question = state.question
                    if (question != null) {
                        AnimatedContent(
                            targetState = question.roundNumber,
                            transitionSpec = {
                                (fadeIn(tween(260)) + slideInHorizontally { it / 4 }) togetherWith
                                    (fadeOut(tween(180)) + slideOutHorizontally { -it / 4 })
                            },
                            label = "mini_question_stage"
                        ) { _ ->
                            when (question) {
                                is SequenceQuestion -> NumberSequenceBoard(
                                    question = question,
                                    state = state,
                                    accent = accent,
                                    accentContainer = accentContainer,
                                    onHideNow = onHideSequenceNow,
                                    onSelectOption = onSelectSequenceOption
                                )

                                is GridQuestion -> GridRecallBoard(
                                    question = question,
                                    state = state,
                                    accent = accent,
                                    accentContainer = accentContainer,
                                    onToggleCell = onToggleGridCell,
                                    onClearSelection = onClearGridSelection,
                                    onSubmit = onSubmitGridAnswer
                                )

                                is ReverseDigitsQuestion -> ReverseDigitsBoard(
                                    question = question,
                                    state = state,
                                    accent = accent,
                                    accentContainer = accentContainer,
                                    onDigitPress = onReverseDigitPress,
                                    onBackspace = onReverseBackspace,
                                    onClear = onReverseClear,
                                    onSubmit = onSubmitReverseAnswer
                                )

                                is OddOneOutQuestion -> OddOneOutBoard(
                                    question = question,
                                    state = state,
                                    accent = accent,
                                    onSelectNumber = onSelectOddOneOut
                                )

                                is SymbolMathQuestion -> SymbolMathBoard(
                                    question = question,
                                    state = state,
                                    accent = accent,
                                    onSelectOption = onSelectSymbolMath
                                )

                                is FlashMathQuestion -> FlashMathBoard(
                                    question = question,
                                    state = state,
                                    accent = accent,
                                    accentContainer = accentContainer,
                                    onSelectOption = onSelectFlashMath
                                )
                            }
                        }
                    }

                    // Immediate Feedback & Rule Explanation Card
                    AnimatedVisibility(
                        visible = state.feedback != null,
                        enter = fadeIn(tween(240)) + slideInVertically { it / 3 }
                    ) {
                        val fb = state.feedback
                        if (fb != null) {
                            FeedbackRuleCard(
                                feedback = fb,
                                isFinalRound = state.roundNumber >= MINI_TOTAL_ROUNDS,
                                onNextClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onNextRound()
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    if (state.showExitDialog) {
        AlertDialog(
            onDismissRequest = { onRequestExit(false) },
            containerColor = colors.card,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = stringResource(R.string.exit_dialog_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.mini_exit_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmExit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.wrong,
                        contentColor = colors.onAccent
                    ),
                    border = BorderStroke(1.5.dp, colors.controlBorder),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 1.dp),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(stringResource(R.string.exit_confirm))
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { onRequestExit(false) },
                    modifier = Modifier.shadow(2.dp, RoundedCornerShape(50), clip = false),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, colors.controlBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.cellBg,
                        contentColor = colors.textPrimary
                    )
                ) {
                    Text(
                        text = stringResource(R.string.exit_cancel),
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
            }
        )
    }
}

@Composable
private fun FeedbackRuleCard(
    feedback: RoundFeedback,
    isFinalRound: Boolean,
    onNextClick: () -> Unit
) {
    val colors = BrainOnColors
    val statusColor = if (feedback.isCorrect) colors.correct else colors.wrong
    val statusBg = if (feedback.isCorrect) colors.correctBg else colors.wrongBg

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("feedback_rule_card"),
        shape = RoundedCornerShape(18.dp),
        color = statusBg,
        shadowElevation = 4.dp,
        border = BorderStroke(2.dp, colors.controlBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (feedback.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(24.dp)
                    )
                    val titleText = when {
                        feedback.isCorrect && feedback.speedBonus > 0 -> stringResource(
                            R.string.flash_bonus_feedback_format,
                            feedback.pointsAwarded,
                            feedback.speedBonus
                        )
                        feedback.isCorrect -> stringResource(R.string.feedback_correct_title)
                        feedback.timedOut -> stringResource(R.string.flash_timeout_title)
                        else -> stringResource(R.string.feedback_wrong_title)
                    }
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = statusColor
                    )
                }

                if (feedback.leveledUpTo != null) {
                    Surface(
                        color = colors.cellBg,
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.5.dp, colors.controlBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.feedback_level_up_format, feedback.leveledUpTo),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.badgeText
                            )
                        }
                    }
                }
            }

            Text(
                text = feedback.ruleExplanation,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onNextClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("next_round_button"),
                shape = RoundedCornerShape(50),
                border = BorderStroke(2.dp, colors.controlBorder),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 2.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = statusColor,
                    contentColor = colors.onAccent
                )
            ) {
                Text(
                    text = stringResource(if (isFinalRound) R.string.view_summary else R.string.next_round),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
