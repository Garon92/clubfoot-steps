package app.clubfootsteps.system

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import app.clubfootsteps.MainActivity
import app.clubfootsteps.R
import app.clubfootsteps.data.AppSettings
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.LiveStatus
import app.clubfootsteps.util.Format

object Notifications {
    private const val CHANNEL_REMINDERS = "reminders"
    private const val CHANNEL_STATUS = "status"
    private const val ID_STATUS = 1
    private const val ID_ALERT = 2

    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_REMINDERS,
                context.getString(R.string.notif_channel_reminders),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply { description = context.getString(R.string.notif_channel_reminders_desc) },
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_STATUS,
                context.getString(R.string.notif_channel_status),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = context.getString(R.string.notif_channel_status_desc)
                setShowBadge(false)
            },
        )
    }

    fun canPost(context: Context): Boolean {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun showReminder(context: Context, deadline: Long, minutesLeft: Int) {
        val builder = base(context, CHANNEL_REMINDERS)
            .setContentTitle(context.getString(R.string.notif_reminder_title, minutesLeft))
            .setContentText(context.getString(R.string.notif_reminder_text, Format.clock(context, deadline)))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .addAction(0, context.getString(R.string.notif_action_put_on), Actions.putOnIntent(context))
        post(context, ID_ALERT, builder)
    }

    /** [endsAt] is set when the alert comes before the break actually ends. */
    fun showLimit(context: Context, endsAt: Long? = null) {
        val text = if (endsAt != null) {
            context.getString(R.string.notif_limit_text_soon, Format.clock(context, endsAt))
        } else {
            context.getString(R.string.notif_limit_text)
        }
        val builder = base(context, CHANNEL_REMINDERS)
            .setContentTitle(context.getString(R.string.notif_limit_title))
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .addAction(0, context.getString(R.string.notif_action_put_on), Actions.putOnIntent(context))
        post(context, ID_ALERT, builder)
    }

    fun cancelAlert(context: Context) {
        NotificationManagerCompat.from(context).cancel(ID_ALERT)
    }

    /** Ongoing countdown while the braces are off; removed otherwise. */
    fun updateStatus(context: Context, status: LiveStatus, settings: AppSettings) {
        val deadline = status.offDeadline
        if (!settings.ongoingNotification || status.state != BraceState.OFF || deadline == null) {
            NotificationManagerCompat.from(context).cancel(ID_STATUS)
            return
        }
        val since = status.since?.let { Format.moment(context, it, status.now) } ?: ""
        val text = if (status.isOverLimit) {
            context.getString(R.string.notif_status_over, Format.clock(context, deadline))
        } else {
            context.getString(R.string.notif_status_text, Format.clock(context, deadline))
        }
        val builder = base(context, CHANNEL_STATUS)
            .setContentTitle(context.getString(R.string.notif_status_title, since))
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setWhen(deadline)
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .addAction(0, context.getString(R.string.notif_action_put_on), Actions.putOnIntent(context))
        post(context, ID_STATUS, builder)
    }

    private fun base(context: Context, channel: String) = NotificationCompat.Builder(context, channel)
        .setSmallIcon(R.drawable.ic_stat_steps)
        .setColor(ContextCompat.getColor(context, R.color.brand))
        .setContentIntent(openAppIntent(context))
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

    fun openAppIntent(context: Context): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    @SuppressLint("MissingPermission") // checked in canPost()
    private fun post(context: Context, id: Int, builder: NotificationCompat.Builder) {
        if (!canPost(context)) return
        runCatching { NotificationManagerCompat.from(context).notify(id, builder.build()) }
    }
}
