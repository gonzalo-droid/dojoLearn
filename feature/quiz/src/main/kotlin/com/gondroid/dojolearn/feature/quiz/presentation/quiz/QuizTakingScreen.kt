package com.gondroid.dojolearn.feature.quiz.presentation.quiz

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.dojolearn.core.ui.components.DojoLearnGradientButton
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnShapes
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.quiz.domain.model.Option
import com.gondroid.dojolearn.feature.quiz.domain.model.Question
import com.gondroid.dojolearn.feature.quiz.domain.model.QuizDetail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizTakingScreen(
    uiState: QuizTakingUiState,
    onBack: () -> Unit,
    onSelectAnswer: (questionId: Int, optionId: Int) -> Unit,
    onNextQuestion: () -> Unit,
    onPrevQuestion: () -> Unit,
    onNavigateToQuestion: (Int) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val detail = uiState.quizDetail
    if (detail == null) {
        if (uiState.isLoading) {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = DojoLearnColors.Accent)
            }
        }
        return
    }

    val minutes = uiState.remainingSeconds / 60
    val seconds = uiState.remainingSeconds % 60
    val timerText = "%02d:%02d".format(minutes, seconds)
    val isLastQuestion = uiState.currentQuestionIndex == detail.questions.lastIndex
    val currentQuestion = detail.questions.getOrNull(uiState.currentQuestionIndex)
    val timerColor = if (uiState.remainingSeconds <= 30) DojoLearnColors.Warm else DojoLearnColors.TextSecondary

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingXs),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = timerColor,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = timerText,
                            style = DojoLearnTypography.titleMedium.copy(color = timerColor),
                        )
                    }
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
                actions = {
                    Text(
                        text = "${uiState.currentQuestionIndex + 1}/${detail.questions.size}",
                        style = DojoLearnTypography.bodyMedium.copy(color = DojoLearnColors.TextSecondary),
                        modifier = Modifier.padding(end = DojoLearnDimens.SpacingMd),
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DojoLearnColors.BackgroundSurface),
            )
        },
        containerColor = DojoLearnColors.Background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            LinearProgressIndicator(
                progress = { (uiState.currentQuestionIndex + 1).toFloat() / detail.questions.size },
                modifier = Modifier.fillMaxWidth(),
                color = DojoLearnColors.Accent,
                trackColor = DojoLearnColors.BackgroundSurface,
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = DojoLearnDimens.SpacingMd),
                contentPadding = PaddingValues(horizontal = DojoLearnDimens.ScreenPadding),
                horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingSm),
            ) {
                itemsIndexed(detail.questions, key = { _, question -> question.id }) { index, question ->
                    val isAnswered = uiState.selectedAnswers.containsKey(question.id)
                    val isCurrent = index == uiState.currentQuestionIndex
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrent -> DojoLearnColors.Accent
                                    isAnswered -> DojoLearnColors.Success
                                    else -> DojoLearnColors.BackgroundCard
                                },
                            )
                            .clickable { onNavigateToQuestion(index) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = DojoLearnTypography.labelSmall.copy(color = Color.White),
                        )
                    }
                }
            }

            if (currentQuestion != null) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = DojoLearnDimens.ScreenPadding),
                ) {
                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingLg))

                    Text(
                        text = currentQuestion.text,
                        style = DojoLearnTypography.titleMedium.copy(color = DojoLearnColors.TextPrimary),
                    )

                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))

                    currentQuestion.options.forEach { option ->
                        val isSelected = uiState.selectedAnswers[currentQuestion.id] == option.id
                        OptionCard(
                            option = option,
                            isSelected = isSelected,
                            onClick = { onSelectAnswer(currentQuestion.id, option.id) },
                        )
                        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))
                    }

                    Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingLg))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DojoLearnDimens.ScreenPadding),
                horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingMd),
            ) {
                if (uiState.currentQuestionIndex > 0) {
                    OutlinedButton(
                        onClick = onPrevQuestion,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DojoLearnColors.TextPrimary),
                    ) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(DojoLearnDimens.SpacingXs))
                        Text("Anterior")
                    }
                }

                if (isLastQuestion) {
                    DojoLearnGradientButton(
                        text = if (uiState.isSubmitting) "Enviando..." else "Enviar",
                        gradient = DojoLearnColors.AccentGradient,
                        onClick = onSubmit,
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    DojoLearnGradientButton(
                        text = "Siguiente",
                        gradient = DojoLearnColors.AccentGradient,
                        onClick = onNextQuestion,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun OptionCard(option: Option, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) DojoLearnColors.Accent.copy(alpha = 0.15f) else DojoLearnColors.BackgroundCard,
        animationSpec = tween(200),
        label = "option_bg",
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = DojoLearnShapes.medium,
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = if (isSelected) BorderStroke(2.dp, DojoLearnColors.Accent) else null,
    ) {
        Row(
            modifier = Modifier.padding(DojoLearnDimens.SpacingLg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingMd),
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) DojoLearnColors.Accent else DojoLearnColors.BackgroundSurface),
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                }
            }
            Text(
                text = option.text,
                style = DojoLearnTypography.bodyMedium.copy(
                    color = if (isSelected) DojoLearnColors.TextPrimary else DojoLearnColors.TextSecondary,
                ),
            )
        }
    }
}
