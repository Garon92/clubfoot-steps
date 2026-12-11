package app.clubfootsteps.domain

import java.time.LocalDate
import java.time.LocalTime

/** Sorted list of state changes with fast lookups. Before the first event the state is [BraceState.PAUSED]. */
class Timeline(events: List<BraceEvent>) {
    val events: List<BraceEvent> = events.sortedWith(eventOrder)

    /** Index of the last event at or before [t], or -1. */
    fun indexAtOrBefore(t: Long): Int {
        var lo = 0
        var hi = events.size - 1
        var answer = -1
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            if (events[mid].at <= t) {
                answer = mid
                lo = mid + 1
            } else {
                hi = mid - 1
            }
        }
        return answer
    }

    fun stateAt(t: Long): BraceState {
        val i = indexAtOrBefore(t)
        return if (i < 0) BraceState.PAUSED else events[i].state
    }

    /** When the state that is active at [t] began (consecutive events with the same state are merged). */
    fun runStart(t: Long): Long? {
        var i = indexAtOrBefore(t)
        if (i < 0) return null
        val state = events[i].state
        while (i > 0 && events[i - 1].state == state) i--
        return events[i].at
    }

    /** Continuous segments covering exactly [from, to). Neighbouring equal states are merged. */
    fun segments(from: Long, to: Long): List<Segment> {
        if (to <= from) return emptyList()
        val result = ArrayList<Segment>()
        val first = indexAtOrBefore(from)
        var state = if (first < 0) BraceState.PAUSED else events[first].state
        var start = from
        var j = first + 1
        while (j < events.size && events[j].at < to) {
            val e = events[j]
            if (e.state != state) {
                if (e.at > start) result += Segment(start, e.at, state)
                state = e.state
                start = e.at
            }
            j++
        }
        if (to > start) result += Segment(start, to, state)
        return result
    }

    /** Events with from <= at < to. */
    fun eventsIn(from: Long, to: Long): List<BraceEvent> = events.filter { it.at in from until to }
}

data class DayStats(
    val date: LocalDate,
    val start: Long,
    val end: Long,
    /** Stats are computed up to here: the day end, or "now" for today. */
    val until: Long,
    val segments: List<Segment>,
    val wornMs: Long,
    val offMs: Long,
    /** Paused or not recorded yet. */
    val pausedMs: Long,
    /** The goal of the wearing schedule for this day. */
    val goalMs: Long,
    /** The goal scaled down to the tracked part of the day (equal to [goalMs] for fully tracked days). */
    val adjustedGoalMs: Long,
) {
    val lengthMs: Long get() = end - start
    val isComplete: Boolean get() = until >= end
    val isTracked: Boolean get() = wornMs + offMs > 0
    val isPartial: Boolean get() = isTracked && pausedMs > 0
    val goalMet: Boolean get() = isTracked && wornMs + GOAL_TOLERANCE_MS >= adjustedGoalMs
    val progress: Float
        get() = if (adjustedGoalMs <= 0) 0f else (wornMs.toFloat() / adjustedGoalMs).coerceIn(0f, 1f)
}

data class LiveStatus(
    val now: Long,
    val state: BraceState,
    /** When the current state began, null if nothing was recorded yet. */
    val since: Long?,
    val today: DayStats,
    /** Wear time still needed today. */
    val wearRemainingMs: Long,
    val goalReached: Boolean,
    /**
     * If the braces are (or were taken) off now, the latest moment to put them back on and still
     * meet the goal. Null while tracking is paused.
     */
    val offDeadline: Long?,
    /** While braces are on: when today's goal will be reached. */
    val goalEta: Long?,
    /**
     * While the braces are on and there is nothing left until the morning: when the widget shows the
     * time without braces left again. Null while it shows it.
     */
    val restUntil: Long?,
) {
    val offRemainingMs: Long get() = offDeadline?.let { it - now } ?: 0L
    val isOverLimit: Boolean get() = state == BraceState.OFF && offDeadline != null && now >= offDeadline
}

data class Summary(val trackedDays: Int, val metDays: Int, val averageWornPerDayMs: Long)

class Tracker(
    events: List<BraceEvent>,
    goals: List<GoalChange>,
    val clock: DayClock,
) {
    val timeline = Timeline(events)
    private val goals = goals.sortedBy { it.fromEpochDay }

    fun goalMinutesFor(day: LocalDate): Int {
        if (goals.isEmpty()) return DEFAULT_GOAL_MINUTES
        val epochDay = day.toEpochDay()
        return (goals.lastOrNull { it.fromEpochDay <= epochDay } ?: goals.first()).minutes
    }

    fun dayStats(day: LocalDate, now: Long): DayStats {
        val start = clock.startOf(day)
        val end = clock.endOf(day)
        val until = now.coerceIn(start, end)
        val segments = timeline.segments(start, until)
        var worn = 0L
        var off = 0L
        for (s in segments) {
            when (s.state) {
                BraceState.ON -> worn += s.duration
                BraceState.OFF -> off += s.duration
                BraceState.PAUSED -> Unit
            }
        }
        val paused = (until - start) - worn - off
        val length = end - start
        val goal = goalMinutesFor(day) * MINUTE_MS
        val adjusted = if (length <= 0) 0L else goal * (length - paused) / length
        return DayStats(day, start, end, until, segments, worn, off, paused, goal, adjusted)
    }

    fun liveStatus(now: Long): LiveStatus {
        val day = clock.dayOf(now)
        val today = dayStats(day, now)
        val state = timeline.stateAt(now)
        val wearRemaining = (today.adjustedGoalMs - today.wornMs).coerceAtLeast(0L)
        val goalReached = today.isTracked && wearRemaining <= GOAL_TOLERANCE_MS
        val deadline = when {
            state == BraceState.PAUSED -> null
            !goalReached -> today.end - wearRemaining
            else -> {
                // Today is done; staying off eats into tomorrow's allowance.
                val next = day.plusDays(1)
                val allowance = clock.lengthOf(next) - goalMinutesFor(next) * MINUTE_MS
                clock.startOf(next) + allowance.coerceAtLeast(0L)
            }
        }
        val eta = if (state == BraceState.ON && !goalReached) now + wearRemaining else null
        val rest = if (state == BraceState.ON) {
            val usedUp = deadline != null && deadline - now < GOAL_TOLERANCE_MS
            restUntil(day, now, done = goalReached || usedUp)
        } else {
            null
        }
        return LiveStatus(now, state, timeline.runStart(now), today, wearRemaining, goalReached, deadline, eta, rest)
    }

    /**
     * With the braces on, the countdown rests overnight: from the moment [day] has nothing left to count
     * ([done]: its time without braces is used up or its goal is met) until the next morning, and in the
     * small hours of a day that starts before [MORNING_HOUR]. Taking the braces off ends the rest at once.
     */
    private fun restUntil(day: LocalDate, now: Long, done: Boolean): Long? {
        if (done) return morningOf(day.plusDays(1))
        val morning = morningOf(day)
        return if (now < morning) morning else null
    }

    /**
     * [MORNING_HOUR] in a [day] that starts earlier (at midnight, say). A day that starts at
     * [MORNING_HOUR] or later has its morning at its start: it has nothing to count before.
     */
    private fun morningOf(day: LocalDate): Long =
        if (clock.startHour < MORNING_HOUR) {
            clock.instantInDay(day, LocalTime.of(MORNING_HOUR, 0))
        } else {
            clock.startOf(day)
        }

    /** All days from the first record until today, newest first. */
    fun history(now: Long): List<DayStats> {
        val first = timeline.events.firstOrNull()?.at ?: return emptyList()
        val firstDay = clock.dayOf(first)
        val today = clock.dayOf(now)
        if (firstDay.isAfter(today)) return emptyList()
        val result = ArrayList<DayStats>()
        var day = today
        while (!day.isBefore(firstDay)) {
            result += dayStats(day, now)
            day = day.minusDays(1)
        }
        return result
    }

    companion object {
        /** Average wear per 24 hours of tracked time, so partly tracked days don't drag it down. */
        fun summarize(days: List<DayStats>): Summary? {
            val tracked = days.filter { it.isTracked }
            if (tracked.isEmpty()) return null
            val worn = tracked.sumOf { it.wornMs }
            val trackedMs = tracked.sumOf { it.wornMs + it.offMs }
            val average = if (trackedMs <= 0) 0L else (worn.toDouble() / trackedMs * 24 * HOUR_MS).toLong()
            return Summary(tracked.size, tracked.count { it.goalMet }, average)
        }
    }
}
