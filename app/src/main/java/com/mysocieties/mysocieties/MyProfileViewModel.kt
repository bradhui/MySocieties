package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MyProfileViewModel : ViewModel() {

    private val _profileName = MutableLiveData<String>()
    val profileName: LiveData<String> = _profileName

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun loadProfileName() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            _errorMessage.value = "No authenticated user found."
            return
        }

        FirebaseDatabase.getInstance().reference
            .child("users")
            .child(uid)
            .child("name")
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
