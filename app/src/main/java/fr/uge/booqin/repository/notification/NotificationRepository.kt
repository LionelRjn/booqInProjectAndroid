package fr.uge.booqin.repository.notification

import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.notification.NotificationDTO
import retrofit2.Response

// NotificationRepository.kt
class NotificationRepository {
    suspend fun getNotifications(): ApiResponse<List<NotificationDTO>> {
        return try {
            val response = RetrofitClient.notificationService.getNotifications()
            if (response.isSuccessful) {
                ApiResponse.Success(response.body()!!)
            } else {
                ApiResponseGenericError("Erreur: ${response.code()}")
            }
        } catch (e: Exception) {
            ApiResponseGenericError(e.message ?: "Erreur réseau")
        }
    }

    suspend fun deleteNotification(id: Long): ApiResponse<Unit> {
        return try {
            val response: Response<Unit> = RetrofitClient.notificationService.deleteNotification(id)

            if (response.isSuccessful) { // Même correction ici
                ApiResponse.Success(Unit)
            } else {
                ApiResponseGenericError("Erreur: ${response.code()}")
            }
        } catch (e: Exception) {
            ApiResponseGenericError(e.message ?: "Erreur réseau")
        }
    }

    suspend fun deleteAllNotifications(): ApiResponse<Unit> {
        return try {
            val response = RetrofitClient.notificationService.deleteAllNotifications()
            if (response.isSuccessful) {
                ApiResponse.Success(Unit)
            } else {
                ApiResponseGenericError("Erreur: ${response.code()}")
            }
        } catch (e: Exception) {
            ApiResponseGenericError(e.message ?: "Erreur réseau")
        }
    }
}