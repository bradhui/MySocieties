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
        MockKAnnotations.init(this)
        mockkStatic(FirebaseDatabase::class)
        every { FirebaseDatabase.getInstance() } returns firebaseDatabase
        every { firebaseDatabase.reference } returns database

        mockkObject(SessionManager)
        every { SessionManager.userId } returns "user_123"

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
        // Since matchesQuery is private, we can't call it directly without reflection,
        // but your code doesn't actually use it in loadChats.
        // To get 100% coverage on this private helper, use reflection:
        val method = viewModel.javaClass.getDeclaredMethod("matchesQuery", String::class.java, String::class.java)
        method.isAccessible = true

        val result1 = method.invoke(viewModel, "Hello World", "Hell") as Boolean
        val result2 = method.invoke(viewModel, "Hello World", "World") as Boolean
        val result3 = method.invoke(viewModel, "Hello World", "None") as Boolean

        assertTrue(result1)
        assertTrue(result2)
        assertFalse(result3)
    }
}