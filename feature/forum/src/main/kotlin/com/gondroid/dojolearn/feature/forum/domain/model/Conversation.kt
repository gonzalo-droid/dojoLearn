package com.gondroid.dojolearn.feature.forum.domain.model

data class Conversation(
    val id: Int,
    val uuid: String,
    val courseId: Int?,
    val isBroadcast: Boolean,
    val canReply: Boolean,
    val toSupport: Boolean,
    val createdBy: ConversationUser,
    val firstMessage: ConversationMessage,
)
