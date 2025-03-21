package fr.uge.booqin.repository.search

import android.content.Context
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.book.BookDetails
import fr.uge.booqin.model.cart.CartDetails
import fr.uge.booqin.model.cart.PaymentResponse
import fr.uge.booqin.model.search.Search
import fr.uge.booqin.model.search.SearchResult
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection.HTTP_BAD_REQUEST
import java.net.HttpURLConnection.HTTP_CONFLICT
import java.net.HttpURLConnection.HTTP_OK

class SearchRepository {
    suspend fun search(context: Context, search: Search): ApiResponse<SearchResult> {
        return try {
            val response = RetrofitClient.searchService.search(search)

            when (response.code()) {
                HTTP_OK -> ApiResponse.Success(response.body()!!)
                HTTP_BAD_REQUEST -> ApiResponseGenericError(
                    "Bad request",
                    response.code()
                )

                else -> ApiResponseGenericError(
                    context.getString(R.string.unknown_error),
                    response.code()
                )
            }
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

}