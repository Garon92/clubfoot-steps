package app.clubfootsteps.ui.today

import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.clubfootsteps.R
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.DayClock
import app.clubfootsteps.domain.EditError
import app.clubfootsteps.domain.LiveStatus
import app.clubfootsteps.domain.MINUTE_MS
import app.clubfootsteps.ui.components.ButtonKind
import app.clubfootsteps.ui.components.DayTimelineBar
import app.clubfootsteps.ui.components.Legend
import app.clubfootsteps.ui.components.ProgressRing
import app.clubfootsteps.ui.components.Stat
import app.clubfootsteps.ui.components.StatTileRow
import app.clubfootsteps.ui.components.StatusDot
import app.clubfootsteps.ui.components.Tag
import app.clubfootsteps.ui.components.ThemedButton
import app.clubfootsteps.ui.components.ThemedCard
import app.clubfootsteps.ui.components.ThemedDialog
import app.clubfootsteps.ui.components.TimePickerDialog
import app.clubfootsteps.ui.components.cardColor
import app.clubfootsteps.ui.components.durationText
import app.clubfootsteps.ui.components.fontsOf
import app.clubfootsteps.ui.components.frameInk
import app.clubfootsteps.ui.components.tagReach
import app.clubfootsteps.ui.components.tagReachBelow
import app.clubfootsteps.ui.theme.LocalLook
import app.clubfootsteps.ui.theme.LocalSkin
import app.clubfootsteps.ui.theme.LocalStatusColors
import app.clubfootsteps.ui.theme.plate
import app.clubfootsteps.ui.theme.plateFactor
import app.clubfootsteps.util.Format
import java.time.Instant
import java.time.LocalTime

@Composable
fun TodayScreen(
    status: LiveStatus,
    childName: String,
    goalMinutes: Int,
    clock: DayClock,
    onSwitch: (BraceState) -> Unit,
    onSwitchSince: (BraceState, Long) -> Unit,
    onMoveSince: (Long) -> EditError?,
    onPause: () -> Unit,
    onOpenToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showForgot by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Header(childName, goalMinutes, status.state, onOpenToday, onPause)
        Spacer(Modifier.height(12.dp + tagReachBelow() + tagReach()))
        StatusPill(status)
        Spacer(Modifier.height(20.dp + tagReachBelow()))
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            // The ring sits on the theme's plate (a flower, the sun, a cookie), drawn bigger than the ring
            // so the ring fits inside it; the plate may reach a little past the screen's margins.
            val look = LocalLook.current
            val factor = look.plateFactor
            val ringSize = minOf(maxWidth * 0.8f, 300.dp, (maxWidth + 24.dp) / factor)
            val overhang = ringSize * (factor - 1f) / 2
            RingWithCountdown(
                status,
                Modifier
                    .padding(vertical = (overhang - 8.dp).coerceAtLeast(0.dp))
                    .size(ringSize)
                    .plate(look.plate, factor, cardColor(), LocalSkin.current, frameInk()),
            )
        }
        Spacer(Modifier.height(20.dp))
        TodayTiles(status)
        // Room for what sticks out of the theme's buttons: ears, a crown, bubbles, dripping honey.
        Spacer(Modifier.height(26.dp))
        MainButtons(status, onSwitch)
        if (status.state != BraceState.PAUSED && status.since != null) {
            Spacer(Modifier.height(22.dp))
            ThemedButton(
                onClick = { showForgot = true },
                kind = ButtonKind.ACCENT,
                height = 44.dp,
                decor = false,
            ) {
                Text(stringResource(R.string.action_forgot))
            }
        }
        Spacer(Modifier.height(16.dp))
        TodayCard(status, clock.startHour, onOpenToday)
        Spacer(Modifier.height(24.dp))
    }

    if (showForgot) {
        ForgotDialog(
            status = status,
            clock = clock,
            onDismiss = { showForgot = false },
            onConfirm = { target, at ->
                showForgot = false
                onSwitchSince(target, at)
            },
            onMoveSince = onMoveSince,
        )
    }
}

@Composable
private fun Header(
    childName: String,
    goalMinutes: Int,
    state: BraceState,
    onEditToday: () -> Unit,
    onPause: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp + tagReach()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f)) {
            Tag(padding = 18.dp) {
                Column {
                    Text(
                        text = childName.ifBlank { stringResource(R.string.app_name) },
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.today_goal_chip, durationText(goalMinutes * MINUTE_MS)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        val look = LocalLook.current
        IconButton(
            onClick = { menu = true },
            colors = IconButtonDefaults.iconButtonColors(containerColor = cardColor()),
            shape = look.badge,
        ) {
            Icon(
                painterResource(R.drawable.ic_more),
                contentDescription = stringResource(R.string.action_more),
                modifier = Modifier.offset(y = 40.dp * look.badgeDrop),
            )
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, shape = look.corners.tile) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_edit_today)) },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_edit), null) },
                    onClick = {
                        menu = false
                        onEditToday()
                    },
                )
                if (state != BraceState.PAUSED) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_pause)) },
                        leadingIcon = { Icon(painterResource(R.drawable.ic_pause), null) },
                        onClick = {
                            menu = false
                            onPause()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(status: LiveStatus) {
    val colors = LocalStatusColors.current
    val context = LocalContext.current
    val since = status.since?.let { Format.moment(context, it, status.now) }
    val (container, text) = when (status.state) {
        BraceState.ON -> colors.onContainer to (since?.let { stringResource(R.string.state_on_since, it) } ?: stringResource(R.string.brace_state_on))
        BraceState.OFF -> (if (status.isOverLimit) colors.overContainer else colors.offContainer) to
            (since?.let { stringResource(R.string.state_off_since, it) } ?: stringResource(R.string.brace_state_off))
        BraceState.PAUSED -> colors.pausedContainer to stringResource(R.string.state_paused)
    }
    Tag(color = container, padding = 16.dp) {
        Row(
            Modifier.padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusDot(status.state, status.isOverLimit)
            Spacer(Modifier.width(8.dp))
            Text(text, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun RingWithCountdown(status: LiveStatus, modifier: Modifier) {
    val colors = LocalStatusColors.current
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val deadline = status.offDeadline

    val label: String
    val value: String
    val caption: String
    val valueColor: Color
    when {
        status.state == BraceState.PAUSED -> {
            label = stringResource(R.string.today_paused_title)
            value = "–"
            caption = stringResource(R.string.today_paused_hint)
            valueColor = scheme.onSurfaceVariant
        }
        status.state == BraceState.OFF && status.isOverLimit -> {
            label = stringResource(R.string.today_over_limit)
            value = "+" + Format.hms(context, status.now - (deadline ?: status.now))
            caption = momentCaption(deadline ?: status.now, status.now, R.string.today_were_due, R.string.today_were_due_yesterday, -1)
            valueColor = colors.over
        }
        status.state == BraceState.OFF -> {
            label = stringResource(R.string.today_can_stay_off)
            value = Format.hms(context, status.offRemainingMs, roundUp = true)
            caption = momentCaption(deadline ?: status.now, status.now, R.string.today_put_on_by, R.string.today_put_on_by_tomorrow, 1)
            valueColor = scheme.secondary
        }
        status.goalReached -> {
            label = stringResource(R.string.today_goal_done)
            value = Format.hms(context, status.today.wornMs)
            caption = stringResource(R.string.today_tile_worn)
            valueColor = scheme.primary
        }
        else -> {
            label = stringResource(R.string.today_until_goal)
            value = Format.hms(context, status.wearRemainingMs, roundUp = true)
            caption = status.goalEta?.let { momentCaption(it, status.now, R.string.today_goal_at, R.string.today_goal_at_tomorrow, 1) } ?: ""
            valueColor = scheme.primary
        }
    }

    ProgressRing(
        progress = status.today.progress,
        color = colors.on,
        trackColor = colors.track,
        plateColor = scheme.surfaceContainerLow,
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 240.dp)
                .padding(horizontal = 24.dp),
        ) {
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            CountdownText(value, valueColor)
            Spacer(Modifier.height(4.dp))
            Text(
                caption,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * The big countdown. Its size comes from the value's shape ("0:00:00") written with the widest digit of
 * the app's language, so Persian or Bengali digits fit the ring as well, and the size does not change
 * with every second. Each digit gets a cell as wide as the widest one: the theme's font may not have digits
 * of one width, and the countdown would jiggle every second.
 */
@Composable
private fun CountdownText(value: String, color: Color) {
    // With the tightened letter spacing, Persian digits come out wider than measured and the last
    // one wraps to a hidden second line; digits other than 0–9 keep the font's own spacing.
    val style = MaterialTheme.typography.displayLarge.let { base ->
        if (value.any { it.isDigit() && it !in '0'..'9' }) base.copy(letterSpacing = 0.sp) else base
    }
    val locale = Format.locale(LocalContext.current)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val shape = value.map { if (it.isDigit()) '0' else it }.joinToString("")
    BoxWithConstraints {
        val width = constraints.maxWidth
        val bounded = constraints.hasBoundedWidth
        val (sized, cell) = remember(shape, style, locale, width, fontsOf(style)) {
            val digits = (0..9).map { String.format(locale, "%d", it) }
            val widest = digits.maxOf { digit -> measurer.measure(shape.replace("0", digit), style).size.width }
            val fontSize = if (bounded && widest > width) style.fontSize * (width / widest.toFloat()) else style.fontSize
            val sized = style.copy(fontSize = fontSize)
            sized to with(density) { digits.maxOf { measurer.measure(it, sized).size.width }.toDp() }
        }
        // Digits run left to right in every language.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(Modifier.clearAndSetSemantics { text = AnnotatedString(value) }) {
                for (char in value) {
                    if (char.isDigit()) {
                        Box(Modifier.width(cell), contentAlignment = Alignment.Center) {
                            Text(char.toString(), style = sized, color = color, maxLines = 1, softWrap = false)
                        }
                    } else {
                        Text(char.toString(), style = sized, color = color, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayTiles(status: LiveStatus) {
    val colors = LocalStatusColors.current
    val today = status.today
    val third = when {
        status.state == BraceState.OFF && !status.goalReached ->
            Stat(stringResource(R.string.today_tile_to_goal), durationText(status.wearRemainingMs), colors.on)
        status.state == BraceState.ON && !status.goalReached ->
            Stat(stringResource(R.string.today_tile_off_left), durationText(status.offRemainingMs.coerceAtLeast(0)), colors.off)
        else -> Stat(
            stringResource(R.string.today_tile_goal),
            durationText(today.adjustedGoalMs) + if (status.goalReached) " ✓" else "",
            colors.on,
        )
    }
    StatTileRow(
        listOf(
            Stat(stringResource(R.string.today_tile_worn), durationText(today.wornMs), colors.on),
            Stat(stringResource(R.string.today_tile_off), durationText(today.offMs), colors.off),
            third,
        ),
    )
}

@Composable
private fun MainButtons(status: LiveStatus, onSwitch: (BraceState) -> Unit) {
    val modifier = Modifier.fillMaxWidth()
    when (status.state) {
        BraceState.ON -> ThemedButton(onClick = { onSwitch(BraceState.OFF) }, modifier = modifier, kind = ButtonKind.OFF) {
            Text(stringResource(R.string.action_take_off))
        }
        BraceState.OFF, BraceState.PAUSED -> {
            ThemedButton(onClick = { onSwitch(BraceState.ON) }, modifier = modifier) {
                Text(stringResource(R.string.action_put_on))
            }
            if (status.state == BraceState.PAUSED) {
                Spacer(Modifier.height(24.dp))
                ThemedButton(onClick = { onSwitch(BraceState.OFF) }, modifier = modifier, kind = ButtonKind.SOFT, decor = false) {
                    Text(stringResource(R.string.action_start_off))
                }
            }
        }
    }
}

@Composable
private fun TodayCard(status: LiveStatus, startHour: Int, onOpen: () -> Unit) {
    ThemedCard(Modifier.fillMaxWidth(), onClick = onOpen) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.today_card_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null)
            }
            Spacer(Modifier.height(12.dp))
            DayTimelineBar(status.today, startHour, showNow = true)
            Spacer(Modifier.height(10.dp))
            Legend()
            if (status.today.isPartial) {
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(R.string.today_partial_note, durationText(status.today.adjustedGoalMs)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** "Forgot to switch?": pick when the real change happened. */
@Composable
private fun ForgotDialog(
    status: LiveStatus,
    clock: DayClock,
    onDismiss: () -> Unit,
    onConfirm: (BraceState, Long) -> Unit,
    onMoveSince: (Long) -> EditError?,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val since = status.since ?: return
    val current = status.state
    val target = if (current == BraceState.ON) BraceState.OFF else BraceState.ON
    val title = stringResource(
        if (target == BraceState.ON) R.string.forgot_title_put_on else R.string.forgot_title_take_off,
    )
    // "When did the current state start?" - used to correct a switch tapped too late.
    val fixTitle = stringResource(
        if (current == BraceState.ON) R.string.forgot_title_put_on else R.string.forgot_title_take_off,
    )
    var picking by rememberSaveable { mutableStateOf(false) }
    var fixing by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val now = status.now
    // Only moments after the current state began make sense for a forgotten switch.
    val options = listOf(5, 15, 30, 60).filter { now - it * MINUTE_MS > since }

    ThemedDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (minutes in options) {
                    val at = now - minutes * MINUTE_MS
                    val label = if (minutes == 60) {
                        stringResource(R.string.forgot_hour_ago)
                    } else {
                        stringResource(R.string.forgot_minutes_ago, minutes)
                    }
                    ThemedButton(
                        onClick = { onConfirm(target, at) },
                        modifier = Modifier.fillMaxWidth(),
                        kind = ButtonKind.SOFT,
                        height = 48.dp,
                        decor = false,
                    ) {
                        Text("$label · ${Format.clock(context, at)}")
                    }
                }
                ThemedButton(
                    onClick = {
                        error = null
                        picking = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    kind = ButtonKind.ACCENT,
                    height = 48.dp,
                    decor = false,
                ) {
                    Text(stringResource(R.string.forgot_pick_time))
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Text(
                    stringResource(
                        if (current == BraceState.ON) R.string.forgot_current_on else R.string.forgot_current_off,
                        Format.moment(context, since, now),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(
                    onClick = {
                        error = null
                        fixing = true
                    },
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                ) {
                    Text(stringResource(if (current == BraceState.ON) R.string.forgot_fix_put_on else R.string.forgot_fix_take_off))
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )

    if (picking) {
        val initial = Instant.ofEpochMilli(now - 10 * MINUTE_MS).atZone(clock.zone).toLocalTime()
        TimePickerDialog(
            title = title,
            initial = LocalTime.of(initial.hour, initial.minute),
            is24Hour = DateFormat.is24HourFormat(context),
            onDismiss = { picking = false },
            onConfirm = { time ->
                picking = false
                val at = clock.lastOccurrence(System.currentTimeMillis(), time)
                if (at <= since) {
                    error = resources.getString(R.string.forgot_error_before, Format.moment(context, since))
                } else {
                    onConfirm(target, at)
                }
            },
        )
    }
    if (fixing) {
        val initial = Instant.ofEpochMilli(since).atZone(clock.zone).toLocalTime()
        TimePickerDialog(
            title = fixTitle,
            initial = LocalTime.of(initial.hour, initial.minute),
            is24Hour = DateFormat.is24HourFormat(context),
            onDismiss = { fixing = false },
            onConfirm = { time ->
                fixing = false
                val at = clock.lastOccurrence(System.currentTimeMillis(), time)
                when (val e = onMoveSince(at)) {
                    null -> onDismiss()
                    EditError.InFuture -> error = resources.getString(R.string.forgot_error_future)
                    is EditError.OutOfOrder -> error = resources.getString(
                        R.string.day_error_order,
                        e.after?.let { Format.moment(context, it) } ?: "–",
                        e.before?.let { Format.moment(context, it) } ?: "–",
                    )
                    else -> Unit
                }
            },
        )
    }
}

/**
 * [today] with the clock time of a moment today, [nearDay] with the time of one [nearDayOffset] days
 * away (tomorrow or yesterday), so each language can say "tomorrow at 6:00" its own way. A moment
 * further away is rare and gets [today] with the date.
 */
@Composable
private fun momentCaption(at: Long, now: Long, @StringRes today: Int, @StringRes nearDay: Int, nearDayOffset: Long): String {
    val context = LocalContext.current
    return when (Format.daysBetween(now, at)) {
        0L -> stringResource(today, Format.clock(context, at))
        nearDayOffset -> stringResource(nearDay, Format.clock(context, at))
        else -> stringResource(today, Format.momentAhead(context, at, now))
    }
}
