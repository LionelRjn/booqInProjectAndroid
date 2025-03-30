package fr.uge.booqin.api.vote

import fr.uge.booqin.model.vote.VoteRequest
import fr.uge.booqin.model.vote.VoteResponseDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface BookVoteService {
    @POST("books/vote-book/{bookId}")
    suspend fun voteForBook(
        @Path("bookId") bookId: Long,
        @Body request: VoteRequest
    ): Response<VoteResponseDTO>
}