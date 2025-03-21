package fr.uge.booqin.model.collection

import kotlinx.serialization.Serializable

@Serializable
data class SmartCollectionResult(
    val id: Long?,
    val title: String?,
    val success: Boolean
)
