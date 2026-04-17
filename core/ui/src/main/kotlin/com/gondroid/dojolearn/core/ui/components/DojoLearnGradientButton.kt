package com.gondroid.dojolearn.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

@Composable
fun DojoLearnGradientButton(
    text: String,
    gradient: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(stiffness = 600f),
        label = "btn_scale",
    )
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .fillMaxWidth()
            .height(52.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(DojoLearnShapes.medium)
            .background(gradient)
            .clickable(enabled = enabled, interactionSource = interactionSource, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = DojoLearnTypography.labelLarge.copy(
                color = Color.White,
                fontWeight = FontWeight(600)
            )
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnGradientButtonPreview() {
    DojoLearnTheme {
        DojoLearnGradientButton(
            text = "Iniciar sesión",
            gradient = DojoLearnColors.AccentGradient,
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
