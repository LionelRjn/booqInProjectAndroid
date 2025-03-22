package fr.uge.booqin.bookapi.googlebooks

import android.util.Log
import fr.uge.booqin.bookapi.ApiSearchResult
import fr.uge.booqin.bookapi.BookAPIAdapter
import fr.uge.booqin.model.book.BookInfos
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class GoogleBooksAPI : BookAPIAdapter {

    private fun retrieveISBN(industryIdentifiers: List<IndustryIdentifier>?): Array<String?> {
        val isbn = arrayOfNulls<String>(2)
        if (industryIdentifiers == null) {
            return isbn
        }
        for ((type, identifier) in industryIdentifiers) {
            when (type) {
                "ISBN_10" -> isbn[0] = identifier
                "ISBN_13" -> isbn[1] = identifier
            }
        }
        return isbn
    }

    private suspend fun retrieveBookInfos(author: String, volumeInfo: VolumeInfo): BookInfos {
        val title = volumeInfo.title
        //val author = BookAPIAdapter.retrieveAuthor(volumeInfo.authors)
        val publisher = volumeInfo.publisher
        val publishedYear = volumeInfo.publishedYear
        val pagesCount = volumeInfo.pageCount
        val isbn = retrieveISBN(volumeInfo.industryIdentifiers)
        val isbn10 = isbn[0]
        val isbn13 = isbn[1]
        val description = volumeInfo.description
        val cover = fetchImageBytes(volumeInfo.imageLinks)
        val categories = BookAPIAdapter.retrieveCategories(volumeInfo.categories)
        return BookInfos(
            title,
            author,
            publisher,
            publishedYear,
            pagesCount,
            isbn10,
            isbn13,
            description,
            categories,
            cover
        )
    }

    private suspend fun convertToSearchResult(author: String, queryInfo: GoogleBooksResponse): ApiSearchResult {
        if (queryInfo.totalItems == 0 || queryInfo.items == null) {
            return ApiSearchResult.EMPTY_SEARCH_RESULT
        }
        val infosList = ArrayList<BookInfos>(MAX_RESULTS)
        for ((volumeInfo) in queryInfo.items) {
            val bookInfos = retrieveBookInfos(author, volumeInfo)
            println(bookInfos)
            infosList.add(bookInfos)
        }
        return ApiSearchResult(queryInfo.totalItems, infosList)
    }

    override suspend fun searchByAuthor(author: String, page: Int): ApiSearchResult {
        val response = booksApi.searchBooks(
            query = "inauthor:$author",
            lang = "en",
            printType = "books",
            startIndex = (page - 1) * MAX_RESULTS,
            maxResults = MAX_RESULTS
        )
        Log.i("searchByAuthor", "response: ${response.code()} for $author page $page")
        return response.body()?.let { convertToSearchResult(author, it) } ?: ApiSearchResult.EMPTY_SEARCH_RESULT
    }

    companion object {
        private const val MAX_RESULTS = 10

        private val json = Json { ignoreUnknownKeys = true }

        private val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        private val client = OkHttpClient.Builder()
            .callTimeout(30, TimeUnit.SECONDS)
            //.addInterceptor(loggingInterceptor)
            .build()

        private val retrofit = Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/books/v1/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(client)
            .build()

        private val booksApi by lazy { retrofit.create(GoogleBooksApiService::class.java) }

        private suspend fun fetchImageBytes(imageLinks: ImageLink?): ByteArray? {
            return imageLinks?.thumbnail?.let { booksApi.fetchBookCover(it) }?.body()?.bytes()
        }
    }
}

suspend fun main() {
    GoogleBooksAPI().searchByAuthor("J. K. Rowling", 1)
}