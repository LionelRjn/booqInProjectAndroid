package fr.uge.booqin.viewmodel.follow

import SubscribeRepository
import SubscriptionsViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider


class SubscriptionsViewModelFactory(private val repository: SubscribeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SubscriptionsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SubscriptionsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}