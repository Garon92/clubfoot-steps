package app.clubfootsteps.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.clubfootsteps.R
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.DayStats
import app.clubfootsteps.ui.theme.LocalLook
import app.clubfootsteps.ui.theme.LocalStatusColors
import app.clubfootsteps.util.Format
import kotlinx.coroutines.delay
import java.time.LocalTime

/** Current time, updated on every whole [stepMs] while the composable is shown. */
@Composable
fun rememberNow(stepMs: Long = 1_000L): State<Long> {
    val now = remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(stepMs) {
        while (true) {
            val current = System.currentTimeMillis()
            now.longValue = current
            delay(stepMs - current % stepMs)
        }
    }
    return now
}

@Composable
fun durationText(ms: Long): String = Format.duration(LocalContext.current, ms)

@Composable
fun clockText(epochMs: Long): String = Format.clock(LocalContext.current, epochMs)

@Composable
fun ProgressRing(
    progress: Float,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), label = "ring")
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val stroke = strokeWidth.toPx()
            val diameter = size.minDimension - stroke
            val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
            val arcSize = Size(diameter, diameter)
            drawArc(trackColor, -90f, 360f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            if (animated > 0.001f) {
                drawArc(color, -90f, 360f * animated, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        content()
    }
}

/** A day as a horizontal bar: green = braces on, amber = off, grey = not tracked, light = not yet. */
@Composable
fun DayTimelineBar(
    stats: DayStats,
    startHour: Int,
    modifier: Modifier = Modifier,
    height: Dp = 22.dp,
    showLabels: Boolean = true,
    showNow: Boolean = false,
) {
    val colors = LocalStatusColors.current
    val nowColor = MaterialTheme.colorScheme.onSurface
    Column(modifier) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(height / 2)),
        ) {
            val total = (stats.end - stats.start).toFloat()
            drawRect(colors.track)
            for (segment in stats.segments) {
                val x0 = (segment.start - stats.start) / total * size.width
                val x1 = (segment.end - stats.start) / total * size.width
                drawRect(
                    color = if (segment.state == BraceState.PAUSED) colors.paused else colors.of(segment.state),
                    topLeft = Offset(x0, 0f),
                    size = Size((x1 - x0).coerceAtLeast(1f), size.height),
                )
            }
            if (showNow && !stats.isComplete) {
                val x = (stats.until - stats.start) / total * size.width
                drawRect(nowColor, topLeft = Offset(x - 1.dp.toPx(), 0f), size = Size(2.dp.toPx(), size.height))
            }
        }
        if (showLabels) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                for (k in 0..4) {
                    Text(
                        text = Format.hourLabel(LocalContext.current, startHour + k * 6, isEnd = k == 4),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun Legend(modifier: Modifier = Modifier) {
    val colors = LocalStatusColors.current
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        LegendItem(colors.on, stringResource(R.string.legend_on))
        LegendItem(colors.off, stringResource(R.string.legend_off))
        LegendItem(colors.paused, stringResource(R.string.legend_paused))
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .background(color, CircleShape),
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** One tile of a [StatTileRow]. */
data class Stat(val label: String, val value: String, val accent: Color)

private val TileSpacing = 10.dp
private val TilePadding = 12.dp

/**
 * Tiles side by side, all values in one size: the largest from 16 down to 12 sp at which every value
 * fits its tile on one line. When one does not fit even then ("17 ساعت 56 دقیقه" on a narrow phone),
 * the values take two lines instead of being cut off.
 */
@Composable
fun StatTileRow(stats: List<Stat>, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val count = stats.size.coerceAtLeast(1)
        val valueWidth = with(LocalDensity.current) {
            ((maxWidth - TileSpacing * (count - 1)) / count - TilePadding * 2).roundToPx().coerceAtLeast(1)
        }
        val valueStyle = rememberTileValueStyle(stats.map { it.value }, valueWidth)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(TileSpacing)) {
            for (stat in stats) StatTile(stat, valueStyle, Modifier.weight(1f))
        }
    }
}

private class TileValueStyle(val textStyle: TextStyle, val lines: Int)

@Composable
private fun rememberTileValueStyle(values: List<String>, width: Int): TileValueStyle {
    // Balanced breaks split "17 ساعت 56 دقیقه" between the hours and the minutes.
    val base = MaterialTheme.typography.titleMedium.copy(lineBreak = LineBreak.Heading)
    val measurer = rememberTextMeasurer()
    return remember(values, width, base) {
        fun style(size: Float): TextStyle {
            val ratio = size / base.fontSize.value
            return base.copy(fontSize = size.sp, lineHeight = if (base.lineHeight.isSp) base.lineHeight * ratio else base.lineHeight)
        }
        fun fits(size: Float, lines: Int) = values.all { value ->
            !measurer.measure(value, style(size), maxLines = lines, constraints = Constraints(maxWidth = width)).hasVisualOverflow
        }
        val sizes = generateSequence(base.fontSize.value) { it - 0.5f }.takeWhile { it >= 12f }.toList()
        val oneLine = sizes.firstOrNull { fits(it, 1) }
        if (oneLine != null) {
            TileValueStyle(style(oneLine), 1)
        } else {
            TileValueStyle(style(sizes.firstOrNull { fits(it, 2) } ?: sizes.last()), 2)
        }
    }
}

@Composable
private fun StatTile(stat: Stat, valueStyle: TileValueStyle, modifier: Modifier = Modifier) {
    ThemedCard(modifier, small = true) {
        Column(Modifier.padding(TilePadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(8.dp)
                        .background(stat.accent, CircleShape),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    stat.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    autoSize = shrinkToFit(MaterialTheme.typography.labelMedium.fontSize, 10.sp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                stat.value,
                style = valueStyle.textStyle,
                minLines = valueStyle.lines,
                maxLines = valueStyle.lines,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun shrinkToFit(max: TextUnit, min: TextUnit) =
    TextAutoSize.StepBased(minFontSize = min, maxFontSize = max, stepSize = 0.5.sp)

/** A section's title on a tag in the theme's colour and font. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    val type = MaterialTheme.typography
    Tag(modifier.padding(top = 20.dp, bottom = 8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
        Text(
            text = text,
            style = type.titleSmall.copy(
                fontFamily = type.headlineSmall.fontFamily,
                fontWeight = type.headlineSmall.fontWeight,
                fontSize = 15.sp * LocalLook.current.font.scale,
            ),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
fun StatusDot(state: BraceState, overLimit: Boolean = false, size: Dp = 10.dp) {
    val colors = LocalStatusColors.current
    val color = if (overLimit) colors.over else colors.of(state)
    Box(
        Modifier
            .size(size)
            .background(color, CircleShape),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    title: String,
    initial: LocalTime,
    is24Hour: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (LocalTime) -> Unit,
) {
    val state = rememberTimePickerState(initial.hour, initial.minute, is24Hour)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, textAlign = TextAlign.Start) },
        text = {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TimePicker(state = state)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
