package fr.uge.booqin.api.payment

import fr.uge.booqin.model.payment.PaymentResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface PaymentService {

    @GET("create-intent")
    suspend fun createIntent(): Response<PaymentResponse>

    @POST("confirm-intent/{id}")
    suspend fun confirmIntent(@Path("id") id: String): Response<Void>
}