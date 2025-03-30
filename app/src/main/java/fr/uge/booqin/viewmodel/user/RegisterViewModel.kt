package fr.uge.booqin.viewmodel.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.user.AddressDTO
import fr.uge.booqin.model.user.Country
import fr.uge.booqin.model.user.UserRegisterDetailsDTO
import fr.uge.booqin.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {
    private val authRepository = AuthRepository()

    private val _registrationState = MutableStateFlow<ApiResponse<UserRegisterDetailsDTO>?>(null)
    val registrationState: StateFlow<ApiResponse<UserRegisterDetailsDTO>?> = _registrationState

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

        val user = UserRegisterDetailsDTO(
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
        _registrationState.value = null
    }
}