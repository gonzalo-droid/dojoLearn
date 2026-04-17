package com.gondroid.dojolearn.feature.course.domain.model

data class CourseGroup(
    val id: Int,
    val name: String,
    val startDate: String,
    val endDate: String,
    val teachers: List<Teacher>,
)
