package com.gondroid.dojolearn.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme

@Composable
fun DojoLearnCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val backgroundColor = if (isHovered) DojoLearnColors.BackgroundCardHover else DojoLearnColors.BackgroundCard

    Card(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(interactionSource = interactionSource, indication = null) { onClick() }
            else Modifier
        ),
        shape = DojoLearnShapes.large,
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = BorderStroke(1.dp, DojoLearnColors.Border)
    ) {
        if (accentColor != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(listOf(accentColor, Color.Transparent))
                    )
            )
        }
        Column(
            modifier = Modifier.padding(DojoLearnDimens.CardPadding),
            content = content
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun DojoLearnCardPreview() {
    DojoLearnTheme {
        DojoLearnCard(
            modifier = Modifier.padding(16.dp),
            accentColor = DojoLearnColors.Accent
        ) {
            Text(text = "Card title", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
            Text(text = "Card body content goes here", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
        }
    }
}
