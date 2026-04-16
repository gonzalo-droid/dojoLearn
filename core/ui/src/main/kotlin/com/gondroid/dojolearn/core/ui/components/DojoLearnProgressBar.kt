package com.gondroid.dojolearn.core.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme

@Composable
fun DojoLearnProgressBar(
    percent: Float,
    color: Color = DojoLearnColors.Accent,
    modifier: Modifier = Modifier,
) {
    val animatedPercent by animateFloatAsState(
        targetValue = percent.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "progress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(DojoLearnDimens.ProgressBarHeight)
            .clip(RoundedCornerShape(3.dp))
            .background(DojoLearnColors.BackgroundSurface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedPercent)
                .fillMaxHeight()
                .clip(RoundedCornerShape(3.dp))
                .background(
                    Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.67f)))
                )
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnProgressBarPreview() {
    DojoLearnTheme {
        DojoLearnProgressBar(
            percent = 0.72f,
            modifier = Modifier.padding(16.dp)
        )
    }
}
