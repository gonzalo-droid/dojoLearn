package com.gondroid.dojolearn.feature.course.presentation.topic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gondroid.dojolearn.core.ui.components.DojoLearnErrorBanner
import com.gondroid.dojolearn.core.ui.components.DojoLearnGradientButton
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.course.domain.model.Topic

@Composable
fun TopicRoute(
    onBack: () -> Unit,
    viewModel: TopicViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DisposableEffect(uiState.currentTopic?.id) {
        viewModel.onTopicVisible()
        onDispose { viewModel.onTopicHidden() }
    }

    TopicScreen(
        uiState = uiState,
        onBack = onBack,
        onPrevious = viewModel::navigateToPrevious,
        onNext = viewModel::navigateToNext,
        onMarkCompleted = viewModel::markCompleted,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicScreen(
    uiState: TopicUiState,
    onBack: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onMarkCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = DojoLearnColors.Background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.currentTopic?.title ?: "",
                        style = DojoLearnTypography.titleMedium,
                        color = DojoLearnColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBackIosNew,
                            contentDescription = null,
                            tint = DojoLearnColors.TextPrimary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DojoLearnColors.BackgroundSurface,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (uiState.error != null) {
                DojoLearnErrorBanner(
                    message = uiState.error,
                    modifier = Modifier.padding(
                        horizontal = DojoLearnDimens.ScreenPadding,
                        vertical = DojoLearnDimens.SpacingMd,
                    ),
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    uiState.isLoading -> {
                        CircularProgressIndicator(color = DojoLearnColors.Accent)
                    }
                    uiState.currentTopic == null -> {
                        CircularProgressIndicator(color = DojoLearnColors.Accent)
                    }
                    uiState.currentTopic.type == "video" -> {
                        VimeoPlayerView(
                            vimeoId = uiState.currentTopic?.videoUrl?.substringAfterLast("/") ?: "123456789",
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    uiState.currentTopic.type == "html" -> {
                        HtmlContentView(
                            html = "<p>Contenido del tema</p>",
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    uiState.currentTopic.type == "document" -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(DojoLearnDimens.ScreenPadding),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Archivos del tema disponibles pronto",
                                        style = DojoLearnTypography.bodyMedium,
                                        color = DojoLearnColors.TextSecondary,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        CircularProgressIndicator(color = DojoLearnColors.Accent)
                    }
                }
            }

            DojoLearnGradientButton(
                text = if (uiState.isCompleted) "Completado \u2713" else "Marcar como completado",
                gradient = if (uiState.isCompleted) DojoLearnColors.SuccessGradient else DojoLearnColors.AccentGradient,
                enabled = !uiState.isCompleted,
                onClick = onMarkCompleted,
                modifier = Modifier.padding(horizontal = DojoLearnDimens.ScreenPadding, vertical = DojoLearnDimens.SpacingMd),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DojoLearnColors.BackgroundSurface)
                    .padding(horizontal = DojoLearnDimens.SpacingMd, vertical = DojoLearnDimens.SpacingSm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    enabled = uiState.currentIndex > 0,
                    border = BorderStroke(1.dp, DojoLearnColors.Border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DojoLearnColors.TextSecondary,
                        disabledContentColor = DojoLearnColors.TextMuted,
                    ),
                ) {
                    Text(text = "Anterior")
                }

                Text(
                    text = "${uiState.currentIndex + 1} / ${uiState.siblings.size}",
                    style = DojoLearnTypography.bodySmall,
                    color = DojoLearnColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )

                OutlinedButton(
                    onClick = onNext,
                    enabled = uiState.currentIndex < uiState.siblings.lastIndex,
                    border = BorderStroke(1.dp, DojoLearnColors.Border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DojoLearnColors.TextSecondary,
                        disabledContentColor = DojoLearnColors.TextMuted,
                    ),
                ) {
                    Text(text = "Siguiente")
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun TopicScreenPreview() {
    DojoLearnTheme {
        TopicScreen(
            uiState = TopicUiState(
                currentTopic = Topic(
                    id = 1,
                    courseId = 10,
                    parentId = 1,
                    title = "Introducci\u00f3n a Kotlin",
                    order = 1,
                    type = "video",
                    children = emptyList(),
                ),
                siblings = listOf(
                    Topic(
                        id = 1,
                        courseId = 10,
                        parentId = 1,
                        title = "Introducci\u00f3n a Kotlin",
                        order = 1,
                        type = "video",
                        children = emptyList(),
                    ),
                    Topic(
                        id = 2,
                        courseId = 10,
                        parentId = 1,
                        title = "Variables y tipos",
                        order = 2,
                        type = "html",
                        children = emptyList(),
                    ),
                ),
                currentIndex = 0,
            ),
            onBack = {},
            onPrevious = {},
            onNext = {},
            onMarkCompleted = {},
        )
    }
}
