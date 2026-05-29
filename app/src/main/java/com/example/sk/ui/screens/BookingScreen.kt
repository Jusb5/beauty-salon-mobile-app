package com.example.sk.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sk.R
import com.example.sk.data.model.Master
import com.example.sk.data.model.Service
import com.example.sk.ui.viewmodel.BookingViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun BookingScreen(
    service: Service,
    master: Master,
    initialName: String,
    initialPhone: String,
    onBookingSuccess: (String, String) -> Unit,
    snackbarHostState: SnackbarHostState,
    viewModel: BookingViewModel = viewModel { BookingViewModel(service, master) },
) {
    val uiState by viewModel.uiState.collectAsState()
    val dateFormatter = remember { DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("ru")) }
    val dates = remember { (0..6).map { LocalDate.now().plusDays(it.toLong()) } }

    LaunchedEffect(initialName, initialPhone) {
        if (initialName.isNotBlank() || initialPhone.isNotBlank()) {
            viewModel.setClientInfo(initialName, initialPhone)
        }
    }

    LaunchedEffect(uiState.success) {
        if (uiState.success) {
            onBookingSuccess(uiState.clientName, uiState.clientPhone)
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column {
                Text(
                    text = service.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = master.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.price, service.price),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        item {
            Text(
                text = stringResource(R.string.select_date),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            LazyRow(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(dates) { date ->
                    FilterChip(
                        selected = uiState.selectedDate == date,
                        onClick = { viewModel.selectDate(date) },
                        label = { Text(date.format(dateFormatter)) },
                    )
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.select_time),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            if (uiState.isLoadingSlots) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(top = 16.dp),
                    color = MaterialTheme.colorScheme.primary,
                )
            } else if (uiState.slots.none { it.available }) {
                Text(
                    text = stringResource(R.string.no_slots),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            } else {
                val availableSlots = uiState.slots.filter { it.available }
                LazyRow(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(availableSlots, key = { it.time }) { slot ->
                        FilterChip(
                            selected = uiState.selectedTime == slot.time,
                            onClick = { viewModel.selectTime(slot.time) },
                            label = { Text(slot.time) },
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = uiState.clientName,
                onValueChange = { viewModel.setClientInfo(it, uiState.clientPhone) },
                label = { Text(stringResource(R.string.client_name)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }

        item {
            OutlinedTextField(
                value = uiState.clientPhone,
                onValueChange = { viewModel.setClientInfo(uiState.clientName, it) },
                label = { Text(stringResource(R.string.client_phone)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            )
        }

        item {
            Button(
                onClick = viewModel::submitBooking,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSubmitting && uiState.selectedTime != null,
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator()
                } else {
                    Text(stringResource(R.string.confirm_booking))
                }
            }
        }
    }
}
