package fr.uge.booqin.bookapi.googlebooks

import fr.uge.booqin.bookapi.PublishedYearDeserializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ImageLink(val smallThumbnail: String? = null, val thumbnail: String? = null)

@Serializable
internal data class IndustryIdentifier(val type: String, val identifier: String)

@Serializable
internal data class VolumeInfo(
    val title: String,
    val authors: List<String> = listOf(),
    val publisher: String = "Unknown",
    @SerialName("publishedDate")
    @Serializable(with = PublishedYearDeserializer::class)
    val publishedYear: Int = 0,
    val description: String? = null,
    val industryIdentifiers: List<IndustryIdentifier>? = listOf(),
    val pageCount: Int = 0,
    val printType: String? = null,
    val categories: List<String> = listOf(),
    val imageLinks: ImageLink? = null,
    val language: String? = null
)

@Serializable
internal data class Item(val volumeInfo: VolumeInfo)

@Serializable
internal data class GoogleBooksResponse(val totalItems: Int, val items: List<Item>? = listOf())