package fr.uge.booqin.bookapi.googlebooks

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

internal interface GoogleBooksApiService {
    @GET("volumes")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("langRestrict") lang: String,
        @Query("printType") printType: String,
        @Query("startIndex") startIndex: Int,
        @Query("maxResults") maxResults: Int
    ): Response<GoogleBooksResponse>

    @GET
    suspend fun fetchBookCover(
        @Url url: String
    ) : Response<ResponseBody>
}