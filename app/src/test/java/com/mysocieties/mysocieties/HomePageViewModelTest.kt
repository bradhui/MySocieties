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

    @MockK(relaxed = true) lateinit var database: DatabaseReference
    @MockK lateinit var firebaseDatabase: FirebaseDatabase

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        mockkStatic(FirebaseDatabase::class)
        every { FirebaseDatabase.getInstance() } returns firebaseDatabase
        every { firebaseDatabase.reference } returns database
        mockkObject(SessionManager)
        every { SessionManager.userId } returns "test_user"
        every { database.child(any()) } returns database
        viewModel = HomePageViewModel()
    }

    data class EventData(
        val eventId: String, val title: String = "", val info: String = "",
        val location: String = "", val date: String = "", val time: String = ""
    )
    private fun driveLoadEvents(
        attendingEventIds: List<String> = emptyList(),
        memberSocietyIds:  List<String> = emptyList(),
        societyNames:      Map<String, String> = emptyMap(),
        societyCategories: Map<String, String> = emptyMap(),
        eventsBySociety:   Map<String, List<EventData>> = emptyMap()
    ) {
        val attendanceRef = mockk<DatabaseReference>(relaxed = true)
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef  = mockk<DatabaseReference>(relaxed = true)
        val eventsRef     = mockk<DatabaseReference>(relaxed = true)
        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("socMemberships")  } returns membershipRef
        every { database.child("societies")        } returns societiesRef
        every { database.child("events")           } returns eventsRef

        viewModel.loadEvents()

        fun emptySnap() = mockk<DataSnapshot>(relaxed = true).also {
            every { it.children } returns emptyList()
        }

        // Level 1 – eventAttendance
        val c1 = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(c1)) }
        val attSnap = mockk<DataSnapshot>(relaxed = true)
        every { attSnap.children } returns attendingEventIds.map { id ->
            mockk<DataSnapshot>(relaxed = true).also {
                every { it.key } returns id
                every { it.hasChild("test_user") } returns true
            }
        }
        c1.captured.onDataChange(attSnap)

        // Level 2 – socMemberships
        val c2 = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(c2)) }
        val memSnap = mockk<DataSnapshot>(relaxed = true)
        every { memSnap.children } returns memberSocietyIds.map { id ->
            mockk<DataSnapshot>(relaxed = true).also {
                every { it.key } returns id
                every { it.hasChild("test_user") } returns true
            }
        }
        c2.captured.onDataChange(memSnap)

        // Level 3 – societies
        val c3 = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(c3)) }
        val socSnap = mockk<DataSnapshot>(relaxed = true)
        val allIds = (societyNames.keys + societyCategories.keys).toSet()
        every { socSnap.children } returns allIds.map { id ->
            mockk<DataSnapshot>(relaxed = true).also {
                every { it.key } returns id
                every { it.child("name").getValue(String::class.java) }     returns (societyNames[id] ?: "Unknown")
                every { it.child("category").getValue(String::class.java) } returns (societyCategories[id] ?: "Other")
            }
        }
        c3.captured.onDataChange(socSnap)

        // Level 4 – events
        val c4 = slot<ValueEventListener>()
        verify { eventsRef.addListenerForSingleValueEvent(capture(c4)) }
        val evSnap = mockk<DataSnapshot>(relaxed = true)
        every { evSnap.children } returns eventsBySociety.entries.map { (socId, evList) ->
            mockk<DataSnapshot>(relaxed = true).also { socNode ->
                every { socNode.key } returns socId
                every { socNode.children } returns evList.map { ed ->
                    mockk<DataSnapshot>(relaxed = true).also { evNode ->
                        every { evNode.key } returns ed.eventId
                        every { evNode.child("title").getValue(String::class.java) }     returns ed.title
                        every { evNode.child("eventinfo").getValue(String::class.java) } returns ed.info
                        every { evNode.child("location").getValue(String::class.java) }  returns ed.location
                        every { evNode.child("date").getValue(String::class.java) }      returns ed.date
                        every { evNode.child("time").getValue(String::class.java) }      returns ed.time
                    }
                }
            }
        }
        c4.captured.onDataChange(evSnap)
    }

    private fun setEventsLiveData(events: List<Event>) {
        val f = viewModel.javaClass.getDeclaredField("_events").also { it.isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (f.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Event>>).value = events
    }

    private fun setSocietiesLiveData(societies: List<Society>) {
        val f = viewModel.javaClass.getDeclaredField("_societies").also { it.isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (f.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Society>>).value = societies
    }

    @Test fun `setMode switches between EVENTS and SOCIETIES`() {
        viewModel.setMode(HomeMode.SOCIETIES)
        assertEquals(HomeMode.SOCIETIES, viewModel.currentMode.value)
        viewModel.setMode(HomeMode.EVENTS)
        assertEquals(HomeMode.EVENTS, viewModel.currentMode.value)
    }

    @Test fun `setShowMemberEventsOnly updates LiveData`() {
        viewModel.setShowMemberEventsOnly(true)
        assertEquals(true, viewModel.showMemberEventsOnly.value)
        viewModel.setShowMemberEventsOnly(false)
        assertEquals(false, viewModel.showMemberEventsOnly.value)
    }

    @Test fun `clearIsEmptyMessage sets flag to false`() {
        viewModel.clearIsEmptyMessage()
        assertEquals(false, viewModel.isEmptyMessage.value)
    }

    private fun driveLoadSocieties(
        memberIds: List<String>,
        societies: List<Pair<String, Society?>>   // id to Society (null tests the ?: continue branch)
    ) {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef  = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipRef
        every { database.child("societies")       } returns societiesRef

        viewModel.loadSocieties()

        val memSnap = mockk<DataSnapshot>(relaxed = true)
        every { memSnap.children } returns memberIds.map { id ->
            mockk<DataSnapshot>(relaxed = true).also {
                every { it.key } returns id
                every { it.hasChild("test_user") } returns true
            }
        }
        val c1 = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(c1)) }
        c1.captured.onDataChange(memSnap)

        val socSnap = mockk<DataSnapshot>(relaxed = true)
        every { socSnap.children } returns societies.map { (id, soc) ->
            mockk<DataSnapshot>(relaxed = true).also {
                every { it.key }                           returns id
                every { it.getValue(Society::class.java) } returns soc
            }
        }
        val c2 = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(c2)) }
        c2.captured.onDataChange(socSnap)
    }

    @Test fun `loadSocieties only shows societies user has not joined`() {
        driveLoadSocieties(
            memberIds = listOf("soc_joined"),
            societies = listOf(
                "soc_joined" to Society(name = "Joined", category = "Tech"),
                "soc_open"   to Society(name = "Open",   category = "Arts")
            )
        )
        val result = viewModel.societies.value!!
        assertEquals(1, result.size)
        assertEquals("Open", result[0].name)
        assertEquals(false, result[0].isMember)
        assertEquals("soc_open", result[0].societyId)
    }

    @Test fun `loadSocieties all joined produces empty list and sets isEmptyMessage`() {
        driveLoadSocieties(
            memberIds = listOf("soc_1"),
            societies = listOf("soc_1" to Society(name = "Only", category = "Tech"))
        )
        assertEquals(0, viewModel.societies.value!!.size)
        assertEquals(true, viewModel.isEmptyMessage.value)
    }

    @Test fun `loadSocieties skips null getValue and null key nodes`() {
        // null getValue → ?: continue; null key → ?: continue
        driveLoadSocieties(
            memberIds = listOf(),
            societies = listOf("soc_bad" to null)
        )
        assertEquals(0, viewModel.societies.value!!.size)
    }

    @Test fun `loadSocieties onCancelled at membership level does not crash`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipRef
        every { database.child("societies")       } returns mockk(relaxed = true)

        viewModel.loadSocieties()

        val c = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(c)) }
        c.captured.onCancelled(mockk(relaxed = true))
    }

    @Test fun `loadSocieties onCancelled at societies level does not crash`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef  = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipRef
        every { database.child("societies")       } returns societiesRef

        viewModel.loadSocieties()

        val c1 = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(c1)) }
        c1.captured.onDataChange(mockk<DataSnapshot>(relaxed = true).also {
            every { it.children } returns emptyList()
        })

        val c2 = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(c2)) }
        c2.captured.onCancelled(mockk(relaxed = true))
    }

    @Test fun `loadEvents discovery mode shows non-member society events and skips own`() {
        driveLoadEvents(
            memberSocietyIds = listOf("soc_mine"),
            societyNames     = mapOf("soc_mine" to "My Club", "soc_other" to "New Club"),
            eventsBySociety  = mapOf(
                "soc_mine"  to listOf(EventData("ev_1", "My Event")),    // SKIPPED (isMember)
                "soc_other" to listOf(EventData("ev_2", "Their Event"))  // SHOWN
            )
        )
        val result = viewModel.events.value!!
        assertEquals(1, result.size)
        assertEquals("Their Event", result[0].eventTitle)
    }

    @Test fun `loadEvents skips already-attending events and maps all fields`() {
        driveLoadEvents(
            attendingEventIds = listOf("ev_old"),
            memberSocietyIds  = emptyList(),
            societyNames      = mapOf("soc_x" to "Tech Soc"),
            societyCategories = mapOf("soc_x" to "Academic"),
            eventsBySociety   = mapOf(
                "soc_x" to listOf(
                    EventData("ev_old", "Old Event"),                          // SKIPPED
                    EventData("ev_new", "Hackathon", "Info", "Room 1", "2025-06-01", "10:00")
                )
            )
        )
        val result = viewModel.events.value!!
        assertEquals(1, result.size)
        result[0].also { e ->
            assertEquals("ev_new",        e.eventId)
            assertEquals("soc_x",         e.societyId)
            assertEquals("Hackathon",     e.eventTitle)
            assertEquals("Tech Soc",      e.society)
            assertEquals("Academic",      e.category)
            assertEquals("Info",          e.eventInfo)
            assertEquals("Where: Room 1", e.eventLocation)
            assertTrue(e.eventDate.contains("2025-06-01"))
            assertTrue(e.eventDate.contains("10:00"))
        }
    }

    @Test fun `loadEvents all events attended yields empty list and sets isEmptyMessage`() {
        driveLoadEvents(
            attendingEventIds = listOf("ev_1", "ev_2"),
            societyNames      = mapOf("soc_x" to "Soc"),
            eventsBySociety   = mapOf(
                "soc_x" to listOf(EventData("ev_1", "One"), EventData("ev_2", "Two"))
            )
        )
        assertEquals(0, viewModel.events.value!!.size)
        assertEquals(true, viewModel.isEmptyMessage.value)
    }

    @Test fun `loadEvents unknown society falls back to Unknown and Other`() {
        driveLoadEvents(
            societyNames    = emptyMap(),
            eventsBySociety = mapOf("soc_ghost" to listOf(EventData("ev_1", "Mystery")))
        )
        val event = viewModel.events.value!!.first()
        assertEquals("Unknown", event.society)
        assertEquals("Other",   event.category)
    }

    @Test fun `loadEvents skips null key nodes in attendance and membership loops`() {
        val attendanceRef = mockk<DatabaseReference>(relaxed = true)
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef  = mockk<DatabaseReference>(relaxed = true)
        val eventsRef     = mockk<DatabaseReference>(relaxed = true)
        every { database.child("eventAttendance") } returns attendanceRef
        every { database.child("socMemberships")  } returns membershipRef
        every { database.child("societies")        } returns societiesRef
        every { database.child("events")           } returns eventsRef

        viewModel.loadEvents()

        // null key in attendance snapshot hits the `?: continue` branch
        val nullKeySnap = mockk<DataSnapshot>(relaxed = true).also {
            every { it.children } returns listOf(
                mockk<DataSnapshot>(relaxed = true).also { child -> every { child.key } returns null }
            )
        }
        val emptySnap = mockk<DataSnapshot>(relaxed = true).also {
            every { it.children } returns emptyList()
        }

        val c1 = slot<ValueEventListener>()
        verify { attendanceRef.addListenerForSingleValueEvent(capture(c1)) }
        c1.captured.onDataChange(nullKeySnap)

        val c2 = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(c2)) }
        c2.captured.onDataChange(nullKeySnap)   // null key in membership loop too

        val c3 = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(c3)) }
        c3.captured.onDataChange(emptySnap)

        val c4 = slot<ValueEventListener>()
        verify { eventsRef.addListenerForSingleValueEvent(capture(c4)) }
        c4.captured.onDataChange(emptySnap)

        assertNotNull(viewModel.events.value)
    }

    @Test fun `loadEvents member-only mode shows only member society events`() {
        viewModel.setShowMemberEventsOnly(true)
        driveLoadEvents(
            memberSocietyIds = listOf("soc_mine"),
            societyNames     = mapOf("soc_mine" to "My Club", "soc_other" to "Other Club"),
            eventsBySociety  = mapOf(
                "soc_mine"  to listOf(EventData("ev_1", "Member Event")),  // SHOWN
                "soc_other" to listOf(EventData("ev_2", "Public Event"))   // SKIPPED
            )
        )
        val result = viewModel.events.value!!
        assertEquals(1, result.size)
        assertEquals("Member Event", result[0].eventTitle)
    }

    @Test fun `loadEvents member-only mode with no memberships yields empty list`() {
        viewModel.setShowMemberEventsOnly(true)
        driveLoadEvents(
            memberSocietyIds = emptyList(),
            societyNames     = mapOf("soc_other" to "Random Soc"),
            eventsBySociety  = mapOf("soc_other" to listOf(EventData("ev_1", "Hidden")))
        )
        assertEquals(0, viewModel.events.value!!.size)
    }

    @Test fun `loadEvents onCancelled at each listener level does not crash`() {
        val error = mockk<DatabaseError>(relaxed = true)
        val emptySnap = mockk<DataSnapshot>(relaxed = true).also {
            every { it.children } returns emptyList()
        }

        fun freshRefs() = mapOf(
            "eventAttendance" to mockk<DatabaseReference>(relaxed = true),
            "socMemberships"  to mockk<DatabaseReference>(relaxed = true),
            "societies"       to mockk<DatabaseReference>(relaxed = true),
            "events"          to mockk<DatabaseReference>(relaxed = true)
        ).also { refs -> refs.forEach { (key, ref) -> every { database.child(key) } returns ref } }

        fun captured(ref: DatabaseReference): ValueEventListener {
            val s = slot<ValueEventListener>()
            verify { ref.addListenerForSingleValueEvent(capture(s)) }
            return s.captured
        }

        // Cancel at level 1 (eventAttendance)
        freshRefs().also { refs ->
            viewModel.loadEvents()
            captured(refs["eventAttendance"]!!).onCancelled(error)
        }

        // Cancel at level 2 (socMemberships)
        freshRefs().also { refs ->
            viewModel.loadEvents()
            captured(refs["eventAttendance"]!!).onDataChange(emptySnap)
            captured(refs["socMemberships"]!!).onCancelled(error)
        }

        // Cancel at level 3 (societies)
        freshRefs().also { refs ->
            viewModel.loadEvents()
            captured(refs["eventAttendance"]!!).onDataChange(emptySnap)
            captured(refs["socMemberships"]!!).onDataChange(emptySnap)
            captured(refs["societies"]!!).onCancelled(error)
        }

        // Cancel at level 4 (events)
        freshRefs().also { refs ->
            viewModel.loadEvents()
            captured(refs["eventAttendance"]!!).onDataChange(emptySnap)
            captured(refs["socMemberships"]!!).onDataChange(emptySnap)
            captured(refs["societies"]!!).onDataChange(emptySnap)
            captured(refs["events"]!!).onCancelled(error)
        }
    }

    @Test fun `filterEvents covers null LiveData, empty query, all match fields, case, no match`() {
        // Null LiveData
        assertEquals(0, viewModel.filterEvents("x").size)

        val events = listOf(
            Event(eventTitle = "Coding Workshop", society = "Computing", category = "Academic", eventInfo = "Bring laptop"),
            Event(eventTitle = "Football Match",  society = "Athletics", category = "Sports",   eventInfo = "Outdoor")
        )
        setEventsLiveData(events)

        assertEquals(2, viewModel.filterEvents("").size)           // empty → all
        assertEquals(1, viewModel.filterEvents("Coding").size)     // title match
        assertEquals(1, viewModel.filterEvents("Athletics").size)  // society match
        assertEquals(1, viewModel.filterEvents("Academic").size)   // category match
        assertEquals(1, viewModel.filterEvents("laptop").size)     // eventInfo match
        assertEquals(1, viewModel.filterEvents("CODING").size)     // case-insensitive
        assertEquals(0, viewModel.filterEvents("ZZZZ").size)       // no match
    }

    @Test fun `filterSocieties covers null LiveData, empty query, name match, category match, no match`() {
        assertEquals(0, viewModel.filterSocieties("x").size)

        setSocietiesLiveData(listOf(
            Society(name = "Chess Club",  category = "Games"),
            Society(name = "Drama Group", category = "Arts")
        ))

        assertEquals(2, viewModel.filterSocieties("").size)           // empty → all
        assertEquals(1, viewModel.filterSocieties("Chess").size)      // name match
        assertEquals(1, viewModel.filterSocieties("Games").size)      // category match
        assertEquals(1, viewModel.filterSocieties("chess").size)      // case-insensitive
        assertEquals(0, viewModel.filterSocieties("ZZZZ").size)       // no match
    }

    @Test fun `getEventFilterOptions covers null, empty, and populated branches`() {
        assertNull(viewModel.getEventFilterOptions())                  // null LiveData
        setEventsLiveData(emptyList())
        assertNull(viewModel.getEventFilterOptions())                  // empty list

        setEventsLiveData(listOf(
            Event(society = "Soc B", category = "Zebra"),
            Event(society = "Soc A", category = "Alpha"),
            Event(society = "Soc A", category = "Alpha")              // duplicate
        ))
        val opts = viewModel.getEventFilterOptions()!!
        assertEquals(2, opts.categories.size)
        assertEquals("Alpha", opts.categories[0])                     // sorted
        assertEquals(2, opts.societyNames.size)
        assertEquals("Soc A", opts.societyNames[0])                   // sorted
    }

    @Test fun `getSocietyFilterOptions covers null, empty, and populated branches`() {
        assertNull(viewModel.getSocietyFilterOptions())                // null LiveData
        setSocietiesLiveData(emptyList())
        assertNull(viewModel.getSocietyFilterOptions())                // empty list

        setSocietiesLiveData(listOf(
            Society(name = "Z Soc", category = "Z_Cat"),
            Society(name = "A Soc", category = "A_Cat"),
            Society(name = "A Soc", category = "A_Cat")               // duplicate
        ))
        val opts = viewModel.getSocietyFilterOptions()!!
        assertEquals(2, opts.categories.size)
        assertEquals("A_Cat", opts.categories.first())                // sorted
        assertEquals(2, opts.names.size)
        assertEquals("A Soc", opts.names.first())                     // sorted
    }

    @Test fun `applyEventFilter covers all branch combinations`() {
        assertEquals(0, viewModel.applyEventFilter("Any", "Any").size)  // null LiveData

        setEventsLiveData(listOf(
            Event(society = "Alpha", category = "Music"),
            Event(society = "Alpha", category = "Sports"),
            Event(society = "Beta",  category = "Music")
        ))

        assertEquals(3, viewModel.applyEventFilter("Any",   "Any").size)    // no filter
        assertEquals(2, viewModel.applyEventFilter("Music", "Any").size)    // category only
        assertEquals(2, viewModel.applyEventFilter("Any",   "Alpha").size)  // society only
        assertEquals(1, viewModel.applyEventFilter("Music", "Alpha").size)  // both
        assertEquals(0, viewModel.applyEventFilter("Jazz",  "Any").size)    // no match
    }

    @Test fun `applySocietyFilter covers all branch combinations`() {
        assertEquals(0, viewModel.applySocietyFilter("Any", "Any").size)  // null LiveData

        setSocietiesLiveData(listOf(
            Society(name = "Alpha Soc", category = "Tech"),
            Society(name = "Alpha Soc", category = "Arts"),
            Society(name = "Beta Soc",  category = "Tech")
        ))

        assertEquals(3, viewModel.applySocietyFilter("Any",  "Any").size)           // no filter
        assertEquals(2, viewModel.applySocietyFilter("Tech", "Any").size)           // category only
        assertEquals(2, viewModel.applySocietyFilter("Any",  "Alpha Soc").size)     // name only
        assertEquals(1, viewModel.applySocietyFilter("Tech", "Alpha Soc").size)     // both
        assertEquals(0, viewModel.applySocietyFilter("Jazz", "Any").size)           // no match
    }
}