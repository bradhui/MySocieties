package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _registerState = MutableLiveData<RegisterState>(RegisterState.Idle)
    val registerState: LiveData<RegisterState> = _registerState

    fun register(
        email: String,
        password: String,
        name: String,
        username: String,
        course: String,
        year: String
    ) {
        _registerState.value = RegisterState.Loading

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid
                if (uid == null) {
                    _registerState.value = RegisterState.Error("Failed to retrieve user ID.")
                    return@addOnSuccessListener
                }

                // Save student profile to Realtime Database under students/{uid}
                val studentData = mapOf(
                    "name" to name,
                    "email" to email,
                    "username" to username,
                    "course" to course,
                    "year" to year
                )

                FirebaseDatabase.getInstance().reference
                    .child("students")
                    .child(uid)
                    .setValue(studentData)
                    .addOnSuccessListener {
                        _registerState.value = RegisterState.Success
                    }
                    .addOnFailureListener { e ->
                        _registerState.value = RegisterState.Error("Account created but profile save failed: ${e.message}")
                    }
            }
            .addOnFailureListener { e ->
                _registerState.value = RegisterState.Error(e.message ?: "Registration failed. Please try again.")
            }
    }

    sealed class RegisterState {
        object Idle : RegisterState()
        object Loading : RegisterState()
        object Success : RegisterState()
        data class Error(val message: String) : RegisterState()
    }
}
