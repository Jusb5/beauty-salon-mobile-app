package com.example.sk.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sk.data.model.Master
import com.example.sk.data.repository.NetworkException
import com.example.sk.data.repository.SalonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MastersUiState(
    val masters: List<Master> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

class MastersViewModel(
    private val serviceId: Long,
    private val repository: SalonRepository = SalonRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(MastersUiState(isLoading = true))
    val uiState: StateFlow<MastersUiState> = _uiState.asStateFlow()

    init {
        loadMasters()
    }

    fun loadMasters() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.getMasters(serviceId)
                .onSuccess { masters ->
                    _uiState.value = MastersUiState(masters = masters, isLoading = false)
                }
                .onFailure { e ->
                    _uiState.value = MastersUiState(
                        isLoading = false,
                        error = if (e is NetworkException) "Ошибка сети" else e.message,
                    )
                }
        }
    }
}
