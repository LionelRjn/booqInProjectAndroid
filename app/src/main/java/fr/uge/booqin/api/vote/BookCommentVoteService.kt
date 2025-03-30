package fr.uge.booqin.api.vote

import fr.uge.booqin.model.vote.VoteRequest
import fr.uge.booqin.model.vote.VoteResponseDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface BookCommentVoteService {
    @POST("books/vote-comment/{commentId}")
    suspend fun voteComment(
        @Path("commentId") commentId: Long,
        @Body request: VoteRequest
    ): Response<VoteResponseDTO>
}