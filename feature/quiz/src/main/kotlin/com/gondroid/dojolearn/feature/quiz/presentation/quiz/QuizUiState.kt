package com.gondroid.dojolearn.feature.quiz.presentation.quiz

import com.gondroid.dojolearn.feature.quiz.domain.model.Quiz
import com.gondroid.dojolearn.feature.quiz.domain.model.QuizDetail
import com.gondroid.dojolearn.feature.quiz.domain.model.QuizResult

enum class QuizPhase { INSTRUCTIONS, TAKING, RESULT }

data class QuizListUiState(
    val quizzes: List<Quiz> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

data class QuizTakingUiState(
    val quizDetail: QuizDetail? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val phase: QuizPhase = QuizPhase.INSTRUCTIONS,
    val currentQuestionIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(), // questionId -> optionId
    val remainingSeconds: Int = 0,
    val isSubmitting: Boolean = false,
    val result: QuizResult? = null,
    val isTimerRunning: Boolean = false,
)
