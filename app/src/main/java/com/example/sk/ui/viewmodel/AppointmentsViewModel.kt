package com.example.sk.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sk.data.model.Appointment
import com.example.sk.data.repository.NetworkException
import com.example.sk.data.repository.SalonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AppointmentsUiState(
    val appointments: List<Appointment> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val phone: String = "",
)

class AppointmentsViewModel(
    private val repository: SalonRepository = SalonRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppointmentsUiState())
    val uiState: StateFlow<AppointmentsUiState> = _uiState.asStateFlow()

    fun setPhone(phone: String) {
        _uiState.value = _uiState.value.copy(phone = phone)
    }

    fun loadAppointments() {
        val phone = _uiState.value.phone.trim()
        if (phone.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Введите номер телефона")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.getAppointments(phone)
                .onSuccess { appointments ->
                    _uiState.value = _uiState.value.copy(
                        appointments = appointments,
                        isLoading = false,
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = if (e is NetworkException) "Ошибка сети" else e.message,
                    )
                }
        }
    }

    fun cancelAppointment(id: Long) {
        viewModelScope.launch {
            repository.cancelAppointment(id)
                .onSuccess { loadAppointments() }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        error = if (e is NetworkException) "Ошибка сети" else e.message,
                    )
                }
        }
    }
}
