package com.mysocieties.mysocieties

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.util.UUID

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class ChatFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private val adapter = ChatAdapter()
    private val messages = mutableListOf<Message>()

    /*
    override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.rvMessages)

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        messages.add(Message("1", "Hello", true))
        messages.add(Message("2", "Hi", false))

        adapter.submitList(messages)
    }
    */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.rvMessages)
        val et = view.findViewById<EditText>(R.id.etMessage)
        val btn = view.findViewById<Button>(R.id.btnSend)

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        messages += Message(id = "1", text = "Hello", isMine = false)
        messages += Message(id = "2", text = "Hey", isMine = true)
        adapter.submitList(messages.toList())
        scrollToBottom(rv)

        btn.setOnClickListener {
            val text = et.text?.toString()?.trim().orEmpty()

            if (text.isBlank()) return@setOnClickListener

            messages += Message(id = UUID.randomUUID().toString(), text = text, isMine = true)
            adapter.submitList(messages.toList())
            et.setText("")
            scrollToBottom(rv)

            rv.postDelayed({
                messages += Message(
                    id = UUID.randomUUID().toString(),
                    text = "Message received: $text",
                    isMine = false
                )
                adapter.submitList(messages.toList())
                scrollToBottom(rv)
            }, 700)
        }
    }


    private fun scrollToBottom(rv: RecyclerView){
        val last = adapter.itemCount -1
        if(last >= 0) rv.scrollToPosition(last)
    }



    companion object {

        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ChatFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}