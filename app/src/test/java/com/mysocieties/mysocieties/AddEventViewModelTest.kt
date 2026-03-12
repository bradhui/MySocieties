package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Unit tests for AddEventViewModel — validation logic only (no Firebase).
 *
 * Tests cover:
 *  - Valid input returns Valid
 *  - Empty event name returns EventNameRequired
 *  - Empty location returns LocationRequired
 *  - Empty societyId returns SocietyRequired
 *  - Empty date returns DateRequired
 *  - Empty time returns TimeRequired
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
        val result = viewModel.validateInput(
            eventName = "Tech Talk",
            location = "Room 1",
            date = "2026-03-20",
            time = "14:00",
            selectedSocietyId = "soc123"
        )
        assertEquals(AddEventViewModel.ValidationResult.Valid, result)
    }

    @Test
    fun `validateInput returns EventNameRequired when name is blank`() {
        val result = viewModel.validateInput(
            eventName = "",
            location = "Room 1",
            date = "2026-03-20",
            time = "14:00",
            selectedSocietyId = "soc123"
        )
        assertEquals(AddEventViewModel.ValidationResult.EventNameRequired, result)
    }

    @Test
    fun `validateInput returns LocationRequired when location is blank`() {
        val result = viewModel.validateInput(
            eventName = "Tech Talk",
            location = "",
            date = "2026-03-20",
            time = "14:00",
            selectedSocietyId = "soc123"
        )
        assertEquals(AddEventViewModel.ValidationResult.LocationRequired, result)
    }

    @Test
    fun `validateInput returns SocietyRequired when societyId is blank`() {
        val result = viewModel.validateInput(
            eventName = "Tech Talk",
            location = "Room 1",
            date = "2026-03-20",
            time = "14:00",
            selectedSocietyId = ""
        )
        assertEquals(AddEventViewModel.ValidationResult.SocietyRequired, result)
    }

    @Test
    fun `validateInput returns DateRequired when date is blank`() {
        val result = viewModel.validateInput(
            eventName = "Tech Talk",
            location = "Room 1",
            date = "",
            time = "14:00",
            selectedSocietyId = "soc123"
        )
        assertEquals(AddEventViewModel.ValidationResult.DateRequired, result)
    }

    @Test
    fun `validateInput returns TimeRequired when time is blank`() {
        val result = viewModel.validateInput(
            eventName = "Tech Talk",
            location = "Room 1",
            date = "2026-03-20",
            time = "",
            selectedSocietyId = "soc123"
        )
        assertEquals(AddEventViewModel.ValidationResult.TimeRequired, result)
    }
}
