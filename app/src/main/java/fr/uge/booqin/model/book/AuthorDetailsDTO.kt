package fr.uge.booqin.model.book

import kotlinx.serialization.Serializable

@Serializable
data class AuthorDetailsDTO(
    val id: Long,
    val name: String
) {

}