package com.mysocieties.mysocieties

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MyEventsFragment : Fragment() {

    private lateinit var eventCreation: FloatingActionButton
    private val currentUserId = "student2" // TODO: Replace with actual logged-in user ID

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_my_events, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views here, after the view is created
        eventCreation = view.findViewById(R.id.createEvent)

        // Check committee status and show/hide button
        checkIfCommitteeMember()

        // Set up click listener
        eventCreation.setOnClickListener {
            // Update this action ID to match your navigation graph
            findNavController().navigate(R.id.action_myEventsFragment_to_addEventFragment)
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
}