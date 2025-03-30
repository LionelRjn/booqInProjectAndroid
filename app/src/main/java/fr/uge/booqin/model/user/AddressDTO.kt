package fr.uge.booqin.model.user

import kotlinx.serialization.Serializable

@Serializable
data class AddressDTO(
    val id: Long? = null,
    val city: String? = null,
    val streetName: String? = null,
    val streetNumber: Int? = null,
    val zipCode: Int? = null,
    val country: Country
) {
    companion object {
        fun from(address: Address): AddressDTO {
            return AddressDTO(
                id = address.id,
                city = address.city,
                streetName = address.streetName,
                streetNumber = address.streetNumber,
                zipCode = address.zipCode,
                country = address.country
            )
        }

    }
}