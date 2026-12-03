package app.clubfootsteps.domain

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
