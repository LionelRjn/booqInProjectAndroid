package fr.uge.booqin.model.user

import kotlinx.serialization.Serializable

@Serializable
data class UserDetailsDTO(
    val id: Long? = null,
    val username: String? = null,
    val firstname: String? = null,
    val lastname: String? = null,
    val email: String? = null,
    val password: String? = null,
    val address: AddressDTO? = null,
    val role: String? = null
) {
    companion object {
        fun from(user: User): UserDetailsDTO {
            return UserDetailsDTO(
                id = user.id,
                username = user.username,
                firstname = user.firstname,
                lastname = user.lastname,
                email = user.email,
                address = AddressDTO.from(user.address),
                role = null
            )
        }
    }
}
