package com.sullivan496.apps.jstorm.tiles

import android.content.Context
import android.graphics.drawable.Icon
import android.hardware.camera2.CameraManager
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.sullivan496.apps.jstorm.R
import com.sullivan496.apps.jstorm.utils.TorchController

fun Boolean.toTileState(): Int =
    when (this) {
        true -> Tile.STATE_ACTIVE
        false -> Tile.STATE_INACTIVE
    }

class FlameOnTileService: TileService() {
    private var torchController: TorchController? = null

    private val activeIcon: Icon by lazy {
        Icon.createWithResource(this, R.drawable.ic_bulb_on)
    }
    private val inactiveIcon: Icon by lazy {
        Icon.createWithResource(this, R.drawable.ic_bulb_off)
    }

    override fun onStartListening() {
        super.onStartListening()
        val cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        torchController = TorchController(
            cameraManager,
            onTorchModeChanged = {
                qsTile.state = it.toTileState()
                qsTile.updateTile()
            },
            onTorchStrengthChanged = {
                // TODO: handle this
            }
        )
    }

    override fun onClick() {
        qsTile.state = when (qsTile.state) {
            Tile.STATE_ACTIVE -> Tile.STATE_INACTIVE
            else -> Tile.STATE_ACTIVE
//            Tile.STATE_INACTIVE -> Tile.STATE_ACTIVE
//            else -> qsTile.state
        }
        qsTile.icon = when (qsTile.state) {
            Tile.STATE_ACTIVE -> activeIcon
            else -> inactiveIcon
        }
        qsTile.updateTile()

        torchController?.let {
            it.isOn = qsTile.state == Tile.STATE_ACTIVE
        }
    }
}