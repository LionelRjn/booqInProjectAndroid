package fr.uge.booqin.api.comment

import fr.uge.booqin.model.comment.AddCommentRequest
import fr.uge.booqin.model.comment.CommentDTO
import fr.uge.booqin.model.comment.CommentRepliesDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface BookCollectionCommentService {
    @POST("collections/{collectionId}/comment")
    suspend fun addComment(
        @Path("collectionId") collectionId: Long,
        @Body request: AddCommentRequest
    ): Response<CommentDTO>

    @GET("collections/comments/{commentId}/replies")
    suspend fun getReplies(
        @Path("commentId") commentId: Long
    ): Response<CommentRepliesDTO>

    @POST("collections/admin/remove-comment/{collectionId}/{commentId}")
    suspend fun removeComment(
        @Path("collectionId") collectionId: Long,
        @Path("commentId") commentId: Long
    ): Response<Unit>
}