package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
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
import com.example.game.MiniGameSummary
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.theme.BrainOnColors
import com.example.ui.theme.NunitoFontFamily
import kotlin.math.roundToInt

@Composable
fun MiniGameSummaryScreen(
    summary: MiniGameSummary,
    onPlayAgain: () -> Unit,
    onSwitchGame: () -> Unit
) {
    val colors = BrainOnColors
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scoreAnim = remember(summary) { Animatable(0f) }

    LaunchedEffect(summary) {
        scoreAnim.animateTo(
            targetValue = summary.score.toFloat(),
            animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
        )
    }

    val modeTitle = stringResource(summary.mode.titleRes)
    val shareText = stringResource(
        R.string.mini_share_format,
        summary.score,
        summary.maxScore,
        summary.correctCount,
        summary.totalRounds,
        summary.highestLevelReached,
        modeTitle
    )

    BackHandler { onSwitchGame() }

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.mini_summary_eyebrow),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.accent
                        )
                        Text(
                            text = modeTitle,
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
                        shape = CircleShape,
                        color = colors.card,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.5.dp, colors.controlBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("mini_share_button")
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

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.card,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.5.dp, colors.controlBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            color = colors.cellBg,
                            shape = RoundedCornerShape(16.dp),
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.5.dp, colors.controlBorder)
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
                                    text = stringResource(R.string.level_badge_format, summary.highestLevelReached),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.badgeText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        val fraction = (scoreAnim.value / summary.maxScore.coerceAtLeast(1).toFloat())
                            .coerceIn(0f, 1f)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(172.dp)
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
                                    text = "${scoreAnim.value.roundToInt()}",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 44.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = stringResource(
                                        R.string.mini_summary_points_format,
                                        scoreAnim.value.roundToInt(),
                                        summary.maxScore
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryStatTile(
                        label = stringResource(R.string.mini_summary_correct_label),
                        value = "${summary.correctCount}/${summary.totalRounds}",
                        icon = Icons.Rounded.CheckCircle,
                        iconTint = colors.correct,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatTile(
                        label = stringResource(R.string.mini_summary_level_label),
                        value = "Lv ${summary.highestLevelReached}",
                        icon = Icons.Rounded.TrendingUp,
                        iconTint = colors.badgeText,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatTile(
                        label = stringResource(R.string.mini_summary_streak_label),
                        value = "${summary.bestStreak}",
                        icon = Icons.Rounded.LocalFireDepartment,
                        iconTint = colors.badgeText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(bottom = 8.dp),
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
                        .testTag("mini_switch_game_button"),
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
                        style = MaterialTheme.typography.labelLarge,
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
                        .testTag("mini_play_again_button"),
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

@Composable
private fun SummaryStatTile(
    label: String,
    value: String,
    icon: ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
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
                shape = CircleShape,
                color = colors.card,
                border = BorderStroke(1.dp, colors.controlBorder),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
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
