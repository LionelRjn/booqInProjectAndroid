package fr.uge.booqin.api.user


import fr.uge.booqin.model.user.UserDetailsResponse
import fr.uge.booqin.model.user.UserRegisterDetailsDTO
import fr.uge.booqin.model.user.UserProfileDTO
import fr.uge.booqin.model.user.UserValidationDTO
import kotlinx.serialization.Serializable
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface UserApiService {
    @GET("profile")
    suspend fun getUserProfile(): Response<UserProfileDTO>

    @POST("login")
    suspend fun login(@Body loginRequest: UserRegisterDetailsDTO): Response<LoginResponseDTO>

    @POST("register")
    suspend fun register(@Body user: UserRegisterDetailsDTO): Response<UserRegisterDetailsDTO>

    @POST("logout")
    suspend fun logout(): Response<String>

    @POST("validation")
    suspend fun validateCode(@Body userValidation: UserValidationDTO): Response<ResponseBody>

    @GET("users/{id}")
    suspend fun getUser(@Path("id") userId: Long): Response<UserDetailsResponse>
}

@Serializable
data class LoginResponseDTO(
    val token: String,
    val message: String
)


