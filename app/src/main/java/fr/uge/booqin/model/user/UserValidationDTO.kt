package fr.uge.booqin.model.user

import kotlinx.serialization.Serializable

@Serializable
data class UserValidationDTO(
    val code: String
)