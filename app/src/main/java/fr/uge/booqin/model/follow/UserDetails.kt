package fr.uge.booqin.model.follow

import kotlinx.serialization.Serializable;

@Serializable
data class UserDetails(
    val id: Long,
    val username: String,
    val firstname: String,
    val lastname: String,
    val email: String
) {

}