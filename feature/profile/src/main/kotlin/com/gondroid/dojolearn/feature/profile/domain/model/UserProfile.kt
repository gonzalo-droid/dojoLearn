package com.gondroid.dojolearn.feature.profile.domain.model

data class UserProfile(
    val id: Int,
    val name: String,
    val firstName: String,
    val lastName: String,
    val secondLastName: String,
    val email: String,
    val phone: String,
    val phoneCode: String,
    val documentType: String,
    val documentNumber: String,
    val gender: String,
    val dateOfBirth: String,
    val address: String,
    val country: String,
    val avatarUrl: String?,
    val role: String,
    val plan: UserPlan?,
)
