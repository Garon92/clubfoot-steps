package app.clubfootsteps.domain

const val SECOND_MS = 1_000L
const val MINUTE_MS = 60 * SECOND_MS
const val HOUR_MS = 60 * MINUTE_MS

/** Ponseti protocol usually starts with 23 hours a day. */
const val DEFAULT_GOAL_MINUTES = 23 * 60

/** A day counts as "goal met" when it is at most this much short (avoids 17 h 59 min 30 s ✗). */
const val GOAL_TOLERANCE_MS = MINUTE_MS

/** After a night with nothing left to count down, the widget shows its countdown again at this hour. */
const val MORNING_HOUR = 6

enum class BraceState(val code: Int) {
    OFF(0),
    ON(1),

    /** Tracking paused, or nothing recorded yet. Not counted as worn nor as off. */
    PAUSED(2);

    companion object {
        fun fromCode(code: Int): BraceState = entries.firstOrNull { it.code == code } ?: PAUSED
        fun fromName(name: String): BraceState = entries.firstOrNull { it.name == name } ?: PAUSED
    }
}

/** From [at] on, the braces are in [state] until the next event. */
data class BraceEvent(val id: String, val at: Long, val state: BraceState)

/** From [fromEpochDay] on, the daily wear goal is [minutes]. */
data class GoalChange(val fromEpochDay: Long, val minutes: Int)

data class Segment(val start: Long, val end: Long, val state: BraceState) {
    val duration: Long get() = end - start
}

val eventOrder: Comparator<BraceEvent> = compareBy<BraceEvent>({ it.at }, { it.id })
