package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameMode
import com.example.game.GameResultReport
import com.example.game.LengthStat
import com.example.game.PlayerAnswer
import com.example.game.ResultsFilter
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.formatSecondsShort
import com.example.ui.components.lazyVerticalScrollbar
import com.example.ui.theme.BrainOnColors
import com.example.ui.theme.NunitoFontFamily
import kotlin.math.roundToInt

@Composable
fun ResultsScreen(
    report: GameResultReport,
    filter: ResultsFilter,
    onFilterChange: (ResultsFilter) -> Unit,
    onPlayAgain: () -> Unit,
    onSwitchGame: () -> Unit
) {
    val colors = BrainOnColors
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scoreAnim = remember(report) { Animatable(0f) }

    LaunchedEffect(report) {
        scoreAnim.animateTo(
            targetValue = report.correctCount.toFloat(),
            animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
        )
    }

    val filteredAnswers = remember(report.answers, filter) {
        when (filter) {
            ResultsFilter.ALL -> report.answers
            ResultsFilter.CORRECT -> report.answers.filter { it.isCorrect }
            ResultsFilter.MISSED -> report.answers.filter { !it.isCorrect }
        }
    }

    val modeName = stringResource(
        if (report.mode == GameMode.NUMBERS) R.string.game_numbers_title
        else R.string.game_cipher_title
    )
    val rankTitle = stringResource(report.rank.titleRes)
    val shareText = stringResource(
        R.string.share_message_format,
        report.correctCount,
        report.accuracyPercent,
        modeName,
        rankTitle,
        report.xpEarned
    )

    BackHandler { onSwitchGame() }

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val listState = rememberLazyListState()
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .lazyVerticalScrollbar(state = listState, thumbColor = colors.accent),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = modeName,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.accent
                            )
                            Text(
                                text = stringResource(R.string.results_greeting_format, report.playerName),
                                style = MaterialTheme.typography.headlineLarge,
                                color = colors.textPrimary
                            )
                        }

                        Surface(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, null))
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("share_score_button"),
                            shape = CircleShape,
                            color = colors.card,
                            shadowElevation = 3.dp,
                            border = BorderStroke(1.5.dp, colors.controlBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = stringResource(R.string.share_score),
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("results_hero_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = colors.card,
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.5.dp, colors.controlBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                color = colors.badgeBg,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, colors.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = colors.badgeText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = rankTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.badgeText
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            val fraction = (scoreAnim.value / report.totalQuestions.coerceAtLeast(1).toFloat())
                                .coerceIn(0f, 1f)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(164.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val stroke = 14.dp.toPx()
                                    drawCircle(
                                        color = colors.badgeBg,
                                        style = Stroke(width = stroke)
                                    )
                                    drawArc(
                                        color = colors.accent,
                                        startAngle = -90f,
                                        sweepAngle = 360f * fraction,
                                        useCenter = false,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${scoreAnim.value.roundToInt()}/${report.totalQuestions}",
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 36.sp,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.results_accuracy_format,
                                            (fraction * 100f).roundToInt()
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReportMetricTile(
                            label = stringResource(R.string.results_xp_label),
                            value = "+${report.xpEarned}",
                            icon = Icons.Rounded.AutoAwesome,
                            modifier = Modifier.weight(1f)
                        )
                        ReportMetricTile(
                            label = stringResource(R.string.results_streak_label),
                            value = "${report.bestStreak}",
                            icon = Icons.Rounded.LocalFireDepartment,
                            modifier = Modifier.weight(1f)
                        )
                        ReportMetricTile(
                            label = stringResource(R.string.results_speed_label),
                            value = formatSecondsShort(report.averageResponseMs),
                            icon = Icons.Rounded.Speed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = colors.card,
                        border = BorderStroke(1.5.dp, colors.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.results_length_breakdown),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            report.lengthStats.forEach { stat ->
                                LengthStatBar(stat = stat)
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.results_review_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val correctCount = report.correctCount
                            val missedCount = report.totalQuestions - report.correctCount
                            FilterPill(
                                label = "${stringResource(R.string.filter_all)} (${report.totalQuestions})",
                                selected = filter == ResultsFilter.ALL,
                                selectedBg = colors.accent,
                                onClick = { onFilterChange(ResultsFilter.ALL) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("filter_all_chip")
                            )
                            FilterPill(
                                label = "${stringResource(R.string.filter_correct)} ($correctCount)",
                                selected = filter == ResultsFilter.CORRECT,
                                selectedBg = colors.correct,
                                onClick = { onFilterChange(ResultsFilter.CORRECT) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("filter_correct_chip")
                            )
                            FilterPill(
                                label = "${stringResource(R.string.filter_missed)} ($missedCount)",
                                selected = filter == ResultsFilter.MISSED,
                                selectedBg = colors.wrong,
                                onClick = { onFilterChange(ResultsFilter.MISSED) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("filter_missed_chip")
                            )
                        }
                    }
                }

                items(
                    items = filteredAnswers,
                    key = { it.roundIndex }
                ) { answer ->
                    RoundReviewRow(answer = answer)
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSwitchGame()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .shadow(4.dp, RoundedCornerShape(50), clip = false)
                            .testTag("switch_game_button"),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(2.dp, colors.controlBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.cellBg,
                            contentColor = colors.textPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.switch_game),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPlayAgain()
                        },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(54.dp)
                            .testTag("play_again_button"),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(2.dp, colors.controlBorder),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 2.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.play_again),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportMetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val colors = BrainOnColors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = colors.cellBg,
        shadowElevation = 3.dp,
        border = BorderStroke(1.5.dp, colors.controlBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                color = colors.card,
                shape = CircleShape,
                border = BorderStroke(1.5.dp, colors.controlBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.badgeText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = value,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = colors.textPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LengthStatBar(stat: LengthStat) {
    val colors = BrainOnColors
    val animatedFill by animateFloatAsState(
        targetValue = stat.accuracy.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "bar_${stat.length}"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "${stat.length} chars",
            fontFamily = NunitoFontFamily,
            fontSize = 14.sp,
            color = colors.textSecondary,
            modifier = Modifier.width(64.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.badgeBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFill.coerceAtLeast(0.03f))
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (stat.accuracy >= 0.7f) colors.correct else colors.accent
                    )
            )
        }
        Text(
            text = "${stat.correct}/${stat.total}",
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = colors.textPrimary,
            modifier = Modifier.width(40.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BrainOnColors
    val bg by animateColorAsState(
        targetValue = if (selected) selectedBg else colors.cellBg,
        animationSpec = tween(160),
        label = "filter_bg"
    )

    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(50),
        color = bg,
        shadowElevation = if (selected) 4.dp else 2.dp,
        border = BorderStroke(if (selected) 2.dp else 1.5.dp, colors.controlBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) colors.onAccent else colors.textPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RoundReviewRow(answer: PlayerAnswer) {
    val colors = BrainOnColors
    val statusColor = if (answer.isCorrect) colors.correct else colors.wrong
    val statusBg = if (answer.isCorrect) colors.correctBg else colors.wrongBg

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = statusBg,
        shadowElevation = 2.dp,
        border = BorderStroke(1.5.dp, colors.controlBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                color = colors.card,
                shape = CircleShape,
                border = BorderStroke(1.5.dp, colors.controlBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (answer.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                        contentDescription = stringResource(
                            if (answer.isCorrect) R.string.cd_correct_answer else R.string.cd_missed_answer
                        ),
                        tint = statusColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = String.format(java.util.Locale.US, "#%02d", answer.roundIndex),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.textSecondary
                    )
                    Text(
                        text = answer.targetCode,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 1.sp,
                        color = colors.textPrimary
                    )
                }
                if (!answer.isCorrect) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${stringResource(R.string.picked_label)}: ${answer.selectedOption}",
                        fontFamily = NunitoFontFamily,
                        fontSize = 14.sp,
                        color = colors.wrong
                    )
                }
            }

            Text(
                text = formatSecondsShort(answer.responseTimeMs),
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = colors.textPrimary
            )
        }
    }
}
