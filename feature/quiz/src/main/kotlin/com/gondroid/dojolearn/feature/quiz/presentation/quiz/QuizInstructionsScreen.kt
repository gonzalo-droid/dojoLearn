package com.gondroid.dojolearn.feature.quiz.presentation.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.components.DojoLearnErrorBanner
import com.gondroid.dojolearn.core.ui.components.DojoLearnGradientButton
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizInstructionsScreen(
    quizTitle: String,
    uiState: QuizTakingUiState,
    onBack: () -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = quizTitle,
                        style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBack,
                            contentDescription = "Volver",
                            tint = DojoLearnColors.TextPrimary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DojoLearnColors.BackgroundSurface),
            )
        },
        containerColor = DojoLearnColors.Background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(
                    color = DojoLearnColors.Accent,
                    modifier = Modifier.align(Alignment.Center),
                )
                uiState.error != null -> DojoLearnErrorBanner(message = uiState.error)
                uiState.quizDetail != null -> {
                    val detail = uiState.quizDetail
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(DojoLearnDimens.ScreenPadding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))

                        Text(
                            text = "\uD83D\uDCDD",
                            style = DojoLearnTypography.headlineLarge,
                        )

                        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingLg))

                        Text(
                            text = detail.title,
                            style = DojoLearnTypography.headlineMedium.copy(color = DojoLearnColors.TextPrimary),
                        )

                        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingSm))

                        Text(
                            text = detail.description,
                            style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextSecondary),
                        )

                        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = DojoLearnShapes.medium,
                            colors = CardDefaults.cardColors(containerColor = DojoLearnColors.BackgroundCard),
                        ) {
                            Column(modifier = Modifier.padding(DojoLearnDimens.SpacingLg)) {
                                Text(
                                    text = "Detalles",
                                    style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                                )
                                Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingLg),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingXs),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.QuestionAnswer,
                                            contentDescription = null,
                                            tint = DojoLearnColors.Accent,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Column {
                                            Text(
                                                text = "${detail.questions.size}",
                                                style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                                            )
                                            Text(
                                                text = "Preguntas",
                                                style = DojoLearnTypography.labelSmall.copy(color = DojoLearnColors.TextSecondary),
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingXs),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Timer,
                                            contentDescription = null,
                                            tint = DojoLearnColors.Amber,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Column {
                                            Text(
                                                text = "${detail.durationSeconds / 60} min",
                                                style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                                            )
                                            Text(
                                                text = "Duraci\u00f3n",
                                                style = DojoLearnTypography.labelSmall.copy(color = DojoLearnColors.TextSecondary),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = DojoLearnShapes.medium,
                            colors = CardDefaults.cardColors(containerColor = DojoLearnColors.BackgroundCard),
                        ) {
                            Row(
                                modifier = Modifier.padding(DojoLearnDimens.SpacingLg),
                                horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingSm),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = DojoLearnColors.Accent,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "El quiz se enviar\u00e1 autom\u00e1ticamente cuando el tiempo se agote. Puedes navegar entre preguntas antes de enviar.",
                                    style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextSecondary),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        DojoLearnGradientButton(
                            text = "Iniciar evaluaci\u00f3n",
                            gradient = DojoLearnColors.AccentGradient,
                            onClick = onStart,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun QuizInstructionsScreenPreview() {
    DojoLearnTheme {
        QuizInstructionsScreen(
            quizTitle = "Quiz 1: Fundamentos",
            uiState = QuizTakingUiState(
                quizDetail = com.gondroid.dojolearn.feature.quiz.domain.model.QuizDetail(
                    id = 1,
                    courseId = 10,
                    title = "Quiz 1: Fundamentos",
                    description = "Eval\u00faa tus conocimientos b\u00e1sicos del curso",
                    durationSeconds = 300,
                    questions = emptyList(),
                ),
            ),
            onBack = {},
            onStart = {},
        )
    }
}
