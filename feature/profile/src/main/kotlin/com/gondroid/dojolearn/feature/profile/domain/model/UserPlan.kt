package com.gondroid.dojolearn.feature.profile.domain.model

data class UserPlan(
    val id: Int,
    val name: String,
    val description: String,
    val features: List<String>,
)
