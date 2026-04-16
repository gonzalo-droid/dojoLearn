package com.gondroid.dojolearn.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme

@Composable
fun GlowOrb(
    color: Color,
    size: Dp,
    offsetX: Dp,
    offsetY: Dp,
    alpha: Float = 0.08f,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .offset(x = offsetX, y = offsetY)
            .size(size)
            .blur(40.dp)
            .background(
                brush = Brush.radialGradient(
                    listOf(color.copy(alpha = alpha), Color.Transparent)
                ),
                shape = CircleShape
            )
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun GlowOrbPreview() {
    DojoLearnTheme {
        Box(modifier = Modifier.size(200.dp).padding(16.dp)) {
            GlowOrb(
                color = DojoLearnColors.Accent,
                size = 200.dp,
                offsetX = (-40).dp,
                offsetY = (-40).dp,
                alpha = 0.15f
            )
        }
    }
}
