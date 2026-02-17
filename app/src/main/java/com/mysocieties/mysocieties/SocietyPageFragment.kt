package com.mysocieties.mysocieties

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class SocietyPageFragment : Fragment(R.layout.fragment_society_page) {

    private fun showPopup(context: Context, title: String, fullText: String) {
        val dialog = AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(fullText)
            .setPositiveButton("Close", null)
            .create()
        dialog.show()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val name = arguments?.getString("name") ?: ""
        val description = arguments?.getString("description") ?: ""
        val members = arguments?.getInt("members") ?: 0
        val links = arguments?.getString("links") ?: ""
        val societyId = arguments?.getString("societyId") ?: ""
        var isMember = arguments?.getBoolean("isMember") ?: false

        // Fill UI
        view.findViewById<TextView>(R.id.societyName).text = name
        view.findViewById<TextView>(R.id.societyDescription).text = description
        val descriptionText = view.findViewById<TextView>(R.id.societyDescription)
        descriptionText.setOnClickListener {
            showPopup(requireContext(), "Description", description)
        }
        view.findViewById<TextView>(R.id.societyMembers).text = "$members members"
        view.findViewById<TextView>(R.id.societyLinks).text = links

        // ---------------------------------------------------------
        // ⭐ LOAD EVENTS FOR THIS SOCIETY
        // ---------------------------------------------------------
        val eventsRecycler = view.findViewById<RecyclerView>(R.id.societyEventsRecyclerView)
        eventsRecycler.layoutManager = LinearLayoutManager(requireContext())

        val events = mutableListOf<Event>()
        val database = FirebaseDatabase.getInstance().reference

        database.child("events").child(societyId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {

                    for (eventNode in snapshot.children) {

                        val title = eventNode.child("title").getValue(String::class.java) ?: ""
                        val info = eventNode.child("eventinfo").getValue(String::class.java) ?: ""
                        val location = eventNode.child("location").getValue(String::class.java) ?: ""
                        val date = eventNode.child("date").getValue(String::class.java) ?: ""
                        val time = eventNode.child("time").getValue(String::class.java) ?: ""

                        val event = Event(
                            eventTitle = title,
                            society = name,
                            eventDate = "When: $date at $time",
                            eventLocation = "Where: $location",
                            eventInfo = info
                        )

                        events.add(event)
                    }

                    eventsRecycler.adapter = EventsAdapter(events)
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(requireContext(), "Error loading events: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
        // ---------------------------------------------------------

        // JOIN/LEAVE BUTTON LOGIC
        val joinLeaveButton = view.findViewById<Button>(R.id.joinLeaveButton)
        joinLeaveButton.text = if (isMember) "Leave" else "Join"
        if (isMember) {
            joinLeaveButton.setBackgroundColor(android.graphics.Color.parseColor("#FF0000"))
        } else {
            joinLeaveButton.setBackgroundColor(android.graphics.Color.parseColor("#0000FF"))
        }

        val currentUserId = "student1"

        joinLeaveButton.setOnClickListener {
            if (isMember) {
                database.child("socMemberships").child(societyId).child(currentUserId)
                    .removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "Left $name", Toast.LENGTH_SHORT).show()
                        isMember = false
                        joinLeaveButton.text = "Join"
                        joinLeaveButton.setBackgroundColor(android.graphics.Color.parseColor("#0000FF"))
                    }
            } else {
                val membership = hashMapOf("role" to "member")
                database.child("socMemberships").child(societyId).child(currentUserId)
                    .setValue(membership)
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "Joined $name", Toast.LENGTH_SHORT).show()
                        isMember = true
                        joinLeaveButton.text = "Leave"
                        joinLeaveButton.setBackgroundColor(android.graphics.Color.parseColor("#FF0000"))
                    }
            }
        }

        view.findViewById<Button>(R.id.backButton).setOnClickListener {
            findNavController().navigateUp()
        }
    }
}

