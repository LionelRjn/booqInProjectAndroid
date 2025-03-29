package fr.uge.booqin.model.collection

import fr.uge.booqin.model.comment.CommentDTO
import kotlinx.serialization.Serializable

@Serializable
data class UserDetailsInCollectionDTO(
    val id: Long,
    val username: String
)

@Serializable
data class MyCollectionsResponseDTO(
    val userFollowedCollections: List<CollectionDetailsInMyCollectionsDTO>,
    val collections: List<CollectionDetailsInMyCollectionsDTO>,
    val likedCollection: CollectionDetailsInMyCollectionsDTO?
)

@Serializable
data class CollectionsForBookResponseDTO(
    val collections: List<CollectionForBookDTO>
)

@Serializable
data class CollectionInputDTO(
    val title: String,
    val description: String,
    val visible: Boolean
)

@Serializable
data class CollectionForBookDTO(
    val id: Long,
    val title: String,
    val containsBook: Boolean
)

@Serializable
data class CollectionDetailsResponseDTO(
    val id: Long,
    val title: String,
    val description: String,
    val visible: Boolean,
    val upVotes: Int,
    val downVotes: Int,
    val user: UserDetailsInCollectionDTO?,
    val books: List<BookInCollectionDTO>,
    val editable: Boolean,
    val isAdmin: Boolean,
    val isCollectionDeletable: Boolean,
    val comments: List<CommentDTO>,
    val isFollowing: Boolean,
    val followText: String,
    val userVote: VoteType?,
    val userVoteMap: Map<Long, VoteType>
)

@Serializable
data class CollectionDetailsInMyCollectionsDTO(
    val id: Long,
    val title: String,
    val visible: Boolean,
    val description: String,
    val user: UserDetailsInCollectionDTO
)

@Serializable
data class BookInCollectionDTO(
    val id: Long,
    val title: String,
    val coverImage: String
)

@Serializable
enum class VoteType {
    UPVOTE,
    DOWNVOTE
}