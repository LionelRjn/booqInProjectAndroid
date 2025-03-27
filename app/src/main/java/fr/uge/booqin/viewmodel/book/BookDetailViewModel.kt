package fr.uge.booqin.viewmodel.book

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.book.BookResponse
import fr.uge.booqin.repository.book.BookRepository
import fr.uge.booqin.repository.cart.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookDetailViewModel : ViewModel() {
    private val bookRepository = BookRepository()
    private val cartRepository = CartRepository()

    private val _bookResponse = MutableStateFlow<ApiResponse<BookResponse>>(ApiResponse.Loading)
    val bookResponse: StateFlow<ApiResponse<BookResponse>> = _bookResponse

    private val _loanResponse = MutableStateFlow<ApiResponse<Unit>?>(null)
    val loanResponse: StateFlow<ApiResponse<Unit>?> = _loanResponse

    fun fetchBookById(context: Context, id: Long) {
        viewModelScope.launch {
            _bookResponse.value = ApiResponse.Loading
            _bookResponse.value = bookRepository.fetchBookById(context, id)
        }
    }

    fun addToCart(context: Context, id: Long) {
        viewModelScope.launch {
            cartRepository.addBookToCart(context, id)
            // Couldn't do it only with add book to cart unlike with other front clients unfortunately
            _bookResponse.value = ApiResponse.Loading
            _bookResponse.value = bookRepository.fetchBookById(context, id)
        }
    }

    fun lendBook(context: Context, bookId: Long, quantity: Int) {
        viewModelScope.launch {
            _loanResponse.value = ApiResponse.Loading
            _loanResponse.value = bookRepository.lendBook(context, bookId, quantity)
        }
    }

    fun resetLendResponse() {
        _loanResponse.value = null
    }
}