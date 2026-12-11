package app.clubfootsteps.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.clubfootsteps.ClubfootApplication
import app.clubfootsteps.data.ColorPalette
import app.clubfootsteps.data.ThemeMode
import app.clubfootsteps.domain.BraceEvent
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.GoalChange
import app.clubfootsteps.domain.MINUTE_MS
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import kotlin.random.Random

/**
 * Debug builds only. Replaces all data with a believable few weeks of brace wear,
 * for trying the app out and for store screenshots:
 *
 *   adb shell am broadcast -a app.clubfootsteps.debug.SEED_DEMO -p app.clubfootsteps.debug \
 *       [--es name Ema] [--ei days 21] [--ei goalHours 18] [--ei offAgoMinutes 35]
 *
 * offAgoMinutes: today's braces came off that many minutes ago; a negative value keeps them on.
 *
 * It also switches the theme, for looking at the themes on an emulator:
 *
 *   adb shell am broadcast -a app.clubfootsteps.debug.SET_LOOK -p app.clubfootsteps.debug \
 *       [--es palette HEARTS] [--es theme DARK] [--ez plain true]
 */
class DemoDataReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as ClubfootApplication
        if (intent.action == "app.clubfootsteps.debug.SET_LOOK") {
            val palette = intent.getStringExtra("palette")?.let { ColorPalette.valueOf(it) }
            val theme = intent.getStringExtra("theme")?.let { ThemeMode.valueOf(it) }
            val plain = if (intent.hasExtra("plain")) intent.getBooleanExtra("plain", false) else null
            app.settings.update { it.copy(palette = palette ?: it.palette, theme = theme ?: it.theme, plainControls = plain ?: it.plainControls) }
            return
        }
        val name = intent.getStringExtra("name") ?: "Ema"
        val days = intent.getIntExtra("days", 21).coerceIn(1, 400)
        val goalHours = intent.getIntExtra("goalHours", 18).coerceIn(1, 23)
        val offAgo = intent.getIntExtra("offAgoMinutes", 35)

        val zone = ZoneId.systemDefault()
        val now = System.currentTimeMillis()
        val today = LocalDate.now(zone)
        val first = today.minusDays(days.toLong())
        val random = Random(7)
        val events = mutableListOf<BraceEvent>()

        fun at(day: LocalDate, minuteOfDay: Int) =
            day.atStartOfDay(zone).toInstant().toEpochMilli() + minuteOfDay * MINUTE_MS

        fun add(time: Long, state: BraceState) {
            events += BraceEvent(UUID.randomUUID().toString(), time, state)
        }

        fun jitter(range: Int) = random.nextInt(-range, range + 1)

        // Tracking began on the evening before the first full day.
        add(at(first.minusDays(1), 20 * 60), BraceState.ON)
        var day = first
        while (!day.isAfter(today)) {
            val longBreak = random.nextInt(10) == 0 // now and then a day runs short of the goal
            val bath = 7 * 60 + jitter(20)
            val play = 12 * 60 + 30 + jitter(30)
            val evening = 18 * 60 + jitter(20)
            add(at(day, bath), BraceState.OFF)
            add(at(day, bath + 80 + jitter(15)), BraceState.ON)
            add(at(day, play), BraceState.OFF)
            add(at(day, play + 90 + jitter(20) + if (longBreak) 170 else 0), BraceState.ON)
            add(at(day, evening), BraceState.OFF)
            add(at(day, evening + 75 + jitter(15)), BraceState.ON)
            day = day.plusDays(1)
        }

        // Today: nothing from the future, and the braces came off [offAgo] minutes ago.
        val cut = if (offAgo >= 0) now - offAgo * MINUTE_MS else now
        val kept = events.filter { it.at < cut }.toMutableList()
        if (offAgo >= 0 && kept.lastOrNull()?.state != BraceState.OFF) {
            kept += BraceEvent(UUID.randomUUID().toString(), cut, BraceState.OFF)
        }

        app.settings.update {
            it.copy(childName = name, onboardingDone = true, dayStartHour = 0)
        }
        app.repository.replaceAll(kept, listOf(GoalChange(first.minusDays(1).toEpochDay(), goalHours * 60)))
    }
}
