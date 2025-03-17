package fr.uge.booqin.model.book

import kotlinx.serialization.Serializable

@Serializable
data class BookInfos(
    val title: String,
    val author: String,
    val publisher: String,
    val publishedYear: Int?,
    val pagesCount: Int?,
    val isbn10: String?,
    val isbn13: String?,
    val description: String?,
    val categories: Set<String>,
    val cover: ByteArray? = null
)