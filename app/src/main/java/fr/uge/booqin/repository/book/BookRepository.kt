package fr.uge.booqin.repository.book

import android.content.Context
import android.util.Log
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.book.BookInfos
import fr.uge.booqin.model.book.BookPageID
import fr.uge.booqin.model.book.BookResponse
import fr.uge.booqin.model.book.LoanRequest
import fr.uge.booqin.model.book.RegisterFormErrorResponse
import fr.uge.booqin.model.book.RegisteredByAuthorBody
import fr.uge.booqin.model.book.RegisteredByAuthorResponse
import fr.uge.booqin.model.book.SimilarBook
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection.HTTP_BAD_REQUEST
import java.net.HttpURLConnection.HTTP_CONFLICT
import java.net.HttpURLConnection.HTTP_CREATED
import java.net.HttpURLConnection.HTTP_ENTITY_TOO_LARGE
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_OK
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED

class BookRepository {
    suspend fun fetchBookByISBN(context: Context, isbn: String): ApiResponse<BookPageID> {
        return try {
            val response = RetrofitClient.bookService.fetchBookByISBN(isbn)

            when (response.code()) {
                HTTP_OK -> ApiResponse.Success(response.body()!!)
                HTTP_BAD_REQUEST -> ApiResponseGenericError(
                    context.getString(R.string.scanner_not_valid),
                    response.code()
                )

                HTTP_NOT_FOUND -> ApiResponseGenericError(
                    context.getString(R.string.book_not_found),
                    response.code()
                )

                HTTP_UNAUTHORIZED -> ApiResponseGenericError(
                    context.getString(R.string.unauthorized_http_error),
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

    suspend fun fetchBookById(context: Context, id: Long): ApiResponse<BookResponse> {
        return try {
            val response = RetrofitClient.bookService.fetchBookById(id)

            when (response.code()) {
                HTTP_OK -> ApiResponse.Success(response.body()!!)
                HTTP_NOT_FOUND -> ApiResponseGenericError(
                    context.getString(R.string.book_not_found),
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

    suspend fun registerBook(
        context: Context,
        book: BookInfos,
        coverFile: File?
    ): ApiResponse<BookPageID> {
        return try {
            val bookJson = Json.encodeToString(book)
            val bookRequestBody = bookJson.toRequestBody("application/json".toMediaTypeOrNull())

            val coverPart = coverFile?.let {
                val requestBody = it.asRequestBody("image/jpeg".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("cover", it.name, requestBody)
            }

            val response = RetrofitClient.bookService.registerBook(bookRequestBody, coverPart)
            when (response.code()) {
                HTTP_OK -> ApiResponse.Success(response.body()!!)
                HTTP_BAD_REQUEST, HTTP_ENTITY_TOO_LARGE -> {
                    val errorBody = response.errorBody()?.string()
                    val errors = errorBody?.let {
                        Json.decodeFromString<Map<String, String>>(it)
                    }
                    Log.i("parseErrorFields", errors.toString())
                    ApiResponse.Error(
                        context.getString(R.string.validation_error),
                        response.code(),
                        RegisterFormErrorResponse(fieldErrors = errors)
                    )
                }

                HTTP_CONFLICT -> {
                    val errorBody = response.errorBody()?.string()
                    val similarBook = errorBody?.let {
                        Json.decodeFromString<SimilarBook>(it)
                    }
                    Log.i("parse similar book", similarBook.toString())
                    ApiResponse.Error(
                        context.getString(R.string.validation_error),
                        response.code(),
                        RegisterFormErrorResponse(similarBook = similarBook)
                    )
                }

                HTTP_UNAUTHORIZED -> ApiResponseGenericError(
                    context.getString(R.string.unauthorized_http_error),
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

    suspend fun registerBooksByAuthor(
        context: Context,
        author: String,
        books: List<BookInfos>
    ): ApiResponse<RegisteredByAuthorResponse> {
        return try {
            val body = RegisteredByAuthorBody(
                author = author,
                books = books
            )
            val response = RetrofitClient.bookService.registerBooksByAuthor(body)
            when (response.code()) {
                HTTP_CREATED -> ApiResponse.Success(response.body()!!)
                HTTP_UNAUTHORIZED -> ApiResponseGenericError(
                    context.getString(R.string.unauthorized_http_error),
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

    suspend fun lendBook(context: Context, bookId: Long, quantity: Int): ApiResponse<Unit> {
        return try {
            val response = RetrofitClient.bookService.lendBook(bookId, LoanRequest(quantity))
            when (response.code()) {
                HTTP_CREATED -> ApiResponse.Success(Unit)
                HTTP_BAD_REQUEST -> ApiResponseGenericError(response.message(), response.code())
                else -> ApiResponseGenericError(context.getString(R.string.unknown_error))
            }
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }


    suspend fun toggleFollow(context: Context, bookId: Long): ApiResponse<Unit> {
        return try {
            val response =  RetrofitClient.subscribeService.subscribeBook(bookId)
            when(response.code()) {
                HTTP_OK -> ApiResponse.Success(Unit)
                else -> ApiResponseGenericError(context.getString(R.string.unknown_error))
            }
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun registerQueue(context: Context, bookId: Long): ApiResponse<Boolean> {
        return try {
            val response = RetrofitClient.bookService.registerQueue(bookId)
            when (response.code()) {
                HTTP_OK -> ApiResponse.Success(response.body()!!)
                else -> ApiResponseGenericError(context.getString(R.string.unknown_error))
            }
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }
}