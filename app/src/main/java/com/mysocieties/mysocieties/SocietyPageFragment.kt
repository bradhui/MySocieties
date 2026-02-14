package com.mysocieties.mysocieties

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.database.FirebaseDatabase

class SocietyPageFragment : Fragment(R.layout.fragment_society_page) {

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
        view.findViewById<TextView>(R.id.societyMembers).text = "$members members"
        view.findViewById<TextView>(R.id.societyLinks).text = links

        val joinLeaveButton = view.findViewById<Button>(R.id.joinLeaveButton)
        joinLeaveButton.text = if (isMember) "Leave" else "Join"
        if (isMember) {
            joinLeaveButton.text = "Leave"
            joinLeaveButton.setBackgroundColor(android.graphics.Color.parseColor("#FF0000")) // red
        } else {
            joinLeaveButton.text = "Join"
            joinLeaveButton.setBackgroundColor(android.graphics.Color.parseColor("#0000FF")) // blue
        }


        val database = FirebaseDatabase.getInstance().reference
        val currentUserId = "student1" // TODO replace with real user

        joinLeaveButton.setOnClickListener {
            if (isMember) {
                // Leave
                database.child("socMemberships").child(societyId).child(currentUserId)
                    .removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "Left $name", Toast.LENGTH_SHORT).show()
                        isMember = false
                        joinLeaveButton.text = "Join"
                        joinLeaveButton.setBackgroundColor(android.graphics.Color.parseColor("#0000FF"))
                    }
            } else {
                // Join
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

