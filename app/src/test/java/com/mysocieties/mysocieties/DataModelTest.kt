package com.mysocieties.mysocieties

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Unit tests for data model classes: Event, Society, StudentProfile, Message.
 *
 * Tests cover:
 *  - Event default constructor produces empty strings
 *  - Event fields hold assigned values
 *  - Society default constructor produces empty strings
 *  - Society fields hold assigned values
 *  - StudentProfile default constructor produces empty strings
 *  - Message default constructor produces empty strings
 */
class DataModelTest {

    @Test
    fun `Event default constructor produces empty fields`() {
        val event = Event()
        assertEquals("", event.title)
        assertEquals("", event.eventinfo)
        assertEquals("", event.location)
        assertEquals("", event.date)
        assertEquals("", event.time)
    }

    @Test
    fun `Event holds assigned values`() {
        val event = Event(
            title = "Tech Talk",
            eventinfo = "A talk about tech",
            location = "Room 1",
            date = "2026-03-20",
            time = "14:00"
        )
        assertEquals("Tech Talk", event.title)
        assertEquals("A talk about tech", event.eventinfo)
        assertEquals("Room 1", event.location)
        assertEquals("2026-03-20", event.date)
        assertEquals("14:00", event.time)
    }

    @Test
    fun `Society default constructor produces empty fields`() {
        val society = Society()
        assertEquals("", society.name)
        assertEquals("", society.description)
    }

    @Test
    fun `Society holds assigned values`() {
        val society = Society(name = "Chess Club", description = "We play chess")
        assertEquals("Chess Club", society.name)
        assertEquals("We play chess", society.description)
    }

    @Test
    fun `StudentProfile default constructor produces empty fields`() {
        val profile = StudentProfile()
        assertEquals("", profile.name)
        assertEquals("", profile.email)
        assertEquals("", profile.username)
        assertEquals("", profile.course)
        assertEquals("", profile.year)
    }

    @Test
    fun `Message default constructor produces empty fields`() {
        val message = Message()
        assertEquals("", message.senderId)
        assertEquals("", message.text)
    }
}
