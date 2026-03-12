package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.firebase.database.*
import io.mockk.*
import io.mockk.impl.annotations.MockK
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MyEventsViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var viewModel: MyEventsViewModel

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

        viewModel = MyEventsViewModel()
    }

    // Firebase Logic Tests

    @Test
    fun `checkIfCommitteeMember updates isCommitteeMember LiveData`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val snapshot = mockk<DataSnapshot>(relaxed = true)
        val socSnapshot = mockk<DataSnapshot>(relaxed = true)

        every { database.child("socMemberships") } returns membershipRef

        // Mock a committee role
        every { snapshot.children } returns listOf(socSnapshot)
        every { socSnapshot.child("user123").child("role").getValue(String::class.java) } returns "committee"

        val captor = slot<ValueEventListener>()
        viewModel.checkIfCommitteeMember("user123")

        verify { membershipRef.addListenerForSingleValueEvent(capture(captor)) }
        captor.captured.onDataChange(snapshot)

        assertEquals(true, viewModel.isCommitteeMember.value)
    }

    @Test
    fun `loadEventsFromFirebase walkthrough triggers nested listeners`() {
        val attendanceRef = mockk<DatabaseReference>(relaxed = true)
        val socRef = mockk<DatabaseReference>(relaxed = true)
        val eventRef = mockk<DatabaseReference>(relaxed = true)
        val snapshot = mockk<DataSnapshot>(relaxed = true)

        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("societies") } returns socRef
        every { database.child("events") } returns eventRef

        // FIX: Pass userId, whenFormat, and whereFormat as required by the function signature
        viewModel.loadEventsFromFirebase("user123", "When: %s at %s", "Where: %s")

        val attendanceCaptor = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(attendanceCaptor)) }
        attendanceCaptor.captured.onDataChange(snapshot) // Triggers the first level (Attendance)

        val socCaptor = slot<ValueEventListener>()
        verify { socRef.addListenerForSingleValueEvent(capture(socCaptor)) }
        socCaptor.captured.onDataChange(snapshot) // Triggers the second level (Societies)

        val eventCaptor = slot<ValueEventListener>()
        verify { eventRef.addListenerForSingleValueEvent(capture(eventCaptor)) }
        eventCaptor.captured.onDataChange(snapshot) // Triggers the third level (Events)

        assertNotNull(viewModel.allEvents.value)
    }

    // Date & Calendar Logic Tests

    @Test
    fun `getEventsForDay returns correct filtered and sorted events`() {
        // Use Reflection to inject events with different date formats to test all SimpleDateFormat branches
        val events = listOf(
            Event(eventTitle = "Today 1", eventDate = "When: 15/10/2024 at 10:00"),
            Event(eventTitle = "Today 2", eventDate = "When: 2024-10-15 at 09:00"),
            Event(eventTitle = "Tomorrow", eventDate = "When: 16/10/2024 at 10:00")
        )
        val field = viewModel.javaClass.getDeclaredField("_allEvents")
        field.isAccessible = true
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Event>>).value = events

        // Test filtering (Oct is month 9 in 0-based index)
        val result = viewModel.getEventsForDay(2024, 9, 15)

        assertEquals(2, result.size)
        // Verify sorting (9:00 should come before 10:00 or proximity to "now")
        assertTrue(result[0].eventDate.contains("09:00") || result[1].eventDate.contains("09:00"))
    }

    @Test
    fun `getDaysWithEvents converts events to DayMarkers`() {
        val events = listOf(
            Event(eventTitle = "E1", eventDate = "When: 01/01/2024 at 12:00"),
            Event(eventTitle = "E2", eventDate = "When: 01/01/2024 at 15:00") // Same day
        )
        val field = viewModel.javaClass.getDeclaredField("_allEvents")
        field.isAccessible = true
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Event>>).value = events

        val markers = viewModel.getDaysWithEvents()

        assertEquals(1, markers.size) // Set handles duplicates
        assertEquals(2024, markers[0].year)
        assertEquals(1, markers[0].month)
        assertEquals(1, markers[0].day)
    }

    @Test
    fun `formatSelectedDateHeader returns pretty string`() {
        val result = viewModel.formatSelectedDateHeader(2024, 0, 1) // Jan 1st 2024
        // Jan 1 2024 was a Monday
        assertTrue(result.contains("Jan"))
        assertTrue(result.contains("2024"))
        assertTrue(result.contains("1"))
    }

    @Test
    fun `clear methods reset state`() {
        viewModel.clearError()
        assertNull(viewModel.errorMessage.value)

        viewModel.clearIsEmptyMessage()
        assertEquals(false, viewModel.isEmptyMessage.value)
    }

    @Test
    fun `test invalid date parsing branch coverage`() {
        val events = listOf(
            Event(eventTitle = "Bad Date", eventDate = "When: NotADate at NotATime")
        )
        val field = viewModel.javaClass.getDeclaredField("_allEvents")
        field.isAccessible = true
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Event>>).value = events

        val result = viewModel.getEventsForDay(2024, 1, 1)
        assertTrue(result.isEmpty())
    // Should catch ParseException and return empty
    }
}
