package com.simple.extradimtile
import android.Manifest
import android.content.pm.PackageManager
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
class ExtraDimTileService : TileService() {
    private var writeError = false
    override fun onStartListening() {
        super.onStartListening()
        writeError = false
        refresh()
    }
    override fun onTileAdded() {
        super.onTileAdded()
        refresh()
    }
    override fun onClick() {
        if (!hasWritePermission()) {
            refresh()
            return
        }
        val target = !ExtraDim.isActivated(this)
        writeError = !ExtraDim.setActivated(this, target)
        refresh()
    }
    private fun hasWritePermission(): Boolean =
        checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED
    private fun refresh() {
        val tile = qsTile ?: return
        tile.label = getString(R.string.tile_label)
        tile.contentDescription = tile.label
        if (!hasWritePermission()) {
            tile.state = Tile.STATE_UNAVAILABLE
            tile.subtitle = getString(R.string.tile_needs_grant)
        } else {
            tile.state =
                if (ExtraDim.isActivated(this)) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            tile.subtitle = if (writeError) getString(R.string.tile_write_failed) else null
        }
        tile.updateTile()
    }
}
