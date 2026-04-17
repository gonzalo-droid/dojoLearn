package com.gondroid.dojolearn.feature.profile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.profile.domain.model.UserProfile

@Serializable
data class UserProfileResponse(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String? = null,
    @SerialName("first_name") val firstName: String? = null,
    @SerialName("last_name") val lastName: String? = null,
    @SerialName("second_last_name") val secondLastName: String? = null,
    @SerialName("email") val email: String? = null,
    @SerialName("phone") val phone: String? = null,
    @SerialName("phone_code") val phoneCode: String? = null,
    @SerialName("document_type") val documentType: String? = null,
    @SerialName("document_number") val documentNumber: String? = null,
    @SerialName("gender") val gender: String? = null,
    @SerialName("date_of_birth") val dateOfBirth: String? = null,
    @SerialName("address") val address: String? = null,
    @SerialName("country") val country: CountryResponse? = null,
    @SerialName("avatar") val avatar: String? = null,
    @SerialName("role") val role: String? = null,
    @SerialName("plan") val plan: UserPlanResponse? = null,
) {
    fun toDomain() = UserProfile(
        id = id,
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        secondLastName = secondLastName ?: "",
        email = email ?: "",
        phone = phone ?: "",
        phoneCode = phoneCode ?: "",
        documentType = documentType ?: "",
        documentNumber = documentNumber ?: "",
        gender = gender ?: "",
        dateOfBirth = dateOfBirth ?: "",
        address = address ?: "",
        country = country?.name ?: "",
        avatarUrl = avatar,
        role = role ?: "",
        plan = plan?.toDomain(),
    )
}
