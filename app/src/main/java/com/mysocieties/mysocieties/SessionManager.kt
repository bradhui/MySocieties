package com.mysocieties.mysocieties

import com.google.firebase.auth.FirebaseAuth

object SessionManager {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    val userId: String
        get() = auth.currentUser?.uid ?: ""

    var userName: String = "" // still set manually from DB

    val isLoggedIn: Boolean
        get() = auth.currentUser != null
}