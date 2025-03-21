package fr.uge.booqin.model.cart

import kotlinx.serialization.Serializable

@Serializable
data class PaymentResponse(
    val clientSecret: String
)