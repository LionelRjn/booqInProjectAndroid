package fr.uge.booqin.model.cart

import kotlinx.serialization.Serializable

@Serializable
data class CartDetails(
    val id: Long,
    val items: Set<CartBookDetails>
)

@Serializable
data class CartBookDetails(
    val id: Long,
    val title: String,
    val cover: String?
)