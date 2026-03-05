package com.mysocieties.mysocieties

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
//import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
//import java.util.UUID

class ChatViewModel : ViewModel() {
    //points to socMessages/<societyId>
    private lateinit var messagesRef: DatabaseReference

    private val messagesList = mutableListOf(
        Message(senderId = "1", text = "Hello", senderName = "Person1"),
        Message(senderId = "2", text = "Hey", senderName = "Person2"))

    private val _messages = MutableLiveData<List<Message>>(messagesList.toList())
    val messages: LiveData<List<Message>> = _messages

    private val handler = Handler(Looper.getMainLooper())

    fun initChat(societyId: String){
        messagesRef = FirebaseDatabase.getInstance()
            .getReference("socMessages")
            .child(societyId)

        messagesRef.orderByChild("timestamp")
            .addValueEventListener(object: ValueEventListener{
                override fun onDataChange(snapshot: DataSnapshot){
                    val list = mutableListOf<Message>()
                    for(child in snapshot.children){
                        val message = child.getValue(Message::class.java)
                        if(message != null){
                            list.add(message)
                        }
                    }
                    _messages.value = list
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }


    fun sendMessage(text: String, senderId: String, senderName: String) {
        if(!::messagesRef.isInitialized) return

        val messageId = messagesRef.push().key ?: return
        val message = Message(
            senderId = senderId,
            senderName = senderName,
            text = text,
            timestamp = System.currentTimeMillis()
        )
        messagesRef.child(messageId).setValue(message)
        /*
        if (text.isBlank()) return

        messagesList.add(
            Message(id = UUID.randomUUID().toString(), text = text, isMine = true)
        )
        _messages.value = messagesList.toList()

        handler.postDelayed({
            messagesList.add(
                Message(
                    id = UUID.randomUUID().toString(),
                    text = "Message received: $text",
                    isMine = false
                )
            )
            _messages.value = messagesList.toList()
        }, 700)*/
    }
}
