package app.clubfootsteps.system

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.clubfootsteps.app
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.MINUTE_MS
import app.clubfootsteps.domain.SAME_DEADLINE_MS
import app.clubfootsteps.domain.SECOND_MS
import app.clubfootsteps.widget.BraceWidget
import kotlin.math.abs

/** Buttons in notifications and the widget. */
object Actions {
    const val PUT_ON = "app.clubfootsteps.action.PUT_ON"
    const val TAKE_OFF = "app.clubfootsteps.action.TAKE_OFF"

    fun putOnIntent(context: Context): PendingIntent = intent(context, PUT_ON, 10)
    fun takeOffIntent(context: Context): PendingIntent = intent(context, TAKE_OFF, 11)

    private fun intent(context: Context, action: String, code: Int): PendingIntent = PendingIntent.getBroadcast(
        context,
        code,
        Intent(context, ActionReceiver::class.java).setAction(action),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
}

class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val repository = context.app.repository
        when (intent.action) {
            Actions.PUT_ON -> {
                Notifications.cancelAlert(context)
                repository.switchTo(BraceState.ON)
            }
            Actions.TAKE_OFF -> repository.switchTo(BraceState.OFF)
        }
        SystemSync.refresh(context)
        BraceWidget.finishAfterUpdate(goAsync())
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val kind = intent.getIntExtra(Alarms.EXTRA_KIND, 0)
        val target = intent.getLongExtra(Alarms.EXTRA_TARGET, 0L)
        val app = context.app
        val status = app.repository.status()
        val settings = app.settings.value
        val deadline = status.offDeadline
        // Only alert if the braces are still off and the deadline hasn't moved since scheduling.
        if (status.state == BraceState.OFF && deadline != null && abs(deadline - target) < SAME_DEADLINE_MS) {
            val breakStart = status.since ?: status.now
            val fresh = !Alarms.wasAlerted(context, kind, breakStart, deadline)
            // An alert counts as given only once it was shown (notifications may be turned off).
            when (kind) {
                Alarms.KIND_REMINDER -> if (fresh && settings.reminderMinutes > 0 && deadline > status.now) {
                    val minutesLeft = ((deadline - status.now + MINUTE_MS / 2) / MINUTE_MS).toInt().coerceAtLeast(1)
                    if (Notifications.showReminder(context, deadline, minutesLeft)) {
                        Alarms.markAlerted(context, kind, breakStart, deadline)
                    }
                }
                // "Time's up" only once the break is over. An alarm that came early (the clock was
                // changed) is planned again by the refresh below.
                Alarms.KIND_LIMIT -> if (fresh && settings.notifyAtLimit && deadline - status.now <= 30 * SECOND_MS) {
                    if (Notifications.showLimit(context, deadline)) Alarms.markAlerted(context, kind, breakStart, deadline)
                }
            }
        }
        SystemSync.refresh(context)
        BraceWidget.finishAfterUpdate(goAsync())
    }
}

/** Reboot, app update, clock or time-zone change, exact-alarm permission change, notifications turned on or off. */
class SystemEventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            ACTION_EXACT_ALARM_PERMISSION_CHANGED,
            ACTION_APP_BLOCK_STATE_CHANGED,
            ACTION_CHANNEL_BLOCK_STATE_CHANGED,
            -> {
                SystemSync.refresh(context)
                BraceWidget.finishAfterUpdate(goAsync())
            }
        }
    }

    private companion object {
        // AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED (API 31)
        const val ACTION_EXACT_ALARM_PERMISSION_CHANGED = "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"

        // NotificationManager.ACTION_APP_BLOCK_STATE_CHANGED and ACTION_NOTIFICATION_CHANNEL_BLOCK_STATE_CHANGED
        // (API 28): an alert that could not be shown is planned again once notifications are back on.
        const val ACTION_APP_BLOCK_STATE_CHANGED = "android.app.action.APP_BLOCK_STATE_CHANGED"
        const val ACTION_CHANNEL_BLOCK_STATE_CHANGED = "android.app.action.NOTIFICATION_CHANNEL_BLOCK_STATE_CHANGED"
    }
}
