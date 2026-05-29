package com.example.sk.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sk.R
import com.example.sk.data.model.Service
import com.example.sk.ui.LocalAppPreferences
import com.example.sk.ui.components.ErrorScreen
import com.example.sk.ui.components.LoadingScreen
import com.example.sk.ui.components.SalonSearchSection
import com.example.sk.ui.viewmodel.SearchStatus
import com.example.sk.ui.viewmodel.SearchViewModel
import com.example.sk.ui.viewmodel.SearchViewModelFactory
import com.example.sk.ui.viewmodel.ServicesViewModel

@Composable
fun ServicesScreen(
    onServiceClick: (Service) -> Unit,
    servicesViewModel: ServicesViewModel = viewModel(),
) {
    val preferences = LocalAppPreferences.current
    val searchViewModel: SearchViewModel = viewModel(factory = SearchViewModelFactory(preferences))
    val searchState by searchViewModel.uiState.collectAsState()
    val servicesState by servicesViewModel.uiState.collectAsState()

    val displayServices = when {
        searchState.query.isNotBlank() && searchState.status == SearchStatus.Success -> searchState.results
        searchState.query.isNotBlank() -> emptyList()
        else -> servicesState.services
    }

    val showServicesList = searchState.status != SearchStatus.Empty &&
        searchState.status != SearchStatus.Error

    Column(modifier = Modifier.fillMaxSize()) {
        SalonSearchSection(
            state = searchState,
            onQueryChange = searchViewModel::onQueryChange,
            onFocusChanged = searchViewModel::onFocusChanged,
            onClear = searchViewModel::clearQuery,
            onHistoryItemClick = searchViewModel::selectHistoryItem,
            onClearHistory = searchViewModel::clearHistory,
            onRetry = searchViewModel::retryLastSearch,
        ) {
            when {
                searchState.status == SearchStatus.Loading -> LoadingScreen()
                servicesState.isLoading && searchState.query.isBlank() -> LoadingScreen()
                servicesState.error != null && searchState.query.isBlank() -> ErrorScreen(
                    message = servicesState.error!!,
                    onRetry = servicesViewModel::loadServices,
                )
                showServicesList -> {
                    if (displayServices.isEmpty() && searchState.query.isBlank() && !servicesState.isLoading) {
                        LoadingScreen()
                    } else {
                        ServicesList(
                            services = displayServices,
                            onServiceClick = { service ->
                                searchViewModel.onResultClicked(service)
                                onServiceClick(service)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServicesList(
    services: List<Service>,
    onServiceClick: (Service) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(services, key = { it.id }) { service ->
            ServiceCard(service = service, onClick = { onServiceClick(service) })
        }
    }
}

@Composable
private fun ServiceCard(
    service: Service,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = service.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = service.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.duration, service.durationMinutes),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        text = stringResource(R.string.price, service.price),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
