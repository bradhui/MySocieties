package com.mysocieties.mysocieties

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.google.firebase.auth.FirebaseAuth
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Espresso UI tests for AddEventFragment.
 *
 * Uses launchFragmentInContainer to launch AddEventFragment directly,
 * bypassing MainActivity and the nav graph entirely.
 *
 * Firebase sign-in is still performed so AddEventViewModel's
 * loadCommitteeSocieties() can read from the database without crashing.
 *
 * !! IMPORTANT: Before running, create a test account in Firebase Console:
 *    Authentication -> Add User
 *    Email: testuser@mysocieties.com
 *    Password: TestPass123!
 *    (or update TEST_EMAIL / TEST_PASSWORD below to match your own)
 *
 * Tests:
 *  1. emptyEventName_showsEventNameError
 *  2. emptyLocation_showsLocationError
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class AddEventFragmentTest {

    companion object {
        // TODO: Replace with a real Firebase test account from your project
        const val TEST_EMAIL = "testuser@mysocieties.com"
        const val TEST_PASSWORD = "TestPass123!"
    }

    @Before
    fun signInWithTestAccount() {
        // Block until Firebase sign-in completes before the fragment launches
        val latch = CountDownLatch(1)
        FirebaseAuth.getInstance()
            .signInWithEmailAndPassword(TEST_EMAIL, TEST_PASSWORD)
            .addOnCompleteListener { latch.countDown() }
        latch.await(10, TimeUnit.SECONDS)
    }

    @Test
    fun emptyEventName_showsEventNameError() {
        // Launch AddEventFragment directly in an isolated container
        launchFragmentInContainer<AddEventFragment>(
            themeResId = R.style.Theme_MySocieties
        )

        // Tap Add Event with all fields empty
        onView(withId(R.id.addButton)).perform(click())

        // Event name field should show the inline error
        onView(withId(R.id.editTextEventName))
            .check(matches(hasErrorText("Event name is required")))
    }

    @Test
    fun emptyLocation_showsLocationError() {
        // Launch AddEventFragment directly
        launchFragmentInContainer<AddEventFragment>(
            themeResId = R.style.Theme_MySocieties
        )

        // Fill in event name only, leave location blank
        onView(withId(R.id.editTextEventName))
            .perform(typeText("Tech Talk"), closeSoftKeyboard())

        // Tap Add Event
        onView(withId(R.id.addButton)).perform(click())

        // Location field should show the inline error
        onView(withId(R.id.editTextLocation))
            .check(matches(hasErrorText("Location is required")))
    }
}
