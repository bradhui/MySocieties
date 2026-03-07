package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class SocietyPageViewModel : ViewModel() {

    private val _events = MutableLiveData<List<Event>>()
    val events: LiveData<List<Event>> = _events

    private val _memberCount = MutableLiveData<Int>()
    val memberCount: LiveData<Int> = _memberCount

    private val _isMember = MutableLiveData<Boolean>()
    val isMember: LiveData<Boolean> = _isMember

    private val _joinLeaveMessage = MutableLiveData<String?>()
    val joinLeaveMessage: LiveData<String?> = _joinLeaveMessage

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val currentUserId = SessionManager.userId // TODO: replace with real logged-in user id

    fun loadEvents(societyId: String, societyName: String) {
        val database = FirebaseDatabase.getInstance().reference
        val eventsList = mutableListOf<Event>()

        database.child("events").child(societyId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (eventNode in snapshot.children) {
                        val eventId = eventNode.key ?: continue
                        val title = eventNode.child("title").getValue(String::class.java) ?: ""
                        val info = eventNode.child("eventinfo").getValue(String::class.java) ?: ""
                        val location = eventNode.child("location").getValue(String::class.java) ?: ""
                        val date = eventNode.child("date").getValue(String::class.java) ?: ""
                        val time = eventNode.child("time").getValue(String::class.java) ?: ""

                        val event = Event(
                            eventId = eventId,
                            societyId = societyId,
                            eventTitle = title,
                            society = societyName,
                            eventDate = "When: $date at $time",
                            eventLocation = "Where: $location",
                            eventInfo = info
                        )
                        eventsList.add(event)
                    }
                    _events.value = eventsList
                }

                override fun onCancelled(error: DatabaseError) {
                    _errorMessage.value = "Error loading events: ${error.message}"
                }
            })
    }

    fun setInitialMembership(members: Int, isMember: Boolean) {
        _memberCount.value = members
        _isMember.value = isMember
    }

    fun joinSociety(societyId: String, societyName: String) {
        val database = FirebaseDatabase.getInstance().reference
        val membership = hashMapOf("role" to "member")
        database.child("socMemberships").child(societyId).child(currentUserId)
            .setValue(membership)
            .addOnSuccessListener {
                database.child("societies").child(societyId).child("members")
                    .setValue(com.google.firebase.database.ServerValue.increment(1))
                    .addOnSuccessListener {
                        _joinLeaveMessage.value = "Joined $societyName"
                        _isMember.value = true
                        fetchMemberCount(societyId)
                    }
            }
    }

    fun leaveSociety(societyId: String, societyName: String) {
        val database = FirebaseDatabase.getInstance().reference
        database.child("socMemberships").child(societyId).child(currentUserId)
            .removeValue()
            .addOnSuccessListener {
                database.child("societies").child(societyId).child("members")
                    .setValue(com.google.firebase.database.ServerValue.increment(-1))
                    .addOnSuccessListener {
                        _joinLeaveMessage.value = "Left $societyName"
                        _isMember.value = false
                        fetchMemberCount(societyId)
                    }
            }
    }

    fun fetchMemberCount(societyId: String) {
        val database = FirebaseDatabase.getInstance().reference
        database.child("societies").child(societyId).child("members")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val updatedCount = snapshot.getValue(Int::class.java) ?: 0
                    _memberCount.value = updatedCount
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    fun clearJoinLeaveMessage() {
        _joinLeaveMessage.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
