package com.mysocieties.mysocieties

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController

class SettingsFragment : Fragment(R.layout.fragment_settings) {

    private val viewModel: SettingsViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val backButton = view.findViewById<Button>(R.id.backButton3)
        val darkModeSwitch = view.findViewById<Switch>(R.id.darkModeSwitch)
        val fontGroup = view.findViewById<RadioGroup>(R.id.fontSizeGroup)

        val small = view.findViewById<RadioButton>(R.id.fontSmall)
        val medium = view.findViewById<RadioButton>(R.id.fontMedium)
        val large = view.findViewById<RadioButton>(R.id.fontLarge)

        backButton.setOnClickListener {
            findNavController().popBackStack()
        }

        viewModel.darkMode.observe(viewLifecycleOwner) { enabled ->
            darkModeSwitch.isChecked = enabled
        }

        viewModel.fontSize.observe(viewLifecycleOwner) { size ->
            when (size) {
                "small" -> small.isChecked = true
                "medium" -> medium.isChecked = true
                "large" -> large.isChecked = true
            }
        }

        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->

            viewModel.setDarkMode(isChecked)

            val mode = if (isChecked) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }

            AppCompatDelegate.setDefaultNightMode(mode)
        }

        fontGroup.setOnCheckedChangeListener { _, checkedId ->
            val newSize = when (checkedId) {
                R.id.fontSmall -> "small"
                R.id.fontMedium -> "medium"
                R.id.fontLarge -> "large"
                else -> "medium"
            }

            viewModel.setFontSize(newSize)

            val scale = when (newSize) {
                "small" -> 0.85f
                "large" -> 1.15f
                else -> 1.0f
            }

            activity?.let { FontUtils.applyFontScale(it, scale) }
        }
    }
}