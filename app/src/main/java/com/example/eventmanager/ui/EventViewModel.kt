package com.example.eventmanager.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.eventmanager.data.model.Event
import com.example.eventmanager.data.repository.EventRepository
import com.example.eventmanager.ui.state.UIState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class EventViewModel(private val repository: EventRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val uiState: StateFlow<UIState> = combine(
        repository.getEventsWithFavorites(),
        _searchQuery
    ) { result, query ->
        val (events, isOffline, error) = result
        val filtered = if (query.isEmpty()) events
                       else events.filter { it.titulo.contains(query, ignoreCase = true) }

        if (filtered.isEmpty() && error != null && !isOffline) {
            UIState.Error(error)
        } else {
            UIState.Success(filtered, isOffline)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UIState.Loading)

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun toggleFavorite(event: Event) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleFavorite(event.id)
        }
    }

    class Factory(private val repository: EventRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EventViewModel(repository) as T
        }
    }
}
