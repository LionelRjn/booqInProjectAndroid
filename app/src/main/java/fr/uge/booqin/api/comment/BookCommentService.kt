package fr.uge.booqin.api.comment

import fr.uge.booqin.model.comment.AddCommentRequest
import fr.uge.booqin.model.comment.CommentDTO
import fr.uge.booqin.model.comment.CommentRepliesDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface BookCommentService {
    @POST("books/{bookId}/comment")
    suspend fun addComment(
        @Path("bookId") bookId: Long,
        @Body request: AddCommentRequest
    ): Response<CommentDTO>

    @GET("books/comments/{commentId}/replies")
    suspend fun getReplies(
        @Path("commentId") commentId: Long
    ): Response<CommentRepliesDTO>

    @POST("books/admin/remove-comment/{bookId}/{commentId}")
    suspend fun removeComment(
        @Path("bookId") bookId: Long,
        @Path("commentId") commentId: Long
    ): Response<Unit>
}