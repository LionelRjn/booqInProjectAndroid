package fr.uge.booqin.model.loan

import fr.uge.booqin.model.user.UserDetailsDTO
import kotlinx.serialization.Serializable

@Serializable
data class BorrowingResponse(
    val id: Long,
    val borrower: UserDetailsDTO,
    val lender: UserDetailsDTO,
    val startDate: kotlinx.datetime.LocalDateTime,
    val endDate: kotlinx.datetime.LocalDateTime,
    val book: BookBorrowingResponse
)
