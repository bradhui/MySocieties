package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth

class LoginViewModel(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _loginState = MutableLiveData<LoginState>(LoginState.Idle)
    val loginState: LiveData<LoginState> = _loginState

    /**
     * Check if a user is already signed in and auto-authenticate them.
     */
    fun checkCurrentUser() {
        if (auth.currentUser != null) {
            _loginState.value = LoginState.Success
        }
    }

    /**
     * Sign in with email and password using Firebase Authentication.
     */
    fun signIn(email: String, password: String) {
        _loginState.value = LoginState.Loading
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _loginState.value = LoginState.Success
                } else {
                    val errorMessage = task.exception?.message ?: "Authentication failed. Please try again."
                    _loginState.value = LoginState.Error(errorMessage)
                }
            }
    }

    sealed class LoginState {
        object Idle : LoginState()
        object Loading : LoginState()
        object Success : LoginState()
        data class Error(val message: String) : LoginState()
    }
}
