import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.collection.CollectionDTO
import fr.uge.booqin.model.follow.BookDetailsDTO
import fr.uge.booqin.model.follow.FollowUserDetailsDTO
import fr.uge.booqin.model.follow.SubscriptionsResponse
import fr.uge.booqin.model.follow.UserDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

import kotlinx.coroutines.launch

class SubscriptionsViewModel(private val repository: SubscribeRepository) : ViewModel() {

    private val _subscriptions = MutableStateFlow<SubscriptionsResponse?>(null)
    val subscriptions: StateFlow<SubscriptionsResponse?> = _subscriptions

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        fetchSubscriptions()
    }

    fun fetchSubscriptions() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val result = repository.getMySubscriptions()

            result.fold(
                onSuccess = { data ->
                    _subscriptions.value = data
                },
                onFailure = { error ->
                    _errorMessage.value = error.message
                }
            )

            _isLoading.value = false
        }
    }
}
