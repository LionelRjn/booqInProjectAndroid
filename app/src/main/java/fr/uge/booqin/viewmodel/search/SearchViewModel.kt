package fr.uge.booqin.viewmodel.search

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.search.Search
import fr.uge.booqin.model.search.SearchCriteria
import fr.uge.booqin.model.search.SearchResult
import fr.uge.booqin.repository.search.SearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SearchViewModel: ViewModel() {
    private val repository: SearchRepository = SearchRepository()
    private val _searchResult = MutableStateFlow<ApiResponse<SearchResult>>(ApiResponse.Success<SearchResult>(
        SearchResult(listOf(), listOf(), listOf())
    ))
    val searchResult: StateFlow<ApiResponse<SearchResult>> = _searchResult

    fun search(context: Context, criteria: SearchCriteria, query: String) {
        viewModelScope.launch {
            _searchResult.value = repository.search(context, Search(query, criteria))
        }
    }

}