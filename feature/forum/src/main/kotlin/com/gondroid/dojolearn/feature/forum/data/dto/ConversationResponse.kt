package com.gondroid.dojolearn.feature.forum.data.dto

import com.gondroid.dojolearn.feature.forum.domain.model.Conversation
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ConversationResponse(
    @SerialName("id") val id: Int,
    @SerialName("uuid") val uuid: String,
    @SerialName("course_id") val courseId: Int? = null,
    @SerialName("is_broadcast") val isBroadcast: Boolean,
    @SerialName("can_by_reply") val canReply: Boolean,
    @SerialName("to_support") val toSupport: Boolean,
    @SerialName("createdBy") val createdBy: ConversationUserResponse,
    @SerialName("firstMessage") val firstMessage: ConversationMessageResponse,
) {
    fun toDomain() = Conversation(
        id = id,
        uuid = uuid,
        courseId = courseId,
        isBroadcast = isBroadcast,
        canReply = canReply,
        toSupport = toSupport,
        createdBy = createdBy.toDomain(),
        firstMessage = firstMessage.toDomain(),
    )
}
