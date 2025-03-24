package fr.uge.booqin.model.follow

import fr.uge.booqin.model.book.AuthorDetailsDTO
import kotlinx.serialization.Serializable

@Serializable
data class BookDetailsDTO(
    val id: Long,
    val author: AuthorDetailsDTO,
    val title: String,
    val description: String,
    val isbn10: String?,
    val isbn13: String?,
    val publisher: String,
    val publishedYear: Int,
    val pagesCount: Int,
    val upVotes: Int,
    val downVotes: Int,
    val cover: String?,
    val availableCopies: Int
) {

}
