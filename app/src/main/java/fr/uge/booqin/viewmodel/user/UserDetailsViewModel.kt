package fr.uge.booqin.viewmodel.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.user.UserDetailsDTO
import fr.uge.booqin.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UserDetailsViewModel : ViewModel() {
    private val repository: UserRepository = UserRepository()

    private val _uiState = MutableStateFlow<ApiResponse<UserDetailsDTO>>(ApiResponse.Loading)
    val uiState: StateFlow<ApiResponse<UserDetailsDTO>> = _uiState

    fun loadUserProfile(userId: Long) = viewModelScope.launch {
        _uiState.value = ApiResponse.Loading
        _uiState.value = repository.getUserDetails(userId)
    }

    fun toggleFollow(userId: Long) = viewModelScope.launch {
        when (val result = repository.toggleFollow(userId)) {
            is ApiResponse.Success -> loadUserProfile(userId)
            is ApiResponse.Error<*> -> _uiState.value = result
            else -> {}
        }
    }
}
