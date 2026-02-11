package com.mysocieties.mysocieties

data class Society(
    val societyName: String,
    val category: String,
    val members: String,
    val description: String,
    val links: String,
    val isMember: Boolean = false
)
