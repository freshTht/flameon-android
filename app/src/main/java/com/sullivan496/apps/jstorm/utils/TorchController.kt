package com.sullivan496.apps.jstorm.utils

import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraManager.TorchCallback
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.sullivan496.apps.jstorm.screen.flashlight.hasFlash
import com.sullivan496.apps.jstorm.screen.flashlight.isBackFacing

class TorchController(
    private val cameraManager: CameraManager,
    private val onTorchModeChanged: (Boolean) -> Unit,
    private val onTorchStrengthChanged: (Int) -> Unit,
) {
    private var _isOn: Boolean = false
    private var _torchStrength: Int? = null

    var isOn: Boolean
        get() = _isOn
        set(value) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (value && torchStrength?.let { it > 0 } == true) {
                    cameraManager.turnOnTorchWithStrengthLevel(torchCameraId!!, torchStrength!!)
                }
                else {
                    cameraManager.setTorchMode(torchCameraId!!, value)
                }
            }
            else {
                cameraManager.setTorchMode(torchCameraId!!, value)
            }
//            onTorchModeChanged(value)           // TODO: remove this debug code

            _isOn = value
        }

    var torchStrength: Int?
        get() = _torchStrength
        set(value) {
            if (value != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (value > 0) {
                        cameraManager.turnOnTorchWithStrengthLevel(torchCameraId!!, value)
                    }
                    else {
                        cameraManager.setTorchMode(torchCameraId!!, false)
                        onTorchStrengthChanged(0)
                    }
                    _torchStrength = value
                }
//                onTorchStrengthChanged(value)   // TODO: remove this debug code
            }
        }

    // TODO: how to handle changes (?)
    val torchCameraId: String? =
        cameraManager.cameraIdList.find { id ->
            val characteristics = cameraManager.getCameraCharacteristics(id)
            characteristics.isBackFacing() && characteristics.hasFlash()
        }

    val maxTorchStrength: Int? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            cameraManager.getCameraCharacteristics(torchCameraId!!)
                .get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL)
        }
        else {
            null
        }

    private val torchCallback = object: TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchCameraId) {
                _isOn = enabled
                onTorchModeChanged(enabled)
            }
        }

        override fun onTorchStrengthLevelChanged(cameraId: String, newStrengthLevel: Int) {
            if (cameraId == torchCameraId) {
                _torchStrength = newStrengthLevel
                onTorchStrengthChanged(newStrengthLevel)
            }
        }
    }

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            _torchStrength = cameraManager.getTorchStrengthLevel(torchCameraId!!).also {
                onTorchStrengthChanged(it)
            }
        }

        // TODO: handle unregistering
        cameraManager.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
    }
}