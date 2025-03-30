package fr.uge.booqin.model.user

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDetailsResponse(
    @SerialName("user") val user: UserDetailsWithCollections,
    @SerialName("isFollowing") val isFollowing: Boolean,
    @SerialName("followText") val followText: String
)