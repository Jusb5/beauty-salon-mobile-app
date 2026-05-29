package com.example.sk.data.local

class SearchHistoryRepository(private val preferences: AppPreferences) {

    fun getHistory(): List<String> = preferences.getSearchHistory()

    fun addQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        val updated = listOf(trimmed) + getHistory().filter { it != trimmed }
        preferences.saveSearchHistory(updated.take(MAX_ITEMS))
    }

    fun clearHistory() {
        preferences.saveSearchHistory(emptyList())
    }

    companion object {
        const val MAX_ITEMS = 10
    }
}
