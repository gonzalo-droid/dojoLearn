package com.gondroid.dojolearn.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subscriptions")
data class CachedSubscription(
    @PrimaryKey val id: Int,
    val userId: Int,
    val courseId: Int,
    val groupId: Int?,
    val status: String,
    val classification: String,
    val type: String,
    val isFinished: Boolean,
    val hasCertificate: Boolean,
    val hasDegree: Boolean,
    val hasRecord: Boolean,
    val timeSession: Int,
    val rating: Float?,
    val registeredAt: String,
    val lastConnectionAt: String?,
    val learningPackageId: Int?,
)
