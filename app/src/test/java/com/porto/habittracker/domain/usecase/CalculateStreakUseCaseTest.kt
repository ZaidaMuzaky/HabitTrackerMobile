package com.porto.habittracker.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CalculateStreakUseCaseTest {

    private lateinit var useCase: CalculateStreakUseCase

    @Before
    fun setUp() {
        useCase = CalculateStreakUseCase()
    }

    @Test
    fun `test consecutive streak including today`() {
        val today = 100L
        val completedDays = setOf(98L, 99L, 100L)

        val result = useCase(completedDays, today)

        assertEquals("Current streak should be 3", 3, result.currentStreak)
        assertEquals("Best streak should be 3", 3, result.bestStreak)
    }

    @Test
    fun `test grace period when today is not completed but yesterday was completed`() {
        val today = 100L
        // Yesterday (99L) and previous 2 days completed, today (100L) not yet completed
        val completedDays = setOf(97L, 98L, 99L)

        val result = useCase(completedDays, today)

        assertEquals("Current streak should be maintained at 3 during grace period", 3, result.currentStreak)
        assertEquals("Best streak should be 3", 3, result.bestStreak)
    }

    @Test
    fun `test streak broken because of missed days`() {
        val today = 100L
        // Missed yesterday (99L) and today (100L)
        val completedDays = setOf(95L, 96L, 97L)

        val result = useCase(completedDays, today)

        assertEquals("Current streak should be 0 because yesterday was missed", 0, result.currentStreak)
        assertEquals("Best streak should remain 3", 3, result.bestStreak)
    }

    @Test
    fun `test historical best streak higher than current streak`() {
        val today = 100L
        // Historical run of 7 days: 80..86
        // Then gap: 87..98
        // Current run: 99..100 (2 days)
        val historicalRun = (80L..86L).toSet()
        val currentRun = setOf(99L, 100L)
        val completedDays = historicalRun + currentRun

        val result = useCase(completedDays, today)

        assertEquals("Current streak should be 2", 2, result.currentStreak)
        assertEquals("Best streak should be 7", 7, result.bestStreak)
    }

    @Test
    fun `test empty logs produce zero streak`() {
        val today = 100L
        val completedDays = emptySet<Long>()

        val result = useCase(completedDays, today)

        assertEquals("Current streak should be 0 for empty logs", 0, result.currentStreak)
        assertEquals("Best streak should be 0 for empty logs", 0, result.bestStreak)
    }

    @Test
    fun `test future dates are ignored`() {
        val today = 100L
        // Includes today, yesterday, and future date (105L)
        val completedDays = setOf(99L, 100L, 105L)

        val result = useCase(completedDays, today)

        assertEquals("Current streak should only count up to today", 2, result.currentStreak)
        assertEquals("Best streak should ignore future dates", 2, result.bestStreak)
    }
}
