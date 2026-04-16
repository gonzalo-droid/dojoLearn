package com.gondroid.dojolearn.feature.auth.data.api.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GoogleLoginRequest(
    @SerialName("id_token") val idToken: String,
)
