package app.clubfootsteps

import android.app.Application
import android.content.Context
import app.clubfootsteps.data.SettingsStore
import app.clubfootsteps.data.TrackerDb
import app.clubfootsteps.data.TrackerRepository
import app.clubfootsteps.system.Notifications
import app.clubfootsteps.system.SystemSync

class ClubfootApplication : Application() {
    lateinit var settings: SettingsStore
        private set
    lateinit var repository: TrackerRepository
        private set

    override fun onCreate() {
        super.onCreate()
        settings = SettingsStore(this)
        repository = TrackerRepository(TrackerDb(this), settings)
        repository.onChanged = { SystemSync.refresh(this) }
        settings.onChanged = { SystemSync.refresh(this) }
        Notifications.createChannels(this)
    }
}

val Context.app: ClubfootApplication get() = applicationContext as ClubfootApplication
