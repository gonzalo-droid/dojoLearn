package com.gondroid.dojolearn.feature.course.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.course.domain.model.Teacher

@Serializable
data class TeacherResponse(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("avatar") val avatar: String? = null,
    @SerialName("role") val role: String? = null,
) {
    fun toDomain() = Teacher(id = id, name = name, avatar = avatar ?: "", role = role ?: "teacher")
}
