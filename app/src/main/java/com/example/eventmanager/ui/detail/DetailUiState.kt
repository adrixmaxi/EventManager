package com.example.eventmanager.ui.detail

import com.example.eventmanager.data.model.Event

sealed class DetailUiState {
    object Loading : DetailUiState()
    data class Success(val event: Event) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}
