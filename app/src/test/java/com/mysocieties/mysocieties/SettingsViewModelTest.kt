package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import android.app.Application
import android.content.Context
import android.content.SharedPreferences

/**
 * Unit tests for SettingsViewModel.
 *
 * Tests cover:
 *  - setDarkMode(true) updates LiveData to true
 *  - setDarkMode(false) updates LiveData to false
 *  - setFontSize("large") updates LiveData
 *  - setFontSize("small") updates LiveData
 */
class SettingsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private fun buildViewModel(): SettingsViewModel {
        val mockEditor: SharedPreferences.Editor = mock()
        whenever(mockEditor.putBoolean(org.mockito.kotlin.any(), org.mockito.kotlin.any())).thenReturn(mockEditor)
        whenever(mockEditor.putString(org.mockito.kotlin.any(), org.mockito.kotlin.any())).thenReturn(mockEditor)

        val mockPrefs: SharedPreferences = mock()
        whenever(mockPrefs.getBoolean("dark_mode", false)).thenReturn(false)
        whenever(mockPrefs.getString("font_size", "medium")).thenReturn("medium")
        whenever(mockPrefs.edit()).thenReturn(mockEditor)

        val mockApp: Application = mock()
        whenever(mockApp.getSharedPreferences("app_settings", Context.MODE_PRIVATE))
            .thenReturn(mockPrefs)

        return SettingsViewModel(mockApp)
    }

    @Test
    fun `setDarkMode true updates darkMode LiveData`() {
        val vm = buildViewModel()
        vm.setDarkMode(true)
        assertTrue(vm.darkMode.value!!)
    }

    @Test
    fun `setDarkMode false updates darkMode LiveData`() {
        val vm = buildViewModel()
        vm.setDarkMode(false)
        assertFalse(vm.darkMode.value!!)
    }

    @Test
    fun `setFontSize large updates fontSize LiveData`() {
        val vm = buildViewModel()
        vm.setFontSize("large")
        assertEquals("large", vm.fontSize.value)
    }

    @Test
    fun `setFontSize small updates fontSize LiveData`() {
        val vm = buildViewModel()
        vm.setFontSize("small")
        assertEquals("small", vm.fontSize.value)
    }
}
