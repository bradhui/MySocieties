package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MyChatsViewModel : ViewModel() {

    private val _societies = MutableLiveData<List<Society>>()
    val societies: LiveData<List<Society>> = _societies

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _isEmptyMessage = MutableLiveData<Boolean>()
    val isEmptyMessage: LiveData<Boolean> = _isEmptyMessage

    private val currentUserId = SessionManager.userId // TODO: replace with real logged-in user id

    fun loadSocieties() {
        val database = FirebaseDatabase.getInstance().reference
        val societiesList = mutableListOf<Society>()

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
                                        society.isMember = true
                                        societiesList.add(society)
                                    }
                                }

                                _societies.value = societiesList
                                _isEmptyMessage.value = societiesList.isEmpty()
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

    fun filterSocieties(query: String): List<Society> {
        val current = _societies.value ?: return emptyList()
        if (query.isEmpty()) return current

        return current.filter { soc ->
            matchesQuery(soc.name, query) || matchesQuery(soc.category, query)
        }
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
