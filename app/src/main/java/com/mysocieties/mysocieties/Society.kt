package com.mysocieties.mysocieties

data class Society(
    var societyId: String = "",        // Add this - the key (soc1, soc2, etc.)
    var name: String = "",              // Changed from societyName
    var category: String = "",
    var members: Int = 0,
    var description: String = "",
    var links: String = "",
    var isMember: Boolean = false
)