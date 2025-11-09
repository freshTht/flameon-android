package com.sullivan496.apps.jstorm.ui.flashlight

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.center
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun RayEffectSlider(
    isOn: Boolean,
    toggleButtonSize: Dp,

    torchStrength: Int,  // TODO: rename to be generic
    maxTorchStrength: Int,      // TODO: rename to be generic
    onChange: (Int) -> Unit,

    modifier: Modifier = Modifier,
    enableDebugText: Boolean = false,
    enableHaptic: Boolean = true,
) {
    // TODO: tweak proper color
    val rayColor = MaterialTheme.colorScheme.primary
    val dragHandleColor = MaterialTheme.colorScheme.primary

    val strengthRatio = torchStrength.toFloat() / maxTorchStrength

    // Calculations
    var minRadius by remember { mutableFloatStateOf(0f) }
    var maxRadius by remember { mutableFloatStateOf(1f) }
    var handleRadius by remember { mutableFloatStateOf(0f) }
    var _touchRadius by remember { mutableFloatStateOf(Float.NaN) }

    var _internalValueOffset by remember { mutableFloatStateOf(0f) }
    var _internalValue by remember { mutableIntStateOf(0) }

    // Debug values
    var _centerX by remember { mutableIntStateOf(0) }
    var _centerY by remember { mutableIntStateOf(0) }
    var _touchOffsetX by remember { mutableFloatStateOf(0f) }
    var _touchOffsetY by remember { mutableFloatStateOf(0f) }

    var isDragging by remember { mutableStateOf(false) }

    LaunchedEffect(torchStrength, maxTorchStrength) {
        handleRadius = minRadius + ((maxRadius - minRadius) * strengthRatio)
    }

    // Animated Values
    val animStrengthRatio by animateFloatAsState(
        targetValue = when {
            isOn -> strengthRatio.coerceAtLeast(0.01f)
            else -> 0f
        }
    )
    val animIsOn by animateFloatAsState(
        targetValue = when {
            isOn -> 1f
            else -> 0f
        }
    )
    val animDragging by animateFloatAsState(
        targetValue = when {
            isDragging -> 1f
            else -> 0f
        },
        finishedListener = {
            if (!isDragging) {
                // Reset everything
                _touchRadius = Float.NaN
//                handleRadius = minRadius + ((maxRadius - minRadius) * (_internalValue.toFloat() / maxTorchStrength.toFloat()))
                handleRadius = handleRadius
                    .coerceAtLeast(minRadius)
                    .coerceAtMost(maxRadius)
            }
        }
    )

    // TODO: optimize by removing animateFloatAsState()
    val animBaseRayAlpha by animateFloatAsState(
        targetValue = when {
            isOn -> 0.3f + (animStrengthRatio * 0.7f)
            else -> 0f
        },
    )
//    val animBaseRayScale by animateFloatAsState(
//        targetValue = when {
//            isOn -> 1f
//            else -> 0.75f
//        }
//    )
//    val animBaseRayScale = rayScaleOff + ((rayScaleOn - rayScaleOff) * animToggleOffset)
    val animBaseRayScale = animIsOn
    val animInnerRayScale = animIsOn

    val animHandleAlpha = animIsOn * (0.1f + (0.4f * animDragging))
//    val animHandleAlpha by animateFloatAsState(
//        targetValue = when {
//            !isOn -> 0f
//            isDragging -> 0.5f
//            else -> 0.1f
//        }
//    )

//    val animHandleScale = 1f + ((1f - animIsOn) * 0.1f)
//    val animHandleRadius by animateFloatAsState(
//        targetValue = handleRadius * animHandleScale
//    )
    val throttledHandleRadius =
        if (handleRadius > maxRadius) {
            maxRadius + ((handleRadius - maxRadius) / 5f)
        }
        else {
            handleRadius
        }

    val animHandleRadius =
        if (!isDragging && throttledHandleRadius > maxRadius) {
            // already stopped dragging
            maxRadius + (animDragging * (throttledHandleRadius - maxRadius))
        }
        else {
            throttledHandleRadius
        }

    // Canvas Debug Texts
    val textMeasurer = rememberTextMeasurer(cacheSize = 0)  // We can disable implicit caching since we will cache in DrawWithCache
    val debugTextStyle = MaterialTheme.typography.bodySmall

    // Haptic
    val haptic = when {
        enableHaptic -> LocalHapticFeedback.current
        else -> null
    }

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                size.center.let {
                    _centerX = it.x
                    _centerY = it.y
                }
                minRadius = toggleButtonSize.toPx() / 2f
                maxRadius = min(_centerX, _centerY).toFloat()

                interceptOutOfBoundsChildEvents = true
                detectDragGestures (
                    onDragStart = {
                        isDragging = true
                    },
                    onDragEnd = {
                        isDragging = false

                        // Moved to animateState
//                        _touchRadius = Float.NaN
//                        handleRadius = minRadius + ((maxRadius - minRadius) * (_internalValue.toFloat() / maxTorchStrength.toFloat()))
                    },
                    onDrag = { change, dragAmount ->
                        _touchOffsetX = change.position.x
                        _touchOffsetY = change.position.y

                        val diffX = _touchOffsetX - _centerX
                        val diffY = _touchOffsetY - _centerY

                        val newHandleRadius = Offset(diffX, diffY).getDistance()
                        if (!_touchRadius.isNaN()) {
                            val radiusDiff = newHandleRadius - _touchRadius
                            handleRadius = (handleRadius + radiusDiff)

                            _internalValueOffset = ((handleRadius - minRadius) / (maxRadius - minRadius))
                                .coerceIn(0f, 1f)

                            val newHandleValue = (_internalValueOffset * maxTorchStrength).roundToInt()
                            if (newHandleValue != _internalValue) {
                                _internalValue = newHandleValue
                                onChange(newHandleValue)
                                haptic?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                        _touchRadius = newHandleRadius
                    },
                )
            },
    ) {
        val baseRadius = maxRadius * animBaseRayScale
        val innerRadius = minRadius + ((maxRadius - minRadius) * animStrengthRatio)
        val animatedInnerRadius = innerRadius * animInnerRayScale

        if (enableDebugText) {
            val debugText = textMeasurer.measure(
                text = (
                    "Center: ($_centerX, $_centerY)\n"
                            + "Touch Offset: (${_touchOffsetX.fastRoundToInt()}, ${_touchOffsetY.fastRoundToInt()})\n"
                            + "Min/Max Radius: ${minRadius.fastRoundToInt()} ~ ${maxRadius.fastRoundToInt()}\n"
                            + "Touch Radius: ${_touchRadius.fastRoundToInt()}\n"
                            + "\n=======================================\n"
                            + "Handle Radius: ${handleRadius.fastRoundToInt()}\n"
                            + "Internal Value Offset: ${_internalValueOffset}\n"
                            + "Internal Value: ${_internalValue}\n"
                ),
                style = debugTextStyle,
            )
            drawText(debugText, color = rayColor)
        }

        if (baseRadius > 0f) {
            drawCircle(
                radius = baseRadius,
                brush = Brush.radialGradient(
                    listOf(
                        rayColor.copy(alpha = animBaseRayAlpha),
                        rayColor.copy(alpha = 0f)
                    ),
                    radius = baseRadius,
                )
            )
        }

        if (animatedInnerRadius > 0f) {
            // Inner Ray
            drawCircle(
                radius = animatedInnerRadius,
                brush = Brush.radialGradient(
                    0f to rayColor.copy(alpha = 0.5f),
                    1f to rayColor.copy(alpha = 0f),
                    radius = animatedInnerRadius,
                ),
            )

        }
        if (animHandleRadius > 0f) {
            // Draggable Handle
            drawCircle(
                radius = animHandleRadius,
                style = Stroke(
                    width = 3.dp.toPx(),
                ),
                color = dragHandleColor.copy(alpha = animHandleAlpha),
            )
        }

//        drawLine(
//            color = dragHandleColor.copy(alpha = 0.2f),
//            start = center,
//            end = Offset(_touchOffsetX, _touchOffsetY),
//        )
    }
}