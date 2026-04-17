package com.gondroid.dojolearn.feature.profile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.profile.domain.model.Payment

@Serializable
data class PaymentResponse(
    @SerialName("id") val id: Int,
    @SerialName("amount") val amount: Double? = null,
    @SerialName("payable") val payable: Double? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("payment_code") val paymentCode: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("confirmed_at") val confirmedAt: String? = null,
    @SerialName("items") val items: List<PaymentItemResponse> = emptyList(),
) {
    fun toDomain() = Payment(
        id = id,
        amount = payable ?: amount ?: 0.0,
        currency = currency ?: "USD",
        status = status ?: "",
        description = description ?: paymentCode ?: "",
        createdAt = createdAt ?: confirmedAt ?: "",
        items = items.map { it.toDomain() },
    )
}
