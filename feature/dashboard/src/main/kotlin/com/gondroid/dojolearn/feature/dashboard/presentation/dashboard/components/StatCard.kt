package com.gondroid.dojolearn.feature.dashboard.presentation.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

data class StatCardData(
    val emoji: String,
    val value: String,
    val label: String,
    val gradient: Brush,
)

@Composable
fun StatCard(
    data: StatCardData,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(
                brush = data.gradient,
                shape = DojoLearnShapes.large,
            )
            .padding(DojoLearnDimens.SpacingLg),
    ) {
        Text(
            text = data.emoji,
            style = DojoLearnTypography.headlineSmall,
        )
        Spacer(Modifier.height(DojoLearnDimens.SpacingSm))
        Text(
            text = data.value,
            style = DojoLearnTypography.headlineMedium,
            color = Color.White,
        )
        Text(
            text = data.label,
            style = DojoLearnTypography.labelSmall,
            color = Color.White.copy(alpha = 0.8f),
        )
    }
}
