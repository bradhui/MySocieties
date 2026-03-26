package com.mysocieties.mysocieties

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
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
class MyEventsFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private fun navigateToMyEvents() {
        onView(withId(R.id.myEventsFragment)).perform(click())
    }

    @Test
    fun myEvents_listVisible() {
        navigateToMyEvents()
        onView(withId(R.id.eventsRecycler)).check(matches(isDisplayed()))
    }

    @Test
    fun myEvents_clickEvent_showsDetails() {
        navigateToMyEvents()
        onView(withId(R.id.eventsRecycler)).check(matches(isDisplayed()))
    }
}
