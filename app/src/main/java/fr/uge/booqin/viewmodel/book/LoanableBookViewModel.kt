package fr.uge.booqin.viewmodel.book

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.Page
import fr.uge.booqin.model.book.LoanableBook
import fr.uge.booqin.repository.book.LoanableBookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.lang.Thread.State

class LoanableBookViewModel : ViewModel() {
    private val loanableBookRepository = LoanableBookRepository()

    private val _pageResponse = MutableStateFlow<ApiResponse<Page<LoanableBook>>?>(null)
    val pageResponse: StateFlow<ApiResponse<Page<LoanableBook>>?> = _pageResponse

    private val _modification = MutableStateFlow<ApiResponse<Unit>?>(null)
    val modification: StateFlow<ApiResponse<Unit>?> = _modification

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    fun loadPage(context: Context, isOwner: Boolean, page: Int) {
        viewModelScope.launch {
            _pageResponse.value = ApiResponse.Loading
            _pageResponse.value = loanableBookRepository.fetchBooks(context, isOwner, page)
        }
    }

    fun refresh(context: Context, isOwner: Boolean, page: Int) {
        viewModelScope.launch {
            _isRefreshing.value = true
            _pageResponse.value = loanableBookRepository.fetchBooks(context, isOwner, page)
            _isRefreshing.value = false
        }
    }

    fun updateStatus(context: Context, id: Long) {
        viewModelScope.launch {
            _modification.value = ApiResponse.Loading
            _modification.value = loanableBookRepository.updateStatus(context, id)
        }
    }

    fun refreshPageResponseState() {
        _pageResponse.value = null
    }

    fun refreshModificationState() {
        _modification.value = null
    }

    fun deleteBook(context: Context, id: Long) {
        viewModelScope.launch {
            _modification.value = ApiResponse.Loading
            _modification.value = loanableBookRepository.deleteBook(context, id)
        }
    }
}