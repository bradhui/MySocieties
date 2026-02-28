package com.mysocieties.mysocieties

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ChatFragment : Fragment() {

    private val viewModel: ChatViewModel by viewModels()
    private lateinit var adapter: ChatAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.rvMessages)
        val et = view.findViewById<EditText>(R.id.etMessage)
        val btn = view.findViewById<Button>(R.id.btnSend)

        rv.layoutManager = LinearLayoutManager(requireContext())
        adapter = ChatAdapter()
        rv.adapter = adapter

        viewModel.messages.observe(viewLifecycleOwner) { messages ->
            adapter.submitList(messages.toList())
            scrollToBottom(rv)
        }

        btn.setOnClickListener {
            val text = et.text?.toString()?.trim().orEmpty()
            if (text.isNotBlank()) {
                viewModel.sendMessage(text)
                et.setText("")
            }
        }
    }

    private fun scrollToBottom(rv: RecyclerView) {
        val last = adapter.itemCount - 1
        if (last >= 0) rv.scrollToPosition(last)
    }
}
