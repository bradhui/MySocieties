package com.mysocieties.mysocieties

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.viewModels
import java.util.Calendar

class AddEventFragment : Fragment() {
    private lateinit var editTextEventName: EditText
    private lateinit var editTextLocation: EditText
    private lateinit var spinnerSociety: Spinner
    private lateinit var editTextDate: EditText
    private lateinit var editTextTime: EditText
    private lateinit var editTextDescription: EditText
    private lateinit var addButton: Button

    private val viewModel: AddEventViewModel by viewModels()
    private var selectedSocietyId: String = ""
    private var selectedSocietyName: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_event, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        editTextEventName = view.findViewById(R.id.editTextEventName)
        editTextLocation = view.findViewById(R.id.editTextLocation)
        spinnerSociety = view.findViewById(R.id.spinnerSociety)
        editTextDate = view.findViewById(R.id.editTextDate)
        editTextTime = view.findViewById(R.id.editTextTime)
        editTextDescription = view.findViewById(R.id.editTextDescription)
        addButton = view.findViewById(R.id.addButton)

        viewModel.loadCommitteeSocieties()

        viewModel.committeeSocieties.observe(viewLifecycleOwner) { societies ->
            val societyNames = societies.map { it.name }
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                societyNames
            )
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerSociety.adapter = adapter
            if (societies.isNotEmpty()) {
                selectedSocietyId = societies[0].id
                selectedSocietyName = societies[0].name
            }
        }

        viewModel.addButtonEnabled.observe(viewLifecycleOwner) { enabled ->
            addButton.isEnabled = enabled
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }

        viewModel.addSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(requireContext(), "Event added successfully!", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
                viewModel.clearAddSuccess()
            }
        }

        editTextDate.setOnClickListener { showDatePicker() }
        editTextTime.setOnClickListener { showTimePicker() }

        spinnerSociety.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val societies = viewModel.committeeSocieties.value
                if (!societies.isNullOrEmpty() && position < societies.size) {
                    selectedSocietyId = societies[position].id
                    selectedSocietyName = societies[position].name
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedSocietyId = ""
                selectedSocietyName = ""
            }
        }

        addButton.setOnClickListener {
            val eventName = editTextEventName.text.toString().trim()
            val location = editTextLocation.text.toString().trim()
            val date = editTextDate.text.toString().trim()
            val time = editTextTime.text.toString().trim()
            val description = editTextDescription.text.toString().trim()

            val validation = viewModel.validateInput(
                eventName, location, date, time, selectedSocietyId
            )

            when (validation) {
                AddEventViewModel.ValidationResult.EventNameRequired -> {
                    editTextEventName.error = "Event name is required"
                    editTextEventName.requestFocus()
                    return@setOnClickListener
                }
                AddEventViewModel.ValidationResult.LocationRequired -> {
                    editTextLocation.error = "Location is required"
                    editTextLocation.requestFocus()
                    return@setOnClickListener
                }
                AddEventViewModel.ValidationResult.SocietyRequired -> {
                    Toast.makeText(requireContext(), "Please select a society", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                AddEventViewModel.ValidationResult.DateRequired -> {
                    editTextDate.error = "Date is required"
                    editTextDate.requestFocus()
                    return@setOnClickListener
                }
                AddEventViewModel.ValidationResult.TimeRequired -> {
                    editTextTime.error = "Time is required"
                    editTextTime.requestFocus()
                    return@setOnClickListener
                }
                AddEventViewModel.ValidationResult.Valid -> {
                    viewModel.addEvent(
                        eventName, location, selectedSocietyId, selectedSocietyName,
                        date, time, description
                    )
                }
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                val formattedDate = String.format("%d-%02d-%02d", year, month + 1, day)
                editTextDate.setText(formattedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        TimePickerDialog(
            requireContext(),
            { _, hour, minute ->
                val formattedTime = String.format("%02d:%02d", hour, minute)
                editTextTime.setText(formattedTime)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }
}
