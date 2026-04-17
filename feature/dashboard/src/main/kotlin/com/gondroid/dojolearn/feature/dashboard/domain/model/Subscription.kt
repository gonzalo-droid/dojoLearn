package com.gondroid.dojolearn.feature.dashboard.domain.model

data class Subscription(
    val id: Int,
    val courseId: Int,
    val status: String,
    val isFinished: Boolean,
    val hasCertificate: Boolean,
    val course: Course?,
    val learningPackage: LearningPackage?,
)
