package app.clubfootsteps.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertsTest {
    private val breakStart = 100 * MINUTE_MS
    private val now = 200 * MINUTE_MS

    @Test
    fun `a moment still ahead is kept`() {
        assertEquals(250 * MINUTE_MS, alertMoment(250 * MINUTE_MS, now, breakStart))
    }

    @Test
    fun `a moment missed during the break is delivered now`() {
        // e.g. the phone restarted after the planned end of the break
        assertEquals(now, alertMoment(150 * MINUTE_MS, now, breakStart))
    }

    @Test
    fun `a moment that passed before the break began is skipped`() {
        assertNull(alertMoment(90 * MINUTE_MS, now, breakStart))
        assertNull(alertMoment(breakStart, now, breakStart))
    }

    private val deadline = 300 * MINUTE_MS

    @Test
    fun `an alert holds while the braces stay off and the break end stays`() {
        assertTrue(alertStillHolds(BraceState.OFF, deadline, deadline))
        assertTrue(alertStillHolds(BraceState.OFF, deadline + MINUTE_MS, deadline))
    }

    @Test
    fun `an alert goes once the braces are on or tracking is paused`() {
        assertFalse(alertStillHolds(BraceState.ON, deadline, deadline))
        assertFalse(alertStillHolds(BraceState.PAUSED, null, deadline))
    }

    @Test
    fun `an alert goes when a correction moves the end of the break`() {
        // e.g. the braces actually came off later than recorded: the break now ends later
        assertFalse(alertStillHolds(BraceState.OFF, deadline + 45 * MINUTE_MS, deadline))
        assertFalse(alertStillHolds(BraceState.OFF, deadline - SAME_DEADLINE_MS, deadline))
        assertFalse(alertStillHolds(BraceState.OFF, null, deadline))
    }

    @Test
    fun `an alert without a known break end goes`() {
        // posted by an older version of the app
        assertFalse(alertStillHolds(BraceState.OFF, deadline, 0L))
    }

    @Test
    fun `an alert mark covers its own break`() {
        val mark = AlertMark(breakStart, 250 * MINUTE_MS)
        assertTrue(mark.covers(breakStart, 250 * MINUTE_MS + 30 * SECOND_MS))
        // the time the braces came off corrected by a minute: still the same break
        assertTrue(mark.covers(breakStart + MINUTE_MS, 251 * MINUTE_MS))
    }

    @Test
    fun `a later break ending at about the same time gets its own alerts`() {
        // braces on for a minute, then off again: the new break ends a minute later
        val mark = AlertMark(breakStart, 250 * MINUTE_MS)
        assertFalse(mark.covers(240 * MINUTE_MS, 251 * MINUTE_MS))
    }

    @Test
    fun `a break end moved by a correction needs a new alert`() {
        val mark = AlertMark(breakStart, 250 * MINUTE_MS)
        assertFalse(mark.covers(breakStart + 10 * MINUTE_MS, 260 * MINUTE_MS))
    }

    @Test
    fun `the limit alert window never opens early`() {
        val at = 250 * MINUTE_MS
        val window = 10 * MINUTE_MS
        assertEquals(at, inexactWindowStart(at, now, window, mayComeEarly = false))
        assertEquals(at - 5 * MINUTE_MS, inexactWindowStart(at, now, window, mayComeEarly = true))
        // and never in the past
        assertEquals(now, inexactWindowStart(now + MINUTE_MS, now, window, mayComeEarly = true))
    }
}
