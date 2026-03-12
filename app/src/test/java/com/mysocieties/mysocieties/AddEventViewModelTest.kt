package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Unit tests for AddEventViewModel validation logic (no Firebase calls).
 * Tests: valid input, and each of the 5 individual validation failure cases.
 */
class AddEventViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: AddEventViewModel

    @Before
    fun setUp() {
        viewModel = AddEventViewModel()
    }

    @Test
    fun `validateInput returns Valid for complete input`() {
        val result = viewModel.validateInput("Tech Talk", "Room 1", "2026-03-20", "14:00", "soc123")
        assertEquals(AddEventViewModel.ValidationResult.Valid, result)
    }

    @Test
    fun `validateInput returns EventNameRequired when name is blank`() {
        val result = viewModel.validateInput("", "Room 1", "2026-03-20", "14:00", "soc123")
        assertEquals(AddEventViewModel.ValidationResult.EventNameRequired, result)
    }

    @Test
    fun `validateInput returns LocationRequired when location is blank`() {
        val result = viewModel.validateInput("Tech Talk", "", "2026-03-20", "14:00", "soc123")
        assertEquals(AddEventViewModel.ValidationResult.LocationRequired, result)
    }

    @Test
    fun `validateInput returns SocietyRequired when societyId is blank`() {
        val result = viewModel.validateInput("Tech Talk", "Room 1", "2026-03-20", "14:00", "")
        assertEquals(AddEventViewModel.ValidationResult.SocietyRequired, result)
    }

    @Test
    fun `validateInput returns DateRequired when date is blank`() {
        val result = viewModel.validateInput("Tech Talk", "Room 1", "", "14:00", "soc123")
        assertEquals(AddEventViewModel.ValidationResult.DateRequired, result)
    }

    @Test
    fun `validateInput returns TimeRequired when time is blank`() {
        val result = viewModel.validateInput("Tech Talk", "Room 1", "2026-03-20", "", "soc123")
        assertEquals(AddEventViewModel.ValidationResult.TimeRequired, result)
    }
}
