package com.gondroid.dojolearn.feature.course.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.course.domain.model.Topic

@Serializable
data class TopicResponse(
    @SerialName("id") val id: Int,
    @SerialName("course_id") val courseId: Int,
    @SerialName("parent_id") val parentId: Int? = null,
    @SerialName("title") val title: String,
    @SerialName("order") val order: Int,
    @SerialName("type") val type: String,
    @SerialName("children") val children: List<TopicResponse> = emptyList(),
    @SerialName("video_url") val videoUrl: String? = null,
) {
    fun toDomain(): Topic = Topic(
        id = id,
        courseId = courseId,
        parentId = parentId,
        title = title,
        order = order,
        type = type,
        children = children.map { it.toDomain() },
        videoUrl = videoUrl,
    )
}
