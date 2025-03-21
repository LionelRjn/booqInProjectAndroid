package fr.uge.booqin.viewmodel.collection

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
import fr.uge.booqin.model.collection.SmartCollectionCriteria
import fr.uge.booqin.model.collection.SmartCollectionResult
import fr.uge.booqin.repository.cart.CartRepository
import fr.uge.booqin.repository.cart.PaymentRepository
import fr.uge.booqin.repository.collection.SmartCollectionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SmartCollectionViewModel: ViewModel() {
    private val repository: SmartCollectionRepository = SmartCollectionRepository()
    private val _creationResult = MutableStateFlow<ApiResponse<SmartCollectionResult>>(ApiResponse.Loading)
    val creationResult: StateFlow<ApiResponse<SmartCollectionResult>> = _creationResult

    fun createSmartCollection(context: Context, smartCollectionCriteria: SmartCollectionCriteria) {
        viewModelScope.launch {
            _creationResult.value = repository.createSmartCollectionFromCriteria(context, smartCollectionCriteria)
        }
    }
}