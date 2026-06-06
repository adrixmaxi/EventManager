package com.example.eventmanager.ui.state

import com.example.eventmanager.data.model.Event

sealed class UIState {
    object Loading : UIState()
    data class Success(val events: List<Event>, val isOffline: Boolean = false) : UIState()
    data class Error(val message: String) : UIState()
}
