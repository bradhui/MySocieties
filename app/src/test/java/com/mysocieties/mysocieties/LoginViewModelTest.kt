package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

class LoginViewModelTest {

    // Forces LiveData to execute synchronously so we can assert on it in tests
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock private lateinit var mockAuth: FirebaseAuth
    @Mock private lateinit var mockUser: FirebaseUser
    @Mock private lateinit var mockTask: Task<AuthResult>

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
    }

    @Test
    fun `initial login state is Idle`() {
        val viewModel = LoginViewModel(mockAuth)
        assertEquals(LoginViewModel.LoginState.Idle, viewModel.loginState.value)
    }

    @Test
    fun `checkCurrentUser emits Success when user is already logged in`() {
        whenever(mockAuth.currentUser).thenReturn(mockUser)

        val viewModel = LoginViewModel(mockAuth)
        viewModel.checkCurrentUser()

        assertEquals(LoginViewModel.LoginState.Success, viewModel.loginState.value)
    }

    @Test
    fun `checkCurrentUser stays Idle when no user is signed in`() {
        whenever(mockAuth.currentUser).thenReturn(null)

        val viewModel = LoginViewModel(mockAuth)
        viewModel.checkCurrentUser()

        assertEquals(LoginViewModel.LoginState.Idle, viewModel.loginState.value)
    }

    @Test
    fun `signIn emits Loading state immediately`() {
        whenever(mockAuth.signInWithEmailAndPassword(any(), any())).thenReturn(mockTask)
        whenever(mockTask.addOnCompleteListener(any())).thenReturn(mockTask)

        val viewModel = LoginViewModel(mockAuth)
        viewModel.signIn("test@bath.ac.uk", "password123")

        assertEquals(LoginViewModel.LoginState.Loading, viewModel.loginState.value)
    }

    @Test
    fun `signIn emits Success on valid credentials`() {
        whenever(mockAuth.signInWithEmailAndPassword(any(), any())).thenReturn(mockTask)
        whenever(mockTask.addOnCompleteListener(any())).thenAnswer { invocation ->
            @Suppress("UNCHECKED_CAST")
            val listener = invocation.arguments[0] as OnCompleteListener<AuthResult>
            whenever(mockTask.isSuccessful).thenReturn(true)
            listener.onComplete(mockTask)
            mockTask
        }

        val viewModel = LoginViewModel(mockAuth)
        viewModel.signIn("test@bath.ac.uk", "password123")

        assertEquals(LoginViewModel.LoginState.Success, viewModel.loginState.value)
    }

    @Test
    fun `signIn emits Error with message on failed authentication`() {
        whenever(mockAuth.signInWithEmailAndPassword(any(), any())).thenReturn(mockTask)
        whenever(mockTask.addOnCompleteListener(any())).thenAnswer { invocation ->
            @Suppress("UNCHECKED_CAST")
            val listener = invocation.arguments[0] as OnCompleteListener<AuthResult>
            whenever(mockTask.isSuccessful).thenReturn(false)
            whenever(mockTask.exception).thenReturn(Exception("Invalid credentials"))
            listener.onComplete(mockTask)
            mockTask
        }

        val viewModel = LoginViewModel(mockAuth)
        viewModel.signIn("test@bath.ac.uk", "wrongpassword")

        assertTrue(viewModel.loginState.value is LoginViewModel.LoginState.Error)
        assertEquals(
            "Invalid credentials",
            (viewModel.loginState.value as LoginViewModel.LoginState.Error).message
        )
    }

    @Test
    fun `signIn emits default error message when exception has no message`() {
        whenever(mockAuth.signInWithEmailAndPassword(any(), any())).thenReturn(mockTask)
        whenever(mockTask.addOnCompleteListener(any())).thenAnswer { invocation ->
            @Suppress("UNCHECKED_CAST")
            val listener = invocation.arguments[0] as OnCompleteListener<AuthResult>
            whenever(mockTask.isSuccessful).thenReturn(false)
            whenever(mockTask.exception).thenReturn(null)
            listener.onComplete(mockTask)
            mockTask
        }

        val viewModel = LoginViewModel(mockAuth)
        viewModel.signIn("test@bath.ac.uk", "wrongpassword")

        assertEquals(
            "Authentication failed. Please try again.",
            (viewModel.loginState.value as LoginViewModel.LoginState.Error).message
        )
    }
}
