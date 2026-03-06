package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.FirebaseDatabase

class MyProfileViewModel : ViewModel() {

    private val _profileName = MutableLiveData<String>()
    val profileName: LiveData<String> = _profileName

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val currentUserId = "B2z9Zuem0GUBbJxyFazGEkt9pGD2" // TODO: replace with real logged-in user id

    fun loadProfileName() {
        val database = FirebaseDatabase.getInstance().reference
        database.child("students").child(currentUserId).child("name")
            .get()
            .addOnSuccessListener { snapshot ->
                val name = snapshot.getValue(String::class.java) ?: "Unknown User"
                _profileName.value = name
            }
            .addOnFailureListener { e ->
                _errorMessage.value = "Failed to load name: ${e.message}"
            }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}