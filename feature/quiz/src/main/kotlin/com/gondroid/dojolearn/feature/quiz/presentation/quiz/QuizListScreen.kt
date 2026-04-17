package com.gondroid.dojolearn.feature.quiz.presentation.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Quiz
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gondroid.dojolearn.core.ui.components.DojoLearnErrorBanner
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.quiz.domain.model.Quiz

@Composable
fun QuizListRoute(
    courseId: Int,
    onBack: () -> Unit,
    onQuizSelected: (quizId: Int, quizTitle: String) -> Unit,
    viewModel: QuizViewModel = hiltViewModel(),
) {
    val uiState by viewModel.listState.collectAsStateWithLifecycle()

    LaunchedEffect(courseId) { viewModel.loadQuizzes(courseId) }

    QuizListScreen(
        uiState = uiState,
        onBack = onBack,
        onQuizSelected = onQuizSelected,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizListScreen(
    uiState: QuizListUiState,
    onBack: () -> Unit,
    onQuizSelected: (quizId: Int, quizTitle: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Evaluaciones",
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
                uiState.quizzes.isEmpty() -> Text(
                    text = "No hay evaluaciones disponibles",
                    style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextSecondary),
                    modifier = Modifier.align(Alignment.Center),
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(DojoLearnDimens.ScreenPadding),
                    verticalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingMd),
                ) {
                    items(uiState.quizzes) { quiz ->
                        QuizCard(quiz = quiz, onClick = { onQuizSelected(quiz.id, quiz.title) })
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizCard(quiz: Quiz, onClick: () -> Unit) {
    val isCompleted = quiz.status == "completed"
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = DojoLearnShapes.medium,
        colors = CardDefaults.cardColors(containerColor = DojoLearnColors.BackgroundCard),
    ) {
        Column(modifier = Modifier.padding(DojoLearnDimens.SpacingLg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingSm),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Quiz,
                        contentDescription = null,
                        tint = DojoLearnColors.Accent,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = quiz.title,
                        style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                    )
                }
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isCompleted) DojoLearnColors.Success.copy(alpha = 0.15f) else DojoLearnColors.Accent.copy(alpha = 0.15f),
                            shape = DojoLearnShapes.small,
                        )
                        .padding(horizontal = DojoLearnDimens.SpacingSm, vertical = 4.dp),
                ) {
                    Text(
                        text = if (isCompleted) "Completado" else "Pendiente",
                        style = DojoLearnTypography.labelSmall.copy(
                            color = if (isCompleted) DojoLearnColors.Success else DojoLearnColors.Accent,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingSm))

            Row(horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingLg)) {
                Text(
                    text = "${quiz.questionsCount} preguntas",
                    style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextSecondary),
                )
                Text(
                    text = "${quiz.durationSeconds / 60} min",
                    style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextSecondary),
                )
            }

            if (isCompleted && quiz.previousScore != null) {
                Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingSm))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingXs),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = DojoLearnColors.Success,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Puntaje: ${quiz.previousScore.toInt()}%",
                        style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.Success),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun QuizListScreenPreview() {
    DojoLearnTheme {
        QuizListScreen(
            uiState = QuizListUiState(
                quizzes = listOf(
                    Quiz(id = 1, courseId = 10, title = "Quiz 1: Fundamentos", description = "", questionsCount = 5, durationSeconds = 300, status = "pending", previousScore = null),
                    Quiz(id = 2, courseId = 10, title = "Quiz 2: Avanzado", description = "", questionsCount = 5, durationSeconds = 300, status = "completed", previousScore = 80f),
                ),
            ),
            onBack = {},
            onQuizSelected = { _, _ -> },
        )
    }
}
