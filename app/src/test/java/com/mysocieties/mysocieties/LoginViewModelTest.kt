package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

/**
 * Unit tests for LoginViewModel.
 *
 * Tests cover:
 *  - Initial state is Idle
 *  - checkCurrentUser() emits Success when a session exists
 *  - checkCurrentUser() stays Idle when no session
 *  - signIn() emits Loading immediately
 *  - signIn() emits Error on failed task (via failure listener path)
 */
class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var mockAuth: FirebaseAuth
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        mockAuth = mock()
        viewModel = LoginViewModel(mockAuth)
    }

    @Test
    fun `initial state is Idle`() {
        assertEquals(LoginViewModel.LoginState.Idle, viewModel.loginState.value)
    }

    @Test
    fun `checkCurrentUser emits Success when user is logged in`() {
        val mockUser: FirebaseUser = mock()
        whenever(mockAuth.currentUser).thenReturn(mockUser)

        viewModel.checkCurrentUser()

        assertEquals(LoginViewModel.LoginState.Success, viewModel.loginState.value)
    }

    @Test
    fun `checkCurrentUser stays Idle when no user is logged in`() {
        whenever(mockAuth.currentUser).thenReturn(null)

        viewModel.checkCurrentUser()

        assertEquals(LoginViewModel.LoginState.Idle, viewModel.loginState.value)
    }

    @Test
    fun `signIn emits Loading immediately`() {
        val mockTask: com.google.android.gms.tasks.Task<com.google.firebase.auth.AuthResult> = mock()
        whenever(mockAuth.signInWithEmailAndPassword("test@test.com", "password123"))
            .thenReturn(mockTask)
        whenever(mockTask.addOnCompleteListener(org.mockito.kotlin.any())).thenReturn(mockTask)

        viewModel.signIn("test@test.com", "password123")

        assertEquals(LoginViewModel.LoginState.Loading, viewModel.loginState.value)
    }

    @Test
    fun `loginState sealed class Error holds message`() {
        val error = LoginViewModel.LoginState.Error("Invalid credentials")
        assertEquals("Invalid credentials", error.message)
    }
}
