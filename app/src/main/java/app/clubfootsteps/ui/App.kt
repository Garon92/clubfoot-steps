package app.clubfootsteps.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.clubfootsteps.ClubfootApplication
import app.clubfootsteps.R
import app.clubfootsteps.data.AppSettings
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.EditError
import app.clubfootsteps.domain.SwitchResult
import app.clubfootsteps.domain.Tracker
import app.clubfootsteps.domain.eventOrder
import app.clubfootsteps.report.Exports
import app.clubfootsteps.system.Alarms
import app.clubfootsteps.system.Notifications
import app.clubfootsteps.ui.components.rememberNow
import app.clubfootsteps.ui.history.DayDetailScreen
import app.clubfootsteps.ui.history.HistoryScreen
import app.clubfootsteps.ui.onboarding.OnboardingScreen
import app.clubfootsteps.ui.settings.SettingsScreen
import app.clubfootsteps.ui.theme.ClubfootTheme
import app.clubfootsteps.ui.theme.ThemedBackground
import app.clubfootsteps.ui.today.TodayScreen
import app.clubfootsteps.util.Format
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun ClubfootRoot(app: ClubfootApplication) {
    val settings by app.settings.flow.collectAsStateWithLifecycle()
    ClubfootTheme(settings.theme, settings.palette) {
        ThemedBackground(Modifier.fillMaxSize()) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
                if (settings.onboardingDone) {
                    MainScreen(app, settings)
                } else {
                    Onboarding(app)
                }
            }
        }
    }
}

@Composable
private fun Onboarding(app: ClubfootApplication) {
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    OnboardingScreen(clock = app.repository.clock()) { result ->
        val now = System.currentTimeMillis()
        val clock = app.repository.clock()
        // The goal applies from the first tracked day on.
        app.repository.setGoal(result.goalMinutes, clock.dayOf(minOf(result.since, now)))
        app.repository.switchSince(result.state, minOf(result.since, now))
        app.settings.update { it.copy(childName = result.childName, onboardingDone = true) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

private enum class Tab(val label: Int, val icon: Int) {
    TODAY(R.string.nav_today, R.drawable.ic_today),
    HISTORY(R.string.nav_history, R.drawable.ic_history),
    SETTINGS(R.string.nav_settings, R.drawable.ic_settings),
}

@Composable
private fun MainScreen(app: ClubfootApplication, settings: AppSettings) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val data by app.repository.data.collectAsStateWithLifecycle()
    val now by rememberNow()

    var tab by rememberSaveable { mutableStateOf(Tab.TODAY) }
    var openDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var historyTick by remember { mutableIntStateOf(0) }

    val clock = remember(settings.dayStartHour) { app.repository.clock(settings.dayStartHour) }
    val tracker = remember(data, clock) { Tracker(data.events, data.goals, clock) }
    val status = remember(tracker, now) { tracker.liveStatus(now) }
    val today = status.today.date
    // History is heavier; refresh it when data changes or the minute changes.
    val minute = now / 60_000
    val history = remember(tracker, minute, historyTick) { tracker.history(now) }

    fun message(text: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(text, duration = SnackbarDuration.Short)
        }
    }

    fun switchTo(target: BraceState) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        when (val result = app.repository.switchTo(target)) {
            is SwitchResult.Added -> scope.launch {
                snackbar.currentSnackbarData?.dismiss()
                val time = Format.clock(context, result.event.at)
                val text = when (target) {
                    BraceState.ON -> resources.getString(R.string.snack_put_on, time)
                    BraceState.OFF -> resources.getString(R.string.snack_taken_off, time)
                    BraceState.PAUSED -> resources.getString(R.string.snack_paused)
                }
                // Undo is the only quick way back from a mistaken tap, so it stays a little longer.
                val answer = snackbar.showSnackbar(
                    text,
                    actionLabel = resources.getString(R.string.action_undo),
                    duration = SnackbarDuration.Long,
                )
                if (answer == SnackbarResult.ActionPerformed) app.repository.undoSwitch(result.event.id)
            }
            SwitchResult.NoChange -> Unit
        }
    }

    // Once, after notifications are allowed: explain why exact alarms help (Android 12+).
    var askExact by remember { mutableStateOf(false) }
    LifecycleResumeEffect(settings.exactAlarmAsked, settings.reminderMinutes, settings.notifyAtLimit) {
        askExact = !settings.exactAlarmAsked &&
            (settings.reminderMinutes > 0 || settings.notifyAtLimit) &&
            Notifications.canPost(context) &&
            !Alarms.canScheduleExact(context)
        onPauseOrDispose { }
    }
    if (askExact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        ExactAlarmDialog(
            onAllow = {
                app.settings.update { it.copy(exactAlarmAsked = true) }
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:${context.packageName}".toUri()),
                    )
                }
            },
            onDismiss = { app.settings.update { it.copy(exactAlarmAsked = true) } },
        )
    }

    BackHandler(enabled = openDay != null) { openDay = null }
    BackHandler(enabled = openDay == null && tab != Tab.TODAY) { tab = Tab.TODAY }

    val detailDay = openDay?.let { LocalDate.ofEpochDay(it) }
    if (detailDay != null) {
        DayDetailScreen(
            day = tracker.dayStats(detailDay, now),
            timeline = tracker.timeline,
            clock = clock,
            isToday = detailDay == today,
            onBack = { openDay = null },
            onMoveEvent = { id, at -> app.repository.moveEvent(id, at) },
            onDeleteEvent = { id -> app.repository.deleteEvent(id) },
            onPaint = { from, to, state -> app.repository.paint(from, to, state) },
        )
    } else {
        Tabs(
            tab = tab,
            onTab = {
                tab = it
                if (it == Tab.HISTORY) historyTick++
            },
            snackbar = snackbar,
        ) { modifier ->
            when (tab) {
                Tab.TODAY -> TodayScreen(
                    status = status,
                    childName = settings.childName,
                    goalMinutes = tracker.goalMinutesFor(today),
                    clock = clock,
                    onSwitch = ::switchTo,
                    onSwitchSince = { target, at -> app.repository.switchSince(target, at) },
                    onMoveSince = { at ->
                        val last = data.events.maxWithOrNull(eventOrder)
                        if (last == null) EditError.NotFound else app.repository.moveEvent(last.id, at)
                    },
                    onPause = {
                        app.repository.switchTo(BraceState.PAUSED)
                        message(resources.getString(R.string.snack_paused))
                    },
                    onOpenToday = { openDay = today.toEpochDay() },
                    modifier = modifier,
                )
                Tab.HISTORY -> HistoryScreen(
                    days = history,
                    today = today,
                    startHour = clock.startHour,
                    onOpenDay = { openDay = it.toEpochDay() },
                    onCreateReport = { count ->
                        val file = Exports.pdf(context, tracker, settings, count, System.currentTimeMillis())
                        Exports.share(context, file, "application/pdf", resources.getString(R.string.report_share))
                    },
                    modifier = modifier,
                )
                Tab.SETTINGS -> SettingsScreen(
                    app = app,
                    settings = settings,
                    goalMinutes = tracker.goalMinutesFor(today),
                    showMessage = ::message,
                    modifier = modifier,
                )
            }
        }
    }
}

@Composable
private fun Tabs(
    tab: Tab,
    onTab: (Tab) -> Unit,
    snackbar: SnackbarHostState,
    content: @Composable (Modifier) -> Unit,
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { onTab(item) },
                        icon = { Icon(painterResource(item.icon), contentDescription = null) },
                        label = { Text(stringResource(item.label)) },
                    )
                }
            }
        },
        // The background (and its picture) comes from ThemedBackground behind it.
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) { padding ->
        content(Modifier.padding(bottom = padding.calculateBottomPadding()))
    }
}

@Composable
private fun ExactAlarmDialog(onAllow: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painterResource(R.drawable.ic_alarm), contentDescription = null) },
        title = { Text(stringResource(R.string.exact_prompt_title)) },
        text = { Text(stringResource(R.string.exact_prompt_text)) },
        confirmButton = { TextButton(onClick = onAllow) { Text(stringResource(R.string.settings_allow)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_not_now)) } },
    )
}
