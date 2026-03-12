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
    private val messagesList = mutableListOf<Message>()
    private val _messages = MutableLiveData<List<Message>>(messagesList.toList())
    val messages: LiveData<List<Message>> = _messages
    private val handler = Handler(Looper.getMainLooper())

    fun initChat(chatId: String){
        messagesRef = FirebaseDatabase.getInstance()
            .getReference("socMessages")
            .child(chatId)

        messagesRef.orderByChild("timestamp")
            .limitToLast(50)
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

    fun trimOldMessages() {
        messagesRef.orderByChild("timestamp")
            .limitToFirst(100) // load older ones
            .addListenerForSingleValueEvent(object: ValueEventListener{
                override fun onDataChange(snapshot: DataSnapshot) {
                    val messages = snapshot.children.toList()
                    if(messages.size > 30){
                        val toDelete = messages.take(messages.size - 30)
                        for(msg in toDelete){
                            msg.ref.removeValue()
                        }
                    }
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
        trimOldMessages()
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
