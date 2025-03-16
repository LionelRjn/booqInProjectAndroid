package fr.uge.booqin.api.book;

import fr.uge.booqin.model.book.BookPageID
import retrofit2.http.POST
import retrofit2.http.Path

interface BookService {
    @POST("books/register-book/{isbn}")
    suspend fun registerBookByISBN(@Path("isbn") isbn: String): BookPageID
}
