package app.clubfootsteps.tile

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import app.clubfootsteps.R
import app.clubfootsteps.app
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.util.Format

/** Quick Settings tile: one tap puts the braces on or takes them off. */
class BraceTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        render()
    }

    override fun onClick() {
        super.onClick()
        app.repository.toggle()
        render()
    }

    private fun render() {
        val tile = qsTile ?: return
        val status = app.repository.status()
        tile.icon = Icon.createWithResource(this, R.drawable.ic_stat_steps)
        tile.label = getString(R.string.tile_label)
        tile.state = if (status.state == BraceState.ON) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = when (status.state) {
                BraceState.ON -> getString(R.string.tile_on)
                BraceState.OFF -> getString(R.string.tile_off_until, Format.clock(this, status.offDeadline ?: status.now))
                BraceState.PAUSED -> getString(R.string.tile_paused)
            }
        }
        tile.updateTile()
    }

    companion object {
        fun requestUpdate(context: Context) {
            runCatching {
                requestListeningState(context, ComponentName(context, BraceTileService::class.java))
            }
        }

        /** Android 13+: asks the system to add the tile, without sending the user to edit Quick Settings. */
        fun requestAdd(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
            val manager = context.getSystemService(StatusBarManager::class.java) ?: return false
            manager.requestAddTileService(
                ComponentName(context, BraceTileService::class.java),
                context.getString(R.string.tile_label),
                Icon.createWithResource(context, R.drawable.ic_stat_steps),
                context.mainExecutor,
            ) { }
            return true
        }
    }
}
