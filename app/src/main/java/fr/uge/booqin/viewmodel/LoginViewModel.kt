package fr.uge.booqin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.user.LoginResponseDTO
import fr.uge.booqin.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    private val authRepository = AuthRepository()

    private val _loginState = MutableStateFlow<ApiResponse<LoginResponseDTO>>(ApiResponse.Loading)
    val loginState: StateFlow<ApiResponse<LoginResponseDTO>> = _loginState

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = ApiResponse.Loading
            val response = authRepository.login(username, password)
            _loginState.value = response
        }
    }

    fun logout() {
        viewModelScope.launch {
            _loginState.value = ApiResponse.Loading
            val response = authRepository.logout()
            if (response is ApiResponse.Success) {
                // Réinitialiser l'état de login
                _loginState.value = ApiResponse.Loading
            } else if (response is ApiResponse.Error<*>) {
                // Gérer l'erreur de déconnexion si nécessaire
            }
        }
    }
}