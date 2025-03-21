package fr.uge.booqin.model.collection

import kotlinx.serialization.Serializable

@Serializable
data class SmartCollectionCriteria(
    val collectionName: String,
    val title: String?,
    val authorName: String?,
    val publishedBefore: Int?,
    val publishedAfter: Int?,
    val publisher: String?,
    val category: String?
)
