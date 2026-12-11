package app.clubfootsteps.data

import app.clubfootsteps.domain.BraceEvent
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.DayStats
import app.clubfootsteps.domain.GoalChange
import app.clubfootsteps.domain.MINUTE_MS
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate

/** Human-readable JSON backup and a CSV day table. */
object Backup {
    private const val FORMAT = "clubfoot-steps-backup"
    private const val VERSION = 1

    data class Contents(val data: TrackerData, val settings: AppSettings)

    fun toJson(data: TrackerData, settings: AppSettings): String {
        val root = JSONObject()
        root.put("format", FORMAT)
        root.put("version", VERSION)
        root.put("exportedAt", Instant.now().toString())
        root.put(
            "settings",
            JSONObject()
                .put("childName", settings.childName)
                .put("dayStartHour", settings.dayStartHour)
                .put("reminderMinutes", settings.reminderMinutes)
                .put("notifyAtLimit", settings.notifyAtLimit)
                .put("ongoingNotification", settings.ongoingNotification)
                .put("theme", settings.theme.name)
                .put("palette", settings.palette.name)
                .put("widgetTextOn", settings.widgetTextOn)
                .put("widgetTextOff", settings.widgetTextOff)
                .put("plainControls", settings.plainControls),
        )
        root.put(
            "goals",
            JSONArray(
                data.goals.map {
                    JSONObject().put("from", LocalDate.ofEpochDay(it.fromEpochDay).toString()).put("minutes", it.minutes)
                },
            ),
        )
        root.put(
            "events",
            JSONArray(
                data.events.map {
                    JSONObject()
                        .put("id", it.id)
                        .put("at", it.at)
                        .put("time", Instant.ofEpochMilli(it.at).toString())
                        .put("state", it.state.name)
                },
            ),
        )
        return root.toString(2)
    }

    /** @throws IllegalArgumentException when the text is not a Clubfoot Steps backup. */
    fun fromJson(text: String, current: AppSettings): Contents {
        val root = runCatching { JSONObject(text) }.getOrElse { throw IllegalArgumentException("Not JSON", it) }
        require(root.optString("format") == FORMAT) { "Unknown format" }
        val goals = root.optJSONArray("goals") ?: JSONArray()
        val events = root.optJSONArray("events") ?: JSONArray()
        val s = root.optJSONObject("settings") ?: JSONObject()
        val settings = current.copy(
            childName = s.optString("childName", current.childName),
            dayStartHour = s.optInt("dayStartHour", current.dayStartHour).coerceIn(0, 23),
            reminderMinutes = s.optInt("reminderMinutes", current.reminderMinutes).coerceIn(0, 120),
            notifyAtLimit = s.optBoolean("notifyAtLimit", current.notifyAtLimit),
            ongoingNotification = s.optBoolean("ongoingNotification", current.ongoingNotification),
            theme = runCatching { ThemeMode.valueOf(s.optString("theme")) }.getOrDefault(current.theme),
            palette = runCatching { ColorPalette.valueOf(s.optString("palette")) }.getOrDefault(current.palette),
            widgetTextOn = s.optString("widgetTextOn", current.widgetTextOn).take(WIDGET_TEXT_MAX),
            widgetTextOff = s.optString("widgetTextOff", current.widgetTextOff).take(WIDGET_TEXT_MAX),
            plainControls = s.optBoolean("plainControls", current.plainControls),
            onboardingDone = true,
        )
        val goalList = (0 until goals.length()).map { i ->
            val g = goals.getJSONObject(i)
            GoalChange(LocalDate.parse(g.getString("from")).toEpochDay(), g.getInt("minutes").coerceIn(60, 24 * 60))
        }
        val eventList = (0 until events.length()).map { i ->
            val e = events.getJSONObject(i)
            BraceEvent(e.getString("id"), e.getLong("at"), BraceState.fromName(e.getString("state")))
        }
        return Contents(TrackerData(eventList, goalList), settings)
    }

    /** One row per day, oldest first. */
    fun toCsv(days: List<DayStats>): String = buildString {
        append("date,worn_minutes,off_minutes,not_tracked_minutes,goal_minutes,goal_met\n")
        for (d in days.sortedBy { it.date }) {
            append(d.date).append(',')
            append(d.wornMs / MINUTE_MS).append(',')
            append(d.offMs / MINUTE_MS).append(',')
            append(d.pausedMs / MINUTE_MS).append(',')
            append(d.adjustedGoalMs / MINUTE_MS).append(',')
            append(if (!d.isTracked) "" else if (d.goalMet) "yes" else "no").append('\n')
        }
    }
}
