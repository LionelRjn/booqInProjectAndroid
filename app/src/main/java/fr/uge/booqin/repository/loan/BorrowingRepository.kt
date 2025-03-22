package fr.uge.booqin.repository.loan

import android.content.Context
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.loan.BorrowingResponse
import fr.uge.booqin.model.loan.BorrowingsResponse
import fr.uge.booqin.model.loan.ShippingLabelDetails
import fr.uge.booqin.model.search.Search
import fr.uge.booqin.model.search.SearchResult
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection.HTTP_OK

class BorrowingRepository {
    suspend fun getBorrowing(context: Context, id: Long): ApiResponse<BorrowingResponse> {
        return try {
            val response = RetrofitClient.borrowingService.getBorrowing(id)

            when (response.code()) {
                HTTP_OK -> ApiResponse.Success(response.body()!!)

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

    suspend fun getBorrowings(context: Context): ApiResponse<BorrowingsResponse> {
        return try {
            val response = RetrofitClient.borrowingService.getBorrowings()

            when (response.code()) {
                HTTP_OK -> ApiResponse.Success(response.body()!!)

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