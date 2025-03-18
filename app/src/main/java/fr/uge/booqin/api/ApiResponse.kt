package fr.uge.booqin.api

sealed class ApiResponse<out T> {
    data class Success<T>(val data: T) : ApiResponse<T>()

    data class Error<E>(
        val message: String,
        val code: Int? = null,
        val data: E? = null
    ) : ApiResponse<Nothing>() {
        companion object {
            fun defaultError(message: String, code: Int? = null) = Error<Nothing>(message, code, null)
        }
    }

    data object Loading : ApiResponse<Nothing>()
}