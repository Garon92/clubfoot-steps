package app.clubfootsteps.ui.history

import android.text.format.DateFormat
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.clubfootsteps.R
import app.clubfootsteps.domain.BraceEvent
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.DayClock
import app.clubfootsteps.domain.DayStats
import app.clubfootsteps.domain.EditError
import app.clubfootsteps.domain.MINUTE_MS
import app.clubfootsteps.domain.Timeline
import app.clubfootsteps.ui.components.ButtonKind
import app.clubfootsteps.ui.components.DayTimelineBar
import app.clubfootsteps.ui.components.Legend
import app.clubfootsteps.ui.components.Note
import app.clubfootsteps.ui.components.SectionTitle
import app.clubfootsteps.ui.components.StatusDot
import app.clubfootsteps.ui.components.ThemedButton
import app.clubfootsteps.ui.components.ThemedCard
import app.clubfootsteps.ui.components.ThemedDialog
import app.clubfootsteps.ui.components.TimePickerDialog
import app.clubfootsteps.ui.components.cardAlpha
import app.clubfootsteps.ui.components.durationText
import app.clubfootsteps.ui.theme.LocalDarkTheme
import app.clubfootsteps.ui.theme.LocalStatusColors
import app.clubfootsteps.util.Format
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailScreen(
    day: DayStats,
    timeline: Timeline,
    clock: DayClock,
    isToday: Boolean,
    onBack: () -> Unit,
    onMoveEvent: (String, Long) -> EditError?,
    onDeleteEvent: (String) -> Unit,
    onPaint: (Long, Long?, BraceState) -> EditError?,
) {
    val context = LocalContext.current
    var editing by remember { mutableStateOf<BraceEvent?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }
    val events = timeline.eventsIn(day.start, day.end)
    val stateAtStart = timeline.stateAt(day.start - 1)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(Format.longDate(context, day.date)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.action_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f)),
            )
        },
        floatingActionButton = {
            ThemedButton(
                onClick = { adding = true },
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                kind = ButtonKind.SOFT,
                height = 58.dp,
            ) {
                Icon(painterResource(R.drawable.ic_add), null)
                Spacer(Modifier.width(10.dp))
                Text(stringResource(R.string.day_add_period))
            }
        },
        // The background (and its picture) comes from ThemedBackground behind it.
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp),
        ) {
            item { DaySummary(day, clock.startHour) }
            item {
                SectionTitle(stringResource(R.string.day_changes))
                Note(stringResource(R.string.day_edit_hint), Modifier.padding(bottom = 8.dp))
            }
            if (stateAtStart != BraceState.PAUSED) {
                item {
                    ChangeRow(
                        time = Format.clock(context, day.start),
                        title = stringResource(
                            if (stateAtStart == BraceState.ON) R.string.day_continues_on else R.string.day_continues_off,
                        ),
                        state = stateAtStart,
                        onClick = null,
                    )
                }
            }
            if (events.isEmpty() && stateAtStart == BraceState.PAUSED) {
                item {
                    Text(
                        stringResource(R.string.day_no_changes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(4.dp),
                    )
                }
            }
            items(events, key = { it.id }) { event ->
                ChangeRow(
                    time = Format.clock(context, event.at),
                    title = stringResource(
                        when (event.state) {
                            BraceState.ON -> R.string.day_event_on
                            BraceState.OFF -> R.string.day_event_off
                            BraceState.PAUSED -> R.string.day_event_paused
                        },
                    ),
                    state = event.state,
                    onClick = { editing = event },
                )
            }
        }
    }

    editing?.let { event ->
        EditChangeDialog(
            event = event,
            clock = clock,
            onDismiss = { editing = null },
            onMove = { newAt -> onMoveEvent(event.id, newAt).also { if (it == null) editing = null } },
            onDelete = {
                onDeleteEvent(event.id)
                editing = null
            },
        )
    }
    if (adding) {
        AddPeriodDialog(
            day = day,
            clock = clock,
            isToday = isToday,
            onDismiss = { adding = false },
            onSave = { from, to, state -> onPaint(from, to, state).also { if (it == null) adding = false } },
        )
    }
}

@Composable
private fun DaySummary(day: DayStats, startHour: Int) {
    val colors = LocalStatusColors.current
    ThemedCard(Modifier.padding(top = 8.dp).fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Text(
                stringResource(R.string.day_worn_of_goal, durationText(day.wornMs), durationText(day.adjustedGoalMs)),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(2.dp))
            val (label, color) = when {
                !day.isTracked -> stringResource(R.string.state_not_tracked) to MaterialTheme.colorScheme.onSurfaceVariant
                day.goalMet -> stringResource(R.string.day_goal_met) to colors.on
                !day.isComplete -> stringResource(R.string.day_in_progress) to MaterialTheme.colorScheme.onSurfaceVariant
                else -> stringResource(R.string.day_goal_missed) to colors.off
            }
            Text(label, style = MaterialTheme.typography.titleSmall, color = color)
            Spacer(Modifier.height(14.dp))
            DayTimelineBar(day, startHour, showNow = !day.isComplete)
            Spacer(Modifier.height(10.dp))
            Legend()
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SummaryValue(stringResource(R.string.legend_on), durationText(day.wornMs))
                SummaryValue(stringResource(R.string.legend_off), durationText(day.offMs))
                if (day.pausedMs >= MINUTE_MS) SummaryValue(stringResource(R.string.legend_paused), durationText(day.pausedMs))
            }
        }
    }
}

@Composable
private fun SummaryValue(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun ChangeRow(time: String, title: String, state: BraceState, onClick: (() -> Unit)?) {
    val content: @Composable () -> Unit = {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(time, style = MaterialTheme.typography.titleMedium, modifier = Modifier.width(80.dp))
            StatusDot(state)
            Spacer(Modifier.width(10.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            if (onClick != null) Icon(painterResource(R.drawable.ic_edit), contentDescription = null)
        }
    }
    val modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 8.dp)
    if (onClick != null) {
        ThemedCard(modifier, small = true, onClick = onClick) { content() }
    } else {
        ThemedCard(modifier, small = true, color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = cardAlpha(LocalDarkTheme.current))) { content() }
    }
}

@Composable
private fun EditChangeDialog(
    event: BraceEvent,
    clock: DayClock,
    onDismiss: () -> Unit,
    onMove: (Long) -> EditError?,
    onDelete: () -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    var picking by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    ThemedDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.day_edit_change)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemedButton(
                    onClick = { picking = true },
                    modifier = Modifier.fillMaxWidth(),
                    kind = ButtonKind.SOFT,
                    height = 48.dp,
                    decor = false,
                ) {
                    Icon(painterResource(R.drawable.ic_clock), null)
                    Spacer(Modifier.width(8.dp))
                    Text(Format.moment(context, event.at))
                }
                ThemedButton(
                    onClick = { confirmDelete = true },
                    modifier = Modifier.fillMaxWidth(),
                    kind = ButtonKind.ACCENT,
                    height = 48.dp,
                    decor = false,
                ) {
                    Icon(painterResource(R.drawable.ic_delete), null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_delete))
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_done)) } },
    )

    if (picking) {
        val local = Instant.ofEpochMilli(event.at).atZone(ZoneId.systemDefault()).toLocalTime()
        TimePickerDialog(
            title = stringResource(R.string.day_edit_change),
            initial = LocalTime.of(local.hour, local.minute),
            is24Hour = DateFormat.is24HourFormat(context),
            onDismiss = { picking = false },
            onConfirm = { time ->
                picking = false
                val newAt = clock.nearestOccurrence(event.at, time)
                error = when (val e = onMove(newAt)) {
                    null -> null
                    EditError.InFuture -> resources.getString(R.string.forgot_error_future)
                    is EditError.OutOfOrder -> resources.getString(
                        R.string.day_error_order,
                        e.after?.let { Format.moment(context, it) } ?: "–",
                        e.before?.let { Format.moment(context, it) } ?: "–",
                    )
                    else -> null
                }
            },
        )
    }
    if (confirmDelete) {
        ThemedDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.day_delete_change_q)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
private fun AddPeriodDialog(
    day: DayStats,
    clock: DayClock,
    isToday: Boolean,
    onDismiss: () -> Unit,
    onSave: (Long, Long?, BraceState) -> EditError?,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val zone = ZoneId.systemDefault()
    val now = System.currentTimeMillis()
    val defaultFrom = (if (isToday) now - 60 * MINUTE_MS else day.start + 18 * 60 * MINUTE_MS).coerceIn(day.start, day.end - MINUTE_MS)
    var state by rememberSaveable { mutableStateOf(BraceState.OFF) }
    var from by rememberSaveable { mutableLongStateOf(defaultFrom) }
    var to by rememberSaveable { mutableLongStateOf((defaultFrom + 60 * MINUTE_MS).coerceAtMost(if (isToday) now else day.end)) }
    var untilNow by rememberSaveable { mutableStateOf(false) }
    var picking by rememberSaveable { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    ThemedDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.period_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.period_hint), style = MaterialTheme.typography.bodyMedium)
                val statusColors = LocalStatusColors.current
                Column(Modifier.selectableGroup()) {
                    listOf(
                        BraceState.OFF to R.string.legend_off,
                        BraceState.ON to R.string.legend_on,
                        BraceState.PAUSED to R.string.legend_paused,
                    ).forEach { (option, label) ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .selectable(selected = state == option, onClick = { state = option }, role = Role.RadioButton)
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = state == option, onClick = null, modifier = Modifier.padding(8.dp))
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .background(statusColors.of(option), CircleShape),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(stringResource(label), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                TimeRow(stringResource(R.string.period_from), Format.moment(context, from)) { picking = 0 }
                if (!untilNow) TimeRow(stringResource(R.string.period_to), Format.moment(context, to)) { picking = 1 }
                if (isToday) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.period_until_now), modifier = Modifier.weight(1f))
                        Switch(checked = untilNow, onCheckedChange = { untilNow = it })
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val end = if (untilNow) null else to
                error = when (onSave(from, end, state)) {
                    null -> null
                    EditError.EmptyRange -> resources.getString(R.string.period_error_range)
                    EditError.InFuture -> resources.getString(R.string.period_error_future)
                    else -> null
                }
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )

    picking?.let { which ->
        val current = if (which == 0) from else to
        val local = Instant.ofEpochMilli(current).atZone(zone).toLocalTime()
        TimePickerDialog(
            title = stringResource(if (which == 0) R.string.period_from else R.string.period_to),
            initial = LocalTime.of(local.hour, local.minute),
            is24Hour = DateFormat.is24HourFormat(context),
            onDismiss = { picking = null },
            onConfirm = { time ->
                picking = null
                error = null
                if (which == 0) {
                    from = clock.instantInDay(day.date, time)
                    if (to <= from) to = from + 60 * MINUTE_MS
                } else {
                    to = clock.nextOccurrence(from, time)
                }
            },
        )
    }
}

@Composable
private fun TimeRow(label: String, value: String, onClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.width(56.dp))
        ThemedButton(onClick = onClick, modifier = Modifier.weight(1f), kind = ButtonKind.SOFT, height = 48.dp, decor = false) {
            Icon(painterResource(R.drawable.ic_clock), null)
            Spacer(Modifier.width(8.dp))
            Text(value)
        }
    }
}
