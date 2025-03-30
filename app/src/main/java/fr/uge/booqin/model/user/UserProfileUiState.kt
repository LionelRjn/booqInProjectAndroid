package fr.uge.booqin.model.user

sealed class UserProfileUiState {
    object Loading : UserProfileUiState()
    data class Success(val user: UserDetailsDTO) : UserProfileUiState()
    data class Error(val message: String) : UserProfileUiState()
}