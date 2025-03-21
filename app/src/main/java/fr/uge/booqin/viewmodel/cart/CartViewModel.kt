package fr.uge.booqin.viewmodel.cart

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stripe.android.Stripe
import com.stripe.android.confirmPaymentIntent
import com.stripe.android.model.CardParams
import com.stripe.android.model.ConfirmPaymentIntentParams
import com.stripe.android.model.PaymentMethodCreateParams
import com.stripe.android.model.SourceParams
import com.stripe.android.model.StripeIntent
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.cart.CartDetails
import fr.uge.booqin.model.cart.PaymentResponse
import fr.uge.booqin.repository.cart.CartRepository
import fr.uge.booqin.repository.cart.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CartViewModel: ViewModel() {
    private val repository: CartRepository = CartRepository()
    private val _cartDetails = MutableStateFlow<ApiResponse<CartDetails>>(ApiResponse.Loading)
    val cartDetails: StateFlow<ApiResponse<CartDetails>> = _cartDetails

    fun fetchCartDetails(context: Context) {
        viewModelScope.launch {
            _cartDetails.value = repository.getCart(context)
        }
    }

    fun removeBookFromCart(context: Context, id:Long) {
        viewModelScope.launch {
            _cartDetails.value = ApiResponse.Loading
            _cartDetails.value = repository.removeBookFromCart(context, id)
        }
    }
}