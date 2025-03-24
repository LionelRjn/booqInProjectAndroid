package fr.uge.booqin.api.follow


import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.follow.SubscriptionsResponse
import retrofit2.Response
import retrofit2.http.GET

interface SubscribeService {
    @GET("my-subscriptions")
    suspend fun getMySubscriptions(): Response<SubscriptionsResponse>
}