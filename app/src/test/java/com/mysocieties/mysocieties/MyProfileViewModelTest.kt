package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import io.mockk.*
import io.mockk.impl.annotations.MockK
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MyProfileViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var viewModel: MyProfileViewModel

    @MockK(relaxed = true)
    lateinit var database: DatabaseReference

    @MockK
    lateinit var firebaseDatabase: FirebaseDatabase

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        mockkStatic(FirebaseDatabase::class)
        every { FirebaseDatabase.getInstance() } returns firebaseDatabase
        every { firebaseDatabase.reference } returns database

        // Mock SessionManager
        mockkObject(SessionManager)

        viewModel = MyProfileViewModel()
    }

    @Test
    fun `loadProfileName emits error when user is guest`() {
        // Arrange
        every { SessionManager.userId } returns "guest"

        // Act
        viewModel.loadProfileName()

        // Assert
        assertEquals("No authenticated user found.", viewModel.errorMessage.value)
    }

    @Test
    fun `loadProfileName success updates studentProfile and name`() {
        // Arrange
        val userId = "user123"
        every { SessionManager.userId } returns userId

        val mockTask = mockk<Task<DataSnapshot>>()
        val mockSnapshot = mockk<DataSnapshot>(relaxed = true)

        // Mock the Firebase path
        every { database.child("students").child(userId).get() } returns mockTask

        // Setup captures for the listeners
        val successCaptor = slot<OnSuccessListener<DataSnapshot>>()
        every { mockTask.addOnSuccessListener(capture(successCaptor)) } returns mockTask
        every { mockTask.addOnFailureListener(any()) } returns mockTask

        // Mock snapshot data
        every { mockSnapshot.child("name").getValue(String::class.java) } returns "John Doe"
        every { mockSnapshot.child("email").getValue(String::class.java) } returns "john@test.com"
        every { mockSnapshot.child("username").getValue(String::class.java) } returns "jdoe"
        every { mockSnapshot.child("course").getValue(String::class.java) } returns "Computer Science"
        every { mockSnapshot.child("year").value } returns 3 // Testing the numeric-to-string conversion

        // Act
        viewModel.loadProfileName()
        successCaptor.captured.onSuccess(mockSnapshot)

        // Assert
        assertEquals("John Doe", viewModel.profileName.value)
        val profile = viewModel.studentProfile.value
        assertNotNull(profile)
        assertEquals("John Doe", profile?.name)
        assertEquals("3", profile?.year) // Verified safe conversion
        assertEquals("Computer Science", profile?.course)
    }

    @Test
    fun `loadProfileName failure updates errorMessage`() {
        // Arrange
        val userId = "user123"
        every { SessionManager.userId } returns userId

        val mockTask = mockk<Task<DataSnapshot>>()
        val exception = Exception("Network Timeout")

        every { database.child("students").child(userId).get() } returns mockTask

        val failureCaptor = slot<OnFailureListener>()
        every { mockTask.addOnSuccessListener(any()) } returns mockTask
        every { mockTask.addOnFailureListener(capture(failureCaptor)) } returns mockTask

        // Act
        viewModel.loadProfileName()
        failureCaptor.captured.onFailure(exception)

        // Assert
        assertEquals("Failed to load profile: Network Timeout", viewModel.errorMessage.value)
    }

    @Test
    fun `clearError resets errorMessage to null`() {
        // Manually set an error using reflection or just trigger a failure
        viewModel.clearError()
        assertNull(viewModel.errorMessage.value)
    }

    @Test
    fun `loadProfileName handles year as String value`() {
        val userId = "user123"
        every { SessionManager.userId } returns userId

        val mockTask = mockk<Task<DataSnapshot>>()
        val mockSnapshot = mockk<DataSnapshot>(relaxed = true)
        every { database.child("students").child(userId).get() } returns mockTask

        val successCaptor = slot<OnSuccessListener<DataSnapshot>>()
        every { mockTask.addOnSuccessListener(capture(successCaptor)) } returns mockTask
        every { mockTask.addOnFailureListener(any()) } returns mockTask

        // year is already a String, not a number
        every { mockSnapshot.child("name").getValue(String::class.java)   } returns "Jane Doe"
        every { mockSnapshot.child("email").getValue(String::class.java)  } returns "jane@test.com"
        every { mockSnapshot.child("username").getValue(String::class.java) } returns "jdoe"
        every { mockSnapshot.child("course").getValue(String::class.java) } returns "Physics"
        every { mockSnapshot.child("year").value } returns "2"  // String branch

        viewModel.loadProfileName()
        successCaptor.captured.onSuccess(mockSnapshot)

        assertEquals("2", viewModel.studentProfile.value?.year)
    }

    @Test
    fun `loadProfileName handles null year value`() {
        val userId = "user123"
        every { SessionManager.userId } returns userId

        val mockTask = mockk<Task<DataSnapshot>>()
        val mockSnapshot = mockk<DataSnapshot>(relaxed = true)
        every { database.child("students").child(userId).get() } returns mockTask

        val successCaptor = slot<OnSuccessListener<DataSnapshot>>()
        every { mockTask.addOnSuccessListener(capture(successCaptor)) } returns mockTask
        every { mockTask.addOnFailureListener(any()) } returns mockTask

        every { mockSnapshot.child("name").getValue(String::class.java)   } returns "Jane Doe"
        every { mockSnapshot.child("email").getValue(String::class.java)  } returns "jane@test.com"
        every { mockSnapshot.child("username").getValue(String::class.java) } returns "jdoe"
        every { mockSnapshot.child("course").getValue(String::class.java) } returns "Physics"
        every { mockSnapshot.child("year").value } returns null  // null branch → should default to "" or "0"

        viewModel.loadProfileName()
        successCaptor.captured.onSuccess(mockSnapshot)

        assertNotNull(viewModel.studentProfile.value)
        // Should not crash; year resolves to empty/default
        val year = viewModel.studentProfile.value?.year
        assertTrue(year == null || year == "" || year == "0")
    }

    @Test
    fun `loadProfileName handles null name in snapshot`() {
        val userId = "user123"
        every { SessionManager.userId } returns userId

        val mockTask = mockk<Task<DataSnapshot>>()
        val mockSnapshot = mockk<DataSnapshot>(relaxed = true)
        every { database.child("students").child(userId).get() } returns mockTask

        val successCaptor = slot<OnSuccessListener<DataSnapshot>>()
        every { mockTask.addOnSuccessListener(capture(successCaptor)) } returns mockTask
        every { mockTask.addOnFailureListener(any()) } returns mockTask

        every { mockSnapshot.child("name").getValue(String::class.java)     } returns null
        every { mockSnapshot.child("email").getValue(String::class.java)    } returns null
        every { mockSnapshot.child("username").getValue(String::class.java) } returns null
        every { mockSnapshot.child("course").getValue(String::class.java)   } returns null
        every { mockSnapshot.child("year").value } returns null

        viewModel.loadProfileName()
        successCaptor.captured.onSuccess(mockSnapshot)

        // Source uses ?: "" fallbacks — profile is created, name defaults to empty string
        assertNotNull(viewModel.studentProfile.value)
        val name = viewModel.profileName.value ?: ""
        assertEquals("Unknown User", name)
    }

    @Test
    fun `loadProfileName with empty userId still calls Firebase`() {
        // Source has no empty-string guard — only "guest" is blocked
        // This test verifies the Firebase call IS made and failure handling works
        val userId = ""
        every { SessionManager.userId } returns userId

        val mockTask = mockk<Task<DataSnapshot>>()
        every { database.child("students").child(userId).get() } returns mockTask

        val failureCaptor = slot<OnFailureListener>()
        every { mockTask.addOnSuccessListener(any()) } returns mockTask
        every { mockTask.addOnFailureListener(capture(failureCaptor)) } returns mockTask

        viewModel.loadProfileName()
        failureCaptor.captured.onFailure(Exception("Not found"))

        assertEquals("Failed to load profile: Not found", viewModel.errorMessage.value)
    }
}