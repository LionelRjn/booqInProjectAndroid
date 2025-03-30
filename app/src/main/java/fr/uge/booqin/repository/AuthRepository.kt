package fr.uge.booqin.repository

import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.api.user.LoginResponseDTO
import fr.uge.booqin.model.user.UserRegisterDetailsDTO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository {
    private val userApiService = RetrofitClient.userApiService

    suspend fun login(username: String, password: String): ApiResponse<LoginResponseDTO> {
        return withContext(Dispatchers.IO) {
            try {
                val loginRequest = UserRegisterDetailsDTO(
                    username = username,
                    password = password
                )
                val response = userApiService.login(loginRequest)
                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse != null) {
                        ApiResponse.Success(loginResponse)


                    } else {
                        ApiResponseGenericError("Données de réponse vides")
                    }
                } else {
                    if (response.code() == 401) {
                        ApiResponseGenericError("Nom d'utilisateur ou mot de passe incorrect")
                    } else {
                        ApiResponseGenericError("Erreur: ${response.code()} - ${response.message()}")
                    }

                }
            } catch (e: Exception) {
                ApiResponseGenericError("Erreur de connexion: ${e.message}")
            }
        }
    }

    suspend fun register(userDetails: UserRegisterDetailsDTO): ApiResponse<UserRegisterDetailsDTO> {
        return withContext(Dispatchers.IO) {
            try {
                val response = userApiService.register(userDetails)
                if (response.isSuccessful) {
                    val registeredUser = response.body()
                    if (registeredUser != null) {
                        ApiResponse.Success(registeredUser)
                    } else {
                        ApiResponseGenericError("Données d'enregistrement vides")
                    }
                } else {
                    when (response.code()) {
                        400 -> {
                            val errorBody = response.body()
                            if (errorBody?.id == 0L) {
                                ApiResponseGenericError("Ce nom d'utilisateur existe déjà")
                            } else if (errorBody?.id == 1L) {
                                ApiResponseGenericError("Cette adresse email est déjà utilisée")
                            } else {
                                ApiResponseGenericError("Erreur d'enregistrement")
                            }
                        }
                        else -> ApiResponseGenericError("Erreur: ${response.code()} - ${response.message()}")
                    }
                }
            } catch (e: Exception) {
                ApiResponseGenericError("Erreur de connexion: ${e.message}")
            }
        }
    }

    suspend fun logout(): ApiResponse<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = userApiService.logout()
                if (response.isSuccessful) {
                    ApiResponse.Success("Déconnexion réussie")
                } else {
                    ApiResponseGenericError("Erreur lors de la déconnexion: ${response.code()} - ${response.message()}")
                }
            } catch (e: Exception) {
                ApiResponseGenericError("Erreur de connexion: ${e.message}")
            }
        }
    }
}