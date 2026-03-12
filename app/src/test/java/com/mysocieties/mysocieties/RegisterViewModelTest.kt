package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.firebase.auth.FirebaseAuth
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

/**
 * Unit tests for RegisterViewModel.
 *
 * Tests cover:
 *  - Initial state is Idle
 *  - register() emits Loading immediately on call
 *  - register() emits Error when Firebase auth fails
 *  - RegisterState.Error holds message
 *  - RegisterState sealed subclasses are distinct
 */
class RegisterViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var mockAuth: FirebaseAuth
    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setUp() {
        mockAuth = mock()
        viewModel = RegisterViewModel(mockAuth)
    }

    @Test
    fun `initial state is Idle`() {
        assertEquals(RegisterViewModel.RegisterState.Idle, viewModel.registerState.value)
    }

    @Test
    fun `register emits Loading immediately`() {
        val mockTask: com.google.android.gms.tasks.Task<com.google.firebase.auth.AuthResult> = mock()
        whenever(mockAuth.createUserWithEmailAndPassword(any(), any())).thenReturn(mockTask)
        whenever(mockTask.addOnSuccessListener(any())).thenReturn(mockTask)
        whenever(mockTask.addOnFailureListener(any())).thenReturn(mockTask)

        viewModel.register("a@b.com", "pass123", "Alice", "alice99", "CS", "2")

        assertEquals(RegisterViewModel.RegisterState.Loading, viewModel.registerState.value)
    }

    @Test
    fun `register emits Error when Firebase throws failure`() {
        val mockTask: com.google.android.gms.tasks.Task<com.google.firebase.auth.AuthResult> = mock()
        whenever(mockAuth.createUserWithEmailAndPassword(any(), any())).thenReturn(mockTask)
        whenever(mockTask.addOnSuccessListener(any())).thenReturn(mockTask)
        whenever(mockTask.addOnFailureListener(any())).thenAnswer { invocation ->
            val listener = invocation.getArgument<com.google.android.gms.tasks.OnFailureListener>(0)
            listener.onFailure(Exception("Email already in use"))
            mockTask
        }

        viewModel.register("a@b.com", "pass123", "Alice", "alice99", "CS", "2")

        val state = viewModel.registerState.value
        assertTrue(state is RegisterViewModel.RegisterState.Error)
        assertEquals("Email already in use", (state as RegisterViewModel.RegisterState.Error).message)
    }

    @Test
    fun `RegisterState Error holds correct message`() {
        val error = RegisterViewModel.RegisterState.Error("Registration failed")
        assertEquals("Registration failed", error.message)
    }

    @Test
    fun `RegisterState sealed subclasses are distinct`() {
        val idle = RegisterViewModel.RegisterState.Idle
        val loading = RegisterViewModel.RegisterState.Loading
        val success = RegisterViewModel.RegisterState.Success
        assert(idle != loading)
        assert(loading != success)
        assert(idle != success)
    }
}
