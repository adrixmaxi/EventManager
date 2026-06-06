package com.example.eventmanager.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.eventmanager.data.model.Event
import com.example.eventmanager.data.repository.EventRepository
import com.example.eventmanager.ui.state.UIState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModel(
    private val repository: EventRepository,
    private val themePreferences: com.example.eventmanager.data.local.ThemePreferences
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _onlyFavorites = MutableStateFlow(false)

    val uiState: StateFlow<UIState> = combine(
        themePreferences.isOfflineMode.flatMapLatest { isOfflineManual ->
            repository.getEventsWithFavorites(isOfflineManual)
        },
        _searchQuery,
        _onlyFavorites
    ) { result, query, onlyFavs ->
        val (events, isOffline, error) = result
        
        val filtered = events.filter { event ->
            val matchesQuery = event.titulo.contains(query, ignoreCase = true)
            val matchesFav = if (onlyFavs) event.isFavorite else true
            matchesQuery && matchesFav
        }

        if (filtered.isEmpty() && error != null && !isOffline) {
            UIState.Error(error)
        } else {
            UIState.Success(filtered, isOffline)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UIState.Loading
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun setFavoritesMode(enabled: Boolean) {
        _onlyFavorites.value = enabled
    }

    fun toggleFavorite(eventId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(eventId)
        }
    }

    class Factory(
        private val repository: EventRepository,
        private val themePreferences: com.example.eventmanager.data.local.ThemePreferences
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CatalogViewModel(repository, themePreferences) as T
        }
    }
}
