package app.clubfootsteps.widget

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.appwidget.AppWidgetProviderInfo
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.res.ColorStateList
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.util.SizeF
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.edit
import app.clubfootsteps.R
import app.clubfootsteps.app
import app.clubfootsteps.data.AppSettings
import app.clubfootsteps.data.ColorPalette
import app.clubfootsteps.data.ThemeMode
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.LiveStatus
import app.clubfootsteps.system.Actions
import app.clubfootsteps.system.Notifications
import app.clubfootsteps.ui.theme.WidgetButtonOff
import app.clubfootsteps.ui.theme.colorSchemeOf
import app.clubfootsteps.ui.theme.lookOf
import app.clubfootsteps.ui.theme.statusColorsOf
import app.clubfootsteps.ui.theme.tonesOf
import app.clubfootsteps.util.Format
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/**
 * Home-screen and lock-screen widget: the state (or the user's own text for it), a time and one button.
 * While the braces are off, how long they have been off (a live clock, a system Chronometer) and when to put
 * them back on; while they are on, the time without braces left today. Once the braces are on with nothing
 * left until the morning, it shows only the state and when the time is back. On Android 12+ it is dressed in the theme (see WidgetArt), drawn for each widget's own size.
 */
class BraceWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        finishAfterUpdate(goAsync(), context)
    }

    /** Resized: drawn again for the new size. */
    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        finishAfterUpdate(goAsync(), context)
    }

    companion object {
        /** Draws every widget again, in the background: a themed one takes a moment. */
        fun updateAll(context: Context) = WidgetWork.update(context)

        /** Updates the widgets and lets a broadcast end once they are drawn, so Android doesn't stop the app before. */
        fun finishAfterUpdate(pending: BroadcastReceiver.PendingResult, context: Context? = null) {
            if (context != null) WidgetWork.update(context)
            WidgetWork.then { pending.finish() }
        }

        fun requestPin(context: Context): Boolean {
            val manager = AppWidgetManager.getInstance(context) ?: return false
            if (!manager.isRequestPinAppWidgetSupported) return false
            return manager.requestPinAppWidget(ComponentName(context, BraceWidget::class.java), null, null)
        }

        /** Every widget, drawn from [status] and [settings] (on the widgets' own thread). */
        internal fun push(context: Context, status: LiveStatus, settings: AppSettings) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, BraceWidget::class.java))
            if (ids.isEmpty()) return
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                val views = plain(context, status, settings)
                ids.forEach { manager.updateAppWidget(it, views) }
                return
            }
            val text = textOf(context, status, settings)
            val art = WidgetWork.art(context)
            art.loadFonts(lookOf(settings.palette))
            for (id in ids) {
                val views = runCatching { themed(context, art, manager.getAppWidgetOptions(id), text, settings) }
                    .onFailure { Log.w(TAG, "Themed widget not drawn", it) }
                    .getOrElse { plain(context, status, settings) }
                manager.updateAppWidget(id, views)
            }
        }

        /**
         * Android 15+: the widget picker (on the home screen and the lock screen) shows the widget in the app's
         * theme instead of its plain picture; again whenever the theme or the language changes. Android lets an
         * app do this only a few times an hour, so a refused one is tried again later.
         */
        @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
        internal fun publishPreview(context: Context, settings: AppSettings): Boolean {
            val locale = context.resources.configuration.locales[0].toLanguageTag()
            val key = listOf(settings.palette.name, settings.plainControls, settings.theme.name, settings.widgetTextOn, locale, PREVIEW_VERSION)
                .joinToString("|")
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (prefs.getString(KEY_PREVIEW, null) == key) return true
            val manager = AppWidgetManager.getInstance(context) ?: return true
            val text = WidgetText(
                settings.widgetTextOn.ifBlank { context.getString(R.string.brace_state_on) },
                Mood.ON,
                Format.duration(context, PREVIEW_LEFT_MS),
                null,
                context.getString(R.string.widget_can_stay_off),
                context.getString(R.string.widget_take_off) to false,
            )
            val art = WidgetWork.art(context)
            art.loadFonts(lookOf(settings.palette))
            val plan = art.plan(180f, 190f, text, settings.palette, settings.plainControls)
            val (day, night) = modesOf(settings.theme)
            val density = minOf(context.resources.displayMetrics.density, 2f)
            val rtl = context.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL
            val dayArt = art.draw(plan, text, settings.palette, day, density, rtl).asShared()
            val nightArt = if (night == day) dayArt else art.draw(plan, text, settings.palette, night, density, rtl).asShared()
            val views = RemoteViews(context.packageName, R.layout.widget_preview_themed)
            views.setImageViewBitmap(R.id.widget_art, dayArt)
            views.setImageViewBitmap(R.id.widget_art_night, nightArt)
            val categories = AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN or AppWidgetProviderInfo.WIDGET_CATEGORY_KEYGUARD
            val shown = manager.setWidgetPreview(ComponentName(context, BraceWidget::class.java), categories, views)
            if (shown) prefs.edit { putString(KEY_PREVIEW, key) }
            return shown
        }

        /** The pictures by day and at night: both, or only the app's own choice. */
        private fun modesOf(mode: ThemeMode) = when (mode) {
            ThemeMode.LIGHT -> false to false
            ThemeMode.DARK -> true to true
            ThemeMode.SYSTEM -> false to true
        }

        private const val TAG = "BraceWidget"
        private const val PREFS = "widget"
        private const val KEY_PREVIEW = "preview"

        /** Raise to publish the picker's picture again after the widget's look changes. */
        private const val PREVIEW_VERSION = "1"
        private const val PREVIEW_LEFT_MS = (2 * 60 + 30) * 60_000L

        /**
         * Without the theme's picture (Android 8 to 11, or if drawing it failed): plain colours. Android 12+
         * picks one of three layouts by the space the widget has: one row (the time beside the state), low (no
         * button; e.g. on a lock screen) or the full one. Older Android always shows the full one.
         */
        private fun plain(context: Context, status: LiveStatus, settings: AppSettings): RemoteViews {
            val full = fill(context, R.layout.widget_brace, status, settings, withButton = true)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return full
            return RemoteViews(
                mapOf(
                    SizeF(40f, 40f) to fill(context, R.layout.widget_brace_row, status, settings, withButton = false),
                    SizeF(60f, 84f) to fill(context, R.layout.widget_brace_compact, status, settings, withButton = false),
                    SizeF(110f, 130f) to full,
                ),
            )
        }

        private fun fill(context: Context, layout: Int, status: LiveStatus, settings: AppSettings, withButton: Boolean): RemoteViews {
            val views = RemoteViews(context.packageName, layout)
            val elapsed = SystemClock.elapsedRealtime()

            // How long the braces have been off, counting up by itself.
            fun showClock(since: Long) {
                views.setViewVisibility(R.id.widget_chrono, View.VISIBLE)
                views.setViewVisibility(R.id.widget_big, View.GONE)
                views.setChronometer(R.id.widget_chrono, elapsed - (System.currentTimeMillis() - since), null, true)
                views.setChronometerCountDown(R.id.widget_chrono, false)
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
            // button's visibility too. The smaller layouts have no button: a tap opens the app.
            fun showButton(label: Int, background: Int, action: PendingIntent) {
                if (!withButton) return
                views.setViewVisibility(R.id.widget_button, View.VISIBLE)
                views.setTextViewText(R.id.widget_button, context.getString(label))
                views.setInt(R.id.widget_button, "setBackgroundResource", background)
                views.setOnClickPendingIntent(R.id.widget_button, action)
            }

            fun hideButton() {
                if (withButton) views.setViewVisibility(R.id.widget_button, View.GONE)
            }

            when (status.state) {
                BraceState.ON -> {
                    views.setTextViewText(R.id.widget_state, settings.widgetTextOn.ifBlank { context.getString(R.string.brace_state_on) })
                    val rest = status.restUntil
                    if (rest != null) {
                        // Nothing left until the morning: the time and the button step aside.
                        views.setInt(R.id.widget_root, "setBackgroundResource", R.drawable.widget_bg_paused)
                        showNoNumber()
                        views.setTextViewText(
                            R.id.widget_caption,
                            context.getString(R.string.widget_rest, Format.clock(context, rest)),
                        )
                        hideButton()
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
                    views.setTextViewText(R.id.widget_state, settings.widgetTextOff.ifBlank { context.getString(R.string.brace_state_off) })
                    val since = status.since
                    if (since != null) showClock(since) else showNoNumber()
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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) applyPalette(views, status, settings, withButton)
            return views
        }

        /** What the widget says, at any size. */
        private fun textOf(context: Context, status: LiveStatus, settings: AppSettings): WidgetText = when (status.state) {
            BraceState.ON -> {
                val state = settings.widgetTextOn.ifBlank { context.getString(R.string.brace_state_on) }
                val rest = status.restUntil
                if (rest != null) {
                    // Nothing left until the morning: the time and the button step aside.
                    WidgetText(state, Mood.ON, null, null, context.getString(R.string.widget_rest, Format.clock(context, rest)), null)
                } else {
                    WidgetText(
                        state, Mood.ON, Format.duration(context, status.offRemainingMs), null,
                        context.getString(R.string.widget_can_stay_off), context.getString(R.string.widget_take_off) to false,
                    )
                }
            }
            BraceState.OFF -> {
                val deadline = status.offDeadline ?: status.now
                WidgetText(
                    settings.widgetTextOff.ifBlank { context.getString(R.string.brace_state_off) },
                    if (status.isOverLimit) Mood.OVER else Mood.OFF,
                    null,
                    status.since,
                    if (status.isOverLimit) context.getString(R.string.widget_over) else context.getString(R.string.widget_by, Format.clock(context, deadline)),
                    context.getString(R.string.widget_put_on) to true,
                )
            }
            BraceState.PAUSED ->
                WidgetText(context.getString(R.string.widget_paused), Mood.PAUSED, "–", null, "", context.getString(R.string.widget_put_on) to true)
        }

        /**
         * The widget in the theme, one picture for each size the launcher may show it at (upright, on its side),
         * by day and at night (or only in the app's own choice of the two).
         */
        @RequiresApi(Build.VERSION_CODES.S)
        internal fun themed(context: Context, art: WidgetArt, options: Bundle, text: WidgetText, settings: AppSettings): RemoteViews {
            val sizes = sizesOf(options)
            // Pictures within what Android lets a widget send: a little softer when there are many sizes.
            val density = minOf(context.resources.displayMetrics.density, if (sizes.size > 2) 1.5f else 2f)
            val rtl = context.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL
            val (day, night) = modesOf(settings.theme)
            val all = sizes.associateWith { size ->
                themedAt(context, art, size, text, settings.palette, settings.plainControls, day, night, density, rtl)
            }
            return if (all.size == 1) all.values.first() else RemoteViews(all)
        }

        @RequiresApi(Build.VERSION_CODES.S)
        private fun themedAt(
            context: Context,
            art: WidgetArt,
            size: SizeF,
            text: WidgetText,
            palette: ColorPalette,
            plain: Boolean,
            day: Boolean,
            night: Boolean,
            density: Float,
            rtl: Boolean,
        ): RemoteViews {
            val plan = art.plan(size.width, size.height, text, palette, plain)
            val dayArt = art.draw(plan, text, palette, day, density, rtl).asShared()
            val nightArt = if (night == day) dayArt else art.draw(plan, text, palette, night, density, rtl).asShared()
            val views = RemoteViews(context.packageName, R.layout.widget_themed)
            views.setImageViewBitmap(R.id.widget_art, dayArt)
            views.setImageViewBitmap(R.id.widget_art_night, nightArt)
            views.setContentDescription(R.id.widget_art, text.description)
            views.setContentDescription(R.id.widget_art_night, text.description)

            // How long the braces have been off, live, where the picture left it room. The launcher applies an
            // update on top of the views it shows, so every update sets both clocks and the button.
            val elapsed = SystemClock.elapsedRealtime()
            val shown = if (plan.numberAtEnd) R.id.widget_chrono_end else R.id.widget_chrono
            val unused = if (plan.numberAtEnd) R.id.widget_chrono else R.id.widget_chrono_end
            views.setViewVisibility(unused, View.GONE)
            views.setChronometer(unused, elapsed, null, false)
            val countFrom = text.countFrom
            if (countFrom != null) {
                views.setViewVisibility(shown, View.VISIBLE)
                views.setChronometer(shown, elapsed - (System.currentTimeMillis() - countFrom), null, true)
                views.setChronometerCountDown(shown, false)
                views.setTextViewTextSize(shown, TypedValue.COMPLEX_UNIT_DIP, plan.numberSize)
                val top = plan.numberBaseline - art.chronometerAscent(plan.numberSize)
                views.setViewLayoutMargin(shown, RemoteViews.MARGIN_TOP, top, TypedValue.COMPLEX_UNIT_DIP)
                if (plan.numberAtEnd) {
                    views.setViewLayoutMargin(shown, RemoteViews.MARGIN_END, plan.numberEndInset, TypedValue.COMPLEX_UNIT_DIP)
                } else {
                    views.setViewLayoutMargin(shown, RemoteViews.MARGIN_START, plan.textStart, TypedValue.COMPLEX_UNIT_DIP)
                }
                fun color(dark: Boolean) =
                    (if (text.mood == Mood.OVER) statusColorsOf(palette, dark).over else colorSchemeOf(palette, dark).secondary).toArgb()
                views.setColorInt(shown, "setTextColor", color(day), color(night))
            } else {
                views.setViewVisibility(shown, View.GONE)
                views.setChronometer(shown, elapsed, null, false)
            }

            val box = plan.button
            val button = text.button
            if (box != null && button != null) {
                val (label, putOn) = button
                views.setViewVisibility(R.id.widget_button, View.VISIBLE)
                views.setViewLayoutMargin(R.id.widget_button, RemoteViews.MARGIN_START, box.left, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutMargin(R.id.widget_button, RemoteViews.MARGIN_END, plan.width - box.right, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutMargin(R.id.widget_button, RemoteViews.MARGIN_BOTTOM, plan.height - box.bottom, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutHeight(R.id.widget_button, box.height, TypedValue.COMPLEX_UNIT_DIP)
                views.setContentDescription(R.id.widget_button, label)
                views.setOnClickPendingIntent(R.id.widget_button, if (putOn) Actions.putOnIntent(context) else Actions.takeOffIntent(context))
            } else {
                views.setViewVisibility(R.id.widget_button, View.GONE)
            }
            views.setOnClickPendingIntent(R.id.widget_root, Notifications.openAppIntent(context))
            return views
        }

        /** The sizes the launcher shows a widget at, in dp; else what its smallest and largest size say. */
        @RequiresApi(Build.VERSION_CODES.S)
        private fun sizesOf(options: Bundle): List<SizeF> {
            val reported = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                options.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES, SizeF::class.java)
            } else {
                @Suppress("DEPRECATION")
                options.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES)
            }
            val sizes = reported.orEmpty().filter { it.width > 0f && it.height > 0f }.distinct()
            if (sizes.isNotEmpty()) return sizes.take(4)
            val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH).toFloat()
            val maxWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH).toFloat()
            val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT).toFloat()
            val maxHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT).toFloat()
            if (minWidth <= 0f || maxHeight <= 0f) return listOf(SizeF(180f, 180f))
            return listOf(SizeF(minWidth, maxHeight), SizeF(maxWidth.coerceAtLeast(minWidth), minHeight.coerceAtLeast(1f))).distinct()
        }

        /**
         * Android 12+: the colours of the chosen palette, light and dark. Set on every update: the launcher
         * reuses the views, and a tint once set would stay. Older Android shows the drawables' Forest colours.
         */
        @RequiresApi(Build.VERSION_CODES.S)
        private fun applyPalette(views: RemoteViews, status: LiveStatus, settings: AppSettings, withButton: Boolean) {
            val palette = settings.palette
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
            if (!withButton) return
            if (status.state == BraceState.ON) {
                tint(R.id.widget_button, WidgetButtonOff, WidgetButtonOff)
            } else {
                tint(R.id.widget_button, tonesOf(palette, dark = false).widgetButton, tonesOf(palette, dark = true).widgetButton)
            }
        }
    }
}

/**
 * Draws the widgets one update at a time, away from the main thread. The state is read where the update
 * is asked for; an update waiting to start draws the latest.
 */
private object WidgetWork {
    private class Snapshot(val status: LiveStatus, val settings: AppSettings)

    private val thread = Executors.newSingleThreadExecutor { Thread(it, "widget").apply { isDaemon = true } }
    private val queued = AtomicBoolean(false)
    private val latest = AtomicReference<Snapshot>()

    // It keeps only the application's context, which lives as long as this object does.
    @SuppressLint("StaticFieldLeak")
    private var art: WidgetArt? = null

    /** When the picker's picture was last refused: not tried again for a while. */
    private var previewRefusedAt = 0L

    fun update(context: Context) {
        val app = context.applicationContext
        latest.set(Snapshot(app.app.repository.status(), app.app.settings.value))
        if (!queued.compareAndSet(false, true)) return
        thread.execute {
            queued.set(false)
            val snapshot = latest.get()
            runCatching { BraceWidget.push(app, snapshot.status, snapshot.settings) }
                .onFailure { Log.w("BraceWidget", "Widget not updated", it) }
            val now = SystemClock.elapsedRealtime()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM && (previewRefusedAt == 0L || now - previewRefusedAt > 10 * 60_000L)) {
                val shown = runCatching { BraceWidget.publishPreview(app, snapshot.settings) }
                    .onFailure { Log.w("BraceWidget", "Widget preview not published", it) }
                    .getOrDefault(false)
                previewRefusedAt = if (shown) 0L else now
            }
        }
    }

    /** Runs [block] once the updates asked for so far are done. */
    fun then(block: () -> Unit) = thread.execute(block)

    /** The widgets' painter, on the widgets' thread only. */
    fun art(context: Context): WidgetArt = art ?: WidgetArt(context).also { art = it }
}
