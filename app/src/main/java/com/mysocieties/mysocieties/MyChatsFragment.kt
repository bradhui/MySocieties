package com.mysocieties.mysocieties

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.app.AlertDialog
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

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class MyChatsFragment : Fragment(R.layout.fragment_my_chats) {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recyclerView = view.findViewById(R.id.myChatsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        loadSocieties()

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

    companion object {
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            MyChatsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }


    private lateinit var eventCreation: FloatingActionButton
    private lateinit var recyclerView: RecyclerView
    private val loadedSocieties = mutableListOf<Society>()

    private val currentUserId = "student1" // Replace with actual logged-in user ID

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_my_chats, container, false)
    }


    private fun matchesQuery(text: String, query: String): Boolean {
        val t = text.lowercase()
        val q = query.lowercase()

        return t.startsWith(q) || t.contains(q)
    }

    private fun searchMySocieties(query: String) {
        if (query.isEmpty()) {
            recyclerView.adapter = MyChatsAdapter(loadedSocieties)
            return
        }

        val filtered = loadedSocieties.filter { soc ->
            matchesQuery(soc.name, query) ||
                    matchesQuery(soc.category, query)
        }

        recyclerView.adapter = MyChatsAdapter(filtered)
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
                                recyclerView.adapter = MyChatsAdapter(societies)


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
}