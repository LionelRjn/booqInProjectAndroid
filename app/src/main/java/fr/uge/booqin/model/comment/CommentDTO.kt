package fr.uge.booqin.model.comment

import fr.uge.booqin.model.collection.VoteType
import kotlinx.serialization.Serializable

@Serializable
data class CommentRepliesDTO(
    val replies: List<CommentDTO>,
    val basePath: String
)

@Serializable
data class CommentDTO(
    val id: Long,
    val content: String,
    val createdAt: String,
    val username: String,
    val upVotes: Int,
    val downVotes: Int,
    val repliesCount: Int,
    val isDeletable: Boolean,
    val userVote: VoteType?
)