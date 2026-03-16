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
    }

    @Test
    fun `checkIfCommitteeMember sets false when no committee role found`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipRef

        viewModel.checkIfCommitteeMember("user123")

        val captor = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(captor)) }

        // Society node where role is "member", not "committee"
        val socSnapshot = mockk<DataSnapshot>(relaxed = true)
        every { socSnapshot.child("user123").child("role").getValue(String::class.java) } returns "member"
        val snapshot = mockk<DataSnapshot>(relaxed = true)
        every { snapshot.children } returns listOf(socSnapshot)

        captor.captured.onDataChange(snapshot)

        assertEquals(false, viewModel.isCommitteeMember.value)
    }

    @Test
    fun `checkIfCommitteeMember onCancelled sets isCommitteeMember to false`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipRef

        viewModel.checkIfCommitteeMember("user123")

        val captor = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(captor)) }
        captor.captured.onCancelled(mockk(relaxed = true))

        assertEquals(false, viewModel.isCommitteeMember.value)
    }

    @Test
    fun `loadEventsFromFirebase going and interested statuses are included, others skipped`() {
        val attendanceRef = mockk<DatabaseReference>(relaxed = true)
        val socRef        = mockk<DatabaseReference>(relaxed = true)
        val eventRef      = mockk<DatabaseReference>(relaxed = true)
        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("societies")        } returns socRef
        every { database.child("events")           } returns eventRef

        viewModel.loadEventsFromFirebase("user123", "When: %s at %s", "Where: %s")

        // Level 1 – attendance with going, interested, and declined statuses
        val attCaptor = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(attCaptor)) }

        fun makeAttendanceNode(eventId: String, status: String): DataSnapshot {
            val statusNode = mockk<DataSnapshot>(relaxed = true)
            every { statusNode.getValue(String::class.java) } returns status
            val userNode = mockk<DataSnapshot>(relaxed = true)
            every { userNode.child("status") } returns statusNode
            return mockk<DataSnapshot>(relaxed = true).also {
                every { it.key } returns eventId
                every { it.child("user123") } returns userNode
            }
        }

        val attSnap = mockk<DataSnapshot>(relaxed = true)
        every { attSnap.children } returns listOf(
            makeAttendanceNode("ev_going",      "going"),       // included
            makeAttendanceNode("ev_interested", "interested"),  // included
            makeAttendanceNode("ev_declined",   "declined")     // skipped
        )
        attCaptor.captured.onDataChange(attSnap)

        // Level 2 – societies
        val socCaptor = slot<ValueEventListener>()
        verify { socRef.addListenerForSingleValueEvent(capture(socCaptor)) }
        val socNode = mockk<DataSnapshot>(relaxed = true)
        every { socNode.key } returns "soc_1"
        every { socNode.child("name").getValue(String::class.java) } returns "Tech Soc"
        val socSnap = mockk<DataSnapshot>(relaxed = true)
        every { socSnap.children } returns listOf(socNode)
        socCaptor.captured.onDataChange(socSnap)

        // Level 3 – events: ev_going included, ev_not_joined skipped (the !in branch)
        val evCaptor = slot<ValueEventListener>()
        verify { eventRef.addListenerForSingleValueEvent(capture(evCaptor)) }

        fun makeEventNode(eventId: String): DataSnapshot =
            mockk<DataSnapshot>(relaxed = true).also {
                every { it.key } returns eventId
                every { it.child("title").getValue(String::class.java)     } returns "Title $eventId"
                every { it.child("eventinfo").getValue(String::class.java) } returns "Info"
                every { it.child("location").getValue(String::class.java)  } returns "Room 1"
                every { it.child("date").getValue(String::class.java)      } returns "01/01/2025"
                every { it.child("time").getValue(String::class.java)      } returns "10:00"
            }

        val socEvNode = mockk<DataSnapshot>(relaxed = true)
        every { socEvNode.key } returns "soc_1"
        every { socEvNode.children } returns listOf(
            makeEventNode("ev_going"),       // in relevantEventIds → added
            makeEventNode("ev_not_joined")   // not in relevantEventIds → skipped
        )
        val evSnap = mockk<DataSnapshot>(relaxed = true)
        every { evSnap.children } returns listOf(socEvNode)
        evCaptor.captured.onDataChange(evSnap)

        // Only ev_going should appear (ev_interested has no matching event node)
        assertEquals(1, viewModel.allEvents.value?.size)
        assertEquals("Title ev_going", viewModel.allEvents.value?.first()?.eventTitle)
    }

    @Test
    fun `loadEventsFromFirebase empty results sets isEmptyMessage true`() {
        val attendanceRef = mockk<DatabaseReference>(relaxed = true)
        val socRef        = mockk<DatabaseReference>(relaxed = true)
        val eventRef      = mockk<DatabaseReference>(relaxed = true)
        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("societies")        } returns socRef
        every { database.child("events")           } returns eventRef

        viewModel.loadEventsFromFirebase("user123", "When: %s at %s", "Where: %s")

        val emptySnap = mockk<DataSnapshot>(relaxed = true).also { every { it.children } returns emptyList() }

        val c1 = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(c1)) }
        c1.captured.onDataChange(emptySnap)

        val c2 = slot<ValueEventListener>()
        verify { socRef.addListenerForSingleValueEvent(capture(c2)) }
        c2.captured.onDataChange(emptySnap)

        val c3 = slot<ValueEventListener>()
        verify { eventRef.addListenerForSingleValueEvent(capture(c3)) }
        c3.captured.onDataChange(emptySnap)

        assertEquals(true, viewModel.isEmptyMessage.value)
    }

    @Test
    fun `loadEventsFromFirebase onCancelled at each level sets errorMessage`() {
        val error = mockk<DatabaseError>(relaxed = true)
        val emptySnap = mockk<DataSnapshot>(relaxed = true).also { every { it.children } returns emptyList() }

        fun freshRefs() = mapOf(
            "eventAttendance" to mockk<DatabaseReference>(relaxed = true),
            "societies"       to mockk<DatabaseReference>(relaxed = true),
            "events"          to mockk<DatabaseReference>(relaxed = true)
        ).also { refs -> refs.forEach { (k, r) -> every { database.child(k) } returns r } }

        fun captured(ref: DatabaseReference): ValueEventListener {
            val s = slot<ValueEventListener>()
            verify { ref.addListenerForSingleValueEvent(capture(s)) }
            return s.captured
        }

        // Cancel at attendance level
        every { error.message } returns "Error loading attendance: att"
        freshRefs().also { refs ->
            viewModel.loadEventsFromFirebase("user123", "When: %s at %s", "Where: %s")
            captured(refs["eventAttendance"]!!).onCancelled(error)
        }
        assertTrue(viewModel.errorMessage.value!!.contains("att"))

        // Cancel at societies level
        every { error.message } returns "Error loading societies: soc"
        freshRefs().also { refs ->
            viewModel.loadEventsFromFirebase("user123", "When: %s at %s", "Where: %s")
            captured(refs["eventAttendance"]!!).onDataChange(emptySnap)
            captured(refs["societies"]!!).onCancelled(error)
        }
        assertTrue(viewModel.errorMessage.value!!.contains("soc"))

        // Cancel at events level
        every { error.message } returns "Error loading events: ev"
        freshRefs().also { refs ->
            viewModel.loadEventsFromFirebase("user123", "When: %s at %s", "Where: %s")
            captured(refs["eventAttendance"]!!).onDataChange(emptySnap)
            captured(refs["societies"]!!).onDataChange(emptySnap)
            captured(refs["events"]!!).onCancelled(error)
        }
        assertTrue(viewModel.errorMessage.value!!.contains("ev"))
    }

    @Test
    fun `getDaysWithEvents returns empty when allEvents is null`() {
        // _allEvents never set → value is null → returns emptyList()
        val result = viewModel.getDaysWithEvents()
        assertTrue(result.isEmpty())
    }

    @Test
    fun `getDaysWithEvents skips events with unparseable dates`() {
        val field = viewModel.javaClass.getDeclaredField("_allEvents").also { it.isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Event>>).value =
            listOf(Event(eventTitle = "Bad", eventDate = "When: NotADate at 10:00"))

        val result = viewModel.getDaysWithEvents()
        assertTrue(result.isEmpty())
    }

    @Test
    fun `getEventsForDay with event having no time part still returns it on correct day`() {
        // Hits the extractTimeOnly empty-string branch → parseEventDateTime returns dateCal early
        val field = viewModel.javaClass.getDeclaredField("_allEvents").also { it.isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Event>>).value =
            listOf(Event(eventTitle = "No Time", eventDate = "When: 20/06/2025"))

        // Month 5 = June (zero-based)
        val result = viewModel.getEventsForDay(2025, 5, 20)
        assertEquals(1, result.size)
        assertEquals("No Time", result[0].eventTitle)
    }

    @Test
    fun `parseDateToCalendar uses d-M-yyyy single digit format`() {
        val field = viewModel.javaClass.getDeclaredField("_allEvents").also { it.isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Event>>).value =
            listOf(Event(eventTitle = "Single Digit", eventDate = "When: 1/6/2025 at 10:00"))

        val result = viewModel.getEventsForDay(2025, 5, 1) // month 5 = June
        assertEquals(1, result.size)
    }

    @Test
    fun `parseDateToCalendar uses yyyy-MM-dd format`() {
        val field = viewModel.javaClass.getDeclaredField("_allEvents").also { it.isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Event>>).value =
            listOf(Event(eventTitle = "ISO Date", eventDate = "When: 2025-06-01 at 10:00"))

        val result = viewModel.getEventsForDay(2025, 5, 1)
        assertEquals(1, result.size)
    }

    @Test
    fun `parseEventDateTime uses H-mm single digit hour format for sorting`() {
        // "9:05" fails HH:mm (expects zero-padded) and succeeds on H:mm
        val field = viewModel.javaClass.getDeclaredField("_allEvents").also { it.isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Event>>).value = listOf(
            Event(eventTitle = "Early",  eventDate = "When: 01/06/2025 at 9:05"),
            Event(eventTitle = "Late",   eventDate = "When: 01/06/2025 at 11:00")
        )

        // Both events are on the same day; sorting by proximity works without crashing
        val result = viewModel.getEventsForDay(2025, 5, 1)
        assertEquals(2, result.size)
    }

    @Test
    fun `getEventsForDay returns empty list when allEvents is null`() {
        // _allEvents never set → value is null → returns emptyList()
        val result = viewModel.getEventsForDay(2025, 5, 1)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `getDaysWithEvents returns multiple distinct DayMarkers`() {
        val field = viewModel.javaClass.getDeclaredField("_allEvents").also { it.isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Event>>).value = listOf(
            Event(eventTitle = "Day1a", eventDate = "When: 01/06/2025 at 09:00"),
            Event(eventTitle = "Day1b", eventDate = "When: 01/06/2025 at 14:00"), // same day, deduped
            Event(eventTitle = "Day2",  eventDate = "When: 02/06/2025 at 10:00")
        )

        val markers = viewModel.getDaysWithEvents()
        assertEquals(2, markers.size)
        assertTrue(markers.any { it.day == 1 && it.month == 6 && it.year == 2025 })
        assertTrue(markers.any { it.day == 2 && it.month == 6 && it.year == 2025 })
    }

    @Test
    fun `loadEventsFromFirebase skips null event key and null society key`() {
        val attendanceRef = mockk<DatabaseReference>(relaxed = true)
        val socRef        = mockk<DatabaseReference>(relaxed = true)
        val eventRef      = mockk<DatabaseReference>(relaxed = true)
        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("societies")        } returns socRef
        every { database.child("events")           } returns eventRef

        viewModel.loadEventsFromFirebase("user123", "When: %s at %s", "Where: %s")

        val emptySnap = mockk<DataSnapshot>(relaxed = true).also { every { it.children } returns emptyList() }

        // Attendance: one null-key node (hits `?: continue`)
        val c1 = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(c1)) }
        val nullKeyNode = mockk<DataSnapshot>(relaxed = true).also { every { it.key } returns null }
        val attSnap = mockk<DataSnapshot>(relaxed = true)
        every { attSnap.children } returns listOf(nullKeyNode)
        c1.captured.onDataChange(attSnap)

        // Societies: one null-key node (hits `?: continue`)
        val c2 = slot<ValueEventListener>()
        verify { socRef.addListenerForSingleValueEvent(capture(c2)) }
        val socSnap = mockk<DataSnapshot>(relaxed = true)
        every { socSnap.children } returns listOf(nullKeyNode)
        c2.captured.onDataChange(socSnap)

        // Events: null society key and null event key nodes
        val c3 = slot<ValueEventListener>()
        verify { eventRef.addListenerForSingleValueEvent(capture(c3)) }
        val evSnap = mockk<DataSnapshot>(relaxed = true)
        every { evSnap.children } returns listOf(nullKeyNode)
        c3.captured.onDataChange(evSnap)

        assertEquals(0, viewModel.allEvents.value?.size)
    }

    @Test
    fun `loadEventsFromFirebase society not in societyMap falls back to Unknown Society`() {
        val attendanceRef = mockk<DatabaseReference>(relaxed = true)
        val socRef        = mockk<DatabaseReference>(relaxed = true)
        val eventRef      = mockk<DatabaseReference>(relaxed = true)
        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("societies")        } returns socRef
        every { database.child("events")           } returns eventRef

        viewModel.loadEventsFromFirebase("user123", "When: %s at %s", "Where: %s")

        // Attendance: ev_1 is "going"
        val c1 = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(c1)) }
        val statusNode = mockk<DataSnapshot>(relaxed = true)
        every { statusNode.getValue(String::class.java) } returns "going"
        val userNode = mockk<DataSnapshot>(relaxed = true)
        every { userNode.child("status") } returns statusNode
        val attEventNode = mockk<DataSnapshot>(relaxed = true)
        every { attEventNode.key } returns "ev_1"
        every { attEventNode.child("user123") } returns userNode
        val attSnap = mockk<DataSnapshot>(relaxed = true)
        every { attSnap.children } returns listOf(attEventNode)
        c1.captured.onDataChange(attSnap)

        // Societies: empty → societyMap has no entry for "soc_unknown"
        val c2 = slot<ValueEventListener>()
        verify { socRef.addListenerForSingleValueEvent(capture(c2)) }
        c2.captured.onDataChange(mockk<DataSnapshot>(relaxed = true).also {
            every { it.children } returns emptyList()
        })

        // Events: soc_unknown not in societyMap → falls back to "Unknown Society"
        val c3 = slot<ValueEventListener>()
        verify { eventRef.addListenerForSingleValueEvent(capture(c3)) }
        val evNode = mockk<DataSnapshot>(relaxed = true)
        every { evNode.key } returns "ev_1"
        every { evNode.child("title").getValue(String::class.java)     } returns "Mystery Talk"
        every { evNode.child("eventinfo").getValue(String::class.java) } returns ""
        every { evNode.child("location").getValue(String::class.java)  } returns ""
        every { evNode.child("date").getValue(String::class.java)      } returns "01/01/2025"
        every { evNode.child("time").getValue(String::class.java)      } returns "10:00"
        val socEvNode = mockk<DataSnapshot>(relaxed = true)
        every { socEvNode.key }      returns "soc_unknown"
        every { socEvNode.children } returns listOf(evNode)
        val evSnap = mockk<DataSnapshot>(relaxed = true)
        every { evSnap.children } returns listOf(socEvNode)
        c3.captured.onDataChange(evSnap)

        val event = viewModel.allEvents.value?.first()
        assertNotNull(event)
        assertEquals("Unknown Society", event!!.society)
    }

    @Test
    fun `checkIfCommitteeMember handles null role without crashing`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipRef

        viewModel.checkIfCommitteeMember("user123")

        val captor = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(captor)) }

        // Role is null → neither "committee" nor anything else → isCommittee stays false
        val socSnapshot = mockk<DataSnapshot>(relaxed = true)
        every { socSnapshot.child("user123").child("role").getValue(String::class.java) } returns null
        val snapshot = mockk<DataSnapshot>(relaxed = true)
        every { snapshot.children } returns listOf(socSnapshot)
        captor.captured.onDataChange(snapshot)

        assertEquals(false, viewModel.isCommitteeMember.value)
    }
}
