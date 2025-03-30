package fr.uge.booqin.model.loan

import fr.uge.booqin.model.user.UserRegisterDetailsDTO
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class BorrowingsResponse(
    val borrowings: List<BorrowingsDetails>
)

@Serializable
data class BorrowingsDetails(
    val id: Long,
    val owner: UserRegisterDetailsDTO,
    val bookName: String,
    val paymentType: PaymentType,
    val startDate: LocalDateTime,
    val endDate: LocalDateTime
)