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
    private val currentUserId = "student2" // TODO: Replace with actual logged-in user ID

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

        eventCreation = view.findViewById(R.id.createEvent)

        val eventsButton = view.findViewById<Button>(R.id.events_button)
        val societiesButton = view.findViewById<Button>(R.id.societies_button)

        // Check if user is committee member and show/hide FAB accordingly
        checkIfCommitteeMember()

        // Load events by default
        loadEvents()

        eventsButton.setOnClickListener {
            loadEvents()
        }

        societiesButton.setOnClickListener {
            loadSocieties()
        }

        eventCreation.setOnClickListener {
            findNavController().navigate(R.id.action_homePageFragment_to_addEventFragment)
        }
    }

    private fun checkIfCommitteeMember() {
        val database = FirebaseDatabase.getInstance().reference

        database.child("socMemberships").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var isCommittee = false

                // Check all societies to see if user has committee role in any
                for (societySnapshot in snapshot.children) {
                    val role = societySnapshot.child(currentUserId).child("role").getValue(String::class.java)
                    if (role == "committee") {
                        isCommittee = true
                        break // Found at least one, no need to continue
                    }
                }

                // Show or hide the FAB based on committee status
                if (isCommittee) {
                    eventCreation.visibility = View.VISIBLE
                } else {
                    eventCreation.visibility = View.GONE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Hide button on error (safe default)
                eventCreation.visibility = View.GONE
            }
        })
    }

    private fun loadSocieties() {
        val database = FirebaseDatabase.getInstance().reference

        database.child("societies").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val societies = mutableListOf<Society>()

                for (societySnapshot in snapshot.children) {
                    val societyId = societySnapshot.key ?: continue
                    val society = societySnapshot.getValue(Society::class.java)

                    if (society != null) {
                        society.societyId = societyId

                        checkMembership(societyId, society) { isMember ->
                            society.isMember = isMember
                            societies.add(society)

                            if (societies.size == snapshot.childrenCount.toInt()) {
                                recyclerView.adapter = SocietyAdapter(societies)
                            }
                        }
                    }
                }

                if (snapshot.childrenCount == 0L) {
                    Toast.makeText(requireContext(), "No societies found", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Error loading societies: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun checkMembership(societyId: String, society: Society, callback: (Boolean) -> Unit) {
        val database = FirebaseDatabase.getInstance().reference

        database.child("socMemberships").child(societyId).child(currentUserId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    callback(snapshot.exists())
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(false)
                }
            })
    }

    private fun loadEvents() {
        val database = FirebaseDatabase.getInstance().reference
        val events = mutableListOf<Event>()

        database.child("events").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (societySnapshot in snapshot.children) {
                    val societyId = societySnapshot.key ?: continue

                    for (eventSnapshot in societySnapshot.children) {
                        val eventId = eventSnapshot.key ?: continue

                        val title = eventSnapshot.child("title").getValue(String::class.java) ?: ""
                        val eventInfo = eventSnapshot.child("eventinfo").getValue(String::class.java) ?: ""
                        val location = eventSnapshot.child("location").getValue(String::class.java) ?: ""
                        val date = eventSnapshot.child("date").getValue(String::class.java) ?: ""
                        val time = eventSnapshot.child("time").getValue(String::class.java) ?: ""

                        getSocietyName(societyId) { societyName ->
                            val event = Event(
                                eventTitle = title,
                                society = societyName,
                                eventDate = "When: $date at $time",
                                eventLocation = "Where: $location",
                                eventInfo = eventInfo
                            )
                            events.add(event)
                            recyclerView.adapter = EventsAdapter(events)
                        }
                    }
                }

                if (snapshot.childrenCount == 0L) {
                    Toast.makeText(requireContext(), "No events found", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Error loading events: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun getSocietyName(societyId: String, callback: (String) -> Unit) {
        val database = FirebaseDatabase.getInstance().reference

        database.child("societies").child(societyId).child("name")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val name = snapshot.getValue(String::class.java) ?: "Unknown Society"
                    callback(name)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback("Unknown Society")
                }
            })
    }
}