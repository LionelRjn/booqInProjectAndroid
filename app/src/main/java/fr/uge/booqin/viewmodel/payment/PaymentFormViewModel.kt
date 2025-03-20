package fr.uge.booqin.viewmodel.payment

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
import com.stripe.android.model.PaymentMethodOptionsParams
import com.stripe.android.model.SourceParams
import com.stripe.android.model.StripeIntent
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.payment.PaymentResponse
import fr.uge.booqin.repository.payment.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PaymentFormViewModel: ViewModel() {
    private val repository: PaymentRepository = PaymentRepository()
    private val _clientSecret = MutableStateFlow<ApiResponse<PaymentResponse>>(ApiResponse.Loading)
    val clientSecret: StateFlow<ApiResponse<PaymentResponse>> = _clientSecret
    private lateinit var stripe: Stripe

    fun initPayment(context: Context) {
        val stripePublicKey = "pk_test_51QydFxRsRErjFdRQwJMSj8iwG2pxA9e5KlbcVKHGEaMpn8L3nhwFLaVIUAXUmGwb22fyt6YAp9MPbLDIw9LR54LB00BdrOOQ6v"
        stripe = Stripe(context, stripePublicKey)
        viewModelScope.launch {
            _clientSecret.value = repository.createIntent(context)
        }
    }

    @SuppressLint("RestrictedApi")
    fun processPayment(context: Context, cardNumber: String,
                       expiryMonth: Int,
                       expiryYear: Int,
                       cvc: String,
                       onStatusUpdate: (Int) -> Unit) {
        viewModelScope.launch {
            try {
                val cardParams = PaymentMethodCreateParams.Card(
                    number = cardNumber,
                    expiryMonth = expiryMonth,
                    expiryYear = expiryYear,
                    cvc = cvc
                )
                val params = SourceParams.createCardParams(CardParams(cardNumber, expiryMonth, expiryYear, cvc = cvc))

                val clientSecretKey = getClientSecret()
                if (clientSecretKey == null) {
                    onStatusUpdate(R.string.payment_error)
                } else {
                    val confirmParams = ConfirmPaymentIntentParams.createWithSourceParams(params,
                        clientSecret = clientSecretKey,
                        returnUrl = "http://localhost:8080/emptyreturn"
                    )

                    val paymentResult = stripe.confirmPaymentIntent(confirmParams)
                    val backendConfirmation = repository.confirmIntent(context, paymentResult.id!!)

                    if (paymentResult.status != null &&
                            paymentResult.status == StripeIntent.Status.Succeeded &&
                            isBackendConfirmationSuccessful(backendConfirmation)) {
                        onStatusUpdate(R.string.payment_success)
                    } else {
                        onStatusUpdate(R.string.payment_failure)
                    }
                }

            } catch (e: Exception) {
                onStatusUpdate(R.string.payment_error)
                Log.e("Payment error", e.message.toString())
            }
        }
    }
    private fun getClientSecret(): String? {
        return when (val currentState = _clientSecret.value) {
            is ApiResponse.Success -> currentState.data.clientSecret
            else -> null
        }
    }

    private fun isBackendConfirmationSuccessful(backendConfirmation: ApiResponse<Boolean>): Boolean {
        return when (backendConfirmation) {
            is ApiResponse.Success -> {
                backendConfirmation.data
            }
            else -> false
        }
    }
}