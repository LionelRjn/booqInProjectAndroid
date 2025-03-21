package fr.uge.booqin.api.cart

import fr.uge.booqin.model.book.BookDetails
import fr.uge.booqin.model.cart.CartDetails
import fr.uge.booqin.model.cart.PaymentResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CartService {

    @GET("cart")
    suspend fun getCart(): Response<CartDetails>

    @POST("cart/remove/{id}")
    suspend fun removeBookFromCart(@Path("id") id: Long): Response<CartDetails>


    @POST("cart/add/{id}")
    suspend fun addBookToCart(@Path("id") id: Long): Response<BookDetails>
}