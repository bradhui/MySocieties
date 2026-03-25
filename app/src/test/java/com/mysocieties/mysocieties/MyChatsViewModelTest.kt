package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.firebase.database.*
import io.mockk.*
import io.mockk.impl.annotations.MockK
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MyChatsViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()
    private lateinit var viewModel: MyChatsViewModel
    @MockK(relaxed = true)
    lateinit var database: DatabaseReference
    @MockK(relaxed = true)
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
        viewModel = MyChatsViewModel()
    }

    @Test
    fun `loadChats full success path walkthrough`() {
        // Prepare Reference Mocks
        val membershipsRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef = mockk<DatabaseReference>(relaxed = true)
        val attendanceRef = mockk<DatabaseReference>(relaxed = true)
        val eventsRef = mockk<DatabaseReference>(relaxed = true)

        every { database.child("socMemberships") } returns membershipsRef
        every { database.child("societies") } returns societiesRef
        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("events") } returns eventsRef

        // Start execution
        viewModel.loadChats()

        // Memberships
        val membershipCaptor = slot<ValueEventListener>()
        verify { membershipsRef.addListenerForSingleValueEvent(capture(membershipCaptor)) }

        val membershipSnapshot = mockk<DataSnapshot>(relaxed = true)
        val socNode = mockk<DataSnapshot>(relaxed = true)
        every { membershipSnapshot.children } returns listOf(socNode)
        every { socNode.key } returns "soc_abc"
        every { socNode.hasChild("user_123") } returns true

        membershipCaptor.captured.onDataChange(membershipSnapshot)

        // Societies
        val societyCaptor = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(societyCaptor)) }

        val societySnapshot = mockk<DataSnapshot>(relaxed = true)
        val societyDetailNode = mockk<DataSnapshot>(relaxed = true)
        val dummySoc = Society(name = "Test Soc", category = "Tech", description = "Desc")

        every { societySnapshot.children } returns listOf(societyDetailNode)
        every { societyDetailNode.key } returns "soc_abc"
        every { societyDetailNode.getValue(Society::class.java) } returns dummySoc

        societyCaptor.captured.onDataChange(societySnapshot)

        // Event Attendance
        val attendanceCaptor = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(attendanceCaptor)) }

        val attendanceSnapshot = mockk<DataSnapshot>(relaxed = true)
        val eventAttendanceNode = mockk<DataSnapshot>(relaxed = true)
        val userAttendanceNode = mockk<DataSnapshot>(relaxed = true)
        val statusNode = mockk<DataSnapshot>(relaxed = true)

        every { attendanceSnapshot.children } returns listOf(eventAttendanceNode)
        every { eventAttendanceNode.key } returns "event_789"
        every { eventAttendanceNode.child("user_123") } returns userAttendanceNode
        every { userAttendanceNode.exists() } returns true
        every { userAttendanceNode.child("status") } returns statusNode
        every { statusNode.getValue(String::class.java) } returns "attended"

        attendanceCaptor.captured.onDataChange(attendanceSnapshot)

        // Event Details
        val eventDetailCaptor = slot<ValueEventListener>()
        verify { eventsRef.addListenerForSingleValueEvent(capture(eventDetailCaptor)) }

        val eventsSnapshot = mockk<DataSnapshot>(relaxed = true)
        val socEventsNode = mockk<DataSnapshot>(relaxed = true)
        val eventDetailNode = mockk<DataSnapshot>(relaxed = true)

        // Create specific mocks for the title and info nodes
        val titleNode = mockk<DataSnapshot>(relaxed = true)
        val infoNode = mockk<DataSnapshot>(relaxed = true)

        every { eventsSnapshot.children } returns listOf(socEventsNode)
        every { socEventsNode.key } returns "some_society_id"
        every { socEventsNode.children } returns listOf(eventDetailNode)
        every { eventDetailNode.key } returns "event_789"

        // Mock the chain: child("title").getValue(String::class.java)
        every { eventDetailNode.child("title") } returns titleNode
        every { titleNode.getValue(String::class.java) } returns "Big Event"

        // Mock the chain: child("eventinfo").getValue(String::class.java)
        every { eventDetailNode.child("eventinfo") } returns infoNode
        every { infoNode.getValue(String::class.java) } returns "Event Description"

        eventDetailCaptor.captured.onDataChange(eventsSnapshot)

        // FINAL ASSERTIONS
        val finalChats = viewModel.chats.value
        assertNotNull(finalChats)
        assertEquals(2, finalChats?.size) // One society chat, one event chat
        assertEquals("society", finalChats?.find { it.id == "soc_abc" }?.type)
        assertEquals("event", finalChats?.find { it.id == "event_789" }?.type)
        assertFalse(viewModel.isEmptyMessage.value!!)
    }

    @Test
    fun `loadChats handles first level error`() {
        val membershipsRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipsRef

        viewModel.loadChats()

        val captor = slot<ValueEventListener>()
        verify { membershipsRef.addListenerForSingleValueEvent(capture(captor)) }

        val error = mockk<DatabaseError>(relaxed = true)
        every { error.message } returns "Network Error"

        captor.captured.onCancelled(error)

        assertEquals("Network Error", viewModel.errorMessage.value)
    }

    @Test
    fun `clear methods reset LiveData`() {
        viewModel.clearError()
        assertNull(viewModel.errorMessage.value)

        viewModel.clearIsEmptyMessage()
        assertFalse(viewModel.isEmptyMessage.value!!)
    }

    @Test
    fun `matchesQuery helper covers all branches`() {
        val method = viewModel.javaClass.getDeclaredMethod("matchesQuery", String::class.java, String::class.java)
        method.isAccessible = true

        val result1 = method.invoke(viewModel, "Hello World", "Hell") as Boolean
        val result2 = method.invoke(viewModel, "Hello World", "World") as Boolean
        val result3 = method.invoke(viewModel, "Hello World", "None") as Boolean

        assertTrue(result1)
        assertTrue(result2)
        assertFalse(result3)
    }

    @Test
    fun `loadChats user not a member of society excludes it from chats`() {
        val membershipsRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef   = mockk<DatabaseReference>(relaxed = true)
        val attendanceRef  = mockk<DatabaseReference>(relaxed = true)
        val eventsRef      = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships")   } returns membershipsRef
        every { database.child("societies")         } returns societiesRef
        every { database.child("eventAttendance")  } returns attendanceRef
        every { database.child("events")           } returns eventsRef

        viewModel.loadChats()

        // User is NOT a member (hasChild returns false) → society skipped
        val memCaptor = slot<ValueEventListener>()
        verify { membershipsRef.addListenerForSingleValueEvent(capture(memCaptor)) }
        val socNode = mockk<DataSnapshot>(relaxed = true)
        every { socNode.key } returns "soc_xyz"
        every { socNode.hasChild("user_123") } returns false
        val memSnap = mockk<DataSnapshot>(relaxed = true)
        every { memSnap.children } returns listOf(socNode)
        memCaptor.captured.onDataChange(memSnap)

        // Drive remaining listeners with empty snapshots
        val emptySnap = mockk<DataSnapshot>(relaxed = true).also { every { it.children } returns emptyList() }

        val socCaptor = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(socCaptor)) }
        socCaptor.captured.onDataChange(emptySnap)

        val attCaptor = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(attCaptor)) }
        attCaptor.captured.onDataChange(emptySnap)

        val evCaptor = slot<ValueEventListener>()
        verify { eventsRef.addListenerForSingleValueEvent(capture(evCaptor)) }
        evCaptor.captured.onDataChange(emptySnap)

        assertEquals(0, viewModel.chats.value?.size)
        assertTrue(viewModel.isEmptyMessage.value!!)
    }

    @Test
    fun `loadChats skips society with null getValue`() {
        val membershipsRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef   = mockk<DatabaseReference>(relaxed = true)
        val attendanceRef  = mockk<DatabaseReference>(relaxed = true)
        val eventsRef      = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships")  } returns membershipsRef
        every { database.child("societies")        } returns societiesRef
        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("events")          } returns eventsRef

        viewModel.loadChats()

        val emptySnap = mockk<DataSnapshot>(relaxed = true).also { every { it.children } returns emptyList() }

        // Member of soc_abc
        val memCaptor = slot<ValueEventListener>()
        verify { membershipsRef.addListenerForSingleValueEvent(capture(memCaptor)) }
        val socNode = mockk<DataSnapshot>(relaxed = true)
        every { socNode.key } returns "soc_abc"
        every { socNode.hasChild("user_123") } returns true
        val memSnap = mockk<DataSnapshot>(relaxed = true)
        every { memSnap.children } returns listOf(socNode)
        memCaptor.captured.onDataChange(memSnap)

        // Society getValue returns null → should be skipped
        val socCaptor = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(socCaptor)) }
        val nullSocNode = mockk<DataSnapshot>(relaxed = true)
        every { nullSocNode.key } returns "soc_abc"
        every { nullSocNode.getValue(Society::class.java) } returns null
        val socSnap = mockk<DataSnapshot>(relaxed = true)
        every { socSnap.children } returns listOf(nullSocNode)
        socCaptor.captured.onDataChange(socSnap)

        val attCaptor = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(attCaptor)) }
        attCaptor.captured.onDataChange(emptySnap)

        val evCaptor = slot<ValueEventListener>()
        verify { eventsRef.addListenerForSingleValueEvent(capture(evCaptor)) }
        evCaptor.captured.onDataChange(emptySnap)

        assertEquals(0, viewModel.chats.value?.size)
    }

    @Test
    fun `loadChats skips event where user attendance node does not exist`() {
        val membershipsRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef   = mockk<DatabaseReference>(relaxed = true)
        val attendanceRef  = mockk<DatabaseReference>(relaxed = true)
        val eventsRef      = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships")  } returns membershipsRef
        every { database.child("societies")        } returns societiesRef
        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("events")          } returns eventsRef

        viewModel.loadChats()

        val emptySnap = mockk<DataSnapshot>(relaxed = true).also { every { it.children } returns emptyList() }

        val memCaptor = slot<ValueEventListener>()
        verify { membershipsRef.addListenerForSingleValueEvent(capture(memCaptor)) }
        memCaptor.captured.onDataChange(emptySnap)

        val socCaptor = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(socCaptor)) }
        socCaptor.captured.onDataChange(emptySnap)

        // User node does NOT exist → event skipped
        val attCaptor = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(attCaptor)) }
        val userNode = mockk<DataSnapshot>(relaxed = true)
        every { userNode.exists() } returns false
        val attEventNode = mockk<DataSnapshot>(relaxed = true)
        every { attEventNode.key } returns "event_999"
        every { attEventNode.child("user_123") } returns userNode
        val attSnap = mockk<DataSnapshot>(relaxed = true)
        every { attSnap.children } returns listOf(attEventNode)
        attCaptor.captured.onDataChange(attSnap)

        val evCaptor = slot<ValueEventListener>()
        verify { eventsRef.addListenerForSingleValueEvent(capture(evCaptor)) }
        evCaptor.captured.onDataChange(emptySnap)

        assertEquals(0, viewModel.chats.value?.size)
    }

    @Test
    fun `loadChats skips event with non-attended status`() {
        val membershipsRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef   = mockk<DatabaseReference>(relaxed = true)
        val attendanceRef  = mockk<DatabaseReference>(relaxed = true)
        val eventsRef      = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships")  } returns membershipsRef
        every { database.child("societies")        } returns societiesRef
        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("events")          } returns eventsRef

        viewModel.loadChats()

        val emptySnap = mockk<DataSnapshot>(relaxed = true).also { every { it.children } returns emptyList() }

        val memCaptor = slot<ValueEventListener>()
        verify { membershipsRef.addListenerForSingleValueEvent(capture(memCaptor)) }
        memCaptor.captured.onDataChange(emptySnap)

        val socCaptor = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(socCaptor)) }
        socCaptor.captured.onDataChange(emptySnap)

        // Status is "invited" not "attended" → event skipped
        val attCaptor = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(attCaptor)) }
        val statusNode  = mockk<DataSnapshot>(relaxed = true)
        every { statusNode.getValue(String::class.java) } returns "invited"
        val userNode = mockk<DataSnapshot>(relaxed = true)
        every { userNode.exists() } returns true
        every { userNode.child("status") } returns statusNode
        val attEventNode = mockk<DataSnapshot>(relaxed = true)
        every { attEventNode.key } returns "event_999"
        every { attEventNode.child("user_123") } returns userNode
        val attSnap = mockk<DataSnapshot>(relaxed = true)
        every { attSnap.children } returns listOf(attEventNode)
        attCaptor.captured.onDataChange(attSnap)

        val evCaptor = slot<ValueEventListener>()
        verify { eventsRef.addListenerForSingleValueEvent(capture(evCaptor)) }
        evCaptor.captured.onDataChange(emptySnap)

        assertEquals(0, viewModel.chats.value?.size)
    }

    @Test
    fun `loadChats onCancelled at societies level sets errorMessage`() {
        val membershipsRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef   = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipsRef
        every { database.child("societies")       } returns societiesRef

        viewModel.loadChats()

        val emptySnap = mockk<DataSnapshot>(relaxed = true).also { every { it.children } returns emptyList() }
        val memCaptor = slot<ValueEventListener>()
        verify { membershipsRef.addListenerForSingleValueEvent(capture(memCaptor)) }
        memCaptor.captured.onDataChange(emptySnap)

        val socCaptor = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(socCaptor)) }
        val error = mockk<DatabaseError>(relaxed = true)
        every { error.message } returns "Societies error"
        socCaptor.captured.onCancelled(error)

        assertEquals("Societies error", viewModel.errorMessage.value)
    }

    @Test
    fun `loadChats onCancelled at attendance level sets errorMessage`() {
        val membershipsRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef   = mockk<DatabaseReference>(relaxed = true)
        val attendanceRef  = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships")  } returns membershipsRef
        every { database.child("societies")        } returns societiesRef
        every { database.child("eventAttendance") } returns attendanceRef

        viewModel.loadChats()

        val emptySnap = mockk<DataSnapshot>(relaxed = true).also { every { it.children } returns emptyList() }

        val memCaptor = slot<ValueEventListener>()
        verify { membershipsRef.addListenerForSingleValueEvent(capture(memCaptor)) }
        memCaptor.captured.onDataChange(emptySnap)

        val socCaptor = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(socCaptor)) }
        socCaptor.captured.onDataChange(emptySnap)

        val attCaptor = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(attCaptor)) }
        val error = mockk<DatabaseError>(relaxed = true)
        every { error.message } returns "Attendance error"
        attCaptor.captured.onCancelled(error)

        assertEquals("Attendance error", viewModel.errorMessage.value)
    }

    @Test
    fun `loadChats onCancelled at events level sets errorMessage`() {
        val membershipsRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef   = mockk<DatabaseReference>(relaxed = true)
        val attendanceRef  = mockk<DatabaseReference>(relaxed = true)
        val eventsRef      = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships")  } returns membershipsRef
        every { database.child("societies")        } returns societiesRef
        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("events")          } returns eventsRef

        viewModel.loadChats()

        val emptySnap = mockk<DataSnapshot>(relaxed = true).also { every { it.children } returns emptyList() }

        val memCaptor = slot<ValueEventListener>()
        verify { membershipsRef.addListenerForSingleValueEvent(capture(memCaptor)) }
        memCaptor.captured.onDataChange(emptySnap)

        val socCaptor = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(socCaptor)) }
        socCaptor.captured.onDataChange(emptySnap)

        val attCaptor = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(attCaptor)) }
        attCaptor.captured.onDataChange(emptySnap)

        val evCaptor = slot<ValueEventListener>()
        verify { eventsRef.addListenerForSingleValueEvent(capture(evCaptor)) }
        val error = mockk<DatabaseError>(relaxed = true)
        every { error.message } returns "Events error"
        evCaptor.captured.onCancelled(error)

        assertEquals("Events error", viewModel.errorMessage.value)
    }

    @Test
    fun `loadChats event in snapshot not in joinedEvents is excluded from chats`() {
        val membershipsRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef   = mockk<DatabaseReference>(relaxed = true)
        val attendanceRef  = mockk<DatabaseReference>(relaxed = true)
        val eventsRef      = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships")  } returns membershipsRef
        every { database.child("societies")        } returns societiesRef
        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("events")          } returns eventsRef

        viewModel.loadChats()

        val emptySnap = mockk<DataSnapshot>(relaxed = true).also { every { it.children } returns emptyList() }

        val c1 = slot<ValueEventListener>()
        verify { membershipsRef.addListenerForSingleValueEvent(capture(c1)) }
        c1.captured.onDataChange(emptySnap)

        val c2 = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(c2)) }
        c2.captured.onDataChange(emptySnap)

        // No events attended → joinedEvents is empty
        val c3 = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(c3)) }
        c3.captured.onDataChange(emptySnap)

        // Events snapshot contains an event, but its ID is not in joinedEvents
        val c4 = slot<ValueEventListener>()
        verify { eventsRef.addListenerForSingleValueEvent(capture(c4)) }

        val eventNode = mockk<DataSnapshot>(relaxed = true)
        every { eventNode.key } returns "event_not_joined"

        val socNode = mockk<DataSnapshot>(relaxed = true)
        every { socNode.key }      returns "soc_1"
        every { socNode.children } returns listOf(eventNode)

        val evSnap = mockk<DataSnapshot>(relaxed = true)
        every { evSnap.children } returns listOf(socNode)
        c4.captured.onDataChange(evSnap)

        // Event was skipped, list is empty, isEmptyMessage should be true
        assertEquals(0, viewModel.chats.value?.size)
        assertTrue(viewModel.isEmptyMessage.value!!)
    }
}