package fr.uge.booqin.repository.collection

import android.content.Context
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.book.BookDetails
import fr.uge.booqin.model.cart.CartDetails
import fr.uge.booqin.model.cart.PaymentResponse
import fr.uge.booqin.model.collection.SmartCollectionCriteria
import fr.uge.booqin.model.collection.SmartCollectionResult
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection.HTTP_BAD_REQUEST
import java.net.HttpURLConnection.HTTP_CONFLICT
import java.net.HttpURLConnection.HTTP_OK

class SmartCollectionRepository {

    suspend fun createSmartCollectionFromCriteria(context: Context, smartCollectionCriteria: SmartCollectionCriteria): ApiResponse<SmartCollectionResult> {
        return try {
            val response = RetrofitClient.smartCollectionService.createSmartCollectionFromCriteria(smartCollectionCriteria)

            when (response.code()) {
                HTTP_OK -> ApiResponse.Success(response.body()!!)

                HTTP_BAD_REQUEST -> ApiResponseGenericError(
                    "At least one criteria must be filled in",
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