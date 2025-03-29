package fr.uge.booqin.model.comment

import kotlinx.serialization.Serializable

@Serializable
data class AddCommentRequest(
    val content: String,
    val parentCommentId: Long?
)