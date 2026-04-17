package com.gondroid.dojolearn.feature.profile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.profile.domain.model.ProfileUpdateRequest

@Serializable
data class ProfileUpdateRequestDto(
    @SerialName("first_name") val firstName: String,
    @SerialName("last_name") val lastName: String,
    @SerialName("second_last_name") val secondLastName: String,
    @SerialName("phone") val phone: String,
    @SerialName("phone_code") val phoneCode: String,
    @SerialName("document_type") val documentType: String,
    @SerialName("document_number") val documentNumber: String,
    @SerialName("gender") val gender: String,
    @SerialName("date_of_birth") val dateOfBirth: String,
    @SerialName("address") val address: String,
    @SerialName("country") val country: String,
) {
    companion object {
        fun fromDomain(request: ProfileUpdateRequest) = ProfileUpdateRequestDto(
            firstName = request.firstName,
            lastName = request.lastName,
            secondLastName = request.secondLastName,
            phone = request.phone,
            phoneCode = request.phoneCode,
            documentType = request.documentType,
            documentNumber = request.documentNumber,
            gender = request.gender,
            dateOfBirth = request.dateOfBirth,
            address = request.address,
            country = request.country,
        )
    }
}
