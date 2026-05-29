package com.example.sk.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sk.data.local.AppPreferences
import com.example.sk.data.model.User
import com.example.sk.data.repository.NetworkException
import com.example.sk.data.repository.SalonRepository
import com.example.sk.data.repository.ServerException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
)

class AuthViewModel(
    private val repository: SalonRepository = SalonRepository(),
    private val preferences: AppPreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(phone: String, password: String, onSuccess: (User) -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            repository.login(phone, password)
                .onSuccess { user ->
                    preferences.saveUser(user.id, user.name, user.phone)
                    _uiState.value = AuthUiState()
                    onSuccess(user)
                }
                .onFailure { e ->
                    _uiState.value = AuthUiState(error = mapError(e))
                }
        }
    }

    fun register(name: String, phone: String, password: String, onSuccess: (User) -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            repository.register(name, phone, password)
                .onSuccess { user ->
                    preferences.saveUser(user.id, user.name, user.phone)
                    _uiState.value = AuthUiState()
                    onSuccess(user)
                }
                .onFailure { e ->
                    _uiState.value = AuthUiState(error = mapError(e))
                }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun mapError(e: Throwable): String = when (e) {
        is NetworkException -> "Ошибка сети. Запустите сервер."
        is ServerException -> e.message ?: "Ошибка сервера"
        else -> e.message ?: "Неизвестная ошибка"
    }
}
