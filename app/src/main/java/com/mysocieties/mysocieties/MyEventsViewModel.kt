package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DayMarker(val year: Int, val month: Int, val day: Int)

class MyEventsViewModel : ViewModel() {

    private val _allEvents = MutableLiveData<List<Event>>()
    val allEvents: LiveData<List<Event>> = _allEvents

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _isEmptyMessage = MutableLiveData<Boolean>()
    val isEmptyMessage: LiveData<Boolean> = _isEmptyMessage

    private val _isCommitteeMember = MutableLiveData<Boolean>()
    val isCommitteeMember: LiveData<Boolean> = _isCommitteeMember

    private val dateFormats = listOf(
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()),
        SimpleDateFormat("d/M/yyyy", Locale.getDefault()),
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    ).onEach { it.isLenient = false }

    private val timeFormats = listOf(
        SimpleDateFormat("HH:mm", Locale.getDefault()),
        SimpleDateFormat("H:mm", Locale.getDefault())
    ).onEach { it.isLenient = false }

    fun checkIfCommitteeMember(userId: String) {
        val database = FirebaseDatabase.getInstance().reference

        database.child("socMemberships").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var isCommittee = false
                for (societySnapshot in snapshot.children) {
                    val role = societySnapshot.child(userId).child("role").getValue(String::class.java)
                    if (role == "committee") {
                        isCommittee = true
                        break
                    }
                }
                _isCommitteeMember.value = isCommittee
            }

            override fun onCancelled(error: DatabaseError) {
                _isCommitteeMember.value = false
            }
        })
    }

    fun loadEventsFromFirebase(userId: String, whenFormat: String, whereFormat: String) {
        val database = FirebaseDatabase.getInstance().reference

        // First, fetch the events the user is "going" or "interested" in
        database.child("eventAttendance").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(attendanceSnapshot: DataSnapshot) {
                val relevantEventIds = mutableSetOf<String>()
                for (eventNode in attendanceSnapshot.children) {
                    val eventId = eventNode.key ?: continue
                    val status = eventNode.child(userId).child("status").getValue(String::class.java)
                    if (status == "going" || status == "interested") {
                        relevantEventIds.add(eventId)
                    }
                }

                database.child("societies").addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(societySnapshot: DataSnapshot) {
                        val societyMap = mutableMapOf<String, String>()
                        for (soc in societySnapshot.children) {
                            val id = soc.key ?: continue
                            val name = soc.child("name").getValue(String::class.java) ?: "Unknown Society"
                            societyMap[id] = name
                        }

                        database.child("events").addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(eventSnapshot: DataSnapshot) {
                                val eventsList = mutableListOf<Event>()

                                for (societyNode in eventSnapshot.children) {
                                    val societyId = societyNode.key ?: continue
                                    val societyName = societyMap[societyId] ?: "Unknown Society"

                                    for (eventNode in societyNode.children) {
                                        val eventId = eventNode.key ?: continue
                                        if (eventId !in relevantEventIds) continue

                                        val title = eventNode.child("title").getValue(String::class.java) ?: ""
                                        val eventInfo = eventNode.child("eventinfo").getValue(String::class.java) ?: ""
                                        val location = eventNode.child("location").getValue(String::class.java) ?: ""
                                        val date = eventNode.child("date").getValue(String::class.java) ?: ""
                                        val time = eventNode.child("time").getValue(String::class.java) ?: ""

                                        val event = Event(
                                            eventId = eventId,
                                            societyId = societyId,
                                            eventTitle = title,
                                            society = societyName,
                                            eventDate = String.format(Locale.getDefault(), whenFormat, date, time),
                                            eventLocation = String.format(Locale.getDefault(), whereFormat, location),
                                            eventInfo = eventInfo
                                        )
                                        eventsList.add(event)
                                    }
                                }

                                _allEvents.value = eventsList
                                _isEmptyMessage.value = eventsList.isEmpty()
                            }

                            override fun onCancelled(error: DatabaseError) {
                                _errorMessage.value = "Error loading events: ${error.message}"
                            }
                        })
                    }

                    override fun onCancelled(error: DatabaseError) {
                        _errorMessage.value = "Error loading societies: ${error.message}"
                    }
                })
            }

            override fun onCancelled(error: DatabaseError) {
                _errorMessage.value = "Error loading attendance: ${error.message}"
            }
        })
    }

    fun getEventsForDay(year: Int, monthZeroBased: Int, dayOfMonth: Int): List<Event> {
        val events = _allEvents.value ?: return emptyList()
        val selected = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val now = System.currentTimeMillis()
        return events
            .filter { ev ->
                val dateStr = extractDateOnly(ev.eventDate)
                val evCal = parseDateToCalendar(dateStr) ?: return@filter false
                sameDay(evCal, selected)
            }
            .sortedBy { ev ->
                kotlin.math.abs(parseEventDateTime(ev.eventDate) - now)
            }
    }

    fun getDaysWithEvents(): List<DayMarker> {
        val events = _allEvents.value ?: return emptyList()
        val daysWithEvents = mutableSetOf<DayMarker>()

        for (ev in events) {
            val dateStr = extractDateOnly(ev.eventDate)
            val cal = parseDateToCalendar(dateStr) ?: continue
            daysWithEvents.add(
                DayMarker(
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH)
                )
            )
        }
        return daysWithEvents.toList()
    }

    fun formatSelectedDateHeader(year: Int, monthZeroBased: Int, dayOfMonth: Int): String {
        val selected = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
        }
        val headerFmt = SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault())
        return headerFmt.format(selected.time)
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearIsEmptyMessage() {
        _isEmptyMessage.value = false
    }

    private fun extractDateOnly(eventDateField: String): String {
        return eventDateField
            .removePrefix("When:")
            .trim()
            .split(" at ")
            .firstOrNull()
            ?.trim()
            ?: ""
    }

    private fun extractTimeOnly(eventDateField: String): String {
        return eventDateField
            .removePrefix("When:")
            .trim()
            .split(" at ")
            .getOrNull(1)
            ?.trim()
            ?: ""
    }

    private fun parseEventDateTime(eventDateField: String): Long {
        val dateStr = extractDateOnly(eventDateField)
        val timeStr = extractTimeOnly(eventDateField)
        val dateCal = parseDateToCalendar(dateStr) ?: return Long.MAX_VALUE
        if (timeStr.isEmpty()) return dateCal.timeInMillis
        for (fmt in timeFormats) {
            try {
                val t = fmt.parse(timeStr) ?: continue
                val timeCal = Calendar.getInstance().apply { time = t }
                dateCal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY))
                dateCal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE))
                dateCal.set(Calendar.SECOND, 0)
                dateCal.set(Calendar.MILLISECOND, 0)
                return dateCal.timeInMillis
            } catch (_: ParseException) {}
        }
        return dateCal.timeInMillis
    }

    private fun parseDateToCalendar(dateStr: String): Calendar? {
        for (fmt in dateFormats) {
            try {
                val d = fmt.parse(dateStr) ?: continue
                return Calendar.getInstance().apply {
                    time = d
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
            } catch (_: ParseException) {
                // try next
            }
        }
        return null
    }

    private fun sameDay(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
                a.get(Calendar.MONTH) == b.get(Calendar.MONTH) &&
                a.get(Calendar.DAY_OF_MONTH) == b.get(Calendar.DAY_OF_MONTH)
    }
}