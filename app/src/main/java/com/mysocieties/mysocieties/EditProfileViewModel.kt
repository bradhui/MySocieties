package com.mysocieties.mysocieties

import android.util.Log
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

    // Use userId from SessionManager
    private val currentUserId: String
        get() = SessionManager.userId

    fun loadProfile() {
        if (currentUserId.isEmpty()) {
            Log.e("EditProfileVM", "currentUserId is empty!")
            _errorMessage.value = "Error: User session not found"
            return
        }
        
        Log.d("EditProfileVM", "Loading profile for UID: $currentUserId")
        
        database.child("students").child(currentUserId)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val user = snapshot.getValue(User::class.java)
                    Log.d("EditProfileVM", "User found: $user")
                    _currentUser.value = user
                } else {
                    Log.e("EditProfileVM", "No user found at path: students/$currentUserId")
                    _errorMessage.value = "User data not found in database"
                }
            }
            .addOnFailureListener { e ->
                Log.e("EditProfileVM", "Firebase error: ${e.message}")
                _errorMessage.value = "Error loading profile: ${e.message}"
            }
    }

    fun saveProfile(username: String, email: String, fullname: String, course: String, year: String) {
        if (currentUserId.isEmpty()) {
            _errorMessage.value = "Error: User session not found"
            return
        }
        val updatedUser = User(
            username = username,
            email = email,
            name = fullname,
            course = course,
            year = year
        )

        database.child("students").child(currentUserId)
            .setValue(updatedUser)
            .addOnSuccessListener {
                _saveSuccess.value = true
                // Update SessionManager name if it changed
                SessionManager.userName = fullname
            }
            .addOnFailureListener { e ->
                _errorMessage.value = "Error: ${e.message}"
            }
    }

    fun deleteAccount() {
        if (currentUserId.isEmpty()) {
            _errorMessage.value = "Error: User session not found"
            return
        }

        val user = auth.currentUser
        
        // 1. Delete from Realtime Database using SessionManager ID
        database.child("students").child(currentUserId).removeValue()
            .addOnSuccessListener {
                // 2. Clear SessionManager
                SessionManager.userId = ""
                SessionManager.userName = ""
                
                // 3. Delete from Auth if possible, then sign out
                if (user != null && user.uid == currentUserId) {
                    user.delete().addOnCompleteListener {
                        auth.signOut()
                        _deleteSuccess.value = true
                    }
                } else {
                    auth.signOut()
                    _deleteSuccess.value = true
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
