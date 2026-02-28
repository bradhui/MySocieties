package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.FirebaseDatabase

class EditProfileViewModel : ViewModel() {

    private val _saveSuccess = MutableLiveData<Boolean>()
    val saveSuccess: LiveData<Boolean> = _saveSuccess

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val currentUserId = "student1" // TODO: replace with real logged-in user id

    fun saveProfile(username: String, email: String, fullname: String, course: String, year: String) {
        val updatedUser = User(
            username = username,
            email = email,
            name = fullname,
            course = course,
            year = year
        )

        val database = FirebaseDatabase.getInstance().reference
        database.child("students").child(currentUserId)
            .setValue(updatedUser)
            .addOnSuccessListener {
                _saveSuccess.value = true
            }
            .addOnFailureListener { e ->
                _errorMessage.value = "Error: ${e.message}"
            }
    }

    fun clearSaveSuccess() {
        _saveSuccess.value = false
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
