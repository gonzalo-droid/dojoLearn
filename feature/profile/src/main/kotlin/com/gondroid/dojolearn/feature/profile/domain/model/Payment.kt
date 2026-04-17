package com.gondroid.dojolearn.feature.profile.domain.model

data class Payment(
    val id: Int,
    val amount: Double,
    val currency: String,
    val status: String,
    val description: String,
    val createdAt: String,
    val items: List<PaymentItem>,
)
