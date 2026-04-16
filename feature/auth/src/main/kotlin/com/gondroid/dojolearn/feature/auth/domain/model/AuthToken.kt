package com.gondroid.dojolearn.feature.auth.domain.model

data class AuthToken(
    val accessToken: String,
    val expiredAt: String,
)
