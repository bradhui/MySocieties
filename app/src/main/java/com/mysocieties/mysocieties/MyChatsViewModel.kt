package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MyChatsViewModel : ViewModel() {
    private val _chats = MutableLiveData<List<ChatItem>>()
    val chats: LiveData<List<ChatItem>> = _chats

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _isEmptyMessage = MutableLiveData<Boolean>()
    val isEmptyMessage: LiveData<Boolean> = _isEmptyMessage

    private val currentUserId = SessionManager.userId
/*
    fun loadChats() {
        val database = FirebaseDatabase.getInstance().reference
        val chatList = mutableListOf<ChatItem>()

        // 1) Load all memberships of the current user
        database.child("socMemberships")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(membershipSnapshot: DataSnapshot) {

                    val joinedSocieties = mutableSetOf<String>()

                    // Builds a list of societyIds the user has joined
                    for (societyNode in membershipSnapshot.children) {
                        val societyId = societyNode.key ?: continue

                        if (societyNode.hasChild(currentUserId)) {
                            joinedSocieties.add(societyId)
                        }
                    }

                    // Load all societies
                    database.child("societies")
                        .addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(societySnapshot: DataSnapshot) {

                                for (societyNode in societySnapshot.children) {
                                    val societyId = societyNode.key ?: continue
                                    val society =
                                        societyNode.getValue(Society::class.java) ?: continue

                                    society.societyId = societyId

                                    //  Only include societies in joinedSocieties
                                    if (joinedSocieties.contains(societyId)) {
                                        chatList.add(
                                            ChatItem(
                                                id = societyId,
                                                name = society.name,
                                                category = society.category,
                                                description = society.description,
                                                type = "society"
                                            )
                                        )
                                    }
                                }

                                loadEvents(database, chatList)
                            }

                            override fun onCancelled(error: DatabaseError) {
                                _errorMessage.value = "Error loading societies: ${error.message}"
                            }
                        })
                }

                override fun onCancelled(error: DatabaseError) {
                    _errorMessage.value = "Error loading memberships: ${error.message}"
                }
            })
    }

 */
fun loadChats() {

    val database = FirebaseDatabase.getInstance().reference
    val chatList = mutableListOf<ChatItem>()

    database.child("socMemberships")
        .addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(membershipSnapshot: DataSnapshot) {

                val joinedSocieties = mutableSetOf<String>()

                for (societyNode in membershipSnapshot.children) {
                    val societyId = societyNode.key ?: continue
                    if (societyNode.hasChild(currentUserId)) {
                        joinedSocieties.add(societyId)
                    }
                }

                database.child("societies")
                    .addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(societySnapshot: DataSnapshot) {

                            for (societyNode in societySnapshot.children) {

                                val societyId = societyNode.key ?: continue
                                val society =
                                    societyNode.getValue(Society::class.java) ?: continue

                                if (joinedSocieties.contains(societyId)) {

                                    chatList.add(
                                        ChatItem(
                                            id = societyId,
                                            name = society.name,
                                            category = society.category,
                                            description = society.description,
                                            type = "society"
                                        )
                                    )
                                }
                            }

                            loadEvents(database, chatList)
                        }

                        override fun onCancelled(error: DatabaseError) {
                            _errorMessage.value = error.message
                        }
                    })
            }

            override fun onCancelled(error: DatabaseError) {
                _errorMessage.value = error.message
            }
        })
}
    private fun loadEvents(db: DatabaseReference, chatList: MutableList<ChatItem>) {

        db.child("eventAttendance")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val joinedEvents = mutableSetOf<String>()
                    for (eventNode in snapshot.children) {
                        val eventId = eventNode.key ?: continue
                        val userNode = eventNode.child(currentUserId)
                        if (userNode.exists()) {
                            val status = userNode.child("status")
                                .getValue(String::class.java)

                            if (status != null && status.lowercase() == "attended") {
                                joinedEvents.add(eventId)
                            }
                        }
                    }

                    loadEventDetails(db, joinedEvents, chatList)
                }

                override fun onCancelled(error: DatabaseError) {
                    _errorMessage.value = error.message
                }
            })
    }

    private fun loadEventDetails(
        db: DatabaseReference,
        joinedEvents: Set<String>,
        chatList: MutableList<ChatItem>) {

        db.child("events")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (societyNode in snapshot.children) {
                        val societyId = societyNode.key ?: continue
                        for (eventNode in societyNode.children) {
                            val eventId = eventNode.key ?: continue
                            if (joinedEvents.contains(eventId)) {
                                val name = eventNode.child("title")
                                    .getValue(String::class.java) ?: "title"
                                val description = eventNode.child("eventinfo")
                                    .getValue(String::class.java) ?: ""

                                chatList.add(
                                    ChatItem(
                                        id = eventId,
                                        name = name,
                                        category = "Event",
                                        description = description,
                                        type = "event"
                                    )
                                )
                            }
                        }
                    }

                    _chats.value = chatList
                    _isEmptyMessage.value = chatList.isEmpty()
                }

                override fun onCancelled(error: DatabaseError) {
                    _errorMessage.value = error.message
                }
            })
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearIsEmptyMessage() {
        _isEmptyMessage.value = false
    }

    private fun matchesQuery(text: String, query: String): Boolean {
        val t = text.lowercase()
        val q = query.lowercase()
        return t.startsWith(q) || t.contains(q)
    }
}
