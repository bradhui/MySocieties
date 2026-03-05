package com.mysocieties.mysocieties

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController

class EditProfileFragment : Fragment(R.layout.fragment_edit_profile) {

    private val viewModel: EditProfileViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val fullnameEditText = view.findViewById<EditText>(R.id.editFullName)
        val usernameEditText = view.findViewById<EditText>(R.id.editUsername)
        val emailEditText = view.findViewById<EditText>(R.id.editEmail)
        val passwordEditText = view.findViewById<EditText>(R.id.editPassword)
        val courseEditText = view.findViewById<EditText>(R.id.editCourse)
        val yearEditText = view.findViewById<EditText>(R.id.editYear)
        val saveButton = view.findViewById<Button>(R.id.saveButton)

        // Load user data
        viewModel.loadProfile()

        // Observe user data
        viewModel.currentUser.observe(viewLifecycleOwner) { user ->
            user?.let {
                fullnameEditText.setText(it.name)
                usernameEditText.setText(it.username)
                emailEditText.setText(it.email)
                courseEditText.setText(it.course)
                yearEditText.setText(it.year)
                // Note: Password usually shouldn't be prefilled
            }
        }

        viewModel.saveSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(requireContext(), "Profile updated!", Toast.LENGTH_SHORT).show()
                viewModel.clearSaveSuccess()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }

        saveButton.setOnClickListener {
            val username = usernameEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()
            val fullname = fullnameEditText.text.toString().trim()
            val course = courseEditText.text.toString().trim()
            val year = yearEditText.text.toString().trim()

            viewModel.saveProfile(username, email, fullname, course, year)
        }

        view.findViewById<Button>(R.id.backButton).setOnClickListener {
            findNavController().popBackStack()
        }
    }
}
