package io.github.thewatchacker.spquickadd

import android.app.PendingIntent
import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/** The Quick Settings tile. Tapping it opens the add-task box over whatever is on screen. */
class QuickAddTileService : TileService() {

    override fun onStartListening() {
        val tile = qsTile ?: return
        // Greyed out, rather than failing on tap, when there is nowhere to send a task.
        tile.state = if (Device.hasSuperProductivity(this)) Tile.STATE_INACTIVE else Tile.STATE_UNAVAILABLE
        tile.updateTile()
    }

    override fun onClick() {
        if (isLocked) unlockAndRun { openCapture() } else openCapture()
    }

    private fun openCapture() {
        val intent = Intent(this, CaptureActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val pending = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        // The PendingIntent overload is the only one allowed from Android 14 on.
        startActivityAndCollapse(pending)
    }
}
