package fr.uge.booqin.viewmodel.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.user.UserDetailsDTO
import fr.uge.booqin.model.user.UserProfileUiState
import fr.uge.booqin.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UserDetailsViewModel(
    private val repository: UserRepository = UserRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow<UserProfileUiState>(UserProfileUiState.Loading)
    val uiState: StateFlow<UserProfileUiState> = _uiState

    fun loadUserProfile(userId: Long) = viewModelScope.launch {
        _uiState.value = UserProfileUiState.Loading
        when (val result = repository.getUserDetails(userId)) {
            is ApiResponse.Success -> {
                _uiState.value = UserProfileUiState.Success(
                    UserDetailsDTO(
                        id = result.data.id,
                        username = result.data.username,
                        collections = result.data.collections,
                        isFollowing = result.data.isFollowing,
                        showFollowButton = result.data.showFollowButton
                    )
                )
            }
            is ApiResponse.Error<*> -> {
                _uiState.value = UserProfileUiState.Error(result.message)
            }
            else -> {}
        }
    }

    fun toggleFollow(userId: Long) = viewModelScope.launch {
        when (val result = repository.toggleFollow(userId)) {
            is ApiResponse.Success -> loadUserProfile(userId)
            is ApiResponse.Error<*> -> _uiState.value = UserProfileUiState.Error(result.message)
            else -> {}
        }
    }
}

class UserDetailsViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserDetailsViewModel::class.java)) {
            return UserDetailsViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
