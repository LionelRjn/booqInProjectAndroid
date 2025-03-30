package fr.uge.booqin.model.notification


import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class NotificationDTO(
    val id: Long,
    val username: String,
    val resourceId: Long?,
    val content: String,
    val createdAt: LocalDateTime,
)