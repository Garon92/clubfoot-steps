package app.clubfootsteps.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class TrackerTest {
    private val zone = ZoneId.of("Europe/Prague")
    private var nextId = 0
    private fun id() = "e${nextId++}"

    private fun at(date: String, time: String): Long =
        ZonedDateTime.of(LocalDate.parse(date), LocalTime.parse(time), zone).toInstant().toEpochMilli()

    private fun ev(date: String, time: String, state: BraceState) = BraceEvent(id(), at(date, time), state)

    private fun goal(hours: Int, from: String = "2026-01-01") =
        listOf(GoalChange(LocalDate.parse(from).toEpochDay(), hours * 60))

    @Test
    fun `day boundaries at midnight`() {
        val clock = DayClock(zone, 0)
        assertEquals(LocalDate.parse("2026-12-03"), clock.dayOf(at("2026-12-03", "00:00")))
        assertEquals(LocalDate.parse("2026-12-02"), clock.dayOf(at("2026-12-02", "23:59")))
        assertEquals(24 * HOUR_MS, clock.lengthOf(LocalDate.parse("2026-12-03")))
    }

    @Test
    fun `daylight saving days are 23 and 25 hours long`() {
        val clock = DayClock(zone, 0)
        assertEquals(23 * HOUR_MS, clock.lengthOf(LocalDate.parse("2026-03-29")))
        assertEquals(25 * HOUR_MS, clock.lengthOf(LocalDate.parse("2026-10-25")))
    }

    @Test
    fun `evening day start is labelled by the end date`() {
        val clock = DayClock(zone, 18)
        // Wednesday 19:00 already belongs to Thursday's day (Wed 18:00 – Thu 18:00).
        assertEquals(LocalDate.parse("2026-12-03"), clock.dayOf(at("2026-12-02", "19:00")))
        assertEquals(LocalDate.parse("2026-12-03"), clock.dayOf(at("2026-12-03", "17:59")))
        assertEquals(at("2026-12-02", "18:00"), clock.startOf(LocalDate.parse("2026-12-03")))
    }

    @Test
    fun `morning day start is labelled by the start date`() {
        val clock = DayClock(zone, 7)
        assertEquals(LocalDate.parse("2026-12-02"), clock.dayOf(at("2026-12-03", "06:59")))
        assertEquals(LocalDate.parse("2026-12-03"), clock.dayOf(at("2026-12-03", "07:00")))
    }

    @Test
    fun `segments merge equal states and start paused`() {
        val timeline = Timeline(
            listOf(
                ev("2026-12-03", "08:00", BraceState.ON),
                ev("2026-12-03", "09:00", BraceState.ON),
                ev("2026-12-03", "10:00", BraceState.OFF),
            ),
        )
        val segments = timeline.segments(at("2026-12-03", "07:00"), at("2026-12-03", "11:00"))
        assertEquals(listOf(BraceState.PAUSED, BraceState.ON, BraceState.OFF), segments.map { it.state })
        assertEquals(2 * HOUR_MS, segments[1].duration)
        assertEquals(at("2026-12-03", "08:00"), timeline.runStart(at("2026-12-03", "09:30")))
    }

    @Test
    fun `screenshot scenario - 18 h goal, braces off since 07_23`() {
        // Day starts at 18:00; braces were on all night and taken off at 07:23.
        val tracker = Tracker(
            listOf(
                ev("2026-12-02", "17:00", BraceState.ON),
                ev("2026-12-03", "07:23", BraceState.OFF),
            ),
            goal(18),
            DayClock(zone, 18),
        )
        val now = at("2026-12-03", "07:58") + 11 * SECOND_MS
        val status = tracker.liveStatus(now)
        assertEquals(BraceState.OFF, status.state)
        assertEquals(13 * HOUR_MS + 23 * MINUTE_MS, status.today.wornMs)
        assertEquals(35 * MINUTE_MS + 11 * SECOND_MS, status.today.offMs)
        assertEquals(4 * HOUR_MS + 37 * MINUTE_MS, status.wearRemainingMs)
        // 6 h allowance − 35 min 11 s already used = 5 h 24 min 49 s.
        assertEquals(5 * HOUR_MS + 24 * MINUTE_MS + 49 * SECOND_MS, status.offRemainingMs)
        assertEquals(at("2026-12-03", "13:23"), status.offDeadline)
        assertFalse(status.isOverLimit)
    }

    @Test
    fun `23 h regime - bath break of one hour`() {
        val tracker = Tracker(
            listOf(ev("2026-12-02", "20:00", BraceState.ON), ev("2026-12-03", "19:00", BraceState.OFF)),
            goal(23),
            DayClock(zone, 0),
        )
        val status = tracker.liveStatus(at("2026-12-03", "19:10"))
        assertEquals(at("2026-12-03", "20:00"), status.offDeadline)
        assertEquals(50 * MINUTE_MS, status.offRemainingMs)

        val late = tracker.liveStatus(at("2026-12-03", "20:15"))
        assertTrue(late.isOverLimit)
        assertEquals(-15 * MINUTE_MS, late.offRemainingMs)
    }

    @Test
    fun `while braces are on the goal eta and hypothetical deadline are known`() {
        val tracker = Tracker(
            listOf(ev("2026-12-03", "00:00", BraceState.ON), ev("2026-12-03", "08:00", BraceState.OFF), ev("2026-12-03", "09:00", BraceState.ON)),
            goal(18),
            DayClock(zone, 0),
        )
        val status = tracker.liveStatus(at("2026-12-03", "12:00"))
        // Worn 8 h + 3 h = 11 h → 7 h left → goal at 19:00.
        assertEquals(at("2026-12-03", "19:00"), status.goalEta)
        // If taken off now: 24:00 − 7 h = 17:00.
        assertEquals(at("2026-12-03", "17:00"), status.offDeadline)
        assertNull(tracker.liveStatus(at("2026-12-03", "19:30")).goalEta)
    }

    @Test
    fun `after reaching the goal the deadline moves into tomorrow`() {
        val tracker = Tracker(
            listOf(ev("2026-12-02", "12:00", BraceState.ON), ev("2026-12-03", "22:00", BraceState.OFF)),
            goal(18),
            DayClock(zone, 0),
        )
        val status = tracker.liveStatus(at("2026-12-03", "22:30"))
        assertTrue(status.goalReached)
        // Tomorrow allows 6 hours off, counted from midnight.
        assertEquals(at("2026-12-04", "06:00"), status.offDeadline)
    }

    @Test
    fun `partly tracked first day scales the goal`() {
        val tracker = Tracker(listOf(ev("2026-12-03", "14:00", BraceState.OFF)), goal(18), DayClock(zone, 0))
        val status = tracker.liveStatus(at("2026-12-03", "14:00"))
        // 10 of 24 hours tracked → goal 7 h 30 min, allowance 2 h 30 min.
        assertEquals(7 * HOUR_MS + 30 * MINUTE_MS, status.today.adjustedGoalMs)
        assertEquals(at("2026-12-03", "16:30"), status.offDeadline)
    }

    @Test
    fun `paused tracking has no deadline and excludes days`() {
        val tracker = Tracker(
            listOf(ev("2026-12-01", "00:00", BraceState.ON), ev("2026-12-02", "00:00", BraceState.PAUSED)),
            goal(23),
            DayClock(zone, 0),
        )
        val status = tracker.liveStatus(at("2026-12-03", "10:00"))
        assertNull(status.offDeadline)
        val history = tracker.history(at("2026-12-03", "10:00"))
        assertEquals(3, history.size)
        assertFalse(history[0].isTracked)
        assertTrue(history[2].goalMet)
        assertEquals(1, Tracker.summarize(history)!!.trackedDays)
    }

    @Test
    fun `goal history applies per day`() {
        val goals = listOf(
            GoalChange(LocalDate.parse("2026-11-01").toEpochDay(), 23 * 60),
            GoalChange(LocalDate.parse("2026-12-01").toEpochDay(), 18 * 60),
        )
        val tracker = Tracker(emptyList(), goals, DayClock(zone, 0))
        assertEquals(23 * 60, tracker.goalMinutesFor(LocalDate.parse("2026-11-30")))
        assertEquals(18 * 60, tracker.goalMinutesFor(LocalDate.parse("2026-12-01")))
        assertEquals(23 * 60, tracker.goalMinutesFor(LocalDate.parse("2026-10-01")))
    }

    @Test
    fun `goal met within a minute of tolerance`() {
        val tracker = Tracker(
            listOf(ev("2026-12-01", "00:00", BraceState.ON), ev("2026-12-01", "05:59", BraceState.OFF), ev("2026-12-01", "12:00", BraceState.ON)),
            goal(18),
            DayClock(zone, 0),
        )
        val day = tracker.dayStats(LocalDate.parse("2026-12-01"), at("2026-12-05", "00:00"))
        assertEquals(17 * HOUR_MS + 59 * MINUTE_MS, day.wornMs)
        assertTrue(day.goalMet)
    }

    @Test
    fun `widget shows the time left without braces until it is used up, then rests until 6_00`() {
        // 23 h a day: one hour without braces, used up by a bath from 18:00 to 19:00.
        val tracker = Tracker(
            listOf(
                ev("2026-12-02", "20:00", BraceState.ON),
                ev("2026-12-03", "18:00", BraceState.OFF),
                ev("2026-12-03", "19:00", BraceState.ON),
            ),
            goal(23),
            DayClock(zone, 0),
        )
        val beforeBath = tracker.liveStatus(at("2026-12-03", "17:00"))
        assertNull(beforeBath.restUntil)
        assertEquals(HOUR_MS, beforeBath.offRemainingMs)
        assertNull(tracker.liveStatus(at("2026-12-03", "18:30")).restUntil) // braces off: the countdown runs

        val afterBath = tracker.liveStatus(at("2026-12-03", "19:00"))
        assertEquals(at("2026-12-04", "06:00"), afterBath.restUntil)
        // A new day starts at midnight, but the widget still rests until the morning.
        assertEquals(at("2026-12-04", "06:00"), tracker.liveStatus(at("2026-12-04", "03:00")).restUntil)
        assertNull(tracker.liveStatus(at("2026-12-04", "06:00")).restUntil)
    }

    @Test
    fun `widget rests once the goal is met and wakes when the braces come off`() {
        // 12 h a day: worn until 7:00 and again from 17:00, so the goal is met at 22:00.
        val tracker = Tracker(
            listOf(
                ev("2026-12-02", "20:00", BraceState.ON),
                ev("2026-12-03", "07:00", BraceState.OFF),
                ev("2026-12-03", "17:00", BraceState.ON),
            ),
            goal(12),
            DayClock(zone, 0),
        )
        val night = tracker.liveStatus(at("2026-12-03", "22:30"))
        assertTrue(night.goalReached)
        assertEquals(at("2026-12-04", "06:00"), night.restUntil)
        // Still before the goal: the widget shows the time left without braces.
        assertNull(tracker.liveStatus(at("2026-12-03", "21:00")).restUntil)

        val offAtNight = Tracker(
            tracker.timeline.events + ev("2026-12-03", "23:00", BraceState.OFF),
            goal(12),
            DayClock(zone, 0),
        )
        assertNull(offAtNight.liveStatus(at("2026-12-03", "23:10")).restUntil)
    }

    @Test
    fun `widget morning follows a day that starts later than 6_00`() {
        // The day starts at 8:00: the time without braces is back only then.
        val tracker = Tracker(
            listOf(
                ev("2026-12-02", "20:00", BraceState.ON),
                ev("2026-12-03", "10:00", BraceState.OFF),
                ev("2026-12-03", "11:00", BraceState.ON),
            ),
            goal(23),
            DayClock(zone, 8),
        )
        assertEquals(at("2026-12-04", "08:00"), tracker.liveStatus(at("2026-12-03", "12:00")).restUntil)
        assertNull(tracker.liveStatus(at("2026-12-04", "08:00")).restUntil)
    }

    @Test
    fun `widget rest after an evening day start lasts until the next day starts`() {
        // The day starts at 18:00; its hour without braces is used up by 19:00.
        val tracker = Tracker(
            listOf(
                ev("2026-12-02", "12:00", BraceState.ON),
                ev("2026-12-02", "18:00", BraceState.OFF),
                ev("2026-12-02", "19:00", BraceState.ON),
            ),
            goal(23),
            DayClock(zone, 18),
        )
        assertEquals(at("2026-12-03", "18:00"), tracker.liveStatus(at("2026-12-02", "20:00")).restUntil)
        // The new day's hour is there from its start, evening or not.
        assertNull(tracker.liveStatus(at("2026-12-03", "18:30")).restUntil)
    }
}
