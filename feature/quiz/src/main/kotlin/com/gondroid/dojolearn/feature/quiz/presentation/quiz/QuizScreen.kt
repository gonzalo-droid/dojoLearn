package com.gondroid.dojolearn.feature.quiz.presentation.quiz

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun QuizRoute(
    quizId: Int,
    quizTitle: String,
    onBack: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel(),
) {
    val takingState by viewModel.takingState.collectAsStateWithLifecycle()

    LaunchedEffect(quizId) { viewModel.loadQuizDetail(quizId) }

    when (takingState.phase) {
        QuizPhase.INSTRUCTIONS -> QuizInstructionsScreen(
            quizTitle = quizTitle,
            uiState = takingState,
            onBack = onBack,
            onStart = viewModel::startQuiz,
        )
        QuizPhase.TAKING -> QuizTakingScreen(
            uiState = takingState,
            onBack = onBack,
            onSelectAnswer = viewModel::selectAnswer,
            onNextQuestion = viewModel::nextQuestion,
            onPrevQuestion = viewModel::prevQuestion,
            onNavigateToQuestion = viewModel::navigateToQuestion,
            onSubmit = viewModel::submitQuiz,
        )
        QuizPhase.RESULT -> {
            val result = takingState.result
            if (result != null) {
                QuizResultScreen(
                    result = result,
                    onBack = onBack,
                )
            }
        }
    }
}
