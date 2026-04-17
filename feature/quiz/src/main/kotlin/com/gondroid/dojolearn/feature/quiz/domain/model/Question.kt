package com.gondroid.dojolearn.feature.quiz.domain.model

data class Question(
    val id: Int,
    val text: String,
    val order: Int,
    val options: List<Option>,
)
