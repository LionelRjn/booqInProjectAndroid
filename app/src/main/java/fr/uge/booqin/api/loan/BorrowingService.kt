package fr.uge.booqin.api.loan

import fr.uge.booqin.model.loan.BorrowingResponse
import fr.uge.booqin.model.loan.BorrowingsResponse
import fr.uge.booqin.model.loan.ShippingLabelDetails
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface BorrowingService {

    @GET("borrowings/{id}")
    suspend fun getBorrowing(@Path("id") id: Long): Response<BorrowingResponse>

    @GET("borrowings")
    suspend fun getBorrowings(): Response<BorrowingsResponse>
}