package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever

class MyProfileViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock private lateinit var mockAuth: FirebaseAuth
    @Mock private lateinit var mockUser: FirebaseUser

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
    }

    @Test
    fun `initial profile name is null before loading`() {
        val viewModel = MyProfileViewModel(mockAuth)
        assertNull(viewModel.profileName.value)
    }

    @Test
    fun `loadProfileName emits error when no user is authenticated`() {
        whenever(mockAuth.currentUser).thenReturn(null)

        val viewModel = MyProfileViewModel(mockAuth)
        viewModel.loadProfileName()

        assertEquals("No authenticated user found.", viewModel.errorMessage.value)
    }

    @Test
    fun `clearError sets error message to null`() {
        whenever(mockAuth.currentUser).thenReturn(null)

        val viewModel = MyProfileViewModel(mockAuth)
        viewModel.loadProfileName() // triggers an error
        viewModel.clearError()

        assertNull(viewModel.errorMessage.value)
    }

    @Test
    fun `initial studentProfile is null before loading`() {
        val viewModel = MyProfileViewModel(mockAuth)
        assertNull(viewModel.studentProfile.value)
    }
}
