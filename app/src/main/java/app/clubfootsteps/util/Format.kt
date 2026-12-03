package app.clubfootsteps.util

import android.content.Context
import android.text.format.DateFormat
import app.clubfootsteps.R
import app.clubfootsteps.domain.MINUTE_MS
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Format {
    fun locale(context: Context): Locale = context.resources.configuration.locales[0]

    /** "07:23" or "7:23 AM", following the phone's 24-hour setting. */
    fun clock(context: Context, epochMs: Long): String = DateFormat.getTimeFormat(context).format(Date(epochMs))

    /**
     * Countdown text "4:33:04", in the digits of the app's language (Persian and Bengali have their own).
     * Countdowns round up so 0:00:00 shows only when time is really up.
     */
    fun hms(context: Context, ms: Long, roundUp: Boolean = false): String {
        val absMs = abs(ms)
        val totalSeconds = if (roundUp) (absMs + 999) / 1000 else absMs / 1000
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        return String.format(locale(context), "%d:%02d:%02d", h, m, s)
    }

    /** "13 h 26 min", "45 min", "18 h". */
    fun duration(context: Context, ms: Long): String {
        val totalMinutes = (ms.coerceAtLeast(0) + MINUTE_MS / 2) / MINUTE_MS
        val h = (totalMinutes / 60).toInt()
        val m = (totalMinutes % 60).toInt()
        return when {
            h == 0 -> context.getString(R.string.duration_m, m)
            m == 0 -> context.getString(R.string.duration_h, h)
            else -> context.getString(R.string.duration_hm, h, m)
        }
    }

    fun goal(context: Context, minutes: Int): String = duration(context, minutes * MINUTE_MS)

    /** "07:23", "yesterday 22:10" or "2 Dec 22:10". */
    fun moment(context: Context, epochMs: Long, now: Long = System.currentTimeMillis()): String {
        val zone = ZoneId.systemDefault()
        val date = Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val time = clock(context, epochMs)
        return when (date) {
            today -> time
            today.minusDays(1) -> context.getString(R.string.yesterday_at, time)
            else -> "${shortDate(context, date)} $time"
        }
    }

    /** For future moments: "06:00", "tomorrow 06:00" or "5 Dec 06:00". */
    fun momentAhead(context: Context, epochMs: Long, now: Long = System.currentTimeMillis()): String {
        val zone = ZoneId.systemDefault()
        val date = Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val time = clock(context, epochMs)
        return when (date) {
            today -> time
            today.plusDays(1) -> context.getString(R.string.tomorrow_at, time)
            today.minusDays(1) -> context.getString(R.string.yesterday_at, time)
            else -> "${shortDate(context, date)} $time"
        }
    }

    /** Calendar days from [from] to [to] in the phone's time zone: 1 is tomorrow, -1 yesterday. */
    fun daysBetween(from: Long, to: Long): Long {
        val zone = ZoneId.systemDefault()
        return ChronoUnit.DAYS.between(
            Instant.ofEpochMilli(from).atZone(zone).toLocalDate(),
            Instant.ofEpochMilli(to).atZone(zone).toLocalDate(),
        )
    }

    /** "3 Dec" / "3. 12." */
    fun shortDate(context: Context, date: LocalDate): String =
        pattern(context, "dMMM").format(date)

    /** "Thu 3 Dec" / "čt 3. 12." */
    fun dayWithWeekday(context: Context, date: LocalDate): String =
        pattern(context, "EEEdMMM").format(date)

    /** "Thursday 3 December 2026" */
    fun longDate(context: Context, date: LocalDate): String =
        pattern(context, "EEEEdMMMMy").format(date)

    /** "Today", "Yesterday" or "Thu 3 Dec". */
    fun dayLabel(context: Context, date: LocalDate, today: LocalDate): String = when (date) {
        today -> context.getString(R.string.today)
        today.minusDays(1) -> context.getString(R.string.yesterday)
        else -> dayWithWeekday(context, date)
    }

    /** One-letter weekday for charts. */
    fun weekdayNarrow(context: Context, date: LocalDate): String =
        DateTimeFormatter.ofPattern("EEEEE", locale(context)).format(date)

    /** Axis label for an hour; the end of a day that ends at midnight reads 24, not 0. */
    fun hourLabel(context: Context, hour: Int, isEnd: Boolean = false): String {
        val h = hour % 24
        return String.format(locale(context), "%d", if (isEnd && h == 0) 24 else h)
    }

    private fun pattern(context: Context, skeleton: String): DateTimeFormatter {
        val locale = locale(context)
        return runCatching { DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale) }
            .getOrElse { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale) }
    }
}
