package fr.uge.booqin.model

import kotlinx.serialization.Serializable

@Serializable
data class Page<T>(
    val content: List<T>,
    val page: Int,
    val size: Int,
    val totalPages: Int,
    val totalElements: Int
)