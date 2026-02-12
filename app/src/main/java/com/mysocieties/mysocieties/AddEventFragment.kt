package com.mysocieties.mysocieties

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.FirebaseDatabase
import java.util.Calendar

class AddEventFragment : Fragment() {
    private lateinit var editTextEventName: EditText
    private lateinit var editTextLocation: EditText
    private lateinit var editTextSociety: EditText
    private lateinit var editTextDate: EditText
    private lateinit var editTextTime: EditText
    private lateinit var editTextDescription: EditText
    private lateinit var addButton: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_event, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Bind views using the 'view' parameter
        editTextEventName = view.findViewById(R.id.editTextEventName)
        editTextLocation = view.findViewById(R.id.editTextLocation)
        editTextSociety = view.findViewById(R.id.editTextSociety)
        editTextDate = view.findViewById(R.id.editTextDate)
        editTextTime = view.findViewById(R.id.editTextTime)
        editTextDescription = view.findViewById(R.id.editTextDescription)
        addButton = view.findViewById(R.id.addButton)

        // Set up date picker
        editTextDate.setOnClickListener {
            showDatePicker()
        }

        // Set up time picker
        editTextTime.setOnClickListener {
            showTimePicker()
        }

        // Listen for button clicks
        addButton.setOnClickListener {
            val eventName = editTextEventName.text.toString().trim()
            val location = editTextLocation.text.toString().trim()
            val society = editTextSociety.text.toString().trim()
            val date = editTextDate.text.toString().trim()
            val time = editTextTime.text.toString().trim()
            val description = editTextDescription.text.toString().trim()

            if (eventName.isEmpty()) {
                editTextEventName.error = "Event name is required"
                return@setOnClickListener
            }

            addEventToDatabase(eventName, location, society, date, time, description)
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            requireContext(), // Use requireContext() instead of 'this'
            { _, year, month, day ->
                val formattedDate = String.format("%02d/%02d/%d", day, month + 1, year)
                editTextDate.setText(formattedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        val timePickerDialog = TimePickerDialog(
            requireContext(), // Use requireContext() instead of 'this'
            { _, hour, minute ->
                val formattedTime = String.format("%02d:%02d", hour, minute)
                editTextTime.setText(formattedTime)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        )
        timePickerDialog.show()
    }

    private fun addEventToDatabase(eventName: String, location: String, society: String, date: String, time: String, description: String) {
        val database = FirebaseDatabase.getInstance().reference
        val eventId = database.child("events").push().key

        if (eventId != null) {
            val event = hashMapOf(
                "eventName" to eventName,
                "location" to location,
                "society" to society,
                "date" to date,
                "time" to time,
                "description" to description,
                "timestamp" to System.currentTimeMillis()
            )

            database.child("events").child(eventId).setValue(event)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Event added successfully!", Toast.LENGTH_SHORT).show()
                    // To go back in a Fragment, use the parentFragmentManager
                    parentFragmentManager.popBackStack()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Failed to add event: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
