package fr.uge.booqin.model.loan

import fr.uge.booqin.model.user.Address
import kotlinx.serialization.Serializable

@Serializable
data class ShippingLabelDetails(
    val lenderUsername: String,
    val lenderAddress: Address,
    val recipientUsername: String,
    val recipientAddress: Address
)
