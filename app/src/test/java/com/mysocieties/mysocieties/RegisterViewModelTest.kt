package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import io.mockk.*
import io.mockk.impl.annotations.MockK
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RegisterViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var viewModel: RegisterViewModel

    @MockK(relaxed = true)
    lateinit var auth: FirebaseAuth

    @MockK(relaxed = true)
    lateinit var database: DatabaseReference

    @MockK(relaxed = true)
    lateinit var firebaseDatabase: FirebaseDatabase

    @Before
    fun setup() {
        MockKAnnotations.init(this)

        // Mock Auth static
        mockkStatic(FirebaseAuth::class)
        every { FirebaseAuth.getInstance() } returns auth

        // Mock Database static
        mockkStatic(FirebaseDatabase::class)
        every { FirebaseDatabase.getInstance() } returns firebaseDatabase
        every { firebaseDatabase.reference } returns database

        viewModel = RegisterViewModel()
    }

    @Test
    fun `register success path - auth and database succeed`() {
        // Mock Auth Result
        val authTask = mockk<Task<AuthResult>>()
        val authResult = mockk<AuthResult>()
        val firebaseUser = mockk<FirebaseUser>()

        every { auth.createUserWithEmailAndPassword(any(), any()) } returns authTask
        every { authResult.user } returns firebaseUser
        every { firebaseUser.uid } returns "new_uid_123"

        val authSuccessCaptor = slot<OnSuccessListener<AuthResult>>()
        every { authTask.addOnSuccessListener(capture(authSuccessCaptor)) } returns authTask
        every { authTask.addOnFailureListener(any()) } returns authTask

        // Mock Database Task
        val dbTask = mockk<Task<Void>>()
        every { database.child("students").child("new_uid_123").setValue(any()) } returns dbTask

        val dbSuccessCaptor = slot<OnSuccessListener<Void>>()
        every { dbTask.addOnSuccessListener(capture(dbSuccessCaptor)) } returns dbTask
        every { dbTask.addOnFailureListener(any()) } returns dbTask

        // Execute
        viewModel.register("test@test.com", "pass", "Name", "user", "CS", "1")

        // Trigger Auth Success
        assertEquals(RegisterViewModel.RegisterState.Loading, viewModel.registerState.value)
        authSuccessCaptor.captured.onSuccess(authResult)

        // Trigger Database Success
        dbSuccessCaptor.captured.onSuccess(null)

        // Assert
        assertEquals(RegisterViewModel.RegisterState.Success, viewModel.registerState.value)
    }

    @Test
    fun `register fails when database write fails`() {
        // Mock Auth Success
        val authTask = mockk<Task<AuthResult>>()
        val authResult = mockk<AuthResult>()
        val firebaseUser = mockk<FirebaseUser>()
        every { auth.createUserWithEmailAndPassword(any(), any()) } returns authTask
        every { authResult.user } returns firebaseUser
        every { firebaseUser.uid } returns "uid_999"

        val authSuccessCaptor = slot<OnSuccessListener<AuthResult>>()
        every { authTask.addOnSuccessListener(capture(authSuccessCaptor)) } returns authTask
        every { authTask.addOnFailureListener(any()) } returns authTask

        // Mock Database Failure
        val dbTask = mockk<Task<Void>>()
        val exception = Exception("DB Error")
        every { database.child("students").child("uid_999").setValue(any()) } returns dbTask

        val dbFailureCaptor = slot<OnFailureListener>()
        every { dbTask.addOnSuccessListener(any()) } returns dbTask
        every { dbTask.addOnFailureListener(capture(dbFailureCaptor)) } returns dbTask

        // Execute
        viewModel.register("a@b.com", "pw", "N", "U", "C", "Y")
        authSuccessCaptor.captured.onSuccess(authResult)
        dbFailureCaptor.captured.onFailure(exception)

        // Assert
        val state = viewModel.registerState.value
        assertTrue(state is RegisterViewModel.RegisterState.Error)
        assertTrue((state as RegisterViewModel.RegisterState.Error).message.contains("Account created but profile save failed"))
    }

    @Test
    fun `register fails when auth fails`() {
        // Mock Auth Failure
        val authTask = mockk<Task<AuthResult>>()
        val exception = Exception("Email already exists")
        every { auth.createUserWithEmailAndPassword(any(), any()) } returns authTask

        val authFailureCaptor = slot<OnFailureListener>()
        every { authTask.addOnSuccessListener(any()) } returns authTask
        every { authTask.addOnFailureListener(capture(authFailureCaptor)) } returns authTask

        // Execute
        viewModel.register("bad@email.com", "pw", "N", "U", "C", "Y")
        authFailureCaptor.captured.onFailure(exception)

        // Assert
        val state = viewModel.registerState.value
        assertEquals("Email already exists", (state as RegisterViewModel.RegisterState.Error).message)
    }

    @Test
    fun `register sets Error when uid is null after auth success`() {
        val authTask = mockk<Task<AuthResult>>()
        val authResult = mockk<AuthResult>()

        every { auth.createUserWithEmailAndPassword(any(), any()) } returns authTask
        every { authResult.user } returns null  // user is null → uid will be null

        val authSuccessCaptor = slot<OnSuccessListener<AuthResult>>()
        every { authTask.addOnSuccessListener(capture(authSuccessCaptor)) } returns authTask
        every { authTask.addOnFailureListener(any()) } returns authTask

        viewModel.register("test@test.com", "pass", "Name", "user", "CS", "1")
        authSuccessCaptor.captured.onSuccess(authResult)

        val state = viewModel.registerState.value
        assertTrue(state is RegisterViewModel.RegisterState.Error)
        assertEquals("Failed to retrieve user ID.", (state as RegisterViewModel.RegisterState.Error).message)
    }

    @Test
    fun `register auth failure with null exception message uses fallback`() {
        val authTask = mockk<Task<AuthResult>>()
        every { auth.createUserWithEmailAndPassword(any(), any()) } returns authTask

        val authFailureCaptor = slot<OnFailureListener>()
        every { authTask.addOnSuccessListener(any()) } returns authTask
        every { authTask.addOnFailureListener(capture(authFailureCaptor)) } returns authTask

        viewModel.register("a@b.com", "pw", "N", "U", "C", "Y")
        // Exception with null message hits the ?: "Registration failed. Please try again." branch
        authFailureCaptor.captured.onFailure(Exception(null as String?))

        val state = viewModel.registerState.value
        assertTrue(state is RegisterViewModel.RegisterState.Error)
        assertEquals("Registration failed. Please try again.", (state as RegisterViewModel.RegisterState.Error).message)
    }

    @Test
    fun `initial registerState is Idle`() {
        assertEquals(RegisterViewModel.RegisterState.Idle, viewModel.registerState.value)
    }
}