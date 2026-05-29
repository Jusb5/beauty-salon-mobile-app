package com.example.sk.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sk.data.model.Service
import com.example.sk.data.repository.NetworkException
import com.example.sk.data.repository.SalonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ServicesUiState(
    val services: List<Service> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

class ServicesViewModel(
    private val repository: SalonRepository = SalonRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(ServicesUiState(isLoading = true))
    val uiState: StateFlow<ServicesUiState> = _uiState.asStateFlow()

    init {
        loadServices()
    }

    fun loadServices() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.getServices()
                .onSuccess { services ->
                    _uiState.value = ServicesUiState(services = services, isLoading = false)
                }
                .onFailure { e ->
                    _uiState.value = ServicesUiState(
                        isLoading = false,
                        error = if (e is NetworkException) "Ошибка сети. Запустите сервер." else e.message,
                    )
                }
        }
    }
}
