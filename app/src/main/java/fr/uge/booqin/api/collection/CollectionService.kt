package fr.uge.booqin.api.collection

import fr.uge.booqin.model.collection.CollectionDetailsInMyCollectionsDTO
import fr.uge.booqin.model.collection.CollectionDetailsResponseDTO
import fr.uge.booqin.model.collection.CollectionInputDTO
import fr.uge.booqin.model.collection.CollectionsForBookResponseDTO
import fr.uge.booqin.model.collection.MyCollectionsResponseDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CollectionService {
    @GET("my-collections")
    suspend fun getMyCollections(): Response<MyCollectionsResponseDTO>

    @POST("create-empty-collection")
    suspend fun createEmptyCollection(@Body createDto: CollectionInputDTO): Response<CollectionDetailsInMyCollectionsDTO>

    @GET("edit-collection/{id}")
    suspend fun getCollectionForEdit(@Path("id") id: Long): Response<CollectionDetailsInMyCollectionsDTO>

    @PUT("edit-collection")
    suspend fun updateCollection(@Body updateDto: CollectionDetailsInMyCollectionsDTO): Response<CollectionDetailsInMyCollectionsDTO>

    @POST("create-new-collection-and-add-a-book-to-it/{bookId}")
    suspend fun createCollectionAndAddBook(
        @Body createDto: CollectionInputDTO,
        @Path("bookId") bookId: Long
    ): Response<Unit>

    @POST("delete-collection/{id}")
    suspend fun deleteCollection(@Path("id") id: Long): Response<Map<String, String>>

    @GET("get-my-collections/{bookId}")
    suspend fun getMyCollectionsForBook(@Path("bookId") bookId: Long): Response<CollectionsForBookResponseDTO>

    @POST("add-book-to-collection/{collectionId}/{bookId}")
    suspend fun addBookToCollection(
        @Path("collectionId") collectionId: Long,
        @Path("bookId") bookId: Long
    ): Response<Unit>

    @POST("delete-book-from-collection/{collectionId}/{bookId}")
    suspend fun deleteBookFromCollection(
        @Path("collectionId") collectionId: Long,
        @Path("bookId") bookId: Long
    ): Response<Unit>

    @GET("collection/{id}")
    suspend fun getCollection(@Path("id") id: Long): Response<CollectionDetailsResponseDTO>

    @GET("get-my-follow-collections/{id}")
    suspend fun getFollowedCollection(@Path("id") id: Long): Response<CollectionDetailsResponseDTO>
}