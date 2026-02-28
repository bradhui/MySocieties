package com.mysocieties.mysocieties

import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.DayViewDecorator
import com.prolificinteractive.materialcalendarview.DayViewFacade
import com.prolificinteractive.materialcalendarview.MaterialCalendarView
import com.prolificinteractive.materialcalendarview.OnDateSelectedListener
import com.prolificinteractive.materialcalendarview.spans.DotSpan
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MyEventsFragment : Fragment(R.layout.fragment_my_events) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var calendarView: MaterialCalendarView
    private lateinit var selectedDateText: TextView

    private val allEvents = mutableListOf<Event>()

    private val headerFmt = SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault())

    private val dateFormats = listOf(
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()),
        SimpleDateFormat("d/M/yyyy", Locale.getDefault()),
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    ).onEach { it.isLenient = false }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.eventsRecycler)
        calendarView = view.findViewById(R.id.calendarView)
        selectedDateText = view.findViewById(R.id.selectedDateText)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Ensure we're in MONTH view (default, but this avoids weird layout states)
        // (Compatible with older versions: no dynamic height usage)
        try {
            // This exists in most old versions; if not, it's safe to remove.
            calendarView.state().edit()
                .setCalendarDisplayMode(com.prolificinteractive.materialcalendarview.CalendarMode.MONTHS)
                .commit()
        } catch (_: Exception) {
            // ignore if not supported
        }

        loadEventsFromFirebase()

        calendarView.setOnDateChangedListener(
            OnDateSelectedListener { _, day, _ ->
                showEventsForDay(day.year, day.month - 1, day.day)
            }
        )
    }

    private fun loadEventsFromFirebase() {
        val database = FirebaseDatabase.getInstance().reference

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

                        allEvents.clear()

                        for (societyNode in eventSnapshot.children) {
                            val societyId = societyNode.key ?: continue
                            val societyName = societyMap[societyId] ?: "Unknown Society"

                            for (eventNode in societyNode.children) {
                                val title = eventNode.child("title").getValue(String::class.java) ?: ""
                                val eventInfo = eventNode.child("eventinfo").getValue(String::class.java) ?: ""
                                val location = eventNode.child("location").getValue(String::class.java) ?: ""
                                val date = eventNode.child("date").getValue(String::class.java) ?: ""
                                val time = eventNode.child("time").getValue(String::class.java) ?: ""

                                val event = Event(
                                    eventTitle = title,
                                    society = societyName,
                                    eventDate = getString(R.string.when_format, date, time),
                                    eventLocation = getString(R.string.where_format, location),
                                    eventInfo = eventInfo
                                )

                                allEvents.add(event)
                            }
                        }

                        if (allEvents.isEmpty()) {
                            Toast.makeText(requireContext(), "No events found", Toast.LENGTH_SHORT).show()
                        }

                        decorateCalendarDaysWithEvents()

                        val today = Calendar.getInstance()
                        showEventsForDay(
                            today.get(Calendar.YEAR),
                            today.get(Calendar.MONTH),
                            today.get(Calendar.DAY_OF_MONTH)
                        )
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Toast.makeText(
                            requireContext(),
                            "Error loading events: ${error.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    requireContext(),
                    "Error loading societies: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun showEventsForDay(year: Int, monthZeroBased: Int, dayOfMonth: Int) {
        val selected = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        selectedDateText.text = getString(R.string.events_header, headerFmt.format(selected.time))

        val filtered = allEvents.filter { ev ->
            val dateStr = extractDateOnly(ev.eventDate)
            val evCal = parseDateToCalendar(dateStr) ?: return@filter false
            sameDay(evCal, selected)
        }

        recyclerView.adapter = EventsAdapter(filtered)
    }

    private fun decorateCalendarDaysWithEvents() {
        val daysWithEvents = mutableSetOf<CalendarDay>()

        for (ev in allEvents) {
            val dateStr = extractDateOnly(ev.eventDate)
            val cal = parseDateToCalendar(dateStr) ?: continue

            daysWithEvents.add(
                CalendarDay.from(
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH)
                )
            )
        }

        val dotColor = android.graphics.Color.parseColor("#FF69B4")

        calendarView.removeDecorators()
        calendarView.addDecorator(EventDotDecorator(daysWithEvents, dotColor))
    }

    private fun resolveThemeColor(attr: Int): Int {
        val typedValue = TypedValue()
        requireContext().theme.resolveAttribute(attr, typedValue, true)
        return typedValue.data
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

    private class EventDotDecorator(
        private val dates: Set<CalendarDay>,
        private val color: Int
    ) : DayViewDecorator {

        override fun shouldDecorate(day: CalendarDay): Boolean = dates.contains(day)

        override fun decorate(view: DayViewFacade) {
            view.addSpan(DotSpan(6f, color))
        }
    }
}
