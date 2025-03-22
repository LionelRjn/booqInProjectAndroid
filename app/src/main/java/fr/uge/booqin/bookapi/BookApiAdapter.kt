package fr.uge.booqin.bookapi

interface BookAPIAdapter {

    suspend fun searchByAuthor(author: String, page: Int): ApiSearchResult

    companion object {

        fun retrieveCategories(categories: List<String>): Set<String> {
            if (categories.isEmpty()) {
                return setOf("Unknown")
            }
            return categories.toSet()
        }

        fun retrieveAuthor(authors: List<String>): String {
            if (authors.isEmpty()) {
                return "Unknown"
            }
            return authors[0]
        }
    }
}