package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameMode
import com.example.game.MemorizePace
import com.example.game.MiniGameMode
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.verticalScrollbar
import com.example.ui.theme.AppTheme
import com.example.ui.theme.BrainOnColors
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.palette
import kotlinx.coroutines.delay

sealed interface SelectedGame {
    data class Classic(val mode: GameMode) : SelectedGame
    data class Mini(val mode: MiniGameMode) : SelectedGame
}

@Composable
fun WelcomeScreen(
    selectedGame: SelectedGame,
    selectedPace: MemorizePace,
    selectedTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit,
    onSelectGame: (SelectedGame) -> Unit,
    onSelectPace: (MemorizePace) -> Unit,
    onStartGame: () -> Unit
) {
    val colors = BrainOnColors
    val haptic = LocalHapticFeedback.current
    val catalogScrollState = rememberScrollState()
    var showRules by remember { mutableStateOf(false) }

    var showHeader by remember { mutableStateOf(false) }
    var showCards by remember { mutableStateOf(false) }
    var showCta by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        showHeader = true
        delay(80)
        showCards = true
        delay(80)
        showCta = true
    }

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScrollbar(state = catalogScrollState, thumbColor = colors.accent)
                    .verticalScroll(catalogScrollState)
                    .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Compact top bar with rules action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showRules = true },
                            modifier = Modifier
                                .shadow(3.dp, RoundedCornerShape(50), clip = false)
                                .heightIn(min = 48.dp)
                                .testTag("rules_button"),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, colors.controlBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = colors.card,
                                contentColor = colors.textPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.how_to_play),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                        }
                    }

                    // Two-tone BrainOn header matching attached mockup
                    AnimatedVisibility(
                        visible = showHeader,
                        enter = fadeIn(tween(340)) + slideInVertically(
                            initialOffsetY = { it / 5 },
                            animationSpec = tween(340, easing = FastOutSlowInEasing)
                        )
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = colors.textPrimary)) {
                                        append("Brain")
                                    }
                                    withStyle(SpanStyle(color = colors.accent)) {
                                        append("On")
                                    }
                                },
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 42.sp,
                                lineHeight = 46.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("app_title")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.welcome_tagline),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            ThemeSwitcherRow(
                                selectedTheme = selectedTheme,
                                onSelectTheme = { theme ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTheme(theme)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // All 8 Game Cards
                    AnimatedVisibility(
                        visible = showCards,
                        enter = fadeIn(tween(340)) + slideInVertically(
                            initialOffsetY = { it / 6 },
                            animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow)
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.section_classic_recall),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(start = 4.dp)
                            )

                            GameModeCard(
                                title = stringResource(R.string.game_numbers_title),
                                subtitle = stringResource(R.string.game_numbers_subtitle),
                                badgeLabel = "123",
                                isSelected = selectedGame == SelectedGame.Classic(GameMode.NUMBERS),
                                testTag = "game_card_numbers",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectGame(SelectedGame.Classic(GameMode.NUMBERS))
                                }
                            )

                            GameModeCard(
                                title = stringResource(R.string.game_cipher_title),
                                subtitle = stringResource(R.string.game_cipher_subtitle),
                                badgeLabel = "K7",
                                isSelected = selectedGame == SelectedGame.Classic(GameMode.ALPHANUMERIC),
                                testTag = "game_card_cipher",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectGame(SelectedGame.Classic(GameMode.ALPHANUMERIC))
                                }
                            )

                            AnimatedVisibility(
                                visible = selectedGame is SelectedGame.Classic,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                PaceSelector(
                                    selectedPace = selectedPace,
                                    onSelectPace = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectPace(it)
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = stringResource(R.string.section_logic_memory),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(start = 4.dp)
                            )

                            MiniGameMode.entries.forEach { miniMode ->
                                GameModeCard(
                                    title = stringResource(miniMode.titleRes),
                                    subtitle = stringResource(miniMode.subtitleRes),
                                    badgeLabel = miniMode.badgeLabel(),
                                    isSelected = selectedGame == SelectedGame.Mini(miniMode),
                                    testTag = "game_card_${miniMode.name.lowercase()}",
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectGame(SelectedGame.Mini(miniMode))
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            // Pinned Pill Start Game CTA
            AnimatedVisibility(
                visible = showCta,
                enter = fadeIn(tween(300)) + slideInVertically(initialOffsetY = { it / 2 })
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.background)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onStartGame()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .height(56.dp)
                            .testTag("start_game_button"),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(2.dp, colors.controlBorder),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 5.dp,
                            pressedElevation = 2.dp
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.start_game),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
    }

    if (showRules) {
        RulesDialog(onDismiss = { showRules = false })
    }
}

private fun MiniGameMode.badgeLabel(): String = when (this) {
    MiniGameMode.NUMBER_SEQUENCE -> "1,2,3"
    MiniGameMode.GRID_RECALL -> "4×4"
    MiniGameMode.REVERSE_DIGITS -> "3→2"
    MiniGameMode.ODD_ONE_OUT -> "≠"
    MiniGameMode.SYMBOL_MATH -> "●▲"
    MiniGameMode.FLASH_MATH -> "2⁵"
}

@Composable
private fun ThemeSwitcherRow(
    selectedTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit
) {
    val activeColors = BrainOnColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_switcher_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppTheme.entries.forEach { theme ->
            val preview = theme.palette()
            val isSelected = theme == selectedTheme
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) activeColors.accent else activeColors.controlBorder,
                animationSpec = tween(160),
                label = "theme_pill_border_${theme.name}"
            )
            Surface(
                onClick = { onSelectTheme(theme) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("theme_option_${theme.name.lowercase()}"),
                shape = RoundedCornerShape(50),
                color = if (isSelected) activeColors.cellBg else activeColors.card,
                shadowElevation = if (isSelected) 4.dp else 2.dp,
                border = BorderStroke(if (isSelected) 2.dp else 1.5.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(preview.accent)
                            .border(1.5.dp, preview.controlBorder, CircleShape)
                    )
                    Text(
                        text = theme.displayName,
                        fontFamily = NunitoFontFamily,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                        fontSize = 12.sp,
                        color = activeColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun GameModeCard(
    title: String,
    subtitle: String,
    badgeLabel: String,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = BrainOnColors
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) colors.controlBorder else colors.controlBorder.copy(alpha = 0.85f),
        animationSpec = tween(180),
        label = "card_border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) colors.cellBg else colors.card,
        animationSpec = tween(180),
        label = "card_bg"
    )

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        shadowElevation = if (isSelected) 6.dp else 3.dp,
        border = BorderStroke(if (isSelected) 2.5.dp else 1.5.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) colors.accent else colors.badgeBg,
                shadowElevation = 2.dp,
                border = BorderStroke(1.5.dp, colors.controlBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = badgeLabel,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = when {
                            badgeLabel.length >= 5 -> 13.sp
                            badgeLabel.length >= 3 -> 15.sp
                            badgeLabel.length == 2 -> 17.sp
                            else -> 22.sp
                        },
                        color = if (isSelected) colors.onAccent else colors.badgeText,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = colors.textSecondary,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun PaceSelector(
    selectedPace: MemorizePace,
    onSelectPace: (MemorizePace) -> Unit
) {
    val colors = BrainOnColors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        shape = RoundedCornerShape(18.dp),
        color = colors.card,
        shadowElevation = 3.dp,
        border = BorderStroke(1.5.dp, colors.controlBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.pace_label),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MemorizePace.entries.forEach { pace ->
                    val selected = pace == selectedPace
                    val bg by animateColorAsState(
                        targetValue = if (selected) colors.accent else colors.cellBg,
                        animationSpec = tween(180),
                        label = "pace_bg"
                    )
                    Surface(
                        onClick = { onSelectPace(pace) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("pace_${pace.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = bg,
                        shadowElevation = if (selected) 4.dp else 2.dp,
                        border = BorderStroke(if (selected) 2.dp else 1.5.dp, colors.controlBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(pace.labelRes),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) colors.onAccent else colors.textPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = String.format(java.util.Locale.US, "%.1fs", pace.durationMs / 1000f),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = if (selected) colors.onAccent else colors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RulesDialog(onDismiss: () -> Unit) {
    val colors = BrainOnColors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        shape = RoundedCornerShape(18.dp),
        title = {
            Text(
                text = stringResource(R.string.rules_title),
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RuleLine("01", stringResource(R.string.rules_step_1))
                RuleLine("02", stringResource(R.string.rules_step_2))
                RuleLine("03", stringResource(R.string.rules_step_3))
                RuleLine("04", stringResource(R.string.rules_step_4))
                RuleLine("3–8", stringResource(R.string.rules_mini_note))
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, colors.controlBorder),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onAccent
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 1.dp)
            ) {
                Text(
                    text = stringResource(R.string.got_it),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    )
}

@Composable
private fun RuleLine(number: String, text: String) {
    val colors = BrainOnColors
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            color = colors.cellBg,
            shape = RoundedCornerShape(8.dp),
            shadowElevation = 1.dp,
            border = BorderStroke(1.dp, colors.controlBorder)
        ) {
            Text(
                text = number,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = colors.badgeText,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
    }
}
