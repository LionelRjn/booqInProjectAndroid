package fr.uge.booqin.model.loan

import fr.uge.booqin.model.user.UserRegisterDetailsDTO
import kotlinx.serialization.Serializable

@Serializable
data class BorrowingResponse(
    val id: Long,
    val borrower: UserRegisterDetailsDTO,
    val lender: UserRegisterDetailsDTO,
    val startDate: kotlinx.datetime.LocalDateTime,
    val endDate: kotlinx.datetime.LocalDateTime,
    val book: BookBorrowingResponse
)
