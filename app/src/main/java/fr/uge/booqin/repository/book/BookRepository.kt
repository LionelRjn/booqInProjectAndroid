package fr.uge.booqin.repository.book

import android.content.Context
import android.util.Log
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.book.BookInfos
import fr.uge.booqin.model.book.BookPageID
import fr.uge.booqin.model.book.BookResponse
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.File
import java.io.IOException

class BookRepository {
    suspend fun fetchBookByISBN(context: Context, isbn: String): ApiResponse<BookPageID> {
        return try {
            val response = RetrofitClient.bookService.fetchBookByISBN(isbn)

            when (response.code()) {
                200 -> ApiResponse.Success(response.body()!!)
                400 -> ApiResponse.Error(context.getString(R.string.scanner_not_valid), 400)
                404 -> ApiResponse.Error(context.getString(R.string.book_not_found), 404)
                else -> ApiResponse.Error(context.getString(R.string.unknown_error), response.code())
            }
        } catch (e: IOException) {
            ApiResponse.Error(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponse.Error(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun fetchBookById(context: Context, id: Long): ApiResponse<BookResponse> {
        return try {
            val response = RetrofitClient.bookService.fetchBookById(id)

            when (response.code()) {
                200 -> ApiResponse.Success(response.body()!!)
                404 -> ApiResponse.Error(context.getString(R.string.book_not_found), 404)
                else -> ApiResponse.Error(context.getString(R.string.unknown_error), response.code())
            }
        } catch (e: IOException) {
            ApiResponse.Error(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponse.Error(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun registerBook(context: Context, book: BookInfos, coverFile: File?): ApiResponse<BookPageID> {
        return try {
            val bookJson = Json.encodeToString(book)
            val bookRequestBody = bookJson.toRequestBody("application/json".toMediaTypeOrNull())

            val coverPart = coverFile?.let {
                val requestBody = it.asRequestBody("image/jpeg".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("cover", it.name, requestBody)
            }

            val response =  RetrofitClient.bookService.registerBook(bookRequestBody, coverPart)
            when (response.code()) {
                200 -> ApiResponse.Success(response.body()!!)
                400, 413 -> {
                    val errorBody = response.errorBody()?.string()
                    val errors = errorBody?.let {
                        Json.decodeFromString<Map<String, String>>(it)
                    }
                    Log.i("parseErrorFields", errors.toString())
                    ApiResponse.Error(context.getString(R.string.validation_error), 400, errors)
                }
                409 -> TODO()
                else -> ApiResponse.Error(context.getString(R.string.unknown_error), response.code())
            }
        } catch (e: IOException) {
            ApiResponse.Error(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponse.Error(context.getString(R.string.server_error), e.code())
        }
    }
}