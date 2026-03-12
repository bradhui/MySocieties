package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class EditProfileViewModel : ViewModel() {

    private val _saveSuccess = MutableLiveData<Boolean>()
    val saveSuccess: LiveData<Boolean> = _saveSuccess

    private val _deleteSuccess = MutableLiveData<Boolean>()
    val deleteSuccess: LiveData<Boolean> = _deleteSuccess

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser

    private val currentUserId = SessionManager.userId // TODO: replace with real logged-in user id

    fun loadProfile() {
        val database = FirebaseDatabase.getInstance().reference
        database.child("students").child(currentUserId)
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

    fun deleteAccount() {
        val database = FirebaseDatabase.getInstance().reference
        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser

        database.child("students").child(currentUserId)
            .removeValue()
            .addOnSuccessListener {
                // After deleting user data from DB, delete the auth account or sign out
                user?.delete()?.addOnCompleteListener { task ->
                    // Even if deletion fails (requires recent login), we sign out to return to login screen
                    auth.signOut()
                    _deleteSuccess.value = true
                } ?: run {
                    auth.signOut()
                    _deleteSuccess.value = true
                }
            }
            .addOnFailureListener { e ->
                _errorMessage.value = "Error deleting account: ${e.message}"
            }
    }

    fun clearSaveSuccess() {
        _saveSuccess.value = false
    }

    fun clearDeleteSuccess() {
        _deleteSuccess.value = false
    }

    fun clearError() {
        _errorMessage.value = null
    }
}