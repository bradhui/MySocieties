package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

data class StudentProfile(
    val name: String = "",
    val email: String = "",
    val username: String = "",
    val course: String = "",
    val year: String = ""
)

class MyProfileViewModel(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _profileName = MutableLiveData<String>()
    val profileName: LiveData<String> = _profileName

    private val _studentProfile = MutableLiveData<StudentProfile>()
    val studentProfile: LiveData<StudentProfile> = _studentProfile

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _signedOut = MutableLiveData<Boolean>(false)
    val signedOut: LiveData<Boolean> = _signedOut

    fun loadProfileName() {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            _errorMessage.value = "No authenticated user found."
            return
        }

        FirebaseDatabase.getInstance().reference
            .child("students")
            .child(uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val name = snapshot.child("name").getValue(String::class.java) ?: "Unknown User"
                val email = snapshot.child("email").getValue(String::class.java) ?: ""
                val username = snapshot.child("username").getValue(String::class.java) ?: ""
                val course = snapshot.child("course").getValue(String::class.java) ?: ""
                val year = snapshot.child("year").getValue(String::class.java) ?: ""

                _profileName.value = name
                _studentProfile.value = StudentProfile(name, email, username, course, year)
            }
            .addOnFailureListener { e ->
                _errorMessage.value = "Failed to load profile: ${e.message}"
            }
    }

    fun signOut() {
        auth.signOut()
        _signedOut.value = true
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
