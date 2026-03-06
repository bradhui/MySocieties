package com.mysocieties.mysocieties

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import android.widget.Button
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController

class HelpFragment : Fragment(R.layout.fragment_help) {

    private val viewModel: HelpViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Back button
        view.findViewById<Button>(R.id.backButton2).setOnClickListener {
            findNavController().popBackStack()
        }

        // You could dynamically populate sections here from viewModel.helpSections if desired
        // Currently static XML is enough
    }
}