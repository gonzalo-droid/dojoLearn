package com.gondroid.dojolearn.feature.quiz.domain.model

data class QuizResult(
    val quizId: Int,
    val score: Float,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val answers: List<AnswerResult>,
)
