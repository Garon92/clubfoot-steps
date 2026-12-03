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
 * Whether a reminder or "time's up" alert shown for a break ending at [alertedFor] still holds:
 * the braces are still off and the break still ends then. Putting the braces on, pausing,
 * correcting the records or changing the goal can move the end or make the alert wrong.
 */
fun alertStillHolds(state: BraceState, deadline: Long?, alertedFor: Long): Boolean =
    state == BraceState.OFF && deadline != null && abs(deadline - alertedFor) < SAME_DEADLINE_MS
