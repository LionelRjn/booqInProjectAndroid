package fr.uge.booqin.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.book.BookPageID
import fr.uge.booqin.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookViewModel : ViewModel() {
    private val repository = BookRepository()

    private val _bookResponse = MutableStateFlow<ApiResponse<BookPageID>>(ApiResponse.Loading)
    val bookResponse: StateFlow<ApiResponse<BookPageID>> = _bookResponse

    fun fetchBookByISBN(isbn: String) {
        viewModelScope.launch {
            _bookResponse.value = ApiResponse.Loading
            Log.i("API", "fetchBookByISBN($isbn)")
            val response = repository.fetchBookByISBN(isbn)
            _bookResponse.value = response
        }
    }
}