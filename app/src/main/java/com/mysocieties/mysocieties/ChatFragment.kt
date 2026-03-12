package com.mysocieties.mysocieties

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
//import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
//import com.google.firebase.auth.FirebaseAuth

class ChatFragment : Fragment() {
    //private var societyId: String? = null
    private lateinit var viewModel: ChatViewModel //by viewModels()
    private lateinit var adapter: ChatAdapter
    private lateinit var currentUserId: String
    private lateinit var currentUserName: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val MyChats = view.findViewById<TextView>(R.id.MyChats)
        val recyclerView = view.findViewById<RecyclerView>(R.id.rvMessages)
        val editText = view.findViewById<EditText>(R.id.etMessage)
        val button = view.findViewById<Button>(R.id.btnSend)

        val chatId = arguments?.getString("chatId") ?: return
        //val chatType = arguments?.getString("chatType") ?: "society"
        val chatName = arguments?.getString("name")?: "Chat"

        /*
        val societyId = arguments?.getString("societyId") ?: return
        val societyName = arguments?.getString("name")?: "Society"

         */

        MyChats.text = chatName

        //currentUserId = FirebaseAuth.getInstance().uid ?: "unknownUser"
        //currentUserId = "chud"
        //currentUserName = "chud"

        currentUserId = SessionManager.userId
        currentUserName = SessionManager.userName


        adapter = ChatAdapter(mutableListOf(), currentUserId)

        val layoutManager = LinearLayoutManager(requireContext())
        layoutManager.stackFromEnd = true
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = adapter




        viewModel = ViewModelProvider(this)[ChatViewModel::class.java]
        viewModel.initChat(chatId)



        //societyId = arguments?.getString("societyId")
        //Log.d("CHAT", "Society ID: $societyId")
        /*
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = ChatAdapter()
        recyclerView.adapter = adapter
        */

        viewModel.messages.observe(viewLifecycleOwner) { messages ->
            Log.d("ChatFragment", "Messages size: ${messages.size}")

            val layoutManager = recyclerView.layoutManager as LinearLayoutManager
            val lastVisible = layoutManager.findLastVisibleItemPosition()

            adapter.updateMessages(messages.toMutableList())
            if(messages.isNotEmpty() && lastVisible >= messages.size -3) {
                recyclerView.scrollToPosition(messages.size - 1)
            }
        }

        button.setOnClickListener {
            val text = editText.text.toString().trim()
            //val text = editText.text?.toString()?.trim().orEmpty()
            if (text.isNotEmpty()) {
                viewModel.sendMessage(
                    senderId =currentUserId,
                    senderName = currentUserName,
                    text = text)
                editText.setText("")
            }
        }
    }
}
