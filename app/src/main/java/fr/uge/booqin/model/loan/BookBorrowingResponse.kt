package fr.uge.booqin.model.loan

import kotlinx.serialization.Serializable

@Serializable
data class BookBorrowingResponse(
    val id: Long,
    val title: String,
    val isbn10: String?,
    val isbn13: String?,
    val authorName: String,
    val cover: String?
)
