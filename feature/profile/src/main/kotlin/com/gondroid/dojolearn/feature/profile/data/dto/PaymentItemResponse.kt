package com.gondroid.dojolearn.feature.profile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.profile.domain.model.PaymentItem

@Serializable
data class PaymentItemResponse(
    @SerialName("name") val name: String? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("amount") val amount: Double? = null,
    @SerialName("payable") val payable: Double? = null,
    @SerialName("currency") val currency: String? = null,
) {
    fun toDomain() = PaymentItem(
        name = name ?: title ?: "",
        amount = payable ?: amount ?: 0.0,
        currency = currency ?: "USD",
    )
}
