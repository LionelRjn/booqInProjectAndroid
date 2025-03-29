package fr.uge.booqin.api.book;

import fr.uge.booqin.model.book.BookPageID
import fr.uge.booqin.model.book.BookResponse
import fr.uge.booqin.model.book.LoanRequest
import fr.uge.booqin.model.book.RegisteredByAuthorBody
import fr.uge.booqin.model.book.RegisteredByAuthorResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface BookService {
    @POST("register-book/{isbn}")
    suspend fun fetchBookByISBN(@Path("isbn") isbn: String): Response<BookPageID>

    @Multipart
    @POST("register-book-form")
    suspend fun registerBook(
        @Part("bookInfos") bookInfos: RequestBody,
        @Part file: MultipartBody.Part?
    ): Response<BookPageID>

    @GET("books/{id}")
    suspend fun fetchBookById(@Path("id") id: Long): Response<BookResponse>

    @POST("register-books-by-author")
    suspend fun registerBooksByAuthor(@Body books: RegisteredByAuthorBody) : Response<RegisteredByAuthorResponse>

    @POST("books/lend/{id}")
    suspend fun lendBook(
        @Path("id") bookId: Long,
        @Body loanRequest: LoanRequest
    ): Response<Unit>

    @POST("books/notify/toggle/{id}")
    suspend fun registerQueue(@Path("id") bookId: Long) : Response<Boolean>
}
