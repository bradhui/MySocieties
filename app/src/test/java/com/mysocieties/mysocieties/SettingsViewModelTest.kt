package com.mysocieties.mysocieties

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import io.mockk.*
import io.mockk.impl.annotations.MockK
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    @MockK(relaxed = true)
    lateinit var application: Application

    @MockK(relaxed = true)
    lateinit var sharedPrefs: SharedPreferences

    @MockK(relaxed = true)
    lateinit var prefsEditor: SharedPreferences.Editor

    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setup() {
        MockKAnnotations.init(this)

        // Mock the SharedPreferences retrieval
        every { application.getSharedPreferences("app_settings", Context.MODE_PRIVATE) } returns sharedPrefs

        // Mock the Editor for saving data
        every { sharedPrefs.edit() } returns prefsEditor
        every { prefsEditor.putBoolean(any(), any()) } returns prefsEditor
        every { prefsEditor.putString(any(), any()) } returns prefsEditor

        // Mock initial load values
        every { sharedPrefs.getBoolean("dark_mode", false) } returns true
        every { sharedPrefs.getString("font_size", "medium") } returns "large"

        // Initialize ViewModel (this triggers loadSettings via init)
        viewModel = SettingsViewModel(application)
    }

    @Test
    fun `init correctly loads settings from SharedPreferences`() {
        // Assert values set in the @Before setup
        assertEquals(true, viewModel.darkMode.value)
        assertEquals("large", viewModel.fontSize.value)
    }

    @Test
    fun `setDarkMode updates LiveData and saves to SharedPreferences`() {
        // Act
        viewModel.setDarkMode(false)

        // Assert LiveData updated
        assertEquals(false, viewModel.darkMode.value)

        // Verify SharedPreferences interaction
        verify { prefsEditor.putBoolean("dark_mode", false) }
        verify { prefsEditor.apply() }
    }

    @Test
    fun `setFontSize updates LiveData and saves to SharedPreferences`() {
        // Act
        viewModel.setFontSize("small")

        // Assert LiveData updated
        assertEquals("small", viewModel.fontSize.value)

        // Verify SharedPreferences interaction
        verify { prefsEditor.putString("font_size", "small") }
        verify { prefsEditor.apply() }
    }
}