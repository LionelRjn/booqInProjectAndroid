package fr.uge.booqin.model.book

import kotlinx.serialization.Serializable

@Serializable
data class LoanRequest(val quantity: Int)