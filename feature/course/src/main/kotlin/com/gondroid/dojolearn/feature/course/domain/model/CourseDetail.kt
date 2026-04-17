package com.gondroid.dojolearn.feature.course.domain.model

data class CourseDetail(
    val id: Int,
    val title: String,
    val descriptionShort: String,
    val descriptionLarge: String,
    val mainImageUrl: String,
    val category: String,
    val lessonsCount: Int,
    val studentsCount: Int,
    val duration: String,
    val modality: String,
    val methodology: String,
    val ratingAverage: Float,
    val ratingCount: Int,
    val groups: List<CourseGroup>,
    val benefits: String,
    val syllabusLink: String?,
)
