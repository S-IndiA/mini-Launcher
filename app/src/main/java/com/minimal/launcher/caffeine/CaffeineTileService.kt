package com.minimal.launcher.caffeine

import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.minimal.launcher.R

/**
 * Android System Quick Settings tile allowing one-tap Caffeine Mode toggling from
 * anywhere in the notification shade.
 */
class CaffeineTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile(CaffeineController.ensureInitialized(applicationContext))
    }

    override fun onClick() {
        super.onClick()
        CaffeineController.toggle(applicationContext)
        updateTile(CaffeineController.ensureInitialized(applicationContext))
    }

    private fun updateTile(state: CaffeineState) {
        val tile = qsTile ?: return
        tile.icon = Icon.createWithResource(this, R.drawable.ic_caffeine_tile)
        tile.label = "Caffeine"
        tile.state = if (state.enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (state.enabled) state.timeoutLabel() else "Off"
        }
        tile.updateTile()
    }
}
