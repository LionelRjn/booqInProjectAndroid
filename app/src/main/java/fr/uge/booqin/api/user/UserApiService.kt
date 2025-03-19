package fr.uge.booqin.api.user


import fr.uge.booqin.model.user.UserDetailsDTO
import fr.uge.booqin.model.user.UserProfileDTO
import fr.uge.booqin.model.user.UserValidationDTO
import kotlinx.serialization.Serializable
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface UserApiService {
    @GET("profile")
    suspend fun getUserProfile(): Response<UserProfileDTO>

    @POST("login")
    suspend fun login(@Body loginRequest: UserDetailsDTO): Response<LoginResponseDTO>

    @POST("register")
    suspend fun register(@Body user: UserDetailsDTO): Response<UserDetailsDTO>

    @POST("logout")
    suspend fun logout(): Response<String>

    @POST("validation")
    suspend fun validateCode(@Body userValidation: UserValidationDTO): Response<ResponseBody>
}

@Serializable
data class LoginResponseDTO(
    val token: String,
    val message: String
)


