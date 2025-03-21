package fr.uge.booqin.model.search

import kotlinx.serialization.Serializable

@Serializable
data class Search(
    val content: String,
    val criteria: SearchCriteria
    )

enum class SearchCriteria {
    ALL,
    BOOKS,
    COLLECTIONS,
    USERS,
    AUTHORS,
    CATEGORIES
}