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
class HelpFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private fun navigateToHelp() {
        onView(withId(R.id.myProfileFragment)).perform(click())
        onView(withId(R.id.helpButton)).perform(click())
    }

    @Test
    fun help_contentVisible() {
        navigateToHelp()
        onView(withId(R.id.helpTitle)).check(matches(isDisplayed()))
        onView(withId(R.id.helpTitle)).check(matches(withText("Help & How to Use")))
    }
}
