package fr.uge.booqin.repository

import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.book.BookPageID

class BookRepository {
    suspend fun registerBookByISBN(isbn: String): BookPageID {
        return RetrofitClient.bookService.registerBookByISBN(isbn)
    }
}