package fr.uge.booqin.model.user

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Long,
    val username: String,
    val firstname: String,
    val lastname: String,
    val email: String,
    val address: Address,
    val active: Boolean
)