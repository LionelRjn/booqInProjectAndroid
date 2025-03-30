package fr.uge.booqin.viewmodel.collection

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.collection.CollectionDetailsInMyCollectionsDTO
import fr.uge.booqin.model.collection.CollectionInputDTO
import fr.uge.booqin.model.collection.MyCollectionsResponseDTO
import fr.uge.booqin.repository.collection.CollectionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MyCollectionsViewModel(
    private val collectionRepository: CollectionRepository = CollectionRepository()
) : ViewModel() {

    private val _collectionsState = MutableStateFlow<ApiResponse<MyCollectionsResponseDTO>?>(null)
    val collectionsState: StateFlow<ApiResponse<MyCollectionsResponseDTO>?> = _collectionsState

    private val _createCollectionState = MutableStateFlow<ApiResponse<CollectionDetailsInMyCollectionsDTO>?>(null)
    val createCollectionState: StateFlow<ApiResponse<CollectionDetailsInMyCollectionsDTO>?> = _createCollectionState

    private val _deleteCollectionState = MutableStateFlow<ApiResponse<Map<String, String>>?>(null)
    val deleteCollectionState: StateFlow<ApiResponse<Map<String, String>>?> = _deleteCollectionState

    private val _updateCollectionState = MutableStateFlow<ApiResponse<CollectionDetailsInMyCollectionsDTO>?>(null)
    val updateCollectionState: StateFlow<ApiResponse<CollectionDetailsInMyCollectionsDTO>?> = _updateCollectionState

    fun fetchCollections(context: Context) {
        viewModelScope.launch {
            _collectionsState.value = ApiResponse.Loading
            _collectionsState.value = collectionRepository.getMyCollections(context)
        }
    }

    fun createCollection(context: Context, title: String, description: String, visible: Boolean) {
        viewModelScope.launch {
            _createCollectionState.value = ApiResponse.Loading
            _createCollectionState.value = collectionRepository.createEmptyCollection(
                context,
                CollectionInputDTO(title, description, visible)
            )
            fetchCollections(context)
        }
    }

    fun deleteCollection(context: Context, collectionId: Long) {
        viewModelScope.launch {
            _deleteCollectionState.value = ApiResponse.Loading
            _deleteCollectionState.value = collectionRepository.deleteCollection(context, collectionId)
            fetchCollections(context)
        }
    }

    fun updateCollection(
        context: Context,
        collectionId: Long,
        title: String,
        description: String,
        visible: Boolean
    ) {
        viewModelScope.launch {
            _updateCollectionState.value = ApiResponse.Loading
            val response = collectionRepository.getCollectionForEdit(context, collectionId)
            
            if (response is ApiResponse.Success) {
                val updatedCollection = response.data.copy(
                    title = title,
                    description = description,
                    visible = visible
                )
                _updateCollectionState.value = collectionRepository.updateCollection(context, updatedCollection)
                fetchCollections(context)
            } else {
                _updateCollectionState.value = response
            }
        }
    }

    fun resetCreateCollectionState() {
        _createCollectionState.value = null
    }

    fun resetDeleteCollectionState() {
        _deleteCollectionState.value = null
    }

    fun resetUpdateCollectionState() {
        _updateCollectionState.value = null
    }
}