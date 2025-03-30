package fr.uge.booqin.model.collection

import kotlinx.serialization.Serializable

@Serializable
data class CollectionDTO(
    val id: Long,
    val title: String,
    val visible: Boolean,
    val owner: String?
) {

}