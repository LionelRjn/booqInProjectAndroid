package fr.uge.booqin.model.user

import fr.uge.booqin.model.collection.CollectionDTO

data class UserDetailsDTO(
    val id: Long,
    val username: String,
    val collections: List<CollectionDTO>,
    val isFollowing: Boolean,
    val showFollowButton: String
)