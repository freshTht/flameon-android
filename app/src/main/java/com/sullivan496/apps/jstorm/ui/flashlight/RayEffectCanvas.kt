package com.sullivan496.apps.jstorm.ui.flashlight

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp

@Composable
fun RayEffectCanvas(
    isOn: Boolean,
    torchStrengthFloat: Float,
    maxTorchStrength: Int,
    modifier: Modifier = Modifier,
) {
    // TODO: tweak proper color
    val rayColor = MaterialTheme.colorScheme.primary
    val dragHandleColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)

    val torchStrengthRatio = torchStrengthFloat / maxTorchStrength

    val animatedStrengthRatio by animateFloatAsState(
        targetValue = when {
            isOn -> torchStrengthRatio.coerceAtLeast(0.01f)
            else -> 0f
        }
    )
    val baseRayAlpha by animateFloatAsState(
        targetValue = when {
            isOn -> 0.3f + (animatedStrengthRatio / 2)
            else -> 0f
        },
    )
    val baseRaySize by animateFloatAsState(
        targetValue = when {
            isOn -> 1f
            else -> 0.75f
        }
    )
    val innerRaySize by animateFloatAsState(
        targetValue = when {
            isOn -> 1f
            else -> 0f
        }
    )
//                val radius by animateFloatAsState (
//                    targetValue = (size.minDimension / 2) * torchStrengthRatio).coerceAtLeast(1f)
//                )

    var dragOffsetX by remember { mutableStateOf(0f) }
    var dragOffsetY by remember { mutableStateOf(0f) }

    // Canvas Debug Texts
    val textMeasurer = rememberTextMeasurer(cacheSize = 0)  // We can disable implicit caching since we will cache in DrawWithCache
    val localTextStyle = LocalTextStyle.current  // Apply the current text style from theme, otherwise TextStyle.Default will be used.

    // Ray Effect
    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    dragOffsetX += dragAmount.x
                    dragOffsetY += dragAmount.y
                }
            },
    ) {
        val maxRadius = size.minDimension / 2
        var baseRadius = maxRadius * baseRaySize
        val innerRadius = (maxRadius * animatedStrengthRatio)
        val animatedInnerRadius = innerRadius * innerRaySize

//                    val baseRayAlpha = when {
//                        isOn -> 0.2f * torchStrengthRatio
//                        else -> 0f
//                    }
        val debugText = textMeasurer.measure(
            text = "dragOffset: ($dragOffsetX, $dragOffsetY)",
            style = localTextStyle,
        )
        drawText(debugText, color = rayColor)
        drawCircle(
            radius = baseRadius,
            brush = Brush.radialGradient(
                listOf(
                    rayColor.copy(alpha = baseRayAlpha),
                    rayColor.copy(alpha = 0f)
                ),
                radius = baseRadius,
            )
        )

//                    val brightRadius = innerRadius * innerRaySize
//                        .coerceAtLeast(1f)
        if (animatedInnerRadius > 0) {
            // Inner Ray
            drawCircle(
                radius = animatedInnerRadius,
                brush = Brush.radialGradient(
                    0f to rayColor.copy(alpha = 0.5f),
                    1f to rayColor.copy(alpha = 0f),
                    radius = animatedInnerRadius,
                ),
            )

            // Draggable Handle
            drawCircle(
                radius = animatedInnerRadius,
                style = Stroke(
                    width = 2.dp.toPx(),
                ),
                color = dragHandleColor,
            )
        }

    }
}