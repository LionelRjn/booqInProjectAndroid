package fr.uge.booqin.model.book

import android.content.Context
import fr.uge.booqin.R
import kotlinx.serialization.Serializable

@Serializable
data class LoanableBook(
    val id: Long,
    val status: LoanableBookStatus,
    val book: BookSummary,
    val owner: UserSummary,
    val currentLoan: LoanSummary? = null,
    val nextStatus: LoanableBookStatus,
    val canChangeStatus: Boolean
)

@Serializable
enum class LoanableBookStatus {
    LOANABLE, SHIPPING, LOANED, RETURNED_OR_NEED_TO_BE_RETURNED;

    fun getTranslatedStatus(context: Context): String {
        return when (this) {
            LOANABLE -> context.getString(R.string.book_status_loanable)
            SHIPPING -> context.getString(R.string.book_status_shipping)
            LOANED -> context.getString(R.string.book_status_loaned)
            RETURNED_OR_NEED_TO_BE_RETURNED -> context.getString(R.string.book_status_returned_or_need_to_be_returned)
        }
    }

    fun canChangeStatus(isOwner: Boolean):Boolean {
        if (isOwner) {
            return when(this) {
                RETURNED_OR_NEED_TO_BE_RETURNED -> true
                else -> false
            }
        }
        return when(this) {
            SHIPPING, LOANED -> true
            else -> false
        }
    }

    fun nextStatusValue(): LoanableBookStatus {
        return when (this) {
            LOANABLE -> SHIPPING
            SHIPPING -> LOANED
            LOANED -> RETURNED_OR_NEED_TO_BE_RETURNED
            RETURNED_OR_NEED_TO_BE_RETURNED -> LOANABLE
        }
    }
}

@Serializable
data class BookSummary(val id: Long, val title: String, val cover: String?)

@Serializable
data class UserSummary(val username: String)

@Serializable
data class LoanSummary(val id: Long, val borrower: UserSummary)