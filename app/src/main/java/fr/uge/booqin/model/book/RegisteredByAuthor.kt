package fr.uge.booqin.model.book

import kotlinx.serialization.Serializable

@Serializable
data class RegisteredByAuthorBody(val author: String, val books: List<BookInfos>)

@Serializable
data class RegisteredByAuthorResponse(val persisted: Int)
