package com.gondroid.dojolearn.feature.course.domain.model

data class Topic(
    val id: Int,
    val courseId: Int,
    val parentId: Int?,
    val title: String,
    val order: Int,
    val type: String,
    val children: List<Topic>,
    val videoUrl: String? = null,
)
