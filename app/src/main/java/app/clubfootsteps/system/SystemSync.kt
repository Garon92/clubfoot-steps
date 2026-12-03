package app.clubfootsteps.system

import android.content.Context
import app.clubfootsteps.app
import app.clubfootsteps.tile.BraceTileService
import app.clubfootsteps.widget.BraceWidget

/** Brings alarms, the ongoing notification, widgets and the tile in line with the current records. */
object SystemSync {
    fun refresh(context: Context) {
        val app = context.app
        val status = app.repository.status()
        val settings = app.settings.value
        Alarms.reschedule(context, status, settings)
        Notifications.updateStatus(context, status, settings)
        Notifications.cancelStaleAlert(context, status)
        BraceWidget.updateAll(context)
        BraceTileService.requestUpdate(context)
    }
}
