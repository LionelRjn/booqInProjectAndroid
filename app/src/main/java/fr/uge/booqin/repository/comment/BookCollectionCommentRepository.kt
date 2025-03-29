package fr.uge.booqin.repository.comment

import android.content.Context
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.comment.AddCommentRequest
import fr.uge.booqin.model.comment.CommentDTO
import fr.uge.booqin.model.comment.CommentRepliesDTO
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.HttpURLConnection.HTTP_NO_CONTENT
import java.net.HttpURLConnection.HTTP_OK
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED

class BookCollectionCommentRepository {
    suspend fun addComment(
        context: Context,
        collectionId: Long,
        request: AddCommentRequest
    ): ApiResponse<CommentDTO> {
        return try {
            val response = RetrofitClient.bookCollectionCommentService.addComment(collectionId, request)
            handleResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun getReplies(
        context: Context,
        commentId: Long
    ): ApiResponse<CommentRepliesDTO> {
        return try {
            val response = RetrofitClient.bookCollectionCommentService.getReplies(commentId)
            handleResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun removeComment(
        context: Context,
        collectionId: Long,
        commentId: Long
    ): ApiResponse<Unit> {
        return try {
            val response = RetrofitClient.bookCollectionCommentService.removeComment(collectionId, commentId)
            handleUnitResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    private fun <T> handleResponse(context: Context, response: Response<T>): ApiResponse<T> {
        return when (response.code()) {
            HTTP_OK -> ApiResponse.Success(response.body()!!)
            HTTP_UNAUTHORIZED -> ApiResponseGenericError(
                context.getString(R.string.unauthorized_http_error),
                response.code()
            )
            else -> ApiResponseGenericError(
                context.getString(R.string.unknown_error),
                response.code()
            )
        }
    }

    private fun handleUnitResponse(context: Context, response: Response<Unit>): ApiResponse<Unit> {
        return when (response.code()) {
            HTTP_OK, HTTP_NO_CONTENT -> ApiResponse.Success(Unit)
            else -> ApiResponseGenericError(
                context.getString(R.string.unknown_error),
                response.code()
            )
        }
    }
}