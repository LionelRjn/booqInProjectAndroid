package fr.uge.booqin.repository.collection

import android.content.Context
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.ApiResponseGenericError
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.collection.CollectionDetailsInMyCollectionsDTO
import fr.uge.booqin.model.collection.CollectionDetailsResponseDTO
import fr.uge.booqin.model.collection.CollectionInputDTO
import fr.uge.booqin.model.collection.CollectionsForBookResponseDTO
import fr.uge.booqin.model.collection.MyCollectionsResponseDTO
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.HttpURLConnection.HTTP_NO_CONTENT
import java.net.HttpURLConnection.HTTP_OK

class CollectionRepository {
    suspend fun getMyCollections(context: Context): ApiResponse<MyCollectionsResponseDTO> {
        return try {
            val response = RetrofitClient.collectionService.getMyCollections()
            handleResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun createEmptyCollection(context: Context, createDto: CollectionInputDTO): ApiResponse<CollectionDetailsInMyCollectionsDTO> {
        return try {
            val response = RetrofitClient.collectionService.createEmptyCollection(createDto)
            handleResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun getCollectionForEdit(context: Context, id: Long): ApiResponse<CollectionDetailsInMyCollectionsDTO> {
        return try {
            val response = RetrofitClient.collectionService.getCollectionForEdit(id)
            handleResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun updateCollection(context: Context, updateDto: CollectionDetailsInMyCollectionsDTO): ApiResponse<CollectionDetailsInMyCollectionsDTO> {
        return try {
            val response = RetrofitClient.collectionService.updateCollection(updateDto)
            handleResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun createCollectionAndAddBook(context: Context, createDto: CollectionInputDTO, bookId: Long): ApiResponse<Unit> {
        return try {
            val response = RetrofitClient.collectionService.createCollectionAndAddBook(createDto, bookId)
            handleUnitResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun deleteCollection(context: Context, id: Long): ApiResponse<Map<String, String>> {
        return try {
            val response = RetrofitClient.collectionService.deleteCollection(id)
            handleResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun getMyCollectionsForBook(context: Context, bookId: Long): ApiResponse<CollectionsForBookResponseDTO> {
        return try {
            val response = RetrofitClient.collectionService.getMyCollectionsForBook(bookId)
            handleResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun addBookToCollection(context: Context, collectionId: Long, bookId: Long): ApiResponse<Unit> {
        return try {
            val response = RetrofitClient.collectionService.addBookToCollection(collectionId, bookId)
            handleUnitResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun deleteBookFromCollection(context: Context, collectionId: Long, bookId: Long): ApiResponse<Unit> {
        return try {
            val response = RetrofitClient.collectionService.deleteBookFromCollection(collectionId, bookId)
            handleUnitResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun getCollection(context: Context, id: Long): ApiResponse<CollectionDetailsResponseDTO> {
        return try {
            val response = RetrofitClient.collectionService.getCollection(id)
            handleResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun getFollowedCollection(context: Context, id: Long): ApiResponse<CollectionDetailsResponseDTO> {
        return try {
            val response = RetrofitClient.collectionService.getFollowedCollection(id)
            handleResponse(context, response)
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    suspend fun toggleFollow(context: Context, collectionId: Long): ApiResponse<Unit> {
        return try {
            val response =  RetrofitClient.subscribeService.subscribeCollection(collectionId)
            when(response.code()) {
                HTTP_OK -> ApiResponse.Success(Unit)
                else -> ApiResponseGenericError(context.getString(R.string.unknown_error))
            }
        } catch (e: IOException) {
            ApiResponseGenericError(context.getString(R.string.connection_error))
        } catch (e: HttpException) {
            ApiResponseGenericError(context.getString(R.string.server_error), e.code())
        }
    }

    private fun <T> handleResponse(context: Context, response: Response<T>): ApiResponse<T> {
        return when (response.code()) {
            HTTP_OK -> ApiResponse.Success(response.body()!!)
            else -> ApiResponseGenericError(
                context.getString(R.string.unknown_error),
                response.code()
            )
        }
    }

    private fun handleUnitResponse(context: Context, response: Response<Unit>): ApiResponse<Unit> {
        return when (response.code()) {
            HTTP_OK, HTTP_NO_CONTENT -> ApiResponse.Success(Unit)
            else -> ApiResponseGenericError(
                context.getString(R.string.unknown_error),
                response.code()
            )
        }
    }
}