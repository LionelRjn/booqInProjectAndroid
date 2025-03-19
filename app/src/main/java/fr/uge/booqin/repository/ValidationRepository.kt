package fr.uge.booqin.repository

import android.util.Log
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.user.UserValidationDTO
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton



@Singleton
class ValidationRepository @Inject constructor() {
    suspend fun validateCode(code: String): ApiResponse<Boolean> {
        return try {
            val validationDTO = UserValidationDTO(code)
            val response = RetrofitClient.userApiService.validateCode(validationDTO)

            when (response.code()) {
                200 -> ApiResponse.Success(true)
                400 -> ApiResponseGenericError("Code invalide ou expiré", 400)
                404 -> ApiResponseGenericError("Code non trouvé", 404)
                else -> ApiResponseGenericError("Erreur serveur: ${response.code()}", response.code())
            }
        } catch (e: IOException) {
            Log.e("ValidationRepository", "Problème de connexion: ${e.message}")
            ApiResponseGenericError("Problème de connexion")
        } catch (e: HttpException) {
            Log.e("ValidationRepository", "Erreur HTTP: ${e.message}, Code: ${e.code()}")
            ApiResponseGenericError("Erreur serveur ${e.code()}", e.code())
        } catch (e: Exception) {
            Log.e("ValidationRepository", "Erreur inattendue: ${e.message}")
            ApiResponseGenericError("Erreur inattendue: ${e.message}")
        }
    }
}