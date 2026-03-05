package com.mysocieties.mysocieties

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth

class MyProfileFragment : Fragment(R.layout.fragment_my_profile) {

    private val viewModel: MyProfileViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nameTextView = view.findViewById<TextView>(R.id.profileNameText)

        viewModel.loadProfileName()

        viewModel.profileName.observe(viewLifecycleOwner) { name ->
            if (isAdded) nameTextView.text = name
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (isAdded && message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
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

        // Log Out button — signs out of Firebase and returns to login screen
        view.findViewById<Button>(R.id.button4).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()
            findNavController().navigate(R.id.action_myProfileFragment_to_loginFragment)
        }
    }
}
