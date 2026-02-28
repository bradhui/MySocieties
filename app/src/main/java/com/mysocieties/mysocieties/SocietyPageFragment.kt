package com.mysocieties.mysocieties

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SocietyPageFragment : Fragment(R.layout.fragment_society_page) {

    private val viewModel: SocietyPageViewModel by viewModels()

    private fun showPopup(context: Context, title: String, fullText: String) {
        AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(fullText)
            .setPositiveButton("Close", null)
            .create()
            .show()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val name = arguments?.getString("name") ?: ""
        val description = arguments?.getString("description") ?: ""
        val members = arguments?.getInt("members") ?: 0
        val links = arguments?.getString("links") ?: ""
        val societyId = arguments?.getString("societyId") ?: ""
        val isMember = arguments?.getBoolean("isMember") ?: false

        view.findViewById<TextView>(R.id.societyName).text = name
        view.findViewById<TextView>(R.id.societyDescription).text = description
        view.findViewById<TextView>(R.id.societyDescription).setOnClickListener {
            showPopup(requireContext(), "Description", description)
        }
        view.findViewById<TextView>(R.id.societyMembers).text = "$members members"
        view.findViewById<TextView>(R.id.societyLinks).text = links

        viewModel.setInitialMembership(members, isMember)
        viewModel.loadEvents(societyId, name)

        val eventsRecycler = view.findViewById<RecyclerView>(R.id.societyEventsRecyclerView)
        eventsRecycler.layoutManager = LinearLayoutManager(requireContext())

        val joinLeaveButton = view.findViewById<Button>(R.id.joinLeaveButton)
        joinLeaveButton.text = if (isMember) "Leave" else "Join"
        joinLeaveButton.setBackgroundColor(
            if (isMember) android.graphics.Color.parseColor("#FF0000")
            else android.graphics.Color.parseColor("#0000FF")
        )

        viewModel.events.observe(viewLifecycleOwner) { events ->
            eventsRecycler.adapter = EventsAdapter(events)
        }

        viewModel.memberCount.observe(viewLifecycleOwner) { count ->
            view.findViewById<TextView>(R.id.societyMembers).text = "$count members"
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }

        viewModel.joinLeaveMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearJoinLeaveMessage()
            }
        }

        viewModel.isMember.observe(viewLifecycleOwner) { member ->
            if (member != null) {
                joinLeaveButton.text = if (member) "Leave" else "Join"
                joinLeaveButton.setBackgroundColor(
                    if (member) android.graphics.Color.parseColor("#FF0000")
                    else android.graphics.Color.parseColor("#0000FF")
                )
            }
        }

        joinLeaveButton.setOnClickListener {
            viewModel.isMember.value?.let { member ->
                if (member) {
                    viewModel.leaveSociety(societyId, name)
                } else {
                    viewModel.joinSociety(societyId, name)
                }
            }
        }

        view.findViewById<Button>(R.id.backButton).setOnClickListener {
            findNavController().navigateUp()
        }
    }
}