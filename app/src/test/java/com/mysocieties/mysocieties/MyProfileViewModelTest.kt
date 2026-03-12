package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * Unit tests for MyProfileViewModel.
 *
 * Tests cover:
 *  - Initial signedOut is false
 *  - signOut() calls auth.signOut()
 *  - signOut() emits signedOut = true
 *  - clearError() sets errorMessage to null
 *  - loadProfileName() sets error when no authenticated user
 */
class MyProfileViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var mockAuth: FirebaseAuth
    private lateinit var viewModel: MyProfileViewModel

    @Before
    fun setUp() {
        mockAuth = mock()
        viewModel = MyProfileViewModel(mockAuth)
    }

    @Test
    fun `initial signedOut value is false`() {
        assertFalse(viewModel.signedOut.value!!)
    }

    @Test
    fun `signOut calls auth signOut`() {
        viewModel.signOut()
        verify(mockAuth).signOut()
    }

    @Test
    fun `signOut emits signedOut true`() {
        viewModel.signOut()
        assertTrue(viewModel.signedOut.value!!)
    }

    @Test
    fun `clearError sets errorMessage to null`() {
        viewModel.clearError()
        assertNull(viewModel.errorMessage.value)
    }

    @Test
    fun `loadProfileName sets error when no authenticated user`() {
        whenever(mockAuth.currentUser).thenReturn(null)
        viewModel.loadProfileName()
        assertEquals("No authenticated user found.", viewModel.errorMessage.value)
    }
}
