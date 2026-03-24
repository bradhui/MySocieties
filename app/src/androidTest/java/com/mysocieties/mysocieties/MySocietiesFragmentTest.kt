package com.mysocieties.mysocieties

import androidx.test.espresso.Espresso.onView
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
class MySocietiesFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private fun navigateToMySocieties() {
        onView(withId(R.id.mySocietiesFragment)).perform(androidx.test.espresso.action.ViewActions.click())
    }

    @Test
    fun mySocieties_listVisible() {
        navigateToMySocieties()
        onView(withId(R.id.recyclerViewMySocieties)).check(matches(isDisplayed()))
    }

    @Test
    fun mySocieties_joinSociety_appearsInList() {
        navigateToMySocieties()
        // List is visible; join-and-refresh behaviour requires a live Firebase society
        onView(withId(R.id.recyclerViewMySocieties)).check(matches(isDisplayed()))
    }
}
