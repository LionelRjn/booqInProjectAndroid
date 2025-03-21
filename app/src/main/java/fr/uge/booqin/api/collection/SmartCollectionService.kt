package fr.uge.booqin.api.collection

import fr.uge.booqin.model.book.BookDetails
import fr.uge.booqin.model.cart.CartDetails
import fr.uge.booqin.model.cart.PaymentResponse
import fr.uge.booqin.model.collection.SmartCollectionCriteria
import fr.uge.booqin.model.collection.SmartCollectionResult
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface SmartCollectionService {

    @POST("smart-collection")
    suspend fun createSmartCollectionFromCriteria(@Body smartCollectionCriteria : SmartCollectionCriteria): Response<SmartCollectionResult>
}