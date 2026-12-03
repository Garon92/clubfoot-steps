package app.clubfootsteps.domain

import kotlin.math.abs

/** Deadlines less than this apart count as the same break end, for scheduling and alerts alike. */
const val SAME_DEADLINE_MS = 2 * MINUTE_MS

/**
 * When to deliver an alert planned for [planned] during a break that began at [breakStart].
 *
 * A moment still ahead is kept. One that passed during this break (the phone was off or
 * restarted and the alarm was lost) is delivered right away. One that had already passed
 * when the braces came off is skipped: the app shows that state, an alert would only nag.
 */
fun alertMoment(planned: Long, now: Long, breakStart: Long): Long? = when {
    planned > now -> planned
    planned > breakStart -> now
    else -> null
}

/**
 * An alert already shown: for the break that began at [breakStart] and was to end at [deadline].
 * A later break gets its own alerts even when it ends at about the same time (the braces were on
 * only for a moment in between).
 */
data class AlertMark(val breakStart: Long, val deadline: Long) {
    /** The same break (a start corrected by less than [SAME_DEADLINE_MS] still is) ending at about the same time. */
    fun covers(breakStart: Long, deadline: Long): Boolean =
        abs(this.breakStart - breakStart) < SAME_DEADLINE_MS && abs(this.deadline - deadline) < SAME_DEADLINE_MS
}

/**
 * Where the [window] of an inexact alarm for [at] starts (no "Alarms & reminders" permission).
 * A reminder may open it half a window early, which is fine as it says how many minutes are left;
 * the "time's up" alert opens it at [at], so it never comes before the break is over.
 */
fun inexactWindowStart(at: Long, now: Long, window: Long, mayComeEarly: Boolean): Long =
    maxOf(if (mayComeEarly) at - window / 2 else at, now)

/**
 * Whether a reminder or "time's up" alert shown for a break ending at [alertedFor] still holds:
 * the braces are still off and the break still ends then. Putting the braces on, pausing,
 * correcting the records or changing the goal can move the end or make the alert wrong.
 */
fun alertStillHolds(state: BraceState, deadline: Long?, alertedFor: Long): Boolean =
    state == BraceState.OFF && deadline != null && abs(deadline - alertedFor) < SAME_DEADLINE_MS
