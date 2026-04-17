package com.gondroid.dojolearn.feature.course.domain.model

data class CourseFile(
    val id: Int,
    val name: String,
    val hash: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
)
