package com.gondroid.dojolearn.feature.quiz.domain.model

data class AnswerResult(
    val questionId: Int,
    val questionText: String,
    val selectedOptionId: Int,
    val correctOptionId: Int,
    val isCorrect: Boolean,
)
