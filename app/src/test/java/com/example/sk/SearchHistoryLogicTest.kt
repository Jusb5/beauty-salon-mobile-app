package com.example.sk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Логика истории поиска (требование методички: не более 10 элементов). */
class SearchHistoryLogicTest {

    private fun addToHistory(existing: List<String>, query: String, max: Int = 10): List<String> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return existing
        return (listOf(trimmed) + existing.filter { it != trimmed }).take(max)
    }

    @Test
    fun newQueryAppearsFirst() {
        val result = addToHistory(listOf("маникюр"), "стрижка")
        assertEquals(listOf("стрижка", "маникюр"), result)
    }

    @Test
    fun historyLimitedToTen() {
        val existing = (1..10).map { "запрос$it" }
        val result = addToHistory(existing, "новый")
        assertEquals(10, result.size)
        assertEquals("новый", result.first())
    }

    @Test
    fun blankQueryNotAdded() {
        val existing = listOf("а")
        val result = addToHistory(existing, "   ")
        assertEquals(existing, result)
    }

    @Test
    fun duplicateMovedToTop() {
        val result = addToHistory(listOf("б", "а"), "а")
        assertEquals(listOf("а", "б"), result)
    }
}
