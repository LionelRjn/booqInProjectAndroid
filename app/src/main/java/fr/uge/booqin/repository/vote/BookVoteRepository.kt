package fr.uge.booqin.repository.vote

import android.content.Context
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.vote.VoteRequest
import fr.uge.booqin.model.vote.VoteResponseDTO
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_OK
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED

class BookVoteRepository {
    suspend fun voteForBook(
        context: Context,
        bookId: Long,
        request: VoteRequest
    ): ApiResponse<VoteResponseDTO> {
        return try {
            val response = RetrofitClient.bookVoteService.voteForBook(bookId, request)
            handleResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        } catch (e: IllegalStateException) {
            ApiResponseGenericError(
                e.message ?: context.getString(R.string.unknown_error),
                HTTP_NOT_FOUND
            )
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
}