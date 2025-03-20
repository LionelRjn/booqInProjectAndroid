package fr.uge.booqin.repository.payment

import android.content.Context
import android.util.Log
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.book.BookInfos
import fr.uge.booqin.model.book.BookPageID
import fr.uge.booqin.model.book.BookResponse
import fr.uge.booqin.model.book.RegisterFormErrorResponse
import fr.uge.booqin.model.book.SimilarBook
import fr.uge.booqin.model.payment.PaymentResponse
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.http.Path
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection.HTTP_BAD_REQUEST
import java.net.HttpURLConnection.HTTP_CONFLICT
import java.net.HttpURLConnection.HTTP_ENTITY_TOO_LARGE
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_OK

class PaymentRepository {
    suspend fun createIntent(context: Context): ApiResponse<PaymentResponse> {
        return try {
            val response = RetrofitClient.paymentService.createIntent()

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

    suspend fun confirmIntent(context: Context, id: String): ApiResponse<Boolean> {
        return try {
            val response = RetrofitClient.paymentService.confirmIntent(id)

            when (response.code()) {
                HTTP_OK -> ApiResponse.Success(true)
                HTTP_CONFLICT -> ApiResponse.Success(false)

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