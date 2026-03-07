package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.FirebaseDatabase

data class StudentProfile(
    val name: String = "",
    val email: String = "",
    val username: String = "",
    val course: String = "",
    val year: String = ""
)

class MyProfileViewModel : ViewModel() {

    private val _profileName = MutableLiveData<String>()
    val profileName: LiveData<String> = _profileName

    private val _studentProfile = MutableLiveData<StudentProfile>()
    val studentProfile: LiveData<StudentProfile> = _studentProfile

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val currentUserId: String
        get() = SessionManager.userId

    fun loadProfileName() {
        if (currentUserId == "guest") {
            _errorMessage.value = "No authenticated user found."
            return
        }

        FirebaseDatabase.getInstance().reference
            .child("students")
            .child(currentUserId)
            .get()
            .addOnSuccessListener { snapshot ->
                val name = snapshot.child("name").getValue(String::class.java) ?: "Unknown User"
                val email = snapshot.child("email").getValue(String::class.java) ?: ""
                val username = snapshot.child("username").getValue(String::class.java) ?: ""
                val course = snapshot.child("course").getValue(String::class.java) ?: ""
                
                // Safely get year as String regardless of whether it's stored as Number or String in Firebase
                val year = snapshot.child("year").value?.toString() ?: ""

                _profileName.value = name
                _studentProfile.value = StudentProfile(name, email, username, course, year)
            }
            .addOnFailureListener { e ->
                _errorMessage.value = "Failed to load profile: ${e.message}"
            }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
