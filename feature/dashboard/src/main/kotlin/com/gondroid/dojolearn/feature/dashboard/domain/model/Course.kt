package com.gondroid.dojolearn.feature.dashboard.domain.model

data class Course(
    val id: Int,
    val title: String,
    val descriptionShort: String,
    val mainImageUrl: String,
    val category: String,
    val lessonsCount: Int,
    val studentsCount: Int,
)
