package com.gondroid.dojolearn.feature.dashboard.domain.model

data class DashboardStats(
    val inProgressCount: Int,
    val completedCount: Int,
    val packagesCount: Int,
    val certificatesCount: Int,
)
