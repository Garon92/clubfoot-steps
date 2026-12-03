package app.clubfootsteps.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import app.clubfootsteps.R
import app.clubfootsteps.app
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.system.Actions
import app.clubfootsteps.system.Notifications
import app.clubfootsteps.util.Format

/** Home-screen widget: state, a live countdown (system Chronometer) and one button. */
class BraceWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val views = build(context)
        ids.forEach { manager.updateAppWidget(it, views) }
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, BraceWidget::class.java))
            if (ids.isEmpty()) return
            val views = build(context)
            ids.forEach { manager.updateAppWidget(it, views) }
        }

        fun requestPin(context: Context): Boolean {
            val manager = AppWidgetManager.getInstance(context) ?: return false
            if (!manager.isRequestPinAppWidgetSupported) return false
            return manager.requestPinAppWidget(ComponentName(context, BraceWidget::class.java), null, null)
        }

        private fun build(context: Context): RemoteViews {
            val status = context.app.repository.status()
            val views = RemoteViews(context.packageName, R.layout.widget_brace)
            val elapsed = SystemClock.elapsedRealtime()

            fun showChrono(remainingMs: Long) {
                views.setViewVisibility(R.id.widget_chrono, View.VISIBLE)
                views.setViewVisibility(R.id.widget_big, View.GONE)
                views.setChronometer(R.id.widget_chrono, elapsed + remainingMs, null, true)
                views.setChronometerCountDown(R.id.widget_chrono, true)
            }

            fun showText(text: String) {
                views.setViewVisibility(R.id.widget_chrono, View.GONE)
                views.setViewVisibility(R.id.widget_big, View.VISIBLE)
                views.setChronometer(R.id.widget_chrono, elapsed, null, false)
                views.setTextViewText(R.id.widget_big, text)
            }

            when (status.state) {
                BraceState.ON -> {
                    views.setInt(R.id.widget_root, "setBackgroundResource", R.drawable.widget_bg_on)
                    views.setTextViewText(R.id.widget_state, context.getString(R.string.brace_state_on))
                    if (status.goalReached) {
                        showText(context.getString(R.string.widget_goal_done))
                        views.setTextViewText(
                            R.id.widget_caption,
                            Format.duration(context, status.today.wornMs),
                        )
                    } else {
                        showChrono(status.wearRemainingMs)
                        views.setTextViewText(R.id.widget_caption, context.getString(R.string.widget_until_goal))
                    }
                    views.setTextViewText(R.id.widget_button, context.getString(R.string.widget_take_off))
                    views.setInt(R.id.widget_button, "setBackgroundResource", R.drawable.widget_button_off)
                    views.setOnClickPendingIntent(R.id.widget_button, Actions.takeOffIntent(context))
                }
                BraceState.OFF -> {
                    val deadline = status.offDeadline ?: status.now
                    views.setInt(
                        R.id.widget_root,
                        "setBackgroundResource",
                        if (status.isOverLimit) R.drawable.widget_bg_over else R.drawable.widget_bg_off,
                    )
                    views.setTextViewText(R.id.widget_state, context.getString(R.string.brace_state_off))
                    showChrono(status.offRemainingMs)
                    views.setTextViewText(
                        R.id.widget_caption,
                        if (status.isOverLimit) {
                            context.getString(R.string.widget_over)
                        } else {
                            context.getString(R.string.widget_by, Format.clock(context, deadline))
                        },
                    )
                    views.setTextViewText(R.id.widget_button, context.getString(R.string.widget_put_on))
                    views.setInt(R.id.widget_button, "setBackgroundResource", R.drawable.widget_button_on)
                    views.setOnClickPendingIntent(R.id.widget_button, Actions.putOnIntent(context))
                }
                BraceState.PAUSED -> {
                    views.setInt(R.id.widget_root, "setBackgroundResource", R.drawable.widget_bg_paused)
                    views.setTextViewText(R.id.widget_state, context.getString(R.string.widget_paused))
                    showText("–")
                    views.setTextViewText(R.id.widget_caption, "")
                    views.setTextViewText(R.id.widget_button, context.getString(R.string.widget_put_on))
                    views.setInt(R.id.widget_button, "setBackgroundResource", R.drawable.widget_button_on)
                    views.setOnClickPendingIntent(R.id.widget_button, Actions.putOnIntent(context))
                }
            }
            views.setOnClickPendingIntent(R.id.widget_root, Notifications.openAppIntent(context))
            return views
        }
    }
}
