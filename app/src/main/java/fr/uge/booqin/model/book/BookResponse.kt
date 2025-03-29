package fr.uge.booqin.model.book

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookResponse(
    val book: BookDetails,
    val isFollowing: Boolean,
    val followText: String
)

@Serializable
data class BookDetails(
    val id: Long,
    val author: AuthorDetails,
    val title: String,
    val description: String?,
    val isbn10: String?,
    val isbn13: String?,
    val publisher: String,
    val publishedYear: Int,
    val pagesCount: Int,
    val cover: String?, // encoded in Base64
    val categories: Set<CategoryDetails>,
    val availableCopies: Int,
    @SerialName("registeredWaitingList") val registeredInQueue: Boolean
)

@Serializable
data class AuthorDetails(
    val id: Long,
    val name: String
)

@Serializable
data class CategoryDetails(
    val id: Long,
    val name: String
)