package fr.uge.booqin.model.book

import kotlinx.serialization.Serializable

@Serializable
data class SimilarBook(
    val id: Int,
    val title: String,
    val publisher: String,
    val publishedYear: Int,
    val author: String
)

@Serializable
data class RegisterFormErrorResponse(
    val fieldErrors: Map<String, String>? = null,
    val similarBook: SimilarBook? = null
)
