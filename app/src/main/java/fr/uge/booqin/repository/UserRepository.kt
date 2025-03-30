package fr.uge.booqin.repository

import android.util.Log
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.user.Address
import fr.uge.booqin.model.user.Country
import fr.uge.booqin.model.user.User
import fr.uge.booqin.model.user.UserDetailsDTO
import fr.uge.booqin.model.user.UserDetailsResponse
import fr.uge.booqin.model.user.UserProfileDTO
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Singleton

@Singleton
class UserRepository {
    suspend fun getUserProfile(): ApiResponse<UserProfileDTO> {
        return try {
            Log.d("UserRepository", "Tentative de récupération du profil utilisateur")
            val response = RetrofitClient.userApiService.getUserProfile()
            Log.d("UserRepository", "Réponse reçue: ${response.code()}")

            when (response.code()) {
                200 -> {
                    val userProfile = response.body()
                    if (userProfile != null) {
                        Log.d("UserRepository", "Profil utilisateur récupéré avec succès")
                        ApiResponse.Success(userProfile)
                    } else {
                        Log.e("UserRepository", "Corps de la réponse vide")
                        ApiResponseGenericError("Données de profil vides")
                    }
                }
                401 -> {
                    Log.e("UserRepository", "Utilisateur non authentifié")
                    ApiResponseGenericError("Utilisateur non authentifié", 401)
                }
                403 -> {
                    Log.e("UserRepository", "Accès non autorisé")
                    ApiResponseGenericError("Accès non autorisé", 403)
                }
                404 -> {
                    Log.e("UserRepository", "Profil utilisateur non trouvé")
                    ApiResponseGenericError("Profil utilisateur non trouvé", 404)
                }
                else -> {
                    Log.e("UserRepository", "Erreur inconnue: ${response.code()}")
                    ApiResponseGenericError("Erreur inconnue", response.code())
                }
            }
        } catch (e: IOException) {
            Log.e("UserRepository", "Problème de connexion: ${e.message}")
            ApiResponseGenericError("Problème de connexion")
        } catch (e: HttpException) {
            Log.e("UserRepository", "Erreur serveur ${e.code()}: ${e.message}")
            ApiResponseGenericError("Erreur serveur ${e.code()}", e.code())
        } catch (e: Exception) {
            Log.e("UserRepository", "Erreur inattendue: ${e.message}")
            ApiResponseGenericError("Erreur inattendue: ${e.message}")
        }
    }


    suspend fun getUserDetails(userId: Long): ApiResponse<UserDetailsDTO> {
        return try {
            val response = RetrofitClient.userApiService.getUser(userId)
            when {
                response.isSuccessful -> {
                    val body = response.body()!!
                    ApiResponse.Success(
                        UserDetailsDTO(
                            id = body.user.id,
                            username = body.user.username,
                            collections = body.user.bookCollections,
                            isFollowing = body.isFollowing,
                            showFollowButton = body.followText
                        )
                    )
                }
                else -> ApiResponseGenericError("Erreur de chargement: ${response.code()}")
            }
        } catch (e: Exception) {
            ApiResponseGenericError(e.localizedMessage ?: "Erreur inconnue")
        }
    }

    suspend fun toggleFollow(followedId: Long): ApiResponse<Unit> {
        return try {
            val response = RetrofitClient.subscribeService.subscribeUser(followedId)
            if (response.isSuccessful) {
                ApiResponse.Success(Unit)
            } else {
                ApiResponseGenericError("Erreur: ${response.code()}")
            }
        } catch (e: Exception) {
            ApiResponseGenericError(e.localizedMessage ?: "Erreur réseau")
        }
    }


    // default value if error
    fun getDefaultUser(): User {
        return User(
            1,
            username = "john_doe",
            firstname = "John",
            lastname = "Doe",
            email = "john.doe@example.com",
            address = Address(
                1,
                streetNumber = 123,
                streetName = "Rue Principale",
                zipCode = 75000,
                city = "Paris",
                country = Country.FRANCE
            ),
            active = true
        )
    }
}