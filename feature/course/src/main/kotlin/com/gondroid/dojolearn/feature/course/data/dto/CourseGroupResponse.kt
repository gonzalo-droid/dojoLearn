package com.gondroid.dojolearn.feature.course.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.course.domain.model.CourseGroup

@Serializable
data class CourseGroupResponse(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("start_date") val startDate: String? = null,
    @SerialName("end_date") val endDate: String? = null,
    @SerialName("teachers") val teachers: List<TeacherResponse> = emptyList(),
) {
    fun toDomain() = CourseGroup(
        id = id,
        name = name,
        startDate = startDate ?: "",
        endDate = endDate ?: "",
        teachers = teachers.map { it.toDomain() },
    )
}
