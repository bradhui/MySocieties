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
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddEventFragment : Fragment() {
    private lateinit var editTextEventName: EditText
    private lateinit var editTextLocation: EditText
    private lateinit var spinnerSociety: Spinner
    private lateinit var editTextDate: EditText
    private lateinit var editTextTime: EditText
    private lateinit var editTextDescription: EditText
    private lateinit var addButton: Button

    private val committeeSocieties =
        mutableListOf<Pair<String, String>>() // (societyId, societyName)
    private var selectedSocietyId: String = ""
    private var selectedSocietyName: String = ""

    private val currentUserId = "student2" // TODO: Replace with actual logged-in user

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_event, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Bind views
        editTextEventName = view.findViewById(R.id.editTextEventName)
        editTextLocation = view.findViewById(R.id.editTextLocation)
        spinnerSociety = view.findViewById(R.id.spinnerSociety)
        editTextDate = view.findViewById(R.id.editTextDate)
        editTextTime = view.findViewById(R.id.editTextTime)
        editTextDescription = view.findViewById(R.id.editTextDescription)
        addButton = view.findViewById(R.id.addButton)

        // Load societies where user is committee member
        loadCommitteeSocieties()

        // Set up date picker
        editTextDate.setOnClickListener {
            showDatePicker()
        }

        // Set up time picker
        editTextTime.setOnClickListener {
            showTimePicker()
        }

        // Set up spinner selection listener
        spinnerSociety.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                if (committeeSocieties.isNotEmpty()) {
                    selectedSocietyId = committeeSocieties[position].first
                    selectedSocietyName = committeeSocieties[position].second
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedSocietyId = ""
                selectedSocietyName = ""
            }
        }

        // Listen for button clicks
        addButton.setOnClickListener {
            val eventName = editTextEventName.text.toString().trim()
            val location = editTextLocation.text.toString().trim()
            val date = editTextDate.text.toString().trim()
            val time = editTextTime.text.toString().trim()
            val description = editTextDescription.text.toString().trim()

            // Validation
            if (eventName.isEmpty()) {
                editTextEventName.error = "Event name is required"
                editTextEventName.requestFocus()
                return@setOnClickListener
            }

            if (location.isEmpty()) {
                editTextLocation.error = "Location is required"
                editTextLocation.requestFocus()
                return@setOnClickListener
            }

            if (selectedSocietyId.isEmpty()) {
                Toast.makeText(requireContext(), "Please select a society", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            if (date.isEmpty()) {
                editTextDate.error = "Date is required"
                editTextDate.requestFocus()
                return@setOnClickListener
            }

            if (time.isEmpty()) {
                editTextTime.error = "Time is required"
                editTextTime.requestFocus()
                return@setOnClickListener
            }

            addEventToDatabase(
                eventName,
                location,
                selectedSocietyId,
                selectedSocietyName,
                date,
                time,
                description
            )
        }
    }

    private fun loadCommitteeSocieties() {
        val database = FirebaseDatabase.getInstance().reference

        // Get all societies where user is a committee member
        database.child("socMemberships")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    committeeSocieties.clear()
                    var societiesProcessed = 0
                    var totalSocieties = 0

                    // Count societies where user is committee
                    for (societySnapshot in snapshot.children) {
                        val role = societySnapshot.child(currentUserId).child("role")
                            .getValue(String::class.java)
                        if (role == "committee") {
                            totalSocieties++
                        }
                    }

                    if (totalSocieties == 0) {
                        Toast.makeText(
                            requireContext(),
                            "You must be a committee member to create events",
                            Toast.LENGTH_LONG
                        ).show()
                        addButton.isEnabled = false
                        return
                    }

                    // Load society details for each committee society
                    for (societySnapshot in snapshot.children) {
                        val societyId = societySnapshot.key ?: continue
                        val role = societySnapshot.child(currentUserId).child("role")
                            .getValue(String::class.java)

                        if (role == "committee") {
                            // Get society name
                            database.child("societies").child(societyId).child("name")
                                .addListenerForSingleValueEvent(object : ValueEventListener {
                                    override fun onDataChange(nameSnapshot: DataSnapshot) {
                                        val societyName = nameSnapshot.getValue(String::class.java)
                                            ?: "Unknown Society"
                                        committeeSocieties.add(Pair(societyId, societyName))

                                        societiesProcessed++

                                        // Update spinner when all societies are loaded
                                        if (societiesProcessed == totalSocieties) {
                                            setupSpinner()
                                        }
                                    }

                                    override fun onCancelled(error: DatabaseError) {
                                        societiesProcessed++
                                        if (societiesProcessed == totalSocieties) {
                                            setupSpinner()
                                        }
                                    }
                                })
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        requireContext(),
                        "Error loading societies: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun setupSpinner() {
        // Create array of society names for the spinner
        val societyNames = committeeSocieties.map { it.second }

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            societyNames
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSociety.adapter = adapter

        // Select first item by default
        if (committeeSocieties.isNotEmpty()) {
            selectedSocietyId = committeeSocieties[0].first
            selectedSocietyName = committeeSocieties[0].second
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                // Format as YYYY-MM-DD to match your database format
                val formattedDate = String.format("%d-%02d-%02d", year, month + 1, day)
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
            requireContext(),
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

    private fun addEventToDatabase(
        eventName: String,
        location: String,
        societyId: String,
        societyName: String,
        date: String,
        time: String,
        description: String
    ) {
        val database = FirebaseDatabase.getInstance().reference

        // Get all existing events for this society to determine the next event number
        database.child("events").child(societyId).get()
            .addOnSuccessListener { snapshot ->
                // Count existing events and increment
                val existingEventCount = snapshot.childrenCount.toInt()
                val nextEventNumber = existingEventCount + 1
                val eventId = "event$nextEventNumber"

                // Create event object matching your database structure
                val event = hashMapOf(
                    "title" to eventName,
                    "eventinfo" to description,
                    "location" to location,
                    "date" to date,
                    "time" to time
                )

                // Write to events/{societyId}/{eventId}
                database.child("events").child(societyId).child(eventId).setValue(event)
                    .addOnSuccessListener {
                        Toast.makeText(
                            requireContext(),
                            "Event added successfully!",
                            Toast.LENGTH_SHORT
                        ).show()
                        parentFragmentManager.popBackStack()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(
                            requireContext(),
                            "Failed to add event: ${e.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    requireContext(),
                    "Failed to load events: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}