package com.mysocieties.mysocieties

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.FirebaseDatabase
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import java.util.Calendar

class AddEvent : AppCompatActivity() {

    private lateinit var editTextEventName: EditText
    private lateinit var editTextLocation: EditText
    private lateinit var editTextSociety: EditText
    private lateinit var editTextDate: EditText
    private lateinit var editTextTime: EditText
    private lateinit var editTextDescription: EditText
    private lateinit var addButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_event)

        // Bind views
        editTextEventName = findViewById(R.id.editTextEventName)
        editTextLocation = findViewById(R.id.editTextLocation)
        editTextSociety = findViewById(R.id.editTextSociety)
        editTextDate = findViewById(R.id.editTextDate)
        editTextTime = findViewById(R.id.editTextTime)
        editTextDescription = findViewById(R.id.editTextDescription)
        addButton = findViewById(R.id.addButton)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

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
            // Get text
            val eventName = editTextEventName.text.toString().trim()
            val location = editTextLocation.text.toString().trim()
            val society = editTextSociety.text.toString().trim()
            val date = editTextDate.text.toString().trim()
            val time = editTextTime.text.toString().trim()
            val description = editTextDescription.text.toString().trim()

            // Check if empty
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

            if (society.isEmpty()) {
                editTextSociety.error = "Society is required"
                editTextSociety.requestFocus()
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

            // Add to database
            addEventToDatabase(eventName, location, society, date, time, description)
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear)
                editTextDate.setText(formattedDate)
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(
            this,
            { _, selectedHour, selectedMinute ->
                val formattedTime = String.format("%02d:%02d", selectedHour, selectedMinute)
                editTextTime.setText(formattedTime)
            },
            hour,
            minute,
            true // 24-hour format
        )
        timePickerDialog.show()
    }

    private fun addEventToDatabase(eventName: String, location: String, society: String, date: String, time: String, description: String) {
        // Instantiate database connection
        val database = FirebaseDatabase.getInstance().reference

        // Generate unique ID
        val eventId = database.child("events").push().key

        if (eventId != null) {
            // Create a hashmap
            val event = hashMapOf(
                "eventName" to eventName,
                "location" to location,
                "society" to society,
                "date" to date,
                "time" to time,
                "description" to description,
                "timestamp" to System.currentTimeMillis()
            )

            // Write to database
            database.child("events").child(eventId).setValue(event)
                .addOnSuccessListener {
                    Toast.makeText(this, "Event added successfully!", Toast.LENGTH_SHORT).show()
                    finish() // Close activity and return to previous screen
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Failed to add event: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, "Error generating event ID", Toast.LENGTH_SHORT).show()
        }
    }
}

