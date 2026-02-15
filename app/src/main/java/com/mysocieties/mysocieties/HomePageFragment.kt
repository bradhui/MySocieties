package com.mysocieties.mysocieties

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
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

    private lateinit var eventCreation: FloatingActionButton
    private lateinit var recyclerView: RecyclerView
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

        // Load events by default
        loadEvents()

        eventsButton.setOnClickListener {
            loadEvents()
        }

        societiesButton.setOnClickListener {
            loadSocieties()
        }

        eventCreation = view.findViewById(R.id.createEvent)

        eventCreation.setOnClickListener {
            findNavController().navigate(R.id.action_homePageFragment_to_addEventFragment)
        }
    }

    private fun loadSocieties() {
        val database = FirebaseDatabase.getInstance().reference
        val societies = mutableListOf<Society>()

        // 1) Load all memberships of the current user
        database.child("socMemberships")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(membershipSnapshot: DataSnapshot) {

                    val joinedSocieties = mutableSetOf<String>()

                    // Builds a list of societyIds the user has joined
                    for (societyNode in membershipSnapshot.children) {
                        val societyId = societyNode.key ?: continue

                        if (societyNode.hasChild(currentUserId)) {
                            joinedSocieties.add(societyId)
                        }
                    }

                    // Load all societies
                    database.child("societies")
                        .addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(societySnapshot: DataSnapshot) {

                                for (societyNode in societySnapshot.children) {
                                    val societyId = societyNode.key ?: continue
                                    val society =
                                        societyNode.getValue(Society::class.java) ?: continue

                                    society.societyId = societyId

                                    //  Only include societies not in joinedSocieties
                                    if (!joinedSocieties.contains(societyId)) {
                                        society.isMember = false
                                        societies.add(society)
                                    }
                                }

                                // Update RecyclerView once
                                recyclerView.adapter = SocietyAdapter(societies)

                                if (societies.isEmpty()) {
                                    Toast.makeText(
                                        requireContext(),
                                        "No new societies found",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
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

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        requireContext(),
                        "Error loading memberships: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }


    private fun loadEvents() {
        val database = FirebaseDatabase.getInstance().reference
        val events = mutableListOf<Event>()

        // Load all societies once and build a map: societyId -> societyName
        database.child("societies").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(societySnapshot: DataSnapshot) {

                val societyMap = mutableMapOf<String, String>()

                for (soc in societySnapshot.children) {
                    val id = soc.key ?: continue
                    val name = soc.child("name").getValue(String::class.java) ?: "Unknown Society"
                    societyMap[id] = name
                }

                //load all events
                database.child("events")
                    .addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(eventSnapshot: DataSnapshot) {

                            for (societyNode in eventSnapshot.children) {
                                val societyId = societyNode.key ?: continue
                                val societyName = societyMap[societyId] ?: "Unknown Society"

                                for (eventNode in societyNode.children) {

                                    val title =
                                        eventNode.child("title").getValue(String::class.java) ?: ""
                                    val eventInfo =
                                        eventNode.child("eventinfo").getValue(String::class.java)
                                            ?: ""
                                    val location =
                                        eventNode.child("location").getValue(String::class.java)
                                            ?: ""
                                    val date =
                                        eventNode.child("date").getValue(String::class.java) ?: ""
                                    val time =
                                        eventNode.child("time").getValue(String::class.java) ?: ""

                                    val event = Event(
                                        eventTitle = title,
                                        society = societyName,
                                        eventDate = "When: $date at $time",
                                        eventLocation = "Where: $location",
                                        eventInfo = eventInfo
                                    )

                                    events.add(event)
                                }
                            }

                            // Update RecyclerView once
                            recyclerView.adapter = EventsAdapter(events)

                            if (events.isEmpty()) {
                                Toast.makeText(
                                    requireContext(),
                                    "No events found",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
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
}