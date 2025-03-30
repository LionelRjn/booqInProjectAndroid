package fr.uge.booqin.viewmodel.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.notification.NotificationDTO
import fr.uge.booqin.repository.notification.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// NotificationViewModel.kt
class NotificationViewModel : ViewModel() {
    private val repository = NotificationRepository()
    
    private val _notifications = MutableStateFlow<ApiResponse<List<NotificationDTO>>>(ApiResponse.Loading)
    val notifications: StateFlow<ApiResponse<List<NotificationDTO>>> = _notifications

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        viewModelScope.launch {
            _notifications.value = ApiResponse.Loading
            _notifications.value = repository.getNotifications()
        }
    }

    fun deleteNotification(id: Long) {
        viewModelScope.launch {
            when (repository.deleteNotification(id)) {
                is ApiResponse.Success<*> -> loadNotifications()
                else -> {} // Gérer l'erreur si besoin
            }
        }
    }

    fun deleteAllNotifications() {
        viewModelScope.launch {
            when (repository.deleteAllNotifications()) {
                is ApiResponse.Success<*> -> loadNotifications()
                else -> {} // Gérer l'erreur si besoin
            }
        }
    }
}