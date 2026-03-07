package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

enum class HomeMode { EVENTS, SOCIETIES }

class HomePageViewModel : ViewModel() {

    private val _events = MutableLiveData<List<Event>>()
    val events: LiveData<List<Event>> = _events

    private val _societies = MutableLiveData<List<Society>>()
    val societies: LiveData<List<Society>> = _societies

    private val _currentMode = MutableLiveData(HomeMode.EVENTS)
    val currentMode: LiveData<HomeMode> = _currentMode

    private val _isEmptyMessage = MutableLiveData<Boolean>()
    val isEmptyMessage: LiveData<Boolean> = _isEmptyMessage

    private val _showMemberEventsOnly = MutableLiveData(false)
    val showMemberEventsOnly: LiveData<Boolean> = _showMemberEventsOnly

    private val currentUserId = SessionManager.userId // TODO: replace with real logged-in user id

    fun setShowMemberEventsOnly(show: Boolean) {
        _showMemberEventsOnly.value = show
    }

    fun setMode(mode: HomeMode) {
        _currentMode.value = mode
    }

    fun loadSocieties() {
        val database = FirebaseDatabase.getInstance().reference
        val societiesList = mutableListOf<Society>()

        database.child("socMemberships")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(membershipSnapshot: DataSnapshot) {
                    val joinedSocieties = mutableSetOf<String>()

                    for (societyNode in membershipSnapshot.children) {
                        val societyId = societyNode.key ?: continue
                        if (societyNode.hasChild(currentUserId)) {
                            joinedSocieties.add(societyId)
                        }
                    }

                    database.child("societies")
                        .addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(societySnapshot: DataSnapshot) {
                                for (societyNode in societySnapshot.children) {
                                    val societyId = societyNode.key ?: continue
                                    val society = societyNode.getValue(Society::class.java) ?: continue
                                    society.societyId = societyId

                                    // Only show societies user is NOT a member of
                                    if (!joinedSocieties.contains(societyId)) {
                                        society.isMember = false
                                        societiesList.add(society)
                                    }
                                }

                                _societies.value = societiesList
                                _isEmptyMessage.value = societiesList.isEmpty()
                            }

                            override fun onCancelled(error: DatabaseError) {}
                        })
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    fun loadEvents() {
        val db = FirebaseDatabase.getInstance().reference
        val showMemberOnly = _showMemberEventsOnly.value ?: false

        // First, get the events the user is already attending
        db.child("eventAttendance").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(attendanceSnapshot: DataSnapshot) {
                val attendingEventIds = mutableSetOf<String>()

                for (eventNode in attendanceSnapshot.children) {
                    val eventId = eventNode.key ?: continue
                    if (eventNode.hasChild(currentUserId)) {
                        attendingEventIds.add(eventId)
                    }
                }

                // Get the societies the user IS in
                db.child("socMemberships").addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(membershipSnapshot: DataSnapshot) {
                        val joinedSocieties = mutableSetOf<String>()

                        for (societyNode in membershipSnapshot.children) {
                            val societyId = societyNode.key ?: continue
                            if (societyNode.hasChild(currentUserId)) {
                                joinedSocieties.add(societyId)
                            }
                        }

                        // Load societies (to get category + name)
                        db.child("societies").addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(socSnapshot: DataSnapshot) {
                                val societyInfo = mutableMapOf<String, Pair<String, String>>()
                                // id -> (name, category)

                                for (soc in socSnapshot.children) {
                                    val id = soc.key ?: continue
                                    val name = soc.child("name").getValue(String::class.java) ?: "Unknown"
                                    val category = soc.child("category").getValue(String::class.java) ?: "Other"
                                    societyInfo[id] = name to category
                                }

                                // Now load events based on toggle
                                db.child("events").addListenerForSingleValueEvent(object : ValueEventListener {
                                    override fun onDataChange(eventSnapshot: DataSnapshot) {
                                        val eventsList = mutableListOf<Event>()

                                        for (societyNode in eventSnapshot.children) {
                                            val societyId = societyNode.key ?: continue
                                            val isMember = joinedSocieties.contains(societyId)

                                            // Filter based on toggle:
                                            // If showMemberOnly is true, show events from societies user IS a member of
                                            // If showMemberOnly is false, show events from societies user is NOT a member of
                                            if (showMemberOnly && !isMember) continue
                                            if (!showMemberOnly && isMember) continue

                                            val (societyName, category) = societyInfo[societyId] ?: ("Unknown" to "Other")

                                            for (eventNode in societyNode.children) {
                                                val eventId = eventNode.key ?: continue

                                                // Skip events the user is already attending
                                                if (attendingEventIds.contains(eventId)) continue

                                                val title = eventNode.child("title").getValue(String::class.java) ?: ""
                                                val info = eventNode.child("eventinfo").getValue(String::class.java) ?: ""
                                                val location = eventNode.child("location").getValue(String::class.java) ?: ""
                                                val date = eventNode.child("date").getValue(String::class.java) ?: ""
                                                val time = eventNode.child("time").getValue(String::class.java) ?: ""

                                                eventsList.add(
                                                    Event(
                                                        eventId = eventId,
                                                        societyId = societyId,
                                                        eventTitle = title,
                                                        society = societyName,
                                                        eventDate = "When: $date at $time",
                                                        eventLocation = "Where: $location",
                                                        eventInfo = info,
                                                        category = category
                                                    )
                                                )
                                            }
                                        }

                                        _events.value = eventsList
                                        _isEmptyMessage.value = eventsList.isEmpty()
                                    }

                                    override fun onCancelled(error: DatabaseError) {}
                                })
                            }

                            override fun onCancelled(error: DatabaseError) {}
                        })
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun filterEvents(query: String): List<Event> {
        val current = _events.value ?: return emptyList()
        if (query.isEmpty()) return current

        return current.filter { event ->
            matchesQuery(event.eventTitle, query) ||
                    matchesQuery(event.society, query) ||
                    matchesQuery(event.category, query) ||
                    matchesQuery(event.eventInfo, query)
        }
    }

    fun filterSocieties(query: String): List<Society> {
        val current = _societies.value ?: return emptyList()
        if (query.isEmpty()) return current

        return current.filter { soc ->
            matchesQuery(soc.name, query) || matchesQuery(soc.category, query)
        }
    }

    fun getEventFilterOptions(): EventFilterOptions? {
        val current = _events.value ?: return null
        if (current.isEmpty()) return null

        val categories = current.map { it.category }.distinct().sorted()
        val societyNames = current.map { it.society }.distinct().sorted()
        return EventFilterOptions(categories, societyNames)
    }

    fun getSocietyFilterOptions(): SocietyFilterOptions? {
        val current = _societies.value ?: return null
        if (current.isEmpty()) return null

        val categories = current.map { it.category }.distinct().sorted()
        val names = current.map { it.name }.distinct().sorted()
        return SocietyFilterOptions(categories, names)
    }

    fun applyEventFilter(selectedCategory: String, selectedSociety: String): List<Event> {
        var filtered = _events.value ?: return emptyList()

        if (selectedCategory != "Any") {
            filtered = filtered.filter { it.category == selectedCategory }
        }
        if (selectedSociety != "Any") {
            filtered = filtered.filter { it.society == selectedSociety }
        }
        return filtered
    }

    fun applySocietyFilter(selectedCategory: String, selectedName: String): List<Society> {
        var filtered = _societies.value?.toList() ?: return emptyList()

        if (selectedCategory != "Any") {
            filtered = filtered.filter { it.category == selectedCategory }
        }
        if (selectedName != "Any") {
            filtered = filtered.filter { it.name == selectedName }
        }
        return filtered
    }

    fun clearIsEmptyMessage() {
        _isEmptyMessage.value = false
    }

    private fun matchesQuery(text: String, query: String): Boolean {
        val t = text.lowercase()
        val q = query.lowercase()
        return t.startsWith(q) || t.contains(q)
    }

    data class EventFilterOptions(val categories: List<String>, val societyNames: List<String>)
    data class SocietyFilterOptions(val categories: List<String>, val names: List<String>)
}
