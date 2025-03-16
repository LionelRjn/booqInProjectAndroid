package fr.uge.booqin.repository

import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.book.BookPageID
import fr.uge.booqin.model.book.BookResponse
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class BookRepository {
    suspend fun fetchBookByISBN(isbn: String): ApiResponse<BookPageID> {
        return try {
            val response = RetrofitClient.bookService.fetchBookByISBN(isbn)

            when (response.code()) {
                200 -> ApiResponse.Success(response.body()!!)
                400 -> ApiResponse.Error("ISBN invalide", 400)
                404 -> ApiResponse.Error("Livre non trouvé", 404)
                else -> ApiResponse.Error("Erreur inconnue", response.code())
            }
        } catch (e: IOException) {
            ApiResponse.Error("Problème de connexion")
        } catch (e: HttpException) {
            ApiResponse.Error("Erreur serveur ${e.code()}", e.code())
        }
    }

    suspend fun getBookById(id: Long): ApiResponse<BookResponse> {
        return try {
            val response = RetrofitClient.bookService.getBookById(id)

            when (response.code()) {
                200 -> ApiResponse.Success(response.body()!!)
                404 -> ApiResponse.Error("Livre non trouvé", 404)
                else -> ApiResponse.Error("Erreur serveur", response.code())
            }
        } catch (e: IOException) {
            ApiResponse.Error("Problème de connexion")
        } catch (e: HttpException) {
            ApiResponse.Error("Erreur serveur ${e.code()}", e.code())
        }
    }

    /*suspend fun submitForm(formData: FormData): ApiResponse<Unit> {
        return try {
            val response = api.submitForm(formData)

            when (response.code()) {
                200 -> ApiResponse.Success(Unit)
                400 -> {
                    val errorBody = response.errorBody()?.string()
                    val errors = parseFieldErrors(errorBody)
                    ApiResponse.Error("Erreur de validation", 400, errors)
                }
                else -> ApiResponse.Error("Erreur inconnue", response.code())
            }
        } catch (e: IOException) {
            ApiResponse.Error("Problème de connexion")
        } catch (e: HttpException) {
            ApiResponse.Error("Erreur serveur ${e.code()}", e.code())
        }
    }

    private fun parseFieldErrors(errorBody: String?): Map<String, String> {
        return try {
            val json = JSONObject(errorBody ?: "{}")
            val errorsJson = json.optJSONObject("errors")
            errorsJson?.let { obj ->
                obj.keys().asSequence().associateWith { obj.getString(it) }
            } ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }*/
}