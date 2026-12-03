package app.clubfootsteps.domain

/** Tapping the opposite button within this time removes the accidental change instead of adding a new one. */
const val QUICK_UNDO_MS = MINUTE_MS

sealed interface SwitchResult {
    data class Added(val event: BraceEvent) : SwitchResult
    /** The previous change was less than a minute old and got removed. */
    data object Reverted : SwitchResult
    data object NoChange : SwitchResult
}

sealed interface EditError {
    data object InFuture : EditError
    data class OutOfOrder(val after: Long?, val before: Long?) : EditError
    data object EmptyRange : EditError
    data object NotFound : EditError
}

/** Pure operations on the event list. Every result is sorted and normalized. */
object Edits {

    /** Sorts, keeps one event per timestamp and drops events that don't change the state. */
    fun normalize(events: List<BraceEvent>): List<BraceEvent> {
        val sorted = events.sortedWith(eventOrder)
        val unique = ArrayList<BraceEvent>(sorted.size)
        for (e in sorted) {
            if (unique.isNotEmpty() && unique.last().at == e.at) unique[unique.lastIndex] = e else unique += e
        }
        val result = ArrayList<BraceEvent>(unique.size)
        var previous = BraceState.PAUSED
        for (e in unique) {
            if (e.state != previous) {
                result += e
                previous = e.state
            }
        }
        return result
    }

    /**
     * Puts the braces into [state] at [now]. A change made by mistake and reverted within
     * [QUICK_UNDO_MS] disappears instead of leaving a tiny segment.
     */
    fun switchTo(
        events: List<BraceEvent>,
        state: BraceState,
        now: Long,
        newId: () -> String,
    ): Pair<List<BraceEvent>, SwitchResult> {
        val timeline = Timeline(events)
        if (timeline.stateAt(now) == state) return timeline.events to SwitchResult.NoChange
        val last = timeline.events.lastOrNull()
        if (last != null && last.at <= now && now - last.at < QUICK_UNDO_MS &&
            timeline.stateAt(last.at - 1) == state
        ) {
            return normalize(timeline.events - last) to SwitchResult.Reverted
        }
        val event = BraceEvent(newId(), now, state)
        return normalize(timeline.events + event) to SwitchResult.Added(event)
    }

    /**
     * Makes the braces be in [state] during [from, to), keeping everything outside unchanged.
     * With [to] = null the state lasts from [from] on (all later changes are dropped).
     */
    fun paint(
        events: List<BraceEvent>,
        from: Long,
        to: Long?,
        state: BraceState,
        newId: () -> String,
    ): List<BraceEvent> {
        require(to == null || to > from) { "Empty range" }
        val timeline = Timeline(events)
        val result = timeline.events.filter { it.at < from || (to != null && it.at >= to) }.toMutableList()
        result += BraceEvent(newId(), from, state)
        if (to != null && result.none { it.at == to }) {
            result += BraceEvent(newId(), to, timeline.stateAt(to))
        }
        return normalize(result)
    }

    fun delete(events: List<BraceEvent>, id: String): List<BraceEvent> =
        normalize(events.filter { it.id != id })

    /** Moves one change to [newAt]; it has to stay between its neighbours and not be in the future. */
    fun move(events: List<BraceEvent>, id: String, newAt: Long, now: Long): Result {
        val sorted = Timeline(events).events
        val index = sorted.indexOfFirst { it.id == id }
        if (index < 0) return Result.Failure(EditError.NotFound)
        if (newAt > now) return Result.Failure(EditError.InFuture)
        val previous = sorted.getOrNull(index - 1)
        val next = sorted.getOrNull(index + 1)
        if ((previous != null && newAt <= previous.at) || (next != null && newAt >= next.at)) {
            return Result.Failure(EditError.OutOfOrder(previous?.at, next?.at ?: now))
        }
        val updated = sorted.toMutableList().also { it[index] = it[index].copy(at = newAt) }
        return Result.Success(normalize(updated))
    }

    sealed interface Result {
        data class Success(val events: List<BraceEvent>) : Result
        data class Failure(val error: EditError) : Result
    }
}
