package com.gondroid.dojolearn.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "topics")
data class CachedTopic(
    @PrimaryKey val id: Int,
    val courseId: Int,
    val parentId: Int?,
    val title: String,
    val order: Int,
    val type: String,
)
