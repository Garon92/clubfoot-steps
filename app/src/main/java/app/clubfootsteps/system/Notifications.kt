package app.clubfootsteps.system

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import app.clubfootsteps.MainActivity
import app.clubfootsteps.R
import app.clubfootsteps.app
import app.clubfootsteps.data.AppSettings
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.LiveStatus
import app.clubfootsteps.domain.alertStillHolds
import app.clubfootsteps.ui.theme.tonesOf
import app.clubfootsteps.util.Format

object Notifications {
    private const val CHANNEL_REMINDERS = "reminders"

    /**
     * The ongoing countdown. Its importance is "default" with no sound or vibration: a silent channel
     * ("low") is left off the lock screen on many phones, and the countdown is meant to be read there.
     */
    private const val CHANNEL_COUNTDOWN = "countdown"

    /** Up to 1.1.0 the countdown used this silent channel; Android won't raise a channel's importance. */
    private const val CHANNEL_STATUS_OLD = "status"
    private const val ID_STATUS = 1
    private const val ID_ALERT = 2
    private const val EXTRA_DEADLINE = "app.clubfootsteps.DEADLINE"

    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_REMINDERS,
                context.getString(R.string.notif_channel_reminders),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply { description = context.getString(R.string.notif_channel_reminders_desc) },
        )
        manager.deleteNotificationChannel(CHANNEL_STATUS_OLD)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_COUNTDOWN,
                context.getString(R.string.notif_channel_status),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.notif_channel_status_desc)
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
        )
    }

    fun canPost(context: Context): Boolean {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    /**
     * Whether alerts can be shown at all: notifications are allowed for the app and the reminders
     * channel is not turned off. Until they can, no alert is planned (see [Alarms]).
     */
    fun canAlert(context: Context): Boolean {
        if (!canPost(context)) return false
        val channel = context.getSystemService(NotificationManager::class.java).getNotificationChannel(CHANNEL_REMINDERS)
        return channel?.importance != NotificationManager.IMPORTANCE_NONE
    }

    /** False when Android would not show it ([canAlert]); the reminder then counts as not given. */
    fun showReminder(context: Context, deadline: Long, minutesLeft: Int): Boolean {
        val builder = alert(context, deadline)
            .setContentTitle(context.getString(R.string.notif_reminder_title, minutesLeft))
            .setContentText(context.getString(R.string.notif_reminder_text, Format.clock(context, deadline)))
        return postAlert(context, builder)
    }

    /** "Time's up", once the break is over. False when Android would not show it ([canAlert]). */
    fun showLimit(context: Context, deadline: Long): Boolean {
        val builder = alert(context, deadline)
            .setContentTitle(context.getString(R.string.notif_limit_title))
            .setContentText(context.getString(R.string.notif_limit_text))
        return postAlert(context, builder)
    }

    private fun postAlert(context: Context, builder: NotificationCompat.Builder): Boolean {
        if (!canAlert(context)) return false
        post(context, ID_ALERT, builder)
        return true
    }

    fun cancelAlert(context: Context) {
        NotificationManagerCompat.from(context).cancel(ID_ALERT)
    }

    /**
     * Removes the reminder or "time's up" alert once it no longer holds (see [alertStillHolds]),
     * e.g. after the time the braces came off was corrected and the break now ends later.
     */
    fun cancelStaleAlert(context: Context, status: LiveStatus) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val shown = runCatching { manager.activeNotifications }.getOrNull()
            ?.firstOrNull { it.id == ID_ALERT } ?: return
        val alertedFor = shown.notification.extras.getLong(EXTRA_DEADLINE, 0L)
        if (!alertStillHolds(status.state, status.offDeadline, alertedFor)) cancelAlert(context)
    }

    /** An alert remembers the end of the break it was shown for. */
    private fun alert(context: Context, deadline: Long) = base(context, CHANNEL_REMINDERS)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setAutoCancel(true)
        .addAction(0, context.getString(R.string.notif_action_put_on), Actions.putOnIntent(context))
        .addExtras(Bundle().apply { putLong(EXTRA_DEADLINE, deadline) })

    /**
     * Ongoing countdown while the braces are off; removed otherwise. Public, so the lock screen shows
     * it in full. On Android 16+ it asks to be a Live Update: on top of the lock screen and as a
     * countdown chip in the status bar.
     */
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
        val builder = base(context, CHANNEL_COUNTDOWN)
            .setContentTitle(context.getString(R.string.notif_status_title, since))
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setRequestPromotedOngoing(true)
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
        .setColor(tonesOf(context.app.settings.value.palette, dark = false).primary.toArgb())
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
