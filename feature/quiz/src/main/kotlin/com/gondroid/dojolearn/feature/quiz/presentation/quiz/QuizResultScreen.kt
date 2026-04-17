package com.gondroid.dojolearn.feature.quiz.presentation.quiz

import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.components.DojoLearnGradientButton
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.quiz.domain.model.AnswerResult
import com.gondroid.dojolearn.feature.quiz.domain.model.QuizResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizResultScreen(
    result: QuizResult,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatedScore by animateFloatAsState(
        targetValue = result.score,
        animationSpec = tween(durationMillis = 1200, easing = EaseOutCubic),
        label = "score_anim",
    )

    val isPassing = result.score >= 60f
    val scoreGradient = if (isPassing) DojoLearnColors.SuccessGradient else DojoLearnColors.WarmGradient
    val scoreColor = if (isPassing) DojoLearnColors.Success else DojoLearnColors.Warm

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Resultado",
                        style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DojoLearnColors.BackgroundSurface),
            )
        },
        containerColor = DojoLearnColors.Background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(DojoLearnDimens.ScreenPadding),
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))

                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .clip(CircleShape)
                            .background(scoreGradient),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${animatedScore.toInt()}%",
                                style = DojoLearnTypography.headlineLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Text(
                                text = if (isPassing) "Aprobado" else "No aprobado",
                                style = DojoLearnTypography.labelSmall.copy(color = Color.White.copy(alpha = 0.8f)),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingLg))

                    Text(
                        text = "${result.correctAnswers} de ${result.totalQuestions} correctas",
                        style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextSecondary),
                    )

                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))

                    Text(
                        text = "Revisi\u00f3n de respuestas",
                        style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                }
            }

            items(result.answers, key = { it.questionId }) { answer ->
                AnswerReviewCard(answer = answer)
                Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
            }

            item {
                Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingLg))
                DojoLearnGradientButton(
                    text = "Finalizar",
                    gradient = DojoLearnColors.AccentGradient,
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))
            }
        }
    }
}

@Composable
private fun AnswerReviewCard(answer: AnswerResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = DojoLearnShapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (answer.isCorrect) DojoLearnColors.Success.copy(alpha = 0.08f) else DojoLearnColors.Warm.copy(alpha = 0.08f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(DojoLearnDimens.SpacingLg),
            horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingMd),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (answer.isCorrect) DojoLearnColors.Success else DojoLearnColors.Warm),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (answer.isCorrect) Icons.Rounded.Check else Icons.Rounded.Close,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = answer.questionText,
                    style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextPrimary),
                )
                Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXs))
                if (!answer.isCorrect) {
                    // TODO: AnswerResult should carry option text from the API response; showing IDs as fallback
                    Text(
                        text = "Tu respuesta: Opci\u00f3n ${answer.selectedOptionId}",
                        style = DojoLearnTypography.labelSmall.copy(color = DojoLearnColors.Warm),
                    )
                }
                Text(
                    text = "Correcta: Opci\u00f3n ${answer.correctOptionId}",
                    style = DojoLearnTypography.labelSmall.copy(color = DojoLearnColors.Success),
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun QuizResultScreenPreview() {
    DojoLearnTheme {
        QuizResultScreen(
            result = QuizResult(
                quizId = 1,
                score = 80f,
                totalQuestions = 5,
                correctAnswers = 4,
                answers = listOf(
                    AnswerResult(questionId = 1, questionText = "\u00bfQu\u00e9 es Kotlin?", selectedOptionId = 1, correctOptionId = 1, isCorrect = true),
                    AnswerResult(questionId = 2, questionText = "\u00bfQu\u00e9 es un ViewModel?", selectedOptionId = 3, correctOptionId = 2, isCorrect = false),
                ),
            ),
            onBack = {},
        )
    }
}
