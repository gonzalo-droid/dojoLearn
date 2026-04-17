package com.gondroid.dojolearn.feature.quiz.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SubmitQuizRequestDto(
    @SerialName("answers") val answers: Map<String, Int>,
)
