package app.clubfootsteps.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Colour palette of the app, in the order the picker shows them. Forest is the original. */
enum class ColorPalette { FOREST, MINT, OCEAN, LAVENDER, RASPBERRY }

data class AppSettings(
    val childName: String = "",
    /** Local hour when a new tracking day starts. */
    val dayStartHour: Int = 0,
    /** Minutes before the end of a break to remind; 0 = off. */
    val reminderMinutes: Int = 15,
    val notifyAtLimit: Boolean = true,
    val ongoingNotification: Boolean = true,
    val onboardingDone: Boolean = false,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val palette: ColorPalette = ColorPalette.FOREST,
    /** The one-time explanation of the "Alarms & reminders" permission has been shown. */
    val exactAlarmAsked: Boolean = false,
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(read())

    val flow: StateFlow<AppSettings> = state.asStateFlow()
    val value: AppSettings get() = state.value

    /** Called after every change, e.g. to reschedule reminders. */
    var onChanged: (() -> Unit)? = null

    fun update(transform: (AppSettings) -> AppSettings) {
        val old = state.value
        val new = transform(old)
        if (new == old) return
        prefs.edit {
            putString(KEY_NAME, new.childName)
            putInt(KEY_DAY_START, new.dayStartHour)
            putInt(KEY_REMINDER, new.reminderMinutes)
            putBoolean(KEY_NOTIFY_LIMIT, new.notifyAtLimit)
            putBoolean(KEY_ONGOING, new.ongoingNotification)
            putBoolean(KEY_ONBOARDING, new.onboardingDone)
            putString(KEY_THEME, new.theme.name)
            putString(KEY_PALETTE, new.palette.name)
            putBoolean(KEY_EXACT_ASKED, new.exactAlarmAsked)
        }
        state.value = new
        onChanged?.invoke()
    }

    fun reset() {
        prefs.edit { clear() }
        state.value = AppSettings()
        onChanged?.invoke()
    }

    private fun read(): AppSettings {
        val defaults = AppSettings()
        return AppSettings(
            childName = prefs.getString(KEY_NAME, defaults.childName) ?: defaults.childName,
            dayStartHour = prefs.getInt(KEY_DAY_START, defaults.dayStartHour),
            reminderMinutes = prefs.getInt(KEY_REMINDER, defaults.reminderMinutes),
            notifyAtLimit = prefs.getBoolean(KEY_NOTIFY_LIMIT, defaults.notifyAtLimit),
            ongoingNotification = prefs.getBoolean(KEY_ONGOING, defaults.ongoingNotification),
            onboardingDone = prefs.getBoolean(KEY_ONBOARDING, defaults.onboardingDone),
            theme = runCatching { ThemeMode.valueOf(prefs.getString(KEY_THEME, null) ?: "") }
                .getOrDefault(defaults.theme),
            palette = runCatching { ColorPalette.valueOf(prefs.getString(KEY_PALETTE, null) ?: "") }
                .getOrDefault(defaults.palette),
            exactAlarmAsked = prefs.getBoolean(KEY_EXACT_ASKED, defaults.exactAlarmAsked),
        )
    }

    private companion object {
        const val KEY_NAME = "child_name"
        const val KEY_DAY_START = "day_start_hour"
        const val KEY_REMINDER = "reminder_minutes"
        const val KEY_NOTIFY_LIMIT = "notify_at_limit"
        const val KEY_ONGOING = "ongoing_notification"
        const val KEY_ONBOARDING = "onboarding_done"
        const val KEY_THEME = "theme"
        const val KEY_PALETTE = "palette"
        const val KEY_EXACT_ASKED = "exact_alarm_asked"
    }
}
