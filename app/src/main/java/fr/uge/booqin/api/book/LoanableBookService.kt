package fr.uge.booqin.api.book

import fr.uge.booqin.model.Page
import fr.uge.booqin.model.book.LoanableBook
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface LoanableBookService {
    @GET("my-collections/to-lend")
    suspend fun getBooksToLend(
        @Query("page") page: Int,
        @Query("size") size: Int
    ): Response<Page<LoanableBook>>

    @GET("my-collections/borrowed")
    suspend fun getBorrowedBooks(
        @Query("page") page: Int,
        @Query("size") size: Int
    ): Response<Page<LoanableBook>>

    @POST("loans/update-status/{id}")
    suspend fun updateLoanableBookStatus(@Path("id") id: Long): Response<Unit>

    @POST("loans/delete/{id}")
    suspend fun deleteLoanableBook(@Path("id") id: Long): Response<Unit>
}
