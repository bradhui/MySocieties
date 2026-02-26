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
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class HomePageFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private val loadedEvents = mutableListOf<Event>()
    private val loadedSocieties = mutableListOf<Society>()
    private var currentMode: Mode = Mode.EVENTS
    enum class Mode {
        EVENTS,
        SOCIETIES
    }


    private val currentUserId = "student1" // Replace with actual logged-in user ID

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

        val eventsButton = view.findViewById<Button>(R.id.events_button)
        val societiesButton = view.findViewById<Button>(R.id.societies_button)
        val filterButton = view.findViewById<Button>(R.id.filter_button)
        filterButton.setOnClickListener {
            when (currentMode) {
                Mode.EVENTS -> {
                    if (loadedEvents.isNotEmpty()) showEventFilterPopup()
                }
                Mode.SOCIETIES -> {
                    if (loadedSocieties.isNotEmpty()) showSocietyFilterPopup()
                }
            }
        }

        val searchView = view.findViewById<SearchView>(R.id.searchView)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText?.trim()?.lowercase() ?: ""

                when (currentMode) {
                    Mode.EVENTS -> searchEvents(query)
                    Mode.SOCIETIES -> searchSocieties(query)
                }

                return true
            }
        })

        // Load events by default
        loadEvents()

        eventsButton.setOnClickListener {
            currentMode = Mode.EVENTS
            loadEvents()
        }

        societiesButton.setOnClickListener {
            currentMode = Mode.SOCIETIES
            loadSocieties()
        }
    }

    private fun loadSocieties() {
        val database = FirebaseDatabase.getInstance().reference
        val societies = mutableListOf<Society>()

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

                                societies.clear()

                                for (societyNode in societySnapshot.children) {
                                    val societyId = societyNode.key ?: continue
                                    val society = societyNode.getValue(Society::class.java) ?: continue

                                    society.societyId = societyId

                                    if (!joinedSocieties.contains(societyId)) {
                                        society.isMember = false
                                        societies.add(society)
                                    }
                                }

                                loadedSocieties.clear()
                                loadedSocieties.addAll(societies)

                                recyclerView.adapter = SocietyAdapter(societies){loadSocieties()}

                                if (societies.isEmpty()) {
                                    Toast.makeText(
                                        requireContext(),
                                        "No new societies found",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }

                            override fun onCancelled(error: DatabaseError) {}
                        })
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun loadEvents() {
        val db = FirebaseDatabase.getInstance().reference
        loadedEvents.clear()

        // Load societies first (to get category + name)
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

                // Now load events
                db.child("events").addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(eventSnapshot: DataSnapshot) {

                        for (societyNode in eventSnapshot.children) {
                            val societyId = societyNode.key ?: continue
                            val (societyName, category) = societyInfo[societyId] ?: ("Unknown" to "Other")

                            for (eventNode in societyNode.children) {

                                val title = eventNode.child("title").getValue(String::class.java) ?: ""
                                val info = eventNode.child("eventinfo").getValue(String::class.java) ?: ""
                                val location = eventNode.child("location").getValue(String::class.java) ?: ""
                                val date = eventNode.child("date").getValue(String::class.java) ?: ""
                                val time = eventNode.child("time").getValue(String::class.java) ?: ""

                                loadedEvents.add(
                                    Event(
                                        eventTitle = title,
                                        society = societyName,
                                        eventDate = "When: $date at $time",
                                        eventLocation = "Where: $location",
                                        eventInfo = info,
                                        category = category   // 👈 now included
                                    )
                                )
                            }
                        }

                        recyclerView.adapter = EventsAdapter(loadedEvents)
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun showEventFilterPopup() {
        val popupView = layoutInflater.inflate(R.layout.popup_event_filter, null)

        val categorySpinner = popupView.findViewById<Spinner>(R.id.categorySpinner)
        val societySpinner = popupView.findViewById<Spinner>(R.id.societySpinner)

        val categories = loadedEvents.map { it.category }.distinct().sorted()
        val societies = loadedEvents.map { it.society }.distinct().sorted()

        categorySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Any") + categories
        )

        societySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Any") + societies
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Filter Events")
            .setView(popupView)
            .setPositiveButton("Apply") { _, _ ->
                val selectedCategory = categorySpinner.selectedItem.toString()
                val selectedSociety = societySpinner.selectedItem.toString()

                var filtered = loadedEvents

                if (selectedCategory != "Any") {
                    filtered = filtered.filter { it.category == selectedCategory } as MutableList<Event>
                }

                if (selectedSociety != "Any") {
                    filtered = filtered.filter { it.society == selectedSociety } as MutableList<Event>
                }

                recyclerView.adapter = EventsAdapter(filtered)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showSocietyFilterPopup() {
        val popupView = layoutInflater.inflate(R.layout.popup_event_filter, null)

        val categorySpinner = popupView.findViewById<Spinner>(R.id.categorySpinner)
        val societySpinner = popupView.findViewById<Spinner>(R.id.societySpinner)

        val categories = loadedSocieties.map { it.category }.distinct().sorted()
        val names = loadedSocieties.map { it.name }.distinct().sorted()

        categorySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Any") + categories
        )

        societySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Any") + names
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Filter Societies")
            .setView(popupView)
            .setPositiveButton("Apply") { _, _ ->
                val selectedCategory = categorySpinner.selectedItem.toString()
                val selectedName = societySpinner.selectedItem.toString()

                var filtered = loadedSocieties.toList()

                if (selectedCategory != "Any") {
                    filtered = filtered.filter { it.category == selectedCategory }
                }

                if (selectedName != "Any") {
                    filtered = filtered.filter { it.name == selectedName }
                }

                recyclerView.adapter = SocietyAdapter(filtered){{loadSocieties()}}
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun matchesQuery(text: String, query: String): Boolean {
        val t = text.lowercase()
        val q = query.lowercase()

        return t.startsWith(q) || t.contains(q)
    }

    private fun searchEvents(query: String) {
        if (query.isEmpty()) {
            recyclerView.adapter = EventsAdapter(loadedEvents)
            return
        }

        val filtered = loadedEvents.filter { event ->
            matchesQuery(event.eventTitle, query) ||
                    matchesQuery(event.society, query) ||
                    matchesQuery(event.category, query) ||
                    matchesQuery(event.eventInfo, query)
        }

        recyclerView.adapter = EventsAdapter(filtered)
    }

    private fun searchSocieties(query: String) {
        if (query.isEmpty()) {
            recyclerView.adapter = SocietyAdapter(loadedSocieties)
            return
        }

        val filtered = loadedSocieties.filter { soc ->
            matchesQuery(soc.name, query) ||
                    matchesQuery(soc.category, query)
        }

        recyclerView.adapter = SocietyAdapter(filtered)
    }
}