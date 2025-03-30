package fr.uge.booqin.api.notification


import fr.uge.booqin.model.notification.NotificationDTO
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.Response

interface NotificationService {
    @GET("notifications")
    suspend fun getNotifications(): Response<List<NotificationDTO>>

    @DELETE("notifications/{id}")
    suspend fun deleteNotification(@Path("id") id: Long): Response<Unit>

    @DELETE("notifications")
    suspend fun deleteAllNotifications(): Response<Unit>
}