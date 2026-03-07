package com.mysocieties.mysocieties

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController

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

        // Observe sign-out state from ViewModel — Fragment only handles navigation
        viewModel.signedOut.observe(viewLifecycleOwner) { signedOut ->
            if (signedOut) {
                Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()
                val intent = Intent(requireContext(), AuthActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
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

        // Sign out via ViewModel — keeps Firebase calls out of the Fragment
        view.findViewById<Button>(R.id.button4).setOnClickListener {
            viewModel.signOut()
        }
    }
}
