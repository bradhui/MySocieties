package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.firebase.database.*
import io.mockk.*
import io.mockk.impl.annotations.MockK
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class HomePageViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var viewModel: HomePageViewModel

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
        every { SessionManager.userId } returns "test_user"

        // Recursive database mock to keep long chains alive
        every { database.child(any()) } returns database

        viewModel = HomePageViewModel()
    }

    @Test
    fun `setMode updates currentMode LiveData`() {
        viewModel.setMode(HomeMode.SOCIETIES)
        assertEquals(HomeMode.SOCIETIES, viewModel.currentMode.value)
    }

    @Test
    fun `loadSocieties success path`() {
        // Setup specific references to avoid MockK confusion
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipRef
        every { database.child("societies") } returns societiesRef

        // Setup snapshots with dummy data so the loops actually run
        val membershipSnapshot = mockk<DataSnapshot>(relaxed = true)
        val membershipChild = mockk<DataSnapshot>(relaxed = true)

        val societySnapshot = mockk<DataSnapshot>(relaxed = true)
        val societyChild = mockk<DataSnapshot>(relaxed = true)
        val dummySociety = Society(name = "Test Soc", category = "Tech")

        // Mock the membership list: contains one society "soc_1"
        every { membershipSnapshot.children } returns listOf(membershipChild)
        every { membershipChild.key } returns "soc_1"
        every { membershipChild.hasChild("test_user") } returns false

        // Mock the societies list: contains "soc_2"
        every { societySnapshot.children } returns listOf(societyChild)
        every { societyChild.key } returns "soc_2"
        every { societyChild.getValue(Society::class.java) } returns dummySociety

        val captor = slot<ValueEventListener>()

        viewModel.loadSocieties()

        // Trigger membership listener
        verify { membershipRef.addListenerForSingleValueEvent(capture(captor)) }
        captor.captured.onDataChange(membershipSnapshot)

        // Trigger societies listener
        val socCaptor = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(socCaptor)) }
        socCaptor.captured.onDataChange(societySnapshot)

        // ASSERT
        assertNotNull(viewModel.societies.value)
        // Should contain our dummy society
        assertEquals("Test Soc", viewModel.societies.value?.first()?.name)
    }

    @Test
    fun `loadEvents success path walkthrough`() {
        // Setup the path mocks
        val attendanceRef = mockk<DatabaseReference>(relaxed = true)
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef = mockk<DatabaseReference>(relaxed = true)
        val eventsRef = mockk<DatabaseReference>(relaxed = true)

        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("socMemberships") } returns membershipRef
        every { database.child("societies") } returns societiesRef
        every { database.child("events") } returns eventsRef

        // Setup the snapshots
        val snapshot = mockk<DataSnapshot>(relaxed = true)

        // Execution & Step-through
        viewModel.loadEvents()

        // Attendance
        val captor1 = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(captor1)) }
        captor1.captured.onDataChange(snapshot)

        // Memberships
        val captor2 = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(captor2)) }
        captor2.captured.onDataChange(snapshot)

        // Society Info
        val captor3 = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(captor3)) }
        captor3.captured.onDataChange(snapshot)

        // Events List
        val captor4 = slot<ValueEventListener>()
        verify { eventsRef.addListenerForSingleValueEvent(capture(captor4)) }
        captor4.captured.onDataChange(snapshot)

        // Final Assertion
        assertNotNull(viewModel.events.value)
    }

    @Test
    fun `filterEvents returns subset based on query`() {
        // Prepare some dummy data in the LiveData
        val events = listOf(
            Event(eventTitle = "Coding Workshop", society = "Computing", category = "Academic"),
            Event(eventTitle = "Football Match", society = "Sports Soc", category = "Sports")
        )
        // Use reflection to set the private LiveData for testing filter logic
        val field = viewModel.javaClass.getDeclaredField("_events")
        field.isAccessible = true
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Event>>).value = events

        val filtered = viewModel.filterEvents("Coding")
        assertEquals(1, filtered.size)
        assertEquals("Coding Workshop", filtered[0].eventTitle)
    }

    @Test
    fun `applySocietyFilter filters by category`() {
        val societies = listOf(
            Society(name = "Soc A", category = "Music"),
            Society(name = "Soc B", category = "Academic")
        )
        val field = viewModel.javaClass.getDeclaredField("_societies")
        field.isAccessible = true
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Society>>).value = societies

        val result = viewModel.applySocietyFilter("Music", "Any")
        assertEquals(1, result.size)
        assertEquals("Soc A", result[0].name)
    }

    @Test
    fun `getEventFilterOptions returns distinct categories and names`() {
        val events = listOf(
            Event(society = "Soc A", category = "Cat 1"),
            Event(society = "Soc A", category = "Cat 1"),
            Event(society = "Soc B", category = "Cat 2")
        )
        val field = viewModel.javaClass.getDeclaredField("_events")
        field.isAccessible = true
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Event>>).value = events

        val options = viewModel.getEventFilterOptions()
        assertEquals(2, options?.categories?.size)
        assertEquals(2, options?.societyNames?.size)
    }
}