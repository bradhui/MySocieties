package com.mysocieties.mysocieties

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import androidx.navigation.fragment.findNavController
import android.widget.Button

class MyProfileFragment : Fragment(R.layout.fragment_my_profile) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<Button>(R.id.editProfile).setOnClickListener {
            findNavController().navigate(
                R.id.action_myProfileFragment_to_editProfileFragment
            )
        }

        view.findViewById<Button>(R.id.settingsButton).setOnClickListener {
            findNavController().navigate(
                R.id.action_myProfileFragment_to_settingsFragment
            )
        }

        view.findViewById<Button>(R.id.helpButton).setOnClickListener {
            findNavController().navigate(
                R.id.action_myProfileFragment_to_helpFragment
            )
        }
    }
}