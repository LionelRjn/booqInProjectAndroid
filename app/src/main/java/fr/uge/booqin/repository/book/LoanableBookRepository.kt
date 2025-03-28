package fr.uge.booqin.repository.book

import android.content.Context
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.Page
import fr.uge.booqin.model.book.LoanableBook
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection.HTTP_NO_CONTENT
import java.net.HttpURLConnection.HTTP_OK

class LoanableBookRepository {
    suspend fun fetchBooks(context: Context, isOwner: Boolean, page: Int, size: Int = 10): ApiResponse<Page<LoanableBook>> {
        return try {
            val response = if (isOwner) {
                RetrofitClient.loanableBookService.getBooksToLend(page, size)
            } else {
                RetrofitClient.loanableBookService.getBorrowedBooks(page, size)
            }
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

    suspend fun updateStatus(context: Context, id: Long): ApiResponse<Unit> {
        return try {
            val response = RetrofitClient.loanableBookService.updateLoanableBookStatus(id)
            when (response.code()) {
                HTTP_NO_CONTENT -> ApiResponse.Success(Unit)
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

    suspend fun deleteBook(context: Context, id: Long): ApiResponse<Unit> {
        return try {
            val response = RetrofitClient.loanableBookService.deleteLoanableBook(id)
            when (response.code()) {
                HTTP_NO_CONTENT -> ApiResponse.Success(Unit)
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
