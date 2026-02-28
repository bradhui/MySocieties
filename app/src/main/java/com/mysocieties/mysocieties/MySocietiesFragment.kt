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
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MySocietiesFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView

    private val viewModel: MySocietiesViewModel by viewModels()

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

        viewModel.loadSocieties()

        viewModel.societies.observe(viewLifecycleOwner) { societies ->
            recyclerView.adapter = SocietyAdapter(societies) { viewModel.loadSocieties() }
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

        view.findViewById<Button>(R.id.filter_button).setOnClickListener {
            val options = viewModel.getFilterOptions()
            if (options != null) {
                showSocietyFilterPopup(options)
            } else {
                Toast.makeText(requireContext(), "No societies to filter", Toast.LENGTH_SHORT).show()
            }
        }

        view.findViewById<SearchView>(R.id.searchView).setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText?.trim()?.lowercase() ?: ""
                val filtered = viewModel.filterSocieties(query)
                recyclerView.adapter = SocietyAdapter(filtered) { viewModel.loadSocieties() }
                return true
            }
        })
    }

    private fun showSocietyFilterPopup(options: MySocietiesViewModel.FilterOptions) {
        val popupView = layoutInflater.inflate(R.layout.popup_event_filter, null)

        val categorySpinner = popupView.findViewById<Spinner>(R.id.categorySpinner)
        val societySpinner = popupView.findViewById<Spinner>(R.id.societySpinner)

        categorySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Any") + options.categories
        )

        societySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Any") + options.names
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Filter My Societies")
            .setView(popupView)
            .setPositiveButton("Apply") { _, _ ->
                val selectedCategory = categorySpinner.selectedItem.toString()
                val selectedName = societySpinner.selectedItem.toString()
                val filtered = viewModel.applyFilter(selectedCategory, selectedName)
                recyclerView.adapter = SocietyAdapter(filtered)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
