package com.gondroid.dojolearn.feature.dashboard.presentation.dashboard.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gondroid.dojolearn.core.ui.components.DojoLearnCard
import com.gondroid.dojolearn.core.ui.components.DojoLearnProgressBar
import com.gondroid.dojolearn.core.ui.components.DojoLearnTag
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.dashboard.domain.model.Course

@Composable
fun CourseCard(
    course: Course,
    progress: Float,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DojoLearnCard(
        modifier = modifier.fillMaxWidth(),
        accentColor = accentColor,
        onClick = onClick,
    ) {
        AsyncImage(
            model = course.mainImageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
        )
        Spacer(Modifier.height(DojoLearnDimens.SpacingMd))
        Text(
            text = course.title,
            style = DojoLearnTypography.titleMedium,
            color = DojoLearnColors.TextPrimary,
            maxLines = 2,
        )
        Spacer(Modifier.height(DojoLearnDimens.SpacingXs))
        if (course.category.isNotBlank()) {
            DojoLearnTag(text = course.category)
            Spacer(Modifier.height(DojoLearnDimens.SpacingSm))
        }
        DojoLearnProgressBar(
            percent = progress / 100f,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(DojoLearnDimens.SpacingXs))
        Text(
            text = "${progress.toInt()}% completado",
            style = DojoLearnTypography.labelSmall,
            color = DojoLearnColors.TextMuted,
        )
    }
}
