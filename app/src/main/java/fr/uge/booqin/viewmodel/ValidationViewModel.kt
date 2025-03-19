package fr.uge.booqin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.model.user.UserValidationDTO
import fr.uge.booqin.repository.ValidationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
class ValidationViewModel @Inject constructor(
    private val repository: ValidationRepository = ValidationRepository()
) : ViewModel() {
    var code by mutableStateOf("")
        private set

    private val _validationState = MutableStateFlow<ApiResponse<Boolean>?>(null)
    val validationState: StateFlow<ApiResponse<Boolean>?> = _validationState

    fun onCodeChange(newCode: String) {
        if (newCode.all { it.isDigit() } || newCode.isEmpty()) {
            code = newCode
        }
    }

    fun validateCode() {
        when {
            code.isEmpty() -> {
                _validationState.value = ApiResponseGenericError("Le code est requis")
            }
            !code.all { it.isDigit() } -> {
                _validationState.value = ApiResponseGenericError("Le code ne peut contenir que des chiffres")
            }
            else -> {
                submitCodeToServer()
            }
        }
    }

    private fun submitCodeToServer() {
        viewModelScope.launch {
            _validationState.value = ApiResponse.Loading
            val response = repository.validateCode(code)
            _validationState.value = response
        }
    }

    fun resetState() {
        _validationState.value = null
    }
}