package app.clubfootsteps.ui.history

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.clubfootsteps.R
import app.clubfootsteps.domain.DayStats
import app.clubfootsteps.domain.HOUR_MS
import app.clubfootsteps.domain.Tracker
import app.clubfootsteps.ui.components.ButtonKind
import app.clubfootsteps.ui.components.DayTimelineBar
import app.clubfootsteps.ui.components.ScreenTitle
import app.clubfootsteps.ui.components.SectionTitle
import app.clubfootsteps.ui.components.ThemedButton
import app.clubfootsteps.ui.components.ThemedCard
import app.clubfootsteps.ui.components.ThemedDialog
import app.clubfootsteps.ui.components.cardColor
import app.clubfootsteps.ui.components.durationText
import app.clubfootsteps.ui.components.tagReach
import app.clubfootsteps.ui.theme.LocalLook
import app.clubfootsteps.ui.theme.LocalStatusColors
import app.clubfootsteps.util.Format
import java.time.LocalDate

@Composable
fun HistoryScreen(
    days: List<DayStats>,
    today: LocalDate,
    startHour: Int,
    onOpenDay: (LocalDate) -> Unit,
    onCreateReport: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var reportDialog by rememberSaveable { mutableStateOf(false) }
    val complete = days.filter { it.isComplete }
    val summary = Tracker.summarize(complete.take(7))

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
    ) {
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp + tagReach()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) { ScreenTitle(stringResource(R.string.history_title)) }
                val look = LocalLook.current
                IconButton(
                    onClick = { reportDialog = true },
                    enabled = days.isNotEmpty(),
                    colors = IconButtonDefaults.iconButtonColors(containerColor = cardColor()),
                    shape = look.badge,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_document),
                        contentDescription = stringResource(R.string.history_report),
                        modifier = Modifier.offset(y = 40.dp * look.badgeDrop),
                    )
                }
            }
        }
        if (days.isEmpty()) {
            item {
                ThemedCard(Modifier.padding(top = 24.dp).fillMaxWidth()) {
                    Text(
                        stringResource(R.string.history_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
            return@LazyColumn
        }
        item {
            SectionTitle(stringResource(R.string.history_week))
            SummaryCard(summary)
        }
        item {
            SectionTitle(stringResource(R.string.history_two_weeks))
            WeekChart(days.take(14).reversed())
        }
        item { SectionTitle(stringResource(R.string.history_days)) }
        items(days, key = { it.date.toEpochDay() }) { day ->
            DayRow(day, today, startHour, onClick = { onOpenDay(day.date) })
            Spacer(Modifier.height(8.dp))
        }
    }

    if (reportDialog) {
        ReportDialog(
            onDismiss = { reportDialog = false },
            onCreate = { daysCount ->
                reportDialog = false
                onCreateReport(daysCount)
            },
        )
    }
}

@Composable
private fun SummaryCard(summary: app.clubfootsteps.domain.Summary?) {
    ThemedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            if (summary == null) {
                Text(
                    stringResource(R.string.history_not_enough),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    stringResource(R.string.history_average, durationText(summary.averageWornPerDayMs)),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    pluralStringResource(R.plurals.history_met, summary.trackedDays, summary.metDays, summary.trackedDays),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Bars of daily wear (oldest left) with the day's goal as a dashed tick. */
@Composable
private fun WeekChart(days: List<DayStats>) {
    val colors = LocalStatusColors.current
    val context = LocalContext.current
    val goalColor = MaterialTheme.colorScheme.onSurface
    ThemedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp),
            ) {
                val slots = 14
                val slot = size.width / slots
                val barWidth = slot * 0.62f
                val full = 24 * HOUR_MS.toFloat()
                val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))
                days.forEachIndexed { index, day ->
                    val left = slot * (slots - days.size + index) + (slot - barWidth) / 2
                    drawRoundRect(
                        colors.track,
                        topLeft = Offset(left, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(barWidth / 3),
                    )
                    if (day.isTracked) {
                        val height = (day.wornMs / full).coerceIn(0f, 1f) * size.height
                        val color = when {
                            day.goalMet -> colors.on
                            !day.isComplete -> colors.on.copy(alpha = 0.55f)
                            else -> colors.off
                        }
                        drawRoundRect(
                            color,
                            topLeft = Offset(left, size.height - height),
                            size = Size(barWidth, height),
                            cornerRadius = CornerRadius(barWidth / 3),
                        )
                        val goalY = size.height - (day.adjustedGoalMs / full).coerceIn(0f, 1f) * size.height
                        drawLine(
                            goalColor.copy(alpha = 0.7f),
                            start = Offset(left - 2.dp.toPx(), goalY),
                            end = Offset(left + barWidth + 2.dp.toPx(), goalY),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = dash,
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth()) {
                repeat(14 - days.size) { Spacer(Modifier.weight(1f)) }
                days.forEach { day ->
                    Text(
                        Format.weekdayNarrow(context, day.date),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DayRow(day: DayStats, today: LocalDate, startHour: Int, onClick: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalStatusColors.current
    ThemedCard(Modifier.fillMaxWidth(), small = true, onClick = onClick) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    Format.dayLabel(context, day.date, today),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                if (day.isTracked) {
                    Text(
                        stringResource(R.string.day_worn_of_goal, durationText(day.wornMs), durationText(day.adjustedGoalMs)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(8.dp))
                    when {
                        day.goalMet -> Icon(painterResource(R.drawable.ic_check), stringResource(R.string.day_goal_met), tint = colors.on)
                        !day.isComplete -> Icon(painterResource(R.drawable.ic_today), stringResource(R.string.day_in_progress), tint = colors.paused)
                        else -> Icon(painterResource(R.drawable.ic_close), stringResource(R.string.day_goal_missed), tint = colors.off)
                    }
                } else {
                    Text(
                        stringResource(R.string.state_not_tracked),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            DayTimelineBar(day, startHour, height = 10.dp, showLabels = false)
        }
    }
}

@Composable
private fun ReportDialog(onDismiss: () -> Unit, onCreate: (Int) -> Unit) {
    ThemedDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painterResource(R.drawable.ic_document), null) },
        title = { Text(stringResource(R.string.report_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.report_dialog_text))
                Spacer(Modifier.height(4.dp))
                for (count in listOf(7, 14, 30, 90)) {
                    ThemedButton(
                        onClick = { onCreate(count) },
                        modifier = Modifier.fillMaxWidth(),
                        kind = ButtonKind.SOFT,
                        height = 48.dp,
                        decor = false,
                    ) {
                        Text(pluralStringResource(R.plurals.report_last_days, count, count))
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
