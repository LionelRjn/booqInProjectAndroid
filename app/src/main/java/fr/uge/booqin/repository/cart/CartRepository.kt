package fr.uge.booqin.repository.cart

import android.content.Context
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.book.BookDetails
import fr.uge.booqin.model.book.BookResponse
import fr.uge.booqin.model.cart.CartDetails
import fr.uge.booqin.model.cart.PaymentResponse
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection.HTTP_BAD_REQUEST
import java.net.HttpURLConnection.HTTP_CONFLICT
import java.net.HttpURLConnection.HTTP_OK

class CartRepository {
    suspend fun getCart(context: Context): ApiResponse<CartDetails> {
        return try {
            val response = RetrofitClient.cartService.getCart()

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

    suspend fun removeBookFromCart(context: Context, id: Long): ApiResponse<CartDetails> {
        return try {
            val response = RetrofitClient.cartService.removeBookFromCart(id)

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

    suspend fun addBookToCart(context: Context, id: Long): ApiResponse<BookDetails> {
        return try {
            val response = RetrofitClient.cartService.addBookToCart(id)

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