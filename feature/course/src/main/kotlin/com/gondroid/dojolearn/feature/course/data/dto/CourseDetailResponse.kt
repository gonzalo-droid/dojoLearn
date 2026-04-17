package com.gondroid.dojolearn.feature.course.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.course.domain.model.CourseDetail

@Serializable
data class CourseDetailImageResponse(
    @SerialName("url") val url: String,
    @SerialName("thumbnail") val thumbnail: String? = null,
)

@Serializable
data class CourseDetailCategoryResponse(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
)

@Serializable
data class CourseDetailResponse(
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String,
    @SerialName("description_short") val descriptionShort: String? = null,
    @SerialName("description_large") val descriptionLarge: String? = null,
    @SerialName("main_image") val mainImage: CourseDetailImageResponse? = null,
    @SerialName("category") val category: CourseDetailCategoryResponse? = null,
    @SerialName("lessons_count") val lessonsCount: Int = 0,
    @SerialName("students_count") val studentsCount: Int = 0,
    @SerialName("duration") val duration: String? = null,
    @SerialName("modality") val modality: String? = null,
    @SerialName("methodology") val methodology: String? = null,
    @SerialName("rating_average") val ratingAverage: Float = 0f,
    @SerialName("rating_count") val ratingCount: Int = 0,
    @SerialName("groups") val groups: List<CourseGroupResponse> = emptyList(),
    @SerialName("benefits") val benefits: String? = null,
    @SerialName("syllabus_link") val syllabusLink: String? = null,
) {
    fun toDomain() = CourseDetail(
        id = id,
        title = title,
        descriptionShort = descriptionShort ?: "",
        descriptionLarge = descriptionLarge ?: "",
        mainImageUrl = mainImage?.url ?: "",
        category = category?.name ?: "",
        lessonsCount = lessonsCount,
        studentsCount = studentsCount,
        duration = duration ?: "",
        modality = modality ?: "",
        methodology = methodology ?: "",
        ratingAverage = ratingAverage,
        ratingCount = ratingCount,
        groups = groups.map { it.toDomain() },
        benefits = benefits ?: "",
        syllabusLink = syllabusLink,
    )
}
