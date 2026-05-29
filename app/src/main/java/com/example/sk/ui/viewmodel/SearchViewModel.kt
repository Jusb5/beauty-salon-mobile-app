package com.example.sk.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sk.data.local.SearchHistoryRepository
import com.example.sk.data.model.Service
import com.example.sk.data.repository.NetworkException
import com.example.sk.data.repository.SalonRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class SearchStatus {
    Idle,
    Loading,
    Success,
    Empty,
    Error,
}

data class SearchUiState(
    val query: String = "",
    val results: List<Service> = emptyList(),
    val history: List<String> = emptyList(),
    val status: SearchStatus = SearchStatus.Idle,
    val isSearchFocused: Boolean = false,
    val error: String? = null,
)

class SearchViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: SalonRepository = SalonRepository(),
    private val historyRepository: SearchHistoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SearchUiState(query = savedStateHandle[KEY_QUERY] ?: ""),
    )
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var lastFailedQuery: String? = null

    init {
        refreshHistory()
        val saved = savedStateHandle[KEY_QUERY] ?: ""
        if (saved.isNotBlank()) {
            performSearch(saved, addToHistory = false)
        }
    }

    fun onQueryChange(query: String) {
        savedStateHandle[KEY_QUERY] = query
        _uiState.value = _uiState.value.copy(query = query)
        if (query.isBlank()) {
            searchJob?.cancel()
            _uiState.value = _uiState.value.copy(
                results = emptyList(),
                status = SearchStatus.Idle,
                error = null,
            )
        } else {
            scheduleSearch(query)
        }
    }

    fun onFocusChanged(focused: Boolean) {
        _uiState.value = _uiState.value.copy(isSearchFocused = focused)
        if (focused) refreshHistory()
    }

    fun clearQuery() {
        searchJob?.cancel()
        savedStateHandle[KEY_QUERY] = ""
        _uiState.value = _uiState.value.copy(
            query = "",
            results = emptyList(),
            status = SearchStatus.Idle,
            error = null,
        )
    }

    fun selectHistoryItem(item: String) {
        savedStateHandle[KEY_QUERY] = item
        _uiState.value = _uiState.value.copy(query = item, isSearchFocused = false)
        performSearch(item, addToHistory = true)
    }

    fun clearHistory() {
        historyRepository.clearHistory()
        refreshHistory()
    }

    fun retryLastSearch() {
        val query = lastFailedQuery ?: _uiState.value.query
        if (query.isNotBlank()) performSearch(query, addToHistory = false)
    }

    fun onResultClicked(service: Service) {
        val query = _uiState.value.query
        if (query.isNotBlank()) {
            historyRepository.addQuery(query)
            refreshHistory()
        }
    }

    private fun scheduleSearch(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(DEBOUNCE_MS)
            performSearch(query, addToHistory = false)
        }
    }

    private fun performSearch(query: String, addToHistory: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(status = SearchStatus.Loading, error = null)
            repository.searchServices(query)
                .onSuccess { results ->
                    lastFailedQuery = null
                    if (addToHistory) historyRepository.addQuery(query)
                    refreshHistory()
                    _uiState.value = _uiState.value.copy(
                        results = results,
                        status = if (results.isEmpty()) SearchStatus.Empty else SearchStatus.Success,
                    )
                }
                .onFailure { e ->
                    lastFailedQuery = query
                    val message = if (e is NetworkException) {
                        "Ошибка сети. Проверьте подключение к серверу."
                    } else {
                        e.message ?: "Ошибка поиска"
                    }
                    _uiState.value = _uiState.value.copy(
                        status = SearchStatus.Error,
                        error = message,
                        results = emptyList(),
                    )
                }
        }
    }

    private fun refreshHistory() {
        _uiState.value = _uiState.value.copy(history = historyRepository.getHistory())
    }

    companion object {
        private const val KEY_QUERY = "search_query"
        private const val DEBOUNCE_MS = 400L
    }
}
