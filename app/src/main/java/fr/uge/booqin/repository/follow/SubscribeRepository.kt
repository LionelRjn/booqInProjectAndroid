import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.collection.CollectionDTO
import fr.uge.booqin.model.follow.BookDetailsDTO
import fr.uge.booqin.model.follow.FollowUserDetailsDTO
import fr.uge.booqin.model.follow.SubscriptionsResponse
import fr.uge.booqin.model.follow.UserDetails
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import javax.inject.Singleton

@Singleton
class SubscribeRepository {

    suspend fun getMySubscriptions(): Result<SubscriptionsResponse> {
        return try {
            val response = withContext(Dispatchers.IO) {
                RetrofitClient.subscribeService.getMySubscriptions()
            }

            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Réponse vide"))
            } else {
                Result.failure(Exception("Erreur serveur: ${response.code()}"))
            }
        } catch (e: HttpException) {
            Result.failure(Exception("Problème de connexion : ${e.message()}"))
        } catch (e: IOException) {
            Result.failure(Exception("Erreur réseau, vérifiez votre connexion"))
        }
    }
}
