package com.mysocieties.mysocieties

import android.app.AlertDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.SearchView
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomePageFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView

    private val viewModel: HomePageViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home_page, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.eventsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Load events by default
        viewModel.loadEvents()

        viewModel.events.observe(viewLifecycleOwner) { events ->
            if (viewModel.currentMode.value == HomeMode.EVENTS) {
                recyclerView.adapter = EventsAdapter(events, SessionManager.userId) { viewModel.loadEvents() }
            }
        }

        viewModel.societies.observe(viewLifecycleOwner) { societies ->
            if (viewModel.currentMode.value == HomeMode.SOCIETIES) {
                recyclerView.adapter = SocietyAdapter(societies) { viewModel.loadSocieties() }
            }
        }

        viewModel.currentMode.observe(viewLifecycleOwner) { mode ->
            when (mode) {
                HomeMode.EVENTS -> viewModel.events.value?.let {
                    recyclerView.adapter = EventsAdapter(it, SessionManager.userId) { viewModel.loadEvents() }
                }

                HomeMode.SOCIETIES -> viewModel.societies.value?.let {
                    recyclerView.adapter = SocietyAdapter(it) { viewModel.loadSocieties() }
                }

                null -> {}
            }
        }

        viewModel.isEmptyMessage.observe(viewLifecycleOwner) { show ->
            if (show) {
                Toast.makeText(requireContext(), "No new societies found", Toast.LENGTH_SHORT)
                    .show()
                viewModel.clearIsEmptyMessage()
            }
        }

        view.findViewById<Button>(R.id.filter_button).setOnClickListener {
            when (viewModel.currentMode.value) {
                HomeMode.EVENTS -> {
                    val options = viewModel.getEventFilterOptions()
                    if (options != null) showEventFilterPopup(options)
                }

                HomeMode.SOCIETIES -> {
                    val options = viewModel.getSocietyFilterOptions()
                    if (options != null) showSocietyFilterPopup(options)
                }

                null -> {}
            }
        }

        view.findViewById<SearchView>(R.id.searchView)
            .setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean = false

                override fun onQueryTextChange(newText: String?): Boolean {
                    val query = newText?.trim()?.lowercase() ?: ""
                    when (viewModel.currentMode.value) {
                        HomeMode.EVENTS -> {
                            val filtered = viewModel.filterEvents(query)
                            recyclerView.adapter = EventsAdapter(filtered, SessionManager.userId) { viewModel.loadEvents() }
                        }

                        HomeMode.SOCIETIES -> {
                            val filtered = viewModel.filterSocieties(query)
                            recyclerView.adapter =
                                SocietyAdapter(filtered) { viewModel.loadSocieties() }
                        }

                        null -> {}
                    }
                    return true
                }
            })

        view.findViewById<Button>(R.id.events_button).setOnClickListener {
            viewModel.setMode(HomeMode.EVENTS)
            viewModel.loadEvents()
        }

        view.findViewById<Button>(R.id.societies_button).setOnClickListener {
            viewModel.setMode(HomeMode.SOCIETIES)
            viewModel.loadSocieties()
        }

        // Set up the  toggle for events
        val membershipSwitch = view.findViewById<SwitchCompat>(R.id.membership_switch)
        membershipSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setShowMemberEventsOnly(isChecked)
            // Reload events with the new filter when in events mode
            if (viewModel.currentMode.value == HomeMode.EVENTS) {
                viewModel.loadEvents()
            }
        }

        // Observe mode changes to show/hide the switch (only show for Events mode)
        viewModel.currentMode.observe(viewLifecycleOwner) { mode ->
            membershipSwitch.visibility = if (mode == HomeMode.EVENTS) View.VISIBLE else View.GONE
        }
    }

    private fun showEventFilterPopup(options: HomePageViewModel.EventFilterOptions) {
        val popupView = layoutInflater.inflate(R.layout.popup_event_filter, null)
        val categorySpinner = popupView.findViewById<Spinner>(R.id.categorySpinner)
        val societySpinner = popupView.findViewById<Spinner>(R.id.societySpinner)

        categorySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Any") + options.categories
        )
        societySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Any") + options.societyNames
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Filter Events")
            .setView(popupView)
            .setPositiveButton("Apply") { _, _ ->
                val selectedCategory = categorySpinner.selectedItem.toString()
                val selectedSociety = societySpinner.selectedItem.toString()
                val filtered = viewModel.applyEventFilter(selectedCategory, selectedSociety)
                recyclerView.adapter = EventsAdapter(filtered, SessionManager.userId) { viewModel.loadEvents() }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showSocietyFilterPopup(options: HomePageViewModel.SocietyFilterOptions) {
        val popupView = layoutInflater.inflate(R.layout.popup_event_filter, null)
        val categorySpinner = popupView.findViewById<Spinner>(R.id.categorySpinner)
        val societySpinner = popupView.findViewById<Spinner>(R.id.societySpinner)

        categorySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Any") + options.categories
        )
        societySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Any") + options.names
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Filter Societies")
            .setView(popupView)
            .setPositiveButton("Apply") { _, _ ->
                val selectedCategory = categorySpinner.selectedItem.toString()
                val selectedName = societySpinner.selectedItem.toString()
                val filtered = viewModel.applySocietyFilter(selectedCategory, selectedName)
                recyclerView.adapter = SocietyAdapter(filtered) { viewModel.loadSocieties() }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
