package fr.uge.booqin.model.follow

import kotlinx.serialization.Serializable


@Serializable
data class UserFollow(
    val user: UserDetails,
    val entity: UserDetails,
    val followedAt: String
)