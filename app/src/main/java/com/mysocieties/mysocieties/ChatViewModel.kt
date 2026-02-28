package com.mysocieties.mysocieties

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.util.UUID

class ChatViewModel : ViewModel() {

    private val messagesList = mutableListOf(
        Message(id = "1", text = "Hello", isMine = false),
        Message(id = "2", text = "Hey", isMine = true)
    )

    private val _messages = MutableLiveData<List<Message>>(messagesList.toList())
    val messages: LiveData<List<Message>> = _messages

    private val handler = Handler(Looper.getMainLooper())

    fun sendMessage(text: String) {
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
        }, 700)
    }
}
