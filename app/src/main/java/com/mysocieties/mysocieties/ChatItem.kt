package com.mysocieties.mysocieties

data class ChatItem(
    var id: String = "",
    var name: String = "",
    var category: String = "",
    var description: String = "",
    var type: String = "" // "society" or "event"
)