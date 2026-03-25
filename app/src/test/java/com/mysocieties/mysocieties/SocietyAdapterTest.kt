package com.mysocieties.mysocieties

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SocietyAdapterTest {

    private lateinit var societies: MutableList<Society>
    private lateinit var adapter: SocietyAdapter

    @Before
    fun setUp() {
        societies = mutableListOf(
            Society(name = "Chess Club", category = "Sport", description = "A chess society", members = 10, links = "", societyId = "1", isMember = false),
            Society(name = "Film Society", category = "Arts", description = "A film society", members = 25, links = "", societyId = "2", isMember = true),
            Society(name = "Coding Club", category = "Tech", description = "A coding society", members = 15, links = "", societyId = "3", isMember = false)
        )
        adapter = SocietyAdapter(societies)
    }

    @Test
    fun `getItemCount returns correct number of societies`() {
        assertEquals(3, adapter.itemCount)
    }

    @Test
    fun `getItemCount returns zero for empty list`() {
        val emptyAdapter = SocietyAdapter(emptyList())
        assertEquals(0, emptyAdapter.itemCount)
    }

    @Test
    fun `getItemCount returns one for single item list`() {
        val singleAdapter = SocietyAdapter(listOf(
            Society(name = "Solo", category = "General", description = "Only one", members = 1, links = "", societyId = "99", isMember = false)
        ))
        assertEquals(1, singleAdapter.itemCount)
    }

    @Test
    fun `society name is correctly set`() {
        assertEquals("Chess Club", societies[0].name)
    }

    @Test
    fun `society category is correctly set`() {
        assertEquals("Sport", societies[0].category)
    }

    @Test
    fun `society description is correctly set`() {
        assertEquals("A chess society", societies[0].description)
    }

    @Test
    fun `society member count is correctly set`() {
        assertEquals(10, societies[0].members)
    }

    @Test
    fun `society isMember false by default for non-member`() {
        assertFalse(societies[0].isMember)
    }

    @Test
    fun `society isMember true for existing member`() {
        assertTrue(societies[1].isMember)
    }

    @Test
    fun `society isMember can be updated`() {
        societies[0].isMember = true
        assertTrue(societies[0].isMember)
    }

    @Test
    fun `society isMember can be set to false`() {
        societies[1].isMember = false
        assertFalse(societies[1].isMember)
    }

    @Test
    fun `adapter with no callback initialises correctly`() {
        val adapterNoCallback = SocietyAdapter(societies, null)
        assertEquals(3, adapterNoCallback.itemCount)
    }

    @Test
    fun `adapter with callback initialises correctly`() {
        var callbackInvoked = false
        val adapterWithCallback = SocietyAdapter(societies) { callbackInvoked = true }
        assertEquals(3, adapterWithCallback.itemCount)
    }
}
