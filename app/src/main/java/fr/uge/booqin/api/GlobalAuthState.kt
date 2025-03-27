package fr.uge.booqin.api

import kotlinx.coroutines.flow.MutableStateFlow

object GlobalAuthState {
    // Observable for the UI
    val unauthorizedEvent = MutableStateFlow(false)

    fun triggerUnauthorized() {
        unauthorizedEvent.value = true
    }

    fun reset() {
        unauthorizedEvent.value = false
    }
}