package fr.uge.booqin.viewmodel.loan

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.loan.BorrowingResponse
import fr.uge.booqin.repository.loan.BorrowingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BorrowingDetailViewModel: ViewModel() {
    private val repository: BorrowingRepository = BorrowingRepository()
    private val _borrowingResponse = MutableStateFlow<ApiResponse<BorrowingResponse>>(ApiResponse.Loading)
    val borrowingResponse: StateFlow<ApiResponse<BorrowingResponse>> = _borrowingResponse

    fun fetchBorrowingDetails(context: Context, id: Long) {
        viewModelScope.launch {
            _borrowingResponse.value = repository.getBorrowing(context, id)
        }
    }

}