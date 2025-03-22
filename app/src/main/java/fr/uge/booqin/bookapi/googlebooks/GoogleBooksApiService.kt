package fr.uge.booqin.bookapi.googlebooks

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

internal interface GoogleBooksApiService {
    @GET("volumes")
    suspend fun searchBooksByAuthor(
        @Query("q", encoded = true) query: String
    ): Response<GoogleBooksResponse>

    @GET
    suspend fun fetchBookCover(
        @Url url: String
    ) : Response<ResponseBody>
}