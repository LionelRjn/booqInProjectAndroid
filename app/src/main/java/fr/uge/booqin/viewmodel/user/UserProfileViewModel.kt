package fr.uge.booqin.viewmodel.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.user.UserProfileDTO
import fr.uge.booqin.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UserProfileViewModel : ViewModel() {
    private val userRepository = UserRepository()

    private val _userState = MutableStateFlow<ApiResponse<UserProfileDTO>>(ApiResponse.Loading)
    val userState: StateFlow<ApiResponse<UserProfileDTO>> = _userState

    fun fetchUserProfile() {
        viewModelScope.launch {
            _userState.value = ApiResponse.Loading
            val response = userRepository.getUserProfile()
            _userState.value = response
        }
    }
}