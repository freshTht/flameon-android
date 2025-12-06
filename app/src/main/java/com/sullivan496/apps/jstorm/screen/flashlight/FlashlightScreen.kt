package com.sullivan496.apps.jstorm.screen.flashlight

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.sullivan496.apps.jstorm.R
import com.sullivan496.apps.jstorm.navigation.Screens
import com.sullivan496.apps.jstorm.ui.flashlight.RayEffectSlider
import com.sullivan496.apps.jstorm.utils.TorchController
import kotlin.math.roundToInt

fun CameraCharacteristics?.hasFlash(): Boolean =
    this?.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) ?: false

fun CameraCharacteristics?.isBackFacing(): Boolean =
    this?.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK

@Composable
fun FlashlightScreen(
    backStack: SnapshotStateList<Any>,
) {
    var enableDebugUi by remember { mutableStateOf(false) }

    // TODO: revise this logic (maybe allow in settings?)
    var enableHaptic = true

    var isOn by remember { mutableStateOf(false) }
    var torchStrength by remember { mutableStateOf(0) }

    var torchController by remember { mutableStateOf<TorchController?>(null) }

    var maxTorchStrength = torchController?.maxTorchStrength ?: 0

    var haptic = when {
        enableHaptic -> LocalHapticFeedback.current
        else -> null
    }

    // TODO: is this ok to do?
    val context = LocalContext.current
    LaunchedEffect(context) {
        // TODO: review null handling
        val cameraManager = (context.getSystemService(Context.CAMERA_SERVICE) as CameraManager)
        torchController = TorchController(
            cameraManager,
            onTorchModeChanged = {
                isOn = it
            },
            onTorchStrengthChanged = {
                torchStrength = it
            },
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),

            // TODO: optimize
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val toggleButtonSize = 120.dp

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                RayEffectSlider(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxSize(),
                    toggleButtonSize = toggleButtonSize,
                    isOn = isOn,
                    torchStrength = torchStrength,
                    maxTorchStrength = maxTorchStrength,
                    onChange = {
                        torchController?.torchStrength = it
                    },

                    enableDebugText = enableDebugUi,
                    enableHaptic = enableHaptic,
                )
                FilledIconToggleButton(
                    modifier = Modifier.size(toggleButtonSize),
                    checked = isOn,
                    onCheckedChange = { value ->
                        haptic?.performHapticFeedback(
                            when {
                                value -> HapticFeedbackType.ToggleOn
                                else -> HapticFeedbackType.ToggleOff
                            }
                        )

                        torchController?.isOn = value
                    },
                ) {
                    Icon(
                        when (isOn) {
                            true -> ImageVector.vectorResource(R.drawable.ic_bulb_on)
                            else -> ImageVector.vectorResource(R.drawable.ic_bulb_off)
                        },
                        contentDescription = "Flashlight Toggle",
                        modifier = Modifier.size(40.dp)
                    )

                }
            }
        }

        // Debug Panel
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.End,
            ) {
                FilledIconToggleButton(
//                    modifier = Modifier.size(),
                    checked = enableDebugUi,
                    onCheckedChange = { value ->
                        haptic?.performHapticFeedback(
                            when {
                                value -> HapticFeedbackType.ToggleOn
                                else -> HapticFeedbackType.ToggleOff
                            }
                        )
                        enableDebugUi = value
                    },
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_debug_ui_toggle),
                        contentDescription = "Flashlight Toggle",
                        modifier = Modifier.size(40.dp)
                    )
                }

                IconButton(
                    onClick = {
                        backStack.add(Screens.Settings)
                    },
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_debug_ui_toggle),
                        contentDescription = "Flashlight Toggle",
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            // Bottom Bar
            if (enableDebugUi) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("torchCameraId: ${torchController?.torchCameraId}")
                    Text("torchStrength: $torchStrength / $maxTorchStrength")
                    Slider(
                        value = torchStrength.toFloat(),
                        steps = (maxTorchStrength - 1).coerceAtLeast(0),
                        valueRange = 0f..maxTorchStrength.toFloat(),
                        onValueChange = {
                            torchController?.torchStrength = it.roundToInt()
                        }
                    )
                }
            }
        }
    }
}