package fr.uge.booqin.model.follow

import fr.uge.booqin.model.collection.CollectionDTO
import kotlinx.serialization.Serializable

@Serializable
data class SubscriptionsResponse(
    val user: UserDetails,
    val followedUsers: List<FollowUserDetailsDTO>,
    val followedBooks: List<BookDetailsDTO>,
    val followedCollections: List<CollectionDTO>
)