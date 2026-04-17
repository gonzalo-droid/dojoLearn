package com.gondroid.dojolearn.feature.quiz.data.dto

import com.gondroid.dojolearn.feature.quiz.domain.model.Option
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OptionResponse(
    @SerialName("id") val id: Int,
    @SerialName("text") val text: String,
) {
    fun toDomain(): Option = Option(id = id, text = text)
}
