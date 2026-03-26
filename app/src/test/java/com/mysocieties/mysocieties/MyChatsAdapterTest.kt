package com.mysocieties.mysocieties

import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class MyChatsAdapterTest {

    private val chat = ChatItem(id = "1", name = "Chess Club", category = "Sport", description = "A chess society", type = "society")

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MyChatsAdapter

    @Before
    fun setup() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).create().get()
        recyclerView = RecyclerView(activity).apply { layoutManager = LinearLayoutManager(activity) }
        adapter = MyChatsAdapter(listOf(chat))
        recyclerView.adapter = adapter
    }

    @Test
    fun `bind populates all fields correctly`() {
        val holder = adapter.onCreateViewHolder(recyclerView, 0)
        adapter.onBindViewHolder(holder, 0)

        assertEquals("Chess Club", holder.itemView.findViewById<TextView>(R.id.society_name).text)
        assertEquals("Category: Sport", holder.itemView.findViewById<TextView>(R.id.society_category).text)
        assertEquals("Description: A chess society", holder.itemView.findViewById<TextView>(R.id.society_description).text)
        assertEquals("Groupchat", holder.itemView.findViewById<Button>(R.id.groupchatButton).text)
        assertEquals(1, adapter.itemCount)
    }

    @Test
    fun `description click triggers showPopup without crashing`() {
        val holder = adapter.onCreateViewHolder(recyclerView, 0)
        adapter.onBindViewHolder(holder, 0)
        holder.itemView.findViewById<TextView>(R.id.society_description).performClick()
    }

    @Test
    fun `empty list gives zero item count`() {
        assertEquals(0, MyChatsAdapter(emptyList()).itemCount)
    }
}