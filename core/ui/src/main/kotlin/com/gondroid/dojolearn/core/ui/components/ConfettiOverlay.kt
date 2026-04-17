package com.gondroid.dojolearn.core.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class Particle(
    val x: Float,
    val startY: Float,
    val size: Float,
    val color: Color,
    val speed: Float,
    val wobble: Float,
)

private val confettiColors = listOf(
    Color(0xFF6C63FF), Color(0xFF4ECDC4), Color(0xFFFF6B6B),
    Color(0xFFFFB347), Color(0xFFFFD700), Color(0xFF00CED1),
)

@Composable
fun ConfettiOverlay(
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!active) return

    val particleCount = 60
    val particles = remember {
        List(particleCount) {
            Particle(
                x = Random.nextFloat(),
                startY = Random.nextFloat() * -0.3f,
                size = Random.nextFloat() * 12f + 6f,
                color = confettiColors.random(),
                speed = Random.nextFloat() * 0.003f + 0.002f,
                wobble = Random.nextFloat() * 2f - 1f,
            )
        }
    }

    var elapsed by remember { mutableStateOf(0f) }
    LaunchedEffect(active) {
        val startTime = System.currentTimeMillis()
        while (elapsed < 3f) {
            delay(16L)
            elapsed = (System.currentTimeMillis() - startTime) / 1000f
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEach { p ->
            val y = (p.startY + elapsed * p.speed * size.height * 0.8f)
                .coerceAtMost(size.height + 20f)
            val x = p.x * size.width + kotlin.math.sin(elapsed * 3f + p.wobble * 5f) * 30f
            val alpha = if (elapsed > 2.5f) ((3f - elapsed) / 0.5f).coerceIn(0f, 1f) else 1f
            drawCircle(
                color = p.color.copy(alpha = alpha),
                radius = p.size,
                center = Offset(x, y),
            )
        }
    }
}
