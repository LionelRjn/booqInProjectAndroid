package fr.uge.booqin.model.book

import kotlinx.serialization.Serializable

@Serializable
data class AuthorDetailsDTO(
    val id: Long,
    val name: String
) {
    companion object {
        fun fromMap(map: Map<String, Any>): AuthorDetailsDTO {
            return AuthorDetailsDTO(
                id =  map["id"] as Long,
                name = map["name"] as String
            )
        }
    }
}