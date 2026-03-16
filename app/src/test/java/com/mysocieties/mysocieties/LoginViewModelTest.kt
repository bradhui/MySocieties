package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import io.mockk.*
import io.mockk.impl.annotations.MockK
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var viewModel: LoginViewModel

    @MockK(relaxed = true)
    lateinit var auth: FirebaseAuth

    @MockK
    lateinit var firebaseUser: FirebaseUser

    @Before
    fun setup() {
        MockKAnnotations.init(this)

        // Mock the static FirebaseAuth.getInstance()
        mockkStatic(FirebaseAuth::class)
        every { FirebaseAuth.getInstance() } returns auth

        viewModel = LoginViewModel()
    }

    @Test
    fun `checkCurrentUser emits Success when user is already logged in`() {
        // Arrange
        every { auth.currentUser } returns firebaseUser

        // Act
        viewModel.checkCurrentUser()

        // Assert
        assertEquals(LoginViewModel.LoginState.Success, viewModel.loginState.value)
    }

    @Test
    fun `checkCurrentUser remains Idle when no user is logged in`() {
        // Arrange
        every { auth.currentUser } returns null

        // Act
        viewModel.checkCurrentUser()

        // Assert
        assertEquals(LoginViewModel.LoginState.Idle, viewModel.loginState.value)
    }

    @Test
    fun `signIn success updates state to Loading then Success`() {
        // Arrange
        val mockTask = mockk<Task<AuthResult>>()
        every { auth.signInWithEmailAndPassword(any(), any()) } returns mockTask
        every { mockTask.isSuccessful } returns true

        val completeListener = slot<OnCompleteListener<AuthResult>>()
        every { mockTask.addOnCompleteListener(capture(completeListener)) } returns mockTask

        // Act
        viewModel.signIn("test@example.com", "password123")

        // Assert Loading state
        assertEquals(LoginViewModel.LoginState.Loading, viewModel.loginState.value)

        // Trigger completion
        completeListener.captured.onComplete(mockTask)

        // Assert Success state
        assertEquals(LoginViewModel.LoginState.Success, viewModel.loginState.value)
    }

    @Test
    fun `signIn failure updates state to Error`() {
        // Arrange
        val mockTask = mockk<Task<AuthResult>>()
        val exception = Exception("Invalid credentials")

        every { auth.signInWithEmailAndPassword(any(), any()) } returns mockTask
        every { mockTask.isSuccessful } returns false
        every { mockTask.exception } returns exception

        val completeListener = slot<OnCompleteListener<AuthResult>>()
        every { mockTask.addOnCompleteListener(capture(completeListener)) } returns mockTask

        // Act
        viewModel.signIn("wrong@example.com", "wrongpass")

        // Trigger completion
        completeListener.captured.onComplete(mockTask)

        // Assert Error state
        val state = viewModel.loginState.value
        assertTrue(state is LoginViewModel.LoginState.Error)
        assertEquals("Invalid credentials", (state as LoginViewModel.LoginState.Error).message)
    }

    @Test
    fun `signIn failure with null exception produces generic error message`() {
        val mockTask = mockk<Task<AuthResult>>()
        every { auth.signInWithEmailAndPassword(any(), any()) } returns mockTask
        every { mockTask.isSuccessful } returns false
        every { mockTask.exception   } returns null

        val listener = slot<OnCompleteListener<AuthResult>>()
        every { mockTask.addOnCompleteListener(capture(listener)) } returns mockTask

        viewModel.signIn("test@example.com", "password123")
        listener.captured.onComplete(mockTask)

        val state = viewModel.loginState.value
        assertTrue(state is LoginViewModel.LoginState.Error)
        assertTrue((state as LoginViewModel.LoginState.Error).message.isNotEmpty())
    }
}