package com.gondroid.dojolearn.feature.forum.data.dto

import com.gondroid.dojolearn.feature.forum.domain.model.ConversationUser
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ConversationUserResponse(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("avatar") val avatar: String? = null,
    @SerialName("role") val role: String,
) {
    fun toDomain() = ConversationUser(
        id = id,
        name = name,
        avatar = avatar,
        role = role,
    )
}
