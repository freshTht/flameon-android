package com.sullivan496.apps.jstorm.screen.flashlight

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.sullivan496.apps.jstorm.R
import com.sullivan496.apps.jstorm.ui.flashlight.RayEffectCanvas
import com.sullivan496.apps.jstorm.utils.TorchController
import kotlin.math.roundToInt

fun CameraCharacteristics?.hasFlash(): Boolean =
    this?.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) ?: false

fun CameraCharacteristics?.isBackFacing(): Boolean =
    this?.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashlightScreen() {
    var isOn by remember { mutableStateOf(false) }
    var torchStrength by remember { mutableStateOf(0) }
    var torchStrengthFloat = torchStrength.toFloat()

    var torchController by remember { mutableStateOf<TorchController?>(null) }

    var maxTorchStrength = torchController?.maxTorchStrength ?: 0
//    var sliderState = rememberSliderState(
//        value = torchStrengthFloat,
//        steps = (maxTorchStrength - 1).coerceAtLeast(0),
//        valueRange = 0f..maxTorchStrength.toFloat(),
//    )

//    sliderState.onValueChange = {
//        torchController?.apply { torchStrength = it.toInt() }
//    }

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

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),

            // TODO: optimize
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
//            // TODO: tweak proper color
//            val rayColor = MaterialTheme.colorScheme.primary
//            val dragHandleColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                RayEffectCanvas(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxSize(),
                    isOn = isOn,
                    torchStrengthFloat = torchStrengthFloat,
                    maxTorchStrength = maxTorchStrength,
                )
                FilledIconToggleButton(
                    modifier = Modifier.size(120.dp),
                    checked = isOn,
                    onCheckedChange = { newValue ->
                        torchController?.isOn = newValue
                    },
                ) {
    //                Text(
    //                    text = when {
    //                        isOn -> "ON"
    //                        else -> "OFF"
    //                    }
    //                )
                    Icon(
                        when (isOn) {
                            true -> ImageVector.vectorResource(R.drawable.ic_bulb_on)
                            else -> ImageVector.vectorResource(R.drawable.ic_bulb_off)
                        },
                        contentDescription = "Flashlight Toggle",
    //                    tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )

                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.Bottom,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("torchCameraId: ${torchController?.torchCameraId}")
                Text("torchStrength: $torchStrength / $maxTorchStrength")
                Slider(
                    value = torchStrengthFloat,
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