package fr.uge.booqin.viewmodel.book

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.book.BookInfos
import fr.uge.booqin.model.book.BookPageID
import fr.uge.booqin.model.book.RegisterFormErrorResponse
import fr.uge.booqin.model.book.SimilarBook
import fr.uge.booqin.repository.book.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.net.HttpURLConnection.HTTP_BAD_REQUEST
import java.net.HttpURLConnection.HTTP_CONFLICT
import java.net.HttpURLConnection.HTTP_ENTITY_TOO_LARGE

class BookRegisterFormViewModel : ViewModel() {
    private val repository = BookRepository()

    val bookTitle = MutableStateFlow("")
    val author = MutableStateFlow("")
    val publisher = MutableStateFlow("")
    val publishedYear = MutableStateFlow("")
    val pagesCount = MutableStateFlow("")
    val isbn10 = MutableStateFlow("")
    val isbn13 = MutableStateFlow("")
    val description = MutableStateFlow("")
    val categories = MutableStateFlow<Set<String>>(emptySet())
    private val imageFile = MutableStateFlow<File?>(null)

    val errors = MutableStateFlow<Map<String, String>>(emptyMap())
    val similarBook = MutableStateFlow<SimilarBook?>(null)

    private val _formResponse = MutableStateFlow<ApiResponse<BookPageID>?>(null)
    val formResponse: MutableStateFlow<ApiResponse<BookPageID>?> = _formResponse

    private fun validateFields() {
        val response = _formResponse.value
        if (response is ApiResponse.Error<*> && response.data is RegisterFormErrorResponse) {
            val data = response.data
            when (response.code) {
                HTTP_BAD_REQUEST, HTTP_ENTITY_TOO_LARGE -> errors.value = data.fieldErrors!!
                HTTP_CONFLICT -> similarBook.value = data.similarBook!!
            }
        }
    }

    fun addCategory(category: String) {
        categories.value += category
    }

    fun removeCategory(category: String) {
        categories.value -= category
    }

    fun updateCover(context: Context, imageUri: Uri?) {
        viewModelScope.launch {
            imageUri?.let {
                try {
                    val inputStream = context.contentResolver.openInputStream(it)
                    val file = File(context.cacheDir, "cover.jpg")
                    file.outputStream().use { output -> inputStream?.copyTo(output) }
                    imageFile.value = file
                } catch (e: Exception) {
                    Log.e("BookRegisterViewModel", "Erreur de conversion de l’image", e)
                    imageFile.value = null
                }
            } ?: run {
                imageFile.value = null
            }
        }
    }

    fun clearCover() {
        imageFile.value?.delete()
        imageFile.value = null
    }

    fun submitForm(context: Context) {
        viewModelScope.launch {
            _formResponse.value = ApiResponse.Loading
            val book = BookInfos(
                title = bookTitle.value,
                author = author.value,
                publisher = publisher.value,
                publishedYear = publishedYear.value.toIntOrNull(),
                pagesCount = pagesCount.value.toIntOrNull(),
                isbn10 = isbn10.value,
                isbn13 = isbn13.value,
                description = description.value,
                categories = categories.value
            )
            _formResponse.value = repository.registerBook(context, book, imageFile.value)
            Log.i("aaaaa", "AAAAAA: ${_formResponse.value}")
            validateFields()
        }
    }

    fun resetFormResponse() {
        _formResponse.value = null
        errors.value = emptyMap()
        similarBook.value = null
    }
}