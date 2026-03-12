package com.mysocieties.mysocieties

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HelpViewModelTest {

    @Test
    fun `helpSections contains expected static content`() {
        val viewModel = HelpViewModel()

        // Check that the list is not empty
        val sections = viewModel.helpSections
        assertTrue("Help sections should not be empty", sections.isNotEmpty())

        // Check for specific content to ensure the list is initialized correctly
        assertEquals(4, sections.size)

        assertEquals("Discover Societies", sections[0].first)
        assertTrue(sections[0].second.contains("Browse through the list"))

        assertEquals("Join Events", sections[1].first)
        assertEquals("Join Group Chats", sections[2].first)
        assertEquals("Stay Updated", sections[3].first)
    }
}