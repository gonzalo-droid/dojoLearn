package com.gondroid.dojolearn.feature.quiz.data.dto

import com.gondroid.dojolearn.feature.quiz.domain.model.Question
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuestionResponse(
    @SerialName("id") val id: Int,
    @SerialName("text") val text: String,
    @SerialName("order") val order: Int,
    @SerialName("options") val options: List<OptionResponse>,
) {
    fun toDomain(): Question = Question(
        id = id,
        text = text,
        order = order,
        options = options.map { it.toDomain() },
    )
}
