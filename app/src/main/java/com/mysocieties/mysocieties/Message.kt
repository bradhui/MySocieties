package com.mysocieties.mysocieties

data class Message(
    val id: String,
    val text: String,
    val isMine: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)