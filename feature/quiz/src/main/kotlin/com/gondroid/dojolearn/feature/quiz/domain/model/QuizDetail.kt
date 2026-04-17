package com.gondroid.dojolearn.feature.quiz.domain.model

data class QuizDetail(
    val id: Int,
    val courseId: Int,
    val title: String,
    val description: String,
    val durationSeconds: Int,
    val questions: List<Question>,
)
