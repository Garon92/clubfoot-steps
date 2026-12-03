package app.clubfootsteps.system

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.edit
import app.clubfootsteps.data.AppSettings
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.LiveStatus
import app.clubfootsteps.domain.MINUTE_MS
import app.clubfootsteps.domain.SECOND_MS
import app.clubfootsteps.domain.alertMoment
import kotlin.math.abs

/**
 * Three alarms at most: a reminder before the break ends, one when it ends, and a silent
 * refresh (goal reached, next day) that keeps the widget, tile and notification current.
 *
 * With the "Alarms & reminders" permission the alerts are exact. Without it, Android would
 * deliver a plain inexact alarm up to 75 % of its lead time late, so each alert gets a
 * ten-minute window around its moment instead, plus a backup that may also fire in Doze.
 * Whichever comes first alerts; [wasAlerted] keeps the other one quiet. An early limit alert
 * says when the break ends instead of claiming it is over.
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
    private const val SAME_DEADLINE_MS = 2 * MINUTE_MS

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
        if (status.state == BraceState.OFF && deadline != null) {
            // A moment missed while the phone was off is delivered now (see alertMoment).
            val breakStart = status.since ?: now
            if (settings.reminderMinutes > 0 && deadline > now && !wasAlerted(context, KIND_REMINDER, deadline)) {
                alertMoment(deadline - settings.reminderMinutes * MINUTE_MS, now, breakStart)
                    ?.let { set(context, manager, KIND_REMINDER, it, deadline) }
            }
            if (settings.notifyAtLimit && !wasAlerted(context, KIND_LIMIT, deadline)) {
                alertMoment(deadline, now, breakStart)?.let { set(context, manager, KIND_LIMIT, it, deadline) }
            }
        }

        val refreshAt = listOfNotNull(status.today.end, status.goalEta, deadline?.takeIf { it > now }).minOrNull()
        if (refreshAt != null) set(context, manager, KIND_REFRESH, refreshAt + SECOND_MS, 0L)
    }

    /** True once the alert of [kind] has been shown for (about) this [deadline]. */
    fun wasAlerted(context: Context, kind: Int, deadline: Long): Boolean {
        val alerted = prefs(context).getLong(KEY_ALERTED + kind, 0L)
        return alerted != 0L && abs(alerted - deadline) < SAME_DEADLINE_MS
    }

    fun markAlerted(context: Context, kind: Int, deadline: Long) {
        prefs(context).edit { putLong(KEY_ALERTED + kind, deadline) }
    }

    private const val KEY_ALERTED = "alerted_"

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
        if (kind == KIND_REFRESH) {
            // Being a few minutes late is harmless here, being early would only repeat it.
            manager.setWindow(AlarmManager.RTC_WAKEUP, at, WINDOW_MS, pending)
            return
        }
        val start = maxOf(at - WINDOW_MS / 2, System.currentTimeMillis())
        manager.setWindow(AlarmManager.RTC_WAKEUP, start, WINDOW_MS, pending)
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
