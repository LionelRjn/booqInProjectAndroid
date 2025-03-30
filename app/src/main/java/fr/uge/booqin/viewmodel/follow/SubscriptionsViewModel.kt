import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.model.follow.SubscriptionsResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

import kotlinx.coroutines.launch

class SubscriptionsViewModel(private val repository: SubscribeRepository) : ViewModel() {

    private val _subscriptions = MutableStateFlow<ApiResponse<SubscriptionsResponse>?>(null)
    val subscriptions: StateFlow<ApiResponse<SubscriptionsResponse>?> = _subscriptions

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        loadSubscriptions()
    }

    fun loadSubscriptions() {
        viewModelScope.launch {
            fetchSubscriptions()
        }
    }

    private suspend fun fetchSubscriptions() {
        _subscriptions.value = ApiResponse.Loading
        _errorMessage.value = null
        try {
            val result = repository.getMySubscriptions()

            result.fold(
                onSuccess = { data ->
                    _subscriptions.value = ApiResponse.Success(data)
                },
                onFailure = { error ->
                    _subscriptions.value = error.message?.let { ApiResponseGenericError(it) }
                    _errorMessage.value = error.message
                }
            )

        } catch (e: Exception) {
            _subscriptions.value = e.message?.let { ApiResponseGenericError(it) }
            _errorMessage.value = "An unexpected error occurred: ${e.message}"
        }
    }


    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null
            fetchSubscriptions()
            _isRefreshing.value = false
        }
    }
}

