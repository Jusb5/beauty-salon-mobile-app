package com.example.sk.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.sk.data.local.AppPreferences
import com.example.sk.data.local.SearchHistoryRepository

class AuthViewModelFactory(
    private val preferences: AppPreferences,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModel(preferences = preferences) as T
    }
}

class SearchViewModelFactory(
    private val preferences: AppPreferences,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val handle = extras.createSavedStateHandle()
        return SearchViewModel(
            savedStateHandle = handle,
            historyRepository = SearchHistoryRepository(preferences),
        ) as T
    }
}
