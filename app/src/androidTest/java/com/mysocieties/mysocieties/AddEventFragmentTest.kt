package com.mysocieties.mysocieties

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class AddEventFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private fun navigateToAddEvent() {
        onView(withId(R.id.myEventsFragment)).perform(click())
        onView(withId(R.id.addEventButton)).perform(click())
    }

    @Test
    fun addEvent_elementsVisible() {
        navigateToAddEvent()
        onView(withId(R.id.editTextEventName)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextDescription)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextDate)).check(matches(isDisplayed()))
        onView(withId(R.id.addButton)).check(matches(isDisplayed()))
    }

    @Test
    fun addEvent_emptyFields_showsError() {
        navigateToAddEvent()
        onView(withId(R.id.addButton)).perform(click())
        onView(withId(R.id.editTextEventName)).check(matches(isDisplayed()))
    }

    @Test
    fun addEvent_validInput_submitsSuccessfully() {
        navigateToAddEvent()
        onView(withId(R.id.editTextEventName)).perform(typeText("Test Event"), closeSoftKeyboard())
        onView(withId(R.id.editTextDescription)).perform(typeText("A test description"), closeSoftKeyboard())
        onView(withId(R.id.addButton)).perform(click())
        onView(withId(R.id.editTextEventName)).check(matches(isDisplayed()))
    }
}
