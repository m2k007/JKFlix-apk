package com.jkflix.app

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.random.Random

val LocalVisuals = compositionLocalOf { Visuals() }

/** False when the user or the system turned animation off. */
@Composable
private fun animationAllowed(): Boolean {
    val resolver = LocalContext.current.contentResolver
    val systemScale = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    return LocalVisuals.current.animation && systemScale > 0f
}

/** A 0..1 value that loops; stays at 0 when animation is off. */
@Composable
private fun loop(baseMillis: Int, reverse: Boolean): State<Float> {
    if (!animationAllowed()) return remember { mutableFloatStateOf(0f) }
    val millis = (baseMillis / (0.4f + LocalVisuals.current.speed)).toInt()
    return rememberInfiniteTransition(label = "loop").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(millis, easing = LinearEasing),
            if (reverse) RepeatMode.Reverse else RepeatMode.Restart,
        ),
        label = "value",
    )
}

/** Animated ARGB border. Each element gets its own hue and timing. */
fun Modifier.argbBorder(radius: Int = 18): Modifier = composed {
    val startHue = remember { Random.nextFloat() * 360f }
    val duration = remember { Random.nextInt(5000, 11000) }
    val t by loop(duration, reverse = true)
    val alpha = 0.25f + 0.6f * LocalVisuals.current.intensity
    val hue = (startHue + t * 140f) % 360f
    border(
        1.5.dp,
        Brush.linearGradient(
            listOf(
                Color.hsv(hue, 0.75f, 1f, alpha),
                Color.hsv((hue + 90f) % 360f, 0.75f, 1f, alpha),
            )
        ),
        RoundedCornerShape(radius.dp),
    )
}

private data class Star(val x: Float, val y: Float, val size: Float, val phase: Float)

@Composable
fun GalaxyBackground() {
    val stars = remember {
        List(140) { Star(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 2.5f + 0.5f, Random.nextFloat()) }
    }
    val drift = loop(90_000, reverse = false)
    val showStars = LocalVisuals.current.stars
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Color(0xFF05030D))
        drawCircle(
            Brush.radialGradient(
                listOf(Color(0x55B3001E), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.2f),
                radius = size.width,
            ),
            radius = size.width,
            center = Offset(size.width * 0.15f, size.height * 0.2f),
        )
        drawCircle(
            Brush.radialGradient(
                listOf(Color(0x443A1C8C), Color.Transparent),
                center = Offset(size.width * 0.9f, size.height * 0.75f),
                radius = size.width,
            ),
            radius = size.width,
            center = Offset(size.width * 0.9f, size.height * 0.75f),
        )
        if (showStars) {
            // Reading the value here redraws the canvas without recomposing.
            val t = drift.value
            stars.forEach {
                val y = (it.y + t) % 1f
                val twinkle = kotlin.math.abs(((it.phase + t * 30f) % 1f) - 0.5f) * 2f
                drawCircle(
                    Color.White.copy(alpha = 0.2f + 0.6f * twinkle),
                    radius = it.size,
                    center = Offset(it.x * size.width, y * size.height),
                )
            }
        }
    }
}
