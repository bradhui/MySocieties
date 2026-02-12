package com.mysocieties.mysocieties

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton



class HomePageFragment : Fragment() {

    private lateinit var eventCreation: FloatingActionButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home_page, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.eventsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // ---------- Dummy Event Data ----------
        val dummyEvents = List(10) {
            Event(
                eventTitle = "Event Title",
                society = "Society Name",
                eventDate = "When: TBD",
                eventLocation = "Where: TBD",
                eventInfo = "Event Info... (clickable)"
            )
        }

        // ---------- Dummy Society Data ----------
        val dummySocieties = List(10) {
            Society(
                societyName = "Society Name",
                category = "Category",
                members = "50",
                description = "Description... (clickable)",
                links = "SU Page\nInstagram",
                isMember = false
            )
        }

        recyclerView.adapter = EventsAdapter(dummyEvents)

        val eventsButton = view.findViewById<Button>(R.id.events_button)
        val societiesButton = view.findViewById<Button>(R.id.societies_button)

        eventsButton.setOnClickListener {
            recyclerView.adapter = EventsAdapter(dummyEvents)
        }

        societiesButton.setOnClickListener {
            recyclerView.adapter = SocietyAdapter(dummySocieties)
        }

        eventCreation = view.findViewById(R.id.createEvent)

        // Navigate to AddEventFragment using Navigation Component
        eventCreation.setOnClickListener {
            findNavController().navigate(R.id.action_homePageFragment_to_addEventFragment)
        }
    }
}