package app.clubfootsteps.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EditsTest {
    private var nextId = 0
    private fun id() = "n${nextId++}"
    private fun ev(at: Long, state: BraceState) = BraceEvent(id(), at * MINUTE_MS, state)
    private fun states(events: List<BraceEvent>) = events.map { it.at / MINUTE_MS to it.state }

    @Test
    fun `switch adds an event`() {
        val (events, result) = Edits.switchTo(listOf(ev(0, BraceState.ON)), BraceState.OFF, 100 * MINUTE_MS, ::id)
        assertTrue(result is SwitchResult.Added)
        assertEquals(listOf(0L to BraceState.ON, 100L to BraceState.OFF), states(events))
    }

    @Test
    fun `switching back within a minute keeps both changes`() {
        val start = listOf(ev(0, BraceState.ON), BraceEvent("x", 100 * MINUTE_MS, BraceState.OFF))
        val (events, result) = Edits.switchTo(start, BraceState.ON, 100 * MINUTE_MS + 20 * SECOND_MS, ::id)
        assertTrue(result is SwitchResult.Added)
        assertEquals(listOf(BraceState.ON, BraceState.OFF, BraceState.ON), events.map { it.state })
        assertEquals(20 * SECOND_MS, events[2].at - events[1].at)
    }

    @Test
    fun `undo removes the latest switch`() {
        val off = ev(100, BraceState.OFF)
        val events = Edits.undo(listOf(ev(0, BraceState.ON), off), off.id)
        assertEquals(listOf(0L to BraceState.ON), states(events!!))
    }

    @Test
    fun `undo does nothing after a later switch`() {
        val off = ev(100, BraceState.OFF)
        val start = listOf(ev(0, BraceState.ON), off, ev(101, BraceState.ON))
        assertNull(Edits.undo(start, off.id))
        assertNull(Edits.undo(start, "missing"))
    }

    @Test
    fun `switching to the current state changes nothing`() {
        val (_, result) = Edits.switchTo(listOf(ev(0, BraceState.ON)), BraceState.ON, MINUTE_MS * 5, ::id)
        assertEquals(SwitchResult.NoChange, result)
    }

    @Test
    fun `paint adds a forgotten break`() {
        val events = Edits.paint(listOf(ev(0, BraceState.ON)), 600 * MINUTE_MS, 660 * MINUTE_MS, BraceState.OFF, ::id)
        assertEquals(listOf(0L to BraceState.ON, 600L to BraceState.OFF, 660L to BraceState.ON), states(events))
    }

    @Test
    fun `paint over existing changes replaces them`() {
        val start = listOf(ev(0, BraceState.ON), ev(100, BraceState.OFF), ev(130, BraceState.ON), ev(300, BraceState.OFF))
        val events = Edits.paint(start, 90 * MINUTE_MS, 200 * MINUTE_MS, BraceState.ON, ::id)
        assertEquals(listOf(0L to BraceState.ON, 300L to BraceState.OFF), states(events))
    }

    @Test
    fun `open ended paint sets the current state`() {
        val start = listOf(ev(0, BraceState.ON), ev(100, BraceState.OFF))
        val events = Edits.paint(start, 120 * MINUTE_MS, null, BraceState.ON, ::id)
        // The forgotten "put on" at 120 brings the braces back on.
        assertEquals(listOf(0L to BraceState.ON, 100L to BraceState.OFF, 120L to BraceState.ON), states(events))
    }

    @Test
    fun `paint before the first record restores not tracked`() {
        val start = listOf(ev(500, BraceState.ON))
        val events = Edits.paint(start, 100 * MINUTE_MS, 200 * MINUTE_MS, BraceState.ON, ::id)
        assertEquals(listOf(100L to BraceState.ON, 200L to BraceState.PAUSED, 500L to BraceState.ON), states(events))
    }

    @Test
    fun `delete merges neighbours`() {
        val off = ev(100, BraceState.OFF)
        val events = Edits.delete(listOf(ev(0, BraceState.ON), off, ev(160, BraceState.ON)), off.id)
        assertEquals(listOf(0L to BraceState.ON), states(events))
    }

    @Test
    fun `move keeps order and refuses the future`() {
        val off = ev(100, BraceState.OFF)
        val start = listOf(ev(0, BraceState.ON), off, ev(160, BraceState.ON))
        val ok = Edits.move(start, off.id, 90 * MINUTE_MS, now = 1000 * MINUTE_MS)
        assertTrue(ok is Edits.Result.Success)
        assertEquals(90L, (ok as Edits.Result.Success).events[1].at / MINUTE_MS)
        assertTrue(Edits.move(start, off.id, 170 * MINUTE_MS, now = 1000 * MINUTE_MS) is Edits.Result.Failure)
        assertTrue(Edits.move(start, off.id, 2000 * MINUTE_MS, now = 1000 * MINUTE_MS) is Edits.Result.Failure)
    }
}
