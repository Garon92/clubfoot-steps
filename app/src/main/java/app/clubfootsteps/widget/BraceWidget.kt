package app.clubfootsteps.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.res.ColorStateList
import android.os.Build
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import app.clubfootsteps.R
import app.clubfootsteps.app
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.LiveStatus
import app.clubfootsteps.system.Actions
import app.clubfootsteps.system.Notifications
import app.clubfootsteps.ui.theme.WidgetButtonOff
import app.clubfootsteps.ui.theme.statusColorsOf
import app.clubfootsteps.ui.theme.tonesOf
import app.clubfootsteps.util.Format

/**
 * Home-screen widget: the state, the time without braces left today (a live countdown, a system
 * Chronometer, while they are off) and one button. Once the braces are on with nothing left to count
 * until the morning, it shows only the state and when the countdown is back.
 */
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

            fun showNoNumber() {
                views.setViewVisibility(R.id.widget_chrono, View.GONE)
                views.setViewVisibility(R.id.widget_big, View.GONE)
                views.setChronometer(R.id.widget_chrono, elapsed, null, false)
            }

            // The launcher applies an update on top of the views it shows, so every state sets the
            // button's visibility too.
            fun showButton(label: Int, background: Int, action: PendingIntent) {
                views.setViewVisibility(R.id.widget_button, View.VISIBLE)
                views.setTextViewText(R.id.widget_button, context.getString(label))
                views.setInt(R.id.widget_button, "setBackgroundResource", background)
                views.setOnClickPendingIntent(R.id.widget_button, action)
            }

            when (status.state) {
                BraceState.ON -> {
                    views.setTextViewText(R.id.widget_state, context.getString(R.string.brace_state_on))
                    val rest = status.restUntil
                    if (rest != null) {
                        // Nothing to count down until the morning: the countdown and the button step aside.
                        views.setInt(R.id.widget_root, "setBackgroundResource", R.drawable.widget_bg_paused)
                        showNoNumber()
                        views.setTextViewText(
                            R.id.widget_caption,
                            context.getString(R.string.widget_rest, Format.clock(context, rest)),
                        )
                        views.setViewVisibility(R.id.widget_button, View.GONE)
                    } else {
                        // The time without braces left today stands still while they are on: plain text.
                        views.setInt(R.id.widget_root, "setBackgroundResource", R.drawable.widget_bg_on)
                        showText(Format.duration(context, status.offRemainingMs))
                        views.setTextViewText(R.id.widget_caption, context.getString(R.string.widget_can_stay_off))
                        val takeOff = Actions.takeOffIntent(context)
                        showButton(R.string.widget_take_off, R.drawable.widget_button_off, takeOff)
                    }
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
                    showButton(R.string.widget_put_on, R.drawable.widget_button_on, Actions.putOnIntent(context))
                }
                BraceState.PAUSED -> {
                    views.setInt(R.id.widget_root, "setBackgroundResource", R.drawable.widget_bg_paused)
                    views.setTextViewText(R.id.widget_state, context.getString(R.string.widget_paused))
                    showText("–")
                    views.setTextViewText(R.id.widget_caption, "")
                    showButton(R.string.widget_put_on, R.drawable.widget_button_on, Actions.putOnIntent(context))
                }
            }
            views.setOnClickPendingIntent(R.id.widget_root, Notifications.openAppIntent(context))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) applyPalette(context, views, status)
            return views
        }

        /**
         * Android 12+: the colours of the chosen palette, light and dark. Set on every update: the launcher
         * reuses the views, and a tint once set would stay. Older Android shows the drawables' Forest colours.
         */
        @RequiresApi(Build.VERSION_CODES.S)
        private fun applyPalette(context: Context, views: RemoteViews, status: LiveStatus) {
            val palette = context.app.settings.value.palette
            val light = statusColorsOf(palette, dark = false)
            val dark = statusColorsOf(palette, dark = true)
            fun tint(viewId: Int, day: Color, night: Color) = views.setColorStateList(
                viewId,
                "setBackgroundTintList",
                ColorStateList.valueOf(day.toArgb()),
                ColorStateList.valueOf(night.toArgb()),
            )
            when {
                status.restUntil != null -> tint(R.id.widget_root, light.pausedContainer, dark.pausedContainer)
                status.state == BraceState.ON -> tint(R.id.widget_root, light.onContainer, dark.onContainer)
                status.isOverLimit -> tint(R.id.widget_root, light.overContainer, dark.overContainer)
                status.state == BraceState.OFF -> tint(R.id.widget_root, light.offContainer, dark.offContainer)
                else -> tint(R.id.widget_root, light.pausedContainer, dark.pausedContainer)
            }
            if (status.state == BraceState.ON) {
                tint(R.id.widget_button, WidgetButtonOff, WidgetButtonOff)
            } else {
                tint(R.id.widget_button, tonesOf(palette, dark = false).widgetButton, tonesOf(palette, dark = true).widgetButton)
            }
        }
    }
}
