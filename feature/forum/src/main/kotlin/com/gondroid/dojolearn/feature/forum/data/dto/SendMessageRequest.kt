package com.gondroid.dojolearn.feature.forum.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SendMessageRequest(
    @SerialName("conversation_uuid") val conversationUuid: String,
    @SerialName("content") val content: String,
    @SerialName("type") val type: String = "text",
    @SerialName("classification") val classification: String = "reply",
)
