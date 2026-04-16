package com.gondroid.dojolearn.feature.auth.data.api.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FacebookLoginRequest(
    @SerialName("access_token") val accessToken: String,
)
