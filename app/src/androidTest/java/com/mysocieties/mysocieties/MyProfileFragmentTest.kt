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
class MyProfileFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private fun navigateToProfile() {
        onView(withId(R.id.myProfileFragment)).perform(click())
    }

    @Test
    fun myProfile_elementsVisible() {
        navigateToProfile()
        onView(withId(R.id.textViewName)).check(matches(isDisplayed()))
        onView(withId(R.id.textViewEmail)).check(matches(isDisplayed()))
        onView(withId(R.id.buttonEditProfile)).check(matches(isDisplayed()))
    }

    @Test
    fun myProfile_navigatesToEditProfile() {
        navigateToProfile()
        onView(withId(R.id.buttonEditProfile)).perform(click())
        onView(withId(R.id.buttonSaveProfile)).check(matches(isDisplayed()))
    }
}
