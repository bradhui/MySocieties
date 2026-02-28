package com.mysocieties.mysocieties

import android.app.AlertDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.SearchView
import android.widget.Spinner
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MySocietiesFragment : Fragment() {

    private lateinit var eventCreation: FloatingActionButton
    private lateinit var recyclerView: RecyclerView
    private val loadedSocieties = mutableListOf<Society>()

    private val currentUserId = "student1" // Replace with actual logged-in user ID

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_my_societies, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recyclerView = view.findViewById(R.id.mySocietiesRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        loadSocieties()
        val filterButton = view.findViewById<Button>(R.id.filter_button)

        filterButton.setOnClickListener {
            if (loadedSocieties.isNotEmpty()) {
                showSocietyFilterPopup()
            } else {
                Toast.makeText(requireContext(), "No societies to filter", Toast.LENGTH_SHORT).show()
            }
        }

        val searchView = view.findViewById<SearchView>(R.id.searchView)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText?.trim()?.lowercase() ?: ""
                searchMySocieties(query)
                return true
            }
        })
    }

    private fun matchesQuery(text: String, query: String): Boolean {
        val t = text.lowercase()
        val q = query.lowercase()

        return t.startsWith(q) || t.contains(q)
    }

    private fun searchMySocieties(query: String) {
        if (query.isEmpty()) {
            recyclerView.adapter = SocietyAdapter(loadedSocieties)
            return
        }

        val filtered = loadedSocieties.filter { soc ->
            matchesQuery(soc.name, query) ||
                    matchesQuery(soc.category, query)
        }

        recyclerView.adapter = SocietyAdapter(filtered){loadSocieties()}
    }

    private fun loadSocieties() {
        val database = FirebaseDatabase.getInstance().reference
        val societies = mutableListOf<Society>()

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
                                        societies.add(society)
                                    }
                                }

                                // Update RecyclerView once
                                // Update loadedSocieties
                                loadedSocieties.clear()
                                loadedSocieties.addAll(societies)
                                // Update RecyclerView
                                recyclerView.adapter = SocietyAdapter(societies){loadSocieties()}


                                if (societies.isEmpty()) {
                                    Toast.makeText(
                                        requireContext(),
                                        "No new societies found",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }

                            override fun onCancelled(error: DatabaseError) {
                                Toast.makeText(
                                    requireContext(),
                                    "Error loading societies: ${error.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        })
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        requireContext(),
                        "Error loading memberships: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun showSocietyFilterPopup() {
        val popupView = layoutInflater.inflate(R.layout.popup_event_filter, null)

        val categorySpinner = popupView.findViewById<Spinner>(R.id.categorySpinner)
        val societySpinner = popupView.findViewById<Spinner>(R.id.societySpinner)

        val categories = loadedSocieties.map { it.category }.distinct().sorted()
        val names = loadedSocieties.map { it.name }.distinct().sorted()

        categorySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Any") + categories
        )

        societySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Any") + names
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Filter My Societies")
            .setView(popupView)
            .setPositiveButton("Apply") { _, _ ->
                val selectedCategory = categorySpinner.selectedItem.toString()
                val selectedName = societySpinner.selectedItem.toString()

                var filtered = loadedSocieties.toList()

                if (selectedCategory != "Any") {
                    filtered = filtered.filter { it.category == selectedCategory }
                }

                if (selectedName != "Any") {
                    filtered = filtered.filter { it.name == selectedName }
                }

                recyclerView.adapter = SocietyAdapter(filtered)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}