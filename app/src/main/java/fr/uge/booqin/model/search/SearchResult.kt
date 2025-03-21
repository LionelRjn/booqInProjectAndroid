package fr.uge.booqin.model.search

data class SearchResult(
    val books: List<BookSearchResult>,
    val collections: List<BookCollectionSearchResult>,
    val users: List<UserSearchResult>
)

data class BookSearchResult(
    val id: Long,
    val title: String,
    val isbn10: String,
    val isbn13: String,
    val cover: String?
)

data class BookCollectionSearchResult(
    val id: Long,
    val title: String
)

data class UserSearchResult(
    val id: Long,
    val username: String
)
