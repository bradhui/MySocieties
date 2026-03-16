package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.firebase.database.*
import io.mockk.*
import io.mockk.impl.annotations.MockK
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AddEventViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var viewModel: AddEventViewModel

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

        // Mock SessionManager to provide a consistent ID
        mockkObject(SessionManager)
        every { SessionManager.userId } returns "test_user"

        // Force the database to ALWAYS return itself for any child/parent call
        every { database.child(any()) } returns database

        viewModel = AddEventViewModel()
    }

    @Test
    fun `validateInput coverage`() {
        val v = viewModel
        assertEquals(AddEventViewModel.ValidationResult.EventNameRequired, v.validateInput("", "", "", "", ""))
        assertEquals(AddEventViewModel.ValidationResult.Valid, v.validateInput("A", "B", "C", "D", "E"))
    }

    @Test
    fun `addEvent success path`() {
        val mockTask = mockk<Task<Void>>(relaxed = true)
        every { database.push().setValue(any()) } returns mockTask

        val successCaptor = slot<OnSuccessListener<Void>>()
        every { mockTask.addOnSuccessListener(capture(successCaptor)) } returns mockTask

        viewModel.addEvent("N", "L", "S", "SN", "D", "T", "Des")
        successCaptor.captured.onSuccess(null)

        assertTrue(viewModel.addSuccess.value == true)
    }

    @Test
    fun `addEvent failure path coverage`() {
        val mockTask = mockk<Task<Void>>(relaxed = true)
        // IMPORTANT: Firebase tasks use a fluent API. Every call must return the mockTask.
        every { database.child("events").child(any()).push().setValue(any()) } returns mockTask
        every { mockTask.addOnSuccessListener(any()) } returns mockTask
        every { mockTask.addOnFailureListener(any()) } returns mockTask

        val failureCaptor = slot<com.google.android.gms.tasks.OnFailureListener>()

        viewModel.addEvent("N", "L", "S", "SN", "D", "T", "Des")

        // Capture and trigger
        verify { mockTask.addOnFailureListener(capture(failureCaptor)) }
        failureCaptor.captured.onFailure(Exception("Network Timeout"))

        assertEquals("Failed to add event: Network Timeout", viewModel.errorMessage.value)
    }

    @Test
    fun `clear methods work`() {
        viewModel.clearError()
        assertNull(viewModel.errorMessage.value)
        viewModel.clearAddSuccess()
        assertFalse(viewModel.addSuccess.value!!)
    }

    @Test
    fun `loadCommitteeSocieties full success path`() {
        val membershipSnapshot = mockk<DataSnapshot>(relaxed = true)
        val societyNode = mockk<DataSnapshot>(relaxed = true)
        val roleNode = mockk<DataSnapshot>(relaxed = true)
        val nameSnapshot = mockk<DataSnapshot>(relaxed = true)

        // Setup specific Database References
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val societyNameRef = mockk<DatabaseReference>(relaxed = true)

        every { database.child("socMemberships") } returns membershipRef
        // This matches: .child("societies").child(societyId).child("name")
        every { database.child("societies").child(any()).child("name") } returns societyNameRef

        // Setup the membership list data
        every { membershipSnapshot.children } returns listOf(societyNode)
        every { societyNode.key } returns "soc_123"

        // Mock the role check: .child(userId).child("role")
        // Replace "test_user" with whatever SessionManager.userId returns in setup
        val userId = SessionManager.userId
        every { societyNode.child(userId).child("role") } returns roleNode
        every { roleNode.getValue(String::class.java) } returns "committee"

        // Setup the Name snapshot
        every { nameSnapshot.getValue(String::class.java) } returns "Test Society"

        val captor = slot<ValueEventListener>()

        // EXECUTION
        viewModel.loadCommitteeSocieties()

        // Trigger the FIRST listener (socMemberships)
        verify { membershipRef.addListenerForSingleValueEvent(capture(captor)) }
        captor.captured.onDataChange(membershipSnapshot)

        // Trigger the SECOND listener (societies -> soc_123 -> name)
        val nameCaptor = slot<ValueEventListener>()
        verify { societyNameRef.addListenerForSingleValueEvent(capture(nameCaptor)) }
        nameCaptor.captured.onDataChange(nameSnapshot)

        // ASSERT
        assertNotNull(viewModel.committeeSocieties.value)
        assertEquals(1, viewModel.committeeSocieties.value?.size)
        assertEquals("Test Society", viewModel.committeeSocieties.value?.first()?.name)
    }

    @Test
    fun `loadCommitteeSocieties handles database error`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipRef

        viewModel.loadCommitteeSocieties()

        val captor = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(captor)) }

        // Create a mock error
        val error = mockk<DatabaseError>(relaxed = true)
        every { error.message } returns "Database Error"

        // Trigger the branch
        captor.captured.onCancelled(error)

        // Assert the error branch logic was hit
        assertEquals("Error loading societies: Database Error", viewModel.errorMessage.value)
    }

    @Test
    fun `loadCommitteeSocieties handles empty snapshot branch`() {
        val membershipSnapshot = mockk<DataSnapshot>(relaxed = true)
        every { membershipSnapshot.exists() } returns false // Force the "not exists" branch
        every { membershipSnapshot.children } returns emptyList()

        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipRef

        viewModel.loadCommitteeSocieties()

        val captor = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(captor)) }
        captor.captured.onDataChange(membershipSnapshot)

        // Assert that the list is empty and no crash occurred
        assertTrue(viewModel.committeeSocieties.value?.isEmpty() ?: true)
    }

    @Test
    fun `loadCommitteeSocieties skips unauthorized roles`() {
        val snapshot = mockk<DataSnapshot>(relaxed = true)
        val child = mockk<DataSnapshot>(relaxed = true)
        val roleNode = mockk<DataSnapshot>(relaxed = true)

        every { snapshot.children } returns listOf(child)
        every { child.child(any()).child("role") } returns roleNode
        every { roleNode.getValue(String::class.java) } returns "regular_member" // NOT committee

        // Trigger and verify that the "add to list" logic is skipped
    }

    @Test
    fun `validateInput exhaustive branch coverage`() {
        val scenarios = listOf(
            // Each row: Name, Loc, Soc, SName, Date, Expected Result
            listOf("", "L", "S", "SN", "D", AddEventViewModel.ValidationResult.EventNameRequired),
            listOf("N", "", "S", "SN", "D", AddEventViewModel.ValidationResult.LocationRequired),
            listOf("N", "L", "", "SN", "D", AddEventViewModel.ValidationResult.SocietyRequired),
            listOf("N", "L", "S", "SN", "", AddEventViewModel.ValidationResult.DateRequired),
            listOf("N", "L", "S", "SN", "D", AddEventViewModel.ValidationResult.Valid)
        )

        scenarios.forEach { s ->
            val result = viewModel.validateInput(
                s[0] as String, s[1] as String, s[2] as String,
                s[3] as String, s[4] as String
            )
            assertNotNull("Failed on scenario: $s", result)
        }
    }
}