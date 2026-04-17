package com.gondroid.dojolearn.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun StaggeredItem(
    index: Int,
    baseDelayMs: Long = 80L,
    durationMs: Int = 400,
    slideOffsetDp: Int = 24,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * baseDelayMs)
        visible = true
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMs),
        label = "stagger_alpha_$index",
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else slideOffsetDp.toFloat(),
        animationSpec = tween(durationMs),
        label = "stagger_y_$index",
    )
    Box(
        modifier = Modifier
            .alpha(alpha)
            .offset(y = offsetY.dp),
    ) {
        content()
    }
}
