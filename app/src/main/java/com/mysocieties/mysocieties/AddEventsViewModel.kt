package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

data class CommitteeSociety(val id: String, val name: String)

class AddEventViewModel : ViewModel() {

    private val _committeeSocieties = MutableLiveData<List<CommitteeSociety>>()
    val committeeSocieties: LiveData<List<CommitteeSociety>> = _committeeSocieties

    private val _addButtonEnabled = MutableLiveData(true)
    val addButtonEnabled: LiveData<Boolean> = _addButtonEnabled

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _addSuccess = MutableLiveData<Boolean>()
    val addSuccess: LiveData<Boolean> = _addSuccess

    private val currentUserId = "student2" // TODO: Replace with actual logged-in user

    fun loadCommitteeSocieties() {
        val database = FirebaseDatabase.getInstance().reference
        val societiesList = mutableListOf<CommitteeSociety>()
        var totalSocieties = 0
        var societiesProcessed = 0

        // Get all societies where user is a committee member
        database.child("socMemberships")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {

                    // Count societies where user is committee
                    for (societySnapshot in snapshot.children) {
                        val role = societySnapshot.child(currentUserId).child("role")
                            .getValue(String::class.java)
                        if (role == "committee") totalSocieties++
                    }

                    if (totalSocieties == 0) {
                        _errorMessage.value = "You must be a committee member to create events"
                        _addButtonEnabled.value = false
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
                                        societiesList.add(CommitteeSociety(societyId, societyName))
                                        societiesProcessed++

                                        // Update spinner when all societies are loaded
                                        if (societiesProcessed == totalSocieties) {
                                            _committeeSocieties.value = societiesList
                                        }
                                    }

                                    override fun onCancelled(error: DatabaseError) {
                                        societiesProcessed++
                                        if (societiesProcessed == totalSocieties) {
                                            _committeeSocieties.value = societiesList
                                        }
                                    }
                                })
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    _errorMessage.value = "Error loading societies: ${error.message}"
                }
            })
    }

    fun addEvent(
        eventName: String,
        location: String,
        societyId: String,
        societyName: String,
        date: String,
        time: String,
        description: String
    ) {
        val database = FirebaseDatabase.getInstance().reference

        database.child("events").child(societyId).get()
            .addOnSuccessListener { snapshot ->
                val existingEventCount = snapshot.childrenCount.toInt()
                val nextEventNumber = existingEventCount + 1
                val eventId = "event$nextEventNumber"

                val event = hashMapOf(
                    "title" to eventName,
                    "eventinfo" to description,
                    "location" to location,
                    "date" to date,
                    "time" to time
                )

                database.child("events").child(societyId).child(eventId).setValue(event)
                    .addOnSuccessListener {
                        _addSuccess.value = true
                    }
                    .addOnFailureListener { e ->
                        _errorMessage.value = "Failed to add event: ${e.message}"
                    }
            }
            .addOnFailureListener { e ->
                _errorMessage.value = "Failed to load events: ${e.message}"
            }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearAddSuccess() {
        _addSuccess.value = false
    }

    fun validateInput(
        eventName: String,
        location: String,
        date: String,
        time: String,
        selectedSocietyId: String
    ): ValidationResult {
        return when {
            eventName.isEmpty() -> ValidationResult.EventNameRequired
            location.isEmpty() -> ValidationResult.LocationRequired
            selectedSocietyId.isEmpty() -> ValidationResult.SocietyRequired
            date.isEmpty() -> ValidationResult.DateRequired
            time.isEmpty() -> ValidationResult.TimeRequired
            else -> ValidationResult.Valid
        }
    }

    enum class ValidationResult {
        Valid,
        EventNameRequired,
        LocationRequired,
        SocietyRequired,
        DateRequired,
        TimeRequired
    }
}
