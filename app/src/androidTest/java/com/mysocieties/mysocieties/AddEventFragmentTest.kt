package com.mysocieties.mysocieties

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class AddEventFragmentTest {

    @Before
    fun setUp() {
        launchFragmentInContainer<AddEventFragment>(themeResId = R.style.Theme_MySocieties)
    }

    @Test
    fun addEventScreen_elementsVisible() {
        onView(withId(R.id.editTextEventName)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextEventDescription)).check(matches(isDisplayed()))
        onView(withId(R.id.editTextEventLocation)).check(matches(isDisplayed()))
        onView(withId(R.id.buttonAddEvent)).check(matches(isDisplayed()))
    }

    @Test
    fun addEventScreen_emptyFields_showsError() {
        onView(withId(R.id.buttonAddEvent)).perform(click())
        onView(withId(R.id.editTextEventName)).check(matches(hasErrorText("Event name is required")))
    }

    @Test
    fun addEventScreen_eventNameFieldAcceptsInput() {
        onView(withId(R.id.editTextEventName)).perform(typeText("Chess Tournament"), closeSoftKeyboard())
        onView(withId(R.id.editTextEventName)).check(matches(withText("Chess Tournament")))
    }

    @Test
    fun addEventScreen_descriptionFieldAcceptsInput() {
        onView(withId(R.id.editTextEventDescription)).perform(typeText("A fun chess event"), closeSoftKeyboard())
        onView(withId(R.id.editTextEventDescription)).check(matches(withText("A fun chess event")))
    }

    @Test
    fun addEventScreen_locationFieldAcceptsInput() {
        onView(withId(R.id.editTextEventLocation)).perform(typeText("Room 1.01"), closeSoftKeyboard())
        onView(withId(R.id.editTextEventLocation)).check(matches(withText("Room 1.01")))
    }
}
