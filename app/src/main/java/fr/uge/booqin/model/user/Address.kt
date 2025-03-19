package fr.uge.booqin.model.user

import kotlinx.serialization.Serializable

@Serializable
data class Address(
    val id: Long,
    val city: String,
    val streetName: String,
    val streetNumber: Int,
    val zipCode: Int,
    val country: Country
)

enum class Country {
    FRANCE, SPAIN, GERMANY, USA, UK
}