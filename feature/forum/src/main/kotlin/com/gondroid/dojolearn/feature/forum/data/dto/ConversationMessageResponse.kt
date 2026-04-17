package com.gondroid.dojolearn.feature.forum.data.dto

import com.gondroid.dojolearn.feature.forum.domain.model.ConversationMessage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ConversationMessageResponse(
    @SerialName("id") val id: Int,
    @SerialName("uuid") val uuid: String,
    @SerialName("subject") val subject: String? = null,
    @SerialName("content") val content: String,
    @SerialName("classification") val classification: String,
    @SerialName("published_at") val publishedAt: String,
    @SerialName("send_by") val sendBy: ConversationUserResponse,
) {
    fun toDomain() = ConversationMessage(
        id = id,
        uuid = uuid,
        subject = subject,
        content = content,
        classification = classification,
        publishedAt = publishedAt,
        sendBy = sendBy.toDomain(),
    )
}
