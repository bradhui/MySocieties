package com.mysocieties.mysocieties

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.database.FirebaseDatabase

class MyProfileFragment : Fragment(R.layout.fragment_my_profile) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)

        val nameTextView = view.findViewById<TextView>(R.id.profileNameText)

        val database = FirebaseDatabase.getInstance().reference
        val currentUserId = "student1" // TODO: replace with real logged-in user id

        database.child("students").child(currentUserId).child("name")
            .get()
            .addOnSuccessListener { snapshot ->
                if (!isAdded) return@addOnSuccessListener
                val name = snapshot.getValue(String::class.java) ?: "Unknown User"
                nameTextView.text = name
            }
            .addOnFailureListener { e ->
                if (!isAdded) return@addOnFailureListener
                Toast.makeText(requireContext(), "Failed to load name: ${e.message}", Toast.LENGTH_SHORT).show()
            }

        view.findViewById<Button>(R.id.editProfile).setOnClickListener {
            findNavController().navigate(R.id.action_myProfileFragment_to_editProfileFragment)
        }
        view.findViewById<Button>(R.id.settingsButton).setOnClickListener {
            findNavController().navigate(R.id.action_myProfileFragment_to_settingsFragment)
        }
        view.findViewById<Button>(R.id.helpButton).setOnClickListener {
            findNavController().navigate(R.id.action_myProfileFragment_to_helpFragment)
        }
    }
}