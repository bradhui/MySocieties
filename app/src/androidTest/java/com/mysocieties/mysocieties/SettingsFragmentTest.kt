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
class SettingsFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private fun navigateToSettings() {
        onView(withId(R.id.myProfileFragment)).perform(click())
        onView(withId(R.id.buttonSettings)).perform(click())
    }

    @Test
    fun settings_elementsVisible() {
        navigateToSettings()
        onView(withId(R.id.darkModeSwitch)).check(matches(isDisplayed()))
        onView(withId(R.id.fontSizeGroup)).check(matches(isDisplayed()))
    }

    @Test
    fun settings_logout_navigatesToLogin() {
        navigateToSettings()
        onView(withId(R.id.backButton3)).perform(click())
        onView(withId(R.id.buttonEditProfile)).check(matches(isDisplayed()))
    }
}
