package fr.uge.booqin.model.payment

import kotlinx.serialization.Serializable

@Serializable
data class PaymentResponse(
    val clientSecret: String
)