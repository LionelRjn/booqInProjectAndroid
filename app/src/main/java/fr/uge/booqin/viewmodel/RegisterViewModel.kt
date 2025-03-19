package fr.uge.booqin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.user.AddressDTO
import fr.uge.booqin.model.user.Country
import fr.uge.booqin.model.user.UserDetailsDTO
import fr.uge.booqin.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {
    private val authRepository = AuthRepository()

    private val _registrationState = MutableStateFlow<ApiResponse<UserDetailsDTO>>(ApiResponse.Loading)
    val registrationState: StateFlow<ApiResponse<UserDetailsDTO>> = _registrationState

    fun register(
        username: String,
        firstname: String,
        lastname: String,
        email: String,
        password: String,
        streetNumber: Int,
        streetName: String,
        zipCode: Int,
        city: String,
        country: Country
    ) {
        val address = AddressDTO(
            streetNumber = streetNumber,
            streetName = streetName,
            zipCode = zipCode,
            city = city,
            country = country
        )

        val user = UserDetailsDTO(
            username = username,
            firstname = firstname,
            lastname = lastname,
            email = email,
            password = password,
            address = address
        )

        viewModelScope.launch {
            _registrationState.value = ApiResponse.Loading
            val response = authRepository.register(user)
            _registrationState.value = response
        }
    }

    fun resetState() {
        _registrationState.value = ApiResponse.Loading
    }
}