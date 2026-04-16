package com.gondroid.dojolearn.feature.auth.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.auth.domain.model.AuthToken

@Serializable
data class AuthTokenResponse(
    @SerialName("token") val token: String,
    @SerialName("expired_at") val expiredAt: String,
) {
    fun toDomain(): AuthToken = AuthToken(
        accessToken = token,
        expiredAt = expiredAt,
    )
}
