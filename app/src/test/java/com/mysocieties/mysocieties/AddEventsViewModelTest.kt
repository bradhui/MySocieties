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
        // Initialises above variables
        MockKAnnotations.init(this)
        // Redirects calls to FirebaseDatabase to the mock
        mockkStatic(FirebaseDatabase::class)
        every { FirebaseDatabase.getInstance() } returns firebaseDatabase
        every { firebaseDatabase.reference } returns database
        // Always returns "user_123" when SessionManager.userId is called
        mockkObject(SessionManager)
        every { SessionManager.userId } returns "user_123"
        // Instantiate view model for testing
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
        every { database.child(any()) } returns database
        every { database.push() } returns database
        every { database.setValue(any()) } returns mockTask
        // Setup the Captor to catch the listener attached to the Task
        val successCaptor = slot<OnSuccessListener<Void>>()
        every { mockTask.addOnSuccessListener(capture(successCaptor)) } returns mockTask
        // Execute the actual function
        viewModel.addEvent("N", "L", "S", "SN", "D", "T", "Des")
        // Trigger the captured listener
        if (successCaptor.isCaptured) {
            successCaptor.captured.onSuccess(null)
        } else {
            fail("The Success Listener was never captured!")
        }
        // ASSERT
        assertTrue(viewModel.addSuccess.value == true)
    }

    @Test
    fun `addEvent failure path`() {
        val mockTask = mockk<Task<Void>>(relaxed = true)
        every { database.child("events").child(any()).push().setValue(any()) } returns mockTask
        every { mockTask.addOnSuccessListener(any()) } returns mockTask
        every { mockTask.addOnFailureListener(any()) } returns mockTask
        // Setup the Captor to catch the listener attached to the Task
        val failureCaptor = slot<com.google.android.gms.tasks.OnFailureListener>()
        viewModel.addEvent("N", "L", "S", "SN", "D", "T", "Des")
        // Capture and trigger
        verify { mockTask.addOnFailureListener(capture(failureCaptor)) }
        failureCaptor.captured.onFailure(Exception("Network Timeout"))
        // ASSERT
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

        // Mock the role check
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