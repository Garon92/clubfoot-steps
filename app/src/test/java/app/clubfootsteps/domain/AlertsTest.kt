package app.clubfootsteps.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
}
