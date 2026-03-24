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
 * Firebase sign-in is performed first so the fragment can load without crashing.
 * Before running, create a test account in Firebase Console:
 *   Email:    testuser@mysocieties.com
 *   Password: TestPass123!
 *
 * Tests:
 *  1. addEventScreen_allFieldsVisible    – checks event name, location, and add button are shown
 *  2. emptyEventName_showsNameError      – tapping Add with no name shows an error on the name field
 *  3. emptyLocation_showsLocationError   – filling name but not location shows an error on the location field
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class AddEventFragmentTest {

    companion object {
        const val TEST_EMAIL = "testuser@mysocieties.com"
        const val TEST_PASSWORD = "TestPass123!"
    }

    @Before
    fun signIn() {
        val latch = CountDownLatch(1)
        FirebaseAuth.getInstance()
            .signInWithEmailAndPassword(TEST_EMAIL, TEST_PASSWORD)
            .addOnCompleteListener { latch.countDown() }
        latch.await(10, TimeUnit.SECONDS)
    }

    @Test
    fun addEventScreen_allFieldsVisible() {
        launchFragmentInContainer<AddEventFragment>(themeResId = R.style.Theme_MySocieties)

        onView(withId(R.id.editTextEventName)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextLocation)).check(matches(isDisplayed()))
        onView(withId(R.id.addButton)).check(matches(isDisplayed()))
    }

    @Test
    fun emptyEventName_showsNameError() {
        launchFragmentInContainer<AddEventFragment>(themeResId = R.style.Theme_MySocieties)

        onView(withId(R.id.addButton)).perform(click())

        onView(withId(R.id.editTextEventName))
            .check(matches(hasErrorText("Event name is required")))
    }

    @Test
    fun emptyLocation_showsLocationError() {
        launchFragmentInContainer<AddEventFragment>(themeResId = R.style.Theme_MySocieties)

        onView(withId(R.id.editTextEventName))
            .perform(typeText("Tech Talk"), closeSoftKeyboard())

        onView(withId(R.id.addButton)).perform(click())

        onView(withId(R.id.editTextLocation))
            .check(matches(hasErrorText("Location is required")))
    }
}
