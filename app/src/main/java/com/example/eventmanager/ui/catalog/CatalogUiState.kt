package com.example.eventmanager.ui.catalog

import com.example.eventmanager.data.model.Event

sealed class CatalogUiState {
    object Loading : CatalogUiState()
    data class Success(val events: List<Event>, val isOffline: Boolean = false) : CatalogUiState()
    data class Error(val message: String) : CatalogUiState()
}
