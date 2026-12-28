package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.FlashMathPhase
import com.example.game.FlashMathQuestion
import com.example.game.FlashOp
import com.example.game.GRID_SIZE
import com.example.game.GridQuestion
import com.example.game.MathSymbol
import com.example.game.MiniGameUiState
import com.example.game.OddOneOutQuestion
import com.example.game.ReverseDigitsQuestion
import com.example.game.SequenceQuestion
import com.example.game.SymbolMathQuestion
import com.example.game.VisualEquation
import com.example.ui.theme.BrainOnColors
import com.example.ui.theme.NunitoFontFamily

// =============================================================================
// GAME 3: Number Sequence (1-row x 10-cell table + memory mode at Level 2+)
// =============================================================================
@Composable
fun NumberSequenceBoard(
    question: SequenceQuestion,
    state: MiniGameUiState,
    accent: Color,
    accentContainer: Color,
    onHideNow: () -> Unit,
    onSelectOption: (Int) -> Unit
) {
    val colors = BrainOnColors
    val haptic = LocalHapticFeedback.current
    val answered = state.feedback != null
    val isMemorizing = question.memoryMode && !state.showSeqOptions && !answered

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (question.memoryMode) {
                Surface(
                    color = colors.cellBg,
                    shape = RoundedCornerShape(50),
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.5.dp, colors.controlBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(R.string.seq_memory_mode_tag),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textPrimary
                        )
                    }
                }
            }
            Text(
                text = stringResource(
                    when {
                        isMemorizing -> R.string.seq_prompt_memorize
                        state.isSeqHidden && !answered -> R.string.seq_prompt_hidden
                        else -> R.string.seq_prompt_visible
                    }
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
        }

        // Countdown bar for Memory Mode (8s on Level 2+)
        if (isMemorizing) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.phase_memorize),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Text(
                        text = String.format(java.util.Locale.US, "%.1fs", state.seqRemainingSec.coerceAtLeast(0f)),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = colors.textPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.badgeBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(state.seqCountdownProgress.coerceIn(0f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(accent)
                    )
                }
            }
        }

        // 1-Row x 10-Cell Sequence Table
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sequence_table"),
            shape = RoundedCornerShape(18.dp),
            color = colors.card,
            shadowElevation = 4.dp,
            border = BorderStroke(1.5.dp, colors.controlBorder)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 14.dp)
            ) {
                val fitsAllTen = maxWidth >= 310.dp
                val hasThreeDigits = question.firstNine.any { it >= 100 } || (answered && question.missingValue >= 100)
                val cellTextSize = when {
                    hasThreeDigits && fitsAllTen -> 10.sp
                    hasThreeDigits -> 12.sp
                    else -> 13.sp
                }

                val rowModifier = if (fitsAllTen) {
                    Modifier.fillMaxWidth()
                } else {
                    Modifier.horizontalScroll(rememberScrollState())
                }

                Row(
                    modifier = rowModifier,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (idx in 0 until 10) {
                        val isMissingSlot = idx == 9
                        val cellModifier = if (fitsAllTen) {
                            Modifier
                                .weight(1f)
                                .height(54.dp)
                        } else {
                            Modifier
                                .width(38.dp)
                                .height(54.dp)
                        }

                        val cellBg = when {
                            isMissingSlot && answered -> if (state.feedback?.isCorrect == true) colors.correctBg else colors.wrongBg
                            isMissingSlot -> colors.badgeBg
                            state.isSeqHidden && !answered -> colors.cellBg
                            else -> colors.cellBg
                        }
                        val cellBorder = when {
                            isMissingSlot && answered && state.feedback?.isCorrect == true -> colors.controlBorder
                            isMissingSlot -> colors.controlBorder
                            else -> colors.controlBorder
                        }
                        val displayText = when {
                            isMissingSlot && answered -> question.missingValue.toString()
                            isMissingSlot -> "?"
                            state.isSeqHidden && !answered -> "•"
                            else -> question.firstNine[idx].toString()
                        }
                        val textColor = when {
                            isMissingSlot && answered && state.feedback?.isCorrect == true -> colors.correct
                            isMissingSlot && answered -> colors.wrong
                            isMissingSlot -> colors.textPrimary
                            state.isSeqHidden && !answered -> colors.textPrimary
                            else -> colors.textPrimary
                        }

                        Surface(
                            modifier = cellModifier,
                            shape = RoundedCornerShape(8.dp),
                            color = cellBg,
                            shadowElevation = 2.dp,
                            border = BorderStroke(if (isMissingSlot) 2.dp else 1.5.dp, cellBorder)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = (idx + 1).toString(),
                                    fontFamily = NunitoFontFamily,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMissingSlot) colors.textPrimary else colors.textSecondary
                                )
                                Text(
                                    text = displayText,
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isMissingSlot && !answered) 16.sp else cellTextSize,
                                    color = textColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isMemorizing) {
            OutlinedButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onHideNow()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(4.dp, RoundedCornerShape(50), clip = false)
                    .testTag("seq_hide_now_button"),
                shape = RoundedCornerShape(50),
                border = BorderStroke(2.dp, colors.controlBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = colors.cellBg,
                    contentColor = colors.textPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.seq_hide_now),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        } else {
            FourOptionGrid(
                options = question.options.map { it to it.toString() },
                correctValue = question.missingValue,
                selectedValue = state.selectedIntAnswer,
                answered = answered,
                accent = accent,
                onSelect = { value ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSelectOption(value)
                }
            )
        }
    }
}

// =============================================================================
// GAME 4: Grid Recall (4x4 grid, 3s reveal, 3..8 highlighted cells)
// =============================================================================
@Composable
fun GridRecallBoard(
    question: GridQuestion,
    state: MiniGameUiState,
    accent: Color,
    accentContainer: Color,
    onToggleCell: (Int) -> Unit,
    onClearSelection: () -> Unit,
    onSubmit: () -> Unit
) {
    val colors = BrainOnColors
    val haptic = LocalHapticFeedback.current
    val answered = state.feedback != null

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(
                if (state.isGridRevealing) R.string.grid_prompt_memorize
                else R.string.grid_prompt_recall,
                question.targetCount
            ),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )

        if (state.isGridRevealing) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.phase_memorize),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Text(
                        text = String.format(java.util.Locale.US, "%.1fs", state.gridRemainingSec.coerceAtLeast(0f)),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = colors.textPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.badgeBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(state.gridRevealProgress.coerceIn(0f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(accent)
                    )
                }
            }
        } else {
            Surface(
                color = colors.cellBg,
                shape = RoundedCornerShape(50),
                shadowElevation = 2.dp,
                border = BorderStroke(1.5.dp, colors.controlBorder)
            ) {
                Text(
                    text = stringResource(
                        R.string.grid_selected_format,
                        state.selectedGridCells.size,
                        question.targetCount
                    ),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
        }

        // 4x4 Interactive Grid
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .testTag("grid_recall_board"),
            shape = RoundedCornerShape(18.dp),
            color = colors.card,
            shadowElevation = 4.dp,
            border = BorderStroke(1.5.dp, colors.controlBorder)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (row in 0 until GRID_SIZE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (col in 0 until GRID_SIZE) {
                            val index = row * GRID_SIZE + col
                            val isTarget = index in question.targetCells
                            val isSelected = index in state.selectedGridCells

                            val targetBg = when {
                                answered && isTarget && isSelected -> colors.correct
                                answered && isTarget && !isSelected -> colors.badgeBg
                                answered && !isTarget && isSelected -> colors.wrong
                                state.isGridRevealing && isTarget -> accent
                                !state.isGridRevealing && isSelected -> accent
                                else -> colors.cellBg
                            }
                            val targetBorder = colors.controlBorder

                            val bgColor by animateColorAsState(
                                targetValue = targetBg,
                                animationSpec = tween(180),
                                label = "grid_bg_$index"
                            )
                            val borderColor by animateColorAsState(
                                targetValue = targetBorder,
                                animationSpec = tween(180),
                                label = "grid_border_$index"
                            )
                            val scale by animateFloatAsState(
                                targetValue = if ((state.isGridRevealing && isTarget) || isSelected) 0.96f else 1f,
                                animationSpec = spring(dampingRatio = 0.7f),
                                label = "grid_scale_$index"
                            )

                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleCell(index)
                                },
                                enabled = !state.isGridRevealing && !answered,
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                shadowElevation = 3.dp,
                                border = BorderStroke(
                                    width = if (isSelected || (state.isGridRevealing && isTarget) || (answered && isTarget)) 2.dp else 1.5.dp,
                                    color = borderColor
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                    .testTag("grid_cell_$index")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when {
                                        answered && isTarget && isSelected -> Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = stringResource(R.string.grid_legend_hit),
                                            tint = colors.onAccent,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        answered && !isTarget && isSelected -> Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.grid_legend_wrong),
                                            tint = colors.onAccent,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        answered && isTarget && !isSelected -> Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .background(accent, CircleShape)
                                        )
                                        !state.isGridRevealing && !answered && isSelected -> Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .background(colors.onAccent, CircleShape)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (answered) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GridLegendDot(color = colors.correct, label = stringResource(R.string.grid_legend_hit))
                GridLegendDot(color = accent, label = stringResource(R.string.grid_legend_missed))
                GridLegendDot(color = colors.wrong, label = stringResource(R.string.grid_legend_wrong))
            }
        } else if (!state.isGridRevealing) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClearSelection()
                    },
                    enabled = state.selectedGridCells.isNotEmpty(),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .shadow(4.dp, RoundedCornerShape(50), clip = false)
                        .testTag("grid_clear_button"),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(2.dp, colors.controlBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.cellBg,
                        contentColor = colors.textPrimary,
                        disabledContainerColor = colors.cellBg,
                        disabledContentColor = colors.textPrimary.copy(alpha = 0.6f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.grid_clear))
                }
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSubmit()
                    },
                    enabled = state.selectedGridCells.size == question.targetCount,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(54.dp)
                        .testTag("grid_submit_button"),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(2.dp, colors.controlBorder),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 5.dp,
                        pressedElevation = 2.dp,
                        disabledElevation = 2.dp
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = colors.onAccent,
                        disabledContainerColor = colors.cellBg,
                        disabledContentColor = colors.textPrimary.copy(alpha = 0.6f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.grid_check_answer),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun GridLegendDot(color: Color, label: String) {
    val colors = BrainOnColors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )
    }
}

// =============================================================================
// GAME 5: Reverse Digits (1s per digit flash + custom numeric keypad)
// =============================================================================
@Composable
fun ReverseDigitsBoard(
    question: ReverseDigitsQuestion,
    state: MiniGameUiState,
    accent: Color,
    accentContainer: Color,
    onDigitPress: (Int) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit
) {
    val colors = BrainOnColors
    val haptic = LocalHapticFeedback.current
    val answered = state.feedback != null

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        if (state.isReverseShowing) {
            Text(
                text = stringResource(R.string.reverse_prompt_watch),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )

            // Progress dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                question.digits.indices.forEach { idx ->
                    val isCurrent = idx == state.activeDigitIndex
                    val isPast = idx < state.activeDigitIndex
                    Box(
                        modifier = Modifier
                            .size(width = if (isCurrent) 24.dp else 10.dp, height = 10.dp)
                            .background(
                                color = when {
                                    isCurrent -> accent
                                    isPast -> accent.copy(alpha = 0.45f)
                                    else -> colors.cardBorder
                                },
                                shape = CircleShape
                            )
                    )
                }
            }

            // Giant Flashing Digit Card
            Surface(
                modifier = Modifier
                    .size(184.dp)
                    .testTag("reverse_digit_display"),
                shape = RoundedCornerShape(18.dp),
                color = colors.cellBg,
                shadowElevation = 4.dp,
                border = BorderStroke(2.dp, colors.controlBorder)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.background(colors.cellBg)
                ) {
                    val activeDigit = question.digits.getOrNull(state.activeDigitIndex)
                    AnimatedContent(
                        targetState = if (state.activeDigitVisible && activeDigit != null) {
                            "${state.activeDigitIndex}_$activeDigit"
                        } else {
                            ""
                        },
                        transitionSpec = {
                            (fadeIn(tween(140)) + scaleIn(initialScale = 0.7f, animationSpec = spring(dampingRatio = 0.65f))) togetherWith
                                (fadeOut(tween(110)) + scaleOut(targetScale = 1.15f))
                        },
                        label = "flash_digit"
                    ) { token ->
                        if (token.isNotEmpty()) {
                            Text(
                                text = token.substringAfter("_"),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 84.sp,
                                color = accent
                            )
                        } else {
                            Box(modifier = Modifier.size(14.dp).background(colors.cardBorder, CircleShape))
                        }
                    }
                }
            }

            if (state.activeDigitIndex >= 0) {
                Text(
                    text = stringResource(
                        R.string.reverse_digit_index_format,
                        state.activeDigitIndex + 1,
                        question.digits.size
                    ),
                    fontFamily = NunitoFontFamily,
                    fontSize = 14.sp,
                    color = colors.textSecondary
                )
            }
        } else {
            Text(
                text = stringResource(R.string.reverse_prompt_input, question.digits.size),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )

            // Typed Digit Slots
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                question.digits.indices.forEach { idx ->
                    val typedChar = state.reverseInput.getOrNull(idx)
                    val expectedChar = question.expectedReverse[idx]
                    val slotBg = when {
                        answered && typedChar == expectedChar -> colors.correctBg
                        answered && typedChar != expectedChar -> colors.wrongBg
                        typedChar != null -> colors.badgeBg
                        else -> colors.cellBg
                    }
                    val slotBorder = colors.controlBorder
                    Surface(
                        modifier = Modifier.size(width = 50.dp, height = 62.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = slotBg,
                        shadowElevation = 2.dp,
                        border = BorderStroke(2.dp, slotBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = typedChar?.toString() ?: if (answered) expectedChar.toString() else "–",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = when {
                                    answered && typedChar == expectedChar -> colors.correct
                                    answered -> colors.wrong
                                    else -> colors.textPrimary
                                }
                            )
                        }
                    }
                }
            }

            if (!answered) {
                NumericKeypad(
                    accent = accent,
                    onDigitPress = { d ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDigitPress(d)
                    },
                    onClear = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClear()
                    },
                    onBackspace = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBackspace()
                    }
                )

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSubmit()
                    },
                    enabled = state.reverseInput.length == question.digits.size,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("reverse_submit_button"),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(2.dp, colors.controlBorder),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 5.dp,
                        pressedElevation = 2.dp,
                        disabledElevation = 2.dp
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = colors.onAccent,
                        disabledContainerColor = colors.cellBg,
                        disabledContentColor = colors.textPrimary.copy(alpha = 0.6f)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.reverse_submit),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun NumericKeypad(
    accent: Color,
    onDigitPress: (Int) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit
) {
    val colors = BrainOnColors
    val rows = listOf(
        listOf(1, 2, 3),
        listOf(4, 5, 6),
        listOf(7, 8, 9)
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 320.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { digit ->
                    KeypadButton(
                        label = digit.toString(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("keypad_digit_$digit"),
                        onClick = { onDigitPress(digit) }
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onClear,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("keypad_clear"),
                shape = RoundedCornerShape(14.dp),
                color = colors.card,
                shadowElevation = 3.dp,
                border = BorderStroke(1.5.dp, colors.controlBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.grid_clear),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                }
            }
            KeypadButton(
                label = "0",
                modifier = Modifier
                    .weight(1f)
                    .testTag("keypad_digit_0"),
                onClick = { onDigitPress(0) }
            )
            Surface(
                onClick = onBackspace,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("keypad_backspace"),
                shape = RoundedCornerShape(14.dp),
                color = colors.card,
                shadowElevation = 3.dp,
                border = BorderStroke(1.5.dp, colors.controlBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = stringResource(R.string.cd_backspace),
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = BrainOnColors
    Surface(
        onClick = onClick,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(14.dp),
        color = colors.cellBg,
        shadowElevation = 3.dp,
        border = BorderStroke(1.5.dp, colors.controlBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = colors.textPrimary
            )
        }
    }
}

// =============================================================================
// GAME 6: Odd One Out (5 numbers, strictly 1 defensible outlier)
// =============================================================================
@Composable
fun OddOneOutBoard(
    question: OddOneOutQuestion,
    state: MiniGameUiState,
    accent: Color,
    onSelectNumber: (Int) -> Unit
) {
    val colors = BrainOnColors
    val haptic = LocalHapticFeedback.current
    val answered = state.feedback != null

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.odd_prompt),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.odd_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OddNumberCard(
                    value = question.numbers[0],
                    isOdd = question.numbers[0] == question.oddValue,
                    isSelected = state.selectedIntAnswer == question.numbers[0],
                    answered = answered,
                    accent = accent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("odd_option_0"),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSelectNumber(question.numbers[0])
                    }
                )
                OddNumberCard(
                    value = question.numbers[1],
                    isOdd = question.numbers[1] == question.oddValue,
                    isSelected = state.selectedIntAnswer == question.numbers[1],
                    answered = answered,
                    accent = accent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("odd_option_1"),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSelectNumber(question.numbers[1])
                    }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OddNumberCard(
                    value = question.numbers[2],
                    isOdd = question.numbers[2] == question.oddValue,
                    isSelected = state.selectedIntAnswer == question.numbers[2],
                    answered = answered,
                    accent = accent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("odd_option_2"),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSelectNumber(question.numbers[2])
                    }
                )
                OddNumberCard(
                    value = question.numbers[3],
                    isOdd = question.numbers[3] == question.oddValue,
                    isSelected = state.selectedIntAnswer == question.numbers[3],
                    answered = answered,
                    accent = accent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("odd_option_3"),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSelectNumber(question.numbers[3])
                    }
                )
            }
            OddNumberCard(
                value = question.numbers[4],
                isOdd = question.numbers[4] == question.oddValue,
                isSelected = state.selectedIntAnswer == question.numbers[4],
                answered = answered,
                accent = accent,
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .testTag("odd_option_4"),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSelectNumber(question.numbers[4])
                }
            )
        }
    }
}

@Composable
private fun OddNumberCard(
    value: Int,
    isOdd: Boolean,
    isSelected: Boolean,
    answered: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = BrainOnColors
    val bgColor by animateColorAsState(
        targetValue = when {
            answered && isOdd -> colors.correctBg
            answered && isSelected && !isOdd -> colors.wrongBg
            answered -> colors.cellBg.copy(alpha = 0.72f)
            else -> colors.cellBg
        },
        animationSpec = tween(200),
        label = "odd_bg_$value"
    )
    val borderColor by animateColorAsState(
        targetValue = colors.controlBorder,
        animationSpec = tween(200),
        label = "odd_border_$value"
    )

    Surface(
        onClick = onClick,
        enabled = !answered,
        modifier = modifier.height(74.dp),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        shadowElevation = if (answered && !(isOdd || isSelected)) 2.dp else 4.dp,
        border = BorderStroke(if (answered && (isOdd || isSelected)) 2.dp else 1.5.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = value.toString(),
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = when {
                    answered && isOdd -> colors.correct
                    answered && isSelected && !isOdd -> colors.wrong
                    else -> colors.textPrimary
                }
            )
            if (answered && isOdd) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = stringResource(R.string.cd_correct_answer),
                    tint = colors.correct,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(18.dp)
                )
            } else if (answered && isSelected && !isOdd) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_missed_answer),
                    tint = colors.wrong,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(18.dp)
                )
            } else if (!answered) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                        .size(width = 20.dp, height = 3.dp)
                        .background(accent.copy(alpha = 0.25f), RoundedCornerShape(50))
                )
            }
        }
    }
}

// =============================================================================
// GAME 7: Symbol Math (2 or 3 equations, whole numbers only)
// =============================================================================
@Composable
fun SymbolMathBoard(
    question: SymbolMathQuestion,
    state: MiniGameUiState,
    accent: Color,
    onSelectOption: (Int) -> Unit
) {
    val colors = BrainOnColors
    val haptic = LocalHapticFeedback.current
    val answered = state.feedback != null

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = stringResource(R.string.symbol_prompt_format, question.targetSymbol.glyph),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )

        // Equation Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("symbol_equations_card"),
            shape = RoundedCornerShape(18.dp),
            color = colors.card,
            shadowElevation = 4.dp,
            border = BorderStroke(1.5.dp, colors.controlBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                question.equations.forEach { eq ->
                    EquationRow(equation = eq)
                }

                // Target prompt bar
                Surface(
                    color = colors.cellBg,
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.5.dp, colors.controlBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = question.targetSymbol.glyph,
                            fontSize = 26.sp,
                            color = symbolColor(question.targetSymbol),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "=",
                            fontFamily = NunitoFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textSecondary
                        )
                        Text(
                            text = if (answered) question.answerValue.toString() else "?",
                            fontFamily = NunitoFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (answered) colors.correct else accent
                        )
                    }
                }
            }
        }

        FourOptionGrid(
            options = question.options.map { it to it.toString() },
            correctValue = question.answerValue,
            selectedValue = state.selectedIntAnswer,
            answered = answered,
            accent = accent,
            onSelect = { value ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onSelectOption(value)
            }
        )
    }
}

@Composable
private fun EquationRow(equation: VisualEquation) {
    val colors = BrainOnColors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.cellBg,
        shadowElevation = 2.dp,
        border = BorderStroke(1.5.dp, colors.controlBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
        equation.leftSymbols.forEachIndexed { idx, term ->
            if (idx > 0) {
                Text(
                    text = term.sign,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
            }
            Text(
                text = term.symbol.glyph,
                fontSize = 26.sp,
                color = symbolColor(term.symbol),
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = "=",
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Text(
            text = equation.result.toString(),
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = colors.textPrimary
        )
        }
    }
}

@Composable
private fun symbolColor(symbol: MathSymbol): Color {
    val colors = BrainOnColors
    return when (symbol) {
        MathSymbol.CIRCLE -> colors.accent
        MathSymbol.TRIANGLE -> colors.correct
        MathSymbol.SQUARE -> colors.textSecondary
    }
}

// =============================================================================
// GAME 8: Flash Math (Operation Intro -> Centered Number Flash -> 10s Answer)
// =============================================================================
@Composable
fun FlashMathBoard(
    question: FlashMathQuestion,
    state: MiniGameUiState,
    accent: Color,
    accentContainer: Color,
    onSelectOption: (Int) -> Unit
) {
    val colors = BrainOnColors
    val haptic = LocalHapticFeedback.current
    val answered = state.feedback != null
    val op = question.operation

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Persistent Operation Badge Pill during Flash & Answer
        Surface(
            color = colors.cellBg,
            shape = RoundedCornerShape(50),
            shadowElevation = 2.dp,
            border = BorderStroke(1.5.dp, colors.controlBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = op.symbol,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = accent
                )
                Text(
                    text = stringResource(op.titleRes).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textPrimary
                )
            }
        }

        when {
            !answered && state.flashPhase == FlashMathPhase.OP_INTRO -> {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flash_op_intro_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.cellBg,
                    shadowElevation = 4.dp,
                    border = BorderStroke(2.dp, colors.controlBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 38.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.flash_get_ready),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(82.dp)
                                .background(accentContainer, CircleShape)
                        ) {
                            Text(
                                text = op.symbol,
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (op == FlashOp.POWER) 32.sp else 44.sp,
                                color = accent
                            )
                        }
                        Text(
                            text = stringResource(op.titleRes),
                            style = MaterialTheme.typography.displayMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = stringResource(op.hintRes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            !answered && state.flashPhase == FlashMathPhase.FLASHING -> {
                // Progress dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    question.numbers.indices.forEach { idx ->
                        val isCurrent = idx == state.flashNumberIndex
                        val isPast = idx < state.flashNumberIndex
                        Box(
                            modifier = Modifier
                                .size(width = if (isCurrent) 24.dp else 10.dp, height = 10.dp)
                                .background(
                                    color = when {
                                        isCurrent -> accent
                                        isPast -> accent.copy(alpha = 0.45f)
                                        else -> colors.cardBorder
                                    },
                                    shape = CircleShape
                                )
                        )
                    }
                }

                // Giant Centered Number Display
                Surface(
                    modifier = Modifier
                        .size(204.dp)
                        .testTag("flash_number_display"),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.cellBg,
                    shadowElevation = 4.dp,
                    border = BorderStroke(2.dp, colors.controlBorder)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.background(colors.cellBg)
                    ) {
                        val currentNum = question.numbers.getOrNull(state.flashNumberIndex)
                        AnimatedContent(
                            targetState = if (state.flashNumberVisible && currentNum != null) {
                                "${state.flashNumberIndex}_$currentNum"
                            } else {
                                ""
                            },
                            transitionSpec = {
                                (fadeIn(tween(120)) + scaleIn(initialScale = 0.72f, animationSpec = spring(dampingRatio = 0.68f))) togetherWith
                                    (fadeOut(tween(90)) + scaleOut(targetScale = 1.14f))
                            },
                            label = "flash_math_num"
                        ) { token ->
                            if (token.isNotEmpty()) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (op == FlashOp.POWER) {
                                        Text(
                                            text = stringResource(
                                                if (state.flashNumberIndex == 0) R.string.flash_label_base
                                                else R.string.flash_label_exponent
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                    val numText = token.substringAfter("_")
                                    Text(
                                        text = numText,
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (numText.length >= 3) 62.sp else 80.sp,
                                        color = accent
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .background(colors.cardBorder, CircleShape)
                                )
                            }
                        }
                    }
                }

                if (state.flashNumberIndex >= 0) {
                    Text(
                        text = stringResource(
                            R.string.flash_number_step_format,
                            state.flashNumberIndex + 1,
                            question.numbers.size
                        ),
                        fontFamily = NunitoFontFamily,
                        fontSize = 14.sp,
                        color = colors.textSecondary
                    )
                }
            }

            else -> {
                Text(
                    text = stringResource(R.string.flash_answer_prompt),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                // 10-Second Countdown Bar
                if (!answered) {
                    val urgent = state.flashAnswerRemainingSec <= 3.0f
                    val barColor = if (urgent) colors.wrong else accent
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(op.hintRes),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                            Text(
                                text = String.format(
                                    java.util.Locale.US,
                                    "%.1fs",
                                    state.flashAnswerRemainingSec.coerceAtLeast(0f)
                                ),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = barColor
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.badgeBg)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(state.flashAnswerProgress.coerceIn(0f, 1f))
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(barColor)
                            )
                        }
                    }
                }

                FourOptionGrid(
                    options = question.options.map { it to it.toString() },
                    correctValue = question.answerValue,
                    selectedValue = state.selectedIntAnswer,
                    answered = answered,
                    accent = accent,
                    onSelect = { value ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSelectOption(value)
                    }
                )
            }
        }
    }
}

// =============================================================================
// Shared 2x2 Option Grid (used by Number Sequence, Symbol Math & Flash Math)
// =============================================================================
@Composable
private fun FourOptionGrid(
    options: List<Pair<Int, String>>,
    correctValue: Int,
    selectedValue: Int?,
    answered: Boolean,
    accent: Color,
    onSelect: (Int) -> Unit
) {
    val colors = BrainOnColors
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        options.chunked(2).forEachIndexed { rowIdx, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEachIndexed { colIdx, (value, label) ->
                    val optionIdx = rowIdx * 2 + colIdx
                    val isCorrect = value == correctValue
                    val isSelected = value == selectedValue
                    val bg by animateColorAsState(
                        targetValue = when {
                            answered && isCorrect -> colors.correctBg
                            answered && isSelected && !isCorrect -> colors.wrongBg
                            answered -> colors.cellBg.copy(alpha = 0.72f)
                            else -> colors.cellBg
                        },
                        animationSpec = tween(180),
                        label = "four_bg_$optionIdx"
                    )
                    val border by animateColorAsState(
                        targetValue = colors.controlBorder,
                        animationSpec = tween(180),
                        label = "four_border_$optionIdx"
                    )

                    Surface(
                        onClick = { onSelect(value) },
                        enabled = !answered,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 62.dp)
                            .testTag("choice_option_$optionIdx"),
                        shape = RoundedCornerShape(18.dp),
                        color = bg,
                        shadowElevation = if (answered && !(isCorrect || isSelected)) 2.dp else 4.dp,
                        border = BorderStroke(
                            if (answered && (isCorrect || isSelected)) 2.dp else 1.5.dp,
                            border
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = when {
                                    answered && isCorrect -> colors.correct
                                    answered && isSelected && !isCorrect -> colors.wrong
                                    else -> colors.textPrimary
                                }
                            )
                            if (answered && isCorrect) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = stringResource(R.string.cd_correct_answer),
                                    tint = colors.correct,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(18.dp)
                                )
                            } else if (answered && isSelected && !isCorrect) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_missed_answer),
                                    tint = colors.wrong,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(18.dp)
                                )
                            } else if (!answered) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 7.dp)
                                        .size(width = 18.dp, height = 3.dp)
                                        .background(accent.copy(alpha = 0.25f), RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
