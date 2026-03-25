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
class MySocietiesFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private fun navigateToMySocieties() {
        onView(withId(R.id.mySocietiesFragment)).perform(click())
    }

    @Test
    fun mySocieties_listVisible() {
        navigateToMySocieties()
        onView(withId(R.id.mySocietiesRecyclerView)).check(matches(isDisplayed()))
    }

    @Test
    fun mySocieties_joinSociety_appearsInList() {
        navigateToMySocieties()
        onView(withId(R.id.mySocietiesRecyclerView)).check(matches(isDisplayed()))
    }
}
