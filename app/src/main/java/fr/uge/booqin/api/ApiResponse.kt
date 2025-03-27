package fr.uge.booqin.api

sealed class ApiResponse<out T> {
    data class Success<T>(val data: T) : ApiResponse<T>()

    data class Error<E>(
        val message: String,
        val code: Int? = null,
        val data: E? = null
    ) : ApiResponse<Nothing>()

    data object Loading : ApiResponse<Nothing>()
}

// no need to type ApiResponse.Error<Nothing>(...)
typealias ApiResponseGenericError = ApiResponse.Error<Nothing>