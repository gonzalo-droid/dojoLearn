package com.gondroid.dojolearn.feature.profile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.profile.domain.model.UserPlan

@Serializable
data class UserPlanFeatureResponse(
    @SerialName("name") val name: String? = null,
)

@Serializable
data class UserPlanResponse(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("description") val description: String? = null,
    @SerialName("features") val features: List<String> = emptyList(),
) {
    fun toDomain() = UserPlan(
        id = id,
        name = name,
        description = description ?: "",
        features = features,
    )
}
