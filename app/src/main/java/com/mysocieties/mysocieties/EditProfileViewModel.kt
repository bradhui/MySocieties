package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class EditProfileViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    private val _saveSuccess = MutableLiveData<Boolean>()
    val saveSuccess: LiveData<Boolean> = _saveSuccess

    private val _deleteSuccess = MutableLiveData<Boolean>()
    val deleteSuccess: LiveData<Boolean> = _deleteSuccess

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser

    // Use current authenticated user ID
    private val currentUserId: String?
        get() = auth.currentUser?.uid

    fun loadProfile() {
        val uid = currentUserId ?: return
        database.child("students").child(uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val user = snapshot.getValue(User::class.java)
                _currentUser.value = user
            }
            .addOnFailureListener { e ->
                _errorMessage.value = "Error loading profile: ${e.message}"
            }
    }

    fun saveProfile(username: String, email: String, fullname: String, course: String, year: String) {
        val uid = currentUserId ?: return
        val updatedUser = User(
            username = username,
            email = email,
            name = fullname,
            course = course,
            year = year
        )

        database.child("students").child(uid)
            .setValue(updatedUser)
            .addOnSuccessListener {
                _saveSuccess.value = true
            }
            .addOnFailureListener { e ->
                _errorMessage.value = "Error: ${e.message}"
            }
    }

    fun deleteAccount() {
        val user = auth.currentUser
        val uid = user?.uid ?: return

        // 1. Delete from Realtime Database
        database.child("students").child(uid).removeValue()
            .addOnSuccessListener {
                // 2. Delete from Firebase Auth
                user.delete()
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            _deleteSuccess.value = true
                        } else {
                            _errorMessage.value = "Auth deletion failed: ${task.exception?.message}"
                        }
                    }
            }
            .addOnFailureListener { e ->
                _errorMessage.value = "Database deletion failed: ${e.message}"
            }
    }

    fun clearSaveSuccess() {
        _saveSuccess.value = false
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
