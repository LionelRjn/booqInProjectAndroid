package fr.uge.booqin.model.follow

import kotlinx.serialization.Serializable

@Serializable
data class FollowUserDetailsDTO(
    val id: Long,
    val username: String,
    val firstname: String,
    val lastname: String,
    val email: String,
    val password: String? = null,
    val followingUsers: List<UserFollow>? = null
) {

}