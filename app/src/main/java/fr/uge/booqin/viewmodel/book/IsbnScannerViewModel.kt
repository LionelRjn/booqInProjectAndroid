package fr.uge.booqin.viewmodel.book

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.book.BookPageID
import fr.uge.booqin.repository.book.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class IsbnScannerViewModel : ViewModel() {
    private val repository = BookRepository()

    private val _bookIdResponse = MutableStateFlow<ApiResponse<BookPageID>?>(null)
    val bookIdResponse: StateFlow<ApiResponse<BookPageID>?> = _bookIdResponse

    fun fetchBookByISBN(context: Context, isbn: String) {
        viewModelScope.launch {
            _bookIdResponse.value = ApiResponse.Loading
            Log.i("API", "fetchBookByISBN($isbn)")
            val response = repository.fetchBookByISBN(context, isbn)
            _bookIdResponse.value = response
        }
    }

    fun resetBookIdResponse() {
        _bookIdResponse.value = null
    }
}