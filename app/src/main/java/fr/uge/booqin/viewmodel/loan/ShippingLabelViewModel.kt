package fr.uge.booqin.viewmodel.loan

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.loan.ShippingLabelDetails
import fr.uge.booqin.model.search.Search
import fr.uge.booqin.model.search.SearchCriteria
import fr.uge.booqin.model.search.SearchResult
import fr.uge.booqin.repository.loan.ShippingLabelRepository
import fr.uge.booqin.repository.search.SearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ShippingLabelViewModel: ViewModel() {
    private val repository: ShippingLabelRepository = ShippingLabelRepository()
    private val _shippingLabelDetails = MutableStateFlow<ApiResponse<ShippingLabelDetails>>(ApiResponse.Loading)
    val shippingLabelDetails: StateFlow<ApiResponse<ShippingLabelDetails>> = _shippingLabelDetails

    fun fetchShippingLabelDetails(context: Context, id: Long) {
        viewModelScope.launch {
            _shippingLabelDetails.value = repository.getShippingLabel(context, id)
        }
    }

}