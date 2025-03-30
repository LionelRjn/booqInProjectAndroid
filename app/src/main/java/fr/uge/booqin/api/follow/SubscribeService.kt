package fr.uge.booqin.api.follow


import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.follow.SubscriptionsResponse
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST

interface SubscribeService {
    @GET("my-subscriptions")
    suspend fun getMySubscriptions(): Response<SubscriptionsResponse>

    @POST("subscribeUser")
    @FormUrlEncoded
    suspend fun subscribeUser(@Field("followedId") followedId: Long): Response<Unit>

    @POST("subscribeBook")
    @FormUrlEncoded
    suspend fun subscribeBook(@Field("bookId") followedId: Long): Response<Unit>

    @POST("subscribeCollection")
    @FormUrlEncoded
    suspend fun subscribeCollection(@Field("collectionId") followedId: Long): Response<Unit>
}