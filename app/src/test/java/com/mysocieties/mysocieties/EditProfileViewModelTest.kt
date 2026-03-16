package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import io.mockk.*
import io.mockk.impl.annotations.MockK
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EditProfileViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var viewModel: EditProfileViewModel

    @MockK(relaxed = true)
    lateinit var database: DatabaseReference

    @MockK
    lateinit var firebaseDatabase: FirebaseDatabase

    @Before
    fun setup() {
        MockKAnnotations.init(this)

        // Mock static Firebase access
        mockkStatic(FirebaseDatabase::class)
        every { FirebaseDatabase.getInstance() } returns firebaseDatabase
        every { firebaseDatabase.reference } returns database

        // Mock SessionManager to avoid real Android dependency
        mockkObject(SessionManager)
        every { SessionManager.userId } returns "test_user_id"

        viewModel = EditProfileViewModel()
    }

    // loadProfile Tests

    @Test
    fun `loadProfile success updates currentUser`() {
        val mockTask = mockk<Task<DataSnapshot>>()
        val mockSnapshot = mockk<DataSnapshot>()
        val mockUser = User(username = "jdoe", email = "test@test.com")

        // Mock the chain: database.child("students").child("test_user_id").get()
        every { database.child("students").child("test_user_id").get() } returns mockTask

        // Capture the success listener
        val successCaptor = slot<OnSuccessListener<DataSnapshot>>()
        every { mockTask.addOnSuccessListener(capture(successCaptor)) } returns mockTask
        every { mockTask.addOnFailureListener(any()) } returns mockTask

        viewModel.loadProfile()

        // Trigger success with our mock user
        every { mockSnapshot.getValue(User::class.java) } returns mockUser
        successCaptor.captured.onSuccess(mockSnapshot)

        assertEquals(mockUser, viewModel.currentUser.value)
    }

    @Test
    fun `loadProfile failure updates errorMessage`() {
        val mockTask = mockk<Task<DataSnapshot>>()
        val exception = Exception("No internet")

        every { database.child("students").child("test_user_id").get() } returns mockTask

        val failureCaptor = slot<OnFailureListener>()
        every { mockTask.addOnSuccessListener(any()) } returns mockTask
        every { mockTask.addOnFailureListener(capture(failureCaptor)) } returns mockTask

        viewModel.loadProfile()

        // Trigger failure
        failureCaptor.captured.onFailure(exception)

        assertEquals("Error loading profile: No internet", viewModel.errorMessage.value)
    }

    // saveProfile Tests

    @Test
    fun `saveProfile success updates saveSuccess LiveData`() {
        val mockTask = mockk<Task<Void>>()

        // Mock the setValue chain
        every { database.child("students").child("test_user_id").setValue(any()) } returns mockTask

        val successCaptor = slot<OnSuccessListener<Void>>()
        every { mockTask.addOnSuccessListener(capture(successCaptor)) } returns mockTask
        every { mockTask.addOnFailureListener(any()) } returns mockTask

        viewModel.saveProfile("user1", "e@e.com", "Name", "CS", "3")

        // Trigger success
        successCaptor.captured.onSuccess(null)

        assertTrue(viewModel.saveSuccess.value == true)
    }

    @Test
    fun `saveProfile failure updates errorMessage LiveData`() {
        val mockTask = mockk<Task<Void>>()
        val exception = Exception("Database error")

        every { database.child("students").child("test_user_id").setValue(any()) } returns mockTask

        val failureCaptor = slot<OnFailureListener>()
        every { mockTask.addOnSuccessListener(any()) } returns mockTask
        every { mockTask.addOnFailureListener(capture(failureCaptor)) } returns mockTask

        viewModel.saveProfile("user1", "e@e.com", "Name", "CS", "3")

        // Trigger failure
        failureCaptor.captured.onFailure(exception)

        assertEquals("Error: Database error", viewModel.errorMessage.value)
    }

    // Helper Method Tests

    @Test
    fun `clear methods reset LiveData values`() {
        viewModel.clearSaveSuccess()
        assertEquals(false, viewModel.saveSuccess.value)

        viewModel.clearError()
        assertNull(viewModel.errorMessage.value)
    }

    @Test
    fun `deleteAccount success path including auth`() {
        mockkStatic(FirebaseAuth::class)
        val mockAuth = mockk<FirebaseAuth>(relaxed = true)
        val mockFirebaseUser = mockk<com.google.firebase.auth.FirebaseUser>(relaxed = true)
        val dbTask = mockk<Task<Void>>(relaxed = true)
        val authTask = mockk<Task<Void>>(relaxed = true)

        every { FirebaseAuth.getInstance() } returns mockAuth
        every { mockAuth.currentUser } returns mockFirebaseUser
        every { database.child("students").child(any()).removeValue() } returns dbTask

        val dbSuccessCaptor = slot<OnSuccessListener<Void>>()
        every { dbTask.addOnSuccessListener(capture(dbSuccessCaptor)) } returns dbTask

        viewModel.deleteAccount()

        dbSuccessCaptor.captured.onSuccess(null)

        val authCaptor = slot<com.google.android.gms.tasks.OnCompleteListener<Void>>()
        verify { mockFirebaseUser.delete().addOnCompleteListener(capture(authCaptor)) }
        authCaptor.captured.onComplete(authTask)

        assertTrue(viewModel.deleteSuccess.value == true)
        verify { mockAuth.signOut() }
    }

    @Test
    fun `clearDeleteSuccess resets value`() {
        viewModel.clearDeleteSuccess()
        assertEquals(false, viewModel.deleteSuccess.value)
    }

    @Test
    fun `deleteAccount database failure branch`() {
        mockkStatic(FirebaseAuth::class)
        val mockAuth = mockk<FirebaseAuth>(relaxed = true)
        every { FirebaseAuth.getInstance() } returns mockAuth

        val mockTask = mockk<Task<Void>>() // Don't use relaxed here so we catch missing mocks

        every { database.child("students").child("test_user_id").removeValue() } returns mockTask
        every { mockTask.addOnSuccessListener(any()) } returns mockTask

        val failureCaptor = slot<OnFailureListener>()
        // Capture the failure listener
        every { mockTask.addOnFailureListener(capture(failureCaptor)) } returns mockTask

        viewModel.deleteAccount()

        failureCaptor.captured.onFailure(Exception("Database Wipe Failed"))

        assertEquals("Error deleting account: Database Wipe Failed", viewModel.errorMessage.value)
    }

    @Test
    fun `deleteAccount handles null firebase user`() {
        mockkStatic(FirebaseAuth::class)
        val mockAuth = mockk<FirebaseAuth>(relaxed = true)
        every { FirebaseAuth.getInstance() } returns mockAuth
        every { mockAuth.currentUser } returns null // Simulate no logged in auth user

        val dbTask = mockk<Task<Void>>(relaxed = true)
        every { database.child("students").child("test_user_id").removeValue() } returns dbTask

        val dbSuccessCaptor = slot<OnSuccessListener<Void>>()
        every { dbTask.addOnSuccessListener(capture(dbSuccessCaptor)) } returns dbTask

        viewModel.deleteAccount()

        // Trigger DB success
        dbSuccessCaptor.captured.onSuccess(null)

        // Should skip user.delete() and go straight to signOut
        verify { mockAuth.signOut() }
        assertTrue(viewModel.deleteSuccess.value == true)
    }

    @Test
    fun `saveProfile verifies correct data mapping`() {
        val mockTask = mockk<Task<Void>>(relaxed = true)
        val userSlot = slot<User>()

        every {
            database.child("students").child("test_user_id").setValue(capture(userSlot))
        } returns mockTask

        viewModel.saveProfile("new_user", "email@test.com", "Full Name", "Engineering", "2")

        val capturedUser = userSlot.captured
        assertEquals("new_user", capturedUser.username)
        assertEquals("Engineering", capturedUser.course)
        assertEquals("2", capturedUser.year)
    }
}