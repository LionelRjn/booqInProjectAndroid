package fr.uge.booqin.model.vote

import fr.uge.booqin.model.collection.VoteType
import kotlinx.serialization.Serializable

@Serializable
data class VoteRequest(
    val voteType: VoteType
)