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

class SocietyPageViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var viewModel: SocietyPageViewModel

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

        viewModel = SocietyPageViewModel()
    }

    @Test
    fun `loadEvents walkthrough triggers onDataChange`() {
        val eventRef = mockk<DatabaseReference>(relaxed = true)
        val snapshot = mockk<DataSnapshot>(relaxed = true)
        val eventNode = mockk<DataSnapshot>(relaxed = true)

        // Specific field mocks to prevent ClassCastException
        val titleNode = mockk<DataSnapshot>(relaxed = true)
        val infoNode = mockk<DataSnapshot>(relaxed = true)
        val locationNode = mockk<DataSnapshot>(relaxed = true)
        val dateNode = mockk<DataSnapshot>(relaxed = true)
        val timeNode = mockk<DataSnapshot>(relaxed = true)

        every { database.child("events").child("soc_abc") } returns eventRef
        every { snapshot.children } returns listOf(eventNode)
        every { eventNode.key } returns "event_1"

        // Mock the individual field calls
        every { eventNode.child("title") } returns titleNode
        every { titleNode.getValue(String::class.java) } returns "Test Title"

        every { eventNode.child("eventinfo") } returns infoNode
        every { infoNode.getValue(String::class.java) } returns "Test Info"

        every { eventNode.child("location") } returns locationNode
        every { locationNode.getValue(String::class.java) } returns "Test Location"

        every { eventNode.child("date") } returns dateNode
        every { dateNode.getValue(String::class.java) } returns "12/12/2024"

        every { eventNode.child("time") } returns timeNode
        every { timeNode.getValue(String::class.java) } returns "12:00"

        viewModel.loadEvents("soc_abc", "Test Society")

        val captor = slot<ValueEventListener>()
        verify { eventRef.addListenerForSingleValueEvent(capture(captor)) }
        captor.captured.onDataChange(snapshot)

        assertNotNull(viewModel.events.value)
        assertEquals(1, viewModel.events.value?.size)
        assertEquals("Test Title", viewModel.events.value?.first()?.eventTitle)
    }

    @Test
    fun `joinSociety updates membership and increments count`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val countRef = mockk<DatabaseReference>(relaxed = true)
        val task1 = mockk<Task<Void>>()
        val task2 = mockk<Task<Void>>()

        every { database.child("socMemberships").child("soc_abc").child("user_123") } returns membershipRef
        every { database.child("societies").child("soc_abc").child("members") } returns countRef

        // Setup Task chain for join
        every { membershipRef.setValue(any()) } returns task1
        every { countRef.setValue(ServerValue.increment(1)) } returns task2

        val successCaptor1 = slot<OnSuccessListener<Void>>()
        val successCaptor2 = slot<OnSuccessListener<Void>>()
        every { task1.addOnSuccessListener(capture(successCaptor1)) } returns task1
        every { task2.addOnSuccessListener(capture(successCaptor2)) } returns task2

        // Act
        viewModel.joinSociety("soc_abc", "Test Society")
        successCaptor1.captured.onSuccess(null) // Finish membership save
        successCaptor2.captured.onSuccess(null) // Finish count increment

        // Assert
        assertEquals("Joined Test Society", viewModel.joinLeaveMessage.value)
        assertEquals(true, viewModel.isMember.value)
    }

    @Test
    fun `leaveSociety updates membership and decrements count`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val countRef = mockk<DatabaseReference>(relaxed = true)
        val task1 = mockk<Task<Void>>()
        val task2 = mockk<Task<Void>>()

        every { database.child("socMemberships").child("soc_abc").child("user_123") } returns membershipRef
        every { database.child("societies").child("soc_abc").child("members") } returns countRef

        every { membershipRef.removeValue() } returns task1
        every { countRef.setValue(ServerValue.increment(-1)) } returns task2

        val successCaptor1 = slot<OnSuccessListener<Void>>()
        val successCaptor2 = slot<OnSuccessListener<Void>>()
        every { task1.addOnSuccessListener(capture(successCaptor1)) } returns task1
        every { task2.addOnSuccessListener(capture(successCaptor2)) } returns task2

        // Act
        viewModel.leaveSociety("soc_abc", "Test Society")
        successCaptor1.captured.onSuccess(null)
        successCaptor2.captured.onSuccess(null)

        // Assert
        assertEquals("Left Test Society", viewModel.joinLeaveMessage.value)
        assertEquals(false, viewModel.isMember.value)
    }

    @Test
    fun `fetchMemberCount updates memberCount LiveData`() {
        val countRef = mockk<DatabaseReference>(relaxed = true)
        val snapshot = mockk<DataSnapshot>(relaxed = true)

        every { database.child("societies").child("soc_abc").child("members") } returns countRef
        every { snapshot.getValue(Int::class.java) } returns 50

        viewModel.fetchMemberCount("soc_abc")

        val captor = slot<ValueEventListener>()
        verify { countRef.addListenerForSingleValueEvent(capture(captor)) }
        captor.captured.onDataChange(snapshot)

        assertEquals(50, viewModel.memberCount.value)
    }

    @Test
    fun `setInitialMembership updates LiveData directly`() {
        viewModel.setInitialMembership(100, true)
        assertEquals(100, viewModel.memberCount.value)
        assertEquals(true, viewModel.isMember.value)
    }

    @Test
    fun `clear methods reset messages`() {
        viewModel.clearJoinLeaveMessage()
        assertNull(viewModel.joinLeaveMessage.value)

        viewModel.clearError()
        assertNull(viewModel.errorMessage.value)
    }

    @Test
    fun `loadEvents with empty snapshot sets empty list`() {
        val eventRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("events").child("soc_abc") } returns eventRef

        viewModel.loadEvents("soc_abc", "Test Society")

        val captor = slot<ValueEventListener>()
        verify { eventRef.addListenerForSingleValueEvent(capture(captor)) }
        val emptySnap = mockk<DataSnapshot>(relaxed = true)
        every { emptySnap.children } returns emptyList()
        captor.captured.onDataChange(emptySnap)

        assertEquals(0, viewModel.events.value?.size)
    }

    @Test
    fun `loadEvents skips event node with null key`() {
        val eventRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("events").child("soc_abc") } returns eventRef

        viewModel.loadEvents("soc_abc", "Test Society")

        val captor = slot<ValueEventListener>()
        verify { eventRef.addListenerForSingleValueEvent(capture(captor)) }
        val nullKeyNode = mockk<DataSnapshot>(relaxed = true).also { every { it.key } returns null }
        val snap = mockk<DataSnapshot>(relaxed = true)
        every { snap.children } returns listOf(nullKeyNode)
        captor.captured.onDataChange(snap)

        assertEquals(0, viewModel.events.value?.size)
    }

    @Test
    fun `loadEvents onCancelled sets errorMessage`() {
        val eventRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("events").child("soc_abc") } returns eventRef

        viewModel.loadEvents("soc_abc", "Test Society")

        val captor = slot<ValueEventListener>()
        verify { eventRef.addListenerForSingleValueEvent(capture(captor)) }
        val error = mockk<DatabaseError>(relaxed = true)
        every { error.message } returns "timeout"
        captor.captured.onCancelled(error)

        assertTrue(viewModel.errorMessage.value!!.contains("timeout"))
    }

    @Test
    fun `fetchMemberCount defaults to 0 when snapshot value is null`() {
        val countRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("societies").child("soc_abc").child("members") } returns countRef

        viewModel.fetchMemberCount("soc_abc")

        val captor = slot<ValueEventListener>()
        verify { countRef.addListenerForSingleValueEvent(capture(captor)) }
        val snap = mockk<DataSnapshot>(relaxed = true)
        every { snap.getValue(Int::class.java) } returns null
        captor.captured.onDataChange(snap)

        assertEquals(0, viewModel.memberCount.value)
    }

    @Test
    fun `fetchMemberCount onCancelled does not crash`() {
        val countRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("societies").child("soc_abc").child("members") } returns countRef

        viewModel.fetchMemberCount("soc_abc")

        val captor = slot<ValueEventListener>()
        verify { countRef.addListenerForSingleValueEvent(capture(captor)) }
        captor.captured.onCancelled(mockk(relaxed = true))
    }

    @Test
    fun `setInitialMembership with zero count and false membership`() {
        viewModel.setInitialMembership(0, false)
        assertEquals(0, viewModel.memberCount.value)
        assertEquals(false, viewModel.isMember.value)
    }

    @Test
    fun `loadEvents all field values null defaults to empty strings`() {
        val eventRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("events").child("soc_abc") } returns eventRef

        viewModel.loadEvents("soc_abc", "Test Society")

        val captor = slot<ValueEventListener>()
        verify { eventRef.addListenerForSingleValueEvent(capture(captor)) }

        // All child getValue calls return null → hits every ?: "" fallback
        val eventNode = mockk<DataSnapshot>(relaxed = true)
        every { eventNode.key } returns "ev_1"
        every { eventNode.child("title").getValue(String::class.java) }     returns null
        every { eventNode.child("eventinfo").getValue(String::class.java) } returns null
        every { eventNode.child("location").getValue(String::class.java) }  returns null
        every { eventNode.child("date").getValue(String::class.java) }      returns null
        every { eventNode.child("time").getValue(String::class.java) }      returns null

        val snap = mockk<DataSnapshot>(relaxed = true)
        every { snap.children } returns listOf(eventNode)
        captor.captured.onDataChange(snap)

        val event = viewModel.events.value!!.first()
        assertEquals("", event.eventTitle)
        assertEquals("", event.eventInfo)
        assertEquals("Where: ", event.eventLocation)
        assertTrue(event.eventDate.contains("When:"))
    }
}
