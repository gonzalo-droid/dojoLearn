package com.gondroid.dojolearn.feature.dashboard.domain.model

data class LearningPackage(
    val id: Int,
    val title: String,
    val description: String,
    val imageUrl: String,
    val items: List<PackageItem>,
)
