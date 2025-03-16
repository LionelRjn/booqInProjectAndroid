package fr.uge.booqin.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.model.book.BookPageID
import fr.uge.booqin.repository.BookRepository
import kotlinx.coroutines.launch

class BookViewModel : ViewModel() {
    private val repository = BookRepository()

    var registeredBookPageID by mutableStateOf<BookPageID?>(null)

    fun registerBookByISBN(isbn: String) {
        viewModelScope.launch {
            registeredBookPageID = repository.registerBookByISBN(isbn)
            Log.i("API", "Registered book by ISBN $isbn : $registeredBookPageID")
        }
    }
}