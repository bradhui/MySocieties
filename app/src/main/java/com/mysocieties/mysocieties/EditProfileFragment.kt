package com.mysocieties.mysocieties

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.database.FirebaseDatabase

class EditProfileFragment : Fragment(R.layout.fragment_edit_profile) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)

        val fullnameEditText = view.findViewById<EditText>(R.id.editFullName)
        val usernameEditText = view.findViewById<EditText>(R.id.editUsername)
        val emailEditText = view.findViewById<EditText>(R.id.editEmail)
        val passwordEditText = view.findViewById<EditText>(R.id.editPassword)
        val courseEditText = view.findViewById<EditText>(R.id.editCourse)
        val yearEditText = view.findViewById<EditText>(R.id.editYear)

        val saveButton = view.findViewById<Button>(R.id.saveButton)

        val database = FirebaseDatabase.getInstance().reference
        val currentUserId = "student1" // TODO: replace with real logged-in user id

        saveButton.setOnClickListener {

            val username = usernameEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()
            val fullname = fullnameEditText.text.toString().trim()
            val course = courseEditText.text.toString().trim()
            val year = yearEditText.text.toString().trim()

            val updatedUser = User(
                username = username,
                email = email,
                name = fullname,
                course = course,
                year = year
            )

            database.child("students")
                .child(currentUserId)
                .setValue(updatedUser)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Profile updated!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }

        view.findViewById<Button>(R.id.backButton).setOnClickListener {
            findNavController().popBackStack()
        }

    }
}