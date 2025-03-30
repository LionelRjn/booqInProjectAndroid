package fr.uge.booqin.api.vote

import fr.uge.booqin.model.vote.VoteRequest
import fr.uge.booqin.model.vote.VoteResponseDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface BookCollectionVoteService {
    @POST("collections/vote-collection/{collectionId}")
    suspend fun voteCollection(
        @Path("collectionId") collectionId: Long,
        @Body request: VoteRequest
    ): Response<VoteResponseDTO>
}