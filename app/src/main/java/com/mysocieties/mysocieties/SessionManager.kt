package com.mysocieties.mysocieties

import com.google.firebase.auth.FirebaseAuth

object SessionManager {
    val userId: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
}
