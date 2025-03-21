package fr.uge.booqin.model.search

import kotlinx.serialization.Serializable

@Serializable
data class SearchResult(
    val books: List<BookSearchResult>,
    val collections: List<BookCollectionSearchResult>,
    val users: List<UserSearchResult>
)

@Serializable
data class BookSearchResult(
    val id: Long,
    val title: String,
    val isbn10: String?,
    val isbn13: String?,
    val cover: String?
)

@Serializable
data class BookCollectionSearchResult(
    val id: Long,
    val title: String
)

@Serializable
data class UserSearchResult(
    val id: Long,
    val username: String
)
