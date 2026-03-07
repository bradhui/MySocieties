package com.mysocieties.mysocieties

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MySocietiesViewModel : ViewModel() {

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

                                    society.societyId = societyId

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

    fun getFilterOptions(): FilterOptions? {
        val current = _societies.value ?: return null
        if (current.isEmpty()) return null

        val categories = current.map { it.category }.distinct().sorted()
        val names = current.map { it.name }.distinct().sorted()
        return FilterOptions(categories, names)
    }

    fun applyFilter(selectedCategory: String, selectedName: String): List<Society> {
        var filtered = _societies.value?.toList() ?: return emptyList()

        if (selectedCategory != "Any") {
            filtered = filtered.filter { it.category == selectedCategory }
        }
        if (selectedName != "Any") {
            filtered = filtered.filter { it.name == selectedName }
        }
        return filtered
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

    data class FilterOptions(val categories: List<String>, val names: List<String>)
}
