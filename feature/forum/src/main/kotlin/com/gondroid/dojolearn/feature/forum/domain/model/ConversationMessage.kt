package com.gondroid.dojolearn.feature.forum.domain.model

data class ConversationMessage(
    val id: Int,
    val uuid: String,
    val subject: String?,
    val content: String,
    val classification: String,
    val publishedAt: String,
    val sendBy: ConversationUser,
)
