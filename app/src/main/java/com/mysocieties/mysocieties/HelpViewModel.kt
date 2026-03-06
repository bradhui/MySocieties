package com.mysocieties.mysocieties

import androidx.lifecycle.ViewModel

class HelpViewModel : ViewModel() {

    // For future use: you could fetch help content from Firebase
    val helpSections: List<Pair<String, String>> = listOf(
        "Discover Societies" to "Browse through the list of societies at your university to find ones that interest you...",
        "Join Events" to "Click on any event in the society’s calendar to join. You’ll receive notifications and updates...",
        "Join Group Chats" to "Each event may have a group chat where attendees can communicate...",
        "Stay Updated" to "Enable notifications to receive alerts about new events and society updates..."
    )
}