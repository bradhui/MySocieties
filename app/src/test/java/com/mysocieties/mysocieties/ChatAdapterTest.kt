package com.mysocieties.mysocieties

import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ChatAdapterTest {

    private val currentUserId = "user_1"
    private val sentMsg = Message(senderId = currentUserId, senderName = "Me", text = "Hi")
    private val receivedMsg = Message(senderId = "user_2", senderName = "Alice", text = "Hey")

    private lateinit var adapter: ChatAdapter
    private lateinit var recyclerView: RecyclerView

    @Before
    fun setup() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).create().get()
        recyclerView = RecyclerView(activity).apply {
            layoutManager = LinearLayoutManager(activity) // fixes "no LayoutManager" crash
        }
        adapter = ChatAdapter(mutableListOf(sentMsg, receivedMsg), currentUserId)
        recyclerView.adapter = adapter
    }

    @Test
    fun `SentVH is created, bound, and has correct view type`() {
        val holder = adapter.onCreateViewHolder(recyclerView, 1)
        assertTrue(holder is ChatAdapter.SentVH)
        adapter.onBindViewHolder(holder, 0)
        assertEquals(1, adapter.getItemViewType(0))
        assertEquals("Hi", holder.itemView.findViewById<TextView>(R.id.tvBody).text)
        assertEquals("Me", holder.itemView.findViewById<TextView>(R.id.tvSenderName).text)
    }

    @Test
    fun `ReceivedVH is created, bound, and has correct view type`() {
        val holder = adapter.onCreateViewHolder(recyclerView, 2)
        assertTrue(holder is ChatAdapter.ReceivedVH)
        adapter.onBindViewHolder(holder, 1)
        assertEquals(2, adapter.getItemViewType(1))
        assertEquals("Hey", holder.itemView.findViewById<TextView>(R.id.tvBody).text)
        assertEquals("Alice", holder.itemView.findViewById<TextView>(R.id.tvSenderName).text)
    }

    @Test
    fun `updateMessages replaces list`() {
        adapter.updateMessages(mutableListOf(receivedMsg))
        assertEquals(1, adapter.itemCount)
    }
}