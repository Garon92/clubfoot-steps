package app.clubfootsteps.domain

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Splits time into tracking days that start at [startHour] local time.
 *
 * A day that starts in the evening (13:00 or later) is labelled with the date on which it
 * ends, so the label matches the calendar date for most of that day.
 * Days are 23 or 25 hours long on daylight-saving changes.
 */
class DayClock(val zone: ZoneId, startHour: Int = 0) {
    val startHour: Int = startHour.coerceIn(0, 23)
    private val labelByEnd = this.startHour > 12

    fun startOf(day: LocalDate): Long {
        val date = if (labelByEnd) day.minusDays(1) else day
        return ZonedDateTime.of(date, LocalTime.of(startHour, 0), zone).toInstant().toEpochMilli()
    }

    fun endOf(day: LocalDate): Long = startOf(day.plusDays(1))

    fun lengthOf(day: LocalDate): Long = endOf(day) - startOf(day)

    fun dayOf(epochMs: Long): LocalDate {
        val date = Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()
        var candidate = if (labelByEnd) date.plusDays(1) else date
        while (epochMs < startOf(candidate)) candidate = candidate.minusDays(1)
        while (epochMs >= endOf(candidate)) candidate = candidate.plusDays(1)
        return candidate
    }

    /** The instant in [day] when the local clock shows [time] (first occurrence at or after the day start). */
    fun instantInDay(day: LocalDate, time: LocalTime): Long {
        val start = startOf(day)
        val startDate = Instant.ofEpochMilli(start).atZone(zone).toLocalDate()
        var candidate = ZonedDateTime.of(startDate, time, zone).toInstant().toEpochMilli()
        if (candidate < start) {
            candidate = ZonedDateTime.of(startDate.plusDays(1), time, zone).toInstant().toEpochMilli()
        }
        return candidate
    }

    /** The first instant strictly after [after] when the local clock shows [time]. */
    fun nextOccurrence(after: Long, time: LocalTime): Long {
        var date = Instant.ofEpochMilli(after).atZone(zone).toLocalDate()
        var candidate = ZonedDateTime.of(date, time, zone).toInstant().toEpochMilli()
        while (candidate <= after) {
            date = date.plusDays(1)
            candidate = ZonedDateTime.of(date, time, zone).toInstant().toEpochMilli()
        }
        return candidate
    }

    /** The most recent instant at or before [notAfter] when the local clock shows [time]. */
    fun lastOccurrence(notAfter: Long, time: LocalTime): Long {
        var date = Instant.ofEpochMilli(notAfter).atZone(zone).toLocalDate()
        var candidate = ZonedDateTime.of(date, time, zone).toInstant().toEpochMilli()
        while (candidate > notAfter) {
            date = date.minusDays(1)
            candidate = ZonedDateTime.of(date, time, zone).toInstant().toEpochMilli()
        }
        return candidate
    }

    /** The instant showing [time] that is closest to [reference] (within ±12 hours). */
    fun nearestOccurrence(reference: Long, time: LocalTime): Long {
        val date = Instant.ofEpochMilli(reference).atZone(zone).toLocalDate()
        return listOf(date.minusDays(1), date, date.plusDays(1))
            .map { ZonedDateTime.of(it, time, zone).toInstant().toEpochMilli() }
            .minBy { kotlin.math.abs(it - reference) }
    }
}
