package com.gondroid.dojolearn.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CachedCourse(
    @PrimaryKey val id: Int,
    val title: String,
    val descriptionShort: String,
    val code: String,
    val slug: String,
    val imageUrl: String?,
    val thumbnailUrl: String?,
    val categoryId: Int?,
    val categoryName: String?,
    val lessonsCount: Int,
    val studentsCount: Int,
    val duration: String?,
    val modality: String?,
    val ratingAverage: Float?,
    val ratingCount: Int?,
    val amountUsd: Double?,
    val currency: String?,
)
