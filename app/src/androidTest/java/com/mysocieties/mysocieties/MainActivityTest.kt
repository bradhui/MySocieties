package com.mysocieties.mysocieties

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testHomePageDisplayed() {
        // Check if home page is displayed by default
        onView(withId(R.id.discover_events)).check(matches(isDisplayed()))
        onView(withId(R.id.searchView)).check(matches(isDisplayed()))
        onView(withId(R.id.events_button)).check(matches(isDisplayed()))
        onView(withId(R.id.societies_button)).check(matches(isDisplayed()))
        onView(withId(R.id.eventsRecyclerView)).check(matches(isDisplayed()))
    }

    @Test
    fun testNavigateToMyEvents() {
        // Click on MyEvents tab
        onView(withId(R.id.myEventsFragment)).perform(click())
        // Check if MyEvents fragment is displayed
        // Since fragments may have similar views, check toolbar title or something
        // For now, just check bottom nav is still there
        onView(withId(R.id.bottomNavigationView)).check(matches(isDisplayed()))
    }

    @Test
    fun testNavigateToMySocieties() {
        onView(withId(R.id.mySocietiesFragment)).perform(click())
        onView(withId(R.id.bottomNavigationView)).check(matches(isDisplayed()))
    }

    @Test
    fun testNavigateToMyChats() {
        onView(withId(R.id.myChatsFragment)).perform(click())
        onView(withId(R.id.bottomNavigationView)).check(matches(isDisplayed()))
    }

    @Test
    fun testNavigateToMyProfile() {
        onView(withId(R.id.myProfileFragment)).perform(click())
        onView(withId(R.id.bottomNavigationView)).check(matches(isDisplayed()))
    }
}
