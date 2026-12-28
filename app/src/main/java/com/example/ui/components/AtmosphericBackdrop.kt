package com.example.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.GameMode
import com.example.game.MiniGameMode
import com.example.ui.theme.BrainOnColors
import com.example.ui.theme.ElectricCyan

@Composable
fun GameMode.accentColor(): Color = BrainOnColors.accent

@Composable
fun GameMode.accentContainerColor(): Color = BrainOnColors.badgeBg

@Composable
fun MiniGameMode.accentColor(): Color = BrainOnColors.accent

@Composable
fun MiniGameMode.accentContainerColor(): Color = BrainOnColors.badgeBg

/**
 * Draws a clean vertical scrollbar track + thumb when content overflows.
 */
fun Modifier.verticalScrollbar(
    state: ScrollState,
    thumbColor: Color = ElectricCyan,
    trackColor: Color = Color(0x286E645A),
    width: Dp = 5.dp,
    endPadding: Dp = 4.dp
): Modifier = drawWithContent {
    drawContent()
    val maxScroll = state.maxValue
    if (maxScroll > 0) {
        val barWidthPx = width.toPx()
        val endPadPx = endPadding.toPx()
        val verticalPadPx = 10.dp.toPx()
        val trackHeight = (size.height - verticalPadPx * 2).coerceAtLeast(24f)
        val viewportRatio = (size.height / (size.height + maxScroll)).coerceIn(0.14f, 0.85f)
        val thumbHeight = (trackHeight * viewportRatio).coerceAtLeast(36.dp.toPx()).coerceAtMost(trackHeight)
        val scrollFraction = (state.value.toFloat() / maxScroll.toFloat()).coerceIn(0f, 1f)
        val thumbTop = verticalPadPx + (trackHeight - thumbHeight) * scrollFraction
        val x = size.width - barWidthPx - endPadPx
        val radius = CornerRadius(barWidthPx / 2f, barWidthPx / 2f)

        drawRoundRect(
            color = trackColor,
            topLeft = Offset(x, verticalPadPx),
            size = Size(barWidthPx, trackHeight),
            cornerRadius = radius
        )
        drawRoundRect(
            color = thumbColor.copy(alpha = 0.65f),
            topLeft = Offset(x, thumbTop),
            size = Size(barWidthPx, thumbHeight),
            cornerRadius = radius
        )
    }
}

/**
 * Draws a clean vertical scrollbar for LazyColumn containers.
 */
fun Modifier.lazyVerticalScrollbar(
    state: LazyListState,
    thumbColor: Color = ElectricCyan,
    trackColor: Color = Color(0x286E645A),
    width: Dp = 5.dp,
    endPadding: Dp = 4.dp
): Modifier = drawWithContent {
    drawContent()
    val layoutInfo = state.layoutInfo
    val totalItems = layoutInfo.totalItemsCount
    val visibleItems = layoutInfo.visibleItemsInfo
    if (totalItems > 0 && visibleItems.isNotEmpty() && visibleItems.size < totalItems) {
        val barWidthPx = width.toPx()
        val endPadPx = endPadding.toPx()
        val verticalPadPx = 10.dp.toPx()
        val trackHeight = (size.height - verticalPadPx * 2).coerceAtLeast(24f)
        val visibleFraction = (visibleItems.size.toFloat() / totalItems.toFloat()).coerceIn(0.14f, 0.85f)
        val thumbHeight = (trackHeight * visibleFraction).coerceAtLeast(36.dp.toPx()).coerceAtMost(trackHeight)
        val maxFirstIndex = (totalItems - visibleItems.size).coerceAtLeast(1)
        val scrollFraction = (state.firstVisibleItemIndex.toFloat() / maxFirstIndex.toFloat()).coerceIn(0f, 1f)
        val thumbTop = verticalPadPx + (trackHeight - thumbHeight) * scrollFraction
        val x = size.width - barWidthPx - endPadPx
        val radius = CornerRadius(barWidthPx / 2f, barWidthPx / 2f)

        drawRoundRect(
            color = trackColor,
            topLeft = Offset(x, verticalPadPx),
            size = Size(barWidthPx, trackHeight),
            cornerRadius = radius
        )
        drawRoundRect(
            color = thumbColor.copy(alpha = 0.65f),
            topLeft = Offset(x, thumbTop),
            size = Size(barWidthPx, thumbHeight),
            cornerRadius = radius
        )
    }
}

fun formatSecondsShort(ms: Long): String {
    val sec = ms / 1000f
    return String.format(java.util.Locale.US, "%.1fs", sec)
}

fun formatRunTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(java.util.Locale.US, "%d:%02d", mins, secs)
}

@Composable
fun AtmosphericBackdrop(
    @Suppress("UNUSED_PARAMETER") primaryGlow: Color = ElectricCyan,
    @Suppress("UNUSED_PARAMETER") secondaryGlow: Color = ElectricCyan,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BrainOnColors.background)
    ) {
        content()
    }
}
