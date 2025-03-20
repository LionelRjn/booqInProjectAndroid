package fr.uge.booqin.viewmodel.payment

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stripe.android.Stripe
import com.stripe.android.confirmPaymentIntent
import com.stripe.android.model.ConfirmPaymentIntentParams
import com.stripe.android.model.PaymentMethodCreateParams
import com.stripe.android.model.StripeIntent
import fr.uge.booqin.R
import fr.uge.booqin.utils.LocalPropertiesUtils
import kotlinx.coroutines.launch

class PaymentFormViewModel: ViewModel() {
    private lateinit var stripe: Stripe

    fun initializeStripe(context: Context) {
        val stripePublicKey = LocalPropertiesUtils.getProperty("stripe.publickey")
            ?: throw IllegalStateException("No public stripe key in local.properties !")
        stripe = Stripe(context, stripePublicKey)
    }

    @SuppressLint("RestrictedApi")
    fun processPayment(cardNumber: String,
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

                val paymentMethodParams = PaymentMethodCreateParams.create(cardParams, null)

                val paymentIntentClientSecret = "client_secret_key" // Todo retrieve client secret from backend
                val confirmParams = ConfirmPaymentIntentParams.createWithPaymentMethodCreateParams(
                    paymentMethodCreateParams = paymentMethodParams,
                    clientSecret = paymentIntentClientSecret
                )

                val paymentResult = stripe.confirmPaymentIntent(confirmParams)

                if (paymentResult.status != null && paymentResult.status == StripeIntent.Status.Succeeded) {
                    onStatusUpdate(R.string.payment_success)
                } else {
                    onStatusUpdate(R.string.payment_failure)
                }
            } catch (e: Exception) {
                onStatusUpdate(R.string.payment_failure)
                Log.d("Payment error", e.message.toString())
            }
        }
    }
}