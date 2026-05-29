package com.example.sk.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sk.data.model.CreateAppointmentRequest
import com.example.sk.data.model.Master
import com.example.sk.data.model.Service
import com.example.sk.data.model.TimeSlot
import com.example.sk.data.repository.NetworkException
import com.example.sk.data.repository.SalonRepository
import com.example.sk.data.repository.ServerException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class BookingUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val slots: List<TimeSlot> = emptyList(),
    val selectedTime: String? = null,
    val clientName: String = "",
    val clientPhone: String = "",
    val isLoadingSlots: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
)

class BookingViewModel(
    val service: Service,
    val master: Master,
    private val repository: SalonRepository = SalonRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingUiState())
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    init {
        loadSlots()
    }

    fun setClientInfo(name: String, phone: String) {
        _uiState.value = _uiState.value.copy(clientName = name, clientPhone = phone)
    }

    fun selectDate(date: LocalDate) {
        _uiState.value = _uiState.value.copy(selectedDate = date, selectedTime = null)
        loadSlots()
    }

    fun selectTime(time: String) {
        _uiState.value = _uiState.value.copy(selectedTime = time)
    }

    fun loadSlots() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingSlots = true, error = null)
            val dateStr = _uiState.value.selectedDate.format(dateFormatter)
            repository.getTimeSlots(master.id, service.id, dateStr)
                .onSuccess { slots ->
                    _uiState.value = _uiState.value.copy(slots = slots, isLoadingSlots = false)
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoadingSlots = false,
                        error = if (e is NetworkException) "Ошибка сети" else e.message,
                    )
                }
        }
    }

    fun submitBooking() {
        val state = _uiState.value
        val time = state.selectedTime ?: return

        if (state.clientName.isBlank() || state.clientPhone.isBlank()) {
            _uiState.value = state.copy(error = "Заполните имя и телефон")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isSubmitting = true, error = null)
            val request = CreateAppointmentRequest(
                serviceId = service.id,
                masterId = master.id,
                clientName = state.clientName.trim(),
                clientPhone = state.clientPhone.trim(),
                date = state.selectedDate.format(dateFormatter),
                time = time,
            )
            repository.createAppointment(request)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isSubmitting = false, success = true)
                }
                .onFailure { e ->
                    val msg = when (e) {
                        is NetworkException -> "Ошибка сети"
                        is ServerException -> e.message ?: "Ошибка сервера"
                        else -> e.message ?: "Не удалось создать запись"
                    }
                    _uiState.value = _uiState.value.copy(isSubmitting = false, error = msg)
                }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
