package com.gondroid.dojolearn.feature.dashboard.presentation.dashboard.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gondroid.dojolearn.core.ui.components.DojoLearnCard
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.dashboard.domain.model.LearningPackage

@Composable
fun PackageCard(
    learningPackage: LearningPackage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DojoLearnCard(
        modifier = modifier.fillMaxWidth(),
        accentColor = DojoLearnColors.Amber,
        onClick = onClick,
    ) {
        AsyncImage(
            model = learningPackage.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
        )
        Spacer(Modifier.height(DojoLearnDimens.SpacingMd))
        Text(
            text = learningPackage.title,
            style = DojoLearnTypography.titleMedium,
            color = DojoLearnColors.TextPrimary,
            maxLines = 2,
        )
        Spacer(Modifier.height(DojoLearnDimens.SpacingXs))
        Text(
            text = "${learningPackage.items.size} cursos incluidos",
            style = DojoLearnTypography.labelSmall,
            color = DojoLearnColors.TextMuted,
        )
        Spacer(Modifier.height(DojoLearnDimens.SpacingSm))
        learningPackage.items.take(3).forEach { item ->
            Text(
                text = "\u2022 ${item.title}",
                style = DojoLearnTypography.bodySmall,
                color = DojoLearnColors.TextSecondary,
                maxLines = 1,
            )
        }
    }
}
