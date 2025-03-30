package fr.uge.booqin.model.user

import fr.uge.booqin.model.collection.CollectionDTO
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDetailsWithCollections(
    @SerialName("id") val id: Long,
    @SerialName("username") val username: String,
    @SerialName("bookCollections") val bookCollections: List<CollectionDTO>
)