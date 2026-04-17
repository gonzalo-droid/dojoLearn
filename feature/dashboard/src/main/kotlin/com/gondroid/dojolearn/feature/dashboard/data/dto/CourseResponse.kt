package com.gondroid.dojolearn.feature.dashboard.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.dashboard.domain.model.Course

@Serializable
data class CourseResponse(
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String,
    @SerialName("description_short") val descriptionShort: String? = null,
    @SerialName("main_image") val mainImage: CourseImageResponse? = null,
    @SerialName("category") val category: CourseCategoryResponse? = null,
    @SerialName("lessons_count") val lessonsCount: Int = 0,
    @SerialName("students_count") val studentsCount: Int = 0,
) {
    fun toDomain(): Course = Course(
        id = id,
        title = title,
        descriptionShort = descriptionShort ?: "",
        mainImageUrl = mainImage?.url ?: "",
        category = category?.name ?: "",
        lessonsCount = lessonsCount,
        studentsCount = studentsCount,
    )
}
