package fr.uge.booqin.model.vote

import fr.uge.booqin.model.collection.VoteType
import kotlinx.serialization.Serializable

@Serializable
data class VoteResponseDTO(
    val newUpVotes: Int,
    val newDownVotes: Int,
    val currentUserVote: VoteType?
)