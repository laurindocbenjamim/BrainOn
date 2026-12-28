package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.game.GameMode
import com.example.game.GameUiState
import com.example.game.MemoryQuestion
import com.example.game.QuestionPhase
import com.example.game.TOTAL_QUESTIONS
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.formatSecondsShort
import com.example.ui.components.verticalScrollbar
import com.example.ui.theme.BrainOnColors
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.delay

@Composable
fun GamePlayScreen(
    state: GameUiState,
    onSkipMemorize: () -> Unit,
    onSelectOption: (String) -> Unit,
    onRequestExit: (Boolean) -> Unit,
    onConfirmExit: () -> Unit
) {
    val colors = BrainOnColors
    val haptic = LocalHapticFeedback.current
    val question = state.currentQuestion

    BackHandler {
        onRequestExit(true)
    }

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = { onRequestExit(true) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quit_game_button"),
                        shape = CircleShape,
                        color = colors.card,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.5.dp, colors.controlBorder)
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
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.5.dp, colors.controlBorder)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.round_counter_format,
                                state.displayRoundNumber,
                                TOTAL_QUESTIONS
                            ),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Surface(
                        color = colors.cellBg,
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.5.dp, colors.controlBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = colors.badgeText,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(
                                    if (state.phase == QuestionPhase.MEMORIZE) R.string.phase_memorize
                                    else R.string.phase_identify
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.badgeText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val progressFraction by animateFloatAsState(
                    targetValue = state.displayRoundNumber.toFloat() / TOTAL_QUESTIONS.toFloat(),
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
                    label = "round_progress"
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.badgeBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction.coerceIn(0.04f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(colors.accent)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            if (state.selectedMode == GameMode.NUMBERS) R.string.game_numbers_title
                            else R.string.game_cipher_title
                        ),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textSecondary
                    )
                    Text(
                        text = stringResource(R.string.no_spoilers_badge),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (question != null) {
                    AnimatedContent(
                        targetState = Pair(question.roundIndex, state.phase == QuestionPhase.MEMORIZE),
                        transitionSpec = {
                            if (initialState.first != targetState.first) {
                                (fadeIn(tween(240)) + slideInHorizontally { it / 4 }) togetherWith
                                    (fadeOut(tween(180)) + slideOutHorizontally { -it / 4 })
                            } else {
                                (fadeIn(tween(200)) + scaleIn(initialScale = 0.96f)) togetherWith
                                    (fadeOut(tween(150)) + scaleOut(targetScale = 0.96f))
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        label = "game_stage"
                    ) { (_, isMemorizePhase) ->
                        if (isMemorizePhase) {
                            MemorizeStage(
                                question = question,
                                mode = state.selectedMode,
                                progress = state.memorizeProgress,
                                remainingSec = state.memorizeRemainingSec,
                                onReadyClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSkipMemorize()
                                }
                            )
                        } else {
                            IdentifyStage(
                                question = question,
                                mode = state.selectedMode,
                                elapsedMs = state.identifyElapsedMs,
                                lockedOption = state.lockedOption,
                                onOptionSelected = { option ->
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSelectOption(option)
                                }
                            )
                        }
                    }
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
                    text = stringResource(R.string.exit_dialog_body),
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
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("confirm_quit_button")
                ) {
                    Text(stringResource(R.string.exit_confirm))
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { onRequestExit(false) },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, colors.controlBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.card,
                        contentColor = colors.textPrimary
                    )
                ) {
                    Text(
                        text = stringResource(R.string.exit_cancel),
                        color = colors.textPrimary
                    )
                }
            }
        )
    }
}

@Composable
private fun MemorizeStage(
    question: MemoryQuestion,
    mode: GameMode,
    progress: Float,
    remainingSec: Float,
    onReadyClick: () -> Unit
) {
    val colors = BrainOnColors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            color = colors.card,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, colors.cardBorder)
        ) {
            Text(
                text = stringResource(
                    if (mode == GameMode.NUMBERS) R.string.length_digits_format
                    else R.string.length_chars_format,
                    question.length
                ),
                style = MaterialTheme.typography.labelLarge,
                color = colors.textSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(112.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 9.dp.toPx()
                    drawCircle(
                        color = colors.badgeBg,
                        style = Stroke(width = stroke)
                    )
                    drawArc(
                        color = colors.accent,
                        startAngle = -90f,
                        sweepAngle = 360f * progress.coerceIn(0f, 1f),
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format(java.util.Locale.US, "%.1f", remainingSec.coerceAtLeast(0f)),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "sec",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("target_code_card"),
                shape = RoundedCornerShape(18.dp),
                color = colors.card,
                shadowElevation = 4.dp,
                border = BorderStroke(2.dp, colors.controlBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.phase_memorize),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.accent
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    StaggeredCodeReveal(code = question.targetCode)
                }
            }
        }

        OutlinedButton(
            onClick = onReadyClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .shadow(4.dp, RoundedCornerShape(50), clip = false)
                .testTag("im_ready_button"),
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
                tint = colors.accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.im_ready),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
        }
    }
}

@Composable
private fun StaggeredCodeReveal(code: String) {
    val colors = BrainOnColors
    var revealed by remember(code) { mutableStateOf(false) }
    LaunchedEffect(code) {
        delay(20)
        revealed = true
    }

    val fontSize = when {
        code.length >= 9 -> 24.sp
        code.length == 8 -> 27.sp
        else -> 31.sp
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(if (code.length >= 8) 4.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        code.forEachIndexed { index, ch ->
            val charAlpha by animateFloatAsState(
                targetValue = if (revealed) 1f else 0f,
                animationSpec = tween(
                    durationMillis = 200,
                    delayMillis = index * 32,
                    easing = FastOutSlowInEasing
                ),
                label = "char_alpha_$index"
            )
            val charOffset by animateFloatAsState(
                targetValue = if (revealed) 0f else 14f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "char_offset_$index"
            )

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        alpha = charAlpha
                        translationY = charOffset
                    },
                color = colors.cellBg,
                shape = RoundedCornerShape(10.dp),
                shadowElevation = 3.dp,
                border = BorderStroke(1.5.dp, colors.controlBorder)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 2.dp)
                ) {
                    Text(
                        text = ch.toString(),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = fontSize,
                        color = if (ch.isLetter()) colors.accent else colors.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun IdentifyStage(
    question: MemoryQuestion,
    mode: GameMode,
    elapsedMs: Long,
    lockedOption: String?,
    onOptionSelected: (String) -> Unit
) {
    val colors = BrainOnColors
    val labels = listOf("A", "B", "C", "D", "E", "F", "G")
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScrollbar(state = scrollState, thumbColor = colors.accent)
            .verticalScroll(scrollState)
            .padding(end = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.identify_prompt),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = stringResource(
                        if (mode == GameMode.NUMBERS) R.string.length_digits_format
                        else R.string.length_chars_format,
                        question.length
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }

            Surface(
                color = colors.cellBg,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 2.dp,
                border = BorderStroke(1.5.dp, colors.controlBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = formatSecondsShort(elapsedMs),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.textPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            question.options.forEachIndexed { index, option ->
                val isLocked = lockedOption == option
                val anyLocked = lockedOption != null

                val bgColor by animateColorAsState(
                    targetValue = if (isLocked) colors.accent else colors.cellBg,
                    animationSpec = tween(150),
                    label = "opt_bg_$index"
                )

                Surface(
                    onClick = { onOptionSelected(option) },
                    enabled = !anyLocked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .graphicsLayer {
                            alpha = if (anyLocked && !isLocked) 0.65f else 1f
                        }
                        .testTag("option_card_$index"),
                    shape = RoundedCornerShape(18.dp),
                    color = bgColor,
                    shadowElevation = if (isLocked) 5.dp else 3.dp,
                    border = BorderStroke(if (isLocked) 2.dp else 1.5.dp, colors.controlBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(32.dp),
                                color = if (isLocked) colors.onAccent else colors.card,
                                shape = CircleShape,
                                border = BorderStroke(1.5.dp, colors.controlBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = labels.getOrElse(index) { (index + 1).toString() },
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = if (isLocked) colors.accent else colors.textPrimary
                                    )
                                }
                            }

                            Text(
                                text = option,
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (option.length >= 9) 19.sp else 21.sp,
                                letterSpacing = 2.sp,
                                color = if (isLocked) colors.onAccent else colors.textPrimary
                            )
                        }

                        if (isLocked) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.answer_locked),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.onAccent
                                )
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = stringResource(R.string.answer_locked),
                                    tint = colors.onAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
