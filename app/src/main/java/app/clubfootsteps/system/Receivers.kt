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
            val fresh = !Alarms.wasAlerted(context, kind, deadline)
            when (kind) {
                Alarms.KIND_REMINDER -> if (fresh && settings.reminderMinutes > 0 && deadline > status.now) {
                    val minutesLeft = ((deadline - status.now + MINUTE_MS / 2) / MINUTE_MS).toInt().coerceAtLeast(1)
                    Notifications.showReminder(context, deadline, minutesLeft)
                    Alarms.markAlerted(context, kind, deadline)
                }
                Alarms.KIND_LIMIT -> if (fresh && settings.notifyAtLimit) {
                    // Without exact alarms this may come a few minutes early: then say when the break ends.
                    val early = deadline - status.now > 30 * SECOND_MS
                    Notifications.showLimit(context, deadline, early)
                    Alarms.markAlerted(context, kind, deadline)
                }
            }
        }
        SystemSync.refresh(context)
    }
}

/** Reboot, app update, clock or time-zone change, exact-alarm permission change. */
class SystemEventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            ACTION_EXACT_ALARM_PERMISSION_CHANGED,
            -> SystemSync.refresh(context)
        }
    }

    private companion object {
        // AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED (API 31)
        const val ACTION_EXACT_ALARM_PERMISSION_CHANGED = "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
    }
}
