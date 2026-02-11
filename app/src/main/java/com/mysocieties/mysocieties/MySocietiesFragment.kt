package com.mysocieties.mysocieties

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MySocietiesFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_my_societies, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.mySocietiesRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())


        // ---------- Dummy Society Data ----------
        val dummySocieties = List(10) {
            Society(
                societyName = "Society Name",
                category = "Category",
                members = "50",
                description = "Description... (clickable)",
                links = "SU Page\nInstagram",
                isMember = true
            )
        }
        recyclerView.adapter = SocietyAdapter(dummySocieties)
    }


}