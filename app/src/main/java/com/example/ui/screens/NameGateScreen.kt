package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameMode
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.formatRunTime
import com.example.ui.theme.BrainOnColors
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.delay

@Composable
fun NameGateScreen(
    @Suppress("UNUSED_PARAMETER") mode: GameMode,
    totalRunTimeMs: Long,
    nameInput: String,
    showNameError: Boolean,
    showExitDialog: Boolean,
    onNameChange: (String) -> Unit,
    onRevealClick: () -> Unit,
    onRequestExit: (Boolean) -> Unit,
    onConfirmExit: () -> Unit
) {
    val colors = BrainOnColors
    val haptic = LocalHapticFeedback.current

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(60)
        visible = true
    }

    BackHandler {
        onRequestExit(true)
    }

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(340)) + scaleIn(
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        initialScale = 0.78f
                    )
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(84.dp)
                            .background(colors.badgeBg, CircleShape)
                            .border(1.5.dp, colors.cardBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = colors.badgeText,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(380)) + slideInVertically { it / 4 }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.gate_title),
                            style = MaterialTheme.typography.displayMedium,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.gate_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MysteryStatTile(
                        label = stringResource(R.string.gate_locked_score),
                        value = "?? / 25",
                        icon = Icons.Rounded.Shield,
                        modifier = Modifier.weight(1f)
                    )
                    MysteryStatTile(
                        label = stringResource(R.string.gate_locked_xp),
                        value = "+????",
                        icon = Icons.Rounded.AutoAwesome,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MysteryStatTile(
                        label = stringResource(R.string.gate_locked_rank),
                        value = "Locked",
                        icon = Icons.Rounded.Star,
                        modifier = Modifier.weight(1f)
                    )
                    MysteryStatTile(
                        label = stringResource(R.string.gate_total_time),
                        value = formatRunTime(totalRunTimeMs),
                        icon = Icons.Rounded.Schedule,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.card,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.5.dp, colors.controlBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = onNameChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_name_input"),
                            label = { Text(stringResource(R.string.gate_name_label)) },
                            placeholder = { Text(stringResource(R.string.gate_name_placeholder)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = colors.accent
                                )
                            },
                            singleLine = true,
                            isError = showNameError,
                            supportingText = if (showNameError) {
                                {
                                    Text(
                                        text = stringResource(R.string.gate_name_error),
                                        color = colors.wrong
                                    )
                                }
                            } else null,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onRevealClick()
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accent,
                                unfocusedBorderColor = colors.cardBorder,
                                focusedLabelColor = colors.accent,
                                unfocusedLabelColor = colors.textSecondary,
                                cursorColor = colors.accent,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                focusedContainerColor = colors.background,
                                unfocusedContainerColor = colors.background
                            )
                        )

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onRevealClick()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("reveal_results_button"),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(2.dp, colors.controlBorder),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 2.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = colors.onAccent
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LockOpen,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.gate_reveal_button),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExitDialog) {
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
                    border = BorderStroke(1.5.dp, colors.controlBorder),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 1.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.wrong,
                        contentColor = colors.onAccent
                    ),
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
private fun MysteryStatTile(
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
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                modifier = Modifier.size(34.dp),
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
                fontSize = 16.sp,
                color = colors.textPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }
    }
}
