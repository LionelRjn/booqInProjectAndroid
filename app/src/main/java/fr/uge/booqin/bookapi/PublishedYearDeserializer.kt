package fr.uge.booqin.bookapi

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

object PublishedYearDeserializer : KSerializer<Int> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor(this::class.java.name, PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Int) {
        // not needed
        throw AssertionError()
    }

    override fun deserialize(decoder: Decoder): Int {
        val publishedDate = decoder.decodeString()
        return PUBLISHED_YEAR_REGEX.matchEntire(publishedDate)?.value?.toInt() ?: 0
    }

    private val PUBLISHED_YEAR_REGEX: Regex = Regex("\\b(\\d{4})\\b")
}