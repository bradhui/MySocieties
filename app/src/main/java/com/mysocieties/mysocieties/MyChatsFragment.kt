package com.mysocieties.mysocieties

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import android.widget.SearchView
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MyChatsFragment : Fragment(R.layout.fragment_my_chats) {

    private lateinit var recyclerView: RecyclerView

    private val viewModel: MyChatsViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.myChatsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        viewModel.loadChats()

        viewModel.chats.observe(viewLifecycleOwner) { chats ->
            recyclerView.adapter = MyChatsAdapter(chats)
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }

        viewModel.isEmptyMessage.observe(viewLifecycleOwner) { show ->
            if (show) {
                Toast.makeText(requireContext(), "No new societies found", Toast.LENGTH_SHORT).show()
                viewModel.clearIsEmptyMessage()
            }
        }
    }
}
