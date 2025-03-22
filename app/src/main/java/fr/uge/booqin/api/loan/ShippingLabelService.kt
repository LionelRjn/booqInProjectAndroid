package fr.uge.booqin.api.loan

import fr.uge.booqin.model.loan.ShippingLabelDetails
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface ShippingLabelService {

    @GET("shipping-label/{id}")
    suspend fun getShippingLabel(@Path("id") id: Long): Response<ShippingLabelDetails>
}