package app.clubfootsteps.system

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.edit
import app.clubfootsteps.data.AppSettings
import app.clubfootsteps.domain.AlertMark
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.LiveStatus
import app.clubfootsteps.domain.MINUTE_MS
import app.clubfootsteps.domain.SECOND_MS
import app.clubfootsteps.domain.alertMoment
import app.clubfootsteps.domain.inexactWindowStart

/**
 * Three alarms at most: a reminder before the break ends, one when it ends, and a silent
 * refresh (goal reached, next day, the widget's morning) that keeps the widget, tile and
 * notification current.
 *
 * With the "Alarms & reminders" permission the alerts are exact. Without it, Android would
 * deliver a plain inexact alarm up to 75 % of its lead time late, so each alert gets a
 * ten-minute window instead, plus a backup that may also fire in Doze. Whichever comes first
 * alerts; [wasAlerted] keeps the other one quiet. A reminder's window opens a few minutes early
 * (it says how many minutes are left); the limit alert's opens when the break ends, so "time's
 * up" never comes early.
 *
 * Alerts are planned only while Android lets the app show them ([Notifications.canAlert]), and
 * one counts as given only once it was shown: an alert that could not be shown comes as soon as
 * notifications are allowed again, if the break still needs it.
 */
object Alarms {
    const val KIND_REMINDER = 1
    const val KIND_LIMIT = 2
    const val KIND_REFRESH = 3
    const val EXTRA_KIND = "kind"
    const val EXTRA_TARGET = "target"
    private const val ACTION = "app.clubfootsteps.ALARM_"
    private const val BACKUP = 100
    private const val WINDOW_MS = 10 * MINUTE_MS

    fun canScheduleExact(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    fun reschedule(context: Context, status: LiveStatus, settings: AppSettings) {
        val manager = context.getSystemService(AlarmManager::class.java)
        listOf(KIND_REMINDER, KIND_LIMIT, KIND_REFRESH).forEach {
            cancel(context, manager, it)
            cancel(context, manager, it + BACKUP)
        }

        val now = status.now
        val deadline = status.offDeadline
        if (status.state == BraceState.OFF && deadline != null && Notifications.canAlert(context)) {
            // A moment missed while the phone was off is delivered now (see alertMoment).
            val breakStart = status.since ?: now
            if (settings.reminderMinutes > 0 && deadline > now &&
                !wasAlerted(context, KIND_REMINDER, breakStart, deadline)
            ) {
                alertMoment(deadline - settings.reminderMinutes * MINUTE_MS, now, breakStart)
                    ?.let { set(context, manager, KIND_REMINDER, it, deadline) }
            }
            if (settings.notifyAtLimit && !wasAlerted(context, KIND_LIMIT, breakStart, deadline)) {
                alertMoment(deadline, now, breakStart)?.let { set(context, manager, KIND_LIMIT, it, deadline) }
            }
        }

        val refreshAt = listOfNotNull(
            status.today.end,
            status.goalEta,
            deadline?.takeIf { it > now },
            status.restUntil?.takeIf { it > now },
        ).minOrNull()
        if (refreshAt != null) set(context, manager, KIND_REFRESH, refreshAt + SECOND_MS, 0L)
    }

    /** True once the alert of [kind] has been shown for this break and (about) this [deadline]. */
    fun wasAlerted(context: Context, kind: Int, breakStart: Long, deadline: Long): Boolean {
        val prefs = prefs(context)
        val alertedFor = prefs.getLong(KEY_DEADLINE + kind, 0L)
        if (alertedFor == 0L) return false
        return AlertMark(prefs.getLong(KEY_BREAK + kind, 0L), alertedFor).covers(breakStart, deadline)
    }

    /** Call only after the alert was shown. */
    fun markAlerted(context: Context, kind: Int, breakStart: Long, deadline: Long) {
        prefs(context).edit {
            putLong(KEY_BREAK + kind, breakStart)
            putLong(KEY_DEADLINE + kind, deadline)
        }
    }

    private const val KEY_DEADLINE = "alerted_"
    private const val KEY_BREAK = "alerted_break_"

    private fun prefs(context: Context) = context.getSharedPreferences("alarms", Context.MODE_PRIVATE)

    private fun intent(context: Context, code: Int, kind: Int, target: Long, flags: Int): PendingIntent? =
        PendingIntent.getBroadcast(
            context,
            code,
            Intent(context, AlarmReceiver::class.java)
                .setAction(ACTION + code)
                .putExtra(EXTRA_KIND, kind)
                .putExtra(EXTRA_TARGET, target),
            flags or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun set(context: Context, manager: AlarmManager, kind: Int, at: Long, target: Long) {
        val pending = intent(context, kind, kind, target, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        if (canScheduleExact(context)) {
            try {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                return
            } catch (_: SecurityException) {
                // Permission revoked in the meantime: fall through to the inexact path.
            }
        }
        // A refresh a few minutes late is harmless, an early one would only have to come again.
        val start = inexactWindowStart(at, System.currentTimeMillis(), WINDOW_MS, mayComeEarly = kind == KIND_REMINDER)
        manager.setWindow(AlarmManager.RTC_WAKEUP, start, WINDOW_MS, pending)
        if (kind == KIND_REFRESH) return
        // Not before [at] either: Android delivers inexact alarms at their time or later.
        intent(context, kind + BACKUP, kind, target, PendingIntent.FLAG_UPDATE_CURRENT)?.let {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, it)
        }
    }

    private fun cancel(context: Context, manager: AlarmManager, code: Int) {
        intent(context, code, 0, 0L, PendingIntent.FLAG_NO_CREATE)?.let {
            manager.cancel(it)
            it.cancel()
        }
    }
}
