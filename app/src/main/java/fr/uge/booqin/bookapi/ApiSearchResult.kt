package fr.uge.booqin.bookapi

import fr.uge.booqin.model.book.BookInfos

data class ApiSearchResult(val totalItems: Int, val bookInfos: List<BookInfos>) {
    companion object {
        val EMPTY_SEARCH_RESULT: ApiSearchResult by lazy { ApiSearchResult(0, listOf()) }
    }
}