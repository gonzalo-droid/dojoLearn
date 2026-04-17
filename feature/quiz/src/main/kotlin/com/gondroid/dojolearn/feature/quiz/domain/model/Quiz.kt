package com.gondroid.dojolearn.feature.quiz.domain.model

data class Quiz(
    val id: Int,
    val courseId: Int,
    val title: String,
    val description: String,
    val questionsCount: Int,
    val durationSeconds: Int,
    val status: String,
    val previousScore: Float?,
)
