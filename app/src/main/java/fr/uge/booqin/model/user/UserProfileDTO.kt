package fr.uge.booqin.model.user

import kotlinx.serialization.Serializable


@Serializable
data class UserProfileDTO(
    val id: Long,
    val username: String,
    val firstname: String,
    val lastname: String,
    val email: String,
    val address: Address
) {
    companion object {
        fun from(user: User): UserProfileDTO {
            if (user == null) {
                throw IllegalStateException("User should not be null")
            }

            println("DTO USER : ${user.javaClass.name}") // Vérifie si c'est un proxy

            return UserProfileDTO(
                id = user.id,
                username = user.username,  // Problème ici si `user` est un proxy non initialisé
                firstname = user.firstname,
                lastname = user.lastname,
                email = user.email,
                address = user.address
            )
        }
    }
}