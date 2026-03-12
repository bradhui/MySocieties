package com.mysocieties.mysocieties

import androidx.navigation.fragment.findNavController
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.DayViewDecorator
import com.prolificinteractive.materialcalendarview.DayViewFacade
import com.prolificinteractive.materialcalendarview.MaterialCalendarView
import com.prolificinteractive.materialcalendarview.OnDateSelectedListener
import com.prolificinteractive.materialcalendarview.spans.DotSpan
import java.util.Calendar

class MyEventsFragment : Fragment(R.layout.fragment_my_events) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var calendarView: MaterialCalendarView
    private lateinit var selectedDateText: TextView
    private lateinit var eventCreation: FloatingActionButton

    private val viewModel: MyEventsViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.eventsRecycler)
        calendarView = view.findViewById(R.id.calendarView)
        selectedDateText = view.findViewById(R.id.selectedDateText)
        eventCreation = view.findViewById(R.id.createEvent)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        try {
            calendarView.state().edit()
                .setCalendarDisplayMode(com.prolificinteractive.materialcalendarview.CalendarMode.MONTHS)
                .commit()
        } catch (_: Exception) {}

        val whenFormat = getString(R.string.when_format)
        val whereFormat = getString(R.string.where_format)
        viewModel.loadEventsFromFirebase(SessionManager.userId, whenFormat, whereFormat)
        viewModel.checkIfCommitteeMember(SessionManager.userId)

        viewModel.allEvents.observe(viewLifecycleOwner) {
            val dayMarkers = viewModel.getDaysWithEvents()
            val calendarDays = dayMarkers.map { CalendarDay.from(it.year, it.month, it.day) }.toSet()
            val dotColor = android.graphics.Color.parseColor("#002868")
            calendarView.removeDecorators()
            calendarView.addDecorator(EventDotDecorator(calendarDays, dotColor))
            calendarView.setSelectionColor(android.graphics.Color.parseColor("#F7BF36"))

            val today = Calendar.getInstance()
            showEventsForDay(
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH)
            )
        }

        viewModel.isCommitteeMember.observe(viewLifecycleOwner) { isCommittee ->
            eventCreation.visibility = if (isCommittee) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }

        viewModel.isEmptyMessage.observe(viewLifecycleOwner) { show ->
            if (show) {
                Toast.makeText(requireContext(), "No events found", Toast.LENGTH_SHORT).show()
                viewModel.clearIsEmptyMessage()
            }
        }

        calendarView.setOnDateChangedListener(
            OnDateSelectedListener { _, day, _ ->
                showEventsForDay(day.year, day.month - 1, day.day)
            }
        )

        eventCreation.setOnClickListener {
            findNavController().navigate(R.id.action_myEventsFragment_to_addEventFragment)
        }
    }

    private fun showEventsForDay(year: Int, monthZeroBased: Int, dayOfMonth: Int) {
        selectedDateText.text = getString(
            R.string.events_header,
            viewModel.formatSelectedDateHeader(year, monthZeroBased, dayOfMonth)
        )
        val filtered = viewModel.getEventsForDay(year, monthZeroBased, dayOfMonth)
        recyclerView.adapter = EventsAdapter(filtered)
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
