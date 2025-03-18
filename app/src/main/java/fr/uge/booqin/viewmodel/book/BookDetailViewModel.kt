package fr.uge.booqin.viewmodel.book

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.book.BookResponse
import fr.uge.booqin.repository.book.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookDetailViewModel : ViewModel() {
    private val repository = BookRepository()

    private val _bookResponse = MutableStateFlow<ApiResponse<BookResponse>>(ApiResponse.Loading)
    val bookResponse: StateFlow<ApiResponse<BookResponse>> = _bookResponse

    fun fetchBookById(context: Context, id: Long) {
        viewModelScope.launch {
            _bookResponse.value = ApiResponse.Loading
            _bookResponse.value = repository.fetchBookById(context, id)
        }
    }
}