package app.clubfootsteps.data

import app.clubfootsteps.domain.BraceEvent
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.DayClock
import app.clubfootsteps.domain.EditError
import app.clubfootsteps.domain.Edits
import app.clubfootsteps.domain.GoalChange
import app.clubfootsteps.domain.LiveStatus
import app.clubfootsteps.domain.SwitchResult
import app.clubfootsteps.domain.Tracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

data class TrackerData(val events: List<BraceEvent>, val goals: List<GoalChange>)

/** Single source of truth for records. Every change is saved at once and announced via [onChanged]. */
class TrackerRepository(private val db: TrackerDb, private val settings: SettingsStore) {
    private val state = MutableStateFlow(TrackerData(Edits.normalize(db.loadEvents()), db.loadGoals()))
    val data: StateFlow<TrackerData> = state.asStateFlow()

    var onChanged: (() -> Unit)? = null

    fun clock(dayStartHour: Int = settings.value.dayStartHour) = DayClock(ZoneId.systemDefault(), dayStartHour)

    fun tracker(): Tracker = state.value.let { Tracker(it.events, it.goals, clock()) }

    fun status(now: Long = System.currentTimeMillis()): LiveStatus = tracker().liveStatus(now)

    @Synchronized
    fun switchTo(target: BraceState, now: Long = System.currentTimeMillis()): SwitchResult {
        val (events, result) = Edits.switchTo(state.value.events, target, now, ::newId)
        if (result != SwitchResult.NoChange) commitEvents(events)
        return result
    }

    /** Braces on ⇄ off; from "paused" the braces go on. */
    fun toggle(now: Long = System.currentTimeMillis()): SwitchResult {
        val current = tracker().timeline.stateAt(now)
        return switchTo(if (current == BraceState.ON) BraceState.OFF else BraceState.ON, now)
    }

    /** "Forgot to switch": the braces have been in [target] since [at]. */
    @Synchronized
    fun switchSince(target: BraceState, at: Long) {
        commitEvents(Edits.paint(state.value.events, at, null, target, ::newId))
    }

    @Synchronized
    fun paint(from: Long, to: Long?, target: BraceState): EditError? {
        if (to != null && to <= from) return EditError.EmptyRange
        val now = System.currentTimeMillis()
        if (from > now || (to != null && to > now)) return EditError.InFuture
        commitEvents(Edits.paint(state.value.events, from, to, target, ::newId))
        return null
    }

    @Synchronized
    fun moveEvent(id: String, newAt: Long): EditError? =
        when (val result = Edits.move(state.value.events, id, newAt, System.currentTimeMillis())) {
            is Edits.Result.Success -> {
                commitEvents(result.events)
                null
            }
            is Edits.Result.Failure -> result.error
        }

    /** Undo of the switch [id]; false (nothing changed) once a later switch was made. */
    @Synchronized
    fun undoSwitch(id: String): Boolean {
        val events = Edits.undo(state.value.events, id) ?: return false
        commitEvents(events)
        return true
    }

    @Synchronized
    fun deleteEvent(id: String) {
        commitEvents(Edits.delete(state.value.events, id))
    }

    /** New goal valid from [from] on; earlier days keep the goal they had. */
    @Synchronized
    fun setGoal(minutes: Int, from: LocalDate) {
        val day = from.toEpochDay()
        val goals = state.value.goals.filter { it.fromEpochDay < day } + GoalChange(day, minutes)
        db.replaceGoals(goals)
        state.value = state.value.copy(goals = goals)
        onChanged?.invoke()
    }

    @Synchronized
    fun replaceAll(events: List<BraceEvent>, goals: List<GoalChange>) {
        val normalized = Edits.normalize(events)
        db.applyEventChanges(state.value.events, normalized)
        db.replaceGoals(goals)
        state.value = TrackerData(normalized, goals.sortedBy { it.fromEpochDay })
        onChanged?.invoke()
    }

    @Synchronized
    fun clearAll() {
        db.clear()
        state.value = TrackerData(emptyList(), emptyList())
        onChanged?.invoke()
    }

    private fun commitEvents(events: List<BraceEvent>) {
        db.applyEventChanges(state.value.events, events)
        state.value = state.value.copy(events = events)
        onChanged?.invoke()
    }

    private fun newId(): String = UUID.randomUUID().toString()
}
