package fr.uge.booqin.bookapi

interface BookAPIAdapter {

    suspend fun searchByAuthor(author: String, page: Int): ApiSearchResult

    companion object {

        fun retrieveCategories(categories: List<String>?): Set<String> {
            return categories?.toSet() ?: setOf()
        }

        fun retrieveAuthor(authors: List<String?>?): String? {
            return authors?.get(0)
        }
    }
}