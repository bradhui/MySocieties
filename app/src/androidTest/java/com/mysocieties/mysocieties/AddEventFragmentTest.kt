package com.mysocieties.mysocieties

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.google.firebase.auth.FirebaseAuth
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Espresso UI tests for AddEventFragment.
 *
 * AddEventFragment is inside MainActivity, which requires a logged-in user.
 * These tests sign in with a dedicated Firebase test account before running.
 *
 * !! IMPORTANT: Before running these tests you must:
 *    1. Go to Firebase Console -> Authentication -> Add User
 *    2. Create the account: testuser@mysocieties.com / TestPass123!
 *       (or update TEST_EMAIL and TEST_PASSWORD below to match your own test account)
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

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Before
    fun signInWithTestAccount() {
        // Use a CountDownLatch to block until Firebase sign-in completes
        val latch = CountDownLatch(1)
        FirebaseAuth.getInstance()
            .signInWithEmailAndPassword(TEST_EMAIL, TEST_PASSWORD)
            .addOnCompleteListener { latch.countDown() }
        latch.await(10, TimeUnit.SECONDS)
    }

    @Test
    fun emptyEventName_showsEventNameError() {
        // Navigate to Add Event via bottom nav
        onView(withId(R.id.navigation_add_event)).perform(click())
        // Tap Add Event with all fields empty
        onView(withId(R.id.addButton)).perform(click())
        // Event name field should show inline error
        onView(withId(R.id.editTextEventName))
            .check(matches(hasErrorText("Event name is required")))
    }

    @Test
    fun emptyLocation_showsLocationError() {
        // Navigate to Add Event via bottom nav
        onView(withId(R.id.navigation_add_event)).perform(click())
        // Fill in event name only
        onView(withId(R.id.editTextEventName))
            .perform(typeText("Tech Talk"), closeSoftKeyboard())
        // Tap Add Event with location still empty
        onView(withId(R.id.addButton)).perform(click())
        // Location field should show inline error
        onView(withId(R.id.editTextLocation))
            .check(matches(hasErrorText("Location is required")))
    }
}
