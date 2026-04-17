package com.gondroid.dojolearn.feature.forum.domain.model

data class ConversationUser(
    val id: Int,
    val name: String,
    val avatar: String?,
    val role: String,
)
