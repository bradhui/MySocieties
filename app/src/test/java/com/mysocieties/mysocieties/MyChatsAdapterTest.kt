package com.mysocieties.mysocieties

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class MyChatsAdapterTest {

    private lateinit var chatItems: List<ChatItem>
    private lateinit var adapter: MyChatsAdapter

    @Before
    fun setUp() {
        chatItems = listOf(
            ChatItem(id = "1", name = "Chess Club", category = "Sport", description = "A chess society", type = "society"),
            ChatItem(id = "2", name = "Film Society", category = "Arts", description = "A film society", type = "society"),
            ChatItem(id = "3", name = "Coding Club", category = "Tech", description = "A coding society", type = "society")
        )
        adapter = MyChatsAdapter(chatItems)
    }

    @Test
    fun `getItemCount returns correct number of chats`() {
        assertEquals(3, adapter.itemCount)
    }

    @Test
    fun `getItemCount returns zero for empty list`() {
        val emptyAdapter = MyChatsAdapter(emptyList())
        assertEquals(0, emptyAdapter.itemCount)
    }

    @Test
    fun `getItemCount returns one for single item list`() {
        val singleAdapter = MyChatsAdapter(listOf(
            ChatItem(id = "1", name = "Solo Chat", category = "General", description = "Only chat", type = "society")
        ))
        assertEquals(1, singleAdapter.itemCount)
    }

    @Test
    fun `chat item name is correctly set`() {
        assertEquals("Chess Club", chatItems[0].name)
    }

    @Test
    fun `chat item category is correctly set`() {
        assertEquals("Sport", chatItems[0].category)
    }

    @Test
    fun `chat item description is correctly set`() {
        assertEquals("A chess society", chatItems[0].description)
    }

    @Test
    fun `chat item id is correctly set`() {
        assertEquals("1", chatItems[0].id)
    }

    @Test
    fun `chat item type is correctly set`() {
        assertEquals("society", chatItems[0].type)
    }

    @Test
    fun `adapter holds correct number of items after creation`() {
        val items = listOf(
            ChatItem(id = "a", name = "A", category = "C", description = "D", type = "T"),
            ChatItem(id = "b", name = "B", category = "C", description = "D", type = "T")
        )
        val newAdapter = MyChatsAdapter(items)
        assertEquals(2, newAdapter.itemCount)
    }
}
