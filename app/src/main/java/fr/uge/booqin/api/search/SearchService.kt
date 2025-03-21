package fr.uge.booqin.api.search

import fr.uge.booqin.model.search.Search
import fr.uge.booqin.model.search.SearchResult
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface SearchService {

    @POST("search")
    suspend fun search(@Body search: Search): Response<SearchResult>
}